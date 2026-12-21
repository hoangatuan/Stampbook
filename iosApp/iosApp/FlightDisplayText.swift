import Foundation

/// Joins non-empty trimmed parts with a middle-dot separator (avoids stray `·`).
enum FlightDisplayText {
    static func joined(_ parts: String..., separator: String = " · ") -> String {
        parts
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .joined(separator: separator)
    }

    /// Airline / flight line for HUDs. Returns `nil` when both are blank.
    static func airlineFlightLine(airlineName: String, airlineCode: String, flightNumber: String) -> String? {
        let airline = airlineName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
            ? airlineCode
            : airlineName
        let line = joined(airline, flightNumber)
        return line.isEmpty ? nil : line
    }
}
