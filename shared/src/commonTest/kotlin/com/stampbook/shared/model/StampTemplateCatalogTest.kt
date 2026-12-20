package com.stampbook.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StampTemplateCatalogTest {

    @Test
    fun japanTemplateHasCorrectShape() {
        val template = StampTemplateCatalog.templateFor("JP")
        assertEquals("JP", template.countryCode)
        assertEquals(StampShape.SQUARE, template.shape)
        assertEquals(StampLandmarkIcon.MT_FUJI_SAKURA, template.landmarkIcon)
        assertEquals("日本国上陸許可 · LANDING PERMISSION", template.headerText)
        assertTrue(template.showMiniQr)
    }

    @Test
    fun singaporeTemplateHasPurpleInk() {
        val template = StampTemplateCatalog.templateFor("SG")
        assertEquals("SG", template.countryCode)
        assertEquals(StampShape.OVAL, template.shape)
        assertEquals(StampInkFamily.PURPLE, template.inkFamily)
        assertEquals(StampLandmarkIcon.JEWEL_CHANGI, template.landmarkIcon)
    }

    @Test
    fun vietnamTemplateHasCrimsonInk() {
        val template = StampTemplateCatalog.templateFor("VN")
        assertEquals("VN", template.countryCode)
        assertEquals(StampShape.ROUNDED_RECT, template.shape)
        assertEquals(StampInkFamily.CRIMSON, template.inkFamily)
        assertEquals(StampLandmarkIcon.LOTUS_LANDMARK, template.landmarkIcon)
        assertTrue(template.headerText.contains("NHẬP CẢNH"))
    }

    @Test
    fun schengenCountriesUseSchengenTemplate() {
        val schengenCodes = listOf("FR", "DE", "IT", "ES", "NL", "AT", "BE", "PL")
        for (code in schengenCodes) {
            val template = StampTemplateCatalog.templateFor(code)
            assertEquals(StampShape.SCHENGEN_RECT, template.shape)
            assertTrue(template.showEuStars, "EU stars should show for $code")
            assertTrue(template.showAirplaneIcon, "Airplane icon should show for $code")
            assertEquals("DD.MM.YY", template.dateFormat)
        }
    }

    @Test
    fun schengenCountriesHaveUniqueIcons() {
        assertEquals(StampLandmarkIcon.EIFFEL_TOWER, StampTemplateCatalog.templateFor("FR").landmarkIcon)
        assertEquals(StampLandmarkIcon.BRANDENBURG_GATE, StampTemplateCatalog.templateFor("DE").landmarkIcon)
        assertEquals(StampLandmarkIcon.COLOSSEUM, StampTemplateCatalog.templateFor("IT").landmarkIcon)
        assertEquals(StampLandmarkIcon.SAGRADA_FAMILIA, StampTemplateCatalog.templateFor("ES").landmarkIcon)
        assertEquals(StampLandmarkIcon.WINDMILL, StampTemplateCatalog.templateFor("NL").landmarkIcon)
    }

    @Test
    fun unknownCountryUsesUniversalFallback() {
        val template = StampTemplateCatalog.templateFor("ZZ")
        assertEquals("XX", template.countryCode)
        assertEquals(StampShape.OVAL, template.shape)
        assertEquals(StampLandmarkIcon.GLOBE, template.landmarkIcon)
        assertTrue(template.showAirplaneIcon)
    }

    @Test
    fun resolveStampFormatsDateCorrectly() {
        val resolved = StampTemplateCatalog.resolveStamp(
            countryCode = "JP",
            countryName = "Japan",
            airportIata = "NRT",
            stampType = StampType.ARRIVAL,
            dateIso = "2026-02-14",
            rotationDeg = -3.0,
        )

        assertEquals("Japan", resolved.countryName)
        assertEquals("NRT", resolved.airportIata)
        assertEquals(StampType.ARRIVAL, resolved.stampType)
        assertEquals("2026-02-14", resolved.dateIso)
        assertEquals("2026-02-14", resolved.formattedDate) // Japan uses YYYY-MM-DD
        assertEquals(-3.0, resolved.rotationDeg)
    }

    @Test
    fun resolveStampFormatsEuDateCorrectly() {
        val resolved = StampTemplateCatalog.resolveStamp(
            countryCode = "FR",
            countryName = "France",
            airportIata = "CDG",
            stampType = StampType.ARRIVAL,
            dateIso = "2026-02-14",
            rotationDeg = 2.0,
        )

        assertEquals("14.02.26", resolved.formattedDate) // EU uses DD.MM.YY
    }

    @Test
    fun resolveStampFormatsUsDateCorrectly() {
        val resolved = StampTemplateCatalog.resolveStamp(
            countryCode = "US",
            countryName = "United States",
            airportIata = "JFK",
            stampType = StampType.ARRIVAL,
            dateIso = "2026-02-14",
            rotationDeg = 0.0,
        )

        assertEquals("02/14/26", resolved.formattedDate) // US uses MM/DD/YY
    }

    @Test
    fun allBespokeTemplatesHaveLandmarks() {
        val bespokeCodes = listOf(
            "JP", "SG", "VN", "TH", "KR", "US", "GB",
            "MY", "ID", "TW", "AU", "CH", "CA", "AE",
        )
        for (code in bespokeCodes) {
            val template = StampTemplateCatalog.templateFor(code)
            assertNotNull(template.landmarkIcon, "Missing landmark for $code")
            assertTrue(template.landmarkIcon != StampLandmarkIcon.NONE, "Bespoke $code should have a landmark")
        }
    }

    @Test
    fun inkFamiliesMatchExpectedColors() {
        // Purple family
        val singapore = StampTemplateCatalog.templateFor("SG")
        assertEquals(StampInkFamily.PURPLE, singapore.inkFamily)

        // Navy family
        val usa = StampTemplateCatalog.templateFor("US")
        assertEquals(StampInkFamily.NAVY, usa.inkFamily)

        // Gold family
        val uae = StampTemplateCatalog.templateFor("AE")
        assertEquals(StampInkFamily.GOLD, uae.inkFamily)

        // Teal family
        val indonesia = StampTemplateCatalog.templateFor("ID")
        assertEquals(StampInkFamily.TEAL, indonesia.inkFamily)
    }
}
