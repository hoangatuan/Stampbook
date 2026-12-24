package com.stampbook.shared.geo

import com.stampbook.shared.directory.AirportDirectory
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp

/** Ticket stamp UI state for badges and actions. */
enum class TicketStampStatus {
    /** Same-country flight — never stamped. */
    DOMESTIC,
    /** International flight waiting for the traveler to place a stamp. */
    PENDING,
    /** International flight with a passport stamp. */
    STAMPED,
}

/** Unique visited country for the Passport flag ribbon. */
data class VisitedCountrySummary(
    val countryCode: String,
    val countryName: String,
    val flagEmoji: String,
    val airportCount: Int,
    val stampCount: Int,
)

/** One distinct origin→destination route with coordinates for map arcs. */
data class FlightRoutePair(
    val originIata: String,
    val destinationIata: String,
    val originLat: Double,
    val originLon: Double,
    val destLat: Double,
    val destLon: Double,
    val km: Int,
)

/** Aggregated ticket KPIs for a year filter (`null` / blank / `"All"` = all years). */
data class TicketYearStats(
    val flightCount: Int,
    val totalKm: Int,
    val uniqueAirlineCount: Int,
    val years: List<Int>,
    val routes: List<FlightRoutePair>,
)

/** Per-ticket display helpers for the Tickets tab. */
data class TicketTravelInfo(
    val distanceKm: Int,
    val stampedPage: Int?,
)

/**
 * Offline travel stats derived from tickets, stamps, and the airport catalog.
 */
object TravelStats {
    const val WORLD_COUNTRY_TOTAL = 195

    fun flagEmoji(iso2: String): String {
        val code = iso2.trim().uppercase()
        if (code.length != 2) return ""
        val base = 0x1F1E6 - 'A'.code
        return buildString {
            code.forEach { ch ->
                if (ch in 'A'..'Z') {
                    appendCodePoint(base + ch.code)
                }
            }
        }
    }

    fun distanceKm(originIata: String, destinationIata: String): Int =
        FlightDistance.distanceBetweenAirports(originIata, destinationIata)

    fun stampedPageForTicket(ticketId: String, stamps: List<PassportStamp>): Int? =
        stamps.firstOrNull { it.ticketId == ticketId }?.pageNumber

    fun ticketStampStatus(ticket: FlightTicket, stamps: List<PassportStamp>): TicketStampStatus {
        if (AirportDirectory.isDomesticFlight(ticket.originIata, ticket.destinationIata)) {
            return TicketStampStatus.DOMESTIC
        }
        return if (stampedPageForTicket(ticket.id, stamps) != null) {
            TicketStampStatus.STAMPED
        } else {
            TicketStampStatus.PENDING
        }
    }

    fun stampedBadgeLabel(page: Int?): String =
        if (page == null) {
            "Pending"
        } else {
            "Page ${page.toString().padStart(2, '0')} · Stamped"
        }

    fun ticketBadgeLabel(ticket: FlightTicket, stamps: List<PassportStamp>): String {
        return when (val status = ticketStampStatus(ticket, stamps)) {
            TicketStampStatus.DOMESTIC -> "Domestic"
            TicketStampStatus.PENDING -> "Tap to Stamp"
            TicketStampStatus.STAMPED -> {
                val page = stampedPageForTicket(ticket.id, stamps)
                stampedBadgeLabel(page)
            }
        }
    }

    fun ticketTravelInfo(ticket: FlightTicket, stamps: List<PassportStamp>): TicketTravelInfo =
        TicketTravelInfo(
            distanceKm = distanceKm(ticket.originIata, ticket.destinationIata),
            stampedPage = stampedPageForTicket(ticket.id, stamps),
        )

    /** Distinct flight years descending (from `YYYY-MM-DD` dates). */
    fun availableYears(tickets: List<FlightTicket>): List<Int> =
        tickets.mapNotNull { yearOf(it.flightDateIso) }
            .distinct()
            .sortedDescending()

    fun passportCountrySummaries(stamps: List<PassportStamp>): List<VisitedCountrySummary> {
        if (stamps.isEmpty()) return emptyList()
        return stamps
            .groupBy { it.countryCode.uppercase() }
            .map { (code, group) ->
                val name = group.first().countryName
                VisitedCountrySummary(
                    countryCode = code,
                    countryName = name,
                    flagEmoji = flagEmoji(code),
                    airportCount = group.map { it.airportIata.uppercase() }.toSet().size,
                    stampCount = group.size,
                )
            }
            .sortedBy { it.countryName.lowercase() }
    }

