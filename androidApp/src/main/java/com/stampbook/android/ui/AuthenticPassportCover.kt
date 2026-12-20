package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverPalette

/**
 * Authentic embossed leather passport cover with gold foil text and national emblem.
 * No holder name on outside cover (real passports never show name on front).
 */
@Composable
fun AuthenticPassportCover(
    nationality: NationalityEntry,
    palette: PassportCoverPalette,
    modifier: Modifier = Modifier,
) {
    val leatherColor = parseHexColor(palette.primaryLeather)
    val edgeColor = parseHexColor(palette.darkerEdge)
    val goldColor = parseHexColor(palette.goldFoilInk)

    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(leatherColor)
            .drawBehind {
                // Leather grain texture
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.05f),
                            Color.Black.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.03f),
                            Color.Black.copy(alpha = 0.1f),
                        ),
                    ),
                )
                // Spine stitch
                val spineX = size.width * 0.08f
                drawLine(
                    color = edgeColor.copy(alpha = 0.6f),
                    start = Offset(spineX, size.height * 0.1f),
                    end = Offset(spineX, size.height * 0.9f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 8f)),
                )
            }
            .border(4.dp, edgeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
    ) {
        when (nationality.iso2) {
            "CH" -> SwissPassportLayout(goldColor)
            else -> StandardPassportLayout(nationality, goldColor)
        }
    }
}

@Composable
private fun StandardPassportLayout(
    nationality: NationalityEntry,
    goldColor: Color,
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
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                maxLines = 3,
            )
            if (header.secondaryLine.isNotEmpty() && header.secondaryLine != "PASSPORT") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = header.secondaryLine,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = goldColor.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        } ?: run {
            Text(
                text = nationality.displayName.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor,
                letterSpacing = 2.sp,
            )
        }

        Spacer(Modifier.weight(0.3f))

        // Emblem
        EmblemView(
            countryCode = nationality.iso2,
            goldColor = goldColor,
            modifier = Modifier.size(80.dp),
        )

        Spacer(Modifier.weight(0.3f))

        // PASSPORT text
        Text(
            text = "PASSPORT",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 4.sp,
        )

        Spacer(Modifier.weight(0.5f))

        // Biometric chip
        if (nationality.hasEPassportChip) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = "ePassport",
                tint = goldColor.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp),
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SwissPassportLayout(goldColor: Color) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Swiss cross (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 16.dp)
                .size(70.dp),
        ) {
            SwissCross(color = goldColor)
        }

        // Multilingual title (top-left)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 24.dp, start = 16.dp),
        ) {
            Text("Schweizer Pass", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = goldColor)
            Text("Passeport suisse", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = goldColor)
            Text("Passaporto svizzero", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = goldColor)
            Text("Passaport svizzer", fontSize = 9.sp, color = goldColor)
        }

        // Biometric chip (bottom-left)
        Icon(
            imageVector = Icons.Default.Create,
            contentDescription = "ePassport",
            tint = goldColor.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp)
                .size(16.dp),
        )
    }
}

@Composable
private fun SwissCross(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        // Vertical bar
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 20.dp, height = 60.dp)
                .background(color),
        )
        // Horizontal bar
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 60.dp, height = 20.dp)
                .background(color),
        )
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
            .border(2.dp, goldColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        when (countryCode) {
            "JP" -> ChrysanthemumSeal(color = goldColor, modifier = Modifier.size(50.dp))
            "VN" -> VietnamStar(color = goldColor, modifier = Modifier.size(45.dp))
            "SG" -> SingaporeCrest(color = goldColor)
            "US" -> USEagle(color = goldColor)
            "GB" -> UKCrest(color = goldColor)
            "FR" -> FranceCrest(color = goldColor)
            "AU" -> AustraliaCrest(color = goldColor)
            "CA" -> CanadaCrest(color = goldColor)
            "KR" -> KoreaCrest(color = goldColor, modifier = Modifier.size(45.dp))
            else -> GenericCrest(color = goldColor)
        }
    }
}

@Composable
private fun ChrysanthemumSeal(color: Color, modifier: Modifier = Modifier) {
    // Simplified chrysanthemum using star icon
    Icon(
        imageVector = Icons.Default.Star,
        contentDescription = "Chrysanthemum Seal",
        tint = color,
        modifier = modifier,
    )
}

@Composable
private fun VietnamStar(color: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Default.Star,
        contentDescription = "Vietnam Star",
        tint = color,
        modifier = modifier,
    )
}

@Composable
private fun SingaporeCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun USEagle(color: Color) {
    // Simplified eagle representation
    Text(
        text = "🦅",
        fontSize = 36.sp,
    )
}

@Composable
private fun UKCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp),
        )
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun FranceCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "RF",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = color,
        )
        Text(
            text = "🌿",
            fontSize = 18.sp,
        )
    }
}

@Composable
private fun AustraliaCrest(color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Star,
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
    Text(
        text = "🍁",
        fontSize = 42.sp,
    )
}

@Composable
private fun KoreaCrest(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        color,
                        color.copy(alpha = 0.3f),
                        color,
                        color.copy(alpha = 0.3f),
                    ),
                ),
                shape = CircleShape,
            ),
    )
}

@Composable
private fun GenericCrest(color: Color) {
    Icon(
        imageVector = Icons.Default.Shield,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(42.dp),
    )
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
