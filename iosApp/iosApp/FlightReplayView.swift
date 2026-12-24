import MapKit
import Shared
import SwiftUI

/// Full-screen yearly flight replay: chronological legs with camera + airplane + trail.
struct FlightReplayView: View {
    let tickets: [FlightTicket]
    let routes: [FlightRoutePair]
    let yearLabel: String
    let countryCount: Int
    let formatKm: (Int) -> String
    let distanceKm: (FlightTicket) -> Int
    let onClose: () -> Void

    @State private var isPlaying = true
    @State private var legIndex = 0
    @State private var legProgress: Double = 0
    @State private var cameraToken = 0
    @State private var holdBetweenLegs = false
    @State private var loopTask: Task<Void, Never>?

    @State private var exportPhase: ExportPhase = .idle
    @State private var exportProgress: Double = 0
    @State private var exportedURL: URL?
    @State private var exportTask: Task<Void, Never>?
    @State private var exporter: ReplayVideoExporter?
    @State private var showShareSheet = false
    @State private var saveConfirmationVisible = false

    private let brass = Color(hex: "#C9A227")
    private let brightGold = Color(hex: "#F5D061")
    private let cream = Color(hex: "#F5EFE4")
    private let legDuration: TimeInterval = 4.2
    /// Brief pause at the destination before switching tickets.
    private let interLegHoldNanoseconds: UInt64 = 350_000_000
    /// Hold progress at 0 on the new leg while the chase camera glides (~0.85s + small buffer).
    private let interLegGlideNanoseconds: UInt64 = 900_000_000

    private enum ExportPhase: Equatable {
        case idle
        case exporting
        case ready
        case failed(String)
    }

    private var orderedTickets: [FlightTicket] {
        tickets.sorted { lhs, rhs in
            if lhs.flightDateIso == rhs.flightDateIso {
                return lhs.flightNumber < rhs.flightNumber
            }
            return lhs.flightDateIso < rhs.flightDateIso
        }
    }

    private var currentTicket: FlightTicket? {
        guard orderedTickets.indices.contains(legIndex) else { return nil }
        return orderedTickets[legIndex]
    }

    private var routeForCurrent: FlightRoutePair? {
        guard let ticket = currentTicket else { return nil }
        return routes.first {
            $0.originIata.uppercased() == ticket.originIata.uppercased()
                && $0.destinationIata.uppercased() == ticket.destinationIata.uppercased()
        }
    }

