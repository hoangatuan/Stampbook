package com.stampbook.shared

import app.cash.sqldelight.db.SqlDriver
import com.stampbook.shared.data.SqlDelightStampbookRepository
import com.stampbook.shared.data.StampbookRepository
import com.stampbook.shared.data.createStampbookDatabase
import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.directory.NationalityCatalog
import com.stampbook.shared.domain.Ids
import com.stampbook.shared.domain.ImportBoardingPassUseCase
import com.stampbook.shared.domain.ImportOutcome
import com.stampbook.shared.domain.StampMintService
import com.stampbook.shared.domain.SystemEpochClock
import com.stampbook.shared.model.Airline
import com.stampbook.shared.model.AirlineLiveryCatalog
import com.stampbook.shared.model.AirlineLiveryPalette
import com.stampbook.shared.model.Airport
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.ManualFlightInput
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportCoverPalette
import com.stampbook.shared.model.PassportCoverVariant
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.ResolvedStampStyle
import com.stampbook.shared.model.SampleBoardingPass
import com.stampbook.shared.model.StampTemplateCatalog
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
    fun allAirports(): List<Airport> = AirportDirectory.allAirports()
    fun allAirlines(): List<Airline> = AirportDirectory.allAirlines()
    fun searchAirports(query: String): List<Airport> = AirportDirectory.searchAirports(query)

    // === Nationality & Passport Cover Theming ===

    fun allNationalities(): List<NationalityEntry> = NationalityCatalog.allNationalities()
    fun nationality(iso2: String): NationalityEntry? = NationalityCatalog.nationality(iso2)
    fun searchNationalities(query: String): List<NationalityEntry> = NationalityCatalog.searchNationalities(query)

    fun coverPaletteFor(nationalityCode: String, variant: PassportCoverVariant? = null): PassportCoverPalette {
        val entry = NationalityCatalog.nationality(nationalityCode) ?: return PassportCoverPalette.NAVY_DEFAULT
        return NationalityCatalog.coverPaletteFor(entry, variant)
    }

    /** Returns true if this user needs to complete onboarding (no nationality set). */
    suspend fun needsOnboarding(): Boolean {
        val passport = repository.getPassport() ?: return true
        return passport.nationalityCode.isNullOrBlank()
    }

    /** Updates the passport with nationality, holder name, and cover variant. */
    suspend fun updatePassportNationality(
        nationalityCode: String,
        holderName: String,
        coverVariant: PassportCoverVariant = PassportCoverVariant.STANDARD,
    ) {
        val passport = repository.getPassport() ?: return
        repository.updatePassportNationality(
            passportId = passport.id,
            nationalityCode = nationalityCode,
            holderName = holderName,
            coverVariant = coverVariant.name,
        )
    }

    // === Airline Livery & Stamp Templates ===

    fun airlineLivery(airlineCode: String): AirlineLiveryPalette =
        AirlineLiveryCatalog.liveryFor(airlineCode)

    fun resolveStampStyle(stamp: PassportStamp): ResolvedStampStyle =
        StampTemplateCatalog.resolveStamp(
            countryCode = stamp.countryCode,
            countryName = stamp.countryName,
            airportIata = stamp.airportIata,
            stampType = stamp.stampType,
            dateIso = stamp.stampDateIso,
            rotationDeg = stamp.rotationDeg,
        )

    /** Get city name for an airport IATA code. */
    fun cityForAirport(iata: String): String = AirportDirectory.airport(iata)?.city ?: iata

    /**
     * Generate a simplified MRZ-style preview for the passport bio-data page.
     * Format: P<COUNTRY_CODE<<SURNAME<<GIVEN<NAMES<
     */
    fun generateMrzPreview(nationalityCode: String, holderName: String): String {
        val cleanedName = holderName.uppercase()
            .replace(Regex("[^A-Z\\s]"), "")
            .trim()
        if (cleanedName.isBlank()) return "P<${nationalityCode}<<"

        val parts = cleanedName.split(Regex("\\s+"))
        val surname = parts.firstOrNull() ?: ""
        val givenNames = parts.drop(1).joinToString("<")

        val mrzName = if (givenNames.isNotEmpty()) {
            "$surname<<$givenNames"
        } else {
            "$surname<<"
        }

        return "P<$nationalityCode$mrzName".take(44).padEnd(44, '<')
    }

    suspend fun bootstrap(displayName: String = "Traveler", homeAirportIata: String = "SIN") {
        if (repository.getPassport() != null) return
        repository.upsertPassport(
            Passport(
                id = Ids.newId(),
                displayName = displayName,
                coverTheme = "navy",
                homeAirportIata = homeAirportIata,
                createdAtEpochMs = SystemEpochClock.nowMs(),
                nationalityCode = null,
                holderName = null,
                coverVariant = null,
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

    /** V3: Update stamp position for free-place stamps. */
    suspend fun updateStampPosition(stampId: String, posX: Double, posY: Double) {
        repository.updateStampPosition(stampId, posX, posY)
    }

    /**
     * V3 Free-Place: place a stamp on the currently visible visa page.
     * Updates page number + free slot + normalized position together.
     */
    suspend fun placeStampOnPage(stampId: String, pageNumber: Int, posX: Double, posY: Double) {
        val page = pageNumber.coerceAtLeast(1)
        val existing = repository.listStamps().filter { it.id != stampId }
        val slot = StampMintService().nextSlotOnPage(existing, page)
        repository.updateStampPlacement(stampId, page, slot, posX, posY)
        // Ensure visa page count covers this page
        val passport = repository.getPassport() ?: return
        if (page > passport.visaPageCount) {
            repository.updateVisaPageCount(passport.id, page)
        }
    }

    /** Add a blank visa page and return the new page number. */
    suspend fun addVisaPage(): Int {
        val passport = repository.getPassport() ?: return 1
        val maxStamped = repository.listStamps().maxOfOrNull { it.pageNumber } ?: 0
        val next = maxOf(passport.visaPageCount, maxStamped) + 1
        repository.updateVisaPageCount(passport.id, next)
        return next
    }

    /** Effective visa page count (max of persisted count and highest stamped page). */
    suspend fun effectiveVisaPageCount(): Int {
        val passport = repository.getPassport()
        val maxStamped = repository.listStamps().maxOfOrNull { it.pageNumber } ?: 0
        return maxOf(passport?.visaPageCount ?: 1, maxStamped, 1)
    }

    /** Get the stamp created for a ticket (for stamp placement mode). */
    suspend fun getStampForTicket(ticketId: String): PassportStamp? =
        repository.getStampForTicket(ticketId)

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
