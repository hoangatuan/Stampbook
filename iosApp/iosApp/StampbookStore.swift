import Foundation
import Shared

/// V3 stamp placement: destination country and stamp ID waiting for user tap.
struct PendingStampPlacement: Equatable {
    let stampId: String
    let countryCode: String
    let countryName: String
    let pageNumber: Int
    let originIata: String
    let destinationIata: String
}

/// Bridges the shared Kotlin SDK into SwiftUI.
/// SKIE turns Kotlin `Flow` into `AsyncSequence` and `suspend` into `async`.
@MainActor
final class StampbookStore: ObservableObject {
    @Published var passport: Passport?
    @Published var tickets: [FlightTicket] = []
    @Published var stamps: [PassportStamp] = []
    @Published var message: String?
    @Published var needsOnboarding: Bool = true

    /// V3: Pending stamp placement after Create Flight → Save & Stamp.
    @Published var pendingStampPlacement: PendingStampPlacement?

    let sdk: StampbookSdk
    let samples: [SampleBoardingPass]

    init() {
        // Top-level Kotlin functions are exported on the file class.
        self.sdk = IosStampbookKt.createStampbookSdk()
        self.samples = sdk.samplePasses()
    }

    func start() async {
        try? await sdk.bootstrap(displayName: "Traveler", homeAirportIata: "SIN")
        needsOnboarding = (try? await sdk.needsOnboarding())?.boolValue ?? true
        async let passportWatch: Void = watchPassport()
        async let ticketWatch: Void = watchTickets()
        async let stampWatch: Void = watchStamps()
        _ = await (passportWatch, ticketWatch, stampWatch)
    }

    func updateNationality(nationalityCode: String, holderName: String, coverVariant: PassportCoverVariant) async {
        do {
            try await sdk.updatePassportNationality(
                nationalityCode: nationalityCode,
                holderName: holderName,
                coverVariant: coverVariant
            )
            needsOnboarding = false
        } catch {
            message = error.localizedDescription
        }
    }

    func nationality(iso2: String) -> NationalityEntry? {
        sdk.nationality(iso2: iso2)
    }

    func coverPalette(for nationalityCode: String, variant: PassportCoverVariant? = nil) -> PassportCoverPalette {
        sdk.coverPaletteFor(nationalityCode: nationalityCode, variant: variant)
    }

    func airlineLivery(for airlineCode: String) -> AirlineLiveryPalette {
        sdk.airlineLivery(airlineCode: airlineCode)
    }

    func resolveStampStyle(stamp: PassportStamp) -> ResolvedStampStyle {
        sdk.resolveStampStyle(stamp: stamp)
    }

    func cityForAirport(_ iata: String) -> String {
        sdk.cityForAirport(iata: iata)
    }

    // MARK: - Phase 2 travel stats

    func passportCountrySummaries() -> [VisitedCountrySummary] {
        sdk.passportCountrySummaries(stamps: stamps)
    }

    func passportProgressCaption() -> String {
        sdk.passportProgressCaption(stamps: stamps)
    }

    func passportProgressFraction() -> Float {
        sdk.passportProgressFraction(stamps: stamps)
    }

    func ticketStats(yearFilter: String?) -> TicketYearStats {
        sdk.ticketStatsForYear(tickets: tickets, yearFilter: yearFilter)
    }

    func filteredTickets(yearFilter: String?) -> [FlightTicket] {
        sdk.filterTicketsByYear(tickets: tickets, yearFilter: yearFilter)
    }

    func availableFlightYears() -> [Int] {
        sdk.availableFlightYears(tickets: tickets).map { year in
            Int(truncating: year as NSNumber)
        }
    }

    func ticketTravelInfo(for ticket: FlightTicket) -> TicketTravelInfo {
        sdk.ticketTravelInfo(ticket: ticket, stamps: stamps)
    }

    func stampedBadgeLabel(for ticket: FlightTicket) -> String {
        sdk.stampedBadgeLabel(page: sdk.stampedPageForTicket(ticketId: ticket.id, stamps: stamps))
    }

    func flightDistanceKm(origin: String, destination: String) -> Int {
        Int(truncating: sdk.flightDistanceKm(originIata: origin, destinationIata: destination) as NSNumber)
    }

    func formatKm(_ km: Int) -> String {
        sdk.formatKm(km: Int32(km))
    }

    func routePillLabel(origin: String, destination: String, km: Int) -> String {
        sdk.routePillLabel(originIata: origin, destinationIata: destination, km: Int32(km))
    }

    func kpiStripLabel(for stats: TicketYearStats) -> String {
        sdk.kpiStripLabel(stats: stats)
    }

    func allNationalities() -> [NationalityEntry] {
        sdk.allNationalities()
    }

