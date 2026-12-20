import SwiftUI
import Shared

struct PassportView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass

    private var isStampPlacementMode: Binding<Bool> {
        Binding(
            get: { store.pendingStampPlacement != nil },
            set: { if !$0 { store.cancelStampPlacement() } }
        )
    }

    private var stampCountryCode: Binding<String?> {
        Binding(
            get: { store.pendingStampPlacement?.countryCode },
            set: { _ in }
        )
    }

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                if store.pendingStampPlacement == nil {
                    header
                        .padding(.horizontal)
                }

                // V3 · 3D Hardcover Spine Flip page navigation with free-place stamps
                PassportPageFlipView(
                    isStampPlacementMode: isStampPlacementMode,
                    stampCountryCode: stampCountryCode,
                    pendingStampId: store.pendingStampPlacement?.stampId,
                    targetPage: store.pendingStampPlacement?.pageNumber ?? 1,
                    confirmationRoute: store.pendingStampPlacement.map {
                        "\($0.originIata) → \($0.destinationIata)"
                    },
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
                    }
                )
            }
            .background(Color(red: 0.91, green: 0.86, blue: 0.77))
            .navigationTitle(store.pendingStampPlacement == nil ? "Passport" : "")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar(store.pendingStampPlacement == nil ? .visible : .hidden, for: .navigationBar)
        }
    }

    private var header: some View {
        let countries = Set(store.stamps.map(\.countryCode)).count
        let airports = Set(store.stamps.map(\.airportIata)).count
        return VStack(alignment: .leading, spacing: 4) {
            Text(store.passport?.holderName ?? store.passport?.displayName ?? "Traveler")
                .font(.title2.weight(.semibold))
            Text("\(countries) countries · \(airports) airports · \(store.stamps.count) stamps")
                .foregroundStyle(.secondary)
        }
        .padding(.top, 8)
    }
}
