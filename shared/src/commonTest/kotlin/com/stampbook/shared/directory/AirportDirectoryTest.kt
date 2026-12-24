package com.stampbook.shared.directory

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AirportDirectoryTest {
    private val required = listOf(
        "SIN", "SGN", "HAN", "DAD", "NRT", "HND", "KIX", "ICN", "GMP",
        "CDG", "LHR", "JFK", "LAX", "SYD", "DXB", "ZRH", "BKK", "HKG", "TPE",
        "SFO", "DOH", "FRA", "AMS", "PVG", "PEK",
    )

    @Test
    fun worldwideCatalogExceedsOneThousandAirports() {
        val all = AirportDirectory.allAirports()
        assertTrue(all.size > 1_000, "expected >1000 airports, got ${all.size}")
        assertTrue(all.size < 10_000, "catalog unexpectedly huge: ${all.size}")
        all.forEach { airport ->
            assertEquals(3, airport.iata.length)
            assertTrue(airport.iata.all { it in 'A'..'Z' })
            assertTrue(airport.name.isNotBlank())
            assertTrue(airport.city.isNotBlank())
            assertEquals(2, airport.countryCode.length)
            assertTrue(airport.countryName.isNotBlank())
            assertTrue(airport.latitude in -90.0..90.0)
            assertTrue(airport.longitude in -180.0..180.0)
        }
    }

    @Test
    fun containsRequiredMajorAirports() {
        required.forEach { iata ->
            val airport = AirportDirectory.airport(iata)
            assertNotNull(airport, "missing $iata")
            assertEquals(iata, airport.iata)
            assertTrue(airport.city.isNotBlank())
            assertTrue(airport.countryCode.length == 2)
        }
    }

    @Test
    fun lookupIsCaseInsensitiveAndSearchRanksExactIataFirst() {
        assertEquals("Tokyo", AirportDirectory.airport("nrt")?.city)
        assertNull(AirportDirectory.airport("ZZZ"))

        val sin = AirportDirectory.searchAirports("SIN")
        assertTrue(sin.isNotEmpty())
        assertEquals("SIN", sin.first().iata)
        assertTrue(sin.size <= 40)

        val zurich = AirportDirectory.searchAirports("zurich")
        assertTrue(zurich.any { it.iata == "ZRH" })

        val singapore = AirportDirectory.search("Singapore")
        assertTrue(singapore.any { it.iata == "SIN" })
        assertTrue(singapore.size <= 40)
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

    @Test
    fun hongKongAndTaiwanRemainDistinctFromChina() {
        assertEquals("HK", AirportDirectory.airport("HKG")?.countryCode)
        assertEquals("TW", AirportDirectory.airport("TPE")?.countryCode)
        assertEquals("CN", AirportDirectory.airport("PVG")?.countryCode)
        assertFalseDomestic("PVG", "HKG")
        assertTrue(AirportDirectory.isDomesticFlight("PVG", "PEK"))
    }

    private fun assertFalseDomestic(origin: String, dest: String) {
        assertTrue(!AirportDirectory.isDomesticFlight(origin, dest))
    }
}