    fun passportProgressCaption(stamps: List<PassportStamp>): String {
        val countries = stamps.map { it.countryCode.uppercase() }.toSet().size
        val airports = stamps.map { it.airportIata.uppercase() }.toSet().size
        return "$countries / $WORLD_COUNTRY_TOTAL countries · $airports airports · ${stamps.size} stamps"
    }

    fun passportProgressFraction(stamps: List<PassportStamp>): Float {
        val countries = stamps.map { it.countryCode.uppercase() }.toSet().size
        return (countries.toFloat() / WORLD_COUNTRY_TOTAL.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Year-filtered ticket stats.
     * @param yearFilter `null`, blank, or `"All"` for every ticket; otherwise a year like `"2026"`.
     */
    fun ticketStatsForYear(
        tickets: List<FlightTicket>,
        yearFilter: String? = null,
    ): TicketYearStats {
        val years = availableYears(tickets)
        val filtered = filterTicketsByYear(tickets, yearFilter)
        val airlineCount = filtered.map { it.airlineCode.trim().uppercase() }.toSet().size
        val totalKm = filtered.sumOf { distanceKm(it.originIata, it.destinationIata) }
        val routes = distinctRoutes(filtered)
        return TicketYearStats(
            flightCount = filtered.size,
            totalKm = totalKm,
            uniqueAirlineCount = airlineCount,
            years = years,
            routes = routes,
        )
    }

    fun filterTicketsByYear(
        tickets: List<FlightTicket>,
        yearFilter: String?,
    ): List<FlightTicket> {
        val normalized = yearFilter?.trim().orEmpty()
        if (normalized.isEmpty() || normalized.equals("All", ignoreCase = true)) {
            return tickets
        }
        val year = normalized.toIntOrNull() ?: return tickets
        return tickets.filter { yearOf(it.flightDateIso) == year }
    }

    fun formatKm(km: Int): String {
        val digits = km.toString()
        val parts = mutableListOf<String>()
        var i = digits.length
        while (i > 0) {
            val start = (i - 3).coerceAtLeast(0)
            parts.add(0, digits.substring(start, i))
            i = start
        }
        return parts.joinToString(",")
    }

    fun routePillLabel(origin: String, destination: String, km: Int): String =
        "${origin.uppercase()} → ${destination.uppercase()} · ${formatKm(km)} km"

    fun kpiStripLabel(stats: TicketYearStats): String {
        val flightsLabel = if (stats.flightCount == 1) "1 Flight" else "${stats.flightCount} Flights"
        val airlinesLabel = if (stats.uniqueAirlineCount == 1) "1 Airline" else "${stats.uniqueAirlineCount} Airlines"
        return "$flightsLabel · ${formatKm(stats.totalKm)} km · $airlinesLabel"
    }

    private fun distinctRoutes(tickets: List<FlightTicket>): List<FlightRoutePair> {
        val seen = linkedSetOf<String>()
        val routes = mutableListOf<FlightRoutePair>()
        for (ticket in tickets) {
            val originCode = ticket.originIata.trim().uppercase()
            val destCode = ticket.destinationIata.trim().uppercase()
            val key = "$originCode|$destCode"
            if (!seen.add(key)) continue
            val origin = AirportDirectory.airport(originCode)
            val dest = AirportDirectory.airport(destCode)
            if (origin == null || dest == null) continue
            routes += FlightRoutePair(
                originIata = originCode,
                destinationIata = destCode,
                originLat = origin.latitude,
                originLon = origin.longitude,
                destLat = dest.latitude,
                destLon = dest.longitude,
                km = FlightDistance.haversineKm(
                    origin.latitude,
                    origin.longitude,
                    dest.latitude,
                    dest.longitude,
                ),
            )
        }
        return routes
    }

    private fun yearOf(dateIso: String): Int? {
        if (dateIso.length < 4) return null
        return dateIso.substring(0, 4).toIntOrNull()
    }

    /** Kotlin/Native-friendly code-point append (BMP + supplementary via surrogate pairs). */
    private fun StringBuilder.appendCodePoint(codePoint: Int) {
        if (codePoint <= 0xFFFF) {
            append(codePoint.toChar())
        } else {
            val cp = codePoint - 0x10000
            append(((cp shr 10) + 0xD800).toChar())
            append(((cp and 0x3FF) + 0xDC00).toChar())
        }
    }
}
