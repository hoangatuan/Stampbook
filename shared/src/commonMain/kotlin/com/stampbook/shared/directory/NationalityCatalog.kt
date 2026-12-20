package com.stampbook.shared.directory

import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverPalette
import com.stampbook.shared.model.PassportCoverVariant

/**
 * Comprehensive nationality directory for passport cover theming.
 * Maps all ~195 ISO-3166 countries to their real-world passport cover colors.
 *
 * Cover color families:
 * - Navy Blue: Most common (US, UK post-Brexit, Canada, Australia, Japan, Korea, Singapore, etc.)
 * - Crimson/Burgundy Red: EU countries, China, Switzerland, etc.
 * - Forest Green: Some Islamic countries, Mexico, some African nations
 * - Black: New Zealand, some African nations
 *
 * Top 15-20 passports include bespoke bilingual headers and emblem metadata.
 */
object NationalityCatalog {
    private val entriesByIso2: Map<String, NationalityEntry> by lazy {
        ALL_NATIONALITIES.associateBy { it.iso2 }
    }

    private val entriesByIso3: Map<String, NationalityEntry> by lazy {
        ALL_NATIONALITIES.associateBy { it.iso3 }
    }

    fun nationality(iso2: String): NationalityEntry? =
        entriesByIso2[iso2.trim().uppercase()]

    fun nationalityByIso3(iso3: String): NationalityEntry? =
        entriesByIso3[iso3.trim().uppercase()]

    fun allNationalities(): List<NationalityEntry> = ALL_NATIONALITIES

    fun searchNationalities(query: String): List<NationalityEntry> {
        val needle = query.trim().uppercase()
        if (needle.isEmpty()) return ALL_NATIONALITIES
        return ALL_NATIONALITIES.filter { entry ->
            entry.iso2.contains(needle) ||
                entry.iso3.contains(needle) ||
                entry.displayName.uppercase().contains(needle) ||
                entry.nativeName?.uppercase()?.contains(needle) == true
        }
    }

    fun coverPaletteFor(entry: NationalityEntry, variant: PassportCoverVariant? = null): PassportCoverPalette {
        val selectedVariant = variant ?: entry.defaultVariant
        return entry.variants.find { it.variant == selectedVariant }?.palette
            ?: entry.variants.firstOrNull()?.palette
            ?: PassportCoverPalette.NAVY_DEFAULT
    }
}

// === Bespoke top-tier passport entries with bilingual headers & emblem metadata ===

