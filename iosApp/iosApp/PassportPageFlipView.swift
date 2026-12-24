import SwiftUI
import Shared

/// V3 · 3D Hardcover Spine Flip passport page navigation with free-place stamps.
/// Navigation controls are outside the stampable canvas area.
struct PassportPageFlipView: View {
    @EnvironmentObject private var store: StampbookStore

    @State private var currentPage = 0
    @State private var flipAngle: Double = 0
    @State private var isFlipping = false
    /// +1 = flipping forward, -1 = flipping backward
    @State private var flipDirection: Int = 0

    // Stamp placement mode
    @Binding var isStampPlacementMode: Bool
    @Binding var stampCountryCode: String?
    var pendingStampId: String?
    var targetPage: Int
    var confirmationRoute: String?
    var isRestamp: Bool
    var onStampPlaced: ((Int, Double, Double) -> Void)?
    var onRestampStamp: ((PassportStamp) -> Void)?

    init(isStampPlacementMode: Binding<Bool> = .constant(false),
         stampCountryCode: Binding<String?> = .constant(nil),
         pendingStampId: String? = nil,
         targetPage: Int = 1,
         confirmationRoute: String? = nil,
         isRestamp: Bool = false,
         onStampPlaced: ((Int, Double, Double) -> Void)? = nil,
         onRestampStamp: ((PassportStamp) -> Void)? = nil) {
        self._isStampPlacementMode = isStampPlacementMode
        self._stampCountryCode = stampCountryCode
        self.pendingStampId = pendingStampId
        self.targetPage = targetPage
        self.confirmationRoute = confirmationRoute
        self.isRestamp = isRestamp
        self.onStampPlaced = onStampPlaced
        self.onRestampStamp = onRestampStamp
    }

    /// Max visa page index (1...N), including blank pages the user created
    private var pageCount: Int {
        store.passportVisaPageCount
    }

    /// Total pages including Cover (index 0) + visa pages 1...pageCount
    private var totalPages: Int { pageCount + 1 }

    @State private var pulse = false
    @State private var ghostBob: CGFloat = 0
    @State private var landingStampScale: CGFloat = 1.25
    @State private var showLandingStamp = false
    @State private var landingPos: CGPoint = .zero
    @State private var awaitingTap = true

    /// Pages remaining ahead of the current index (for fore-edge thickness)
    private var remainingAhead: Int {
        max(0, totalPages - 1 - currentPage)
    }

    private var visibleRightLayers: Int {
        min(remainingAhead, 3)
    }

    private var coverSpineColor: Color {
        guard let passport = store.passport,
              let code = passport.nationalityCode else {
            return Color(red: 0.12, green: 0.16, blue: 0.27)
        }
        let variant = variantFromString(passport.coverVariant)
        let palette = store.coverPalette(for: code, variant: variant)
        return Color(hex: palette.primaryLeather)
    }

    private var stampsOnCurrentVisaPage: Int {
        guard currentPage > 0 else { return 0 }
        return store.stamps.filter { Int($0.pageNumber) == currentPage && $0.id != pendingStampId }.count
    }

    private var canAddNewPage: Bool {
        currentPage == pageCount && stampsOnCurrentVisaPage >= 1
    }

    private var pendingStamp: PassportStamp? {
        guard let id = pendingStampId else { return nil }
        return store.stamps.first { $0.id == id }
    }