    private var replaySnapshot: FlightGlobeMapView.ReplayProgressSnapshot? {
        guard let ticket = currentTicket, let route = routeForCurrent else { return nil }
        return FlightGlobeMapView.ReplayProgressSnapshot(
            ticketId: ticket.id,
            progress: legProgress,
            origin: CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon),
            destination: CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon)
        )
    }

    private let spaceBlack = Color(hex: "#050814")

    var body: some View {
        ZStack {
            spaceBlack.ignoresSafeArea()

            FlightGlobeMapView(
                routes: routes,
                tickets: orderedTickets,
                selectedTicketId: currentTicket?.id,
                interactionMode: .replay,
                cameraToken: cameraToken,
                replayProgress: replaySnapshot,
                fadeInWhenReady: true
            )
            .ignoresSafeArea()
            .background(spaceBlack)
        }
        // Lock the root to screen bounds so updating counters can't push layout sideways.
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .overlay(alignment: .top) {
            topBar
                .frame(maxWidth: .infinity)
                .safeAreaPadding(.top)
        }
        .overlay(alignment: .bottom) {
            VStack(spacing: 0) {
                if let ticket = currentTicket {
                    flightHUD(ticket)
                } else {
                    emptyHUD
                }
                controls
            }
            .frame(maxWidth: .infinity)
            .safeAreaPadding(.bottom)
        }
        .overlay {
            exportOverlay
        }
        .sheet(isPresented: $showShareSheet) {
            if let exportedURL {
                ReplayShareSheet(url: exportedURL)
            }
        }
        .onAppear(perform: startReplay)
        .onDisappear {
            isPlaying = false
            loopTask?.cancel()
            loopTask = nil
            cancelExport(cleanupFile: true)
            if let exportedURL {
                try? FileManager.default.removeItem(at: exportedURL)
                self.exportedURL = nil
            }
            exportPhase = .idle
            saveConfirmationVisible = false
        }
    }

    private var topBar: some View {
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 2) {
                Text("Replay \(yearLabel)")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(.white)
                    .lineLimit(1)
                Text(progressCaption)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundStyle(.white.opacity(0.75))
                    .monospacedDigit()
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            Button(action: startExport) {
                Image(systemName: "square.and.arrow.up")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(cream)
                    .frame(width: 34, height: 34)
                    .background(Color.black.opacity(0.45), in: Circle())
                    .overlay(
                        Circle().stroke(brass.opacity(0.55), lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)
            .disabled(orderedTickets.isEmpty || exportPhase == .exporting)
            .opacity(orderedTickets.isEmpty ? 0.35 : 1)
            .accessibilityLabel("Export replay video")

            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(width: 34, height: 34)
                    .background(Color.black.opacity(0.45), in: Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Close replay")
        }
        .padding(.horizontal, 16)
        .padding(.top, 8)
        .frame(maxWidth: .infinity)
        // No animation on the header — digit updates must not slide the bar.
        .transaction { $0.animation = nil }
    }

    @ViewBuilder
    private var exportOverlay: some View {
        switch exportPhase {
        case .idle:
            EmptyView()
        case .exporting:
            ZStack {
                Color.black.opacity(0.55).ignoresSafeArea()
                VStack(spacing: 16) {
                    Text("Exporting replay… \(Int((exportProgress * 100).rounded()))%")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(cream)
                        .monospacedDigit()
                    ProgressView(value: exportProgress)
                        .tint(brass)
                        .frame(width: 220)
                    Button("Cancel") {
                        cancelExport(cleanupFile: true)
                    }
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(brightGold)
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 28)
                .padding(.vertical, 24)
                .background(spaceBlack.opacity(0.92), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .stroke(brass.opacity(0.45), lineWidth: 1)
                )
            }
            .transition(.opacity)
        case .ready:
            ZStack {
                Color.black.opacity(0.55).ignoresSafeArea()
                VStack(spacing: 18) {
                    if saveConfirmationVisible {
                        Label("Saved to Photos", systemImage: "checkmark.circle.fill")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(brightGold)
                    } else {
                        Text("Replay ready")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundStyle(cream)
                    }

                    Button(action: saveExportedVideo) {
                        Label("Save to Photos", systemImage: "photo")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(Color(hex: "#1F2A44"))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(brass, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                    }
                    .buttonStyle(.plain)

                    Button {
                        showShareSheet = true
                    } label: {
                        Label("Share Video", systemImage: "square.and.arrow.up")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(cream)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(
                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .stroke(brass.opacity(0.7), lineWidth: 1.2)
                            )
                    }
                    .buttonStyle(.plain)

                    Button("Done") {
                        dismissExportOverlay(cleanupFile: false)
                    }
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(.white.opacity(0.7))
                    .buttonStyle(.plain)
                    .padding(.top, 4)
                }
                .padding(.horizontal, 24)
                .padding(.vertical, 24)
                .frame(maxWidth: 300)
                .background(spaceBlack.opacity(0.94), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .stroke(brass.opacity(0.45), lineWidth: 1)
                )
            }
            .transition(.opacity)
        case let .failed(message):
            ZStack {
                Color.black.opacity(0.55).ignoresSafeArea()
                VStack(spacing: 14) {
                    Text("Export failed")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(cream)
                    Text(message)
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(.white.opacity(0.7))
                        .multilineTextAlignment(.center)
                    Button("Dismiss") {
                        dismissExportOverlay(cleanupFile: true)
                    }
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(brightGold)
                    .buttonStyle(.plain)
                }
                .padding(24)
                .background(spaceBlack.opacity(0.94), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .stroke(brass.opacity(0.45), lineWidth: 1)
                )
            }
        }
    }

    private var progressCaption: String {
        let n = orderedTickets.count
        guard n > 0 else { return "No flights" }
        let flightOrdinal = min(legIndex + 1, n)
        return "Flight \(flightOrdinal) of \(n) · \(formatKm(cumulativeKmDisplay)) km"
    }

    private var cumulativeKmDisplay: Int {
        let prior = orderedTickets.prefix(legIndex).reduce(0) { $0 + distanceKm($1) }
        let current = currentTicket.map { Int(Double(distanceKm($0)) * legProgress) } ?? 0
        return prior + current
    }

    private func flightHUD(_ ticket: FlightTicket) -> some View {
        VStack(spacing: 6) {
            if let airlineLine = FlightDisplayText.airlineFlightLine(
                airlineName: ticket.airlineName,
                airlineCode: ticket.airlineCode,
                flightNumber: ticket.flightNumber
            ) {
                Text(airlineLine)
                    .font(.system(size: 14, weight: .semibold))
                    .lineLimit(1)
            }
            Text(FlightDisplayText.joined(
                "\(ticket.originIata) → \(ticket.destinationIata)",
                ticket.flightDateIso
            ))
            .font(.system(size: 13, weight: .medium, design: .monospaced))
            .lineLimit(1)
        }
        .foregroundStyle(.white)
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .frame(maxWidth: .infinity)
        .background(Color.black.opacity(0.48), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(Color.white.opacity(0.14), lineWidth: 1)
        )
        .padding(.horizontal, 16)
        .padding(.bottom, 10)
        .transaction { $0.animation = nil }
    }

    private var emptyHUD: some View {
        Text("No flights to replay")
            .font(.system(size: 14, weight: .semibold))
            .foregroundStyle(.white.opacity(0.8))
            .padding(.bottom, 16)
    }

    private var controls: some View {
        VStack(spacing: 12) {
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.white.opacity(0.25))
                        .frame(height: 6)
                    Capsule()
                        .fill(brass)
                        .frame(width: max(6, geo.size.width * overallProgress), height: 6)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { value in
                            scrub(to: value.location.x / max(geo.size.width, 1))
                        }
                        .onEnded { value in
                            scrub(to: value.location.x / max(geo.size.width, 1))
                        }
                )
            }
            .frame(height: 28)
            .padding(.horizontal, 20)

            HStack(spacing: 28) {
                Button(action: previousLeg) {
                    Image(systemName: "backward.fill")
                        .font(.title3)
                        .foregroundStyle(.white)
                }
                .buttonStyle(.plain)
                .disabled(orderedTickets.isEmpty)
                .accessibilityLabel("Previous flight")

                Button(action: togglePlay) {
                    Image(systemName: isPlaying ? "pause.fill" : "play.fill")
                        .font(.title2)
                        .foregroundStyle(Color(hex: "#1F2A44"))
                        .frame(width: 58, height: 58)
                        .background(brass, in: Circle())
                }
                .buttonStyle(.plain)
                .disabled(orderedTickets.isEmpty)
                .accessibilityLabel(isPlaying ? "Pause" : "Play")

                Button(action: nextLeg) {
                    Image(systemName: "forward.fill")
                        .font(.title3)
                        .foregroundStyle(.white)
                }
                .buttonStyle(.plain)
                .disabled(orderedTickets.isEmpty)
                .accessibilityLabel("Next flight")
            }
            .padding(.bottom, 28)
        }
        .padding(.top, 4)
        .frame(maxWidth: .infinity)
        .background(
            LinearGradient(
                colors: [Color.black.opacity(0), Color.black.opacity(0.72)],
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea(edges: .bottom)
        )
    }

    private var overallProgress: Double {
        let n = orderedTickets.count
        guard n > 0 else { return 0 }
        return (Double(legIndex) + legProgress) / Double(n)
    }

    private func startReplay() {
        legIndex = 0
        legProgress = 0
        holdBetweenLegs = false
        cameraToken += 1
        isPlaying = !orderedTickets.isEmpty
        restartLoop()
    }

    private func restartLoop() {
        loopTask?.cancel()
        loopTask = Task { @MainActor in
            let delta = 1.0 / 30.0
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 33_333_333)
                if Task.isCancelled { break }
                tick(delta: delta)
            }
        }
    }

    private func tick(delta: TimeInterval) {
        guard isPlaying, !holdBetweenLegs, !orderedTickets.isEmpty else { return }
        let next = legProgress + (delta / legDuration)
        if next >= 1 {
            legProgress = 1
            if legIndex >= orderedTickets.count - 1 {
                isPlaying = false
                return
            }
            holdBetweenLegs = true
            Task { @MainActor in
                try? await Task.sleep(nanoseconds: interLegHoldNanoseconds)
                guard !Task.isCancelled else { return }
                // Switch ticket with progress held at 0; Coordinator display-link glides the camera.
                guard legIndex < orderedTickets.count - 1 else {
                    holdBetweenLegs = false
                    isPlaying = false
                    return
                }
                legIndex += 1
                legProgress = 0
                cameraToken += 1
                try? await Task.sleep(nanoseconds: interLegGlideNanoseconds)
                guard !Task.isCancelled else { return }
                holdBetweenLegs = false
                isPlaying = true
            }
            return
        }
        legProgress = next
    }

    private func advanceLeg() {
        guard legIndex < orderedTickets.count - 1 else {
            isPlaying = false
            return
        }
        legIndex += 1
        legProgress = 0
        cameraToken += 1
        isPlaying = true
    }

    private func togglePlay() {
        guard !orderedTickets.isEmpty else { return }
        if legProgress >= 1, legIndex >= orderedTickets.count - 1 {
            startReplay()
            return
        }
        isPlaying.toggle()
        if isPlaying, loopTask == nil {
            restartLoop()
        }
    }

    private func previousLeg() {
        guard !orderedTickets.isEmpty else { return }
        holdBetweenLegs = false
        if legProgress > 0.08 {
            legProgress = 0
        } else if legIndex > 0 {
            legIndex -= 1
            legProgress = 0
        } else {
            legProgress = 0
        }
        cameraToken += 1
    }

    private func nextLeg() {
        guard !orderedTickets.isEmpty else { return }
        holdBetweenLegs = false
        if legIndex >= orderedTickets.count - 1 {
            legProgress = 1
            isPlaying = false
            return
        }
        legIndex += 1
        legProgress = 0
        cameraToken += 1
    }

    /// Map overall timeline fraction → leg index + in-leg progress; camera chase catches up via progress jumps.
    private func scrub(to fraction: Double) {
        let n = orderedTickets.count
        guard n > 0 else { return }
        holdBetweenLegs = false
        let clamped = min(max(fraction, 0), 1)
        let scaled = clamped * Double(n)
        let index = min(Int(floor(scaled)), n - 1)
        let progress = min(max(scaled - Double(index), 0), 1)
        let legChanged = index != legIndex
        legIndex = index
        legProgress = progress
        if legChanged {
            cameraToken += 1
        }
        // Pause while scrubbing so chase camera isn't fighting playback.
        isPlaying = false
    }

    // MARK: - Video export

    private func startExport() {
        guard !orderedTickets.isEmpty, exportPhase != .exporting else { return }
        isPlaying = false
        saveConfirmationVisible = false
        exportProgress = 0
        exportPhase = .exporting

        if let old = exportedURL {
            try? FileManager.default.removeItem(at: old)
            exportedURL = nil
        }

        let activeExporter = ReplayVideoExporter()
        exporter = activeExporter
        let formatKmHandler = formatKm
        let distanceKmHandler = distanceKm
        let input = ReplayVideoExporter.Input(
            tickets: orderedTickets,
            routes: routes,
            yearLabel: yearLabel,
            countryCount: countryCount,
            formatKm: { formatKmHandler($0) },
            distanceKm: { distanceKmHandler($0) }
        )

        exportTask?.cancel()
        exportTask = Task { @MainActor in
            do {
                let url = try await activeExporter.export(input: input) { value in
                    exportProgress = value
                }
                guard !Task.isCancelled else {
                    try? FileManager.default.removeItem(at: url)
                    return
                }
                exportedURL = url
                exportPhase = .ready
                exporter = nil
            } catch is CancellationError {
                exportPhase = .idle
                exporter = nil
            } catch let error as ReplayVideoExporter.ExportError where error == .cancelled {
                exportPhase = .idle
                exporter = nil
            } catch {
                exportPhase = .failed(error.localizedDescription)
                exporter = nil
            }
        }
    }

    private func cancelExport(cleanupFile: Bool) {
        exportTask?.cancel()
        exportTask = nil
        exporter?.cancel()
        exporter = nil
        if cleanupFile, let exportedURL {
            try? FileManager.default.removeItem(at: exportedURL)
            self.exportedURL = nil
        }
        if exportPhase == .exporting {
            exportPhase = .idle
        }
        exportProgress = 0
    }

    private func dismissExportOverlay(cleanupFile: Bool) {
        if cleanupFile, let exportedURL {
            try? FileManager.default.removeItem(at: exportedURL)
            self.exportedURL = nil
        }
        saveConfirmationVisible = false
        exportPhase = .idle
        exportProgress = 0
    }

    private func saveExportedVideo() {
        guard let exportedURL else { return }
        Task { @MainActor in
            do {
                try await ReplayVideoLibrary.saveToPhotos(url: exportedURL)
                withAnimation(.easeInOut(duration: 0.2)) {
                    saveConfirmationVisible = true
                }
            } catch {
                exportPhase = .failed(error.localizedDescription)
            }
        }
    }
}
