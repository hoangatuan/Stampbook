package com.stampbook.shared.model

/**
 * Style B Illustrated Collector stamp templates.
 * Each country has a bespoke design with landmark line art, official typography,
 * and authentic immigration stamp aesthetics.
 */

/**
 * Stamp shape types for different immigration stamp styles.
 */
enum class StampShape {
    /** Classic round/oval immigration stamp. */
    OVAL,
    /** Rectangular with rounded corners. */
    ROUNDED_RECT,
    /** Square with optional beveled corners. */
    SQUARE,
    /** Hexagonal port stamp style. */
    HEXAGON,
    /** Octagonal (Thailand style). */
    OCTAGON,
    /** EU Schengen standardized format. */
    SCHENGEN_RECT,
}

/**
 * Regional ink color families for stamps.
 */
enum class StampInkFamily {
    /** Classic red/crimson (Vietnam, Taiwan, Japan sticker). */
    CRIMSON,
    /** Navy/black (US, UK, Australia). */
    NAVY,
    /** Purple/violet (Singapore, Thailand). */
    PURPLE,
    /** Blue/slate (Korea, EU Schengen). */
    BLUE,
    /** Teal/emerald (Indonesia, Malaysia). */
    TEAL,
    /** Warm gold/amber (UAE). */
    GOLD,
    /** Standard black. */
    BLACK,
}

/**
 * Complete stamp template for a country's immigration stamp.
 */
data class CountryStampTemplate(
    /** Country code this template applies to. */
    val countryCode: String,
    /** Stamp shape. */
    val shape: StampShape,
    /** Primary ink color hex. */
    val primaryInkHex: String,
    /** Secondary/accent ink color hex. */
    val secondaryInkHex: String,
    /** Ink color family for fallback styling. */
    val inkFamily: StampInkFamily,
    /** Official header text (e.g., "日本国上陸許可 · LANDING PERMISSION"). */
    val headerText: String,
    /** Sub-header or authority text (e.g., "IMMIGRATION & CHECKPOINTS AUTHORITY"). */
    val authorityText: String?,
    /** Landmark icon identifier for vector rendering. */
    val landmarkIcon: StampLandmarkIcon,
    /** Whether entry stamps have rounded corners (exit stamps use sharp). */
    val entryRounded: Boolean,
    /** Whether to show the EU 12-star ring (Schengen stamps). */
    val showEuStars: Boolean,
    /** Whether to show airplane departure icon. */
    val showAirplaneIcon: Boolean,
    /** Date format pattern (e.g., "DD.MM.YY", "YYYY-MM-DD"). */
    val dateFormat: String,
    /** Whether to include a mini QR code (Japan style). */
    val showMiniQr: Boolean,
    /** Additional text like "Temporary Visitor · 90 DAYS". */
    val additionalText: String?,
)

/**
 * Landmark icon identifiers for stamp illustrations.
 * These map to vector paths rendered natively in SwiftUI and Compose.
 */
enum class StampLandmarkIcon {
    /** Japan: Mt. Fuji with sakura. */
    MT_FUJI_SAKURA,
    /** Singapore: Jewel/Changi Airport silhouette. */
    JEWEL_CHANGI,
    /** Vietnam: Lotus flower with landmark. */
    LOTUS_LANDMARK,
    /** Thailand: Wat Arun temple silhouette. */
    WAT_ARUN,
    /** South Korea: Taegeuk and N Seoul Tower. */
    TAEGEUK_SEOUL_TOWER,
    /** USA: Golden Gate or Statue of Liberty. */
    GOLDEN_GATE_LIBERTY,
    /** UK: Crown and Big Ben. */
    CROWN_BIG_BEN,
    /** France: Eiffel Tower. */
    EIFFEL_TOWER,
    /** Germany: Brandenburg Gate. */
    BRANDENBURG_GATE,
    /** Italy: Colosseum. */
    COLOSSEUM,
    /** Spain: Sagrada Familia. */
    SAGRADA_FAMILIA,
    /** Netherlands: Windmill. */
    WINDMILL,
    /** Malaysia: Petronas Towers. */
    PETRONAS_TOWERS,
    /** Indonesia: Bali gate/Garuda. */
    BALI_GATE_GARUDA,
    /** Taiwan: Taipei 101. */
    TAIPEI_101,
    /** Australia: Sydney Opera House. */
    SYDNEY_OPERA_HOUSE,
    /** Switzerland: Matterhorn with Swiss cross. */
    MATTERHORN_SWISS_CROSS,
    /** Canada: Maple leaf. */
    MAPLE_LEAF,
    /** UAE: Burj Khalifa. */
    BURJ_KHALIFA,
    /** Generic airplane for Schengen/Universal. */
    AIRPLANE,
    /** Generic globe for universal fallback. */
    GLOBE,
    /** No landmark (text-only stamp). */
    NONE,
}

