import CoreImage
import CoreImage.CIFilterBuiltins
import MapKit
import Shared
import SwiftUI
import UIKit

// MARK: - Template identity

enum ShareCardTemplateKind: Int, CaseIterable, Identifiable {
    case darkGlobePoster = 0
    case passportStampCollage = 1
    case vintageBoardingPass = 2

    var id: Int { rawValue }

    var displayName: String {
        switch self {
        case .darkGlobePoster: return "Globe Poster"
        case .passportStampCollage: return "Stamp Collage"
        case .vintageBoardingPass: return "Boarding Pass"
        }
    }
}

// MARK: - Card shell (fixed 9:16)

struct ShareCardCanvas<Content: View>: View {
    @ViewBuilder var content: () -> Content

    var body: some View {
        content()
            .frame(
                width: InstagramStoriesSharer.cardLogicalSize.width,
                height: InstagramStoriesSharer.cardLogicalSize.height
            )
            .clipped()
    }
}

struct ShareCardTemplateView: View {
    let kind: ShareCardTemplateKind
    let stats: FlightSummaryStats
    var globeSnapshot: UIImage? = nil

    var body: some View {
        ShareCardCanvas {
            switch kind {
            case .darkGlobePoster:
                DarkGlobePosterCard(stats: stats, globeSnapshot: globeSnapshot)
            case .passportStampCollage:
                PassportStampCollageCard(stats: stats, globeSnapshot: globeSnapshot)
            case .vintageBoardingPass:
                VintageBoardingPassCard(stats: stats, globeSnapshot: globeSnapshot)
            }
        }
    }
}

/// Fits a logical 360×640 card into the available carousel slot without clipping.
struct ScaledShareCardPreview: View {
    let kind: ShareCardTemplateKind
    let stats: FlightSummaryStats
    var globeSnapshot: UIImage? = nil

    private let logicalWidth: CGFloat = InstagramStoriesSharer.cardLogicalSize.width
    private let logicalHeight: CGFloat = InstagramStoriesSharer.cardLogicalSize.height

    var body: some View {
        GeometryReader { geo in
            // Leave a little vertical slack so the year + template pill bars
            // on FlightSummaryReportView never clip the 9:16 preview on
            // compact phones (e.g. iPhone 16 Pro 402×874).
            let scale = min(
                (geo.size.width - 28) / logicalWidth,
                (geo.size.height - 12) / logicalHeight,
                1.0
            )
            let scaledWidth = logicalWidth * scale
            let scaledHeight = logicalHeight * scale

            ShareCardTemplateView(kind: kind, stats: stats, globeSnapshot: globeSnapshot)
                .frame(width: logicalWidth, height: logicalHeight)
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                        .stroke(Color(hex: "#C9A227").opacity(0.35), lineWidth: 1)
                )
                .shadow(color: .black.opacity(0.35), radius: 16, y: 8)
                .scaleEffect(scale)
                .frame(width: scaledWidth, height: scaledHeight)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
        }
    }
}

// MARK: - Template 1 · Dark Globe Poster

private struct DarkGlobePosterCard: View {
    let stats: FlightSummaryStats
    var globeSnapshot: UIImage? = nil

    private let spaceBlack = Color(hex: "#050814")
    private let brass = Color(hex: "#C9A227")
    private let brightGold = Color(hex: "#F5D061")

