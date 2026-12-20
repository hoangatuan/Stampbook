package com.stampbook.shared.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.stampbook.shared.db.Flight_ticket
import com.stampbook.shared.db.Passport as PassportRow
import com.stampbook.shared.db.Passport_stamp
import com.stampbook.shared.db.StampbookDatabase
import com.stampbook.shared.db.Trip as TripRow
import com.stampbook.shared.db.Trip_note
import com.stampbook.shared.db.Trip_photo_ref
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampType
import com.stampbook.shared.model.TicketSource
import com.stampbook.shared.model.Trip
import com.stampbook.shared.model.TripNote
import com.stampbook.shared.model.TripPhotoRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * SQLDelight-backed repository. Generated row classes stay inside this file;
 * callers only see domain models.
 */
class SqlDelightStampbookRepository(
    private val database: StampbookDatabase,
) : StampbookRepository {
    private val queries get() = database.stampbookDatabaseQueries

    override fun observePassport(): Flow<Passport?> =
        queries.selectPassport().asFlow().mapToOneOrNull(Dispatchers.Default).map { it?.toDomain() }

    override fun observeTickets(): Flow<List<FlightTicket>> =
        queries.selectAllTickets().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { it.toDomain() }
        }

    override fun observeStamps(): Flow<List<PassportStamp>> =
        queries.selectAllStamps().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { it.toDomain() }
        }

    override fun observeTrips(): Flow<List<Trip>> =
        queries.selectAllTrips().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { it.toDomain() }
        }

    override suspend fun getPassport(): Passport? = withContext(Dispatchers.Default) {
        queries.selectPassport().executeAsOneOrNull()?.toDomain()
    }

    override suspend fun upsertPassport(passport: Passport) {
        withContext(Dispatchers.Default) {
            queries.upsertPassport(
                id = passport.id,
                display_name = passport.displayName,
                cover_theme = passport.coverTheme,
                home_airport_iata = passport.homeAirportIata,
                created_at_epoch_ms = passport.createdAtEpochMs,
                nationality_code = passport.nationalityCode,
                holder_name = passport.holderName,
                cover_variant = passport.coverVariant,
                visa_page_count = passport.visaPageCount.toLong(),
            )
        }
    }

    override suspend fun updatePassportNationality(
        passportId: String,
        nationalityCode: String,
        holderName: String,
        coverVariant: String,
    ) {
        withContext(Dispatchers.Default) {
            queries.updatePassportNationality(
                nationality_code = nationalityCode,
                holder_name = holderName,
                cover_variant = coverVariant,
                id = passportId,
            )
        }
    }

    override suspend fun getTicket(id: String): FlightTicket? = withContext(Dispatchers.Default) {
        queries.selectTicketById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun findTicketByFlight(
        flightNumber: String,
        flightDateIso: String,
        originIata: String,
        destinationIata: String,
    ): FlightTicket? = withContext(Dispatchers.Default) {
        queries.selectTicketByFlight(
            flight_number = flightNumber,
            flight_date_iso = flightDateIso,
            origin_iata = originIata,
            destination_iata = destinationIata,
        ).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun insertTicket(ticket: FlightTicket) {
        withContext(Dispatchers.Default) {
            queries.insertTicket(
                id = ticket.id,
                raw_bcbp = ticket.rawBcbp,
                airline_code = ticket.airlineCode,
                airline_name = ticket.airlineName,
                flight_number = ticket.flightNumber,
                origin_iata = ticket.originIata,
                destination_iata = ticket.destinationIata,
                flight_date_iso = ticket.flightDateIso,
                seat = ticket.seat,
                gate = ticket.gate,
                cabin_class = ticket.cabinClass,
                passenger_name = ticket.passengerName,
                pnr = ticket.pnr,
                source = ticket.source.name,
                trip_id = ticket.tripId,
                created_at_epoch_ms = ticket.createdAtEpochMs,
            )
        }
    }

    override suspend fun deleteTicket(id: String, deleteLinkedStamp: Boolean) {
        withContext(Dispatchers.Default) {
            database.transaction {
                if (deleteLinkedStamp) {
                    queries.deleteStampsForTicket(id)
                }
                queries.deleteTicket(id)
            }
        }
    }

    override suspend fun getStamp(id: String): PassportStamp? = withContext(Dispatchers.Default) {
        queries.selectStampById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getStampForTicket(ticketId: String): PassportStamp? =
        withContext(Dispatchers.Default) {
            queries.selectStampByTicketId(ticketId).executeAsOneOrNull()?.toDomain()
        }

    override suspend fun insertStamp(stamp: PassportStamp) {
        withContext(Dispatchers.Default) {
            queries.insertStamp(
                id = stamp.id,
                country_code = stamp.countryCode,
                country_name = stamp.countryName,
                airport_iata = stamp.airportIata,
                city_name = stamp.cityName,
                stamp_type = stamp.stampType.name,
                stamp_date_iso = stamp.stampDateIso,
                art_variant = stamp.artVariant,
                page_number = stamp.pageNumber.toLong(),
                slot_index = stamp.slotIndex.toLong(),
                rotation_deg = stamp.rotationDeg,
                ticket_id = stamp.ticketId,
                trip_id = stamp.tripId,
                created_at_epoch_ms = stamp.createdAtEpochMs,
                pos_x = stamp.posX,
                pos_y = stamp.posY,
            )
        }
    }

    override suspend fun updateStampPosition(stampId: String, posX: Double, posY: Double) {
        withContext(Dispatchers.Default) {
            queries.updateStampPosition(posX, posY, stampId)
        }
    }

    override suspend fun updateStampPlacement(
        stampId: String,
        pageNumber: Int,
        slotIndex: Int,
        posX: Double,
        posY: Double,
    ) {
        withContext(Dispatchers.Default) {
            queries.updateStampPlacement(
                page_number = pageNumber.toLong(),
                slot_index = slotIndex.toLong(),
                pos_x = posX,
                pos_y = posY,
                id = stampId,
            )
        }
    }

    override suspend fun updateVisaPageCount(passportId: String, visaPageCount: Int) {
        withContext(Dispatchers.Default) {
            queries.updateVisaPageCount(visa_page_count = visaPageCount.toLong(), id = passportId)
        }
    }

    override suspend fun deleteStamp(id: String) {
        withContext(Dispatchers.Default) {
            queries.deleteStamp(id)
        }
    }

    override suspend fun listStamps(): List<PassportStamp> = withContext(Dispatchers.Default) {
        queries.selectAllStamps().executeAsList().map { it.toDomain() }
    }

    override suspend fun insertTrip(trip: Trip) {
        withContext(Dispatchers.Default) {
            queries.insertTrip(
                id = trip.id,
                title = trip.title,
                start_date_iso = trip.startDateIso,
                end_date_iso = trip.endDateIso,
                primary_country_code = trip.primaryCountryCode,
                notes = trip.notes,
                created_at_epoch_ms = trip.createdAtEpochMs,
            )
        }
    }

    override suspend fun getTrip(id: String): Trip? = withContext(Dispatchers.Default) {
        queries.selectTripById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun insertPhotoRef(photo: TripPhotoRef) {
        withContext(Dispatchers.Default) {
            queries.insertPhotoRef(
                id = photo.id,
                trip_id = photo.tripId,
                ticket_id = photo.ticketId,
                platform_asset_id = photo.platformAssetId,
                captured_at_epoch_ms = photo.capturedAtEpochMs,
                latitude = photo.latitude,
                longitude = photo.longitude,
                caption = photo.caption,
            )
        }
    }

    override suspend fun photosForTrip(tripId: String): List<TripPhotoRef> =
        withContext(Dispatchers.Default) {
            queries.selectPhotosForTrip(tripId).executeAsList().map { it.toDomain() }
        }

    override suspend fun insertNote(note: TripNote) {
        withContext(Dispatchers.Default) {
            queries.insertNote(
                id = note.id,
                trip_id = note.tripId,
                ticket_id = note.ticketId,
                body = note.body,
                created_at_epoch_ms = note.createdAtEpochMs,
            )
        }
    }

    override suspend fun notesForTrip(tripId: String): List<TripNote> =
        withContext(Dispatchers.Default) {
            queries.selectNotesForTrip(tripId).executeAsList().map { it.toDomain() }
        }
}

private fun PassportRow.toDomain() = Passport(
    id = id,
    displayName = display_name,
    coverTheme = cover_theme,
    homeAirportIata = home_airport_iata,
    createdAtEpochMs = created_at_epoch_ms,
    nationalityCode = nationality_code,
    holderName = holder_name,
    coverVariant = cover_variant,
    visaPageCount = visa_page_count.toInt().coerceAtLeast(1),
)

private fun Flight_ticket.toDomain() = FlightTicket(
    id = id,
    rawBcbp = raw_bcbp,
    airlineCode = airline_code,
    airlineName = airline_name,
    flightNumber = flight_number,
    originIata = origin_iata,
    destinationIata = destination_iata,
    flightDateIso = flight_date_iso,
    seat = seat,
    gate = gate,
    cabinClass = cabin_class,
    passengerName = passenger_name,
    pnr = pnr,
    source = runCatching { TicketSource.valueOf(source) }.getOrDefault(TicketSource.MANUAL),
    tripId = trip_id,
    createdAtEpochMs = created_at_epoch_ms,
)

private fun Passport_stamp.toDomain() = PassportStamp(
    id = id,
    countryCode = country_code,
    countryName = country_name,
    airportIata = airport_iata,
    cityName = city_name,
    stampType = runCatching { StampType.valueOf(stamp_type) }.getOrDefault(StampType.ARRIVAL),
    stampDateIso = stamp_date_iso,
    artVariant = art_variant,
    pageNumber = page_number.toInt(),
    slotIndex = slot_index.toInt(),
    rotationDeg = rotation_deg,
    ticketId = ticket_id,
    tripId = trip_id,
    createdAtEpochMs = created_at_epoch_ms,
    posX = pos_x,
    posY = pos_y,
)

private fun TripRow.toDomain() = Trip(
    id = id,
    title = title,
    startDateIso = start_date_iso,
    endDateIso = end_date_iso,
    primaryCountryCode = primary_country_code,
    notes = notes,
    createdAtEpochMs = created_at_epoch_ms,
)

private fun Trip_photo_ref.toDomain() = TripPhotoRef(
    id = id,
    tripId = trip_id,
    ticketId = ticket_id,
    platformAssetId = platform_asset_id,
    capturedAtEpochMs = captured_at_epoch_ms,
    latitude = latitude,
    longitude = longitude,
    caption = caption,
)

private fun Trip_note.toDomain() = TripNote(
    id = id,
    tripId = trip_id,
    ticketId = ticket_id,
    body = body,
    createdAtEpochMs = created_at_epoch_ms,
)
