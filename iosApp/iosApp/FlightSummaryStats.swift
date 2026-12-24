import Foundation
import Shared

/// Aggregated yearly / all-time flight report stats for share cards.
struct FlightSummaryStats {
    let yearLabel: String
    let countriesCount: Int
    let flightsCount: Int
    let totalDistanceKm: Int
    let earthOrbits: String
    let estimatedHours: Int
    let airportsCount: Int
    let topRoute: String
    let longestFlight: String
    let longestFlightKm: Int
    let mostVisitedCity: String
    let stampsForReport: [PassportStamp]
    let routes: [FlightRoutePair]
    let formattedTotalKm: String

    static let earthCircumferenceKm: Double = 40_075.0
    static let cruiseSpeedKmPerHour: Double = 820.0

    static func compute(
        yearFilter: String,
        tickets: [FlightTicket],
        stamps: [PassportStamp],
        routes: [FlightRoutePair],
        airportLookup: (String) -> Airport?,
        cityLookup: (String) -> String,
        distanceKm: (String, String) -> Int,
        formatKm: (Int) -> String
    ) -> FlightSummaryStats {
        let yearLabel = Self.yearLabel(for: yearFilter)
        let flightsCount = tickets.count

        var countryCodes = Set<String>()
        var airportCodes = Set<String>()
        var destinationCityCounts: [String: Int] = [:]
        var routePairCounts: [String: (origin: String, dest: String, count: Int)] = [:]
        var totalKm = 0
        var longest: (origin: String, dest: String, km: Int)?

        for ticket in tickets {
            let origin = ticket.originIata.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
            let dest = ticket.destinationIata.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
            airportCodes.insert(origin)
            airportCodes.insert(dest)

            if let destAirport = airportLookup(dest) {
                countryCodes.insert(destAirport.countryCode.uppercased())
            } else if let stamp = stamps.first(where: {
                ($0.ticketId == ticket.id) || $0.airportIata.uppercased() == dest
            }) {
                countryCodes.insert(stamp.countryCode.uppercased())
            }

            let city = cityLookup(dest).trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
            if !city.isEmpty {
                destinationCityCounts[city, default: 0] += 1
            }

            let pairKey = "\(origin)|\(dest)"
            if var existing = routePairCounts[pairKey] {
                existing.count += 1
                routePairCounts[pairKey] = existing
            } else {
                routePairCounts[pairKey] = (origin, dest, 1)
            }

            let km = distanceKm(origin, dest)
            totalKm += km
            if longest == nil || km > (longest?.km ?? 0) {
                longest = (origin, dest, km)
            }
        }

        // Also count stamp countries so passport destinations aren't missed.
        for stamp in stamps {
            let code = stamp.countryCode.uppercased()
            if !code.isEmpty { countryCodes.insert(code) }
        }

        let orbitsValue = Double(totalKm) / earthCircumferenceKm
        let earthOrbits = String(format: "%.1f×", orbitsValue)
        let estimatedHours = Int((Double(totalKm) / cruiseSpeedKmPerHour).rounded())

        let topRoutePair = routePairCounts.values.max { lhs, rhs in
            if lhs.count != rhs.count { return lhs.count < rhs.count }
            return "\(lhs.origin)\(lhs.dest)" > "\(rhs.origin)\(rhs.dest)"
        }
        let topRoute: String = {
            guard let pair = topRoutePair else { return "—" }
            return "\(pair.origin) ✈ \(pair.dest)"
        }()

        let longestFlight: String = {
            guard let leg = longest, leg.km > 0 else { return "—" }
            return "\(leg.origin) ✈ \(leg.dest) · \(formatKm(leg.km)) km"
        }()

        let mostVisitedCity = destinationCityCounts.max { lhs, rhs in
            if lhs.value != rhs.value { return lhs.value < rhs.value }
            return lhs.key > rhs.key
        }?.key ?? "—"

        let stampsForReport = Self.curateStamps(from: stamps, tickets: tickets)

        return FlightSummaryStats(
            yearLabel: yearLabel,
            countriesCount: countryCodes.count,
            flightsCount: flightsCount,
            totalDistanceKm: totalKm,
            earthOrbits: earthOrbits,
            estimatedHours: estimatedHours,
            airportsCount: airportCodes.count,
            topRoute: topRoute,
            longestFlight: longestFlight,
            longestFlightKm: longest?.km ?? 0,
            mostVisitedCity: mostVisitedCity,
            stampsForReport: stampsForReport,
            routes: routes,
            formattedTotalKm: formatKm(totalKm)
        )
    }

    static func yearLabel(for yearFilter: String) -> String {
        let trimmed = yearFilter.trimmingCharacters(in: .whitespacesAndNewlines)
        if trimmed.isEmpty || trimmed.caseInsensitiveCompare("All") == .orderedSame {
            return "ALL TIME"
        }
        return trimmed.uppercased()
    }

    /// Up to 8 distinct country stamps, preferring arrivals tied to the filtered tickets.
    private static func curateStamps(from stamps: [PassportStamp], tickets: [FlightTicket]) -> [PassportStamp] {
        let ticketIds = Set(tickets.map(\.id))
        let destinationIatas = Set(
            tickets.map { $0.destinationIata.trimmingCharacters(in: .whitespacesAndNewlines).uppercased() }
        )

        let preferred = stamps.filter { stamp in
            if let ticketId = stamp.ticketId, ticketIds.contains(ticketId) { return true }
            return destinationIatas.contains(stamp.airportIata.uppercased())
        }

        let pool = preferred.isEmpty ? stamps : preferred
        let arrivalsFirst = pool.sorted { lhs, rhs in
            let lhsArrival = lhs.stampType == .arrival
            let rhsArrival = rhs.stampType == .arrival
            if lhsArrival != rhsArrival { return lhsArrival && !rhsArrival }
            return lhs.stampDateIso > rhs.stampDateIso
        }

        var seenCountries = Set<String>()
        var result: [PassportStamp] = []
        for stamp in arrivalsFirst {
            let code = stamp.countryCode.uppercased()
            guard seenCountries.insert(code).inserted else { continue }
            result.append(stamp)
            if result.count >= 8 { break }
        }
        return result
    }
}