    func generateMrzPreview(nationalityCode: String, holderName: String) -> String {
        sdk.generateMrzPreview(nationalityCode: nationalityCode, holderName: holderName)
    }

    // === Create Flight & Stamp Placement ===

    func searchAirports(_ query: String) -> [Airport] {
        sdk.searchAirports(query: query)
    }

    func allAirports() -> [Airport] {
        sdk.allAirports()
    }

    func allAirlines() -> [Airline] {
        sdk.allAirlines()
    }

    /// Creates a flight from manual input and returns the outcome.
    /// On success, also sets up pendingStampPlacement for free-place mode.
    func createFlight(
        originIata: String,
        destinationIata: String,
        flightDateIso: String,
        airlineCode: String = "",
        flightNumber: String = "",
        seat: String? = nil,
        gate: String? = nil
    ) async -> Bool {
        let passengerName = passport?.holderName ?? passport?.displayName ?? "TRAVELER"
        let input = ManualFlightInput(
            airlineCode: airlineCode,
            flightNumber: flightNumber,
            originIata: originIata,
            destinationIata: destinationIata,
            flightDateIso: flightDateIso,
            seat: seat,
            gate: gate,
            cabinClass: nil,
            passengerName: passengerName,
            pnr: nil
        )
        do {
            let outcome = try await sdk.importManual(input: input)
            switch onEnum(of: outcome) {
            case .collected(let collected):
                // Set up pending stamp placement for the destination
                if let stamp = collected.stamps.first {
                    pendingStampPlacement = PendingStampPlacement(
                        stampId: stamp.id,
                        countryCode: stamp.countryCode,
                        countryName: stamp.countryName,
                        pageNumber: Self.swiftInt(stamp.pageNumber),
                        originIata: originIata,
                        destinationIata: destinationIata
                    )
                }
                return true
            case .alreadyCollected:
                message = "That flight is already in your ticket box."
                return false
            case .failed(let failed):
                message = failed.message
                return false
            }
        } catch {
            message = error.localizedDescription
            return false
        }
    }

    /// V3 Free-Place: place stamp on the visible visa page at (posX, posY).
    func placeStamp(stampId: String, pageNumber: Int, posX: Double, posY: Double) async {
        do {
            try await sdk.placeStampOnPage(
                stampId: stampId,
                pageNumber: Int32(pageNumber),
                posX: posX,
                posY: posY
            )
            pendingStampPlacement = nil
        } catch {
            message = error.localizedDescription
        }
    }

    /// Add a blank visa page; returns the new page number.
    func addVisaPage() async -> Int {
        do {
            let page = try await sdk.addVisaPage()
            return Self.swiftInt(page)
        } catch {
            message = error.localizedDescription
            return passportVisaPageCount
        }
    }

    /// Effective visa page count (persisted + stamped).
    var passportVisaPageCount: Int {
        let stamped = stamps.map { Self.swiftInt($0.pageNumber) }.max() ?? 0
        let persisted = Self.swiftInt(passport?.visaPageCount ?? 1)
        return max(persisted, stamped, 1)
    }

    /// Avoid deprecated `Int(_: KotlinInt)` / `Int32` bridges — use NSNumber / KotlinInt(int:).
    private static func swiftInt(_ value: Int32) -> Int {
        Int(truncating: NSNumber(value: value))
    }

    private static func swiftInt(_ value: KotlinInt) -> Int {
        Int(truncating: NSNumber(value: value.intValue))
    }

    /// Cancel pending stamp placement without placing.
    func cancelStampPlacement() {
        pendingStampPlacement = nil
    }

    func importSample(_ id: String) async {
        do {
            let outcome = try await sdk.importSample(sampleId: id)
            message = describe(outcome)
        } catch {
            message = error.localizedDescription
        }
    }

    func importRaw(_ raw: String) async {
        do {
            let outcome = try await sdk.importScanned(rawBcbp: raw)
            message = describe(outcome)
        } catch {
            message = error.localizedDescription
        }
    }

    func airlineAccent(for code: String) -> String {
        sdk.airline(iata: code).accentHex
    }

    private func watchPassport() async {
        for await value in sdk.observePassport() {
            passport = value
        }
    }

    private func watchTickets() async {
        for await value in sdk.observeTickets() {
            tickets = value
        }
    }

    private func watchStamps() async {
        for await value in sdk.observeStamps() {
            stamps = value
        }
    }

    private func describe(_ outcome: ImportOutcome) -> String {
        switch onEnum(of: outcome) {
        case .collected(let collected):
            let routes = collected.tickets.map { "\($0.originIata) → \($0.destinationIata)" }.joined(separator: ", ")
            return "Collected \(routes)"
        case .alreadyCollected:
            return "That flight is already in your ticket box."
        case .failed(let failed):
            return failed.message
        }
    }
}
