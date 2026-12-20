package com.stampbook.shared.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.stampbook.shared.createInMemoryStampbookSdk
import com.stampbook.shared.db.StampbookDatabase
import com.stampbook.shared.domain.ImportOutcome
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampType
import com.stampbook.shared.model.TicketSource
import com.stampbook.shared.model.Trip
import com.stampbook.shared.model.TripNote
import com.stampbook.shared.model.TripPhotoRef
import com.stampbook.shared.model.ManualFlightInput
import com.stampbook.shared.sample.SampleBoardingPasses
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SqlDelightRepositoryTest {
    @Test
    fun passportTicketStampCrudAndReactiveQueries() = runTest {
        val repository = freshRepository()

        val passport = Passport(
            id = "p1",
            displayName = "Ada",
            coverTheme = "navy",
            homeAirportIata = "SIN",
            createdAtEpochMs = 10L,
            nationalityCode = "SG",
            holderName = "Ada Lovelace",
            coverVariant = "STANDARD",
        )
        repository.upsertPassport(passport)
        assertEquals(passport, repository.getPassport())
        assertEquals(passport, repository.observePassport().first())

        val ticket = sampleTicket("t1")
        repository.insertTicket(ticket)
        assertEquals(ticket, repository.getTicket("t1"))
        assertEquals(listOf(ticket), repository.observeTickets().first())
        assertEquals(
            ticket,
            repository.findTicketByFlight("12", "2026-02-14", "SIN", "NRT"),
        )

        val stamp = sampleStamp("s1", "t1", page = 1, slot = 0)
        repository.insertStamp(stamp)
        assertEquals(stamp, repository.getStamp("s1"))
        assertEquals(stamp, repository.getStampForTicket("t1"))
        assertEquals(listOf(stamp), repository.observeStamps().first())

        repository.deleteTicket("t1", deleteLinkedStamp = true)
        assertNull(repository.getTicket("t1"))
        assertTrue(repository.observeStamps().first().isEmpty())
    }

    @Test
    fun phaseTwoTripPhotoAndNoteTablesRoundTrip() = runTest {
        val repository = freshRepository()
        val trip = Trip(
            id = "trip1",
            title = "Japan spring",
            startDateIso = "2026-02-14",
            endDateIso = "2026-02-20",
            primaryCountryCode = "JP",
            notes = "Cherry blossoms",
            createdAtEpochMs = 20L,
        )
        repository.insertTrip(trip)
        assertEquals(trip, repository.getTrip("trip1"))
        assertEquals(listOf(trip), repository.observeTrips().first())

        val photo = TripPhotoRef(
            id = "ph1",
            tripId = "trip1",
            ticketId = null,
            platformAssetId = "ph://asset-1",
            capturedAtEpochMs = 30L,
            latitude = 35.77,
            longitude = 140.39,
            caption = "Narita arrival",
        )
        repository.insertPhotoRef(photo)
        assertEquals(listOf(photo), repository.photosForTrip("trip1"))

        val note = TripNote(
            id = "n1",
            tripId = "trip1",
            ticketId = null,
            body = "Ramen near the station",
            createdAtEpochMs = 40L,
        )
        repository.insertNote(note)
        assertEquals(listOf(note), repository.notesForTrip("trip1"))
    }

    @Test
    fun importSampleCreatesTicketAndArrivalStampThenRejectsDuplicate() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()

        val first = sdk.importSample("sin-nrt")
        val collected = assertIs<ImportOutcome.Collected>(first)
        assertEquals(1, collected.tickets.size)
        assertEquals("NRT", collected.tickets.single().destinationIata)
        assertEquals(1, collected.stamps.single().pageNumber)
        assertEquals(0, collected.stamps.single().slotIndex)
        assertEquals(StampType.ARRIVAL, collected.stamps.single().stampType)

        val second = sdk.importRaw(SampleBoardingPasses.byId("sin-nrt")!!.rawBcbp)
        assertIs<ImportOutcome.AlreadyCollected>(second)
        assertEquals(1, sdk.repository.observeTickets().first().size)
        assertEquals(1, sdk.repository.observeStamps().first().size)
    }

    @Test
    fun importingFourSamplesFillsOnePassportPage() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()
        SampleBoardingPasses.all.forEach { sample ->
            assertIs<ImportOutcome.Collected>(sdk.importSample(sample.id))
        }
        val stamps = sdk.repository.observeStamps().first()
        assertEquals(4, stamps.size)
        assertEquals(setOf(0, 1, 2, 3), stamps.map { it.slotIndex }.toSet())
        assertTrue(stamps.all { it.pageNumber == 1 })
        assertNotNull(sdk.repository.getPassport())
    }

    @Test
    fun importManualWithOptionalAirlineAndFlightNumber() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()

        // Import a flight with only From, To, Date (no airline or flight number)
        val input = ManualFlightInput(
            airlineCode = "",
            flightNumber = "",
            originIata = "SIN",
            destinationIata = "NRT",
            flightDateIso = "2026-03-15",
            seat = null,
            gate = null,
            cabinClass = null,
            passengerName = "Test Traveler",
            pnr = null,
        )
        val outcome = sdk.importManual(input)
        val collected = assertIs<ImportOutcome.Collected>(outcome)

        assertEquals(1, collected.tickets.size)
        val ticket = collected.tickets.single()
        assertEquals("", ticket.airlineCode)
        assertEquals("", ticket.airlineName)
        assertEquals("", ticket.flightNumber)
        assertEquals("SIN", ticket.originIata)
        assertEquals("NRT", ticket.destinationIata)
        assertEquals("2026-03-15", ticket.flightDateIso)

        assertEquals(1, collected.stamps.size)
        val stamp = collected.stamps.single()
        assertEquals("JP", stamp.countryCode)
        assertEquals("NRT", stamp.airportIata)
    }

    @Test
    fun placeStampOnPageUpdatesPageSlotAndPosition() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()
        val collected = assertIs<ImportOutcome.Collected>(sdk.importSample("sin-nrt"))
        val stamp = collected.stamps.single()

        // Create a blank second page, then place the stamp there
        val newPage = sdk.addVisaPage()
        assertEquals(2, newPage)
        assertEquals(2, sdk.effectiveVisaPageCount())

        sdk.placeStampOnPage(stamp.id, pageNumber = 2, posX = 0.33, posY = 0.66)
        val placed = sdk.repository.observeStamps().first().single()
        assertEquals(2, placed.pageNumber)
        assertEquals(0, placed.slotIndex)
        assertEquals(0.33, placed.posX, 0.0001)
        assertEquals(0.66, placed.posY, 0.0001)
        assertEquals(2, sdk.repository.getPassport()!!.visaPageCount)
    }

    @Test
    fun addVisaPagePersistsBlankPageCount() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()
        assertEquals(1, sdk.effectiveVisaPageCount())
        assertEquals(2, sdk.addVisaPage())
        assertEquals(3, sdk.addVisaPage())
        assertEquals(3, sdk.repository.getPassport()!!.visaPageCount)
        assertEquals(3, sdk.effectiveVisaPageCount())
    }

    @Test
    fun importManualWithAirlineButNoFlightNumber() = runTest {
        val sdk = createInMemoryStampbookSdk()
        sdk.bootstrap()

        val input = ManualFlightInput(
            airlineCode = "SQ",
            flightNumber = "",
            originIata = "SIN",
            destinationIata = "HND",
            flightDateIso = "2026-04-01",
            seat = "1A",
            gate = "C12",
            cabinClass = "J",
            passengerName = "Business Traveler",
            pnr = null,
        )
        val outcome = sdk.importManual(input)
        val collected = assertIs<ImportOutcome.Collected>(outcome)

        val ticket = collected.tickets.single()
        assertEquals("SQ", ticket.airlineCode)
        assertEquals("Singapore Airlines", ticket.airlineName)
        assertEquals("", ticket.flightNumber)
        assertEquals("1A", ticket.seat)
        assertEquals("C12", ticket.gate)
    }

    private fun freshRepository(): StampbookRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        StampbookDatabase.Schema.create(driver)
        return SqlDelightStampbookRepository(createStampbookDatabase(driver))
    }

    private fun sampleTicket(id: String) = FlightTicket(
        id = id,
        rawBcbp = "raw",
        airlineCode = "SQ",
        airlineName = "Singapore Airlines",
        flightNumber = "12",
        originIata = "SIN",
        destinationIata = "NRT",
        flightDateIso = "2026-02-14",
        seat = "12A",
        gate = "B2",
        cabinClass = "Y",
        passengerName = "TAN/WEI MING",
        pnr = "SQ8K2P",
        source = TicketSource.SAMPLE,
        tripId = null,
        createdAtEpochMs = 11L,
    )

    private fun sampleStamp(id: String, ticketId: String, page: Int, slot: Int) = PassportStamp(
        id = id,
        countryCode = "JP",
        countryName = "Japan",
        airportIata = "NRT",
        cityName = "Tokyo",
        stampType = StampType.ARRIVAL,
        stampDateIso = "2026-02-14",
        artVariant = "classic-round",
        pageNumber = page,
        slotIndex = slot,
        rotationDeg = -3.0,
        ticketId = ticketId,
        tripId = null,
        createdAtEpochMs = 12L,
    )
}
