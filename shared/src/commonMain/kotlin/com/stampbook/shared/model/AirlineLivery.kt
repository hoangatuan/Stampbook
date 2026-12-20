package com.stampbook.shared.model

/**
 * Airline livery palettes for the V1 Tactile Thermal Tear-Off Stub boarding pass.
 * Each major airline has distinct brand colors for the header bar.
 */
data class AirlineLiveryPalette(
    /** Primary brand color for header background. */
    val primaryHex: String,
    /** Secondary/accent color. */
    val secondaryHex: String,
    /** Text color on header (usually white or dark). */
    val textHex: String,
    /** Whether to show a tricolor or gradient stripe. */
    val hasStripe: Boolean,
    /** Stripe colors if applicable. */
    val stripeColors: List<String>,
)

/**
 * Catalog of airline livery palettes for boarding pass theming.
 */
object AirlineLiveryCatalog {
    private val liveryByCode: Map<String, AirlineLiveryPalette> by lazy {
        AIRLINE_LIVERIES.toMap()
    }

    fun liveryFor(airlineCode: String): AirlineLiveryPalette {
        val code = airlineCode.trim().uppercase()
        return liveryByCode[code] ?: FALLBACK_LIVERY
    }

    /** Fallback clean navy/gold for unknown airlines. */
    val FALLBACK_LIVERY = AirlineLiveryPalette(
        primaryHex = "#1F2A44",
        secondaryHex = "#C9A227",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    )
}

