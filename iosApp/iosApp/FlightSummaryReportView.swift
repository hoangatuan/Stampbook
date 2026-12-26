import Shared
import SwiftUI
import UIKit

/// Full-screen year / all-time flight summary with 3 swipeable 9:16 share cards.
struct FlightSummaryReportView: View {
    /// Every ticket the user has (not pre-filtered by the Tickets year chip).
    let allTickets: [FlightTicket]
    /// `nil` (or `"All"`) seeds All-Time; otherwise a year like `"2026"`.
    let initialYearFilter: String?
    /// Full stamp book — filtered in-sheet to match the selected year.
    let allStamps: [PassportStamp]
    let onClose: () -> Void

    @EnvironmentObject private var store: StampbookStore

    @State private var selectedYearFilter: String
    @State private var selectedTemplate: ShareCardTemplateKind = .darkGlobePoster
    @State private var statusMessage: String?
    @State private var sharePayload: SharePayload?
    @State private var isExporting = false
    /// On-screen / export globe for the currently selected year.
    @State private var globeSnapshot: UIImage?
    /// Per-year satellite snapshots so switching years is instant after first load.
    @State private var globeSnapshotByYear: [String: UIImage] = [:]

    private let cream = Color(hex: "#F5EFE4")
    private let ink = Color(hex: "#1F2A44")
    private let brass = Color(hex: "#C9A227")
    private let brightGold = Color(hex: "#F5D061")
    private let spaceBlack = Color(hex: "#050814")

    init(
        allTickets: [FlightTicket],
        initialYearFilter: String?,
        allStamps: [PassportStamp],
        onClose: @escaping () -> Void
    ) {
        self.allTickets = allTickets
        self.initialYearFilter = initialYearFilter
        self.allStamps = allStamps
        self.onClose = onClose
        _selectedYearFilter = State(initialValue: Self.normalizedYearFilter(initialYearFilter))
    }

    /// `All` plus every distinct flight year, newest first (even when only one year exists).
    private var yearOptions: [String] {
        let years = store.sdk.availableFlightYears(tickets: allTickets).map { year in
            Int(truncating: year as NSNumber)
        }
        return ["All"] + years.map(String.init)
    }

    private var filteredTickets: [FlightTicket] {
        store.sdk.filterTicketsByYear(tickets: allTickets, yearFilter: selectedYearFilter)
    }

    private var filteredRoutes: [FlightRoutePair] {
        Array(
            store.sdk.ticketStatsForYear(
                tickets: allTickets,
                yearFilter: selectedYearFilter
            ).routes
        )
    }

    private var filteredStamps: [PassportStamp] {
        let tickets = filteredTickets
        let ticketIds = Set(tickets.map(\.id))
        let destinations = Set(
            tickets.map {
                $0.destinationIata.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
            }
        )
        let filtered = allStamps.filter { stamp in
            if let ticketId = stamp.ticketId, ticketIds.contains(ticketId) { return true }
            return destinations.contains(stamp.airportIata.uppercased())
        }
        if filtered.isEmpty && isAllTimeSelected {
            return allStamps
        }
        return filtered
    }

    private var isAllTimeSelected: Bool {
        selectedYearFilter.caseInsensitiveCompare("All") == .orderedSame
    }

    private var yearCacheKey: String {
        isAllTimeSelected ? "all" : selectedYearFilter
    }

    private var stats: FlightSummaryStats {
        FlightSummaryStats.compute(
            yearFilter: selectedYearFilter,
            tickets: filteredTickets,
            stamps: filteredStamps,
            routes: filteredRoutes,
            airportLookup: { store.sdk.airport(iata: $0) },
            cityLookup: { store.cityForAirport($0) },
            distanceKm: { store.flightDistanceKm(origin: $0, destination: $1) },
            formatKm: { store.formatKm($0) }
        )
    }

    var body: some View {
        ZStack {
            spaceBlack.ignoresSafeArea()

            VStack(spacing: 0) {
                topBar

                yearSelectorPills
                    .padding(.top, 8)
                    .padding(.bottom, 2)

                templatePills
                    .padding(.top, 6)

                VStack(spacing: 8) {
                    TabView(selection: $selectedTemplate) {
                        ForEach(ShareCardTemplateKind.allCases) { kind in
                            ScaledShareCardPreview(
                                kind: kind,
                                stats: stats,
                                globeSnapshot: globeSnapshot
                            )
                            .tag(kind)
                        }
                    }
                    .tabViewStyle(.page(indexDisplayMode: .never))
                    .frame(maxWidth: .infinity, maxHeight: .infinity)

                    pageIndicatorDots
                }
                .frame(maxHeight: .infinity)
                .padding(.top, 4)

                actionButtons
                    .padding(.horizontal, 20)
                    .padding(.bottom, 8)
                    .padding(.top, 2)

                if let statusMessage {
                    Text(statusMessage)
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(brightGold)
                        .padding(.bottom, 14)
                        .transition(.opacity.combined(with: .move(edge: .bottom)))
                } else {
                    Color.clear.frame(height: 14)
                }
            }
        }
        .task(id: yearCacheKey) {
            await loadGlobeSnapshot(for: yearCacheKey)
        }
        .sheet(item: $sharePayload) { payload in
            SystemShareSheet(items: [payload.image]) {
                sharePayload = nil
            }
        }
    }

