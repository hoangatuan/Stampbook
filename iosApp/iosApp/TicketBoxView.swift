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
                        LazyVStack(spacing: 14) {
                            ForEach(store.tickets, id: \.id) { ticket in
                                BoardingPassCard(
                                    ticket: ticket,
                                    stamp: store.stamps.first { $0.ticketId == ticket.id },
                                    accentHex: store.airlineAccent(for: ticket.airlineCode)
                                )
                            }
                        }
                        .padding()
                    }
                }
            }
            .background(Color(red: 0.91, green: 0.86, blue: 0.77))
            .navigationTitle("Tickets")
        }
    }
}

private struct BoardingPassCard: View {
    let ticket: FlightTicket
    let stamp: PassportStamp?
    let accentHex: String
    @State private var flipped = false

    var body: some View {
        ZStack {
            front.opacity(flipped ? 0 : 1)
            back
                .opacity(flipped ? 1 : 0)
                .rotation3DEffect(.degrees(180), axis: (x: 0, y: 1, z: 0))
        }
        .rotation3DEffect(.degrees(flipped ? 180 : 0), axis: (x: 0, y: 1, z: 0))
        .onTapGesture {
            withAnimation(.spring(duration: 0.45)) { flipped.toggle() }
        }
    }

    private var accent: Color { Color(hex: accentHex) }

    private var front: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(ticket.airlineName).fontWeight(.semibold)
                Spacer()
                Text(ticket.flightNumber).font(.body.monospaced())
            }
            .foregroundStyle(.white)
            .padding()
            .background(accent)

            HStack(alignment: .center) {
                Text(ticket.originIata).font(.largeTitle.monospaced().weight(.bold))
                Text("→").font(.title2)
                Text(ticket.destinationIata).font(.largeTitle.monospaced().weight(.bold))
                Spacer()
                VStack(alignment: .trailing) {
                    Text(ticket.flightDateIso)
                    Text(seatLine)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .padding()

            HStack {
                Rectangle().fill(Color(red: 0.84, green: 0.77, blue: 0.60)).frame(height: 1)
                Text("✂").foregroundStyle(Color(red: 0.84, green: 0.77, blue: 0.60))
                Rectangle().fill(Color(red: 0.84, green: 0.77, blue: 0.60)).frame(height: 1)
            }
            .padding(.horizontal)

            Text(ticket.passengerName ?? "Passenger")
                .padding()
        }
        .background(Color(red: 1.0, green: 0.98, blue: 0.96))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    private var back: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Paired stamp")
                .font(.headline)
                .foregroundStyle(accent)
            if let stamp {
                Text("\(String(describing: stamp.stampType).uppercased()) · \(stamp.countryName)")
                    .font(.title3.weight(.semibold))
                Text("\(stamp.cityName) (\(stamp.airportIata))")
                Text("Passport page \(stamp.pageNumber), slot \(Int(stamp.slotIndex) + 1)")
                Text(stamp.stampDateIso).font(.body.monospaced())
            } else {
                Text("No stamp linked to this ticket.")
            }
            Spacer(minLength: 0)
            Text("Tap to flip back")
                .font(.caption)
                .foregroundStyle(.secondary)
        }
        .padding()
        .frame(maxWidth: .infinity, minHeight: 180, alignment: .topLeading)
        .background(Color(red: 1.0, green: 0.98, blue: 0.96))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    private var seatLine: String {
        [ticket.seat.map { "Seat \($0)" }, ticket.cabinClass.map { "Cabin \($0)" }]
            .compactMap { $0 }
            .joined(separator: " · ")
    }
}

private extension Color {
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
