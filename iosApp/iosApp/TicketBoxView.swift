import Shared
import SwiftUI

struct TicketBoxView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var yearFilter: String = "All"
    @State private var selectedTicketId: String?
    @State private var showExpandedMap = false
    @State private var showReplay = false
    @State private var showFlightReport = false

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

    private var replayTitle: String {
        yearFilter == "All" ? "Replay All" : "Replay \(yearFilter)"
    }

    private var canReplay: Bool {
        !visibleTickets.isEmpty
    }

    /// Distinct ISO country codes touched by the filtered tickets (origin + destination).
    private func uniqueCountryCount(for tickets: [FlightTicket]) -> Int {
        var codes = Set<String>()
        for ticket in tickets {
            if let origin = store.sdk.airport(iata: ticket.originIata)?.countryCode.uppercased(),
               origin.count == 2, origin != "XX" {
                codes.insert(origin)
            }
            if let dest = store.sdk.airport(iata: ticket.destinationIata)?.countryCode.uppercased(),
               dest.count == 2, dest != "XX" {
                codes.insert(dest)
            }
        }
        return codes.count
    }

    private var canReport: Bool {
        !visibleTickets.isEmpty
    }

    private var reportTitle: String {
        "Report"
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
                                tickets: visibleTickets,
                                selectedTicket: selectedTicket,
                                kpiLabel: store.kpiStripLabel(for: stats),
                                replayTitle: replayTitle,
                                canReplay: canReplay,
                                reportTitle: reportTitle,
                                canReport: canReport,
                                onClearSelection: {
                                    var transaction = Transaction()
                                    transaction.disablesAnimations = true
                                    withTransaction(transaction) {
                                        selectedTicketId = nil
                                    }
                                },
                                onExpand: { showExpandedMap = true },
                                onReplay: { showReplay = true },
                                onReport: { showFlightReport = true }
                            )
                            .padding(.horizontal, 4)

                            WalletPassStackView(
                                tickets: visibleTickets,
                                selectedTicketId: selectedTicketId,
                                stampBadge: { store.stampedBadgeLabel(for: $0) },
                                stampStatus: { store.ticketStampStatus(for: $0) },
                                distanceLabel: {
                                    let km = store.flightDistanceKm(origin: $0.originIata, destination: $0.destinationIata)
                                    return "\(store.formatKm(km)) km"
                                },
                                livery: { store.airlineLivery(for: $0.airlineCode) },
                                originCity: { store.cityForAirport($0.originIata) },
                                destinationCity: { store.cityForAirport($0.destinationIata) },
                                onSelect: { ticket in
                                    // Update selection outside SwiftUI animation so MapKit
                                    // camera zoom isn't fighting withTransaction / withAnimation.
                                    var transaction = Transaction()
                                    transaction.disablesAnimations = true
                                    withTransaction(transaction) {
                                        selectedTicketId = selectedTicketId == ticket.id ? nil : ticket.id
                                    }
                                },
                                onTapToStamp: { ticket in
                                    Task { await store.beginStampPlacement(for: ticket) }
                                },
                                onRestamp: { ticket in
                                    Task { await store.beginRestamp(for: ticket) }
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
            .fullScreenCover(isPresented: $showExpandedMap) {
                FlightGlobeExpandSheet(
                    routes: Array(stats.routes),
                    tickets: visibleTickets,
                    selectedTicket: selectedTicket,
                    kpiLabel: store.kpiStripLabel(for: stats),
                    replayTitle: replayTitle,
                    canReplay: canReplay,
                    onReplay: {
                        showExpandedMap = false
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) {
                            showReplay = true
                        }
                    },
                    onDismiss: { showExpandedMap = false }
                )
            }
            .fullScreenCover(isPresented: $showReplay) {
                FlightReplayView(
                    tickets: visibleTickets,
                    routes: Array(stats.routes),
                    yearLabel: yearFilter == "All" ? "All" : yearFilter,
                    countryCount: uniqueCountryCount(for: visibleTickets),
                    formatKm: { store.formatKm($0) },
                    distanceKm: {
                        store.flightDistanceKm(origin: $0.originIata, destination: $0.destinationIata)
                    },
                    onClose: { showReplay = false }
                )
            }
            .fullScreenCover(isPresented: $showFlightReport) {
                FlightSummaryReportView(
                    allTickets: store.tickets,
                    initialYearFilter: yearFilter == "All" ? nil : yearFilter,
                    allStamps: store.stamps,
                    onClose: { showFlightReport = false }
                )
                .environmentObject(store)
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
