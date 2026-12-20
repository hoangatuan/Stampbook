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
    var onStampPlaced: ((Int, Double, Double) -> Void)?

    init(isStampPlacementMode: Binding<Bool> = .constant(false),
         stampCountryCode: Binding<String?> = .constant(nil),
         pendingStampId: String? = nil,
         targetPage: Int = 1,
         confirmationRoute: String? = nil,
         onStampPlaced: ((Int, Double, Double) -> Void)? = nil) {
        self._isStampPlacementMode = isStampPlacementMode
        self._stampCountryCode = stampCountryCode
        self.pendingStampId = pendingStampId
        self.targetPage = targetPage
        self.confirmationRoute = confirmationRoute
        self.onStampPlaced = onStampPlaced
    }

    private var pageCount: Int {
        max(1, store.stamps.map { Int($0.pageNumber) }.max() ?? 1)
    }

    /// Total pages including Cover (index 0) + visa pages 1...pageCount
    private var totalPages: Int { pageCount + 1 }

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

    var body: some View {
        VStack(spacing: 0) {
            // Cancel only during stamp placement (no Previous / Cover / Next chrome)
            if isStampPlacementMode {
                HStack {
                    Spacer()
                    Button(action: { isStampPlacementMode = false; stampCountryCode = nil }) {
                        Text("Cancel")
                            .font(.subheadline.weight(.medium))
                            .foregroundStyle(.red)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 8)
            }

            // Confirmation + stamp banners ABOVE the passport card (never cover VISAS / 01)
            if isStampPlacementMode {
                VStack(spacing: 8) {
                    if let route = confirmationRoute {
                        confirmationBanner(route: route)
                    }
                    if let country = stampCountryCode {
                        stampPlacementBanner(country: country)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 10)
            }

            // Passport card with physical book fore-edge layers
            GeometryReader { geometry in
                ZStack {
                    Color(red: 0.98, green: 0.96, blue: 0.92)

                    singlePageView(geometry: geometry)
                }
                .gesture(
                    DragGesture(minimumDistance: 20)
                        .onEnded { value in
                            // Always allow swipe navigation (including placement mode,
                            // except back to cover while placing)
                            handleSwipe(translation: value.translation.width)
                        }
                )
            }
        }
        .background(Color(red: 0.96, green: 0.94, blue: 0.90))
        .onChange(of: isStampPlacementMode) { _, newValue in
            if newValue && currentPage == 0 {
                currentPage = max(1, targetPage)
            }
        }
        .onAppear {
            if isStampPlacementMode && currentPage == 0 {
                currentPage = max(1, targetPage)
            }
        }
    }

    // MARK: - Banners

    private func confirmationBanner(route: String) -> some View {
        Text("Boarding pass added to Tickets · \(route)")
            .font(.system(size: 13, weight: .semibold))
            .foregroundStyle(.white)
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Color(red: 0.18, green: 0.55, blue: 0.34), in: Capsule())
            .shadow(radius: 3)
    }

    private func stampPlacementBanner(country: String) -> some View {
        HStack(spacing: 6) {
            Image(systemName: "hand.tap.fill")
            Text("Tap anywhere on the page to stamp \(country)")
                .font(.subheadline.weight(.medium))
        }
        .foregroundStyle(.white)
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(Color(red: 0.12, green: 0.16, blue: 0.27).opacity(0.9), in: Capsule())
        .shadow(radius: 4)
    }

    // MARK: - Single Page View with Physical Book Fore-Edge

    private func singlePageView(geometry: GeometryProxy) -> some View {
        // Horizontal padding so +6pt fore-edge layers never clip the screen edge
        let pageWidth = min(geometry.size.width - 48, 360)
        let pageHeight = pageWidth * 1.4
        let destinationPage = isFlipping
            ? (currentPage + flipDirection).clamped(to: 0...pageCount)
            : currentPage

        return ZStack(alignment: .center) {
            // Right fore-edge paper layers (behind active card)
            foreEdgeLayers(pageWidth: pageWidth, pageHeight: pageHeight)

            // Left closed-cover spine when past Cover
            if currentPage > 0 {
                RoundedRectangle(cornerRadius: 2)
                    .fill(coverSpineColor.opacity(0.85))
                    .frame(width: 3, height: pageHeight - 6)
                    .offset(x: -(pageWidth / 2) - 2)
            }

            // Active passport card (destination underneath for seamless flip)
            ZStack {
                frontPageContent(page: destinationPage, width: pageWidth, height: pageHeight, geometry: geometry)

                if isFlipping {
                    frontPageContent(page: currentPage, width: pageWidth, height: pageHeight, geometry: geometry)
                        .rotation3DEffect(
                            .degrees(flipAngle),
                            axis: (x: 0, y: 1, z: 0),
                            anchor: .leading,
                            anchorZ: 0,
                            perspective: 0.5
                        )
                        .opacity(abs(flipAngle) > 90 ? 0 : 1)
                }
            }
            .frame(width: pageWidth, height: pageHeight)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    /// Physical book fore-edge thickness on the right (`min(remainingAhead, 3)` layers)
    private func foreEdgeLayers(pageWidth: CGFloat, pageHeight: CGFloat) -> some View {
        let layers: [(offset: CGFloat, inset: CGFloat, fill: Color, border: Color)] = [
            (2, 2, Color(hex: "#FAF7ED"), Color(hex: "#DDD5C4")),
            (4, 4, Color(hex: "#F5EFE1"), Color(hex: "#D5CCB8")),
            (6, 6, Color(hex: "#EDE5D4"), Color(hex: "#CFC5B0")),
        ]

        return ZStack {
            ForEach(0..<visibleRightLayers, id: \.self) { index in
                let layer = layers[index]
                RoundedRectangle(cornerRadius: 8)
                    .fill(layer.fill)
                    .overlay(
                        RoundedRectangle(cornerRadius: 8)
                            .stroke(layer.border, lineWidth: 0.5)
                    )
                    .frame(width: pageWidth, height: pageHeight - layer.inset * 2)
                    .offset(x: layer.offset)
            }
        }
    }

    // MARK: - Page Content

    @ViewBuilder
    private func frontPageContent(page: Int, width: CGFloat, height: CGFloat, geometry: GeometryProxy) -> some View {
        if page == 0 {
            passportCoverPage(width: width, height: height)
        } else {
            passportContentPage(page: page, width: width, height: height, geometry: geometry)
        }
    }

    private func backPageContent(page: Int, width: CGFloat, height: CGFloat) -> some View {
        RoundedRectangle(cornerRadius: 8)
            .fill(Color(hex: "#FAF6EC"))
            .frame(width: width, height: height)
            .scaleEffect(x: -1, y: 1)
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

    private func passportContentPage(page: Int, width: CGFloat, height: CGFloat, geometry: GeometryProxy) -> some View {
        let pageStamps = store.stamps.filter { Int($0.pageNumber) == page }

        return ZStack {
            // Warm cream passport security paper (#FBF7EE)
            RoundedRectangle(cornerRadius: 8)
                .fill(Color(red: 0.98, green: 0.97, blue: 0.93))

            // Authentic micro-dot pattern (no grid)
            authenticPassportPaper

            // Page header: VISAS (left) and page number (right)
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
                
                // Footer
                Text("STAMPBOOK · EDITION I")
                    .font(.system(size: 8, weight: .medium, design: .serif))
                    .tracking(1.5)
                    .foregroundStyle(Color(hex: "#6A6254"))
                    .padding(.bottom, 10)
            }

            pageContentOverlay(page: page, pageStamps: pageStamps, width: width, height: height)
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: 8))
        .overlay(pageStroke)
        .contentShape(Rectangle())
        .onTapGesture { location in
            if isStampPlacementMode && currentPage > 0 {
                handleStampPlacement(at: location, pageWidth: width, pageHeight: height)
            }
        }
    }

    // Authentic passport security paper with scattered micro-dots (NO grid lines)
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
                        // Deterministic pseudo-random offsets (stable across redraws)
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

            // Subtle inner spine shadow along left edge
            LinearGradient(
                colors: [Color.black.opacity(0.08), Color.clear],
                startPoint: .leading,
                endPoint: .trailing
            )
            .frame(width: 12)
        }
    }

    private func pageContentOverlay(page: Int, pageStamps: [PassportStamp], width: CGFloat, height: CGFloat) -> some View {
        // Filter out the pending stamp (not yet placed)
        let visibleStamps = pageStamps.filter { $0.id != pendingStampId }
        // Stamps with default position go in the grid area
        let gridStamps = visibleStamps.filter { $0.posX == 0.5 && $0.posY == 0.5 }
        // Stamps with custom position go in the free-place layer
        let freePlacedStamps = visibleStamps.filter { $0.posX != 0.5 || $0.posY != 0.5 }

        return ZStack {
            // V3 Free-Place: Only render existing grid stamps, no empty placeholders
            if !gridStamps.isEmpty {
                VStack {
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                        ForEach(gridStamps, id: \.id) { stamp in
                            IllustratedStampBadge(stamp: stamp)
                        }
                    }
                    .padding(.horizontal, 12)
                    .padding(.top, 32)
                    
                    Spacer()
                }
            }

            // Free-placed stamps at custom positions
            ForEach(freePlacedStamps, id: \.id) { stamp in
                IllustratedStampBadge(stamp: stamp)
                    .frame(width: 100, height: 100)
                    .position(
                        x: stamp.posX * width,
                        y: stamp.posY * height
                    )
            }
        }
    }

    private var pageStroke: some View {
        RoundedRectangle(cornerRadius: 8)
            .stroke(Color(red: 0.85, green: 0.80, blue: 0.70), lineWidth: 1)
    }

    // MARK: - Stamp Placement

    private func handleStampPlacement(at location: CGPoint, pageWidth: CGFloat, pageHeight: CGFloat) {
        let margin: CGFloat = 0.1
        let posX = max(margin, min(1 - margin, location.x / pageWidth))
        let posY = max(margin, min(1 - margin, location.y / pageHeight))

        #if os(iOS)
        let generator = UIImpactFeedbackGenerator(style: .medium)
        generator.impactOccurred()
        #endif

        onStampPlaced?(currentPage, posX, posY)

        withAnimation(.spring(response: 0.2, dampingFraction: 0.6)) {
            isStampPlacementMode = false
            stampCountryCode = nil
        }
    }

    // MARK: - Navigation

    private func flipToNextPage() {
        guard !isFlipping, currentPage < pageCount else { return }
        flipDirection = 1
        isFlipping = true
        flipAngle = 0

        withAnimation(.easeInOut(duration: 0.45)) {
            flipAngle = -180
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
            currentPage += 1
            flipAngle = 0
            isFlipping = false
            flipDirection = 0
        }
    }

    private func flipToPreviousPage() {
        guard !isFlipping, currentPage > 0 else { return }
        flipDirection = -1
        isFlipping = true
        flipAngle = 0

        withAnimation(.easeInOut(duration: 0.45)) {
            flipAngle = 180
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
            currentPage -= 1
            flipAngle = 0
            isFlipping = false
            flipDirection = 0
        }
    }

    private func handleSwipe(translation: CGFloat) {
        if translation < -40 {
            flipToNextPage()
        } else if translation > 40 {
            // In stamp placement mode, don't swipe back to cover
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

