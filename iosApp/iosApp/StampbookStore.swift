import Foundation
import Shared

/// V3 stamp placement: destination country and stamp ID waiting for user tap.
struct PendingStampPlacement: Equatable {
    let stampId: String
    let ticketId: String
    let countryCode: String
    let countryName: String
    let pageNumber: Int
    let originIata: String
    let destinationIata: String
    /// When true, Cancel must leave the existing stamp untouched.
    let isRestamp: Bool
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

    func ticketStampStatus(for ticket: FlightTicket) -> TicketStampStatus {
        sdk.ticketStampStatus(ticket: ticket, stamps: stamps)
    }

    func stampedBadgeLabel(for ticket: FlightTicket) -> String {
        sdk.ticketBadgeLabel(ticket: ticket, stamps: stamps)
    }

    func stamp(for ticket: FlightTicket) -> PassportStamp? {
        stamps.first { $0.ticketId == ticket.id }
    }

    func isDomesticFlight(origin: String, destination: String) -> Bool {
        sdk.isDomesticFlight(originIata: origin, destinationIata: destination)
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
    /// International flights open stamp placement; domestic flights only save the ticket.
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
                if let stamp = collected.stamps.first, let ticket = collected.tickets.first {
                    pendingStampPlacement = PendingStampPlacement(
                        stampId: stamp.id,
                        ticketId: ticket.id,
                        countryCode: stamp.countryCode,
                        countryName: stamp.countryName,
                        pageNumber: Self.swiftInt(stamp.pageNumber),
                        originIata: originIata,
                        destinationIata: destinationIata,
                        isRestamp: false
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

    /// Start placement for a pending international ticket (no stamp yet).
    func beginStampPlacement(for ticket: FlightTicket) async {
        do {
            let stamp = try await sdk.mintStampForTicket(ticketId: ticket.id)
            guard let stamp else {
                message = "This flight cannot be stamped."
                return
            }
            pendingStampPlacement = PendingStampPlacement(
                stampId: stamp.id,
                ticketId: ticket.id,
                countryCode: stamp.countryCode,
                countryName: stamp.countryName,
                pageNumber: Self.swiftInt(stamp.pageNumber),
                originIata: ticket.originIata,
                destinationIata: ticket.destinationIata,
                isRestamp: false
            )
        } catch {
            message = error.localizedDescription
        }
    }

    /// Re-stamp an already-stamped international flight without duplicating the stamp.
    func beginRestamp(for ticket: FlightTicket) async {
        guard let stamp = stamp(for: ticket) else {
            await beginStampPlacement(for: ticket)
            return
        }
        pendingStampPlacement = PendingStampPlacement(
            stampId: stamp.id,
            ticketId: ticket.id,
            countryCode: stamp.countryCode,
            countryName: stamp.countryName,
            pageNumber: Self.swiftInt(stamp.pageNumber),
            originIata: ticket.originIata,
            destinationIata: ticket.destinationIata,
            isRestamp: true
        )
    }

    func beginRestamp(stamp: PassportStamp) async {
        let ticket = stampsTicket(for: stamp) ?? tickets.first { $0.id == stamp.ticketId }
        pendingStampPlacement = PendingStampPlacement(
            stampId: stamp.id,
            ticketId: stamp.ticketId ?? ticket?.id ?? "",
            countryCode: stamp.countryCode,
            countryName: stamp.countryName,
            pageNumber: Self.swiftInt(stamp.pageNumber),
            originIata: ticket?.originIata ?? "•••",
            destinationIata: stamp.airportIata,
            isRestamp: true
        )
    }

    private func stampsTicket(for stamp: PassportStamp) -> FlightTicket? {
        guard let ticketId = stamp.ticketId else { return nil }
        return tickets.first { $0.id == ticketId }
    }

    /// V3 Free-Place: place stamp on the visible visa page at (posX, posY).
    func placeStamp(stampId: String, pageNumber: Int, posX: Double, posY: Double) async {
        // Dismiss first so the placement-mode binding teardown cannot treat this as Cancel.
        dismissStampPlacement()
        do {
            try await sdk.placeStampOnPage(
                stampId: stampId,
                pageNumber: Int32(pageNumber),
                posX: posX,
                posY: posY
            )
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

    /// Clear placement UI without deleting (used after a successful place).
    func dismissStampPlacement() {
        pendingStampPlacement = nil
    }

    /// Cancel pending stamp placement.
    /// New stamps are deleted so Cancel never leaves a phantom stamp.
    /// Re-stamp cancel keeps the existing stamp at its previous position.
    func cancelStampPlacement() {
        guard let pending = pendingStampPlacement else { return }
        pendingStampPlacement = nil
        guard !pending.isRestamp else { return }
        Task {
            try? await sdk.deleteUnconfirmedStamp(stampId: pending.stampId)
        }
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
