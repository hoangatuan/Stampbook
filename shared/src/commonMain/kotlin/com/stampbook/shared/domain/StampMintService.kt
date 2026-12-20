package com.stampbook.shared.domain

import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampShape
import com.stampbook.shared.model.StampTemplateCatalog
import com.stampbook.shared.model.StampType

/**
 * Places a new arrival stamp on the next free passport slot.
 *
 * Layout: 4 stamps per page, pages numbered from 1, slots from 0 to 3.
 * Rotation and art variant are derived from the ticket id so a stamp looks
 * the same on every launch.
 *
 * Phase 1: Art variant now maps to CountryStampTemplate shape for Style B
 * Illustrated Collector rendering.
 */
class StampMintService(
    private val clock: EpochClock = SystemEpochClock,
    private val stampsPerPage: Int = STAMPS_PER_PAGE,
) {
    fun nextSlot(existing: List<PassportStamp>): Pair<Int, Int> {
        val occupied = existing.map { it.pageNumber to it.slotIndex }.toSet()
        var page = 1
        while (true) {
            for (slot in 0 until stampsPerPage) {
                if ((page to slot) !in occupied) return page to slot
            }
            page += 1
        }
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
