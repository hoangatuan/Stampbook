import AVFoundation
import CoreGraphics
import MapKit
import Photos
import Shared
import SwiftUI
import UIKit

// MARK: - Replay Video Exporter

/// Renders Yearly Flight Replay as a vertical 9:16 H.264 `.mp4` via `AVAssetWriter`
/// and `MKMapSnapshotter` (no ReplayKit / `drawHierarchy`).
final class ReplayVideoExporter: @unchecked Sendable {
    struct Input {
        let tickets: [FlightTicket]
        let routes: [FlightRoutePair]
        let yearLabel: String
        let countryCount: Int
        let formatKm: (Int) -> String
        let distanceKm: (FlightTicket) -> Int
    }

    enum ExportError: LocalizedError, Equatable {
        case cancelled
        case noFlights
        case writerSetupFailed
        case pixelBufferFailed
        case encodeFailed
        case finishFailed
        case photosDenied

        var errorDescription: String? {
            switch self {
            case .cancelled: return "Export cancelled"
            case .noFlights: return "No flights to export"
            case .writerSetupFailed: return "Could not start video writer"
            case .pixelBufferFailed: return "Could not create video frame"
            case .encodeFailed: return "Could not encode video frame"
            case .finishFailed: return "Could not finish video file"
            case .photosDenied: return "Photos access is required to save the replay"
            }
        }
    }

    static let videoWidth = 720
    static let videoHeight = 1280
    static let fps: Int32 = 30

    private let queue = DispatchQueue(label: "com.stampbook.replay-video-export", qos: .userInitiated)
    private let cancelLock = NSLock()
    private var _cancelled = false

    private var isCancelled: Bool {
        cancelLock.lock()
        defer { cancelLock.unlock() }
        return _cancelled
    }

    func cancel() {
        cancelLock.lock()
        _cancelled = true
        cancelLock.unlock()
    }

