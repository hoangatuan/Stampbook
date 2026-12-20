import SwiftUI
import Shared

struct TicketBoxView: View {
    @EnvironmentObject private var store: StampbookStore

    var body: some View {
        NavigationStack {
            Group {
                if store.tickets.isEmpty {
                    ContentUnavailableView(
                        "No boarding passes yet",
                        systemImage: "airplane",
                        description: Text("Tap + to scan or import a sample pass.")
                    )
                } else {
                    ScrollView {
                        LazyVStack(spacing: 16) {
                            ForEach(store.tickets, id: \.id) { ticket in
                                ThermalBoardingPassView(
                                    ticket: ticket,
                                    stamp: store.stamps.first { $0.ticketId == ticket.id },
                                    livery: store.airlineLivery(for: ticket.airlineCode),
                                    originCity: store.cityForAirport(ticket.originIata),
                                    destinationCity: store.cityForAirport(ticket.destinationIata)
                                )
                                .padding(.horizontal)
                            }
                        }
                        .padding(.vertical)
                    }
                }
            }
            .background(Color(red: 0.91, green: 0.86, blue: 0.77))
            .navigationTitle("Tickets")
        }
    }
}

// MARK: - Color Extension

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
