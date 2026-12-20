import SwiftUI
import Shared

/// V3 · Visual Passport Tile Grid — Nationality-first 2-step flow.
struct OnboardingView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    @State private var step: OnboardingStep = .selectNationality
    @State private var selectedNationality: NationalityEntry?
    @State private var selectedVariant: PassportCoverVariant = .standard
    @State private var holderName: String = ""
    @State private var searchQuery: String = ""

    private enum OnboardingStep {
        case selectNationality
        case passportReveal
    }

    var body: some View {
        NavigationStack {
            Group {
                switch step {
                case .selectNationality:
                    nationalitySelectionStep
                case .passportReveal:
                    passportRevealStep
                }
            }
            .background(Color(red: 0.96, green: 0.94, blue: 0.90))
        }
    }

    // MARK: - Step 1: Nationality Selection

    private var nationalitySelectionStep: some View {
        VStack(spacing: 0) {
            stepOneHeader
            searchBar
            nationalityGrid
        }
        .navigationBarTitleDisplayMode(.inline)
    }

    private var stepOneHeader: some View {
        VStack(spacing: 8) {
            Text("Choose your nationality")
                .font(.title2.weight(.bold))
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))

            Text("Your passport cover will match your country")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
        .padding(.top, 24)
        .padding(.bottom, 16)
    }

    private var searchBar: some View {
        HStack {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)
            TextField("Search country or code", text: $searchQuery)
                .textFieldStyle(.plain)
            if !searchQuery.isEmpty {
                Button(action: { searchQuery = "" }) {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(.secondary)
                }
            }
        }
        .padding(12)
        .background(Color.white)
        .cornerRadius(10)
        .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.gray.opacity(0.3), lineWidth: 1))
        .padding(.horizontal, 16)
        .padding(.bottom, 16)
    }

    private var nationalityGrid: some View {
        let nationalities = filteredNationalities
        return ScrollView {
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(nationalities, id: \.iso2) { nationality in
                    PassportTileView(
                        nationality: nationality,
                        palette: store.coverPalette(for: nationality.iso2),
                        onSelect: {
                            selectedNationality = nationality
                            selectedVariant = nationality.defaultVariant
                            withAnimation(.spring(response: 0.3)) {
                                step = .passportReveal
                            }
                        }
                    )
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 32)
        }
    }

    private var filteredNationalities: [NationalityEntry] {
        let all = store.allNationalities()
        if searchQuery.isEmpty { return all }
        let query = searchQuery.lowercased()
        return all.filter {
            $0.iso2.lowercased().contains(query) ||
            $0.iso3.lowercased().contains(query) ||
            $0.displayName.lowercased().contains(query) ||
            ($0.nativeName?.lowercased().contains(query) ?? false)
        }
    }

    // MARK: - Step 2: Passport Reveal

    private var passportRevealStep: some View {
        ScrollViewReader { proxy in
            ScrollView {
                VStack(spacing: 24) {
                    passportRevealHeader
                    passportPreviewSection
                    if hasMultipleVariants {
                        editionToggleSection
                    }
                    holderNameSection
                        .id("holderName")
                    mrzPreviewSection
                    signAndIssueCTA
                        .id("signIssue")
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 24)
            }
            .scrollDismissesKeyboard(.interactively)
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                Button(action: { withAnimation { step = .selectNationality } }) {
                    HStack(spacing: 4) {
                        Image(systemName: "chevron.left")
                        Text("Change country")
                    }
                    .font(.subheadline)
                    .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                }
            }
            ToolbarItemGroup(placement: .keyboard) {
                Spacer()
                Button("Done") {
                    UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
                }
            }
        }
    }

    private var passportRevealHeader: some View {
        VStack(spacing: 4) {
            Text("Your \(selectedNationality?.displayName ?? "") Passport")
                .font(.title3.weight(.semibold))
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
        }
    }

    private var passportPreviewSection: some View {
        Group {
            if let nationality = selectedNationality {
                AuthenticPassportCoverView(
                    nationality: nationality,
                    variant: selectedVariant,
                    holderName: ""
                )
                .frame(width: 220, height: 310)
                .shadow(color: .black.opacity(0.2), radius: 8, y: 4)
            }
        }
    }

    private var hasMultipleVariants: Bool {
        guard let nationality = selectedNationality else { return false }
        return nationality.variants.count > 1
    }

    private var editionToggleSection: some View {
        VStack(spacing: 8) {
            Text("Edition")
                .font(.caption.weight(.medium))
                .foregroundStyle(.secondary)

            HStack(spacing: 12) {
                if let nationality = selectedNationality {
                    ForEach(nationality.variants, id: \.variant) { variantEntry in
                        EditionPillButton(
                            label: variantLabel(variantEntry.variant),
                            isSelected: selectedVariant == variantEntry.variant,
                            color: Color(hex: variantEntry.palette.primaryLeather),
                            onTap: { selectedVariant = variantEntry.variant }
                        )
                    }
                }
            }
        }
    }

    private var holderNameSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Holder Name (for Bio-Data Page)")
                .font(.caption.weight(.medium))
                .foregroundStyle(.secondary)

            TextField("Enter your name", text: $holderName)
                .textFieldStyle(.plain)
                .padding(14)
                .background(Color.white)
                .cornerRadius(10)
                .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.gray.opacity(0.3), lineWidth: 1))
                .autocorrectionDisabled()
                .textInputAutocapitalization(.characters)
        }
    }

    private var mrzPreviewSection: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("MRZ Preview")
                .font(.caption.weight(.medium))
                .foregroundStyle(.secondary)

            Text(mrzPreview)
                .font(.system(size: 11, design: .monospaced))
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                .padding(10)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color.white)
                .cornerRadius(8)
                .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.gray.opacity(0.2), lineWidth: 1))
        }
    }

    private var mrzPreview: String {
        guard let nationality = selectedNationality else { return "P<..." }
        return store.generateMrzPreview(
            nationalityCode: nationality.iso2,
            holderName: holderName.isEmpty ? "TRAVELER" : holderName
        )
    }

    private var signAndIssueCTA: some View {
        Button(action: completeOnboarding) {
            HStack {
                Image(systemName: "signature")
                Text("Sign & Issue")
            }
            .font(.headline)
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(Color(red: 0.12, green: 0.16, blue: 0.27))
            .cornerRadius(12)
        }
        .padding(.top, 8)
    }

    private func completeOnboarding() {
        guard let nationality = selectedNationality else { return }
        Task {
            await store.updateNationality(
                nationalityCode: nationality.iso2,
                holderName: holderName.trimmingCharacters(in: .whitespaces).isEmpty
                    ? "TRAVELER"
                    : holderName.trimmingCharacters(in: .whitespaces),
                coverVariant: selectedVariant
            )
            dismiss()
        }
    }

    private func variantLabel(_ variant: PassportCoverVariant) -> String {
        switch variant {
        case .standard: return "Standard"
        case .vietnamNavy: return "New Deep Navy"
        case .vietnamGreen: return "Classic Dark Green"
        case .japanCrimson: return "10-Year Crimson"
        case .japanNavy: return "5-Year Navy"
        }
    }
}

