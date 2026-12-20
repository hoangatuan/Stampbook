package com.stampbook.shared.directory

import com.stampbook.shared.model.Airline
import com.stampbook.shared.model.Airport

/**
 * Bundled offline starter directory. Lookups are case-insensitive on IATA codes.
 * Unknown airlines fall back to a neutral accent so ticket cards still render.
 */
object AirportDirectory {
    private val airportsByIata: Map<String, Airport> = STARTER_AIRPORTS.associateBy { it.iata }
    private val airlinesByIata: Map<String, Airline> = STARTER_AIRLINES.associateBy { it.iata }

    const val FALLBACK_AIRLINE_ACCENT = "#3D4A5C"

    fun airport(iata: String): Airport? = airportsByIata[iata.trim().uppercase()]

    fun airline(iata: String): Airline? = airlinesByIata[iata.trim().uppercase()]

    fun airlineOrFallback(iata: String): Airline {
        val code = iata.trim().uppercase()
        return airline(code) ?: Airline(iata = code, name = code, accentHex = FALLBACK_AIRLINE_ACCENT)
    }

    fun allAirports(): List<Airport> = STARTER_AIRPORTS

    fun allAirlines(): List<Airline> = STARTER_AIRLINES

    fun searchAirports(query: String): List<Airport> {
        val needle = query.trim().uppercase()
        if (needle.isEmpty()) return STARTER_AIRPORTS
        return STARTER_AIRPORTS.filter { airport ->
            airport.iata.contains(needle) ||
                airport.city.uppercase().contains(needle) ||
                airport.name.uppercase().contains(needle) ||
                airport.countryName.uppercase().contains(needle)
        }
    }
}