private val BESPOKE_PASSPORTS = listOf(
    // Vietnam - New Deep Navy (default) + Classic Dark Green variant
    NationalityEntry(
        iso2 = "VN",
        iso3 = "VNM",
        displayName = "Vietnam",
        nativeName = "Việt Nam",
        defaultVariant = PassportCoverVariant.VIETNAM_NAVY,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.VIETNAM_NAVY,
                palette = PassportCoverPalette(
                    primaryLeather = "#162646",
                    darkerEdge = "#0D1830",
                    goldFoilInk = "#C9A227",
                ),
            ),
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.VIETNAM_GREEN,
                palette = PassportCoverPalette(
                    primaryLeather = "#163A2B",
                    darkerEdge = "#0E261C",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM",
            secondaryLine = "HỘ CHIẾU · PASSPORT",
        ),
        emblemName = "Vietnam National Emblem",
        hasEPassportChip = true,
    ),

    // Singapore - Crimson Red
    NationalityEntry(
        iso2 = "SG",
        iso3 = "SGP",
        displayName = "Singapore",
        nativeName = "新加坡 · சிங்கப்பூர்",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#A61C2E",
                    darkerEdge = "#7A1522",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "REPUBLIC OF SINGAPORE",
            secondaryLine = "PASSPORT",
        ),
        emblemName = "Singapore Coat of Arms",
        hasEPassportChip = true,
    ),

    // Japan - 10-Year Crimson (default) + 5-Year Navy variant
    NationalityEntry(
        iso2 = "JP",
        iso3 = "JPN",
        displayName = "Japan",
        nativeName = "日本",
        defaultVariant = PassportCoverVariant.JAPAN_CRIMSON,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.JAPAN_CRIMSON,
                palette = PassportCoverPalette(
                    primaryLeather = "#9B1B26",
                    darkerEdge = "#6B1218",
                    goldFoilInk = "#C9A227",
                ),
            ),
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.JAPAN_NAVY,
                palette = PassportCoverPalette(
                    primaryLeather = "#1B2A4A",
                    darkerEdge = "#0F1A2D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "日本国旅券",
            secondaryLine = "JAPAN PASSPORT",
        ),
        emblemName = "Imperial Chrysanthemum Seal",
        hasEPassportChip = true,
    ),

    // United States - Deep Navy Blue
    NationalityEntry(
        iso2 = "US",
        iso3 = "USA",
        displayName = "United States",
        nativeName = null,
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#162544",
                    darkerEdge = "#0D1830",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "PASSPORT",
            secondaryLine = "United States of America",
        ),
        emblemName = "Great Seal of the United States",
        hasEPassportChip = true,
    ),

    // United Kingdom - Midnight Blue (post-Brexit)
    NationalityEntry(
        iso2 = "GB",
        iso3 = "GBR",
        displayName = "United Kingdom",
        nativeName = null,
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#0F1C33",
                    darkerEdge = "#080F1B",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "BRITISH PASSPORT",
            secondaryLine = "UNITED KINGDOM OF GREAT BRITAIN AND NORTHERN IRELAND",
        ),
        emblemName = "Royal Coat of Arms",
        hasEPassportChip = true,
    ),

    // France - EU Burgundy
    NationalityEntry(
        iso2 = "FR",
        iso3 = "FRA",
        displayName = "France",
        nativeName = "France",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#5A1A28",
                    darkerEdge = "#3D141D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "UNION EUROPÉENNE · RÉPUBLIQUE FRANÇAISE",
            secondaryLine = "PASSEPORT",
        ),
        emblemName = "French Republic Emblem",
        hasEPassportChip = true,
    ),

    // Germany - Burgundy Red (EU)
    NationalityEntry(
        iso2 = "DE",
        iso3 = "DEU",
        displayName = "Germany",
        nativeName = "Deutschland",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#5B1D2B",
                    darkerEdge = "#3D141D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "BUNDESREPUBLIK DEUTSCHLAND",
            secondaryLine = "REISEPASS",
        ),
        emblemName = "German Federal Eagle",
        hasEPassportChip = true,
    ),

    // Italy - Burgundy Red (EU)
    NationalityEntry(
        iso2 = "IT",
        iso3 = "ITA",
        displayName = "Italy",
        nativeName = "Italia",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#5B1D2B",
                    darkerEdge = "#3D141D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "REPUBBLICA ITALIANA",
            secondaryLine = "PASSAPORTO",
        ),
        emblemName = "Emblem of Italy",
        hasEPassportChip = true,
    ),

    // Spain - Burgundy Red (EU)
    NationalityEntry(
        iso2 = "ES",
        iso3 = "ESP",
        displayName = "Spain",
        nativeName = "España",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#5B1D2B",
                    darkerEdge = "#3D141D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "ESPAÑA",
            secondaryLine = "PASAPORTE",
        ),
        emblemName = "Coat of Arms of Spain",
        hasEPassportChip = true,
    ),

    // Australia - Navy Blue
    NationalityEntry(
        iso2 = "AU",
        iso3 = "AUS",
        displayName = "Australia",
        nativeName = null,
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#14233C",
                    darkerEdge = "#0C1626",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "AUSTRALIA",
            secondaryLine = "PASSPORT",
        ),
        emblemName = "Australian Coat of Arms",
        hasEPassportChip = true,
    ),

    // Switzerland - Red with asymmetric modern Swiss design
    NationalityEntry(
        iso2 = "CH",
        iso3 = "CHE",
        displayName = "Switzerland",
        nativeName = "Schweiz · Suisse · Svizzera",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#D52B1E",
                    darkerEdge = "#A32218",
                    goldFoilInk = "#FFFFFF",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "Schweizer Pass\nPasseport suisse\nPassaporto svizzero\nPassport svizzer",
            secondaryLine = "Swiss passport",
        ),
        emblemName = "Swiss Cross",
        hasEPassportChip = true,
    ),

    // South Korea - Navy Blue
    NationalityEntry(
        iso2 = "KR",
        iso3 = "KOR",
        displayName = "South Korea",
        nativeName = "대한민국",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#172B4D",
                    darkerEdge = "#0E1B30",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "대한민국",
            secondaryLine = "REPUBLIC OF KOREA",
        ),
        emblemName = "Taegeuk",
        hasEPassportChip = true,
    ),

    // Malaysia - Crimson Red
    NationalityEntry(
        iso2 = "MY",
        iso3 = "MYS",
        displayName = "Malaysia",
        nativeName = "Malaysia",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#9E1B24",
                    darkerEdge = "#6B1218",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "MALAYSIA",
            secondaryLine = "PASPORT",
        ),
        emblemName = "Malaysian Coat of Arms",
        hasEPassportChip = true,
    ),

    // Thailand - Burgundy
    NationalityEntry(
        iso2 = "TH",
        iso3 = "THA",
        displayName = "Thailand",
        nativeName = "ประเทศไทย",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#6B1D2A",
                    darkerEdge = "#4A141D",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "ราชอาณาจักรไทย",
            secondaryLine = "KINGDOM OF THAILAND",
        ),
        emblemName = "Garuda Emblem",
        hasEPassportChip = true,
    ),

    // Canada - Navy Blue
    NationalityEntry(
        iso2 = "CA",
        iso3 = "CAN",
        displayName = "Canada",
        nativeName = "Canada",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#18294A",
                    darkerEdge = "#0F1A30",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "CANADA",
            secondaryLine = "PASSPORT · PASSEPORT",
        ),
        emblemName = "Canadian Coat of Arms",
        hasEPassportChip = true,
    ),

    // Taiwan - Green
    NationalityEntry(
        iso2 = "TW",
        iso3 = "TWN",
        displayName = "Taiwan",
        nativeName = "中華民國",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#1B4D3E",
                    darkerEdge = "#123329",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "中華民國",
            secondaryLine = "REPUBLIC OF CHINA · TAIWAN",
        ),
        emblemName = "Republic of China Emblem",
        hasEPassportChip = true,
    ),

    // Indonesia - Teal-Green
    NationalityEntry(
        iso2 = "ID",
        iso3 = "IDN",
        displayName = "Indonesia",
        nativeName = "Indonesia",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#184D47",
                    darkerEdge = "#0F332F",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "REPUBLIK INDONESIA",
            secondaryLine = "PASPOR",
        ),
        emblemName = "Garuda Pancasila",
        hasEPassportChip = true,
    ),

    // New Zealand - Black
    NationalityEntry(
        iso2 = "NZ",
        iso3 = "NZL",
        displayName = "New Zealand",
        nativeName = "Aotearoa",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#181A1F",
                    darkerEdge = "#0C0D0F",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "NEW ZEALAND",
            secondaryLine = "URUWHENUA AOTEAROA",
        ),
        emblemName = "New Zealand Coat of Arms",
        hasEPassportChip = true,
    ),

    // United Arab Emirates - Navy/Gold
    NationalityEntry(
        iso2 = "AE",
        iso3 = "ARE",
        displayName = "United Arab Emirates",
        nativeName = "الإمارات العربية المتحدة",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#1A3A5C",
                    darkerEdge = "#0F2339",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "الإمارات العربية المتحدة",
            secondaryLine = "UNITED ARAB EMIRATES",
        ),
        emblemName = "UAE Emblem",
        hasEPassportChip = true,
    ),

    // China - Red
    NationalityEntry(
        iso2 = "CN",
        iso3 = "CHN",
        displayName = "China",
        nativeName = "中华人民共和国",
        defaultVariant = PassportCoverVariant.STANDARD,
        variants = listOf(
            PassportCoverVariantEntry(
                variant = PassportCoverVariant.STANDARD,
                palette = PassportCoverPalette(
                    primaryLeather = "#8B0000",
                    darkerEdge = "#5C0000",
                    goldFoilInk = "#C9A227",
                ),
            ),
        ),
        bilingualHeader = BilingualHeader(
            primaryLine = "中华人民共和国",
            secondaryLine = "PEOPLE'S REPUBLIC OF CHINA",
        ),
        emblemName = "Chinese National Emblem",
        hasEPassportChip = true,
    ),
)

