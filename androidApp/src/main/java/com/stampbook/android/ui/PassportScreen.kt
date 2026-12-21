package com.stampbook.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.geo.VisitedCountrySummary
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp

private val CoverNavy = Color(0xFF1F2A44)
private val Paper = Color(0xFFF5EFE4)
private val PillCream = Color(0xFFFBF7EE)
private val PillBorder = Color(0xFFDDD3BE)
private val Brass = Color(0xFFC9A227)
private val Track = Color(0xFFE6DEC8)
private val Muted = Color(0xFF5A5346)

@Composable
fun PassportScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pendingStampPlacement: PendingStampPlacement? = null,
    onStampPlaced: ((String, Int, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
    onAddVisaPage: (((Int) -> Unit) -> Unit)? = null,
) {
    val countries = remember(stamps) { sdk.passportCountrySummaries(stamps) }
    val progressCaption = remember(stamps) { sdk.passportProgressCaption(stamps) }
    val progressFraction = remember(stamps) { sdk.passportProgressFraction(stamps) }
    val inPlacement = pendingStampPlacement != null
    val pageCount = maxOf(
        passport?.visaPageCount ?: 1,
        stamps.maxOfOrNull { it.pageNumber } ?: 1,
        1,
    )
    var selectedCountryCode by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .padding(if (inPlacement) 0.dp else 16.dp),
    ) {
        if (!inPlacement) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = passport?.holderName ?: passport?.displayName ?: "Stampbook",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                color = CoverNavy,
            )
            Spacer(Modifier.height(14.dp))

            if (countries.isNotEmpty()) {
                FlagRibbon(
                    countries = countries,
                    selectedCode = selectedCountryCode,
                    onSelect = { code ->
                        selectedCountryCode = if (selectedCountryCode == code) null else code
                    },
                )
                val selected = countries.firstOrNull { it.countryCode == selectedCountryCode }
                AnimatedVisibility(visible = selected != null) {
                    if (selected != null) {
                        Text(
                            text = countryTooltip(selected),
                            color = Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            WorldProgressBar(
                fraction = progressFraction,
                caption = progressCaption,
            )
            Spacer(Modifier.height(12.dp))
        }

        PassportPageFlipScreen(
            passport = passport,
            stamps = stamps,
            sdk = sdk,
            pageCount = pageCount,
            modifier = Modifier.fillMaxSize(),
            isStampPlacementMode = inPlacement,
            stampCountryCode = pendingStampPlacement?.countryCode,
            pendingStampId = pendingStampPlacement?.stampId,
            targetPage = pendingStampPlacement?.pageNumber ?: 1,
            confirmationRoute = pendingStampPlacement?.let {
                "${it.originIata} → ${it.destinationIata}"
            },
            onStampPlaced = { pageNumber, posX, posY ->
                pendingStampPlacement?.let { pending ->
                    onStampPlaced?.invoke(pending.stampId, pageNumber, posX, posY)
                }
            },
            onCancelStampPlacement = onCancelStampPlacement,
            onAddVisaPage = onAddVisaPage,
        )
    }
}

@Composable
private fun FlagRibbon(
    countries: List<VisitedCountrySummary>,
    selectedCode: String?,
    onSelect: (String) -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().height(40.dp)) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(countries, key = { it.countryCode }) { country ->
                val selected = country.countryCode == selectedCode
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(PillCream)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Brass else PillBorder,
                            shape = RoundedCornerShape(999.dp),
                        )
                        .clickable { onSelect(country.countryCode) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = country.flagEmoji, fontSize = 14.sp)
                    Text(
                        text = country.countryName,
                        color = CoverNavy,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        // Edge fade masks — no scrollbar
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(22.dp)
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(listOf(Paper, Paper.copy(alpha = 0f))),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(22.dp)
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(listOf(Paper.copy(alpha = 0f), Paper)),
                ),
        )
    }
}

@Composable
private fun WorldProgressBar(
    fraction: Float,
    caption: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Track),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brass),
            )
        }
        Text(
            text = caption,
            color = Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun countryTooltip(country: VisitedCountrySummary): String {
    val airportLabel = if (country.airportCount == 1) "1 airport" else "${country.airportCount} airports"
    val stampLabel = if (country.stampCount == 1) "1 stamp" else "${country.stampCount} stamps"
    return "${country.flagEmoji} ${country.countryName} · $airportLabel · $stampLabel"
}