    var body: some View {
        VStack(spacing: 0) {
            if isStampPlacementMode {
                // Top bar: Stamp your passport + Cancel
                HStack {
                    Text("Stamp your passport")
                        .font(.system(size: 20, weight: .bold, design: .serif))
                        .foregroundStyle(Color(hex: "#1A1D24"))
                    Spacer()
                    Button(action: {
                        awaitingTap = true
                        showLandingStamp = false
                        stampCountryCode = nil
                        store.cancelStampPlacement()
                    }) {
                        Text("Cancel")
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(.red)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 12)

                // Single green confirmation pill (no dark banner)
                if let route = confirmationRoute {
                    Text(isRestamp
                          ? "Re-stamp · \(route) · tap a new spot"
                          : "Boarding pass added to Tickets · \(route)")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(Color(red: 0.18, green: 0.55, blue: 0.34), in: Capsule())
                        .padding(.bottom, 10)
                }
            }

            // Passport card with physical book fore-edge layers
            GeometryReader { geometry in
                ZStack {
                    Color(red: 0.98, green: 0.96, blue: 0.92)
                    singlePageView(geometry: geometry)
                }
                .gesture(
                    DragGesture(minimumDistance: 24)
                        .onEnded { value in
                            handleSwipe(translation: value.translation.width)
                        }
                )
            }

            // Bottom footer during stamp mode / New page control
            if isStampPlacementMode {
                stampModeFooter
            } else if canAddNewPage {
                HStack {
                    Spacer()
                    newPageButton
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 12)
            }
        }
        .background(Color(red: 0.96, green: 0.94, blue: 0.90))
        .onChange(of: isStampPlacementMode) { _, newValue in
            if newValue {
                if currentPage == 0 { currentPage = max(1, min(targetPage, pageCount)) }
                awaitingTap = true
                showLandingStamp = false
                startWaitingAnimation()
            }
        }
        .onAppear {
            if isStampPlacementMode && currentPage == 0 {
                currentPage = max(1, min(targetPage, pageCount))
                awaitingTap = true
                startWaitingAnimation()
            }
        }
    }

    private var stampModeFooter: some View {
        VStack(spacing: 10) {
            let city = pendingStamp?.cityName ?? stampCountryCode ?? "here"
            Text("Tap anywhere on the page to stamp \(city)")
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(Color(hex: "#5A5346"))

            if canAddNewPage {
                newPageButton
            }
        }
        .padding(.vertical, 14)
    }

    private var newPageButton: some View {
        Button {
            Task {
                let page = await store.addVisaPage()
                flipToPage(page)
            }
        } label: {
            Text("+ New page")
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(Color(hex: "#162646"))
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .overlay(
                    Capsule().stroke(Color(hex: "#C9A227"), lineWidth: 1.5)
                )
        }
    }

    private func startWaitingAnimation() {
        pulse = false
        ghostBob = 0
        withAnimation(.easeInOut(duration: 1.1).repeatForever(autoreverses: true)) {
            pulse = true
        }
        withAnimation(.easeInOut(duration: 1.4).repeatForever(autoreverses: true)) {
            ghostBob = -6
        }
    }

    // MARK: - Single Page View with Physical Book Fore-Edge

    private func singlePageView(geometry: GeometryProxy) -> some View {
        // 24pt each side so +12pt fore-edge never clips
        let pageWidth = min(geometry.size.width - 48, 360)
        let pageHeight = pageWidth * 1.4
        let destinationPage = (currentPage + flipDirection).clamped(to: 0...pageCount)

        return ZStack(alignment: .center) {
            // Right fore-edge paper layers (behind active card)
            foreEdgeLayers(pageWidth: pageWidth, pageHeight: pageHeight)

            // Left closed-cover spine when past Cover
            if currentPage > 0 || (isFlipping && destinationPage > 0) {
                RoundedRectangle(cornerRadius: 2)
                    .fill(coverSpineColor.opacity(0.85))
                    .frame(width: 3, height: pageHeight - 6)
                    .offset(x: -(pageWidth / 2) - 2)
            }

            // Active passport card — exact inverse 3D flip
            ZStack {
                if isFlipping && flipDirection == 1 {
                    // Forward: destination N+1 stationary underneath
                    frontPageContent(page: destinationPage, width: pageWidth, height: pageHeight)
                    frontPageContent(page: currentPage, width: pageWidth, height: pageHeight)
                        .rotation3DEffect(
                            .degrees(flipAngle),
                            axis: (x: 0, y: 1, z: 0),
                            anchor: .leading,
                            anchorZ: 0,
                            perspective: 0.55
                        )
                } else if isFlipping && flipDirection == -1 {
                    // Backward: current N stationary underneath; previous N-1 on top (-90 → 0)
                    frontPageContent(page: currentPage, width: pageWidth, height: pageHeight)
                    frontPageContent(page: destinationPage, width: pageWidth, height: pageHeight)
                        .rotation3DEffect(
                            .degrees(flipAngle),
                            axis: (x: 0, y: 1, z: 0),
                            anchor: .leading,
                            anchorZ: 0,
                            perspective: 0.55
                        )
                } else {
                    frontPageContent(page: currentPage, width: pageWidth, height: pageHeight)
                }
            }
            .frame(width: pageWidth, height: pageHeight)
            .shadow(color: Color.black.opacity(0.08), radius: 2, x: 2, y: 0)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    /// Physical book fore-edge thickness on the right (`min(remainingAhead, 3)` layers)
    private func foreEdgeLayers(pageWidth: CGFloat, pageHeight: CGFloat) -> some View {
        // Stronger contrast so even remainingAhead == 1 is unmistakable
        let layers: [(offset: CGFloat, inset: CGFloat, fill: Color, border: Color)] = [
            (4, 3, Color(hex: "#F4EDE0"), Color(hex: "#C4BAA6")),
            (8, 6, Color(hex: "#EAE0CE"), Color(hex: "#B8AE98")),
            (12, 9, Color(hex: "#E0D4BE"), Color(hex: "#ABA08A")),
        ]

        return ZStack {
            ForEach(0..<visibleRightLayers, id: \.self) { index in
                let layer = layers[index]
                RoundedRectangle(cornerRadius: 8)
                    .fill(layer.fill)
                    .overlay(
                        RoundedRectangle(cornerRadius: 8)
                            .stroke(layer.border, lineWidth: 0.75)
                    )
                    .frame(width: pageWidth, height: pageHeight - layer.inset * 2)
                    .offset(x: layer.offset)
            }
        }
    }

    // MARK: - Page Content

    @ViewBuilder
    private func frontPageContent(page: Int, width: CGFloat, height: CGFloat) -> some View {
        if page == 0 {
            passportCoverPage(width: width, height: height)
        } else {
            passportContentPage(page: page, width: width, height: height)
        }
    }

    private func passportCoverPage(width: CGFloat, height: CGFloat) -> some View {
        Group {
            if let passport = store.passport,
               let nationalityCode = passport.nationalityCode,
               let nationality = store.nationality(iso2: nationalityCode) {
                let variant = variantFromString(passport.coverVariant)
                AuthenticPassportCoverView(
                    nationality: nationality,
                    variant: variant,
                    holderName: ""
                )
            } else {
                fallbackCover
            }
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }

    private var fallbackCover: some View {
        RoundedRectangle(cornerRadius: 12)
            .fill(Color(red: 0.12, green: 0.16, blue: 0.27))
            .overlay(fallbackCoverContent)
    }

    private var fallbackCoverContent: some View {
        VStack(spacing: 10) {
            Text("PASSPORT")
                .font(.caption.weight(.bold))
                .tracking(4)
                .foregroundStyle(Color(red: 0.79, green: 0.64, blue: 0.15))
            Text(store.passport?.displayName ?? "Traveler")
                .font(.title2.weight(.semibold))
                .foregroundStyle(.white)
        }
    }

    private func passportContentPage(page: Int, width: CGFloat, height: CGFloat) -> some View {
        let pageStamps = store.stamps.filter { Int($0.pageNumber) == page }

        return ZStack {
            RoundedRectangle(cornerRadius: 8)
                .fill(Color(red: 0.98, green: 0.97, blue: 0.93))

            authenticPassportPaper

            VStack {
                HStack {
                    Text("VISAS")
                        .font(.system(size: 10, weight: .medium, design: .serif))
                        .tracking(2)
                        .foregroundStyle(Color(hex: "#5A5346"))
                    Spacer()
                    Text(String(format: "%02d", page))
                        .font(.system(size: 10, weight: .medium, design: .serif))
                        .foregroundStyle(Color(hex: "#5A5346"))
                }
                .padding(.horizontal, 16)
                .padding(.top, 12)

                Spacer()

                Text("STAMPBOOK · EDITION I")
                    .font(.system(size: 8, weight: .medium, design: .serif))
                    .tracking(1.5)
                    .foregroundStyle(Color(hex: "#6A6254"))
                    .padding(.bottom, 10)
            }

            pageContentOverlay(page: page, pageStamps: pageStamps, width: width, height: height)

            // Waiting-to-tap hint on the active visible page
            if isStampPlacementMode && page == currentPage && awaitingTap && !isFlipping {
                waitingToTapHint(
                    in: CGSize(width: width, height: height),
                    pageStamps: pageStamps.filter { $0.id != pendingStampId }
                )
                .allowsHitTesting(false)
            }

            // Landing spring for newly placed stamp
            if showLandingStamp && page == currentPage {
                landingStampOverlay(in: CGSize(width: width, height: height))
                    .allowsHitTesting(false)
            }
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: 8))
        .overlay(pageStroke)
        .contentShape(Rectangle())
        .onTapGesture { location in
            if isStampPlacementMode && currentPage > 0 && page == currentPage && awaitingTap {
                handleStampPlacement(at: location, pageWidth: width, pageHeight: height)
            }
        }
    }

    /// Pick the candidate that maximizes minimum distance to existing stamps.
    private func openHintPosition(stamps: [PassportStamp], size: CGSize) -> CGPoint {
        let candidates: [(CGFloat, CGFloat)] = [
            (0.72, 0.28), (0.72, 0.68), (0.28, 0.28), (0.28, 0.68), (0.50, 0.50),
        ]
        let occupied = stamps.map {
            CGPoint(x: CGFloat($0.posX) * size.width, y: CGFloat($0.posY) * size.height)
        }
        var best = candidates[0]
        var bestScore = -CGFloat.greatestFiniteMagnitude
        for c in candidates {
            let pt = CGPoint(x: c.0 * size.width, y: c.1 * size.height)
            let minDist = occupied.map { hypot($0.x - pt.x, $0.y - pt.y) }.min()
                ?? CGFloat.greatestFiniteMagnitude
            if minDist > bestScore {
                bestScore = minDist
                best = c
            }
        }
        return CGPoint(x: best.0 * size.width, y: best.1 * size.height)
    }

    private func waitingToTapHint(in size: CGSize, pageStamps: [PassportStamp]) -> some View {
        let dest = stampCountryCode ?? pendingStamp?.countryCode ?? "••"
        let pos = openHintPosition(stamps: pageStamps, size: size)

        return ZStack {
            Circle()
                .strokeBorder(
                    Color(hex: "#C9A227").opacity(pulse ? 0.85 : 0.45),
                    style: StrokeStyle(lineWidth: 1.5, dash: [5, 4])
                )
                .frame(width: 118, height: 118)
                .scaleEffect(pulse ? 1.04 : 0.96)

            VStack(spacing: 3) {
                Text("◉")
                    .font(.system(size: 13))
                    .foregroundStyle(Color(hex: "#C9A227").opacity(0.9))
                Text("Tap anywhere\nto stamp")
                    .font(.system(size: 10, weight: .semibold))
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .foregroundStyle(Color(hex: "#5A5346"))
                    .padding(.horizontal, 12)
                Text("· \(dest) ·")
                    .font(.system(size: 11, weight: .bold, design: .monospaced))
                    .foregroundStyle(Color(hex: "#162646"))
            }
            .frame(width: 100)

            if let stamp = pendingStamp {
                IllustratedStampBadge(stamp: stamp)
                    .frame(width: 72, height: 72)
                    .opacity(0.38)
                    .offset(y: ghostBob - 52)
            }
        }
        .position(x: pos.x, y: pos.y)
    }

    private func landingStampOverlay(in size: CGSize) -> some View {
        Group {
            if let stamp = pendingStamp {
                IllustratedStampBadge(stamp: stamp)
                    .frame(width: 88, height: 88)
                    .scaleEffect(landingStampScale)
                    .position(x: landingPos.x, y: landingPos.y)
            }
        }
    }

    private var authenticPassportPaper: some View {
        GeometryReader { geo in
            Canvas { context, size in
                let tanColor = Color(red: 0.71, green: 0.63, blue: 0.47).opacity(0.12)
                let blueColor = Color(red: 0.47, green: 0.59, blue: 0.67).opacity(0.10)
                let dotSpacing: CGFloat = 42
                var seed: UInt64 = 42
                var dotIndex = 0

                for y in stride(from: CGFloat(20), to: size.height - 20, by: dotSpacing) {
                    for x in stride(from: CGFloat(20), to: size.width - 20, by: dotSpacing) {
                        seed = seed &* 1103515245 &+ 12345
                        let rx = CGFloat(seed % 1600) / 100.0 - 8.0
                        seed = seed &* 1103515245 &+ 12345
                        let ry = CGFloat(seed % 1600) / 100.0 - 8.0
                        seed = seed &* 1103515245 &+ 12345
                        let dotSize = 1.5 + CGFloat(seed % 100) / 100.0

                        let dotColor = dotIndex % 3 == 0 ? blueColor : tanColor
                        context.fill(
                            Circle().path(in: CGRect(x: x + rx, y: y + ry, width: dotSize, height: dotSize)),
                            with: .color(dotColor)
                        )
                        dotIndex += 1
                    }
                }
            }

            LinearGradient(
                colors: [Color.black.opacity(0.08), Color.clear],
                startPoint: .leading,
                endPoint: .trailing
            )
            .frame(width: 12)
        }
    }

    private func pageContentOverlay(page: Int, pageStamps: [PassportStamp], width: CGFloat, height: CGFloat) -> some View {
        let visibleStamps = pageStamps.filter { $0.id != pendingStampId }
        let gridStamps = visibleStamps.filter { $0.posX == 0.5 && $0.posY == 0.5 }
        let freePlacedStamps = visibleStamps.filter { $0.posX != 0.5 || $0.posY != 0.5 }

        return ZStack {
            if !gridStamps.isEmpty {
                VStack {
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                        ForEach(gridStamps, id: \.id) { stamp in
                            IllustratedStampBadge(stamp: stamp)
                                .onTapGesture {
                                    guard !isStampPlacementMode else { return }
                                    onRestampStamp?(stamp)
                                }
                        }
                    }
                    .padding(.horizontal, 12)
                    .padding(.top, 32)

                    Spacer()
                }
            }

            ForEach(freePlacedStamps, id: \.id) { stamp in
                IllustratedStampBadge(stamp: stamp)
                    .frame(width: 100, height: 100)
                    .position(
                        x: stamp.posX * width,
                        y: stamp.posY * height
                    )
                    .onTapGesture {
                        guard !isStampPlacementMode else { return }
                        onRestampStamp?(stamp)
                    }
            }
        }
    }

    private var pageStroke: some View {
        RoundedRectangle(cornerRadius: 8)
            .stroke(Color(red: 0.85, green: 0.80, blue: 0.70), lineWidth: 1)
    }

    // MARK: - Stamp Placement

    private func handleStampPlacement(at location: CGPoint, pageWidth: CGFloat, pageHeight: CGFloat) {
        // Always place on the currently visible visa page
        let visiblePage = currentPage
        guard visiblePage > 0 else { return }

        let margin: CGFloat = 0.1
        let posX = max(margin, min(1 - margin, location.x / pageWidth))
        let posY = max(margin, min(1 - margin, location.y / pageHeight))

        awaitingTap = false
        landingPos = location
        landingStampScale = 1.25
        showLandingStamp = true

        #if os(iOS)
        let generator = UIImpactFeedbackGenerator(style: .medium)
        generator.impactOccurred()
        #endif

        withAnimation(.spring(response: 0.28, dampingFraction: 0.62)) {
            landingStampScale = 1.0
        }

        // Persist after the land spring so the pending stamp stays visible for the overlay
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) {
            onStampPlaced?(visiblePage, posX, posY)
            showLandingStamp = false
            isStampPlacementMode = false
            stampCountryCode = nil
        }
    }

    // MARK: - Navigation

    /// Forward: destination under; outgoing 0° → -90° at leading spine.
    private func flipToNextPage() {
        guard !isFlipping, currentPage < pageCount else { return }
        flipDirection = 1
        isFlipping = true
        flipAngle = 0

        withAnimation(.easeInOut(duration: 0.4)) {
            flipAngle = -90
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            currentPage += 1
            flipAngle = 0
            isFlipping = false
            flipDirection = 0
        }
    }

    /// Backward: current under; previous on top starting -90° → 0°.
    private func flipToPreviousPage() {
        guard !isFlipping, currentPage > 0 else { return }
        flipDirection = -1
        isFlipping = true
        flipAngle = -90

        withAnimation(.easeInOut(duration: 0.4)) {
            flipAngle = 0
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            currentPage -= 1
            flipAngle = 0
            isFlipping = false
            flipDirection = 0
        }
    }

    /// Flip forward until `page` is visible (used after + New page).
    private func flipToPage(_ page: Int) {
        let target = max(0, page)
        guard target != currentPage else { return }
        guard !isFlipping else {
            currentPage = target
            return
        }
        if target == currentPage + 1 {
            // Don't rely on pageCount (passport flow may lag one frame after addVisaPage)
            flipDirection = 1
            isFlipping = true
            flipAngle = 0
            withAnimation(.easeInOut(duration: 0.4)) {
                flipAngle = -90
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
                currentPage = target
                flipAngle = 0
                isFlipping = false
                flipDirection = 0
            }
        } else if target == currentPage - 1 {
            flipToPreviousPage()
        } else {
            currentPage = target
        }
    }

    private func handleSwipe(translation: CGFloat) {
        if translation < -40 {
            flipToNextPage()
        } else if translation > 40 {
            if isStampPlacementMode && currentPage <= 1 { return }
            flipToPreviousPage()
        }
    }

    private func variantFromString(_ name: String?) -> PassportCoverVariant {
        switch name?.uppercased() {
        case "VIETNAM_NAVY": return .vietnamNavy
        case "VIETNAM_GREEN": return .vietnamGreen
        case "JAPAN_CRIMSON": return .japanCrimson
        case "JAPAN_NAVY": return .japanNavy
        default: return .standard
        }
    }
}

private extension Int {
    func clamped(to range: ClosedRange<Int>) -> Int {
        Swift.min(Swift.max(self, range.lowerBound), range.upperBound)
    }
}
