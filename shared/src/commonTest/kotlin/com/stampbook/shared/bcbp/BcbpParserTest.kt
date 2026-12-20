package com.stampbook.shared.bcbp

import com.stampbook.shared.sample.SampleBoardingPasses
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BcbpParserTest {
    private val options = BcbpParseOptions(referenceDateIso = "2026-06-15", flightYear = 2026)

    @Test
    fun parsesIataSampleYulToFra() {
        val result = BcbpParser.parse(SampleBoardingPasses.IATA_SAMPLE_YUL_FRA, options)
        val pass = assertIs<BcbpParseResult.Success>(result).boardingPass

        assertEquals('M', pass.formatCode)
        assertEquals("DESMARAIS/LUC", pass.passengerName)
        assertEquals(1, pass.legs.size)

        val leg = pass.legs.single()
        assertEquals("ABC123", leg.operatingCarrierPnr)
        assertEquals("YUL", leg.originIata)
        assertEquals("FRA", leg.destinationIata)
        assertEquals("AC", leg.operatingCarrier)
        assertEquals("0834", leg.flightNumber)
        assertEquals(326, leg.julianDay)
        assertEquals("2026-11-22", leg.flightDateIso)
        assertEquals("J", leg.compartmentCode)
        assertEquals("001A", leg.seatNumber)
        assertEquals("0025", leg.checkInSequence)
    }

    @Test
    fun parsesStarterSampleSinToNrt() {
        val sample = SampleBoardingPasses.byId("sin-nrt")!!
        val result = BcbpParser.parse(sample.rawBcbp, options)
        val leg = assertIs<BcbpParseResult.Success>(result).boardingPass.legs.single()
        assertEquals("SIN", leg.originIata)
        assertEquals("NRT", leg.destinationIata)
        assertEquals("SQ", leg.operatingCarrier)
        assertEquals("12", leg.flightNumber)
        assertEquals("2026-02-14", leg.flightDateIso)
        assertEquals("12A", leg.seatNumber.trimStart('0').ifEmpty { leg.seatNumber })
    }

    @Test
    fun parsesMultiLegPayload() {
        val leg1 = SampleBoardingPasses.bcbp("TAN/WEI MING", "SQMULTI", "SIN", "NRT", "SQ", "12", 45, "Y", "12A")
            .drop(23)
        val leg2 = SampleBoardingPasses.bcbp("TAN/WEI MING", "SQMULTI", "NRT", "SFO", "SQ", "8", 46, "Y", "14C")
            .drop(23)
        val raw = "M2" + "TAN/WEI MING".padEnd(20, ' ') + "E" + leg1 + leg2

        val result = BcbpParser.parse(raw, options)
        val pass = assertIs<BcbpParseResult.Success>(result).boardingPass
        assertEquals(2, pass.legs.size)
        assertEquals("NRT", pass.legs[0].destinationIata)
        assertEquals("SFO", pass.legs[1].destinationIata)
        assertEquals("2026-02-15", pass.legs[1].flightDateIso)
    }

    @Test
    fun rejectsEmptyMalformedAndTruncatedInput() {
        assertIs<BcbpParseError.Empty>(failure(""))
        assertIs<BcbpParseError.InvalidFormatCode>(failure("S1DESMARAIS/LUC       EABC123 YULFRAAC 0834 326J001A0025 100"))
        assertIs<BcbpParseError.TooShort>(failure("M1SHORT"))
        assertIs<BcbpParseError.Truncated>(
            failure("M1DESMARAIS/LUC       EABC123 YULFRAAC 0834"),
        )
        assertIs<BcbpParseError.InvalidJulianDay>(
            failure("M1DESMARAIS/LUC       EABC123 YULFRAAC 0834 000J001A0025 100"),
        )
        assertIs<BcbpParseError.InvalidAirportCode>(
            failure("M1DESMARAIS/LUC       EABC123 YU1FRAAC 0834 326J001A0025 100"),
        )
    }

    @Test
    fun resolvesJulianDayAgainstReferenceDateWhenYearIsOmitted() {
        // Day 10 is 10 Jan. From a mid-December reference, the nearest date is next January.
        val options = BcbpParseOptions(referenceDateIso = "2026-12-20")
        val raw = SampleBoardingPasses.bcbp("LEE/ANN", "ABC123", "SIN", "BKK", "SQ", "972", 10, "Y", "21C")
        val leg = assertIs<BcbpParseResult.Success>(BcbpParser.parse(raw, options)).boardingPass.legs.single()
        assertEquals("2027-01-10", leg.flightDateIso)
    }

    @Test
    fun leapDayIsAcceptedInLeapYears() {
        val leap = BcbpParseOptions(referenceDateIso = "2024-03-01", flightYear = 2024)
        val raw = SampleBoardingPasses.bcbp("LEE/ANN", "ABC123", "SIN", "HKG", "SQ", "882", 60, "Y", "8A")
        val leg = assertIs<BcbpParseResult.Success>(BcbpParser.parse(raw, leap)).boardingPass.legs.single()
        assertEquals("2024-02-29", leg.flightDateIso)

        // Day 366 exists only in leap years. Day 60 in a non-leap year is 1 March, which is valid.
        val nonLeapRaw = SampleBoardingPasses.bcbp("LEE/ANN", "ABC123", "SIN", "HKG", "SQ", "882", 366, "Y", "8A")
        val nonLeap = BcbpParseOptions(referenceDateIso = "2025-03-01", flightYear = 2025)
        assertIs<BcbpParseError.InvalidJulianDay>(
            assertIs<BcbpParseResult.Failure>(BcbpParser.parse(nonLeapRaw, nonLeap)).error,
        )
    }

    private fun failure(raw: String): BcbpParseError {
        val result = BcbpParser.parse(raw, options)
        return assertIs<BcbpParseResult.Failure>(result, "expected failure for '$raw'").error
    }
}
