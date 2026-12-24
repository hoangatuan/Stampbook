package com.stampbook.shared.directory

import com.stampbook.shared.model.Airline
import com.stampbook.shared.model.Airport

/**
 * Bundled offline worldwide commercial airport directory.
 * Lookups are case-insensitive on IATA codes.
 * Unknown airlines fall back to a neutral accent so ticket cards still render.
 */
object AirportDirectory {
    private const val SEARCH_LIMIT = 40
    private const val UNKNOWN_COUNTRY = "XX"

    private val airportsByIata: Map<String, Airport> by lazy { parseCatalog() }
    private val airportList: List<Airport> by lazy { airportsByIata.values.toList() }
    private val airlinesByIata: Map<String, Airline> = STARTER_AIRLINES.associateBy { it.iata }

    const val FALLBACK_AIRLINE_ACCENT = "#3D4A5C"

    fun airport(iata: String): Airport? = airportsByIata[iata.trim().uppercase()]

    fun airline(iata: String): Airline? = airlinesByIata[iata.trim().uppercase()]

    fun airlineOrFallback(iata: String): Airline {
        val code = iata.trim().uppercase()
        return airline(code) ?: Airline(iata = code, name = code, accentHex = FALLBACK_AIRLINE_ACCENT)
    }

    fun allAirports(): List<Airport> = airportList

    fun allAirlines(): List<Airline> = STARTER_AIRLINES

    /**
     * True when both airports are known, have real ISO-2 country codes, and match.
     * Territories with distinct codes (HK, MO, TW, …) stay separate from CN.
     */
    fun isDomesticFlight(originIata: String, destinationIata: String): Boolean {
        val origin = airport(originIata) ?: return false
        val destination = airport(destinationIata) ?: return false
        val originCc = origin.countryCode.trim().uppercase()
        val destCc = destination.countryCode.trim().uppercase()
        if (originCc.isEmpty() || destCc.isEmpty()) return false
        if (originCc == UNKNOWN_COUNTRY || destCc == UNKNOWN_COUNTRY) return false
        return originCc == destCc
    }

    /**
     * Ranked airport search: exact IATA, IATA prefix, city, name, then country.
     * Caps at [SEARCH_LIMIT] so pickers stay smooth while typing.
     */
    fun searchAirports(query: String): List<Airport> {
        val needle = query.trim()
        if (needle.isEmpty()) return airportList.take(SEARCH_LIMIT)

        val upper = needle.uppercase()
        val lower = needle.lowercase()
        val scored = ArrayList<Pair<Int, Airport>>(64)

        for (airport in airportList) {
            val score = rankMatch(airport, upper, lower) ?: continue
            scored += score to airport
        }

        scored.sortWith(compareBy<Pair<Int, Airport>> { it.first }.thenBy { it.second.iata })
        return scored.asSequence().map { it.second }.take(SEARCH_LIMIT).toList()
    }

    /** Alias kept for call-sites that prefer a shorter name. */
    fun search(query: String): List<Airport> = searchAirports(query)

    private fun rankMatch(airport: Airport, upper: String, lower: String): Int? {
        val iata = airport.iata
        when {
            iata == upper -> return 0
            iata.startsWith(upper) -> return 1
            iata.contains(upper) -> return 2
        }
        val city = airport.city.lowercase()
        val name = airport.name.lowercase()
        val country = airport.countryName.lowercase()
        return when {
            city == lower || city.startsWith(lower) -> 3
            city.contains(lower) -> 4
            name.startsWith(lower) || name.contains(lower) -> 5
            country.startsWith(lower) || country.contains(lower) -> 6
            else -> null
        }
    }

    private fun parseCatalog(): Map<String, Airport> {
        val map = LinkedHashMap<String, Airport>(4096)
        for (chunk in AirportCatalogData.chunks) {
            for (rawLine in chunk.lineSequence()) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue
                val parts = line.split('|')
                if (parts.size < 7) continue
                val iata = parts[0].trim().uppercase()
                if (iata.length != 3) continue
                val lat = parts[5].toDoubleOrNull() ?: continue
                val lon = parts[6].toDoubleOrNull() ?: continue
                map[iata] = Airport(
                    iata = iata,
                    name = parts[1].trim(),
                    city = parts[2].trim(),
                    countryCode = parts[3].trim().uppercase(),
                    countryName = parts[4].trim(),
                    latitude = lat,
                    longitude = lon,
                )
            }
        }
        return map
    }
}

private val STARTER_AIRLINES = listOf(
    Airline("SQ", "Singapore Airlines", "#F5A623"),
    Airline("JL", "Japan Airlines", "#C8102E"),
    Airline("NH", "All Nippon Airways", "#13448F"),
    Airline("KE", "Korean Air", "#00256C"),
    Airline("LX", "SWISS", "#E30613"),
    Airline("AF", "Air France", "#002157"),
    Airline("BA", "British Airways", "#075AAA"),
    Airline("QF", "Qantas", "#E0001B"),
    Airline("VA", "Virgin Australia", "#E10A0A"),
    Airline("GA", "Garuda Indonesia", "#0033A0"),
    Airline("TG", "Thai Airways", "#4B0082"),
    Airline("CX", "Cathay Pacific", "#006564"),
    Airline("CI", "China Airlines", "#C8107A"),
    Airline("UA", "United Airlines", "#0033A0"),
    Airline("AA", "American Airlines", "#0078D2"),
    Airline("DL", "Delta Air Lines", "#003366"),
    Airline("EK", "Emirates", "#D71921"),
    Airline("QR", "Qatar Airways", "#5C0632"),
    Airline("LH", "Lufthansa", "#05164D"),
    Airline("KL", "KLM", "#00A1DE"),
    Airline("AC", "Air Canada", "#F01428"),
    Airline("TR", "Scoot", "#FFE100"),
    Airline("MH", "Malaysia Airlines", "#0D2F6B"),
    Airline("PR", "Philippine Airlines", "#0033A0"),
    Airline("VN", "Vietnam Airlines", "#C5A572"),
    Airline("CZ", "China Southern", "#008BCF"),
    Airline("MU", "China Eastern", "#D70926"),
    Airline("AI", "Air India", "#DA0E29"),
    Airline("NZ", "Air New Zealand", "#000000"),
    Airline("EY", "Etihad Airways", "#BD8B13"),
    Airline("TK", "Turkish Airlines", "#C70A0C"),
    Airline("AY", "Finnair", "#0B1560"),
    Airline("SK", "SAS", "#0000A0"),
    Airline("OS", "Austrian Airlines", "#E30613"),
    Airline("IB", "Iberia", "#D7192D"),
    Airline("AZ", "ITA Airways", "#0066A1"),
)