// === Standard entries for remaining ~175 countries ===
// Grouped by passport color family

private fun standardEntry(
    iso2: String,
    iso3: String,
    displayName: String,
    palette: PassportCoverPalette,
    nativeName: String? = null,
) = NationalityEntry(
    iso2 = iso2,
    iso3 = iso3,
    displayName = displayName,
    nativeName = nativeName,
    defaultVariant = PassportCoverVariant.STANDARD,
    variants = listOf(
        PassportCoverVariantEntry(
            variant = PassportCoverVariant.STANDARD,
            palette = palette,
        ),
    ),
    bilingualHeader = null,
    emblemName = null,
    hasEPassportChip = true,
)

// Navy Blue family palette
private val NAVY_BLUE = PassportCoverPalette(
    primaryLeather = "#1F2A44",
    darkerEdge = "#141B2D",
    goldFoilInk = "#C9A227",
)

// Burgundy Red family (EU standard)
private val BURGUNDY_RED = PassportCoverPalette(
    primaryLeather = "#5B1D2B",
    darkerEdge = "#3D141D",
    goldFoilInk = "#C9A227",
)

// Crimson Red family
private val CRIMSON_RED = PassportCoverPalette(
    primaryLeather = "#9E1B24",
    darkerEdge = "#6B1218",
    goldFoilInk = "#C9A227",
)

