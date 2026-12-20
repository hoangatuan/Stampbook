import SwiftUI
import Shared

/// First-launch onboarding flow for nationality selection and passport setup.
struct OnboardingView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    @State private var searchQuery = ""
    @State private var selectedNationality: NationalityEntry?
    @State private var holderName = ""
    @State private var selectedVariant: PassportCoverVariant = .standard
    @State private var step: OnboardingStep = .nationality

    private var filteredNationalities: [NationalityEntry] {
        store.sdk.searchNationalities(query: searchQuery)
    }

    var body: some View {
        NavigationStack {
            ZStack {
                // Warm paper background
                Color(red: 0.91, green: 0.86, blue: 0.77)
                    .ignoresSafeArea()

                VStack(spacing: 0) {
                    switch step {
                    case .nationality:
                        nationalityStep
                    case .name:
                        nameStep
                    case .preview:
                        previewStep
                    }
                }
            }
            .navigationTitle(step.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    if step != .nationality {
                        Button("Back") { goBack() }
                    }
                }
            }
        }
    }

    // MARK: - Step Views

    private var nationalityStep: some View {
        VStack(spacing: 16) {
            Text("Select Your Nationality")
                .font(.title2.weight(.semibold))
                .padding(.top, 24)

            TextField("Search countries...", text: $searchQuery)
                .textFieldStyle(.roundedBorder)
                .padding(.horizontal)

            ScrollView {
                LazyVStack(spacing: 8) {
                    ForEach(filteredNationalities, id: \.iso2) { nationality in
                        NationalityRow(
                            nationality: nationality,
                            isSelected: selectedNationality?.iso2 == nationality.iso2
                        ) {
                            selectedNationality = nationality
                            if nationality.variants.count > 1 {
                                // Country has variants (e.g., Vietnam)
                                selectedVariant = nationality.defaultVariant
                            }
                        }
                    }
                }
                .padding(.horizontal)
            }

            Button(action: { step = .name }) {
                Text("Continue")
                    .font(.headline)
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color(red: 0.12, green: 0.16, blue: 0.27), in: RoundedRectangle(cornerRadius: 12))
            }
            .disabled(selectedNationality == nil)
            .opacity(selectedNationality == nil ? 0.5 : 1)
            .padding()
        }
    }

    private var nameStep: some View {
        VStack(spacing: 24) {
            Text("Enter Your Name")
                .font(.title2.weight(.semibold))
                .padding(.top, 24)

            Text("As shown on your passport")
                .foregroundStyle(.secondary)

            TextField("Full Name", text: $holderName)
                .textFieldStyle(.roundedBorder)
                .padding(.horizontal, 32)
                .autocorrectionDisabled()

            if let nationality = selectedNationality, nationality.variants.count > 1 {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Passport Cover Style")
                        .font(.headline)

                    ForEach(nationality.variants, id: \.variant) { variantEntry in
                        Button {
                            selectedVariant = variantEntry.variant
                        } label: {
                            HStack {
                                Circle()
                                    .fill(Color(hex: variantEntry.palette.primaryLeather))
                                    .frame(width: 32, height: 32)
                                    .overlay(
                                        Circle()
                                            .stroke(Color(red: 0.79, green: 0.64, blue: 0.15), lineWidth: selectedVariant == variantEntry.variant ? 2 : 0)
                                    )

                                Text(variantLabel(variantEntry.variant))
                                    .foregroundStyle(.primary)

                                Spacer()

                                if selectedVariant == variantEntry.variant {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundStyle(Color(red: 0.79, green: 0.64, blue: 0.15))
                                }
                            }
                            .padding(.vertical, 8)
                        }
                    }
                }
                .padding(.horizontal, 32)
            }

            Spacer()

            Button(action: { step = .preview }) {
                Text("Preview Passport")
                    .font(.headline)
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color(red: 0.12, green: 0.16, blue: 0.27), in: RoundedRectangle(cornerRadius: 12))
            }
            .disabled(holderName.trimmingCharacters(in: .whitespaces).isEmpty)
            .opacity(holderName.trimmingCharacters(in: .whitespaces).isEmpty ? 0.5 : 1)
            .padding()
        }
    }

    private var previewStep: some View {
        VStack(spacing: 24) {
            Text("Your Passport")
                .font(.title2.weight(.semibold))
                .padding(.top, 24)

            if let nationality = selectedNationality {
                AuthenticPassportCoverView(
                    nationality: nationality,
                    variant: selectedVariant,
                    holderName: holderName
                )
                .frame(width: 280, height: 400)
                .shadow(radius: 8, y: 4)
            }

            Spacer()

            Button(action: completeOnboarding) {
                Text("Open My Passport")
                    .font(.headline)
                    .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color(red: 0.79, green: 0.64, blue: 0.15), in: RoundedRectangle(cornerRadius: 12))
            }
            .padding()
        }
    }

    // MARK: - Helpers

    private func goBack() {
        switch step {
        case .nationality:
            break
        case .name:
            step = .nationality
        case .preview:
            step = .name
        }
    }

    private func completeOnboarding() {
        guard let nationality = selectedNationality else { return }
        Task {
            await store.updateNationality(
                nationalityCode: nationality.iso2,
                holderName: holderName.trimmingCharacters(in: .whitespaces),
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

private struct NationalityRow: View {
    let nationality: NationalityEntry
    let isSelected: Bool
    let onSelect: () -> Void

    var body: some View {
        Button(action: onSelect) {
            HStack {
                // Flag emoji from ISO code (simplified)
                Text(flagEmoji(for: nationality.iso2))
                    .font(.title2)

                VStack(alignment: .leading, spacing: 2) {
                    Text(nationality.displayName)
                        .font(.body.weight(.medium))
                        .foregroundStyle(.primary)
                    if let nativeName = nationality.nativeName {
                        Text(nativeName)
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }

                Spacer()

                if isSelected {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundStyle(Color(red: 0.79, green: 0.64, blue: 0.15))
                }
            }
            .padding(.vertical, 10)
            .padding(.horizontal, 12)
            .background(
                isSelected ? Color(red: 0.79, green: 0.64, blue: 0.15).opacity(0.15) : Color.clear,
                in: RoundedRectangle(cornerRadius: 10)
            )
        }
    }

    private func flagEmoji(for iso2: String) -> String {
        let base: UInt32 = 127397
        var result = ""
        for scalar in iso2.uppercased().unicodeScalars {
            if let flag = UnicodeScalar(base + scalar.value) {
                result.append(String(flag))
            }
        }
        return result.isEmpty ? "🏳️" : result
    }
}

private enum OnboardingStep {
    case nationality
    case name
    case preview

    var title: String {
        switch self {
        case .nationality: return "Select Nationality"
        case .name: return "Your Details"
        case .preview: return "Preview"
        }
    }
}
