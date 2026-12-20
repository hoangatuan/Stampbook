import SwiftUI
import Shared

struct PassportView: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass
    @State private var pageIndex = 0

    private var pageCount: Int {
        max(1, store.stamps.map { Int($0.pageNumber) }.max() ?? 1)
    }

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                header
                if horizontalSizeClass == .regular {
                    spreadPager
                } else {
                    singlePager
                }
            }
            .padding()
            .background(Color(red: 0.91, green: 0.86, blue: 0.77))
            .navigationTitle("Passport")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private var header: some View {
        let countries = Set(store.stamps.map(\.countryCode)).count
        let airports = Set(store.stamps.map(\.airportIata)).count
        return VStack(alignment: .leading, spacing: 4) {
            Text(store.passport?.displayName ?? "Traveler")
                .font(.title2.weight(.semibold))
            Text("\(countries) countries · \(airports) airports · \(store.stamps.count) stamps")
                .foregroundStyle(.secondary)
        }
    }

    /// iPhone and folded layouts swipe one page at a time.
    private var singlePager: some View {
        TabView(selection: $pageIndex) {
            cover.tag(0)
            ForEach(1...pageCount, id: \.self) { page in
                PassportPageView(pageNumber: page, stamps: stamps(on: page))
                    .tag(page)
            }
        }
        .tabViewStyle(.page(indexDisplayMode: .automatic))
    }

    /// Regular width (iPad, unfolded Duo) opens as a two-page spread.
    private var spreadPager: some View {
        let spreads = max(1, Int(ceil(Double(pageCount) / 2.0)))
        return TabView {
            HStack(spacing: 8) {
                cover
                PassportPageView(pageNumber: 1, stamps: stamps(on: 1))
            }
            ForEach(1..<spreads, id: \.self) { spread in
                let left = spread * 2
                let right = left + 1
                HStack(spacing: 8) {
                    PassportPageView(pageNumber: left, stamps: stamps(on: left))
                    if right <= pageCount {
                        PassportPageView(pageNumber: right, stamps: stamps(on: right))
                    } else {
                        Color.clear
                    }
                }
            }
        }
        .tabViewStyle(.page(indexDisplayMode: .automatic))
    }

    private var cover: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 16)
                .fill(Color(red: 0.12, green: 0.16, blue: 0.27))
            VStack(spacing: 10) {
                Text("PASSPORT")
                    .font(.caption.weight(.bold))
                    .tracking(4)
                    .foregroundStyle(Color(red: 0.79, green: 0.64, blue: 0.15))
                Text(store.passport?.displayName ?? "Traveler")
                    .font(.largeTitle.weight(.semibold))
                    .foregroundStyle(.white)
                Text(store.passport?.homeAirportIata ?? "SIN")
                    .foregroundStyle(.white.opacity(0.7))
            }
        }
    }

    private func stamps(on page: Int) -> [PassportStamp] {
        store.stamps.filter { Int($0.pageNumber) == page }
    }
}

private struct PassportPageView: View {
    let pageNumber: Int
    let stamps: [PassportStamp]

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Page \(pageNumber)")
                .font(.caption)
                .foregroundStyle(.secondary)
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(0..<4, id: \.self) { slot in
                    if let stamp = stamps.first(where: { Int($0.slotIndex) == slot }) {
                        StampBadge(stamp: stamp)
                    } else {
                        RoundedRectangle(cornerRadius: 10)
                            .stroke(Color(red: 0.84, green: 0.77, blue: 0.60), lineWidth: 1)
                            .frame(height: 110)
                    }
                }
            }
            Spacer(minLength: 0)
        }
        .padding()
        .background(Color(red: 0.95, green: 0.90, blue: 0.78), in: RoundedRectangle(cornerRadius: 12))
    }
}

private struct StampBadge: View {
    let stamp: PassportStamp

    var body: some View {
        VStack(spacing: 4) {
            Text(String(describing: stamp.stampType).uppercased())
                .font(.caption2.weight(.bold))
            Text(stamp.countryName.uppercased())
                .font(.headline)
                .multilineTextAlignment(.center)
            Text("\(stamp.cityName) · \(stamp.airportIata)")
                .font(.caption)
            Text(stamp.stampDateIso)
                .font(.caption.monospaced())
        }
        .foregroundStyle(Color(red: 0.55, green: 0.18, blue: 0.18))
        .padding(10)
        .frame(maxWidth: .infinity, minHeight: 110)
        .overlay(
            RoundedRectangle(cornerRadius: 10)
                .stroke(Color(red: 0.55, green: 0.18, blue: 0.18), lineWidth: 2)
        )
        .rotationEffect(.degrees(Double(stamp.rotationDeg)))
    }
}
