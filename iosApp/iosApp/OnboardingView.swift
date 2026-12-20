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
        ScrollView {
            VStack(spacing: 24) {
                passportRevealHeader
                passportPreviewSection
                if hasMultipleVariants {
                    editionToggleSection
                }
                holderNameSection
                mrzPreviewSection
                signAndIssueCTA
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 24)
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
        default: return "Standard"
        }
    }
}

// MARK: - Passport Tile View

private struct PassportTileView: View {
    let nationality: NationalityEntry
    let palette: PassportCoverPalette
    let onSelect: () -> Void

    var body: some View {
        Button(action: onSelect) {
            VStack(spacing: 8) {
                miniPassportCover
                tileLabel
            }
            .padding(12)
            .background(Color.white)
            .cornerRadius(12)
            .shadow(color: .black.opacity(0.08), radius: 4, y: 2)
        }
        .buttonStyle(.plain)
    }

    private var miniPassportCover: some View {
        RoundedRectangle(cornerRadius: 6)
            .fill(Color(hex: palette.primaryLeather))
            .frame(width: 80, height: 110)
            .overlay(miniPassportContent)
            .shadow(color: .black.opacity(0.15), radius: 2, y: 1)
    }

    private var miniPassportContent: some View {
        VStack(spacing: 4) {
            Spacer().frame(height: 8)
            Circle()
                .strokeBorder(Color(hex: palette.goldFoilInk), lineWidth: 1)
                .frame(width: 28, height: 28)
                .overlay(miniEmblemIcon)
            Spacer()
            Text("PASSPORT")
                .font(.system(size: 6, weight: .bold))
                .foregroundStyle(Color(hex: palette.goldFoilInk))
            biometricIcon
            Spacer().frame(height: 6)
        }
    }

    private var miniEmblemIcon: some View {
        Image(systemName: "shield.fill")
            .font(.system(size: 12))
            .foregroundStyle(Color(hex: palette.goldFoilInk))
    }

    private var biometricIcon: some View {
        Image(systemName: "simcard.fill")
            .font(.system(size: 6))
            .foregroundStyle(Color(hex: palette.goldFoilInk).opacity(0.7))
    }

    private var tileLabel: some View {
        HStack(spacing: 6) {
            Text(flagEmoji(for: nationality.iso2))
                .font(.title3)
            Text(nationality.displayName)
                .font(.caption.weight(.medium))
                .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                .lineLimit(1)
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

extension Color {
    init(hex: String) {
        let cleaned = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var value: UInt64 = 0
        Scanner(string: cleaned).scanHexInt64(&value)
        self.init(
            red: Double((value >> 16) & 0xFF) / 255,
            green: Double((value >> 8) & 0xFF) / 255,
            blue: Double(value & 0xFF) / 255
        )
    }
}
