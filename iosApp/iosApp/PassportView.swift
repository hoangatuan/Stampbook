import SwiftUI
import Shared

struct PassportView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                header
                    .padding(.horizontal)

                // V1 · 3D Hardcover Spine Flip page navigation
                PassportPageFlipView()
            }
            .background(Color(red: 0.91, green: 0.86, blue: 0.77))
            .navigationTitle("Passport")
            .navigationBarTitleDisplayMode(.inline)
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