    var body: some View {
        ZStack {
            spaceBlack

            RadialGradient(
                colors: [
                    Color(red: 0.12, green: 0.18, blue: 0.36).opacity(0.55),
                    Color.clear
                ],
                center: .init(x: 0.5, y: 0.32),
                startRadius: 20,
                endRadius: 220
            )

            BrassCornerFrame()
                .stroke(brass.opacity(0.75), lineWidth: 1.2)
                .padding(14)

            VStack(spacing: 0) {
                Text("STAMPBOOK · \(stats.yearLabel) IN THE AIR")
                    .font(.system(size: 11, weight: .semibold, design: .monospaced))
                    .tracking(1.4)
                    .foregroundStyle(brass)
                    .padding(.top, 28)

                ShareCardGlobeGraphic(routes: stats.routes, style: .poster, globeSnapshot: globeSnapshot)
                    .frame(width: 250, height: 250)
                    .padding(.top, 18)

                Spacer(minLength: 8)

                Text("\(stats.formattedTotalKm) KM")
                    .font(.system(size: 44, weight: .bold, design: .serif))
                    .foregroundStyle(.white)
                    .minimumScaleFactor(0.7)
                    .lineLimit(1)
                    .padding(.horizontal, 24)

                Text("\(stats.earthOrbits) AROUND EARTH")
                    .font(.system(size: 13, weight: .semibold, design: .monospaced))
                    .tracking(1.6)
                    .foregroundStyle(brightGold)
                    .padding(.top, 4)

                HStack(spacing: 0) {
                    posterStat(value: "\(stats.countriesCount)", label: "COUNTRIES")
                    posterDivider
                    posterStat(value: "\(stats.flightsCount)", label: "FLIGHTS")
                    posterDivider
                    posterStat(value: "\(stats.estimatedHours)", label: "HRS")
                }
                .padding(.horizontal, 22)
                .padding(.top, 18)

                VStack(alignment: .leading, spacing: 6) {
                    labeledRow(title: "TOP ROUTE", value: stats.topRoute)
                    labeledRow(title: "FARTHEST", value: shortLongest(stats.longestFlight))
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .fill(Color.white.opacity(0.08))
                )
                .overlay(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(Color.white.opacity(0.12), lineWidth: 1)
                )
                .padding(.horizontal, 22)
                .padding(.top, 14)

                StampbookPassportBadge()
                    .padding(.top, 16)
                    .padding(.bottom, 22)
            }
        }
    }

    private var posterDivider: some View {
        Rectangle()
            .fill(brass.opacity(0.35))
            .frame(width: 1, height: 34)
    }

    private func posterStat(value: String, label: String) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 20, weight: .bold, design: .serif))
                .foregroundStyle(.white)
            Text(label)
                .font(.system(size: 9, weight: .semibold, design: .monospaced))
                .tracking(0.8)
                .foregroundStyle(brass.opacity(0.9))
        }
        .frame(maxWidth: .infinity)
    }

    private func labeledRow(title: String, value: String) -> some View {
        HStack(alignment: .firstTextBaseline) {
            Text(title)
                .font(.system(size: 9, weight: .bold, design: .monospaced))
                .foregroundStyle(brass.opacity(0.85))
            Spacer(minLength: 8)
            Text(value)
                .font(.system(size: 12, weight: .semibold, design: .monospaced))
                .foregroundStyle(.white)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
    }

    private func shortLongest(_ value: String) -> String {
        // Prefer "ORIGIN ✈ DEST" without the km suffix when space is tight.
        if let range = value.range(of: " · ") {
            return String(value[..<range.lowerBound])
        }
        return value
    }
}

private struct BrassCornerFrame: Shape {
    func path(in rect: CGRect) -> Path {
        let inset: CGFloat = 0
        let arm: CGFloat = 22
        var path = Path()
        let corners: [(CGPoint, CGPoint, CGPoint)] = [
            (CGPoint(x: rect.minX + inset, y: rect.minY + inset + arm),
             CGPoint(x: rect.minX + inset, y: rect.minY + inset),
             CGPoint(x: rect.minX + inset + arm, y: rect.minY + inset)),
            (CGPoint(x: rect.maxX - inset - arm, y: rect.minY + inset),
             CGPoint(x: rect.maxX - inset, y: rect.minY + inset),
             CGPoint(x: rect.maxX - inset, y: rect.minY + inset + arm)),
            (CGPoint(x: rect.maxX - inset, y: rect.maxY - inset - arm),
             CGPoint(x: rect.maxX - inset, y: rect.maxY - inset),
             CGPoint(x: rect.maxX - inset - arm, y: rect.maxY - inset)),
            (CGPoint(x: rect.minX + inset + arm, y: rect.maxY - inset),
             CGPoint(x: rect.minX + inset, y: rect.maxY - inset),
             CGPoint(x: rect.minX + inset, y: rect.maxY - inset - arm)),
        ]
        for (a, b, c) in corners {
            path.move(to: a)
            path.addLine(to: b)
            path.addLine(to: c)
        }
        return path
    }
}

private struct StampbookPassportBadge: View {
    var body: some View {
        Text("STAMPBOOK")
            .font(.system(size: 10, weight: .bold, design: .serif))
            .tracking(2.4)
            .foregroundStyle(Color(hex: "#F5D061"))
            .padding(.horizontal, 12)
            .padding(.vertical, 6)
            .overlay(
                RoundedRectangle(cornerRadius: 4, style: .continuous)
                    .stroke(Color(hex: "#C9A227").opacity(0.7), lineWidth: 1)
            )
    }
}

