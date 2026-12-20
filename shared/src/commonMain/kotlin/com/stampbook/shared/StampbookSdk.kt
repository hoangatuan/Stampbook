package com.stampbook.shared

import app.cash.sqldelight.db.SqlDriver
import com.stampbook.shared.data.SqlDelightStampbookRepository
import com.stampbook.shared.data.StampbookRepository
import com.stampbook.shared.data.createStampbookDatabase
import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.domain.Ids
import com.stampbook.shared.domain.ImportBoardingPassUseCase
import com.stampbook.shared.domain.ImportOutcome
import com.stampbook.shared.domain.SystemEpochClock
import com.stampbook.shared.model.Airline
import com.stampbook.shared.model.Airport
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.ManualFlightInput
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.SampleBoardingPass
import com.stampbook.shared.model.TicketSource
import com.stampbook.shared.model.Trip
import com.stampbook.shared.sample.SampleBoardingPasses
import kotlinx.coroutines.flow.Flow

/**
 * Facade the native apps talk to.
 * SKIE turns the Flow returns into Swift AsyncSequence and the suspend
 * functions into async/await.
 */
class StampbookSdk(
    val repository: StampbookRepository,
    private val importer: ImportBoardingPassUseCase,
) {
    fun observePassport(): Flow<Passport?> = repository.observePassport()
    fun observeTickets(): Flow<List<FlightTicket>> = repository.observeTickets()
    fun observeStamps(): Flow<List<PassportStamp>> = repository.observeStamps()
    fun observeTrips(): Flow<List<Trip>> = repository.observeTrips()

    fun samplePasses(): List<SampleBoardingPass> = SampleBoardingPasses.all

    fun airport(iata: String): Airport? = AirportDirectory.airport(iata)
    fun airline(iata: String): Airline = AirportDirectory.airlineOrFallback(iata)
    fun searchAirports(query: String): List<Airport> = AirportDirectory.searchAirports(query)

    suspend fun bootstrap(displayName: String = "Traveler", homeAirportIata: String = "SIN") {
        if (repository.getPassport() != null) return
        repository.upsertPassport(
            Passport(
                id = Ids.newId(),
                displayName = displayName,
                coverTheme = "navy",
                homeAirportIata = homeAirportIata,
                createdAtEpochMs = SystemEpochClock.nowMs(),
            ),
        )
    }

    suspend fun importRaw(rawBcbp: String, source: TicketSource = TicketSource.SCAN): ImportOutcome =
        importer.importRaw(rawBcbp, source)

    /** Swift-friendly overload so iOS does not have to spell the Kotlin enum. */
    suspend fun importScanned(rawBcbp: String): ImportOutcome =
        importer.importRaw(rawBcbp, TicketSource.SCAN)

    suspend fun importSample(sampleId: String): ImportOutcome = importer.importSample(sampleId)

    suspend fun importManual(input: ManualFlightInput): ImportOutcome = importer.importManual(input)

    suspend fun deleteTicket(ticketId: String, deleteLinkedStamp: Boolean) {
        repository.deleteTicket(ticketId, deleteLinkedStamp)
    }

    companion object {
        fun create(driver: SqlDriver): StampbookSdk {
            val database = createStampbookDatabase(driver)
            val repository = SqlDelightStampbookRepository(database)
            return StampbookSdk(
                repository = repository,
                importer = ImportBoardingPassUseCase(repository),
            )
        }
    }
}