    /// Exports a shareable vertical replay video. Runs off the main thread.
    /// - Returns: File URL in a temporary directory (caller owns cleanup).
    func export(
        input: Input,
        progress: @escaping @MainActor (Double) -> Void
    ) async throws -> URL {
        cancelLock.lock()
        _cancelled = false
        cancelLock.unlock()

        let ordered = Self.orderedTickets(input.tickets)
        guard !ordered.isEmpty else { throw ExportError.noFlights }

        let report: (Double) -> Void = { value in
            Task { @MainActor in progress(min(max(value, 0), 1)) }
        }

        return try await withTaskCancellationHandler {
            try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<URL, Error>) in
                queue.async {
                    do {
                        let url = try self.render(input: input, ordered: ordered, progress: report)
                        continuation.resume(returning: url)
                    } catch {
                        continuation.resume(throwing: error)
                    }
                }
            }
        } onCancel: {
            self.cancel()
        }
    }

    // MARK: Render

    private func render(
        input: Input,
        ordered: [FlightTicket],
        progress: @escaping (Double) -> Void
    ) throws -> URL {
        try throwIfCancelled()
        progress(0.02)

        let mapCapture = captureSatelliteMap(routes: input.routes)
        try throwIfCancelled()
        progress(0.08)

        let planeImage = renderPlaneImage()
        let timing = ReplayTimeline.make(legCount: ordered.count)
        let totalFrames = timing.totalFrames
        let videoSize = CGSize(width: Self.videoWidth, height: Self.videoHeight)
        let layout = ReplayFrameLayout(size: videoSize)
        let palette = ReplayPalette()
        let legs = ordered.compactMap { ticket -> ReplayLegGeometry? in
            guard let route = input.routes.first(where: {
                $0.originIata.uppercased() == ticket.originIata.uppercased()
                    && $0.destinationIata.uppercased() == ticket.destinationIata.uppercased()
            }) else { return nil }
            let origin = CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon)
            let dest = CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon)
            let points = FlightGlobeCamera.geodesicPoints(from: origin, to: dest, steps: 96)
            return ReplayLegGeometry(
                ticket: ticket,
                origin: origin,
                destination: dest,
                points: points,
                distanceKm: input.distanceKm(ticket)
            )
        }
        guard !legs.isEmpty else { throw ExportError.noFlights }
        let totalKm = legs.reduce(0) { $0 + $1.distanceKm }
        let allCoords = legs.flatMap(\.points)
        let projector = ReplayMapProjector(
            capture: mapCapture,
            circleRect: layout.earthRect,
            fallbackCoordinates: allCoords
        )

        let outputURL = FileManager.default.temporaryDirectory
            .appendingPathComponent("stampbook-replay-\(UUID().uuidString).mp4")
        try? FileManager.default.removeItem(at: outputURL)

        let writer: AVAssetWriter
        do {
            writer = try AVAssetWriter(outputURL: outputURL, fileType: .mp4)
        } catch {
            throw ExportError.writerSetupFailed
        }
        writer.shouldOptimizeForNetworkUse = true

        let settings: [String: Any] = [
            AVVideoCodecKey: AVVideoCodecType.h264,
            AVVideoWidthKey: Self.videoWidth,
            AVVideoHeightKey: Self.videoHeight,
            AVVideoCompressionPropertiesKey: [
                AVVideoAverageBitRateKey: 6_000_000,
                AVVideoProfileLevelKey: AVVideoProfileLevelH264HighAutoLevel,
                AVVideoMaxKeyFrameIntervalKey: Self.fps,
            ],
        ]
        let writerInput = AVAssetWriterInput(mediaType: .video, outputSettings: settings)
        writerInput.expectsMediaDataInRealTime = false

        let sourceAttrs: [String: Any] = [
            kCVPixelBufferPixelFormatTypeKey as String: Int(kCVPixelFormatType_32BGRA),
            kCVPixelBufferWidthKey as String: Self.videoWidth,
            kCVPixelBufferHeightKey as String: Self.videoHeight,
            kCVPixelBufferCGImageCompatibilityKey as String: true,
            kCVPixelBufferCGBitmapContextCompatibilityKey as String: true,
        ]
        let adaptor = AVAssetWriterInputPixelBufferAdaptor(
            assetWriterInput: writerInput,
            sourcePixelBufferAttributes: sourceAttrs
        )

        guard writer.canAdd(writerInput) else { throw ExportError.writerSetupFailed }
        writer.add(writerInput)
        guard writer.startWriting() else { throw ExportError.writerSetupFailed }
        writer.startSession(atSourceTime: .zero)

        for frameIndex in 0..<totalFrames {
            try throwIfCancelled()
            while !writerInput.isReadyForMoreMediaData {
                Thread.sleep(forTimeInterval: 0.002)
                try throwIfCancelled()
            }

            let state = timing.state(atFrame: frameIndex, legs: legs)
            guard let pool = adaptor.pixelBufferPool else { throw ExportError.pixelBufferFailed }
            var pixelBuffer: CVPixelBuffer?
            let status = CVPixelBufferPoolCreatePixelBuffer(nil, pool, &pixelBuffer)
            guard status == kCVReturnSuccess, let buffer = pixelBuffer else {
                throw ExportError.pixelBufferFailed
            }

            try drawFrame(
                into: buffer,
                state: state,
                legs: legs,
                projector: projector,
                mapImage: mapCapture.image,
                planeImage: planeImage,
                layout: layout,
                palette: palette,
                yearLabel: input.yearLabel,
                countryCount: input.countryCount,
                totalKm: totalKm,
                formatKm: input.formatKm
            )

            let time = CMTime(value: CMTimeValue(frameIndex), timescale: Self.fps)
            guard adaptor.append(buffer, withPresentationTime: time) else {
                throw ExportError.encodeFailed
            }

            let frameProgress = 0.08 + 0.90 * (Double(frameIndex + 1) / Double(totalFrames))
            if frameIndex % 3 == 0 || frameIndex == totalFrames - 1 {
                progress(frameProgress)
            }
        }

        try throwIfCancelled()
        writerInput.markAsFinished()

        let finishGroup = DispatchGroup()
        finishGroup.enter()
        var finishError: Error?
        writer.finishWriting {
            if writer.status != .completed {
                finishError = writer.error ?? ExportError.finishFailed
            }
            finishGroup.leave()
        }
        finishGroup.wait()
        if let finishError { throw finishError }
        if isCancelled {
            try? FileManager.default.removeItem(at: outputURL)
            throw ExportError.cancelled
        }
        progress(1.0)
        return outputURL
    }

    private func throwIfCancelled() throws {
        if isCancelled || Task.isCancelled { throw ExportError.cancelled }
    }

    private func renderPlaneImage() -> UIImage {
        if Thread.isMainThread {
            return AirplaneAnnotationArt.image()
        }
        var image = UIImage()
        DispatchQueue.main.sync {
            image = AirplaneAnnotationArt.image()
        }
        return image
    }

    // MARK: Map snapshot

    private func captureSatelliteMap(routes: [FlightRoutePair]) -> ReplayMapCapture {
        let side: CGFloat = 900
        let fallbackSize = CGSize(width: side, height: side)
        let group = DispatchGroup()
        var capture: ReplayMapCapture?
        group.enter()

        let options = MKMapSnapshotter.Options()
        options.region = Self.region(for: routes)
        options.size = fallbackSize
        options.scale = 2
        // Xcode 27.1 / iOS 27.1 SDK: use `preferredConfiguration` (not `mapConfiguration`).
        options.preferredConfiguration = MKImageryMapConfiguration()

        // Complete on a separate queue — never the export queue — so `group.wait` cannot deadlock.
        let snapshotQueue = DispatchQueue(label: "com.stampbook.replay-map-snapshot")
        let snapshotter = MKMapSnapshotter(options: options)
        snapshotter.start(with: snapshotQueue) { snapshot, _ in
            if let snapshot {
                let img = snapshot.image
                capture = ReplayMapCapture(
                    image: img,
                    imageSize: img.size,
                    pointForCoordinate: { snapshot.point(for: $0) }
                )
            }
            group.leave()
        }

        _ = group.wait(timeout: .now() + 12)
        if let capture { return capture }
        return ReplayMapCapture(
            image: Self.darkGlobeFallback(size: fallbackSize),
            imageSize: fallbackSize,
            pointForCoordinate: nil
        )
    }

    private static func region(for routes: [FlightRoutePair]) -> MKCoordinateRegion {
        let coords = routes.flatMap { route -> [CLLocationCoordinate2D] in
            [
                CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon),
                CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon),
            ]
        }
        guard !coords.isEmpty else {
            return MKCoordinateRegion(
                center: CLLocationCoordinate2D(latitude: 20, longitude: 40),
                span: MKCoordinateSpan(latitudeDelta: 80, longitudeDelta: 80)
            )
        }
        var minLat = coords[0].latitude
        var maxLat = coords[0].latitude
        var minLon = coords[0].longitude
        var maxLon = coords[0].longitude
        for c in coords.dropFirst() {
            minLat = min(minLat, c.latitude)
            maxLat = max(maxLat, c.latitude)
            minLon = min(minLon, c.longitude)
            maxLon = max(maxLon, c.longitude)
        }
        let center = CLLocationCoordinate2D(
            latitude: (minLat + maxLat) / 2,
            longitude: (minLon + maxLon) / 2
        )
        let latDelta = max((maxLat - minLat) * 1.55, 18)
        let lonDelta = max((maxLon - minLon) * 1.55, 18)
        return MKCoordinateRegion(
            center: center,
            span: MKCoordinateSpan(latitudeDelta: latDelta, longitudeDelta: lonDelta)
        )
    }

    private static func darkGlobeFallback(size: CGSize) -> UIImage {
        UIGraphicsImageRenderer(size: size).image { ctx in
            let cg = ctx.cgContext
            let colors = [
                UIColor(red: 0.04, green: 0.08, blue: 0.16, alpha: 1).cgColor,
                UIColor(red: 0.02, green: 0.05, blue: 0.10, alpha: 1).cgColor,
                UIColor(red: 0.01, green: 0.02, blue: 0.05, alpha: 1).cgColor,
            ]
            if let gradient = CGGradient(
                colorsSpace: CGColorSpaceCreateDeviceRGB(),
                colors: colors as CFArray,
                locations: [0, 0.55, 1]
            ) {
                cg.drawRadialGradient(
                    gradient,
                    startCenter: CGPoint(x: size.width * 0.38, y: size.height * 0.36),
                    startRadius: 0,
                    endCenter: CGPoint(x: size.width * 0.5, y: size.height * 0.52),
                    endRadius: size.width * 0.62,
                    options: [.drawsAfterEndLocation]
                )
            }
            cg.setStrokeColor(UIColor(red: 0.788, green: 0.635, blue: 0.153, alpha: 0.22).cgColor)
            cg.setLineWidth(2)
            cg.strokeEllipse(in: CGRect(origin: .zero, size: size).insetBy(dx: 10, dy: 10))

            cg.setStrokeColor(UIColor.white.withAlphaComponent(0.06).cgColor)
            cg.setLineWidth(1)
            for t in [0.28, 0.42, 0.58, 0.72] as [CGFloat] {
                let y = size.height * t
                cg.move(to: CGPoint(x: size.width * 0.18, y: y))
                cg.addQuadCurve(
                    to: CGPoint(x: size.width * 0.82, y: y),
                    control: CGPoint(x: size.width * 0.5, y: y - size.height * 0.03)
                )
                cg.strokePath()
            }
        }
    }

    // MARK: Frame drawing

    private func drawFrame(
        into pixelBuffer: CVPixelBuffer,
        state: ReplayFrameState,
        legs: [ReplayLegGeometry],
        projector: ReplayMapProjector,
        mapImage: UIImage,
        planeImage: UIImage,
        layout: ReplayFrameLayout,
        palette: ReplayPalette,
        yearLabel: String,
        countryCount: Int,
        totalKm: Int,
        formatKm: (Int) -> String
    ) throws {
        let image = UIGraphicsImageRenderer(size: layout.size).image { _ in
            drawBackground(layout: layout, palette: palette)
            drawEarth(mapImage: mapImage, layout: layout, palette: palette)

            let cg = UIGraphicsGetCurrentContext()
            cg?.saveGState()
            UIBezierPath(ovalIn: layout.earthRect).addClip()
            if let cg {
                drawFlightArcs(
                    cg: cg,
                    state: state,
                    legs: legs,
                    projector: projector,
                    palette: palette
                )
            }
            cg?.restoreGState()

            palette.brass.setStroke()
            let ring = UIBezierPath(ovalIn: layout.earthRect.insetBy(dx: 1.25, dy: 1.25))
            ring.lineWidth = 2.5
            ring.stroke()

            if case let .flight(legIndex, progress, _, _) = state,
               legs.indices.contains(legIndex),
               let cg {
                let leg = legs[legIndex]
                let pose = FlightGlobeCamera.interpolate(along: leg.points, progress: progress)
                let point = projector.point(for: pose.coordinate)
                if layout.earthRect.insetBy(dx: 8, dy: 8).contains(point) {
                    drawAirplane(planeImage, at: point, heading: pose.heading, in: cg)
                }
            }

            switch state {
            case let .flight(legIndex, _, flightOrdinal, cumulativeKm):
                drawHeader(
                    yearLabel: yearLabel,
                    flightOrdinal: flightOrdinal,
                    flightTotal: legs.count,
                    route: legs.indices.contains(legIndex) ? legs[legIndex] : nil,
                    cumulativeKm: cumulativeKm,
                    formatKm: formatKm,
                    layout: layout,
                    palette: palette
                )
            case .outro:
                drawOutro(
                    flightCount: legs.count,
                    countryCount: countryCount,
                    totalKm: totalKm,
                    formatKm: formatKm,
                    yearLabel: yearLabel,
                    layout: layout,
                    palette: palette
                )
            }
        }

        CVPixelBufferLockBaseAddress(pixelBuffer, [])
        defer { CVPixelBufferUnlockBaseAddress(pixelBuffer, []) }

        guard let data = CVPixelBufferGetBaseAddress(pixelBuffer),
              let cgImage = image.cgImage else {
            throw ExportError.pixelBufferFailed
        }
        let bytesPerRow = CVPixelBufferGetBytesPerRow(pixelBuffer)
        let width = CVPixelBufferGetWidth(pixelBuffer)
        let height = CVPixelBufferGetHeight(pixelBuffer)
        guard let context = CGContext(
            data: data,
            width: width,
            height: height,
            bitsPerComponent: 8,
            bytesPerRow: bytesPerRow,
            space: CGColorSpaceCreateDeviceRGB(),
            bitmapInfo: CGImageAlphaInfo.premultipliedFirst.rawValue | CGBitmapInfo.byteOrder32Little.rawValue
        ) else {
            throw ExportError.pixelBufferFailed
        }
        context.draw(cgImage, in: CGRect(x: 0, y: 0, width: width, height: height))
    }

    private func drawBackground(layout: ReplayFrameLayout, palette: ReplayPalette) {
        palette.spaceBlack.setFill()
        UIBezierPath(rect: CGRect(origin: .zero, size: layout.size)).fill()

        guard let cg = UIGraphicsGetCurrentContext() else { return }
        var rng = ReplaySeededGenerator(seed: 0x57A4_B001)
        for _ in 0..<90 {
            let x = CGFloat.random(in: 0...layout.size.width, using: &rng)
            let y = CGFloat.random(in: 0...layout.size.height, using: &rng)
            let r = CGFloat.random(in: 0.4...1.4, using: &rng)
            let alpha = CGFloat.random(in: 0.15...0.55, using: &rng)
            cg.setFillColor(UIColor.white.withAlphaComponent(alpha).cgColor)
            cg.fillEllipse(in: CGRect(x: x, y: y, width: r, height: r))
        }

        let inset: CGFloat = 28
        let arm: CGFloat = 22
        cg.setStrokeColor(palette.brass.withAlphaComponent(0.85).cgColor)
        cg.setLineWidth(1.5)
        cg.setLineCap(.square)
        let corners: [(CGPoint, CGFloat, CGFloat)] = [
            (CGPoint(x: inset, y: inset), 1, 1),
            (CGPoint(x: layout.size.width - inset, y: inset), -1, 1),
            (CGPoint(x: inset, y: layout.size.height - inset), 1, -1),
            (CGPoint(x: layout.size.width - inset, y: layout.size.height - inset), -1, -1),
        ]
        for (origin, dx, dy) in corners {
            cg.move(to: CGPoint(x: origin.x, y: origin.y + dy * arm))
            cg.addLine(to: origin)
            cg.addLine(to: CGPoint(x: origin.x + dx * arm, y: origin.y))
            cg.strokePath()
        }
    }

    private func drawEarth(mapImage: UIImage, layout: ReplayFrameLayout, palette: ReplayPalette) {
        let cg = UIGraphicsGetCurrentContext()
        cg?.saveGState()
        UIBezierPath(ovalIn: layout.earthRect).addClip()
        mapImage.draw(in: layout.earthRect)

        if let cg,
           let gradient = CGGradient(
            colorsSpace: CGColorSpaceCreateDeviceRGB(),
            colors: [
                UIColor.clear.cgColor,
                palette.spaceBlack.withAlphaComponent(0.35).cgColor,
            ] as CFArray,
            locations: [0.55, 1]
           ) {
            let center = CGPoint(x: layout.earthRect.midX, y: layout.earthRect.midY)
            cg.drawRadialGradient(
                gradient,
                startCenter: center,
                startRadius: layout.earthRect.width * 0.28,
                endCenter: center,
                endRadius: layout.earthRect.width * 0.52,
                options: []
            )
        }
        cg?.restoreGState()
    }

    private func drawFlightArcs(
        cg: CGContext,
        state: ReplayFrameState,
        legs: [ReplayLegGeometry],
        projector: ReplayMapProjector,
        palette: ReplayPalette
    ) {
        let activeIndex: Int
        let activeProgress: Double
        switch state {
        case let .flight(legIndex, progress, _, _):
            activeIndex = legIndex
            activeProgress = progress
        case .outro:
            activeIndex = legs.count
            activeProgress = 1
        }

        for (index, leg) in legs.enumerated() {
            if index < activeIndex {
                strokePolyline(
                    projector.points(for: leg.points),
                    glow: palette.brass.withAlphaComponent(0.35),
                    core: palette.brightGold.withAlphaComponent(0.85),
                    glowWidth: 8,
                    coreWidth: 2.4,
                    in: cg
                )
            } else if index == activeIndex {
                let illuminatedCount = max(
                    2,
                    Int(round(activeProgress * Double(max(leg.points.count - 1, 1)))) + 1
                )
                let illuminated = Array(leg.points.prefix(illuminatedCount))
                strokePolyline(
                    projector.points(for: illuminated),
                    glow: palette.brass.withAlphaComponent(0.45),
                    core: palette.brightGold,
                    glowWidth: 10,
                    coreWidth: 3.2,
                    in: cg
                )
            }
        }
    }

    private func strokePolyline(
        _ points: [CGPoint],
        glow: UIColor,
        core: UIColor,
        glowWidth: CGFloat,
        coreWidth: CGFloat,
        in cg: CGContext
    ) {
        guard points.count > 1 else { return }
        func path() {
            cg.beginPath()
            cg.move(to: points[0])
            for p in points.dropFirst() {
                cg.addLine(to: p)
            }
        }
        cg.setLineCap(.round)
        cg.setLineJoin(.round)
        path()
        cg.setStrokeColor(glow.cgColor)
        cg.setLineWidth(glowWidth)
        cg.strokePath()
        path()
        cg.setStrokeColor(core.cgColor)
        cg.setLineWidth(coreWidth)
        cg.strokePath()
    }

    private func drawAirplane(
        _ image: UIImage,
        at point: CGPoint,
        heading: CLLocationDirection,
        in cg: CGContext
    ) {
        let size = CGSize(width: 36, height: 36)
        cg.saveGState()
        cg.translateBy(x: point.x, y: point.y)
        cg.rotate(by: CGFloat((heading - 45) * .pi / 180))
        image.draw(in: CGRect(x: -size.width / 2, y: -size.height / 2, width: size.width, height: size.height))
        cg.restoreGState()
    }

    private func drawHeader(
        yearLabel: String,
        flightOrdinal: Int,
        flightTotal: Int,
        route: ReplayLegGeometry?,
        cumulativeKm: Int,
        formatKm: (Int) -> String,
        layout: ReplayFrameLayout,
        palette: ReplayPalette
    ) {
        let year = yearLabel.uppercased()
        let title = "STAMPBOOK · \(year) REPLAY"
        let titleAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.systemFont(ofSize: 15, weight: .bold),
            .foregroundColor: palette.cream,
            .kern: 1.2,
        ]
        let titleSize = (title as NSString).size(withAttributes: titleAttrs)
        (title as NSString).draw(
            at: CGPoint(x: (layout.size.width - titleSize.width) / 2, y: 56),
            withAttributes: titleAttrs
        )

        let flightLine = "Flight \(flightOrdinal) of \(flightTotal)"
        let flightAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.monospacedSystemFont(ofSize: 13, weight: .semibold),
            .foregroundColor: UIColor.white.withAlphaComponent(0.85),
        ]
        let flightSize = (flightLine as NSString).size(withAttributes: flightAttrs)
        (flightLine as NSString).draw(
            at: CGPoint(x: (layout.size.width - flightSize.width) / 2, y: 84),
            withAttributes: flightAttrs
        )

        if let route {
            let pill = "\(route.ticket.originIata.uppercased()) ✈ \(route.ticket.destinationIata.uppercased())"
            let pillAttrs: [NSAttributedString.Key: Any] = [
                .font: UIFont.monospacedSystemFont(ofSize: 14, weight: .bold),
                .foregroundColor: palette.spaceBlack,
            ]
            let pillSize = (pill as NSString).size(withAttributes: pillAttrs)
            let padX: CGFloat = 16
            let padY: CGFloat = 8
            let pillRect = CGRect(
                x: (layout.size.width - pillSize.width) / 2 - padX,
                y: 112,
                width: pillSize.width + padX * 2,
                height: pillSize.height + padY * 2
            )
            let path = UIBezierPath(roundedRect: pillRect, cornerRadius: pillRect.height / 2)
            palette.brightGold.setFill()
            path.fill()
            (pill as NSString).draw(
                at: CGPoint(x: pillRect.minX + padX, y: pillRect.minY + padY),
                withAttributes: pillAttrs
            )
        }

        let kmLine = "\(formatKm(cumulativeKm)) km"
        let kmAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.monospacedDigitSystemFont(ofSize: 28, weight: .bold),
            .foregroundColor: palette.brightGold,
        ]
        let kmSize = (kmLine as NSString).size(withAttributes: kmAttrs)
        (kmLine as NSString).draw(
            at: CGPoint(x: (layout.size.width - kmSize.width) / 2, y: layout.size.height - 150),
            withAttributes: kmAttrs
        )
        let kmCaption = "TOTAL DISTANCE"
        let captionAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.systemFont(ofSize: 11, weight: .semibold),
            .foregroundColor: UIColor.white.withAlphaComponent(0.55),
            .kern: 1.4,
        ]
        let captionSize = (kmCaption as NSString).size(withAttributes: captionAttrs)
        (kmCaption as NSString).draw(
            at: CGPoint(x: (layout.size.width - captionSize.width) / 2, y: layout.size.height - 116),
            withAttributes: captionAttrs
        )
    }

    private func drawOutro(
        flightCount: Int,
        countryCount: Int,
        totalKm: Int,
        formatKm: (Int) -> String,
        yearLabel: String,
        layout: ReplayFrameLayout,
        palette: ReplayPalette
    ) {
        UIColor.black.withAlphaComponent(0.42).setFill()
        UIBezierPath(rect: CGRect(origin: .zero, size: layout.size)).fill()

        let badge = "STAMPBOOK"
        let badgeAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.systemFont(ofSize: 20, weight: .bold),
            .foregroundColor: palette.spaceBlack,
            .kern: 2.4,
        ]
        let badgeSize = (badge as NSString).size(withAttributes: badgeAttrs)
        let badgeRect = CGRect(
            x: (layout.size.width - badgeSize.width) / 2 - 22,
            y: layout.size.height * 0.30,
            width: badgeSize.width + 44,
            height: badgeSize.height + 20
        )
        let badgePath = UIBezierPath(roundedRect: badgeRect, cornerRadius: 10)
        palette.brass.setFill()
        badgePath.fill()
        (badge as NSString).draw(
            at: CGPoint(x: badgeRect.midX - badgeSize.width / 2, y: badgeRect.midY - badgeSize.height / 2),
            withAttributes: badgeAttrs
        )

        let year = "\(yearLabel.uppercased()) REPLAY"
        let yearAttrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.systemFont(ofSize: 14, weight: .semibold),
            .foregroundColor: palette.cream.withAlphaComponent(0.9),
            .kern: 1.6,
        ]
        let yearSize = (year as NSString).size(withAttributes: yearAttrs)
        (year as NSString).draw(
            at: CGPoint(x: (layout.size.width - yearSize.width) / 2, y: badgeRect.maxY + 18),
            withAttributes: yearAttrs
        )

        let rows: [(String, String)] = [
            ("FLIGHTS", "\(flightCount)"),
            ("COUNTRIES", "\(countryCount)"),
            ("TOTAL KM", formatKm(totalKm)),
        ]
        var y = layout.size.height * 0.48
        for (label, value) in rows {
            let labelAttrs: [NSAttributedString.Key: Any] = [
                .font: UIFont.systemFont(ofSize: 12, weight: .semibold),
                .foregroundColor: UIColor.white.withAlphaComponent(0.55),
                .kern: 1.5,
            ]
            let valueAttrs: [NSAttributedString.Key: Any] = [
                .font: UIFont.monospacedDigitSystemFont(ofSize: 34, weight: .bold),
                .foregroundColor: palette.brightGold,
            ]
            let labelSize = (label as NSString).size(withAttributes: labelAttrs)
            let valueSize = (value as NSString).size(withAttributes: valueAttrs)
            (label as NSString).draw(
                at: CGPoint(x: (layout.size.width - labelSize.width) / 2, y: y),
                withAttributes: labelAttrs
            )
            (value as NSString).draw(
                at: CGPoint(x: (layout.size.width - valueSize.width) / 2, y: y + 18),
                withAttributes: valueAttrs
            )
            y += 78
        }
    }

    private static func orderedTickets(_ tickets: [FlightTicket]) -> [FlightTicket] {
        tickets.sorted { lhs, rhs in
            if lhs.flightDateIso == rhs.flightDateIso {
                return lhs.flightNumber < rhs.flightNumber
            }
            return lhs.flightDateIso < rhs.flightDateIso
        }
    }
}

