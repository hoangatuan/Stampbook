package com.stampbook.shared.geo

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Geographic bounding box in degrees. */
data class GeoBounds(
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double,
) {
    val latSpan: Double get() = (maxLat - minLat).coerceAtLeast(0.0001)
    val lonSpan: Double get() = (maxLon - minLon).coerceAtLeast(0.0001)
}

data class ProjectedPoint(
    val x: Double,
    val y: Double,
)

data class LatLon(
    val lat: Double,
    val lon: Double,
)

/**
 * Equirectangular projection helpers for the Tickets route map.
 * Coordinates are normalized into 0…1 with y growing downward for Canvas.
 */
object MapProjection {
    fun boundsForRoutes(
        routes: List<FlightRoutePair>,
        paddingFraction: Double = 0.18,
        minSpanDegrees: Double = 28.0,
    ): GeoBounds {
        if (routes.isEmpty()) {
            return GeoBounds(minLat = -40.0, maxLat = 70.0, minLon = -20.0, maxLon = 160.0)
        }
        var minLat = Double.POSITIVE_INFINITY
        var maxLat = Double.NEGATIVE_INFINITY
        var minLon = Double.POSITIVE_INFINITY
        var maxLon = Double.NEGATIVE_INFINITY
        routes.forEach { route ->
            minLat = min(minLat, min(route.originLat, route.destLat))
            maxLat = max(maxLat, max(route.originLat, route.destLat))
            minLon = min(minLon, min(route.originLon, route.destLon))
            maxLon = max(maxLon, max(route.originLon, route.destLon))
        }
        var latPad = max(latSpanOr(minLat, maxLat) * paddingFraction, minSpanDegrees * 0.35)
        var lonPad = max(lonSpanOr(minLon, maxLon) * paddingFraction, minSpanDegrees * 0.35)
        var latSpan = latSpanOr(minLat, maxLat) + 2 * latPad
        var lonSpan = lonSpanOr(minLon, maxLon) + 2 * lonPad
        if (latSpan < minSpanDegrees) {
            latPad += (minSpanDegrees - latSpan) / 2
            latSpan = minSpanDegrees
        }
        if (lonSpan < minSpanDegrees) {
            lonPad += (minSpanDegrees - lonSpan) / 2
            lonSpan = minSpanDegrees
        }
        // Keep roughly square framing for the 1:1 map card.
        if (latSpan > lonSpan) {
            lonPad += (latSpan - lonSpan) / 2
        } else if (lonSpan > latSpan) {
            latPad += (lonSpan - latSpan) / 2
        }
        return GeoBounds(
            minLat = (minLat - latPad).coerceIn(-85.0, 85.0),
            maxLat = (maxLat + latPad).coerceIn(-85.0, 85.0),
            minLon = (minLon - lonPad).coerceIn(-180.0, 180.0),
            maxLon = (maxLon + lonPad).coerceIn(-180.0, 180.0),
        )
    }

    fun project(lat: Double, lon: Double, bounds: GeoBounds): ProjectedPoint {
        val x = (lon - bounds.minLon) / bounds.lonSpan
        val y = (bounds.maxLat - lat) / bounds.latSpan
        return ProjectedPoint(x = x.coerceIn(0.0, 1.0), y = y.coerceIn(0.0, 1.0))
    }

    /**
     * Sampled great-circle points between two airports (lat/lon degrees).
     * Handles antimeridian wrapping by unwrapping successive longitudes.
     */
    fun greatCirclePoints(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
        steps: Int = 48,
    ): List<LatLon> {
        val φ1 = lat1.toRadians()
        val λ1 = lon1.toRadians()
        val φ2 = lat2.toRadians()
        val λ2 = lon2.toRadians()

        val d = centralAngle(φ1, λ1, φ2, λ2)
        if (d < 1e-9) {
            return listOf(LatLon(lat1, lon1), LatLon(lat2, lon2))
        }

        val points = ArrayList<LatLon>(steps + 1)
        var prevLon = lon1
        for (i in 0..steps) {
            val f = i.toDouble() / steps.toDouble()
            val a = sin((1 - f) * d) / sin(d)
            val b = sin(f * d) / sin(d)
            val x = a * cos(φ1) * cos(λ1) + b * cos(φ2) * cos(λ2)
            val y = a * cos(φ1) * sin(λ1) + b * cos(φ2) * sin(λ2)
            val z = a * sin(φ1) + b * sin(φ2)
            val lat = atan2(z, sqrt(x * x + y * y)).toDegrees()
            var lon = atan2(y, x).toDegrees()
            // Unwrap relative to previous sample to keep arcs continuous across ±180°.
            while (lon - prevLon > 180.0) lon -= 360.0
            while (lon - prevLon < -180.0) lon += 360.0
            points += LatLon(lat, lon)
            prevLon = lon
        }
        return points
    }

    private fun centralAngle(φ1: Double, λ1: Double, φ2: Double, λ2: Double): Double {
        val dLat = φ2 - φ1
        val dLon = λ2 - λ1
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(φ1) * cos(φ2) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    private fun latSpanOr(minLat: Double, maxLat: Double): Double =
        (maxLat - minLat).coerceAtLeast(0.0001)

    private fun lonSpanOr(minLon: Double, maxLon: Double): Double =
        (maxLon - minLon).coerceAtLeast(0.0001)

    private fun Double.toRadians(): Double = this * PI / 180.0
    private fun Double.toDegrees(): Double = this * 180.0 / PI
}