// Forest Green family
private val FOREST_GREEN = PassportCoverPalette(
    primaryLeather = "#1E5631",
    darkerEdge = "#143B21",
    goldFoilInk = "#C9A227",
)

// Black family
private val BLACK = PassportCoverPalette(
    primaryLeather = "#1A1A1A",
    darkerEdge = "#0D0D0D",
    goldFoilInk = "#C9A227",
)

// Teal/Dark Cyan family
private val TEAL = PassportCoverPalette(
    primaryLeather = "#184D47",
    darkerEdge = "#0F332F",
    goldFoilInk = "#C9A227",
)

// EU Schengen countries (Burgundy Red)
private val EU_SCHENGEN_PASSPORTS = listOf(
    standardEntry("AT", "AUT", "Austria", BURGUNDY_RED, "Österreich"),
    standardEntry("BE", "BEL", "Belgium", BURGUNDY_RED, "België · Belgique"),
    standardEntry("BG", "BGR", "Bulgaria", BURGUNDY_RED, "България"),
    standardEntry("HR", "HRV", "Croatia", BURGUNDY_RED, "Hrvatska"),
    standardEntry("CY", "CYP", "Cyprus", BURGUNDY_RED, "Κύπρος"),
    standardEntry("CZ", "CZE", "Czech Republic", BURGUNDY_RED, "Česko"),
    standardEntry("DK", "DNK", "Denmark", BURGUNDY_RED, "Danmark"),
    standardEntry("EE", "EST", "Estonia", BURGUNDY_RED, "Eesti"),
    standardEntry("FI", "FIN", "Finland", BURGUNDY_RED, "Suomi"),
    standardEntry("GR", "GRC", "Greece", BURGUNDY_RED, "Ελλάδα"),
    standardEntry("HU", "HUN", "Hungary", BURGUNDY_RED, "Magyarország"),
    standardEntry("IS", "ISL", "Iceland", NAVY_BLUE, "Ísland"),
    standardEntry("IE", "IRL", "Ireland", NAVY_BLUE, "Éire"),
    standardEntry("LV", "LVA", "Latvia", BURGUNDY_RED, "Latvija"),
    standardEntry("LI", "LIE", "Liechtenstein", CRIMSON_RED),
    standardEntry("LT", "LTU", "Lithuania", BURGUNDY_RED, "Lietuva"),
    standardEntry("LU", "LUX", "Luxembourg", BURGUNDY_RED, "Lëtzebuerg"),
    standardEntry("MT", "MLT", "Malta", BURGUNDY_RED),
    standardEntry("MC", "MCO", "Monaco", BURGUNDY_RED),
    standardEntry("NL", "NLD", "Netherlands", BURGUNDY_RED, "Nederland"),
    standardEntry("NO", "NOR", "Norway", CRIMSON_RED, "Norge"),
    standardEntry("PL", "POL", "Poland", BURGUNDY_RED, "Polska"),
    standardEntry("PT", "PRT", "Portugal", BURGUNDY_RED),
    standardEntry("RO", "ROU", "Romania", BURGUNDY_RED, "România"),
    standardEntry("SK", "SVK", "Slovakia", BURGUNDY_RED, "Slovensko"),
    standardEntry("SI", "SVN", "Slovenia", BURGUNDY_RED, "Slovenija"),
    standardEntry("SE", "SWE", "Sweden", BURGUNDY_RED, "Sverige"),
)

