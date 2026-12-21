import SwiftUI
import Shared

struct TicketBoxView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var yearFilter: String = "All"
    @State private var selectedTicketId: String?
    @State private var showExpandedMap = false

    private var yearOptions: [String] {
        ["All"] + store.availableFlightYears().map(String.init)
    }

    private var stats: TicketYearStats {
        store.ticketStats(yearFilter: yearFilter)
    }

    private var visibleTickets: [FlightTicket] {
        store.filteredTickets(yearFilter: yearFilter)
    }

    private var selectedTicket: FlightTicket? {
        visibleTickets.first { $0.id == selectedTicketId }
    }

    private var routePill: String? {
        guard let ticket = selectedTicket else { return nil }
        let km = store.flightDistanceKm(origin: ticket.originIata, destination: ticket.destinationIata)
        return store.routePillLabel(origin: ticket.originIata, destination: ticket.destinationIata, km: km)
    }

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
                        VStack(alignment: .leading, spacing: 16) {
                            header
                            yearFilterRow
                            RouteMapView(
                                routes: Array(stats.routes),
                                selectedTicket: selectedTicket,
                                kpiLabel: store.kpiStripLabel(for: stats),
                                routePill: routePill,
                                onClearSelection: {
                                    withAnimation(.easeInOut(duration: 0.2)) {
                                        selectedTicketId = nil
                                    }
                                },
                                onExpand: { showExpandedMap = true }
                            )
                            .padding(.horizontal, 4)

                            WalletPassStackView(
                                tickets: visibleTickets,
                                selectedTicketId: selectedTicketId,
                                stampBadge: { store.stampedBadgeLabel(for: $0) },
                                distanceLabel: {
                                    let km = store.flightDistanceKm(origin: $0.originIata, destination: $0.destinationIata)
                                    return "\(store.formatKm(km)) km"
                                },
                                livery: { store.airlineLivery(for: $0.airlineCode) },
                                originCity: { store.cityForAirport($0.originIata) },
                                destinationCity: { store.cityForAirport($0.destinationIata) },
                                onSelect: { ticket in
                                    selectedTicketId = selectedTicketId == ticket.id ? nil : ticket.id
                                }
                            )
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 12)
                    }
                }
            }
            .background(Color(hex: "#F5EFE4"))
            .toolbar(.hidden, for: .navigationBar)
            .sheet(isPresented: $showExpandedMap) {
                NavigationStack {
                    RouteMapView(
                        routes: Array(stats.routes),
                        selectedTicket: selectedTicket,
                        kpiLabel: store.kpiStripLabel(for: stats),
                        routePill: routePill,
                        onClearSelection: { selectedTicketId = nil },
                        onExpand: { showExpandedMap = false }
                    )
                    .padding()
                    .background(Color(hex: "#F5EFE4"))
                    .navigationTitle("Route Map")
                    .navigationBarTitleDisplayMode(.inline)
                    .toolbar {
                        ToolbarItem(placement: .topBarTrailing) {
                            Button("Done") { showExpandedMap = false }
                        }
                    }
                }
            }
            .onChange(of: yearFilter) { _, _ in
                selectedTicketId = nil
            }
        }
    }

    private var header: some View {
        Text("Tickets")
            .font(.system(size: 28, weight: .semibold, design: .serif))
            .foregroundStyle(Color(hex: "#1F2A44"))
            .padding(.top, 8)
    }

    private var yearFilterRow: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(yearOptions, id: \.self) { option in
                    let selected = option == yearFilter
                    Button {
                        withAnimation(.easeInOut(duration: 0.2)) {
                            yearFilter = option
                        }
                    } label: {
                        Text(option)
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(selected ? Color(hex: "#1F2A44") : Color(hex: "#8A8274"))
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(selected ? Color(hex: "#FBF7EE") : Color.clear)
                            .overlay(
                                Capsule()
                                    .stroke(selected ? Color(hex: "#C9A227") : Color(hex: "#DDD3BE"), lineWidth: 1)
                            )
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                }
            }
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