// MARK: - Template 2 · Passport Stamp Collage

private struct PassportStampCollageCard: View {
    let stats: FlightSummaryStats
    var globeSnapshot: UIImage? = nil

    private let leather = Color(hex: "#1A2B4C")
    private let cream = Color(hex: "#F5EFE4")
    private let brass = Color(hex: "#C9A227")
    private let ink = Color(hex: "#1F2A44")

    private let collageRotations: [Double] = [-4.2, 3.1, -2.4, 4.8, -5.0, 2.0, -3.6, 5.0]

    var body: some View {
        ZStack {
            leather

            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(cream)
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .strokeBorder(style: StrokeStyle(lineWidth: 1.2, dash: [3, 4]))
                        .foregroundStyle(brass.opacity(0.55))
                        .padding(7)
                )
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .stroke(brass.opacity(0.35), lineWidth: 1)
                        .padding(3)
                )
                .overlay { GuillocheBackground().opacity(0.18) }
                .padding(16)

            VStack(spacing: 0) {
                Text("\(stats.yearLabel) PASSPORT REPORT")
                    .font(.system(size: 16, weight: .bold, design: .serif))
                    .foregroundStyle(ink)
                    .padding(.top, 34)

                Text("\(stats.countriesCount) COUNTRIES · \(stats.flightsCount) FLIGHTS · \(stats.formattedTotalKm) KM")
                    .font(.system(size: 9, weight: .bold, design: .monospaced))
                    .tracking(0.6)
                    .foregroundStyle(cream)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .background(ink, in: Capsule())
                    .overlay(Capsule().stroke(brass.opacity(0.7), lineWidth: 1))
                    .padding(.top, 10)

                stampGrid
                    .padding(.horizontal, 28)
                    .padding(.top, 16)
                    .frame(maxHeight: .infinity)

                HStack(spacing: 10) {
                    ShareCardGlobeGraphic(routes: stats.routes, style: .thumbnail, globeSnapshot: globeSnapshot)
                        .frame(width: 54, height: 54)
                        .clipShape(Circle())
                        .overlay(Circle().stroke(brass.opacity(0.7), lineWidth: 1))

                    VStack(alignment: .leading, spacing: 3) {
                        Text("MOST VISITED: \(stats.mostVisitedCity)")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundStyle(cream)
                            .lineLimit(1)
                            .minimumScaleFactor(0.7)
                        Text("\(stats.earthOrbits) AROUND EARTH")
                            .font(.system(size: 10, weight: .semibold, design: .monospaced))
                            .foregroundStyle(brass)
                    }
                    Spacer(minLength: 0)
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 10)
                .background(Color(hex: "#1A2B4C").opacity(0.92), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                .padding(.horizontal, 28)

                Text("STAMPBOOK")
                    .font(.system(size: 11, weight: .bold, design: .serif))
                    .tracking(2.2)
                    .foregroundStyle(brass)
                    .padding(.top, 12)
                    .padding(.bottom, 28)
            }
        }
    }

    @ViewBuilder
    private var stampGrid: some View {
        let stamps = stats.stampsForReport
        if stamps.isEmpty {
            VStack(spacing: 8) {
                Image(systemName: "rectangle.dashed")
                    .font(.system(size: 28, weight: .light))
                    .foregroundStyle(ink.opacity(0.35))
                Text("No stamps yet")
                    .font(.system(size: 13, weight: .medium, design: .serif))
                    .foregroundStyle(ink.opacity(0.45))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else {
            let columns = [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)]
            LazyVGrid(columns: columns, spacing: 12) {
                ForEach(Array(stamps.enumerated()), id: \.element.id) { index, stamp in
                    // Cancel the badge's baked-in rotation, then apply a subtle collage tilt.
                    IllustratedStampBadge(stamp: stamp)
                        .rotationEffect(
                            .degrees(-stamp.rotationDeg + collageRotations[index % collageRotations.count])
                        )
                        .scaleEffect(0.92)
                        .frame(height: 108)
                }
            }
        }
    }
}