// MARK: - Photos / Share

enum ReplayVideoLibrary {
    static func saveToPhotos(url: URL) async throws {
        let status = await PHPhotoLibrary.requestAuthorization(for: .addOnly)
        guard status == .authorized || status == .limited else {
            throw ReplayVideoExporter.ExportError.photosDenied
        }
        try await PHPhotoLibrary.shared().performChanges {
            PHAssetChangeRequest.creationRequestForAssetFromVideo(atFileURL: url)
        }
    }
}

struct ReplayShareSheet: UIViewControllerRepresentable {
    let url: URL
    var onComplete: (() -> Void)?

    func makeUIViewController(context: Context) -> UIActivityViewController {
        let controller = UIActivityViewController(activityItems: [url], applicationActivities: nil)
        controller.completionWithItemsHandler = { _, _, _, _ in
            onComplete?()
        }
        return controller
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}

// MARK: - Private render types

private struct ReplayMapCapture {
    let image: UIImage
    let imageSize: CGSize
    let pointForCoordinate: ((CLLocationCoordinate2D) -> CGPoint)?
}

private struct ReplayLegGeometry {
    let ticket: FlightTicket
    let origin: CLLocationCoordinate2D
    let destination: CLLocationCoordinate2D
    let points: [CLLocationCoordinate2D]
    let distanceKm: Int
}

private enum ReplayFrameState {
    case flight(legIndex: Int, progress: Double, flightOrdinal: Int, cumulativeKm: Int)
    case outro
}

private struct ReplayTimeline {
    let framesPerLeg: Int
    let outroFrames: Int
    let legCount: Int