/**
 * Resolved stamp rendering data ready for native UI.
 */
data class ResolvedStampStyle(
    val template: CountryStampTemplate,
    val countryName: String,
    val airportIata: String,
    val stampType: StampType,
    val dateIso: String,
    val formattedDate: String,
    val rotationDeg: Double,
    val borderCrossing: String?,
)

/**
 * Stamp template catalog with resolution logic.
 */
object StampTemplateCatalog {
    private val templatesByCountry: Map<String, CountryStampTemplate> by lazy {
        ALL_TEMPLATES.associateBy { it.countryCode }
    }

    private val schengenCodes = setOf(
        "AT", "BE", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HU",
        "IS", "IT", "LV", "LI", "LT", "LU", "MT", "NL", "NO", "PL",
        "PT", "SK", "SI", "ES", "SE", "CH",
    )

    fun templateFor(countryCode: String): CountryStampTemplate {
        val code = countryCode.trim().uppercase()
        return templatesByCountry[code]
            ?: if (code in schengenCodes) schengenTemplateFor(code) else UNIVERSAL_FALLBACK
    }

    fun resolveStamp(
        countryCode: String,
        countryName: String,
        airportIata: String,
        stampType: StampType,
        dateIso: String,
        rotationDeg: Double,
    ): ResolvedStampStyle {
        val template = templateFor(countryCode)
        return ResolvedStampStyle(
            template = template,
            countryName = countryName,
            airportIata = airportIata,
            stampType = stampType,
            dateIso = dateIso,
            formattedDate = formatDate(dateIso, template.dateFormat),
            rotationDeg = rotationDeg,
            borderCrossing = null,
        )
    }

    private fun formatDate(isoDate: String, pattern: String): String {
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        val (year, month, day) = parts
        return when (pattern) {
            "DD.MM.YY" -> "${day}.${month}.${year.takeLast(2)}"
            "DD/MM/YY" -> "${day}/${month}/${year.takeLast(2)}"
            "MM/DD/YY" -> "${month}/${day}/${year.takeLast(2)}"
            "YYYY-MM-DD" -> isoDate
            "DD MMM YY" -> "${day} ${monthAbbrev(month)} ${year.takeLast(2)}"
            else -> isoDate
        }
    }

    private fun monthAbbrev(month: String): String {
        val months = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
        val idx = month.toIntOrNull()?.minus(1) ?: return month
        return months.getOrElse(idx) { month }
    }

    private fun schengenTemplateFor(countryCode: String): CountryStampTemplate {
        val landmark = when (countryCode) {
            "FR" -> StampLandmarkIcon.EIFFEL_TOWER
            "DE" -> StampLandmarkIcon.BRANDENBURG_GATE
            "IT" -> StampLandmarkIcon.COLOSSEUM
            "ES" -> StampLandmarkIcon.SAGRADA_FAMILIA
            "NL" -> StampLandmarkIcon.WINDMILL
            "CH" -> StampLandmarkIcon.MATTERHORN_SWISS_CROSS
            else -> StampLandmarkIcon.AIRPLANE
        }
        return EU_SCHENGEN_BASE.copy(
            countryCode = countryCode,
            landmarkIcon = landmark,
        )
    }
}

// === Bespoke stamp templates ===

/** Japan - Square Landing Permission sticker-stamp. */
private val JAPAN_TEMPLATE = CountryStampTemplate(
    countryCode = "JP",
    shape = StampShape.SQUARE,
    primaryInkHex = "#C8102E",
    secondaryInkHex = "#FFB7B2",
    inkFamily = StampInkFamily.CRIMSON,
    headerText = "日本国上陸許可 · LANDING PERMISSION",
    authorityText = "IMMIGRATION",
    landmarkIcon = StampLandmarkIcon.MT_FUJI_SAKURA,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "YYYY-MM-DD",
    showMiniQr = true,
    additionalText = "Temporary Visitor · 90 DAYS",
)

