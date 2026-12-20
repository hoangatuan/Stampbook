package com.stampbook.shared.sample

import com.stampbook.shared.model.SampleBoardingPass

/**
 * Valid single-leg BCBP payloads for simulator testing.
 * Julian days are resolved against the device date, so these stay usable year to year.
 *
 * Seat fields are right-aligned, matching real airline barcodes.
 */
object SampleBoardingPasses {
    val all: List<SampleBoardingPass> = listOf(
        SampleBoardingPass(
            id = "sin-nrt",
            label = "Singapore → Tokyo Narita",
            route = "SIN → NRT",
            rawBcbp = bcbp("TAN/WEI MING", "SQ8K2P", "SIN", "NRT", "SQ", "12", 45, "Y", "12A"),
        ),
        SampleBoardingPass(
            id = "sin-zrh",
            label = "Singapore → Zurich",
            route = "SIN → ZRH",
            rawBcbp = bcbp("TAN/WEI MING", "SQ4ZRH", "SIN", "ZRH", "SQ", "346", 120, "J", "11K"),
        ),
        SampleBoardingPass(
            id = "sin-cdg",
            label = "Singapore → Paris CDG",
            route = "SIN → CDG",
            rawBcbp = bcbp("TAN/WEI MING", "SQ9CDG", "SIN", "CDG", "SQ", "336", 200, "Y", "32C"),
        ),
        SampleBoardingPass(
            id = "sin-dps",
            label = "Singapore → Bali",
            route = "SIN → DPS",
            rawBcbp = bcbp("TAN/WEI MING", "SQ1DPS", "SIN", "DPS", "SQ", "942", 310, "Y", "18F"),
        ),
    )

    /** Classic IATA sample used by parser tests: YUL → FRA, Air Canada 0834. */
    const val IATA_SAMPLE_YUL_FRA: String =
        "M1DESMARAIS/LUC       EABC123 YULFRAAC 0834 326J001A0025 100"

    fun byId(id: String): SampleBoardingPass? = all.firstOrNull { it.id == id }

    internal fun bcbp(
        passenger: String,
        pnr: String,
        origin: String,
        destination: String,
        carrier: String,
        flight: String,
        julianDay: Int,
        cabin: String,
        seat: String,
        sequence: String = "00001",
    ): String {
        val unique = "M1" + passenger.take(20).padEnd(20, ' ') + "E"
        val leg = pnr.take(7).padEnd(7, ' ') +
            origin.take(3).padEnd(3, ' ') +
            destination.take(3).padEnd(3, ' ') +
            carrier.take(3).padEnd(3, ' ') +
            flight.take(5).padEnd(5, ' ') +
            julianDay.toString().padStart(3, '0') +
            cabin.take(1) +
            seat.take(4).padStart(4, '0') +
            sequence.take(5).padEnd(5, ' ') +
            "1" +
            "00"
        return unique + leg
    }
}