    var totalFrames: Int { framesPerLeg * legCount + outroFrames }

    static func make(legCount: Int) -> ReplayTimeline {
        let count = max(legCount, 1)
        let fps = Int(ReplayVideoExporter.fps)
        let outroFrames = Int(1.5 * Double(fps))
        let maxFlightFrames = Int(10.5 * Double(fps))
        let minPerLeg = max(Int(0.28 * Double(fps)), 8)
        let maxPerLeg = Int(3.4 * Double(fps))
        var perLeg = max(maxFlightFrames / count, minPerLeg)
        perLeg = min(perLeg, maxPerLeg)
        return ReplayTimeline(framesPerLeg: perLeg, outroFrames: outroFrames, legCount: count)
    }

    func state(atFrame frame: Int, legs: [ReplayLegGeometry]) -> ReplayFrameState {
        let flightFrames = framesPerLeg * legCount
        if frame >= flightFrames {
            return .outro
        }
        let legIndex = min(frame / framesPerLeg, legCount - 1)
        let local = frame % framesPerLeg
        let progress = Double(local) / Double(max(framesPerLeg - 1, 1))
        let priorKm = legs.prefix(legIndex).reduce(0) { $0 + $1.distanceKm }
        let currentKm = legs.indices.contains(legIndex)
            ? Int(Double(legs[legIndex].distanceKm) * progress)
            : 0
        return .flight(
            legIndex: legIndex,
            progress: progress,
            flightOrdinal: legIndex + 1,
            cumulativeKm: priorKm + currentKm
        )
    }
}

private struct ReplayFrameLayout {
    let size: CGSize
    let earthRect: CGRect

