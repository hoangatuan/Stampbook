import Foundation
import Shared

/// Bridges the shared Kotlin SDK into SwiftUI.
/// SKIE turns Kotlin `Flow` into `AsyncSequence` and `suspend` into `async`.
@MainActor
final class StampbookStore: ObservableObject {
    @Published var passport: Passport?
    @Published var tickets: [FlightTicket] = []
    @Published var stamps: [PassportStamp] = []
    @Published var message: String?
    @Published var needsOnboarding: Bool = true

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

    func allNationalities() -> [NationalityEntry] {
        sdk.allNationalities()
    }

    func generateMrzPreview(nationalityCode: String, holderName: String) -> String {
        sdk.generateMrzPreview(nationalityCode: nationalityCode, holderName: holderName)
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