// MARK: - Passport Tile View

private struct PassportTileView: View {
    let nationality: NationalityEntry
    let palette: PassportCoverPalette
    let onSelect: () -> Void

    private var goldColor: Color { Color(hex: palette.goldFoilInk) }
    private var leatherColor: Color { Color(hex: palette.primaryLeather) }

    var body: some View {
        Button(action: onSelect) {
            VStack(spacing: 8) {
                miniPassportCover
                tileLabel
            }
            .padding(12)
            .frame(maxWidth: .infinity)
            .background(Color.white)
            .cornerRadius(12)
            .shadow(color: .black.opacity(0.08), radius: 4, y: 2)
        }
        .buttonStyle(.plain)
    }

    private var miniPassportCover: some View {
        RoundedRectangle(cornerRadius: 6)
            .fill(leatherColor)
            .frame(width: 80, height: 110)
            .overlay(miniPassportContent)
            .shadow(color: .black.opacity(0.15), radius: 2, y: 1)
    }

    private var miniPassportContent: some View {
        VStack(spacing: 2) {
            Spacer().frame(height: 10)
            MiniEmblem(countryCode: nationality.iso2, color: goldColor)
                .frame(width: 32, height: 32)
            Spacer()
            Text("PASSPORT")
                .font(.system(size: 5.5, weight: .bold))
                .foregroundStyle(goldColor)
            Spacer().frame(height: 2)
            BiometricChipSymbol(color: goldColor.opacity(0.7))
                .frame(width: 14, height: 9)
            Spacer().frame(height: 6)
        }
    }

    private var tileLabel: some View {
        HStack(spacing: 6) {
            Text(flagEmoji(for: nationality.iso2))
                .font(.title3)
            Text(nationality.displayName)
                .font(.caption.weight(.medium))
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                .lineLimit(1)
                .minimumScaleFactor(0.85)
        }
        .frame(maxWidth: .infinity, alignment: .center)
    }
}

// MARK: - Mini Emblem (for tile grid)

private struct MiniEmblem: View {
    let countryCode: String
    let color: Color

    var body: some View {
        ZStack {
            Circle()
                .strokeBorder(color, lineWidth: 1)

            emblemContent
                .frame(width: 18, height: 18)
        }
    }