    init(size: CGSize) {
        self.size = size
        let diameter = min(size.width * 0.86, 620)
        let origin = CGPoint(
            x: (size.width - diameter) / 2,
            y: (size.height - diameter) / 2 - 20
        )
        earthRect = CGRect(origin: origin, size: CGSize(width: diameter, height: diameter))
    }
}

private struct ReplayPalette {
    let spaceBlack = UIColor(red: 0.020, green: 0.031, blue: 0.078, alpha: 1)
    let brass = UIColor(red: 0.788, green: 0.635, blue: 0.153, alpha: 1)
    let brightGold = UIColor(red: 0.961, green: 0.816, blue: 0.380, alpha: 1)
    let cream = UIColor(red: 0.961, green: 0.937, blue: 0.894, alpha: 1)
}

private struct ReplayMapProjector {
    let imageSize: CGSize
    let circleRect: CGRect
    let pointForCoordinate: ((CLLocationCoordinate2D) -> CGPoint)?
    let minLat: Double
    let maxLat: Double
    let minLon: Double
    let maxLon: Double

    init(
        capture: ReplayMapCapture,
        circleRect: CGRect,
        fallbackCoordinates: [CLLocationCoordinate2D]
    ) {
        self.imageSize = capture.imageSize
        self.circleRect = circleRect
        self.pointForCoordinate = capture.pointForCoordinate

        if let first = fallbackCoordinates.first {
            var loLat = first.latitude
            var hiLat = first.latitude
            var loLon = first.longitude
            var hiLon = first.longitude
            for c in fallbackCoordinates.dropFirst() {
                loLat = min(loLat, c.latitude)
                hiLat = max(hiLat, c.latitude)
                loLon = min(loLon, c.longitude)
                hiLon = max(hiLon, c.longitude)
            }
            let latPad = max((hiLat - loLat) * 0.2, 4)
            let lonPad = max((hiLon - loLon) * 0.2, 4)
            minLat = loLat - latPad
            maxLat = hiLat + latPad
            minLon = loLon - lonPad
            maxLon = hiLon + lonPad
        } else {
            minLat = -40
            maxLat = 70
            minLon = -40
            maxLon = 140
        }
    }

