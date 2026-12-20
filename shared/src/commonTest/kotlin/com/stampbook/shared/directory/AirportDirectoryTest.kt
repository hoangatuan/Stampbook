package com.stampbook.shared.directory

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AirportDirectoryTest {
    private val required = listOf(
        "SIN", "NRT", "HND", "KIX", "ICN", "ZRH", "CDG", "LHR", "SYD", "MEL",
        "DPS", "BKK", "HKG", "TPE", "SFO", "JFK", "LAX", "DXB", "DOH", "FRA", "AMS",
    )

    @Test
    fun containsRequiredMajorAirports() {
        required.forEach { iata ->
            val airport = AirportDirectory.airport(iata)
            assertNotNull(airport, "missing $iata")
            assertEquals(iata, airport.iata)
            assertTrue(airport.city.isNotBlank())
            assertTrue(airport.countryCode.length == 2)
        }
        assertTrue(AirportDirectory.allAirports().size in 40..60)
    }

    @Test
    fun lookupIsCaseInsensitiveAndSearchFindsCities() {
        assertEquals("Tokyo", AirportDirectory.airport("nrt")?.city)
        assertTrue(AirportDirectory.searchAirports("zurich").any { it.iata == "ZRH" })
        assertNull(AirportDirectory.airport("ZZZ"))
    }

    @Test
    fun airlineLookupAndFallback() {
        val sq = AirportDirectory.airline("sq")
        assertNotNull(sq)
        assertEquals("Singapore Airlines", sq.name)
        assertTrue(sq.accentHex.startsWith("#"))

        val unknown = AirportDirectory.airlineOrFallback("ZZ")
        assertEquals("ZZ", unknown.iata)
        assertEquals(AirportDirectory.FALLBACK_AIRLINE_ACCENT, unknown.accentHex)
    }
}