    @ViewBuilder
    private var emblemContent: some View {
        switch countryCode {
        case "JP":
            MiniChrysanthemum(color: color)
        case "CH":
            MiniSwissCross(color: color)
        case "VN":
            MiniStar(color: color)
        case "US":
            MiniEagle(color: color)
        case "SG", "GB":
            MiniShieldCrown(color: color)
        case "FR":
            MiniRF(color: color)
        default:
            MiniGlobe(color: color)
        }
    }
}

private struct MiniChrysanthemum: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let center = CGPoint(x: geo.size.width / 2, y: geo.size.height / 2)
            let radius = min(geo.size.width, geo.size.height) / 2

            ZStack {
                ForEach(0..<16, id: \.self) { i in
                    Rectangle()
                        .fill(color)
                        .frame(width: radius * 0.25, height: radius * 0.8)
                        .offset(y: -radius * 0.3)
                        .rotationEffect(.degrees(Double(i) * 22.5))
                }
                Circle()
                    .fill(color)
                    .frame(width: radius * 0.5, height: radius * 0.5)
            }
        }
    }
}

private struct MiniSwissCross: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            let armW = w * 0.3
            let armH = h * 0.8

            ZStack {
                Rectangle()
                    .fill(color)
                    .frame(width: armW, height: armH)
                Rectangle()
                    .fill(color)
                    .frame(width: armH, height: armW)
            }
        }
    }
}

private struct MiniStar: View {
    let color: Color

    var body: some View {
        StarShape(points: 5, innerRatio: 0.4)
            .fill(color)
    }
}

private struct MiniEagle: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            Path { path in
                let w = geo.size.width
                let h = geo.size.height

                path.move(to: CGPoint(x: w * 0.5, y: h * 0.3))
                path.addLine(to: CGPoint(x: 0, y: h * 0.1))
                path.move(to: CGPoint(x: w * 0.5, y: h * 0.3))
                path.addLine(to: CGPoint(x: w, y: h * 0.1))
                path.move(to: CGPoint(x: w * 0.5, y: h * 0.3))
                path.addLine(to: CGPoint(x: w * 0.5, y: h * 0.9))
                path.addLine(to: CGPoint(x: w * 0.3, y: h * 0.9))
                path.move(to: CGPoint(x: w * 0.5, y: h * 0.9))
                path.addLine(to: CGPoint(x: w * 0.7, y: h * 0.9))
            }
            .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct MiniShieldCrown: View {
    let color: Color

    var body: some View {
        VStack(spacing: 1) {
            Path { path in
                path.move(to: CGPoint(x: 2, y: 6))
                path.addLine(to: CGPoint(x: 5, y: 2))
                path.addLine(to: CGPoint(x: 8, y: 5))
                path.addLine(to: CGPoint(x: 11, y: 2))
                path.addLine(to: CGPoint(x: 14, y: 6))
            }
            .stroke(color, lineWidth: 1)
            .frame(width: 16, height: 8)

            ShieldShape()
                .stroke(color, lineWidth: 1)
                .frame(width: 10, height: 12)
        }
    }
}

private struct MiniRF: View {
    let color: Color

    var body: some View {
        Text("RF")
            .font(.system(size: 8, weight: .bold, design: .serif))
            .foregroundStyle(color)
    }
}

private struct MiniGlobe: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                Circle()
                    .stroke(color, lineWidth: 1)
                Ellipse()
                    .stroke(color, lineWidth: 0.5)
                    .frame(width: w * 0.5, height: h)
                Path { path in
                    path.move(to: CGPoint(x: 0, y: h / 2))
                    path.addLine(to: CGPoint(x: w, y: h / 2))
                }
                .stroke(color, lineWidth: 0.5)
            }
        }
    }
}

// MARK: - Edition Pill Button

private struct EditionPillButton: View {
    let label: String
    let isSelected: Bool
    let color: Color
    let onTap: () -> Void

    var body: some View {
        Button(action: onTap) {
            HStack(spacing: 6) {
                Circle()
                    .fill(color)
                    .frame(width: 14, height: 14)
                Text(label)
                    .font(.caption.weight(.medium))
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(isSelected ? color.opacity(0.15) : Color.gray.opacity(0.1))
            .cornerRadius(20)
            .overlay(
                RoundedRectangle(cornerRadius: 20)
                    .stroke(isSelected ? color : Color.clear, lineWidth: 2)
            )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Helpers

private func flagEmoji(for iso2: String) -> String {
    let base: UInt32 = 0x1F1E6 - UInt32(UnicodeScalar("A").value)
    return iso2.uppercased().unicodeScalars.compactMap {
        UnicodeScalar(base + $0.value).map { String($0) }
    }.joined()
}

