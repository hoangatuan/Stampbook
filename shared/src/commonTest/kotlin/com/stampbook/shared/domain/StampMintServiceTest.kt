package com.stampbook.shared.domain

import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampType
import com.stampbook.shared.model.TicketSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StampMintServiceTest {
    private val mint = StampMintService(clock = EpochClock { 1_700_000_000_000L })

    @Test
    fun keepsMintingOnPreferredPageWithoutFourStampOverflow() {
        val existing = mutableListOf<PassportStamp>()
        repeat(4) { index ->
            val stamp = mint.mintArrivalStamp(ticket("t$index", "NRT"), existing)
            assertEquals(1, stamp.pageNumber)
            assertEquals(index, stamp.slotIndex)
            existing += stamp
        }
        // V3 Free-Place: no rigid 4-per-page auto-overflow — 5th stays on page 1
        val fifth = mint.mintArrivalStamp(ticket("t4", "ZRH"), existing)
        assertEquals(1, fifth.pageNumber)
        assertEquals(4, fifth.slotIndex)
    }

    @Test
    fun fillsAGapLeftByADeletedStamp() {
        val first = mint.mintArrivalStamp(ticket("a", "CDG"), emptyList())
        val second = mint.mintArrivalStamp(ticket("b", "DPS"), listOf(first))
        val third = mint.mintArrivalStamp(ticket("c", "NRT"), listOf(first, second))
        val remaining = listOf(first, third) // slot 1 was removed
        val replacement = mint.mintArrivalStamp(ticket("d", "BKK"), remaining)
        assertEquals(1, replacement.pageNumber)
        assertEquals(1, replacement.slotIndex)
    }

    @Test
    fun tiltAndArtStayInsideTheDesignedRangeAndAreDeterministic() {
        val ticket = ticket("stable-id", "NRT")
        val a = mint.mintArrivalStamp(ticket, emptyList())
        val b = mint.mintArrivalStamp(ticket, emptyList())
        assertEquals(a.rotationDeg, b.rotationDeg)
        assertEquals(a.artVariant, b.artVariant)
        assertTrue(a.rotationDeg in -7.0..7.0)
        assertTrue(a.artVariant in StampMintService.ART_VARIANTS)
        assertEquals(StampType.ARRIVAL, a.stampType)
        assertEquals("JP", a.countryCode)
        assertEquals("Tokyo", a.cityName)
    }

    private fun ticket(id: String, destination: String) = FlightTicket(
        id = id,
        rawBcbp = null,
        airlineCode = "SQ",
        airlineName = "Singapore Airlines",
        flightNumber = "12",
        originIata = "SIN",
        destinationIata = destination,
        flightDateIso = "2026-02-14",
        seat = "12A",
        gate = null,
        cabinClass = "Y",
        passengerName = "TAN/WEI MING",
        pnr = "SQ8K2P",
        source = TicketSource.SAMPLE,
        tripId = null,
        createdAtEpochMs = 0L,
    )
}
