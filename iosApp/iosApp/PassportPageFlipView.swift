import SwiftUI
import Shared

/// V3 · 3D Hardcover Spine Flip passport page navigation with free-place stamps.
/// Navigation controls are outside the stampable canvas area.
struct PassportPageFlipView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass

    @State private var currentPage = 0
    @State private var flipAngle: Double = 0
    @State private var isFlipping = false
    @State private var showingFront = true

    // Stamp placement mode
    @Binding var isStampPlacementMode: Bool
    @Binding var stampCountryCode: String?
    var pendingStampId: String?
    var targetPage: Int
    var onStampPlaced: ((Int, Double, Double) -> Void)?

    init(isStampPlacementMode: Binding<Bool> = .constant(false),
         stampCountryCode: Binding<String?> = .constant(nil),
         pendingStampId: String? = nil,
         targetPage: Int = 1,
         onStampPlaced: ((Int, Double, Double) -> Void)? = nil) {
        self._isStampPlacementMode = isStampPlacementMode
        self._stampCountryCode = stampCountryCode
        self.pendingStampId = pendingStampId
        self.targetPage = targetPage
        self.onStampPlaced = onStampPlaced
    }

    private var pageCount: Int {
        max(1, store.stamps.map { Int($0.pageNumber) }.max() ?? 1)
    }

    private var isSpread: Bool {
        horizontalSizeClass == .regular
    }

    var body: some View {
        VStack(spacing: 0) {
            // Top navigation bar (outside canvas)
            topNavigationBar

            // Page content (stampable canvas)
            GeometryReader { geometry in
                ZStack {
                    Color(red: 0.98, green: 0.96, blue: 0.92)
                        .ignoresSafeArea()

                    if isSpread {
                        spreadView(geometry: geometry)
                    } else {
                        singlePageView(geometry: geometry)
                    }

                    // Stamp placement mode banner
                    if isStampPlacementMode, let country = stampCountryCode {
                        stampPlacementBanner(country: country)
                    }
                }
                .gesture(
                    DragGesture()
                        .onEnded { value in
                            if !isStampPlacementMode {
                                handleSwipe(translation: value.translation.width)
                            }
                        }
                )
            }

            // Bottom pager bar (outside canvas)
            bottomPagerBar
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

    // MARK: - Top Navigation Bar

    private var topNavigationBar: some View {
        HStack {
            // Previous button: allow during placement mode if page > 1 (don't go back to cover)
            if currentPage > 0 && (!isStampPlacementMode || currentPage > 1) {
                Button(action: {
                    if isStampPlacementMode && currentPage == 1 { return }
                    flipToPreviousPage()
                }) {
                    HStack(spacing: 4) {
                        Image(systemName: "chevron.left")
                        Text("Previous")
                    }
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                }
                .disabled(isStampPlacementMode && currentPage <= 1)
            } else {
                Spacer().frame(width: 100)
            }

            Spacer()

            Text(currentPage == 0 ? "Cover" : "Page \(currentPage)")
                .font(.headline)
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))

            Spacer()

            // Next button: allow during placement mode
            if currentPage < pageCount {
                Button(action: flipToNextPage) {
                    HStack(spacing: 4) {
                        Text("Next")
                        Image(systemName: "chevron.right")
                    }
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                }
            } else {
                Spacer().frame(width: 50)
            }

            // Cancel button during placement mode
            if isStampPlacementMode {
                Button(action: { isStampPlacementMode = false; stampCountryCode = nil }) {
                    Text("Cancel")
                        .font(.subheadline.weight(.medium))
                        .foregroundStyle(.red)
                }
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(Color(red: 0.96, green: 0.94, blue: 0.90))
    }

    // MARK: - Bottom Pager Bar

    private var bottomPagerBar: some View {
        HStack(spacing: 8) {
            ForEach(0...pageCount, id: \.self) { page in
                Button(action: { navigateToPage(page) }) {
                    Circle()
                        .fill(page == currentPage
                              ? Color(red: 0.12, green: 0.16, blue: 0.27)
                              : Color.gray.opacity(0.3))
                        .frame(width: 10, height: 10)
                }
                // During placement mode, only disable cover (page 0)
                .disabled(isFlipping || (isStampPlacementMode && page == 0))
            }
        }
        .padding(.vertical, 12)
        .frame(maxWidth: .infinity)
        .background(Color(red: 0.96, green: 0.94, blue: 0.90))
    }

    // MARK: - Stamp Placement Banner

    private func stampPlacementBanner(country: String) -> some View {
        VStack {
            HStack {
                Image(systemName: "hand.tap.fill")
                Text("Tap anywhere on the page to stamp \(country)")
                    .font(.subheadline.weight(.medium))
            }
            .foregroundStyle(.white)
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
            .background(Color(red: 0.12, green: 0.16, blue: 0.27).opacity(0.9))
            .cornerRadius(20)
            .shadow(radius: 4)

            Spacer()
        }
        .padding(.top, 16)
    }

    // MARK: - Single Page View (iPhone)

    private func singlePageView(geometry: GeometryProxy) -> some View {
        let pageWidth = min(geometry.size.width - 32, 360)
        let pageHeight = pageWidth * 1.4

        return ZStack {
            if showingFront {
                frontPageContent(page: currentPage, width: pageWidth, height: pageHeight, geometry: geometry)
            } else {
                backPageContent(page: currentPage + 1, width: pageWidth, height: pageHeight)
            }
        }
        .frame(width: pageWidth, height: pageHeight)
        .rotation3DEffect(
            .degrees(flipAngle),
            axis: (x: 0, y: 1, z: 0),
            anchor: .leading,
            anchorZ: 0,
            perspective: 0.5
        )
    }

    // MARK: - Spread View (iPad)

    private func spreadView(geometry: GeometryProxy) -> some View {
        let spreadWidth = min(geometry.size.width - 48, 800)
        let pageWidth = (spreadWidth - 16) / 2
        let pageHeight = pageWidth * 1.3

        return HStack(spacing: 8) {
            if currentPage == 0 {
                passportCoverPage(width: pageWidth, height: pageHeight)
            } else {
                passportContentPage(page: currentPage, width: pageWidth, height: pageHeight, geometry: geometry)
            }

            Rectangle()
                .fill(Color(red: 0.85, green: 0.80, blue: 0.70))
                .frame(width: 8)
                .overlay(spineStitchOverlay(height: pageHeight))

            passportContentPage(page: currentPage + 1, width: pageWidth, height: pageHeight, geometry: geometry)
        }
        .frame(height: pageHeight)
    }

    private func spineStitchOverlay(height: CGFloat) -> some View {
        Path { path in
            path.move(to: CGPoint(x: 4, y: 0))
            path.addLine(to: CGPoint(x: 4, y: height))
        }
        .stroke(Color(red: 0.75, green: 0.70, blue: 0.60), style: StrokeStyle(lineWidth: 1, dash: [6, 4]))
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
            RoundedRectangle(cornerRadius: 8)
                .fill(Color(hex: "#FAF6EC"))

            guillochéPattern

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

    private var guillochéPattern: some View {
        GeometryReader { geo in
            Path { path in
                let step: CGFloat = 20
                for x in stride(from: CGFloat(0), to: geo.size.width, by: step) {
                    path.move(to: CGPoint(x: x, y: 0))
                    path.addLine(to: CGPoint(x: x, y: geo.size.height))
                }
                for y in stride(from: CGFloat(0), to: geo.size.height, by: step) {
                    path.move(to: CGPoint(x: 0, y: y))
                    path.addLine(to: CGPoint(x: geo.size.width, y: y))
                }
            }
            .stroke(Color(red: 0.90, green: 0.87, blue: 0.80), lineWidth: 0.5)
        }
    }

    private func pageContentOverlay(page: Int, pageStamps: [PassportStamp], width: CGFloat, height: CGFloat) -> some View {
        // Filter out the pending stamp (not yet placed)
        let visibleStamps = pageStamps.filter { $0.id != pendingStampId }
        // Stamps with default position go in the grid
        let gridStamps = visibleStamps.filter { $0.posX == 0.5 && $0.posY == 0.5 }
        // Stamps with custom position go in the free-place layer
        let freePlacedStamps = visibleStamps.filter { $0.posX != 0.5 || $0.posY != 0.5 }

        return ZStack {
            VStack(alignment: .leading, spacing: 8) {
                Text("Page \(page)")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.top, 12)
                    .padding(.leading, 12)

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(0..<4, id: \.self) { slot in
                        if let stamp = gridStamps.first(where: { Int($0.slotIndex) == slot }) {
                            IllustratedStampBadge(stamp: stamp)
                        } else {
                            EmptyStampSlot()
                        }
                    }
                }
                .padding(12)

                Spacer()
            }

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

    private func navigateToPage(_ page: Int) {
        guard !isFlipping, page != currentPage else { return }
        if page > currentPage {
            flipToNextPage()
        } else {
            flipToPreviousPage()
        }
    }

    private func flipToNextPage() {
        guard !isFlipping, currentPage < pageCount else { return }
        isFlipping = true

        withAnimation(.easeInOut(duration: 0.4)) {
            flipAngle = -90
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
            showingFront = false
            currentPage += 1
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            withAnimation(.easeInOut(duration: 0.4)) {
                flipAngle = 0
            }
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
            showingFront = true
            isFlipping = false
        }
    }

    private func flipToPreviousPage() {
        guard !isFlipping, currentPage > 0 else { return }
        isFlipping = true

        withAnimation(.easeInOut(duration: 0.4)) {
            flipAngle = 90
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
            showingFront = false
            currentPage -= 1
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            withAnimation(.easeInOut(duration: 0.4)) {
                flipAngle = 0
            }
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
            showingFront = true
            isFlipping = false
        }
    }

    private func handleSwipe(translation: CGFloat) {
        if translation < -50 {
            flipToNextPage()
        } else if translation > 50 {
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

// MARK: - Empty Stamp Slot

private struct EmptyStampSlot: View {
    var body: some View {
        RoundedRectangle(cornerRadius: 10)
            .stroke(Color(red: 0.84, green: 0.77, blue: 0.60), style: StrokeStyle(lineWidth: 1, dash: [6, 4]))
            .frame(height: 110)
    }
}