private val STARTER_AIRPORTS = listOf(
    airport("SIN", "Singapore Changi", "Singapore", "SG", "Singapore", 1.3644, 103.9915),
    airport("NRT", "Narita International", "Tokyo", "JP", "Japan", 35.7720, 140.3929),
    airport("HND", "Tokyo Haneda", "Tokyo", "JP", "Japan", 35.5494, 139.7798),
    airport("KIX", "Kansai International", "Osaka", "JP", "Japan", 34.4347, 135.2442),
    airport("ICN", "Incheon International", "Seoul", "KR", "South Korea", 37.4602, 126.4407),
    airport("ZRH", "Zurich Airport", "Zurich", "CH", "Switzerland", 47.4647, 8.5492),
    airport("CDG", "Paris Charles de Gaulle", "Paris", "FR", "France", 49.0097, 2.5479),
    airport("LHR", "London Heathrow", "London", "GB", "United Kingdom", 51.4700, -0.4543),
    airport("SYD", "Sydney Kingsford Smith", "Sydney", "AU", "Australia", -33.9399, 151.1753),
    airport("MEL", "Melbourne Airport", "Melbourne", "AU", "Australia", -37.6690, 144.8410),
    airport("DPS", "Ngurah Rai International", "Denpasar", "ID", "Indonesia", -8.7482, 115.1672),
    airport("BKK", "Suvarnabhumi", "Bangkok", "TH", "Thailand", 13.6900, 100.7501),
    airport("HKG", "Hong Kong International", "Hong Kong", "HK", "Hong Kong", 22.3080, 113.9185),
    airport("TPE", "Taiwan Taoyuan", "Taipei", "TW", "Taiwan", 25.0797, 121.2342),
    airport("SFO", "San Francisco International", "San Francisco", "US", "United States", 37.6213, -122.3790),
    airport("JFK", "John F. Kennedy International", "New York", "US", "United States", 40.6413, -73.7781),
    airport("LAX", "Los Angeles International", "Los Angeles", "US", "United States", 33.9416, -118.4085),
    airport("DXB", "Dubai International", "Dubai", "AE", "United Arab Emirates", 25.2532, 55.3657),
    airport("DOH", "Hamad International", "Doha", "QA", "Qatar", 25.2731, 51.6081),
    airport("FRA", "Frankfurt Airport", "Frankfurt", "DE", "Germany", 50.0379, 8.5622),
    airport("AMS", "Amsterdam Schiphol", "Amsterdam", "NL", "Netherlands", 52.3105, 4.7683),
    airport("YUL", "Montreal-Trudeau", "Montreal", "CA", "Canada", 45.4706, -73.7408),
    airport("YYZ", "Toronto Pearson", "Toronto", "CA", "Canada", 43.6777, -79.6248),
    airport("YVR", "Vancouver International", "Vancouver", "CA", "Canada", 49.1967, -123.1815),
    airport("ORD", "Chicago O'Hare", "Chicago", "US", "United States", 41.9742, -87.9073),
    airport("SEA", "Seattle-Tacoma", "Seattle", "US", "United States", 47.4502, -122.3088),
    airport("MUC", "Munich Airport", "Munich", "DE", "Germany", 48.3538, 11.7861),
    airport("MAD", "Adolfo Suarez Madrid-Barajas", "Madrid", "ES", "Spain", 40.4983, -3.5676),
    airport("BCN", "Barcelona-El Prat", "Barcelona", "ES", "Spain", 41.2974, 2.0833),
    airport("FCO", "Rome Fiumicino", "Rome", "IT", "Italy", 41.8003, 12.2389),
    airport("VIE", "Vienna International", "Vienna", "AT", "Austria", 48.1103, 16.5697),
    airport("CPH", "Copenhagen Airport", "Copenhagen", "DK", "Denmark", 55.6180, 12.6560),
    airport("HEL", "Helsinki-Vantaa", "Helsinki", "FI", "Finland", 60.3172, 24.9633),
    airport("IST", "Istanbul Airport", "Istanbul", "TR", "Turkey", 41.2753, 28.7519),
    airport("AUH", "Zayed International", "Abu Dhabi", "AE", "United Arab Emirates", 24.4330, 54.6511),
    airport("KUL", "Kuala Lumpur International", "Kuala Lumpur", "MY", "Malaysia", 2.7456, 101.7099),
    airport("MNL", "Ninoy Aquino International", "Manila", "PH", "Philippines", 14.5086, 121.0198),
    airport("CGK", "Soekarno-Hatta", "Jakarta", "ID", "Indonesia", -6.1256, 106.6559),
    airport("SGN", "Tan Son Nhat", "Ho Chi Minh City", "VN", "Vietnam", 10.8188, 106.6520),
    airport("HAN", "Noi Bai International", "Hanoi", "VN", "Vietnam", 21.2212, 105.8072),
    airport("PEK", "Beijing Capital", "Beijing", "CN", "China", 40.0799, 116.6031),
    airport("PVG", "Shanghai Pudong", "Shanghai", "CN", "China", 31.1443, 121.8083),
    airport("DEL", "Indira Gandhi International", "Delhi", "IN", "India", 28.5562, 77.1000),
    airport("BOM", "Chhatrapati Shivaji Maharaj", "Mumbai", "IN", "India", 19.0896, 72.8656),
    airport("AKL", "Auckland Airport", "Auckland", "NZ", "New Zealand", -37.0082, 174.7850),
    airport("BNE", "Brisbane Airport", "Brisbane", "AU", "Australia", -27.3842, 153.1175),
    airport("PER", "Perth Airport", "Perth", "AU", "Australia", -31.9403, 115.9670),
    airport("GVA", "Geneva Airport", "Geneva", "CH", "Switzerland", 46.2381, 6.1089),
    airport("BRU", "Brussels Airport", "Brussels", "BE", "Belgium", 50.9014, 4.4844),
    airport("MAN", "Manchester Airport", "Manchester", "GB", "United Kingdom", 53.3537, -2.2750),
    airport("LGW", "London Gatwick", "London", "GB", "United Kingdom", 51.1537, -0.1821),
    airport("EWR", "Newark Liberty", "Newark", "US", "United States", 40.6895, -74.1745),
    airport("IAD", "Washington Dulles", "Washington", "US", "United States", 38.9531, -77.4565),
    airport("HNL", "Daniel K. Inouye International", "Honolulu", "US", "United States", 21.3187, -157.9225),
    airport("CAN", "Guangzhou Baiyun", "Guangzhou", "CN", "China", 23.3924, 113.2988),
)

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

private fun airport(
    iata: String,
    name: String,
    city: String,
    countryCode: String,
    countryName: String,
    latitude: Double,
    longitude: Double,
) = Airport(iata, name, city, countryCode, countryName, latitude, longitude)