// Americas (mixed colors)
private val AMERICAS_PASSPORTS = listOf(
    standardEntry("AR", "ARG", "Argentina", NAVY_BLUE),
    standardEntry("BO", "BOL", "Bolivia", NAVY_BLUE),
    standardEntry("BR", "BRA", "Brazil", NAVY_BLUE, "Brasil"),
    standardEntry("CL", "CHL", "Chile", NAVY_BLUE),
    standardEntry("CO", "COL", "Colombia", NAVY_BLUE),
    standardEntry("CR", "CRI", "Costa Rica", NAVY_BLUE),
    standardEntry("CU", "CUB", "Cuba", CRIMSON_RED),
    standardEntry("DO", "DOM", "Dominican Republic", NAVY_BLUE),
    standardEntry("EC", "ECU", "Ecuador", CRIMSON_RED),
    standardEntry("SV", "SLV", "El Salvador", NAVY_BLUE),
    standardEntry("GT", "GTM", "Guatemala", NAVY_BLUE),
    standardEntry("HN", "HND", "Honduras", NAVY_BLUE),
    standardEntry("JM", "JAM", "Jamaica", NAVY_BLUE),
    standardEntry("MX", "MEX", "Mexico", FOREST_GREEN, "México"),
    standardEntry("NI", "NIC", "Nicaragua", NAVY_BLUE),
    standardEntry("PA", "PAN", "Panama", NAVY_BLUE, "Panamá"),
    standardEntry("PY", "PRY", "Paraguay", NAVY_BLUE),
    standardEntry("PE", "PER", "Peru", CRIMSON_RED, "Perú"),
    standardEntry("TT", "TTO", "Trinidad and Tobago", CRIMSON_RED),
    standardEntry("UY", "URY", "Uruguay", NAVY_BLUE),
    standardEntry("VE", "VEN", "Venezuela", CRIMSON_RED),
    standardEntry("BS", "BHS", "Bahamas", NAVY_BLUE),
    standardEntry("BB", "BRB", "Barbados", NAVY_BLUE),
    standardEntry("BZ", "BLZ", "Belize", NAVY_BLUE),
    standardEntry("GY", "GUY", "Guyana", NAVY_BLUE),
    standardEntry("HT", "HTI", "Haiti", NAVY_BLUE, "Haïti"),
    standardEntry("SR", "SUR", "Suriname", FOREST_GREEN),
)

