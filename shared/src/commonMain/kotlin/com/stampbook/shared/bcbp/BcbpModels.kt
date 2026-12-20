package com.stampbook.shared.bcbp

/**
 * One flight leg decoded from an IATA Resolution 792 boarding-pass barcode.
 * Dates are ISO-8601 calendar dates (`YYYY-MM-DD`) because the barcode stores
 * only the day of the year.
 */
data class BcbpLeg(
    val operatingCarrierPnr: String,
    val originIata: String,
    val destinationIata: String,
    val operatingCarrier: String,
    val flightNumber: String,
    val julianDay: Int,
    val flightDateIso: String,
    val compartmentCode: String,
    val seatNumber: String,
    val checkInSequence: String,
    val passengerStatus: String,
)

data class BcbpBoardingPass(
    val formatCode: Char,
    val passengerName: String,
    val electronicTicketIndicator: String,
    val legs: List<BcbpLeg>,
    val raw: String,
)

/**
 * Controls how the Julian day-of-year becomes a calendar date.
 *
 * @param referenceDateIso the "today" used when the barcode year is ambiguous.
 * @param flightYear when set, that year is used instead of the nearest-year heuristic.
 */
data class BcbpParseOptions(
    val referenceDateIso: String,
    val flightYear: Int? = null,
)

sealed class BcbpParseError {
    data object Empty : BcbpParseError()
    data class TooShort(val length: Int, val minimum: Int) : BcbpParseError()
    data class InvalidFormatCode(val found: Char) : BcbpParseError()
    data class InvalidLegCount(val found: Char) : BcbpParseError()
    data class InvalidAirportCode(val field: String, val value: String) : BcbpParseError()
    data class InvalidJulianDay(val value: String) : BcbpParseError()
    data class InvalidReferenceDate(val value: String) : BcbpParseError()
    data class Truncated(val needed: Int, val remaining: Int) : BcbpParseError()
    data class InvalidVariableFieldSize(val value: String) : BcbpParseError()
    data class LegCountMismatch(val declared: Int, val parsed: Int) : BcbpParseError()
}

sealed class BcbpParseResult {
    data class Success(val boardingPass: BcbpBoardingPass) : BcbpParseResult()
    data class Failure(val error: BcbpParseError) : BcbpParseResult()
}