private val AIRLINE_LIVERIES = listOf(
    // Singapore Airlines - Navy/Gold
    "SQ" to AirlineLiveryPalette(
        primaryHex = "#0C2340",
        secondaryHex = "#C9A227",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C9A227"),
    ),

    // Vietnam Airlines - Teal/Gold lotus
    "VN" to AirlineLiveryPalette(
        primaryHex = "#006A70",
        secondaryHex = "#C5A572",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C5A572"),
    ),

    // All Nippon Airways (ANA) - Deep Blue
    "NH" to AirlineLiveryPalette(
        primaryHex = "#003A70",
        secondaryHex = "#0066B3",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Japan Airlines - Red/White
    "JL" to AirlineLiveryPalette(
        primaryHex = "#C8102E",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Air France - Blue/Red/White Tricolor
    "AF" to AirlineLiveryPalette(
        primaryHex = "#002157",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#0055A4", "#FFFFFF", "#EF4135"),
    ),

    // Emirates - Red/Gold
    "EK" to AirlineLiveryPalette(
        primaryHex = "#D71921",
        secondaryHex = "#C9A227",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C9A227"),
    ),

    // British Airways - Blue/Red
    "BA" to AirlineLiveryPalette(
        primaryHex = "#075AAA",
        secondaryHex = "#CE0E2D",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#CE0E2D"),
    ),

    // Lufthansa - Deep Blue/Yellow
    "LH" to AirlineLiveryPalette(
        primaryHex = "#05164D",
        secondaryHex = "#FFCF01",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#FFCF01"),
    ),

    // Korean Air - Sky Blue/White
    "KE" to AirlineLiveryPalette(
        primaryHex = "#00256C",
        secondaryHex = "#7BAFD4",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Cathay Pacific - Brushwing Green
    "CX" to AirlineLiveryPalette(
        primaryHex = "#006564",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Qantas - White/Red Roo
    "QF" to AirlineLiveryPalette(
        primaryHex = "#E0001B",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Thai Airways - Purple/Gold
    "TG" to AirlineLiveryPalette(
        primaryHex = "#4B0082",
        secondaryHex = "#FFD700",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#FFD700", "#4B0082"),
    ),

    // SWISS - Red/White
    "LX" to AirlineLiveryPalette(
        primaryHex = "#E30613",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // KLM - Light Blue
    "KL" to AirlineLiveryPalette(
        primaryHex = "#00A1DE",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Delta - Navy/Red Widget
    "DL" to AirlineLiveryPalette(
        primaryHex = "#003366",
        secondaryHex = "#C8102E",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C8102E"),
    ),

    // United Airlines - Navy/Gold
    "UA" to AirlineLiveryPalette(
        primaryHex = "#0033A0",
        secondaryHex = "#C9A227",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C9A227"),
    ),

    // American Airlines - Blue/Red
    "AA" to AirlineLiveryPalette(
        primaryHex = "#0078D2",
        secondaryHex = "#CE1126",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#CE1126", "#FFFFFF", "#0078D2"),
    ),

    // Air Canada - Red/White
    "AC" to AirlineLiveryPalette(
        primaryHex = "#F01428",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Qatar Airways - Burgundy
    "QR" to AirlineLiveryPalette(
        primaryHex = "#5C0632",
        secondaryHex = "#C9A227",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C9A227"),
    ),

    // Etihad Airways - Gold/Dark
    "EY" to AirlineLiveryPalette(
        primaryHex = "#BD8B13",
        secondaryHex = "#1A1A1A",
        textHex = "#1A1A1A",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Malaysia Airlines - Navy/Red
    "MH" to AirlineLiveryPalette(
        primaryHex = "#0D2F6B",
        secondaryHex = "#C8102E",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#C8102E"),
    ),

    // Garuda Indonesia - Teal/Orange
    "GA" to AirlineLiveryPalette(
        primaryHex = "#0033A0",
        secondaryHex = "#F47920",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#F47920"),
    ),

    // Turkish Airlines - Red/White
    "TK" to AirlineLiveryPalette(
        primaryHex = "#C70A0C",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Air New Zealand - Black/Teal
    "NZ" to AirlineLiveryPalette(
        primaryHex = "#000000",
        secondaryHex = "#00665E",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#00665E"),
    ),

    // China Airlines - Plum/White
    "CI" to AirlineLiveryPalette(
        primaryHex = "#C8107A",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // EVA Air - Green/Orange
    "BR" to AirlineLiveryPalette(
        primaryHex = "#006747",
        secondaryHex = "#F47920",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#F47920"),
    ),

    // Scoot - Yellow/Black
    "TR" to AirlineLiveryPalette(
        primaryHex = "#FFE100",
        secondaryHex = "#1A1A1A",
        textHex = "#1A1A1A",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Philippine Airlines - Blue/Red
    "PR" to AirlineLiveryPalette(
        primaryHex = "#0033A0",
        secondaryHex = "#CE1126",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#CE1126"),
    ),

    // Air India - Red/Orange Maharaja
    "AI" to AirlineLiveryPalette(
        primaryHex = "#DA0E29",
        secondaryHex = "#F47920",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#F47920", "#FFD700"),
    ),

    // China Eastern - Blue
    "MU" to AirlineLiveryPalette(
        primaryHex = "#D70926",
        secondaryHex = "#0033A0",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // China Southern - Blue/Red
    "CZ" to AirlineLiveryPalette(
        primaryHex = "#008BCF",
        secondaryHex = "#CE1126",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#CE1126"),
    ),

    // Finnair - Blue/White
    "AY" to AirlineLiveryPalette(
        primaryHex = "#0B1560",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // SAS - Blue/White
    "SK" to AirlineLiveryPalette(
        primaryHex = "#0000A0",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Austrian Airlines - Red/White
    "OS" to AirlineLiveryPalette(
        primaryHex = "#E30613",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Iberia - Red/Yellow
    "IB" to AirlineLiveryPalette(
        primaryHex = "#D7192D",
        secondaryHex = "#FFD700",
        textHex = "#FFFFFF",
        hasStripe = true,
        stripeColors = listOf("#FFD700"),
    ),

    // ITA Airways - Blue
    "AZ" to AirlineLiveryPalette(
        primaryHex = "#0066A1",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),

    // Virgin Australia - Red
    "VA" to AirlineLiveryPalette(
        primaryHex = "#E10A0A",
        secondaryHex = "#FFFFFF",
        textHex = "#FFFFFF",
        hasStripe = false,
        stripeColors = emptyList(),
    ),
)
