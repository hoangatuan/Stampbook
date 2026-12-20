package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverVariant

/**
 * Authentic embossed leather passport cover with gold foil text and national emblem.
 */
@Composable
fun AuthenticPassportCover(
    nationality: NationalityEntry,
    variant: PassportCoverVariant,
    holderName: String,
    modifier: Modifier = Modifier,
) {
    val palette = nationality.variants.find { it.variant == variant }?.palette
        ?: nationality.variants.firstOrNull()?.palette

    val leatherColor = parseHex(palette?.primaryLeather ?: "#1F2A44")
    val edgeColor = parseHex(palette?.darkerEdge ?: "#141B2D")
    val goldColor = parseHex(palette?.goldFoilInk ?: "#C9A227")

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        leatherColor,
                        leatherColor.copy(alpha = 0.95f),
                        leatherColor,
                    ),
                ),
            )
            .drawBehind {
                // Leather grain texture overlay
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.05f),
                            Color.Black.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.03f),
                            Color.Black.copy(alpha = 0.1f),
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                )

                // Stitched spine shadow on left edge
                val spineX = size.width * 0.08f
                drawLine(
                    color = edgeColor.copy(alpha = 0.6f),
                    start = Offset(spineX, size.height * 0.1f),
                    end = Offset(spineX, size.height * 0.9f),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 8f)),
                )

                // Border shadow
                drawRoundRect(
                    color = edgeColor,
                    style = Stroke(width = 4.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // Header text
            nationality.bilingualHeader?.let { header ->
                Text(
                    text = header.primaryLine,
                    color = goldColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 12.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = header.secondaryLine,
                    color = goldColor.copy(alpha = 0.85f),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 10.sp,
                )
            } ?: run {
                Text(
                    text = nationality.displayName.uppercase(),
                    color = goldColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )
            }

            Spacer(Modifier.height(24.dp))

            // National emblem
            EmblemView(
                countryCode = nationality.iso2,
                goldColor = goldColor,
                modifier = Modifier.size(100.dp),
            )

            Spacer(Modifier.height(24.dp))

            // PASSPORT text
            Text(
                text = "PASSPORT",
                color = goldColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                letterSpacing = 4.sp,
            )

            Spacer(Modifier.weight(1f))

            // E-passport chip indicator
            if (nationality.hasEPassportChip) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = goldColor.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "ePassport",
                        color = goldColor.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun EmblemView(
    countryCode: String,
    goldColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .drawBehind {
                drawCircle(
                    color = goldColor,
                    style = Stroke(width = 2.dp.toPx()),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        when (countryCode) {
            "JP" -> ChrysanthemumSeal(goldColor)
            "VN" -> VietnamStar(goldColor)
            "SG" -> SingaporeCrest(goldColor)
            "US" -> USEagle(goldColor)
            "GB" -> UKCrest(goldColor)
            "AU" -> AustraliaCrest(goldColor)
            "CA" -> CanadaCrest(goldColor)
            "KR" -> KoreaCrest(goldColor)
            else -> GenericCrest(goldColor)
        }
    }
}

@Composable
private fun ChrysanthemumSeal(color: Color) {
    // Simplified chrysanthemum representation
    Box(
        modifier = Modifier.size(60.dp),
        contentAlignment = Alignment.Center,
    ) {
        for (i in 0 until 16) {
            val angle = i * 22.5f
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .size(16.dp)
                    .padding(2.dp),
            )
        }
    }
}

@Composable
private fun VietnamStar(color: Color) {
    Icon(
        Icons.Default.Star,
        contentDescription = "Vietnam Star",
        tint = color,
        modifier = Modifier.size(50.dp),
    )
}

@Composable
private fun SingaporeCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.Default.Shield,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(40.dp),
        )
        Text("🦁", fontSize = 24.sp)
    }
}

@Composable
private fun USEagle(color: Color) {
    Text("🦅", fontSize = 40.sp)
}

@Composable
private fun UKCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("👑", fontSize = 20.sp)
        Icon(
            Icons.Default.Shield,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
private fun AustraliaCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.Default.Star,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp),
        )
        Row {
            Text("🌿", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text("🌿", fontSize = 16.sp)
        }
    }
}

@Composable
private fun CanadaCrest(color: Color) {
    Text("🍁", fontSize = 40.sp)
}

@Composable
private fun KoreaCrest(color: Color) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    colors = listOf(color, color.copy(alpha = 0.3f), color, color.copy(alpha = 0.3f)),
                ),
            ),
    )
}

@Composable
private fun GenericCrest(color: Color) {
    Icon(
        Icons.Default.Shield,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(50.dp),
    )
}

private fun parseHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