// Asia-Pacific (mixed colors)
private val ASIA_PACIFIC_PASSPORTS = listOf(
    standardEntry("AF", "AFG", "Afghanistan", FOREST_GREEN, "افغانستان"),
    standardEntry("BD", "BGD", "Bangladesh", FOREST_GREEN, "বাংলাদেশ"),
    standardEntry("BT", "BTN", "Bhutan", CRIMSON_RED),
    standardEntry("BN", "BRN", "Brunei", NAVY_BLUE),
    standardEntry("KH", "KHM", "Cambodia", NAVY_BLUE, "កម្ពុជា"),
    standardEntry("HK", "HKG", "Hong Kong", NAVY_BLUE, "香港"),
    standardEntry("IN", "IND", "India", NAVY_BLUE, "भारत"),
    standardEntry("LA", "LAO", "Laos", CRIMSON_RED, "ລາວ"),
    standardEntry("MO", "MAC", "Macau", FOREST_GREEN, "澳門"),
    standardEntry("MV", "MDV", "Maldives", FOREST_GREEN),
    standardEntry("MN", "MNG", "Mongolia", NAVY_BLUE, "Монгол"),
    standardEntry("MM", "MMR", "Myanmar", FOREST_GREEN, "မြန်မာ"),
    standardEntry("NP", "NPL", "Nepal", CRIMSON_RED, "नेपाल"),
    standardEntry("KP", "PRK", "North Korea", NAVY_BLUE, "조선"),
    standardEntry("PK", "PAK", "Pakistan", FOREST_GREEN, "پاکستان"),
    standardEntry("PH", "PHL", "Philippines", CRIMSON_RED, "Pilipinas"),
    standardEntry("LK", "LKA", "Sri Lanka", NAVY_BLUE, "ශ්‍රී ලංකාව"),
    standardEntry("FJ", "FJI", "Fiji", NAVY_BLUE),
    standardEntry("PG", "PNG", "Papua New Guinea", CRIMSON_RED),
    standardEntry("WS", "WSM", "Samoa", NAVY_BLUE),
    standardEntry("SB", "SLB", "Solomon Islands", NAVY_BLUE),
    standardEntry("TO", "TON", "Tonga", NAVY_BLUE),
    standardEntry("VU", "VUT", "Vanuatu", FOREST_GREEN),
    standardEntry("TL", "TLS", "Timor-Leste", NAVY_BLUE),
)

// Middle East & North Africa
private val MENA_PASSPORTS = listOf(
    standardEntry("DZ", "DZA", "Algeria", FOREST_GREEN, "الجزائر"),
    standardEntry("BH", "BHR", "Bahrain", CRIMSON_RED, "البحرين"),
    standardEntry("EG", "EGY", "Egypt", FOREST_GREEN, "مصر"),
    standardEntry("IQ", "IRQ", "Iraq", NAVY_BLUE, "العراق"),
    standardEntry("IR", "IRN", "Iran", FOREST_GREEN, "ایران"),
    standardEntry("IL", "ISR", "Israel", NAVY_BLUE, "ישראל"),
    standardEntry("JO", "JOR", "Jordan", NAVY_BLUE, "الأردن"),
    standardEntry("KW", "KWT", "Kuwait", NAVY_BLUE, "الكويت"),
    standardEntry("LB", "LBN", "Lebanon", NAVY_BLUE, "لبنان"),
    standardEntry("LY", "LBY", "Libya", FOREST_GREEN, "ليبيا"),
    standardEntry("MA", "MAR", "Morocco", FOREST_GREEN, "المغرب"),
    standardEntry("OM", "OMN", "Oman", CRIMSON_RED, "عُمان"),
    standardEntry("PS", "PSE", "Palestine", FOREST_GREEN, "فلسطين"),
    standardEntry("QA", "QAT", "Qatar", CRIMSON_RED, "قطر"),
    standardEntry("SA", "SAU", "Saudi Arabia", FOREST_GREEN, "المملكة العربية السعودية"),
    standardEntry("SY", "SYR", "Syria", NAVY_BLUE, "سوريا"),
    standardEntry("TN", "TUN", "Tunisia", FOREST_GREEN, "تونس"),
    standardEntry("TR", "TUR", "Turkey", CRIMSON_RED, "Türkiye"),
    standardEntry("YE", "YEM", "Yemen", FOREST_GREEN, "اليمن"),
)

