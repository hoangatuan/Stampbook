package com.stampbook.shared.directory

import com.stampbook.shared.model.PassportCoverVariant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NationalityCatalogTest {

    @Test
    fun containsAllMajorTravelNationalities() {
        val majorCodes = listOf(
            "VN", "SG", "JP", "US", "GB", "FR", "DE", "IT", "ES", "AU",
            "CH", "KR", "MY", "TH", "CA", "TW", "ID", "NZ", "AE", "CN",
        )
        for (code in majorCodes) {
            val entry = NationalityCatalog.nationality(code)
            assertNotNull(entry, "Missing nationality: $code")
        }
    }

    @Test
    fun vietnamHasTwoVariants() {
        val vietnam = NationalityCatalog.nationality("VN")
        assertNotNull(vietnam)
        assertEquals("Vietnam", vietnam.displayName)
        assertEquals("Việt Nam", vietnam.nativeName)
        assertEquals(2, vietnam.variants.size)

        // Default should be navy
        assertEquals(PassportCoverVariant.VIETNAM_NAVY, vietnam.defaultVariant)

        // Should have both Navy and Green variants
        val variantTypes = vietnam.variants.map { it.variant }.toSet()
        assertTrue(PassportCoverVariant.VIETNAM_NAVY in variantTypes)
        assertTrue(PassportCoverVariant.VIETNAM_GREEN in variantTypes)
    }

    @Test
    fun coverPaletteResolutionWorksForVietnam() {
        val vietnam = NationalityCatalog.nationality("VN")!!

        // Default palette (Navy)
        val navyPalette = NationalityCatalog.coverPaletteFor(vietnam)
        assertEquals("#162646", navyPalette.primaryLeather)

        // Explicit Navy variant
        val explicitNavy = NationalityCatalog.coverPaletteFor(vietnam, PassportCoverVariant.VIETNAM_NAVY)
        assertEquals("#162646", explicitNavy.primaryLeather)

        // Green variant
        val greenPalette = NationalityCatalog.coverPaletteFor(vietnam, PassportCoverVariant.VIETNAM_GREEN)
        assertEquals("#163A2B", greenPalette.primaryLeather)
    }

    @Test
    fun singaporeHasCrimsonCover() {
        val singapore = NationalityCatalog.nationality("SG")
        assertNotNull(singapore)
        assertEquals("Singapore", singapore.displayName)

        val palette = NationalityCatalog.coverPaletteFor(singapore)
        assertEquals("#A61C2E", palette.primaryLeather)
    }

    @Test
    fun japanHasCrimsonAndNavyVariants() {
        val japan = NationalityCatalog.nationality("JP")
        assertNotNull(japan)
        assertEquals("Japan", japan.displayName)
        assertEquals("日本", japan.nativeName)
        assertEquals(2, japan.variants.size)

        // Default should be crimson (10-year passport)
        assertEquals(PassportCoverVariant.JAPAN_CRIMSON, japan.defaultVariant)

        // Default palette (Crimson)
        val palette = NationalityCatalog.coverPaletteFor(japan)
        assertEquals("#9B1B26", palette.primaryLeather)

        // Navy variant (5-year passport)
        val navyPalette = NationalityCatalog.coverPaletteFor(japan, PassportCoverVariant.JAPAN_NAVY)
        assertEquals("#1B2A4A", navyPalette.primaryLeather)
    }

    @Test
    fun iso3LookupWorks() {
        val vietnam = NationalityCatalog.nationalityByIso3("VNM")
        assertNotNull(vietnam)
        assertEquals("VN", vietnam.iso2)

        val singapore = NationalityCatalog.nationalityByIso3("SGP")
        assertNotNull(singapore)
        assertEquals("SG", singapore.iso2)
    }

    @Test
    fun searchFindsEntriesByMultipleCriteria() {
        // Search by display name
        val byName = NationalityCatalog.searchNationalities("vietnam")
        assertTrue(byName.any { it.iso2 == "VN" })

        // Search by native name
        val byNative = NationalityCatalog.searchNationalities("việt")
        assertTrue(byNative.any { it.iso2 == "VN" })

        // Search by ISO code
        val byCode = NationalityCatalog.searchNationalities("VN")
        assertTrue(byCode.any { it.iso2 == "VN" })
    }

    @Test
    fun allNationalitiesHasReasonableCount() {
        val all = NationalityCatalog.allNationalities()
        // Should have at least 150 entries (we have ~195)
        assertTrue(all.size >= 150, "Expected at least 150 nationalities, got ${all.size}")
        // Should have at most 220 entries
        assertTrue(all.size <= 220, "Expected at most 220 nationalities, got ${all.size}")
    }

    @Test
    fun bespokePassportsHaveBilingualHeaders() {
        val bespokeCodes = listOf("VN", "SG", "JP", "US", "GB", "FR", "DE")
        for (code in bespokeCodes) {
            val entry = NationalityCatalog.nationality(code)
            assertNotNull(entry, "Missing nationality: $code")
            assertNotNull(entry.bilingualHeader, "Missing bilingual header for: $code")
        }
    }

    @Test
    fun unknownNationalityReturnsNull() {
        assertNull(NationalityCatalog.nationality("XX"))
        assertNull(NationalityCatalog.nationality("ZZ"))
        assertNull(NationalityCatalog.nationalityByIso3("XXX"))
    }
}
