package com.stampbook.shared.bcbp

/**
 * Offline parser for IATA Resolution 792 Bar Coded Boarding Pass (BCBP) strings.
 *
 * Mandatory layout (fixed width, space-padded):
 * - Unique: format `M` (1), leg count (1), passenger name (20), e-ticket indicator (1)
 * - Each leg: PNR (7), origin (3), destination (3), carrier (3), flight number (5),
 *   Julian day (3), compartment (1), seat (4), sequence (5), status (1),
 *   variable-field size as two hex digits (2), then that many extra characters.
 *
 * Conditional unique data, when present, starts with `>` after the e-ticket indicator
 * and is skipped using the size encoded in that block.
 */
object BcbpParser {
    private const val UNIQUE_MANDATORY_LENGTH = 23
    private const val LEG_MANDATORY_LENGTH = 37

    fun parse(rawInput: String, options: BcbpParseOptions): BcbpParseResult {
        val raw = rawInput.trimEnd('\n', '\r')
        if (raw.isBlank()) return BcbpParseResult.Failure(BcbpParseError.Empty)

        val reference = IsoDate.parse(options.referenceDateIso)
            ?: return BcbpParseResult.Failure(BcbpParseError.InvalidReferenceDate(options.referenceDateIso))

        if (raw.length < UNIQUE_MANDATORY_LENGTH) {
            return BcbpParseResult.Failure(BcbpParseError.TooShort(raw.length, UNIQUE_MANDATORY_LENGTH))
        }

        val formatCode = raw[0]
        if (formatCode != 'M') {
            return BcbpParseResult.Failure(BcbpParseError.InvalidFormatCode(formatCode))
        }

        val legCountChar = raw[1]
        val legCount = legCountChar.digitToIntOrNull()
        if (legCount == null || legCount !in 1..9) {
            return BcbpParseResult.Failure(BcbpParseError.InvalidLegCount(legCountChar))
        }

        val passengerName = raw.substring(2, 22).trim()
        val electronicTicketIndicator = raw.substring(22, 23).trim()

        var cursor = UNIQUE_MANDATORY_LENGTH
        val uniqueSkip = skipConditionalUnique(raw, cursor)
        when (uniqueSkip) {
            is SkipResult.Failed -> return BcbpParseResult.Failure(uniqueSkip.error)
            is SkipResult.Ok -> cursor = uniqueSkip.nextIndex
        }

        val legs = mutableListOf<BcbpLeg>()
        repeat(legCount) {
            val parsed = parseLeg(raw, cursor, reference, options.flightYear)
            when (parsed) {
                is LegParse.Failed -> return BcbpParseResult.Failure(parsed.error)
                is LegParse.Ok -> {
                    legs += parsed.leg
                    cursor = parsed.nextIndex
                }
            }
        }

        if (legs.size != legCount) {
            return BcbpParseResult.Failure(BcbpParseError.LegCountMismatch(legCount, legs.size))
        }

        return BcbpParseResult.Success(
            BcbpBoardingPass(
                formatCode = formatCode,
                passengerName = passengerName,
                electronicTicketIndicator = electronicTicketIndicator,
                legs = legs,
                raw = raw,
            ),
        )
    }

    private fun parseLeg(
        raw: String,
        start: Int,
        reference: IsoDate,
        flightYear: Int?,
    ): LegParse {
        if (raw.length - start < LEG_MANDATORY_LENGTH) {
            return LegParse.Failed(BcbpParseError.Truncated(LEG_MANDATORY_LENGTH, raw.length - start))
        }

        val pnr = raw.substring(start, start + 7).trim()
        val origin = raw.substring(start + 7, start + 10).trim().uppercase()
        val destination = raw.substring(start + 10, start + 13).trim().uppercase()
        val carrier = raw.substring(start + 13, start + 16).trim().uppercase()
        val flightNumber = raw.substring(start + 16, start + 21).trim()
        val julianRaw = raw.substring(start + 21, start + 24)
        val compartment = raw.substring(start + 24, start + 25).trim()
        val seat = raw.substring(start + 25, start + 29).trim()
        val sequence = raw.substring(start + 29, start + 34).trim()
        val status = raw.substring(start + 34, start + 35).trim()
        val variableSizeRaw = raw.substring(start + 35, start + 37)

        if (!isIataAirport(origin)) {
            return LegParse.Failed(BcbpParseError.InvalidAirportCode("origin", origin))
        }
        if (!isIataAirport(destination)) {
            return LegParse.Failed(BcbpParseError.InvalidAirportCode("destination", destination))
        }

        val julianDay = julianRaw.toIntOrNull()
        if (julianDay == null || julianDay !in 1..366) {
            return LegParse.Failed(BcbpParseError.InvalidJulianDay(julianRaw))
        }
        val flightDate = resolveJulianDate(julianDay, reference, flightYear)
            ?: return LegParse.Failed(BcbpParseError.InvalidJulianDay(julianRaw))

        val variableSize = variableSizeRaw.toIntOrNull(16)
            ?: return LegParse.Failed(BcbpParseError.InvalidVariableFieldSize(variableSizeRaw))

        val afterMandatory = start + LEG_MANDATORY_LENGTH
        if (raw.length - afterMandatory < variableSize) {
            return LegParse.Failed(
                BcbpParseError.Truncated(variableSize, raw.length - afterMandatory),
            )
        }

        return LegParse.Ok(
            leg = BcbpLeg(
                operatingCarrierPnr = pnr,
                originIata = origin,
                destinationIata = destination,
                operatingCarrier = carrier,
                flightNumber = flightNumber,
                julianDay = julianDay,
                flightDateIso = flightDate.toIsoString(),
                compartmentCode = compartment,
                seatNumber = seat,
                checkInSequence = sequence,
                passengerStatus = status,
            ),
            nextIndex = afterMandatory + variableSize,
        )
    }

    /**
     * Versioned BCBP payloads insert a unique conditional block that begins with `>`.
     * Bytes 3-4 of that block (after `>` and a version hex digit) hold the hex size
     * of the rest of the unique conditional section. If the marker is absent, the
     * first leg starts immediately.
     */
    private fun skipConditionalUnique(raw: String, start: Int): SkipResult {
        if (start >= raw.length || raw[start] != '>') {
            return SkipResult.Ok(start)
        }
        // Minimum unique conditional header: '>' + version (1) + unique size (2) = 4
        if (raw.length - start < 4) {
            return SkipResult.Failed(BcbpParseError.Truncated(4, raw.length - start))
        }
        val sizeRaw = raw.substring(start + 2, start + 4)
        val size = sizeRaw.toIntOrNull(16)
            ?: return SkipResult.Failed(BcbpParseError.InvalidVariableFieldSize(sizeRaw))
        val next = start + 4 + size
        if (next > raw.length) {
            return SkipResult.Failed(BcbpParseError.Truncated(size, raw.length - (start + 4)))
        }
        return SkipResult.Ok(next)
    }

    private fun isIataAirport(code: String): Boolean =
        code.length == 3 && code.all { it in 'A'..'Z' }

    private sealed class SkipResult {
        data class Ok(val nextIndex: Int) : SkipResult()
        data class Failed(val error: BcbpParseError) : SkipResult()
    }

    private sealed class LegParse {
        data class Ok(val leg: BcbpLeg, val nextIndex: Int) : LegParse()
        data class Failed(val error: BcbpParseError) : LegParse()
    }
}
