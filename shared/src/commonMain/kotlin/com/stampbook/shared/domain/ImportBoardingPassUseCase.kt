package com.stampbook.shared.domain

import com.stampbook.shared.bcbp.BcbpParseOptions
import com.stampbook.shared.bcbp.BcbpParseResult
import com.stampbook.shared.bcbp.BcbpParser
import com.stampbook.shared.bcbp.IsoDate
import com.stampbook.shared.data.StampbookRepository
import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.ManualFlightInput
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.TicketSource
import com.stampbook.shared.sample.SampleBoardingPasses

sealed class ImportOutcome {
    data class Collected(
        val tickets: List<FlightTicket>,
        val stamps: List<PassportStamp>,
    ) : ImportOutcome()

    data class AlreadyCollected(
        val tickets: List<FlightTicket>,
        val stamps: List<PassportStamp>,
    ) : ImportOutcome()

    data class Failed(val message: String) : ImportOutcome()
}

/**
 * Turns a raw barcode or a typed flight into a saved ticket plus an arrival stamp.
 * Domestic same-country flights save the ticket but do not mint a stamp.
 * A multi-leg barcode creates one ticket (and stamp when international) per leg.
 * Scanning the same flight again returns the existing pair instead of duplicating it.
 */
class ImportBoardingPassUseCase(
    private val repository: StampbookRepository,
    private val mintService: StampMintService = StampMintService(),
    private val clock: EpochClock = SystemEpochClock,
    private val referenceDateIso: () -> String = { todayIsoUtc() },
) {
    suspend fun importRaw(
        rawBcbp: String,
        source: TicketSource,
        flightYear: Int? = null,
    ): ImportOutcome {
        val parsed = BcbpParser.parse(
            rawBcbp,
            BcbpParseOptions(referenceDateIso = referenceDateIso(), flightYear = flightYear),
        )
        val boardingPass = when (parsed) {
            is BcbpParseResult.Failure -> return ImportOutcome.Failed(parsed.error.describe())
            is BcbpParseResult.Success -> parsed.boardingPass
        }

        val collectedTickets = mutableListOf<FlightTicket>()
        val collectedStamps = mutableListOf<PassportStamp>()
        var createdAny = false

        for (leg in boardingPass.legs) {
            val existing = repository.findTicketByFlight(
                flightNumber = leg.flightNumber,
                flightDateIso = leg.flightDateIso,
                originIata = leg.originIata,
                destinationIata = leg.destinationIata,
            )
            if (existing != null) {
                collectedTickets += existing
                repository.getStampForTicket(existing.id)?.let { collectedStamps += it }
                continue
            }

            val airline = AirportDirectory.airlineOrFallback(leg.operatingCarrier)
            val ticket = FlightTicket(
                id = Ids.newId(),
                rawBcbp = boardingPass.raw,
                airlineCode = airline.iata,
                airlineName = airline.name,
                flightNumber = leg.flightNumber,
                originIata = leg.originIata,
                destinationIata = leg.destinationIata,
                flightDateIso = leg.flightDateIso,
                seat = leg.seatNumber.ifBlank { null },
                gate = null,
                cabinClass = leg.compartmentCode.ifBlank { null },
                passengerName = boardingPass.passengerName.ifBlank { null },
                pnr = leg.operatingCarrierPnr.ifBlank { null },
                source = source,
                tripId = null,
                createdAtEpochMs = clock.nowMs(),
            )
            repository.insertTicket(ticket)
            collectedTickets += ticket
            mintStampIfInternational(ticket)?.let { collectedStamps += it }
            createdAny = true
        }

        return if (createdAny) {
            ImportOutcome.Collected(collectedTickets, collectedStamps)
        } else {
            ImportOutcome.AlreadyCollected(collectedTickets, collectedStamps)
        }
    }

    suspend fun importManual(input: ManualFlightInput): ImportOutcome {
        val airlineCode = input.airlineCode.trim().uppercase()
        val origin = input.originIata.trim().uppercase()
        val destination = input.destinationIata.trim().uppercase()
        val flightNumber = input.flightNumber.trim()
        val date = IsoDate.parse(input.flightDateIso)
            ?: return ImportOutcome.Failed("Flight date must be YYYY-MM-DD.")
        // Airline code is optional; validate format only when provided
        if (airlineCode.isNotEmpty() && airlineCode.length !in 2..3) {
            return ImportOutcome.Failed("Airline code looks invalid.")
        }
        if (origin.length != 3 || destination.length != 3) {
            return ImportOutcome.Failed("Airports must be 3-letter IATA codes.")
        }

        // Only check for duplicates when we have a flight number to match
        if (flightNumber.isNotEmpty()) {
            val existing = repository.findTicketByFlight(flightNumber, date.toIsoString(), origin, destination)
            if (existing != null) {
                val stamp = repository.getStampForTicket(existing.id)
                return ImportOutcome.AlreadyCollected(listOf(existing), listOfNotNull(stamp))
            }
        }

        val airline = if (airlineCode.isNotEmpty()) {
            AirportDirectory.airlineOrFallback(airlineCode)
        } else {
            null
        }
        val ticket = FlightTicket(
            id = Ids.newId(),
            rawBcbp = null,
            airlineCode = airline?.iata ?: "",
            airlineName = airline?.name ?: "",
            flightNumber = flightNumber,
            originIata = origin,
            destinationIata = destination,
            flightDateIso = date.toIsoString(),
            seat = input.seat?.trim()?.ifBlank { null },
            gate = input.gate?.trim()?.ifBlank { null },
            cabinClass = input.cabinClass?.trim()?.ifBlank { null },
            passengerName = input.passengerName?.trim()?.ifBlank { null },
            pnr = input.pnr?.trim()?.ifBlank { null },
            source = TicketSource.MANUAL,
            tripId = null,
            createdAtEpochMs = clock.nowMs(),
        )
        repository.insertTicket(ticket)
        val stamp = mintStampIfInternational(ticket)
        return ImportOutcome.Collected(listOf(ticket), listOfNotNull(stamp))
    }

    suspend fun importSample(sampleId: String): ImportOutcome {
        val sample = SampleBoardingPasses.byId(sampleId)
            ?: return ImportOutcome.Failed("Unknown sample pass: $sampleId")
        return importRaw(sample.rawBcbp, TicketSource.SAMPLE)
    }

    /**
     * International flights mint an arrival stamp; domestic same-country flights do not.
     */
    private suspend fun mintStampIfInternational(ticket: FlightTicket): PassportStamp? {
        if (AirportDirectory.isDomesticFlight(ticket.originIata, ticket.destinationIata)) {
            return null
        }
        val stamp = mintService.mintArrivalStamp(ticket, repository.listStamps())
        repository.insertStamp(stamp)
        return stamp
    }
}

