package com.stampbook.shared.model

/**
 * Domain models are plain Kotlin data classes.
 * They stay independent of SQLDelight's generated row types so UI code
 * never depends on the database schema.
 */

enum class StampType {
    ARRIVAL,
    DEPARTURE,
}

enum class TicketSource {
    SCAN,
    PHOTO,
    PKPASS,
    MANUAL,
    SAMPLE,
}

data class Passport(
    val id: String,
    val displayName: String,
    val coverTheme: String,
    val homeAirportIata: String?,
    val createdAtEpochMs: Long,
    /** V2: ISO-2 nationality code (e.g., "VN", "SG", "JP"). */
    val nationalityCode: String?,
    /** V2: Holder's name as displayed on passport cover. */
    val holderName: String?,
    /** V2: Cover variant for multi-variant countries (e.g., "VIETNAM_NAVY"). */
    val coverVariant: String?,
    /** V4: Number of visa pages (not including Cover). At least 1. */
    val visaPageCount: Int = 1,
)

data class FlightTicket(
    val id: String,
    val rawBcbp: String?,
    val airlineCode: String,
    val airlineName: String,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    val flightDateIso: String,
    val seat: String?,
    val gate: String?,
    val cabinClass: String?,
    val passengerName: String?,
    val pnr: String?,
    val source: TicketSource,
    val tripId: String?,
    val createdAtEpochMs: Long,
)

data class PassportStamp(
    val id: String,
    val countryCode: String,
    val countryName: String,
    val airportIata: String,
    val cityName: String,
    val stampType: StampType,
    val stampDateIso: String,
    val artVariant: String,
    val pageNumber: Int,
    val slotIndex: Int,
    val rotationDeg: Double,
    val ticketId: String?,
    val tripId: String?,
    val createdAtEpochMs: Long,
    /** V3: Normalized X position (0.0-1.0) for free-place stamps. */
    val posX: Double = 0.5,
    /** V3: Normalized Y position (0.0-1.0) for free-place stamps. */
    val posY: Double = 0.5,
)

data class Trip(
    val id: String,
    val title: String,
    val startDateIso: String?,
    val endDateIso: String?,
    val primaryCountryCode: String?,
    val notes: String?,
    val createdAtEpochMs: Long,
)

/** Phase 2: a reference to a photo that still lives in PhotoKit or MediaStore. */
data class TripPhotoRef(
    val id: String,
    val tripId: String,
    val ticketId: String?,
    val platformAssetId: String,
    val capturedAtEpochMs: Long?,
    val latitude: Double?,
    val longitude: Double?,
    val caption: String?,
)

/** Phase 2: a free-text note attached to a trip and optionally a ticket. */
data class TripNote(
    val id: String,
    val tripId: String,
    val ticketId: String?,
    val body: String,
    val createdAtEpochMs: Long,
)

data class Airport(
    val iata: String,
    val name: String,
    val city: String,
    val countryCode: String,
    val countryName: String,
    val latitude: Double,
    val longitude: Double,
)

data class Airline(
    val iata: String,
    val name: String,
    val accentHex: String,
)

data class SampleBoardingPass(
    val id: String,
    val label: String,
    val route: String,
    val rawBcbp: String,
)

/** Manual capture when the traveler types a flight instead of scanning. */
data class ManualFlightInput(
    val airlineCode: String,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    val flightDateIso: String,
    val seat: String? = null,
    val gate: String? = null,
    val cabinClass: String? = null,
    val passengerName: String? = null,
    val pnr: String? = null,
)
