package com.stampbook.shared.geo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlightDistanceTest {
    @Test
    fun sinToLhrIsAbout10880Km() {
        val km = FlightDistance.distanceBetweenAirports("SIN", "LHR")
        assertTrue(km in 10800..10950, "SIN→LHR expected ~10,880 km, got $km")
    }

    @Test
    fun sinToHndIsAbout5300Km() {
        val km = FlightDistance.distanceBetweenAirports("SIN", "HND")
        assertTrue(km in 5200..5400, "SIN→HND expected ~5,300 km, got $km")
    }

    @Test
    fun unknownAirportReturnsZero() {
        assertEquals(0, FlightDistance.distanceBetweenAirports("SIN", "ZZZ"))
        assertEquals(0, FlightDistance.distanceBetweenAirports("ZZZ", "LHR"))
        assertEquals(0, FlightDistance.distanceBetweenAirports("AAA", "BBB"))
    }

    @Test
    fun lookupIsCaseInsensitive() {
        val a = FlightDistance.distanceBetweenAirports("sin", "lhr")
        val b = FlightDistance.distanceBetweenAirports("SIN", "LHR")
        assertEquals(b, a)
        assertTrue(a > 0)
    }

    @Test
    fun sameAirportIsZero() {
        assertEquals(0, FlightDistance.distanceBetweenAirports("SIN", "SIN"))
    }
}