/** Singapore - ICA purple-blue rounded oval. */
private val SINGAPORE_TEMPLATE = CountryStampTemplate(
    countryCode = "SG",
    shape = StampShape.OVAL,
    primaryInkHex = "#5B3E96",
    secondaryInkHex = "#7E5FBF",
    inkFamily = StampInkFamily.PURPLE,
    headerText = "IMMIGRATION & CHECKPOINTS AUTHORITY",
    authorityText = "CHANGI AIRPORT",
    landmarkIcon = StampLandmarkIcon.JEWEL_CHANGI,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = true,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Vietnam - Crimson-red rectangular entry stamp. */
private val VIETNAM_TEMPLATE = CountryStampTemplate(
    countryCode = "VN",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#B22234",
    secondaryInkHex = "#D44D5C",
    inkFamily = StampInkFamily.CRIMSON,
    headerText = "CÔNG AN CỬA KHẨU · NHẬP CẢNH",
    authorityText = "IMMIGRATION",
    landmarkIcon = StampLandmarkIcon.LOTUS_LANDMARK,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Thailand - Violet-purple octagonal stamp. */
private val THAILAND_TEMPLATE = CountryStampTemplate(
    countryCode = "TH",
    shape = StampShape.OCTAGON,
    primaryInkHex = "#6B3FA0",
    secondaryInkHex = "#8B5FC0",
    inkFamily = StampInkFamily.PURPLE,
    headerText = "IMMIGRATION DIVISION 2",
    authorityText = "ADMITTED",
    landmarkIcon = StampLandmarkIcon.WAT_ARUN,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = true,
    dateFormat = "DD MMM YY",
    showMiniQr = false,
    additionalText = null,
)

/** South Korea - Blue-slate entry confirmation. */
private val SOUTH_KOREA_TEMPLATE = CountryStampTemplate(
    countryCode = "KR",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#1E3A5F",
    secondaryInkHex = "#4A6FA5",
    inkFamily = StampInkFamily.BLUE,
    headerText = "REPUBLIC OF KOREA",
    authorityText = "MINISTRY OF JUSTICE",
    landmarkIcon = StampLandmarkIcon.TAEGEUK_SEOUL_TOWER,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "YYYY-MM-DD",
    showMiniQr = false,
    additionalText = null,
)

/** United States - CBP oval navy-black stamp. */
private val USA_TEMPLATE = CountryStampTemplate(
    countryCode = "US",
    shape = StampShape.OVAL,
    primaryInkHex = "#1A2744",
    secondaryInkHex = "#2E3D5C",
    inkFamily = StampInkFamily.NAVY,
    headerText = "U.S. CUSTOMS AND BORDER PROTECTION",
    authorityText = "ADMITTED",
    landmarkIcon = StampLandmarkIcon.GOLDEN_GATE_LIBERTY,
    entryRounded = false,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "MM/DD/YY",
    showMiniQr = false,
    additionalText = null,
)

/** United Kingdom - Black rectangular Border Force stamp. */
private val UK_TEMPLATE = CountryStampTemplate(
    countryCode = "GB",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#1A1A1A",
    secondaryInkHex = "#333333",
    inkFamily = StampInkFamily.BLACK,
    headerText = "IMMIGRATION OFFICER",
    authorityText = "Leave to enter",
    landmarkIcon = StampLandmarkIcon.CROWN_BIG_BEN,
    entryRounded = false,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD MMM YY",
    showMiniQr = false,
    additionalText = null,
)

/** EU Schengen - Base template for all Schengen countries. */
private val EU_SCHENGEN_BASE = CountryStampTemplate(
    countryCode = "EU",
    shape = StampShape.SCHENGEN_RECT,
    primaryInkHex = "#003399",
    secondaryInkHex = "#4A6FB5",
    inkFamily = StampInkFamily.BLUE,
    headerText = "SCHENGEN",
    authorityText = null,
    landmarkIcon = StampLandmarkIcon.AIRPLANE,
    entryRounded = true,
    showEuStars = true,
    showAirplaneIcon = true,
    dateFormat = "DD.MM.YY",
    showMiniQr = false,
    additionalText = null,
)

/** Malaysia - Teal/blue Petronas stamp. */
private val MALAYSIA_TEMPLATE = CountryStampTemplate(
    countryCode = "MY",
    shape = StampShape.OVAL,
    primaryInkHex = "#006D77",
    secondaryInkHex = "#4A9CA5",
    inkFamily = StampInkFamily.TEAL,
    headerText = "IMIGRESEN MALAYSIA",
    authorityText = "IMMIGRATION",
    landmarkIcon = StampLandmarkIcon.PETRONAS_TOWERS,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Indonesia - Emerald/blue Bali/Garuda stamp. */
private val INDONESIA_TEMPLATE = CountryStampTemplate(
    countryCode = "ID",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#0F5132",
    secondaryInkHex = "#198754",
    inkFamily = StampInkFamily.TEAL,
    headerText = "IMIGRASI",
    authorityText = "DIREKTORAT JENDERAL IMIGRASI",
    landmarkIcon = StampLandmarkIcon.BALI_GATE_GARUDA,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Taiwan - Red/blue Taipei 101 stamp. */
private val TAIWAN_TEMPLATE = CountryStampTemplate(
    countryCode = "TW",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#B22234",
    secondaryInkHex = "#003399",
    inkFamily = StampInkFamily.CRIMSON,
    headerText = "中華民國 · REPUBLIC OF CHINA",
    authorityText = "IMMIGRATION",
    landmarkIcon = StampLandmarkIcon.TAIPEI_101,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "YYYY-MM-DD",
    showMiniQr = false,
    additionalText = null,
)

/** Australia - Deep navy Sydney Opera House stamp. */
private val AUSTRALIA_TEMPLATE = CountryStampTemplate(
    countryCode = "AU",
    shape = StampShape.OVAL,
    primaryInkHex = "#00205B",
    secondaryInkHex = "#003087",
    inkFamily = StampInkFamily.NAVY,
    headerText = "AUSTRALIAN BORDER FORCE",
    authorityText = "CLEARED",
    landmarkIcon = StampLandmarkIcon.SYDNEY_OPERA_HOUSE,
    entryRounded = false,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Switzerland - Red/blue Matterhorn stamp. */
private val SWITZERLAND_TEMPLATE = CountryStampTemplate(
    countryCode = "CH",
    shape = StampShape.SCHENGEN_RECT,
    primaryInkHex = "#D52B1E",
    secondaryInkHex = "#003399",
    inkFamily = StampInkFamily.CRIMSON,
    headerText = "SCHWEIZ · SUISSE · SVIZZERA",
    authorityText = "GRENZWACHTKORPS",
    landmarkIcon = StampLandmarkIcon.MATTERHORN_SWISS_CROSS,
    entryRounded = true,
    showEuStars = true,
    showAirplaneIcon = true,
    dateFormat = "DD.MM.YY",
    showMiniQr = false,
    additionalText = null,
)

/** Canada - Navy/red Maple leaf CBSA stamp. */
private val CANADA_TEMPLATE = CountryStampTemplate(
    countryCode = "CA",
    shape = StampShape.OVAL,
    primaryInkHex = "#002855",
    secondaryInkHex = "#C8102E",
    inkFamily = StampInkFamily.NAVY,
    headerText = "CBSA · ASFC",
    authorityText = "CANADA BORDER SERVICES AGENCY",
    landmarkIcon = StampLandmarkIcon.MAPLE_LEAF,
    entryRounded = false,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** UAE - Gold/teal Burj Khalifa stamp. */
private val UAE_TEMPLATE = CountryStampTemplate(
    countryCode = "AE",
    shape = StampShape.ROUNDED_RECT,
    primaryInkHex = "#C9A227",
    secondaryInkHex = "#006D77",
    inkFamily = StampInkFamily.GOLD,
    headerText = "GENERAL DIRECTORATE OF RESIDENCY",
    authorityText = "AND FOREIGNERS AFFAIRS · DUBAI",
    landmarkIcon = StampLandmarkIcon.BURJ_KHALIFA,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = false,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

/** Universal Collector Fallback - Clean rounded stamp for any country. */
private val UNIVERSAL_FALLBACK = CountryStampTemplate(
    countryCode = "XX",
    shape = StampShape.OVAL,
    primaryInkHex = "#1A2744",
    secondaryInkHex = "#4A6FA5",
    inkFamily = StampInkFamily.NAVY,
    headerText = "IMMIGRATION",
    authorityText = null,
    landmarkIcon = StampLandmarkIcon.GLOBE,
    entryRounded = true,
    showEuStars = false,
    showAirplaneIcon = true,
    dateFormat = "DD/MM/YY",
    showMiniQr = false,
    additionalText = null,
)

private val ALL_TEMPLATES = listOf(
    JAPAN_TEMPLATE,
    SINGAPORE_TEMPLATE,
    VIETNAM_TEMPLATE,
    THAILAND_TEMPLATE,
    SOUTH_KOREA_TEMPLATE,
    USA_TEMPLATE,
    UK_TEMPLATE,
    MALAYSIA_TEMPLATE,
    INDONESIA_TEMPLATE,
    TAIWAN_TEMPLATE,
    AUSTRALIA_TEMPLATE,
    SWITZERLAND_TEMPLATE,
    CANADA_TEMPLATE,
    UAE_TEMPLATE,
)
