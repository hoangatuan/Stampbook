package com.stampbook.shared.geo

import com.stampbook.shared.directory.AirportDirectory
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Offline great-circle (Haversine) distance between airports.
 * Uses mean Earth radius 6371.0 km and returns rounded whole kilometers.
 */
object FlightDistance {
    const val EARTH_RADIUS_KM = 6371.0

    /** Rounded km between two WGS84 coordinates. */
    fun haversineKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): Int {
        val dLat = (lat2 - lat1).toRadians()
        val dLon = (lon2 - lon1).toRadians()
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1.toRadians()) * cos(lat2.toRadians()) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (EARTH_RADIUS_KM * c).roundToInt()
    }

    /**
     * Distance in km between two IATA airports.
     * Returns `0` when either code is unknown in the offline catalog.
     */
    fun distanceBetweenAirports(originIata: String, destinationIata: String): Int {
        val origin = AirportDirectory.airport(originIata) ?: return 0
        val destination = AirportDirectory.airport(destinationIata) ?: return 0
        return haversineKm(
            origin.latitude,
            origin.longitude,
            destination.latitude,
            destination.longitude,
        )
    }

    private fun Double.toRadians(): Double = this * PI / 180.0
}