private struct GuillocheBackground: View {
    var body: some View {
        Canvas { context, size in
            let ink = Color(hex: "#1F2A44").opacity(0.35)
            for i in stride(from: 0.0, through: size.width + size.height, by: 14) {
                var path = Path()
                path.move(to: CGPoint(x: i, y: 0))
                path.addLine(to: CGPoint(x: 0, y: i))
                context.stroke(path, with: .color(ink), lineWidth: 0.5)
            }
            for i in stride(from: -size.height, through: size.width, by: 18) {
                var path = Path()
                path.move(to: CGPoint(x: i, y: 0))
                path.addLine(to: CGPoint(x: i + size.height, y: size.height))
                context.stroke(path, with: .color(ink.opacity(0.55)), lineWidth: 0.4)
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .padding(16)
        .allowsHitTesting(false)
    }
}

// MARK: - Template 3 · Vintage Boarding Pass Receipt

private struct VintageBoardingPassCard: View {
    let stats: FlightSummaryStats
    var globeSnapshot: UIImage? = nil

    private let navy = Color(hex: "#1A2B4C")
    private let cream = Color(hex: "#F5EFE4")
    private let brass = Color(hex: "#C9A227")
    private let ink = Color(hex: "#1F2A44")

    var body: some View {
        ZStack {
            navy

            VStack(spacing: 0) {
                ZStack {
                    Rectangle()
                        .fill(navy)
                    Text("STAMPBOOK AIRWAYS · \(stats.yearLabel) ANNUAL LOG")
                        .font(.system(size: 9, weight: .bold, design: .monospaced))
                        .tracking(1.1)
                        .foregroundStyle(brass)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                        .padding(.horizontal, 10)
                }
                .frame(height: 36)

                ShareCardGlobeGraphic(routes: stats.routes, style: .badge, globeSnapshot: globeSnapshot)
                    .frame(width: 88, height: 88)
                    .clipShape(Circle())
                    .overlay(Circle().stroke(brass, lineWidth: 1.5))
                    .padding(.top, 16)

                HStack(spacing: 18) {
                    boardStat(value: "\(stats.flightsCount)", label: "FLIGHTS")
                    boardStat(value: "\(stats.countriesCount)", label: "COUNTRIES")
                }
                .padding(.top, 14)

                LazyVGrid(
                    columns: [GridItem(.flexible()), GridItem(.flexible())],
                    spacing: 10
                ) {
                    manifestCell(title: "DISTANCE", value: "\(stats.formattedTotalKm) km")
                    manifestCell(title: "ORBITS", value: stats.earthOrbits)
                    manifestCell(title: "TOP ROUTE", value: stats.topRoute)
                    manifestCell(title: "LONGEST", value: shortRoute(stats.longestFlight))
                    manifestCell(title: "AIRPORTS", value: "\(stats.airportsCount)")
                    manifestCell(title: "HOURS", value: "\(stats.estimatedHours)")
                }
                .padding(.horizontal, 18)
                .padding(.top, 16)

                DashedPerforation()
                    .stroke(ink.opacity(0.35), style: StrokeStyle(lineWidth: 1, dash: [4, 4]))
                    .frame(height: 1)
                    .padding(.horizontal, 18)
                    .padding(.top, 18)

                ZStack(alignment: .bottomTrailing) {
                    VStack(spacing: 8) {
                        if let barcode = BarcodeImage.code128(
                            from: "STAMPBOOK-\(stats.yearLabel)-\(stats.flightsCount)"
                        ) {
                            Image(uiImage: barcode)
                                .resizable()
                                .interpolation(.none)
                                .scaledToFit()
                                .frame(height: 42)
                                .padding(.horizontal, 14)
                        }

                        Text("YEAR-IN-REVIEW · \(stats.yearLabel) · STAMPBOOK")
                            .font(.system(size: 9, weight: .semibold, design: .monospaced))
                            .foregroundStyle(ink.opacity(0.75))
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.top, 14)
                    .padding(.bottom, 22)

                    VerifiedInkStamp(year: stats.yearLabel)
                        .rotationEffect(.degrees(-18))
                        .offset(x: -12, y: -10)
                }
            }
            .padding(.bottom, 4)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(cream)
            .clipShape(TicketPassShape())
            .overlay(
                TicketPassShape()
                    .stroke(brass.opacity(0.25), lineWidth: 1)
            )
            .padding(.horizontal, 22)
            .padding(.vertical, 18)
            .shadow(color: .black.opacity(0.28), radius: 10, y: 4)
        }
    }

    private func boardStat(value: String, label: String) -> some View {
        VStack(spacing: 2) {
            Text(value)
                .font(.system(size: 28, weight: .bold, design: .serif))
                .foregroundStyle(ink)
            Text(label)
                .font(.system(size: 10, weight: .bold, design: .monospaced))
                .tracking(1.2)
                .foregroundStyle(ink.opacity(0.55))
        }
    }

    private func manifestCell(title: String, value: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.system(size: 8, weight: .bold, design: .monospaced))
                .foregroundStyle(ink.opacity(0.45))
            Text(value)
                .font(.system(size: 12, weight: .semibold, design: .monospaced))
                .foregroundStyle(ink)
                .lineLimit(1)
                .minimumScaleFactor(0.65)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 8)
        .padding(.vertical, 6)
        .background(Color.black.opacity(0.04), in: RoundedRectangle(cornerRadius: 6, style: .continuous))
    }