// Sub-Saharan Africa
private val AFRICA_PASSPORTS = listOf(
    standardEntry("AO", "AGO", "Angola", NAVY_BLUE),
    standardEntry("BJ", "BEN", "Benin", FOREST_GREEN),
    standardEntry("BW", "BWA", "Botswana", NAVY_BLUE),
    standardEntry("BF", "BFA", "Burkina Faso", FOREST_GREEN),
    standardEntry("BI", "BDI", "Burundi", NAVY_BLUE),
    standardEntry("CM", "CMR", "Cameroon", FOREST_GREEN),
    standardEntry("CV", "CPV", "Cape Verde", NAVY_BLUE),
    standardEntry("CF", "CAF", "Central African Republic", FOREST_GREEN),
    standardEntry("TD", "TCD", "Chad", FOREST_GREEN),
    standardEntry("KM", "COM", "Comoros", FOREST_GREEN),
    standardEntry("CG", "COG", "Congo", FOREST_GREEN),
    standardEntry("CD", "COD", "DR Congo", NAVY_BLUE),
    standardEntry("CI", "CIV", "Côte d'Ivoire", FOREST_GREEN),
    standardEntry("DJ", "DJI", "Djibouti", FOREST_GREEN),
    standardEntry("GQ", "GNQ", "Equatorial Guinea", FOREST_GREEN),
    standardEntry("ER", "ERI", "Eritrea", NAVY_BLUE),
    standardEntry("SZ", "SWZ", "Eswatini", NAVY_BLUE),
    standardEntry("ET", "ETH", "Ethiopia", NAVY_BLUE, "ኢትዮጵያ"),
    standardEntry("GA", "GAB", "Gabon", FOREST_GREEN),
    standardEntry("GM", "GMB", "Gambia", FOREST_GREEN),
    standardEntry("GH", "GHA", "Ghana", NAVY_BLUE),
    standardEntry("GN", "GIN", "Guinea", FOREST_GREEN),
    standardEntry("GW", "GNB", "Guinea-Bissau", FOREST_GREEN),
    standardEntry("KE", "KEN", "Kenya", NAVY_BLUE),
    standardEntry("LS", "LSO", "Lesotho", NAVY_BLUE),
    standardEntry("LR", "LBR", "Liberia", NAVY_BLUE),
    standardEntry("MG", "MDG", "Madagascar", CRIMSON_RED),
    standardEntry("MW", "MWI", "Malawi", NAVY_BLUE),
    standardEntry("ML", "MLI", "Mali", FOREST_GREEN),
    standardEntry("MR", "MRT", "Mauritania", FOREST_GREEN, "موريتانيا"),
    standardEntry("MU", "MUS", "Mauritius", NAVY_BLUE),
    standardEntry("MZ", "MOZ", "Mozambique", NAVY_BLUE, "Moçambique"),
    standardEntry("NA", "NAM", "Namibia", NAVY_BLUE),
    standardEntry("NE", "NER", "Niger", FOREST_GREEN),
    standardEntry("NG", "NGA", "Nigeria", FOREST_GREEN),
    standardEntry("RW", "RWA", "Rwanda", NAVY_BLUE),
    standardEntry("ST", "STP", "São Tomé and Príncipe", FOREST_GREEN),
    standardEntry("SN", "SEN", "Senegal", FOREST_GREEN, "Sénégal"),
    standardEntry("SC", "SYC", "Seychelles", NAVY_BLUE),
    standardEntry("SL", "SLE", "Sierra Leone", FOREST_GREEN),
    standardEntry("SO", "SOM", "Somalia", NAVY_BLUE, "Soomaaliya"),
    standardEntry("ZA", "ZAF", "South Africa", FOREST_GREEN),
    standardEntry("SS", "SSD", "South Sudan", NAVY_BLUE),
    standardEntry("SD", "SDN", "Sudan", FOREST_GREEN, "السودان"),
    standardEntry("TZ", "TZA", "Tanzania", NAVY_BLUE),
    standardEntry("TG", "TGO", "Togo", FOREST_GREEN),
    standardEntry("UG", "UGA", "Uganda", NAVY_BLUE),
    standardEntry("ZM", "ZMB", "Zambia", FOREST_GREEN),
    standardEntry("ZW", "ZWE", "Zimbabwe", FOREST_GREEN),
)

