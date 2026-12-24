package com.stampbook.shared.geo

import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampType
import com.stampbook.shared.model.TicketSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// TicketStampStatus lives in this package.

class TravelStatsTest {
    @Test
    fun yearFilterAggregatesFlightsKmAirlinesAndRoutes() {
        val tickets = listOf(
            ticket("1", "SQ", "SIN", "LHR", "2026-03-01"),
            ticket("2", "JL", "SIN", "HND", "2026-06-15"),
            ticket("3", "SQ", "SIN", "LHR", "2025-11-20"),
            ticket("4", "AF", "CDG", "SIN", "2025-12-01"),
        )
        val all = TravelStats.ticketStatsForYear(tickets, "All")
        assertEquals(4, all.flightCount)
        assertEquals(3, all.uniqueAirlineCount)
        assertEquals(listOf(2026, 2025), all.years)
        assertEquals(3, all.routes.size) // SIN-LHR once, SIN-HND, CDG-SIN
        assertTrue(all.totalKm > 20_000)

        val y2026 = TravelStats.ticketStatsForYear(tickets, "2026")
        assertEquals(2, y2026.flightCount)
        assertEquals(2, y2026.uniqueAirlineCount)
        assertEquals(2, y2026.routes.size)
        assertEquals(listOf(2026, 2025), y2026.years)

        val y2025 = TravelStats.ticketStatsForYear(tickets, "2025")
        assertEquals(2, y2025.flightCount)
        assertTrue(y2025.totalKm > 10_000)
    }

    @Test
    fun stampedPageAndBadgeLabels() {
        val stamps = listOf(
            stamp(ticketId = "1", page = 4, country = "GB", countryName = "United Kingdom", airport = "LHR"),
            stamp(ticketId = "2", page = 1, country = "JP", countryName = "Japan", airport = "HND"),
        )
        assertEquals(4, TravelStats.stampedPageForTicket("1", stamps))
        assertEquals("Page 04 · Stamped", TravelStats.stampedBadgeLabel(4))
        assertEquals("Pending", TravelStats.stampedBadgeLabel(null))
        assertNull(TravelStats.stampedPageForTicket("missing", stamps))

        val stampedTicket = ticket("1", "SQ", "SIN", "LHR", "2026-01-01")
        val info = TravelStats.ticketTravelInfo(stampedTicket, stamps)
        assertTrue(info.distanceKm in 10800..10950)
        assertEquals(4, info.stampedPage)
        assertEquals(TicketStampStatus.STAMPED, TravelStats.ticketStampStatus(stampedTicket, stamps))
        assertEquals("Page 04 · Stamped", TravelStats.ticketBadgeLabel(stampedTicket, stamps))

        val domestic = ticket("d", "JL", "NRT", "KIX", "2026-02-01")
        assertEquals(TicketStampStatus.DOMESTIC, TravelStats.ticketStampStatus(domestic, emptyList()))
        assertEquals("Domestic", TravelStats.ticketBadgeLabel(domestic, emptyList()))

        val pending = ticket("p", "SQ", "SIN", "NRT", "2026-03-01")
        assertEquals(TicketStampStatus.PENDING, TravelStats.ticketStampStatus(pending, emptyList()))
        assertEquals("Tap to Stamp", TravelStats.ticketBadgeLabel(pending, emptyList()))
    }

    @Test
    fun passportCountrySummariesAndProgress() {
        val stamps = listOf(
            stamp("1", 1, "JP", "Japan", "NRT"),
            stamp("2", 1, "JP", "Japan", "HND"),
            stamp("3", 2, "SG", "Singapore", "SIN"),
            stamp("4", 2, "GB", "United Kingdom", "LHR"),
        )
        val countries = TravelStats.passportCountrySummaries(stamps)
        assertEquals(3, countries.size)
        val japan = countries.first { it.countryCode == "JP" }
        assertEquals(2, japan.airportCount)
        assertEquals(2, japan.stampCount)
        assertTrue(japan.flagEmoji.isNotEmpty())
        assertTrue(TravelStats.passportProgressCaption(stamps).contains("3 / 195 countries"))
        assertTrue(TravelStats.passportProgressFraction(stamps) in 0f..1f)
    }

    @Test
    fun formatKmUsesThousandsSeparators() {
        assertEquals("10,881", TravelStats.formatKm(10_881))
        assertEquals("530", TravelStats.formatKm(530))
        assertEquals("0", TravelStats.formatKm(0))
    }

    private fun ticket(
        id: String,
        airline: String,
        origin: String,
        dest: String,
        date: String,
    ) = FlightTicket(
        id = id,
        rawBcbp = null,
        airlineCode = airline,
        airlineName = airline,
        flightNumber = "1",
        originIata = origin,
        destinationIata = dest,
        flightDateIso = date,
        seat = null,
        gate = null,
        cabinClass = null,
        passengerName = null,
        pnr = null,
        source = TicketSource.MANUAL,
        tripId = null,
        createdAtEpochMs = 0L,
    )

    private fun stamp(
        ticketId: String,
        page: Int,
        country: String,
        countryName: String,
        airport: String,
    ) = PassportStamp(
        id = "s-$ticketId",
        countryCode = country,
        countryName = countryName,
        airportIata = airport,
        cityName = airport,
        stampType = StampType.ARRIVAL,
        stampDateIso = "2026-01-01",
        artVariant = "a",
        pageNumber = page,
        slotIndex = 0,
        rotationDeg = 0.0,
        ticketId = ticketId,
        tripId = null,
        createdAtEpochMs = 0L,
    )
}
