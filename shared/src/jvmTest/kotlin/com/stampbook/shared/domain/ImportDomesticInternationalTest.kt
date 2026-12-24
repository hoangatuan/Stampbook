package com.stampbook.shared.domain

import com.stampbook.shared.createInMemoryStampbookSdk
import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.model.ManualFlightInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ImportDomesticInternationalTest {
    @Test
    fun domesticHelperRecognizesSameCountryAndCrossBorderTerritories() {
        assertTrue(AirportDirectory.isDomesticFlight("NRT", "KIX"))
        assertTrue(AirportDirectory.isDomesticFlight("SFO", "JFK"))
        assertTrue(AirportDirectory.isDomesticFlight("SGN", "HAN"))
        assertFalse(AirportDirectory.isDomesticFlight("SIN", "NRT"))
        // HK is a distinct ISO-2 from CN — still stamps
        assertFalse(AirportDirectory.isDomesticFlight("PVG", "HKG"))
    }

    @Test
    fun domesticFlightsSaveTicketWithZeroStamps() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()

        for ((origin, dest) in listOf("NRT" to "KIX", "SFO" to "JFK", "SGN" to "HAN")) {
            val outcome = sdk.importManual(
                ManualFlightInput(
                    airlineCode = "",
                    flightNumber = "",
                    originIata = origin,
                    destinationIata = dest,
                    flightDateIso = "2026-06-01",
                ),
            )
            val collected = assertIs<ImportOutcome.Collected>(outcome)
            assertEquals(1, collected.tickets.size)
            assertEquals(0, collected.stamps.size)
            assertEquals(origin, collected.tickets.single().originIata)
            assertEquals(dest, collected.tickets.single().destinationIata)
        }

        assertEquals(3, sdk.repository.observeTickets().first().size)
        assertEquals(0, sdk.repository.observeStamps().first().size)
    }

    @Test
    fun internationalFlightsSaveTicketAndMintOneStamp() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()

        for ((origin, dest) in listOf("SIN" to "NRT", "PVG" to "HKG")) {
            val outcome = sdk.importManual(
                ManualFlightInput(
                    airlineCode = "SQ",
                    flightNumber = "99",
                    originIata = origin,
                    destinationIata = dest,
                    flightDateIso = "2026-07-15",
                ),
            )
            val collected = assertIs<ImportOutcome.Collected>(outcome)
            assertEquals(1, collected.tickets.size)
            assertEquals(1, collected.stamps.size)
            assertEquals(dest, collected.stamps.single().airportIata)
        }

        assertEquals(2, sdk.repository.observeTickets().first().size)
        assertEquals(2, sdk.repository.observeStamps().first().size)
    }

    @Test
    fun deleteUnconfirmedStampLeavesPendingInternationalTicket() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()
        val collected = assertIs<ImportOutcome.Collected>(
            sdk.importManual(
                ManualFlightInput(
                    airlineCode = "",
                    flightNumber = "",
                    originIata = "SIN",
                    destinationIata = "CDG",
                    flightDateIso = "2026-08-01",
                ),
            ),
        )
        val stamp = collected.stamps.single()
        sdk.deleteUnconfirmedStamp(stamp.id)
        assertEquals(1, sdk.repository.observeTickets().first().size)
        assertEquals(0, sdk.repository.observeStamps().first().size)

        val reminted = sdk.mintStampForTicket(collected.tickets.single().id)
        assertEquals(1, sdk.repository.observeStamps().first().size)
        assertEquals(stamp.airportIata, reminted!!.airportIata)
    }
}