// Eastern Europe & Central Asia
private val EASTERN_EUROPE_PASSPORTS = listOf(
    standardEntry("AL", "ALB", "Albania", CRIMSON_RED, "Shqipëri"),
    standardEntry("AM", "ARM", "Armenia", NAVY_BLUE, "Հdelays"),
    standardEntry("AZ", "AZE", "Azerbaijan", FOREST_GREEN, "Azərbaycan"),
    standardEntry("BY", "BLR", "Belarus", NAVY_BLUE, "Беларусь"),
    standardEntry("BA", "BIH", "Bosnia and Herzegovina", NAVY_BLUE),
    standardEntry("GE", "GEO", "Georgia", CRIMSON_RED, "საქართველო"),
    standardEntry("KZ", "KAZ", "Kazakhstan", NAVY_BLUE, "Қазақстан"),
    standardEntry("XK", "XKX", "Kosovo", NAVY_BLUE, "Kosovë"),
    standardEntry("KG", "KGZ", "Kyrgyzstan", CRIMSON_RED, "Кыргызстан"),
    standardEntry("MD", "MDA", "Moldova", BURGUNDY_RED),
    standardEntry("ME", "MNE", "Montenegro", NAVY_BLUE, "Crna Gora"),
    standardEntry("MK", "MKD", "North Macedonia", CRIMSON_RED, "Македонија"),
    standardEntry("RU", "RUS", "Russia", CRIMSON_RED, "Россия"),
    standardEntry("RS", "SRB", "Serbia", CRIMSON_RED, "Србија"),
    standardEntry("TJ", "TJK", "Tajikistan", CRIMSON_RED, "Тоҷикистон"),
    standardEntry("TM", "TKM", "Turkmenistan", FOREST_GREEN),
    standardEntry("UA", "UKR", "Ukraine", NAVY_BLUE, "Україна"),
    standardEntry("UZ", "UZB", "Uzbekistan", NAVY_BLUE, "O'zbekiston"),
)

// Caribbean & Small Island Nations
private val CARIBBEAN_PASSPORTS = listOf(
    standardEntry("AG", "ATG", "Antigua and Barbuda", NAVY_BLUE),
    standardEntry("DM", "DMA", "Dominica", FOREST_GREEN),
    standardEntry("GD", "GRD", "Grenada", CRIMSON_RED),
    standardEntry("KN", "KNA", "Saint Kitts and Nevis", NAVY_BLUE),
    standardEntry("LC", "LCA", "Saint Lucia", NAVY_BLUE),
    standardEntry("VC", "VCT", "Saint Vincent", NAVY_BLUE),
    standardEntry("CW", "CUW", "Curaçao", NAVY_BLUE),
    standardEntry("AW", "ABW", "Aruba", NAVY_BLUE),
    standardEntry("KY", "CYM", "Cayman Islands", NAVY_BLUE),
    standardEntry("BM", "BMU", "Bermuda", NAVY_BLUE),
    standardEntry("VI", "VIR", "US Virgin Islands", NAVY_BLUE),
    standardEntry("VG", "VGB", "British Virgin Islands", NAVY_BLUE),
    standardEntry("TC", "TCA", "Turks and Caicos", NAVY_BLUE),
)

// Pacific Island Nations
private val PACIFIC_PASSPORTS = listOf(
    standardEntry("KI", "KIR", "Kiribati", NAVY_BLUE),
    standardEntry("MH", "MHL", "Marshall Islands", NAVY_BLUE),
    standardEntry("FM", "FSM", "Micronesia", NAVY_BLUE),
    standardEntry("NR", "NRU", "Nauru", NAVY_BLUE),
    standardEntry("PW", "PLW", "Palau", NAVY_BLUE),
    standardEntry("TV", "TUV", "Tuvalu", NAVY_BLUE),
)

// Combined list of all nationalities
private val ALL_NATIONALITIES: List<NationalityEntry> = (
    BESPOKE_PASSPORTS +
        EU_SCHENGEN_PASSPORTS +
        AMERICAS_PASSPORTS +
        ASIA_PACIFIC_PASSPORTS +
        MENA_PASSPORTS +
        AFRICA_PASSPORTS +
        EASTERN_EUROPE_PASSPORTS +
        CARIBBEAN_PASSPORTS +
        PACIFIC_PASSPORTS
    ).sortedBy { it.displayName }

// === Supporting data classes ===

data class PassportCoverVariantEntry(
    val variant: PassportCoverVariant,
    val palette: PassportCoverPalette,
)

data class BilingualHeader(
    val primaryLine: String,
    val secondaryLine: String,
)
