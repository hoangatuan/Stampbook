package com.stampbook.shared.model

/**
 * Passport cover color palette following authentic embossed leather styling.
 */
data class PassportCoverPalette(
    /** Primary leather color hex (e.g., "#1A2B4C" for Vietnam navy). */
    val primaryLeather: String,
    /** Darker edge/shadow color for 3D depth. */
    val darkerEdge: String,
    /** Gold foil ink color for text and emblem (usually gold "#C9A227" or white). */
    val goldFoilInk: String,
) {
    companion object {
        val NAVY_DEFAULT = PassportCoverPalette(
            primaryLeather = "#1F2A44",
            darkerEdge = "#141B2D",
            goldFoilInk = "#C9A227",
        )
    }
}

/**
 * Cover variants for countries with multiple passport styles.
 * Most countries have only STANDARD.
 * Vietnam offers Navy and Classic Green; Japan offers 10-Year Crimson and 5-Year Navy.
 */
enum class PassportCoverVariant {
    STANDARD,
    VIETNAM_NAVY,
    VIETNAM_GREEN,
    JAPAN_CRIMSON,
    JAPAN_NAVY,
}

/**
 * Complete nationality entry with passport theming metadata.
 */
data class NationalityEntry(
    /** ISO 3166-1 alpha-2 code (e.g., "VN", "SG", "JP"). */
    val iso2: String,
    /** ISO 3166-1 alpha-3 code (e.g., "VNM", "SGP", "JPN"). */
    val iso3: String,
    /** Display name in English. */
    val displayName: String,
    /** Native/local name if different from English (e.g., "Việt Nam", "日本"). */
    val nativeName: String?,
    /** Default cover variant for this country. */
    val defaultVariant: PassportCoverVariant,
    /** Available cover variants with their palettes. */
    val variants: List<com.stampbook.shared.directory.PassportCoverVariantEntry>,
    /** Bilingual header text for bespoke passports. Null for standard entries. */
    val bilingualHeader: com.stampbook.shared.directory.BilingualHeader?,
    /** Name of the national emblem/crest (e.g., "Imperial Chrysanthemum Seal"). */
    val emblemName: String?,
    /** Whether this passport has an e-passport biometric chip. */
    val hasEPassportChip: Boolean,
) {
    /** Searchable key combining all identifiers. */
    val searchKey: String
        get() = "$iso2 $iso3 $displayName ${nativeName.orEmpty()}".uppercase()
}

/**
 * User's passport configuration persisted in the database.
 */
data class UserPassportConfig(
    /** ISO-2 nationality code (e.g., "VN"). */
    val nationalityCode: String,
    /** User's name as shown on passport. */
    val holderName: String,
    /** Selected cover variant (for countries with options like Vietnam). */
    val coverVariant: PassportCoverVariant,
)
