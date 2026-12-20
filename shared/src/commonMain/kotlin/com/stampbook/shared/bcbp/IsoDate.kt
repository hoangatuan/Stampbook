package com.stampbook.shared.bcbp

/**
 * Tiny ISO date helper so the parser does not need a datetime library.
 * Dates are always `YYYY-MM-DD`.
 */
data class IsoDate(val year: Int, val month: Int, val day: Int) : Comparable<IsoDate> {
    init {
        require(month in 1..12) { "month out of range: $month" }
        require(day in 1..daysInMonth(year, month)) { "day out of range: $year-$month-$day" }
    }

    fun toIsoString(): String =
        year.toString().padStart(4, '0') + "-" +
            month.toString().padStart(2, '0') + "-" +
            day.toString().padStart(2, '0')

    /** Days since 1970-01-01, used only to compare distances between dates. */
    fun toEpochDays(): Long {
        var y = year.toLong()
        var m = month.toLong()
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val era = if (y >= 0) y / 400 else (y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (m - 3) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    override fun compareTo(other: IsoDate): Int = toEpochDays().compareTo(other.toEpochDays())

    companion object {
        fun parse(iso: String): IsoDate? {
            val parts = iso.split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            return try {
                IsoDate(year, month, day)
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        fun daysInYear(year: Int): Int = if (isLeapYear(year)) 366 else 365

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 0
        }

        /** Convert a 1-based day of year into a calendar date. */
        fun fromDayOfYear(year: Int, dayOfYear: Int): IsoDate? {
            if (dayOfYear !in 1..daysInYear(year)) return null
            var remaining = dayOfYear
            for (month in 1..12) {
                val length = daysInMonth(year, month)
                if (remaining <= length) return IsoDate(year, month, remaining)
                remaining -= length
            }
            return null
        }
    }
}

/**
 * BCBP stores only the Julian day. Pick the year whose matching date is closest
 * to [reference], unless the caller already confirmed a year.
 */
fun resolveJulianDate(julianDay: Int, reference: IsoDate, flightYear: Int?): IsoDate? {
    if (flightYear != null) {
        return IsoDate.fromDayOfYear(flightYear, julianDay)
    }
    val candidates = listOf(reference.year - 1, reference.year, reference.year + 1)
        .mapNotNull { year -> IsoDate.fromDayOfYear(year, julianDay) }
    if (candidates.isEmpty()) return null
    return candidates.minBy { candidate ->
        kotlin.math.abs(candidate.toEpochDays() - reference.toEpochDays())
    }
}