    private func shortRoute(_ value: String) -> String {
        if let range = value.range(of: " · ") {
            return String(value[..<range.lowerBound])
        }
        return value
    }
}

private struct TicketPassShape: Shape {
    func path(in rect: CGRect) -> Path {
        let notchRadius: CGFloat = 10
        var path = Path()
        path.move(to: CGPoint(x: rect.minX + 12, y: rect.minY))
        path.addLine(to: CGPoint(x: rect.maxX - 12, y: rect.minY))
        path.addQuadCurve(
            to: CGPoint(x: rect.maxX, y: rect.minY + 12),
            control: CGPoint(x: rect.maxX, y: rect.minY)
        )

        // Right side with mid notch
        let midY = rect.midY
        path.addLine(to: CGPoint(x: rect.maxX, y: midY - notchRadius))
        path.addArc(
            center: CGPoint(x: rect.maxX, y: midY),
            radius: notchRadius,
            startAngle: .degrees(-90),
            endAngle: .degrees(90),
            clockwise: true
        )
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY - 12))
        path.addQuadCurve(
            to: CGPoint(x: rect.maxX - 12, y: rect.maxY),
            control: CGPoint(x: rect.maxX, y: rect.maxY)
        )
        path.addLine(to: CGPoint(x: rect.minX + 12, y: rect.maxY))
        path.addQuadCurve(
            to: CGPoint(x: rect.minX, y: rect.maxY - 12),
            control: CGPoint(x: rect.minX, y: rect.maxY)
        )

        // Left side with mid notch
        path.addLine(to: CGPoint(x: rect.minX, y: midY + notchRadius))
        path.addArc(
            center: CGPoint(x: rect.minX, y: midY),
            radius: notchRadius,
            startAngle: .degrees(90),
            endAngle: .degrees(-90),
            clockwise: true
        )
        path.addLine(to: CGPoint(x: rect.minX, y: rect.minY + 12))
        path.addQuadCurve(
            to: CGPoint(x: rect.minX + 12, y: rect.minY),
            control: CGPoint(x: rect.minX, y: rect.minY)
        )
        path.closeSubpath()
        return path
    }
}

private struct DashedPerforation: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.minX, y: rect.midY))
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.midY))
        return path
    }
}

private struct VerifiedInkStamp: View {
    let year: String

    var body: some View {
        ZStack {
            Circle()
                .strokeBorder(Color.red.opacity(0.72), lineWidth: 2.2)
                .frame(width: 64, height: 64)
            Circle()
                .strokeBorder(Color.red.opacity(0.45), lineWidth: 1)
                .frame(width: 54, height: 54)
            VStack(spacing: 1) {
                Text("VERIFIED")
                    .font(.system(size: 8, weight: .heavy, design: .monospaced))
                Text(year)
                    .font(.system(size: 10, weight: .bold, design: .monospaced))
            }
            .foregroundStyle(Color.red.opacity(0.75))
        }
        .opacity(0.85)
    }
}

enum BarcodeImage {
    static func code128(from string: String) -> UIImage? {
        let filter = CIFilter.code128BarcodeGenerator()
        filter.message = Data(string.utf8)
        filter.quietSpace = 4
        guard let output = filter.outputImage else { return nil }
        let scaled = output.transformed(by: CGAffineTransform(scaleX: 6, y: 6))
        let context = CIContext()
        guard let cgImage = context.createCGImage(scaled, from: scaled.extent) else { return nil }
        return UIImage(cgImage: cgImage)
    }
}

// MARK: - Mini globe graphic (snapshot + Canvas fallback)

enum ShareCardGlobeStyle: CaseIterable {
    case poster
    case thumbnail
    case badge
}

