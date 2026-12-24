import SwiftUI
import Shared

struct PassportView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var selectedCountryCode: String?

    private var isStampPlacementMode: Binding<Bool> {
        Binding(
            get: { store.pendingStampPlacement != nil },
            // Successful place and UI teardown only dismiss; Cancel calls cancelStampPlacement().
            set: { if !$0 { store.dismissStampPlacement() } }
        )
    }

    private var stampCountryCode: Binding<String?> {
        Binding(
            get: { store.pendingStampPlacement?.countryCode },
            set: { _ in }
        )
    }

    private var countries: [VisitedCountrySummary] {
        store.passportCountrySummaries()
    }

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                if store.pendingStampPlacement == nil {
                    header
                        .padding(.horizontal, 16)
                        .padding(.top, 18)
                }

                PassportPageFlipView(
                    isStampPlacementMode: isStampPlacementMode,
                    stampCountryCode: stampCountryCode,
                    pendingStampId: store.pendingStampPlacement?.stampId,
                    targetPage: store.pendingStampPlacement?.pageNumber ?? 1,
                    confirmationRoute: store.pendingStampPlacement.map {
                        "\($0.originIata) → \($0.destinationIata)"
                    },
                    isRestamp: store.pendingStampPlacement?.isRestamp ?? false,
                    onStampPlaced: { pageNumber, posX, posY in
                        guard let pending = store.pendingStampPlacement else { return }
                        Task {
                            await store.placeStamp(
                                stampId: pending.stampId,
                                pageNumber: pageNumber,
                                posX: posX,
                                posY: posY
                            )
                        }
                    },
                    onRestampStamp: { stamp in
                        Task { await store.beginRestamp(stamp: stamp) }
                    }
                )
            }
            .background(Color(hex: "#F5EFE4"))
            .toolbar(.hidden, for: .navigationBar)
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(store.passport?.holderName ?? store.passport?.displayName ?? "Traveler")
                .font(.system(size: 28, weight: .semibold, design: .serif))
                .foregroundStyle(Color(hex: "#1F2A44"))

            if !countries.isEmpty {
                FlagRibbonView(
                    countries: countries,
                    selectedCode: selectedCountryCode,
                    onSelect: { code in
                        withAnimation(.easeInOut(duration: 0.2)) {
                            selectedCountryCode = selectedCountryCode == code ? nil : code
                        }
                    }
                )

                if let selected = countries.first(where: { $0.countryCode == selectedCountryCode }) {
                    Text(countryTooltip(selected))
                        .font(.caption)
                        .foregroundStyle(Color(hex: "#5A5346"))
                        .transition(.opacity.combined(with: .move(edge: .top)))
                }
            }

            WorldProgressBar(
                fraction: CGFloat(store.passportProgressFraction()),
                caption: store.passportProgressCaption()
            )
        }
    }

    private func countryTooltip(_ country: VisitedCountrySummary) -> String {
        let airports = Int(truncating: NSNumber(value: country.airportCount))
        let stamps = Int(truncating: NSNumber(value: country.stampCount))
        let airportLabel = airports == 1 ? "1 airport" : "\(airports) airports"
        let stampLabel = stamps == 1 ? "1 stamp" : "\(stamps) stamps"
        return "\(country.flagEmoji) \(country.countryName) · \(airportLabel) · \(stampLabel)"
    }
}

// MARK: - Flag Ribbon

private struct FlagRibbonView: View {
    let countries: [VisitedCountrySummary]
    let selectedCode: String?
    let onSelect: (String) -> Void

    var body: some View {
        ZStack {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(countries, id: \.countryCode) { country in
                        Button {
                            onSelect(country.countryCode)
                        } label: {
                            HStack(spacing: 6) {
                                Text(country.flagEmoji)
                                Text(country.countryName)
                                    .font(.system(size: 13, weight: .medium))
                                    .foregroundStyle(Color(hex: "#1F2A44"))
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(Color(hex: "#FBF7EE"))
                            .overlay(
                                RoundedRectangle(cornerRadius: 999)
                                    .stroke(
                                        selectedCode == country.countryCode
                                            ? Color(hex: "#C9A227")
                                            : Color(hex: "#DDD3BE"),
                                        lineWidth: selectedCode == country.countryCode ? 1.5 : 1
                                    )
                            )
                            .clipShape(Capsule())
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 4)
            }

            HStack {
                LinearGradient(
                    colors: [Color(hex: "#F5EFE4"), Color(hex: "#F5EFE4").opacity(0)],
                    startPoint: .leading,
                    endPoint: .trailing
                )
                .frame(width: 22)
                Spacer(minLength: 0)
                LinearGradient(
                    colors: [Color(hex: "#F5EFE4").opacity(0), Color(hex: "#F5EFE4")],
                    startPoint: .leading,
                    endPoint: .trailing
                )
                .frame(width: 22)
            }
            .allowsHitTesting(false)
        }
        .frame(height: 40)
    }
}

// MARK: - World Progress

private struct WorldProgressBar: View {
    let fraction: CGFloat
    let caption: String

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color(hex: "#E6DEC8"))
                    Capsule()
                        .fill(Color(hex: "#C9A227"))
                        .frame(width: max(4, geo.size.width * fraction.clamped(to: 0...1)))
                }
            }
            .frame(height: 5)

            Text(caption)
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(Color(hex: "#5A5346"))
        }
    }
}

private extension Comparable {
    func clamped(to range: ClosedRange<Self>) -> Self {
        min(max(self, range.lowerBound), range.upperBound)
    }
}
