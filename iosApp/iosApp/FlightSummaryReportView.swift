import Shared
import SwiftUI
import UIKit

/// Full-screen year / all-time flight summary with 3 swipeable 9:16 share cards.
struct FlightSummaryReportView: View {
    let yearFilter: String
    let tickets: [FlightTicket]
    let stamps: [PassportStamp]
    let routes: [FlightRoutePair]
    let onClose: () -> Void

    @EnvironmentObject private var store: StampbookStore

    @State private var selectedTemplate: ShareCardTemplateKind = .darkGlobePoster
    @State private var statusMessage: String?
    @State private var sharePayload: SharePayload?
    @State private var isExporting = false
    /// Shared MapKit satellite globe for on-screen cards and ImageRenderer export.
    @State private var globeSnapshot: UIImage?

    private let cream = Color(hex: "#F5EFE4")
    private let ink = Color(hex: "#1F2A44")
    private let brass = Color(hex: "#C9A227")
    private let brightGold = Color(hex: "#F5D061")
    private let spaceBlack = Color(hex: "#050814")

    private var stats: FlightSummaryStats {
        FlightSummaryStats.compute(
            yearFilter: yearFilter,
            tickets: tickets,
            stamps: stamps,
            routes: routes,
            airportLookup: { store.sdk.airport(iata: $0) },
            cityLookup: { store.cityForAirport($0) },
            distanceKm: { store.flightDistanceKm(origin: $0, destination: $1) },
            formatKm: { store.formatKm($0) }
        )
    }

    private var routesSignature: String {
        ShareCardGlobeSnapshotter.cacheKey(routes: routes, style: .poster)
    }

    var body: some View {
        ZStack {
            spaceBlack.ignoresSafeArea()

            VStack(spacing: 0) {
                topBar
                templatePills
                    .padding(.top, 8)

                VStack(spacing: 10) {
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

                actionButtons
                    .padding(.horizontal, 20)
                    .padding(.bottom, 10)
                    .padding(.top, 4)

                if let statusMessage {
                    Text(statusMessage)
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(brightGold)
                        .padding(.bottom, 18)
                        .transition(.opacity.combined(with: .move(edge: .bottom)))
                } else {
                    Color.clear.frame(height: 18)
                }
            }
        }
        .task(id: routesSignature) {
            await loadGlobeSnapshot()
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
                Text(stats.yearLabel)
                    .font(.system(size: 12, weight: .semibold, design: .monospaced))
                    .foregroundStyle(brass)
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
        .padding(.top, 12)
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
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(selected ? ink : Color.white.opacity(0.72))
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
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
        VStack(spacing: 10) {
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
                .padding(.vertical, 14)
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
        .padding(.vertical, 12)
        .background(Color.white.opacity(0.10), in: Capsule())
        .overlay(Capsule().stroke(Color.white.opacity(0.14), lineWidth: 1))
    }

    // MARK: - Globe snapshot

    @MainActor
    private func loadGlobeSnapshot() async {
        if let cached = ShareCardGlobeSnapshotter.cachedImage(for: routes) {
            globeSnapshot = cached
        }
        let image = await ShareCardGlobeSnapshotter.snapshot(routes: routes, style: .poster)
        globeSnapshot = image
    }

    /// Ensures the satellite globe is ready before ImageRenderer export.
    @MainActor
    private func ensureGlobeSnapshot() async -> UIImage? {
        if let globeSnapshot { return globeSnapshot }
        if let cached = ShareCardGlobeSnapshotter.cachedImage(for: routes) {
            globeSnapshot = cached
            return cached
        }
        let image = await ShareCardGlobeSnapshotter.snapshot(routes: routes, style: .poster)
        globeSnapshot = image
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