struct ShareCardGlobeGraphic: View {
    let routes: [FlightRoutePair]
    var style: ShareCardGlobeStyle = .poster
    /// Preloaded satellite imagery from the report view / export path. Never blank — Canvas fallback shows until ready.
    var globeSnapshot: UIImage? = nil

    var body: some View {
        ZStack {
            VectorEarthFallback(routes: routes, style: style)
            if let globeSnapshot {
                Image(uiImage: globeSnapshot)
                    .resizable()
                    .scaledToFill()
                    .clipShape(Circle())
                    .overlay {
                        CanvasArcsOverlay(routes: routes, style: style)
                    }
                    .transition(.opacity)
            }
        }
        .clipShape(Circle())
    }
}

private struct CanvasArcsOverlay: View {
    let routes: [FlightRoutePair]
    let style: ShareCardGlobeStyle

    var body: some View {
        Canvas { context, size in
            let brass = Color(hex: "#C9A227")
            let gold = Color(hex: "#F5D061")
            for route in routes.prefix(12) {
                let origin = project(lat: route.originLat, lon: route.originLon, in: size)
                let dest = project(lat: route.destLat, lon: route.destLon, in: size)
                var arc = Path()
                arc.move(to: origin)
                let mid = CGPoint(
                    x: (origin.x + dest.x) / 2,
                    y: min(origin.y, dest.y) - size.height * 0.12
                )
                arc.addQuadCurve(to: dest, control: mid)
                context.stroke(
                    arc,
                    with: .color(gold.opacity(style == .poster ? 0.9 : 0.75)),
                    style: StrokeStyle(lineWidth: style == .poster ? 1.6 : 1.1, lineCap: .round)
                )
                let dot: CGFloat = style == .poster ? 3.2 : 2.2
                context.fill(Path(ellipseIn: CGRect(x: origin.x - dot / 2, y: origin.y - dot / 2, width: dot, height: dot)), with: .color(brass))
                context.fill(Path(ellipseIn: CGRect(x: dest.x - dot / 2, y: dest.y - dot / 2, width: dot, height: dot)), with: .color(gold))
            }
        }
        .allowsHitTesting(false)
    }

    private func project(lat: Double, lon: Double, in size: CGSize) -> CGPoint {
        // Equirectangular projection into the circular globe bounds.
        let x = (lon + 180) / 360 * size.width
        let y = (90 - lat) / 180 * size.height
        return CGPoint(x: x, y: y)
    }
}

private struct VectorEarthFallback: View {
    let routes: [FlightRoutePair]
    let style: ShareCardGlobeStyle

    var body: some View {
        Canvas { context, size in
            let ocean = Color(hex: "#0B1C38")
            let land = Color(hex: "#1F3A5F")
            let brass = Color(hex: "#C9A227")
            let gold = Color(hex: "#F5D061")

            let rect = CGRect(origin: .zero, size: size)
            context.fill(Path(ellipseIn: rect), with: .color(ocean))

            // Soft land bands — readable instantly, never blank.
            for band in Self.landBands {
                let bandRect = CGRect(
                    x: band.x * size.width,
                    y: band.y * size.height,
                    width: band.w * size.width,
                    height: band.h * size.height
                )
                context.fill(
                    Path(ellipseIn: bandRect),
                    with: .color(land.opacity(0.85))
                )
            }

            // Latitude / longitude grid
            for i in 1..<4 {
                let y = size.height * CGFloat(i) / 4
                var lat = Path()
                lat.move(to: CGPoint(x: 0, y: y))
                lat.addLine(to: CGPoint(x: size.width, y: y))
                context.stroke(lat, with: .color(Color.white.opacity(0.08)), lineWidth: 0.6)

                let x = size.width * CGFloat(i) / 4
                var lon = Path()
                lon.move(to: CGPoint(x: x, y: 0))
                lon.addLine(to: CGPoint(x: x, y: size.height))
                context.stroke(lon, with: .color(Color.white.opacity(0.08)), lineWidth: 0.6)
            }

            context.stroke(
                Path(ellipseIn: rect.insetBy(dx: 1, dy: 1)),
                with: .color(brass.opacity(0.55)),
                lineWidth: style == .poster ? 1.4 : 1
            )

            for route in routes.prefix(12) {
                let origin = project(lat: route.originLat, lon: route.originLon, in: size)
                let dest = project(lat: route.destLat, lon: route.destLon, in: size)
                var arc = Path()
                arc.move(to: origin)
                let mid = CGPoint(
                    x: (origin.x + dest.x) / 2,
                    y: min(origin.y, dest.y) - size.height * 0.12
                )
                arc.addQuadCurve(to: dest, control: mid)
                context.stroke(
                    arc,
                    with: .color(gold.opacity(0.85)),
                    style: StrokeStyle(lineWidth: style == .poster ? 1.5 : 1.1, lineCap: .round)
                )
                let dot: CGFloat = style == .poster ? 3.0 : 2.2
                context.fill(Path(ellipseIn: CGRect(x: origin.x - dot / 2, y: origin.y - dot / 2, width: dot, height: dot)), with: .color(brass))
                context.fill(Path(ellipseIn: CGRect(x: dest.x - dot / 2, y: dest.y - dot / 2, width: dot, height: dot)), with: .color(gold))
            }
        }
    }

