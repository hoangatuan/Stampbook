import SwiftUI
import Shared

/// V1 · 3D Hardcover Spine Flip passport page navigation.
/// Clean spread without stacked pages, with proper front/back face cutover at 90°.
struct PassportPageFlipView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass

    @State private var currentPage = 0 // 0 = cover
    @State private var flipAngle: Double = 0
    @State private var isFlipping = false
    @State private var showingFront = true

    private var pageCount: Int {
        max(1, store.stamps.map { Int($0.pageNumber) }.max() ?? 1)
    }

    private var isSpread: Bool {
        horizontalSizeClass == .regular
    }

    var body: some View {
        GeometryReader { geometry in
            ZStack {
                // Warm passport paper background
                Color(red: 0.98, green: 0.96, blue: 0.92)
                    .ignoresSafeArea()

                if isSpread {
                    spreadView(geometry: geometry)
                } else {
                    singlePageView(geometry: geometry)
                }
            }
            .gesture(
                DragGesture()
                    .onEnded { value in
                        handleSwipe(translation: value.translation.width)
                    }
            )
        }
    }

    // MARK: - Single Page View (iPhone)

    private func singlePageView(geometry: GeometryProxy) -> some View {
        let pageWidth = min(geometry.size.width - 32, 360)
        let pageHeight = pageWidth * 1.4

        return ZStack {
            // Current page content (front or back based on flip state)
            if showingFront {
                frontPageContent(page: currentPage, width: pageWidth, height: pageHeight)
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
        .overlay(alignment: .bottom) {
            pageIndicator
                .padding(.bottom, 20)
        }
        .overlay(alignment: .leading) {
            if currentPage > 0 {
                prevButton
            }
        }
        .overlay(alignment: .trailing) {
            if currentPage < pageCount {
                nextButton
            }
        }
    }

    // MARK: - Spread View (iPad)

    private func spreadView(geometry: GeometryProxy) -> some View {
        let spreadWidth = min(geometry.size.width - 48, 800)
        let pageWidth = (spreadWidth - 16) / 2
        let pageHeight = pageWidth * 1.3

        return HStack(spacing: 8) {
            // Left page
            if currentPage == 0 {
                passportCoverPage(width: pageWidth, height: pageHeight)
            } else {
                passportContentPage(page: currentPage, width: pageWidth, height: pageHeight)
            }

            // Center spine
            Rectangle()
                .fill(Color(red: 0.85, green: 0.80, blue: 0.70))
                .frame(width: 8)
                .overlay(
                    Path { path in
                        path.move(to: CGPoint(x: 4, y: 0))
                        path.addLine(to: CGPoint(x: 4, y: pageHeight))
                    }
                    .stroke(Color(red: 0.75, green: 0.70, blue: 0.60), style: StrokeStyle(lineWidth: 1, dash: [6, 4]))
                )

            // Right page
            passportContentPage(page: currentPage + 1, width: pageWidth, height: pageHeight)
        }
        .frame(height: pageHeight)
        .overlay(alignment: .bottom) {
            pageIndicator
                .padding(.bottom, -40)
        }
        .overlay(alignment: .leading) {
            if currentPage > 0 {
                prevButton
                    .offset(x: -40)
            }
        }
        .overlay(alignment: .trailing) {
            if currentPage + 1 < pageCount {
                nextButton
                    .offset(x: 40)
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

    @ViewBuilder
    private func backPageContent(page: Int, width: CGFloat, height: CGFloat) -> some View {
        passportContentPage(page: page, width: width, height: height)
            .scaleEffect(x: -1, y: 1) // Mirror for back of flipped page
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
                    holderName: passport.holderName ?? passport.displayName
                )
            } else {
                // Fallback cover
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color(red: 0.12, green: 0.16, blue: 0.27))
                    .overlay(
                        VStack(spacing: 10) {
                            Text("PASSPORT")
                                .font(.caption.weight(.bold))
                                .tracking(4)
                                .foregroundStyle(Color(red: 0.79, green: 0.64, blue: 0.15))
                            Text(store.passport?.displayName ?? "Traveler")
                                .font(.title2.weight(.semibold))
                                .foregroundStyle(.white)
                        }
                    )
            }
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }

    private func passportContentPage(page: Int, width: CGFloat, height: CGFloat) -> some View {
        let pageStamps = store.stamps.filter { Int($0.pageNumber) == page }

        return ZStack {
            // Passport paper background
            RoundedRectangle(cornerRadius: 8)
                .fill(Color(hex: "#FAF6EC"))

            // Subtle guilloché watermark pattern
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

            VStack(alignment: .leading, spacing: 8) {
                Text("Page \(page)")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.top, 12)
                    .padding(.leading, 12)

                // Stamp grid: 2x2
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(0..<4, id: \.self) { slot in
                        if let stamp = pageStamps.first(where: { Int($0.slotIndex) == slot }) {
                            IllustratedStampBadge(stamp: stamp)
                        } else {
                            EmptyStampSlot()
                        }
                    }
                }
                .padding(12)

                Spacer()
            }
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: 8))
        .overlay(
            RoundedRectangle(cornerRadius: 8)
                .stroke(Color(red: 0.85, green: 0.80, blue: 0.70), lineWidth: 1)
        )
    }

    // MARK: - Navigation Controls

    private var pageIndicator: some View {
        HStack(spacing: 6) {
            ForEach(0...pageCount, id: \.self) { page in
                Circle()
                    .fill(page == currentPage ? Color(red: 0.12, green: 0.16, blue: 0.27) : Color.gray.opacity(0.3))
                    .frame(width: 8, height: 8)
            }
        }
    }

    private var prevButton: some View {
        Button {
            flipToPreviousPage()
        } label: {
            Image(systemName: "chevron.left.circle.fill")
                .font(.title)
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27).opacity(0.7))
        }
        .padding(.leading, 8)
    }

    private var nextButton: some View {
        Button {
            flipToNextPage()
        } label: {
            Image(systemName: "chevron.right.circle.fill")
                .font(.title)
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27).opacity(0.7))
        }
        .padding(.trailing, 8)
    }

    // MARK: - Flip Animation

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
