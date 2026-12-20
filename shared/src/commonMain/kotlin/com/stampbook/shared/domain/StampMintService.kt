package com.stampbook.shared.domain

import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampShape
import com.stampbook.shared.model.StampTemplateCatalog
import com.stampbook.shared.model.StampType

/**
 * Places a new arrival stamp into the passport.
 *
 * V3 Free-Place: stamps are not locked to a 4-per-page grid. New stamps are
 * minted onto [preferredPage] (default page 1) with the next free slot index
 * on that page. The UI then updates page + position when the user taps.
 *
 * Rotation and art variant are derived from the ticket id so a stamp looks
 * the same on every launch.
 */
class StampMintService(
    private val clock: EpochClock = SystemEpochClock,
) {
    /**
     * Returns the next free (page, slot) pair on [preferredPage].
     * Slots are unbounded — users may place as many stamps as they like on a page.
     */
    fun nextSlot(existing: List<PassportStamp>, preferredPage: Int = 1): Pair<Int, Int> {
        val page = preferredPage.coerceAtLeast(1)
        val usedSlots = existing.filter { it.pageNumber == page }.map { it.slotIndex }.toSet()
        var slot = 0
        while (slot in usedSlots) slot++
        return page to slot
    }

    /** Next free slot index on a specific page (for free-place updates). */
    fun nextSlotOnPage(existing: List<PassportStamp>, page: Int): Int {
        val usedSlots = existing.filter { it.pageNumber == page }.map { it.slotIndex }.toSet()
        var slot = 0
        while (slot in usedSlots) slot++
        return slot
    }

    fun mintArrivalStamp(
        ticket: FlightTicket,
        existing: List<PassportStamp>,
    ): PassportStamp {
        val airport = AirportDirectory.airport(ticket.destinationIata)
        val countryCode = airport?.countryCode ?: "XX"
        val (page, slot) = nextSlot(existing)
        return PassportStamp(
            id = Ids.newId(),
            countryCode = countryCode,
            countryName = airport?.countryName ?: "Unknown",
            airportIata = ticket.destinationIata,
            cityName = airport?.city ?: ticket.destinationIata,
            stampType = StampType.ARRIVAL,
            stampDateIso = ticket.flightDateIso,
            artVariant = artVariantForCountry(countryCode),
            pageNumber = page,
            slotIndex = slot,
            rotationDeg = tiltFor(ticket.id),
            ticketId = ticket.id,
            tripId = ticket.tripId,
            createdAtEpochMs = clock.nowMs(),
        )
    }

    companion object {
        /** @deprecated V3 Free-Place has no hard stamps-per-page lock. Kept for tests. */
        const val STAMPS_PER_PAGE = 4

        // Legacy art variants for backward compatibility
        val ART_VARIANTS = listOf("classic-round", "oval-visa", "hex-port", "square-cachet")

        /** Deterministic tilt in `-7.0 .. +7.0` degrees. */
        fun tiltFor(seed: String): Double {
            val bucket = stableBucket(seed, 15) // 0..14
            return (bucket - 7).toDouble()
        }

        /**
         * Returns the art variant based on the country's stamp template shape.
         * This maps to Style B Illustrated Collector rendering.
         */
        fun artVariantForCountry(countryCode: String): String {
            val template = StampTemplateCatalog.templateFor(countryCode)
            return when (template.shape) {
                StampShape.OVAL -> "oval-visa"
                StampShape.ROUNDED_RECT -> "classic-round"
                StampShape.SQUARE -> "square-cachet"
                StampShape.HEXAGON -> "hex-port"
                StampShape.OCTAGON -> "hex-port"
                StampShape.SCHENGEN_RECT -> "oval-visa"
            }
        }

        /** Legacy function for deterministic art variant from seed. */
        fun artVariantFor(seed: String): String {
            val index = stableBucket(seed, ART_VARIANTS.size)
            return ART_VARIANTS[index]
        }

        private fun stableBucket(seed: String, modulo: Int): Int {
            var hash = 0
            for (ch in seed) {
                hash = 31 * hash + ch.code
            }
            val positive = hash.toUInt() % modulo.toUInt()
            return positive.toInt()
        }
    }
}