    private var topBar: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text("Flight Report")
                    .font(.system(size: 22, weight: .semibold, design: .serif))
                    .foregroundStyle(.white)
                Text("\(stats.yearLabel) FLIGHT SUMMARY")
                    .font(.system(size: 11, weight: .semibold, design: .monospaced))
                    .foregroundStyle(brass)
                    .lineLimit(1)
                    .minimumScaleFactor(0.85)
            }
            Spacer()
            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(width: 34, height: 34)
                    .background(Color.white.opacity(0.12), in: Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Close report")
        }
        .padding(.horizontal, 20)
        .padding(.top, 10)
    }

    private var yearSelectorPills: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(yearOptions, id: \.self) { option in
                    let selected = option == selectedYearFilter
                    Button {
                        guard option != selectedYearFilter else { return }
                        withAnimation(.easeInOut(duration: 0.2)) {
                            selectedYearFilter = option
                            // Show cached globe immediately when available; otherwise clear
                            // so Canvas fallback appears until the new year's snapshot lands.
                            globeSnapshot = globeSnapshotByYear[Self.cacheKey(for: option)]
                        }
                    } label: {
                        Text(option)
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(selected ? ink : Color.white.opacity(0.78))
                            .padding(.horizontal, 14)
                            .padding(.vertical, 6)
                            .background(selected ? brightGold : Color.white.opacity(0.08), in: Capsule())
                            .overlay(
                                Capsule()
                                    .stroke(selected ? brass : Color.white.opacity(0.14), lineWidth: 1)
                            )
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(option == "All" ? "All-Time summary" : "\(option) summary")
                    .accessibilityAddTraits(selected ? .isSelected : [])
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private var templatePills: some View {
        HStack(spacing: 8) {
            ForEach(ShareCardTemplateKind.allCases) { kind in
                let selected = kind == selectedTemplate
                Button {
                    withAnimation(.easeInOut(duration: 0.2)) {
                        selectedTemplate = kind
                    }
                } label: {
                    Text(kind.displayName)
                        .font(.system(size: 11, weight: .semibold))
                        .foregroundStyle(selected ? ink : Color.white.opacity(0.72))
                        .padding(.horizontal, 11)
                        .padding(.vertical, 6)
                        .background(selected ? cream : Color.white.opacity(0.08), in: Capsule())
                        .overlay(
                            Capsule()
                                .stroke(selected ? brass : Color.white.opacity(0.12), lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
    }

    private var pageIndicatorDots: some View {
        HStack(spacing: 8) {
            ForEach(ShareCardTemplateKind.allCases) { kind in
                Circle()
                    .fill(kind == selectedTemplate ? brightGold : Color.white.opacity(0.28))
                    .frame(width: kind == selectedTemplate ? 8 : 6, height: kind == selectedTemplate ? 8 : 6)
                    .animation(.easeInOut(duration: 0.2), value: selectedTemplate)
                    .onTapGesture {
                        withAnimation(.easeInOut(duration: 0.2)) {
                            selectedTemplate = kind
                        }
                    }
                    .accessibilityLabel(kind.displayName)
            }
        }
        .padding(.bottom, 2)
    }

    private var actionButtons: some View {
        VStack(spacing: 8) {
            Button {
                Task { await shareToInstagram() }
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "camera.fill")
                        .font(.system(size: 14, weight: .semibold))
                    Text("Share to Instagram Story")
                        .font(.system(size: 15, weight: .bold))
                }
                .foregroundStyle(ink)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 13)
                .background(
                    LinearGradient(
                        colors: [brightGold, brass],
                        startPoint: .leading,
                        endPoint: .trailing
                    ),
                    in: Capsule()
                )
            }
            .buttonStyle(.plain)
            .disabled(isExporting)

            HStack(spacing: 10) {
                Button {
                    Task { await saveImage() }
                } label: {
                    labelPill(title: "Save Image", systemImage: "square.and.arrow.down")
                }
                .buttonStyle(.plain)
                .disabled(isExporting)

                Button {
                    Task { await shareMore() }
                } label: {
                    labelPill(title: "More / Share", systemImage: "square.and.arrow.up")
                }
                .buttonStyle(.plain)
                .disabled(isExporting)
            }
        }
    }

    private func labelPill(title: String, systemImage: String) -> some View {
        HStack(spacing: 6) {
            Image(systemName: systemImage)
                .font(.system(size: 13, weight: .semibold))
            Text(title)
                .font(.system(size: 14, weight: .semibold))
        }
        .foregroundStyle(.white)
        .frame(maxWidth: .infinity)
        .padding(.vertical, 11)
        .background(Color.white.opacity(0.10), in: Capsule())
        .overlay(Capsule().stroke(Color.white.opacity(0.14), lineWidth: 1))
    }

    // MARK: - Year helpers

    private static func normalizedYearFilter(_ value: String?) -> String {
        let trimmed = value?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        if trimmed.isEmpty || trimmed.caseInsensitiveCompare("All") == .orderedSame {
            return "All"
        }
        return trimmed
    }

    private static func cacheKey(for yearFilter: String) -> String {
        yearFilter.caseInsensitiveCompare("All") == .orderedSame ? "all" : yearFilter
    }

    // MARK: - Globe snapshot

    @MainActor
    private func loadGlobeSnapshot(for key: String) async {
        if let cached = globeSnapshotByYear[key] {
            globeSnapshot = cached
            return
        }

        let routes = filteredRoutes
        if let cached = ShareCardGlobeSnapshotter.cachedImage(for: routes) {
            globeSnapshotByYear[key] = cached
            if yearCacheKey == key {
                globeSnapshot = cached
            }
            return
        }

        let image = await ShareCardGlobeSnapshotter.snapshot(routes: routes, style: .poster)
        if let image {
            globeSnapshotByYear[key] = image
        }
        // Ignore stale results if the user switched years mid-load.
        if yearCacheKey == key {
            globeSnapshot = image
        }
    }

    /// Ensures the selected year's satellite globe is ready before ImageRenderer export.
    @MainActor
    private func ensureGlobeSnapshot() async -> UIImage? {
        let key = yearCacheKey
        if let cached = globeSnapshotByYear[key] {
            globeSnapshot = cached
            return cached
        }
        if let globeSnapshot, yearCacheKey == key {
            globeSnapshotByYear[key] = globeSnapshot
            return globeSnapshot
        }

        let routes = filteredRoutes
        if let cached = ShareCardGlobeSnapshotter.cachedImage(for: routes) {
            globeSnapshotByYear[key] = cached
            globeSnapshot = cached
            return cached
        }

        let image = await ShareCardGlobeSnapshotter.snapshot(routes: routes, style: .poster)
        if let image {
            globeSnapshotByYear[key] = image
        }
        if yearCacheKey == key {
            globeSnapshot = image
        }
        return image
    }

    // MARK: - Export actions

    @MainActor
    private func renderedCard() async -> (image: UIImage, pngData: Data)? {
        let snapshot = await ensureGlobeSnapshot()
        let card = ShareCardTemplateView(
            kind: selectedTemplate,
            stats: stats,
            globeSnapshot: snapshot
        )
        .environmentObject(store)
        return InstagramStoriesSharer.renderPNG(of: card)
    }

    @MainActor
    private func shareToInstagram() async {
        isExporting = true
        defer { isExporting = false }
        guard let rendered = await renderedCard() else {
            flashStatus("Couldn’t render card")
            return
        }

        switch InstagramStoriesSharer.shareToInstagramStories(pngData: rendered.pngData) {
        case .openedInstagram:
            flashStatus("Opening Instagram Stories…")
        case .fallbackToSystemShare:
            sharePayload = SharePayload(image: rendered.image)
            flashStatus("Instagram not installed — using Share Sheet")
        }
    }

    @MainActor
    private func saveImage() async {
        isExporting = true
        defer { isExporting = false }
        guard let rendered = await renderedCard() else {
            flashStatus("Couldn’t render card")
            return
        }
        let ok = await InstagramStoriesSharer.saveToPhotos(rendered.image)
        flashStatus(ok ? "Saved to Photos" : "Couldn’t save to Photos")
    }

    @MainActor
    private func shareMore() async {
        isExporting = true
        defer { isExporting = false }
        guard let rendered = await renderedCard() else {
            flashStatus("Couldn’t render card")
            return
        }
        sharePayload = SharePayload(image: rendered.image)
    }

    private func flashStatus(_ message: String) {
        withAnimation(.easeInOut(duration: 0.2)) {
            statusMessage = message
        }
        Task {
            try? await Task.sleep(nanoseconds: 2_400_000_000)
            await MainActor.run {
                withAnimation(.easeInOut(duration: 0.2)) {
                    if statusMessage == message {
                        statusMessage = nil
                    }
                }
            }
        }
    }
}

private struct SharePayload: Identifiable {
    let id = UUID()
    let image: UIImage
}