private fun com.stampbook.shared.bcbp.BcbpParseError.describe(): String = when (this) {
    is com.stampbook.shared.bcbp.BcbpParseError.Empty -> "The barcode was empty."
    is com.stampbook.shared.bcbp.BcbpParseError.TooShort -> "The barcode is too short to be a boarding pass."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidFormatCode -> "This is not an IATA boarding-pass barcode."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidLegCount -> "The barcode leg count is invalid."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidAirportCode -> "Airport code '$value' is invalid."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidJulianDay -> "Flight day '$value' is invalid."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidReferenceDate -> "Reference date '$value' is invalid."
    is com.stampbook.shared.bcbp.BcbpParseError.Truncated -> "The barcode ended before a full flight leg."
    is com.stampbook.shared.bcbp.BcbpParseError.InvalidVariableFieldSize -> "The barcode variable field is malformed."
    is com.stampbook.shared.bcbp.BcbpParseError.LegCountMismatch -> "The barcode leg count does not match its contents."
}

/** UTC calendar date for parser year resolution. Good enough for a day-of-year barcode. */
fun todayIsoUtc(): String {
    val epochMs = SystemEpochClock.nowMs()
    val epochDays = epochMs / 86_400_000L
    return isoDateFromEpochDays(epochDays)
}

internal fun isoDateFromEpochDays(epochDays: Long): String {
    // Inverse of IsoDate.toEpochDays, civil-from-days algorithm.
    var z = epochDays + 719468
    val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    var y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + if (mp < 10) 3 else -9
    y += if (m <= 2) 1 else 0
    return IsoDate(y.toInt(), m.toInt(), d.toInt()).toIsoString()
}