    func point(for coordinate: CLLocationCoordinate2D) -> CGPoint {
        if let pointForCoordinate {
            return mapImagePoint(pointForCoordinate(coordinate))
        }
        return projectEquirectangular(coordinate)
    }

    func points(for coordinates: [CLLocationCoordinate2D]) -> [CGPoint] {
        coordinates.map { point(for: $0) }
    }

    private func mapImagePoint(_ imagePoint: CGPoint) -> CGPoint {
        guard imageSize.width > 0, imageSize.height > 0 else { return .zero }
        let u = imagePoint.x / imageSize.width
        let v = imagePoint.y / imageSize.height
        return CGPoint(
            x: circleRect.minX + u * circleRect.width,
            y: circleRect.minY + v * circleRect.height
        )
    }

    private func projectEquirectangular(_ c: CLLocationCoordinate2D) -> CGPoint {
        let latSpan = max(maxLat - minLat, 0.001)
        let lonSpan = max(maxLon - minLon, 0.001)
        let u = (c.longitude - minLon) / lonSpan
        let v = 1 - (c.latitude - minLat) / latSpan
        return CGPoint(
            x: circleRect.minX + CGFloat(u) * circleRect.width,
            y: circleRect.minY + CGFloat(v) * circleRect.height
        )
    }
}

private struct ReplaySeededGenerator: RandomNumberGenerator {
    private var state: UInt64

    init(seed: UInt64) {
        state = seed == 0 ? 0xDEADBEEF : seed
    }

    mutating func next() -> UInt64 {
        state &+= 0x9E3779B97F4A7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58476D1CE4E5B9
        z = (z ^ (z >> 27)) &* 0x94D049BB133111EB
        return z ^ (z >> 31)
    }
}