    private static let landBands: [(x: CGFloat, y: CGFloat, w: CGFloat, h: CGFloat)] = [
        (0.08, 0.28, 0.22, 0.30), // Americas
        (0.42, 0.22, 0.20, 0.28), // Europe / Africa
        (0.58, 0.30, 0.28, 0.26), // Asia
        (0.72, 0.58, 0.16, 0.14), // Australia
    ]

    private func project(lat: Double, lon: Double, in size: CGSize) -> CGPoint {
        let x = (lon + 180) / 360 * size.width
        let y = (90 - lat) / 180 * size.height
        return CGPoint(x: x, y: y)
    }
}

enum ShareCardGlobeSnapshotter {
    /// Imagery cache keyed by route set. Public `cacheKey` also includes style for callers.
    private static var cache: [String: UIImage] = [:]
    private static var inFlight: [String: Task<UIImage?, Never>] = [:]
    private static let lock = NSLock()

    static func cacheKey(routes: [FlightRoutePair], style: ShareCardGlobeStyle = .poster) -> String {
        "\(routesKey(routes))#\(style)"
    }

    private static func routesKey(_ routes: [FlightRoutePair]) -> String {
        routes
            .map { "\($0.originIata)-\($0.destinationIata)-\($0.originLat)-\($0.destLon)" }
            .joined(separator: "|")
    }

    /// Returns a cached satellite image if one was already produced for this route set.
    static func cachedImage(for routes: [FlightRoutePair]) -> UIImage? {
        lock.lock()
        defer { lock.unlock() }
        return cache[routesKey(routes)]
    }

    static func snapshot(
        routes: [FlightRoutePair],
        style: ShareCardGlobeStyle = .poster
    ) async -> UIImage? {
        // Imagery is style-independent; style is only part of the public cache key.
        _ = style
        let key = routesKey(routes)

        lock.lock()
        if let cached = cache[key] {
            lock.unlock()
            return cached
        }
        if let existing = inFlight[key] {
            lock.unlock()
            return await existing.value
        }
        let task = Task<UIImage?, Never> {
            await renderSnapshot(routes: routes)
        }
        inFlight[key] = task
        lock.unlock()

        let image = await task.value
        lock.lock()
        inFlight[key] = nil
        if let image {
            cache[key] = image
        }
        lock.unlock()
        return image
    }

    private static func renderSnapshot(routes: [FlightRoutePair]) async -> UIImage? {
        await withCheckedContinuation { continuation in
            let options = MKMapSnapshotter.Options()
            options.preferredConfiguration = MKImageryMapConfiguration()
            options.size = CGSize(width: 512, height: 512)
            options.scale = 2

            let coords = routes.flatMap { route -> [CLLocationCoordinate2D] in
                [
                    CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon),
                    CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon),
                ]
            }
            if coords.isEmpty {
                options.camera = MKMapCamera(
                    lookingAtCenter: CLLocationCoordinate2D(latitude: 20, longitude: 80),
                    fromDistance: 18_000_000,
                    pitch: 0,
                    heading: 0
                )
            } else {
                options.camera = FlightGlobeCamera.cameraFraming(
                    coordinates: coords,
                    pitch: 0,
                    distanceMultiplier: 2.1,
                    minimumDistance: 10_000_000
                )
            }

            let snapshotter = MKMapSnapshotter(options: options)
            snapshotter.start { snapshot, _ in
                continuation.resume(returning: snapshot?.image)
            }
        }
    }
}

