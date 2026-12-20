package com.stampbook.shared.data

import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.Trip
import com.stampbook.shared.model.TripNote
import com.stampbook.shared.model.TripPhotoRef
import kotlinx.coroutines.flow.Flow

/**
 * Single persistence boundary for the apps.
 * Reads are reactive [Flow]s so SwiftUI and Compose can both observe changes.
 */
interface StampbookRepository {
    fun observePassport(): Flow<Passport?>
    fun observeTickets(): Flow<List<FlightTicket>>
    fun observeStamps(): Flow<List<PassportStamp>>
    fun observeTrips(): Flow<List<Trip>>

    suspend fun getPassport(): Passport?
    suspend fun upsertPassport(passport: Passport)
    suspend fun updatePassportNationality(
        passportId: String,
        nationalityCode: String,
        holderName: String,
        coverVariant: String,
    )

    suspend fun getTicket(id: String): FlightTicket?
    suspend fun findTicketByFlight(
        flightNumber: String,
        flightDateIso: String,
        originIata: String,
        destinationIata: String,
    ): FlightTicket?

    suspend fun insertTicket(ticket: FlightTicket)
    suspend fun deleteTicket(id: String, deleteLinkedStamp: Boolean)

    suspend fun getStamp(id: String): PassportStamp?
    suspend fun getStampForTicket(ticketId: String): PassportStamp?
    suspend fun insertStamp(stamp: PassportStamp)
    suspend fun updateStampPosition(stampId: String, posX: Double, posY: Double)
    /** V3 Free-Place: move stamp to a page + position, assigning a free slot on that page. */
    suspend fun updateStampPlacement(stampId: String, pageNumber: Int, slotIndex: Int, posX: Double, posY: Double)
    suspend fun updateVisaPageCount(passportId: String, visaPageCount: Int)
    suspend fun deleteStamp(id: String)
    suspend fun listStamps(): List<PassportStamp>

    suspend fun insertTrip(trip: Trip)
    suspend fun getTrip(id: String): Trip?

    suspend fun insertPhotoRef(photo: TripPhotoRef)
    suspend fun photosForTrip(tripId: String): List<TripPhotoRef>

    suspend fun insertNote(note: TripNote)
    suspend fun notesForTrip(tripId: String): List<TripNote>
}
