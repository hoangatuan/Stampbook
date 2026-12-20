package com.stampbook.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
            "VN" -> VietnamPassportLayout(goldColor)
            "SG" -> SingaporePassportLayout(goldColor, nationality.hasEPassportChip)
            "JP" -> JapanPassportLayout(goldColor, nationality.hasEPassportChip)
            "US" -> USPassportLayout(goldColor, nationality.hasEPassportChip)
            "FR" -> FrancePassportLayout(goldColor, nationality.hasEPassportChip)
            "GB" -> UKPassportLayout(goldColor, nationality.hasEPassportChip)
            else -> StandardPassportLayout(nationality, goldColor)
        }
    }
}

@Composable
private fun StandardPassportLayout(nationality: NationalityEntry, goldColor: Color) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))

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

        GenericWreathEmblem(color = goldColor, modifier = Modifier.size(80.dp))

        Spacer(Modifier.weight(0.3f))

        Text(
            text = "PASSPORT",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 4.sp,
        )

        Spacer(Modifier.weight(0.5f))

        if (nationality.hasEPassportChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun VietnamPassportLayout(goldColor: Color) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        // Top header (centered, 2 lines)
        Text(
            text = "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM",
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            textAlign = TextAlign.Center,
            lineHeight = 9.sp,
            maxLines = 2,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "SOCIALIST REPUBLIC OF VIETNAM",
            fontSize = 6.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Serif,
            color = goldColor.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.weight(0.15f))

        // Rich filled gold-foil Vietnam Coat of Arms
        RichVietnamCoatOfArms(color = goldColor, modifier = Modifier.size(95.dp))

        Spacer(Modifier.weight(0.1f))

        // HỘ CHIẾU + PASSPORT (centered)
        Text(
            text = "HỘ CHIẾU",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 3.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "PASSPORT",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.weight(0.25f))

        // ICAO BiometricChipSymbol at bottom
        BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SingaporePassportLayout(goldColor: Color, hasChip: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "REPUBLIC OF SINGAPORE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.weight(0.25f))

        SingaporeCoatOfArms(color = goldColor, modifier = Modifier.size(90.dp))

        Spacer(Modifier.weight(0.2f))

        Text(
            text = "PASSPORT",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 4.sp,
        )

        Spacer(Modifier.weight(0.4f))

        if (hasChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun JapanPassportLayout(goldColor: Color, hasChip: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "日本国旅券",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 4.sp,
        )

        Spacer(Modifier.weight(0.25f))

        ImperialChrysanthemum(color = goldColor, modifier = Modifier.size(85.dp))

        Spacer(Modifier.weight(0.2f))

        Text(
            text = "JAPAN PASSPORT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.weight(0.4f))

        if (hasChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun USPassportLayout(goldColor: Color, hasChip: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        Text(
            text = "PASSPORT",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 3.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "United States of America",
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 1.sp,
        )

        Spacer(Modifier.weight(0.2f))

        USGreatSealEagle(color = goldColor, modifier = Modifier.size(100.dp))

        Spacer(Modifier.weight(0.5f))

        if (hasChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FrancePassportLayout(goldColor: Color, hasChip: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        Text(
            text = "UNION EUROPÉENNE",
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            color = goldColor,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "RÉPUBLIQUE FRANÇAISE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 1.5.sp,
        )

        Spacer(Modifier.weight(0.25f))

        FranceRFEmblem(color = goldColor, modifier = Modifier.size(75.dp))

        Spacer(Modifier.weight(0.2f))

        Text(
            text = "PASSEPORT",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = goldColor,
            letterSpacing = 3.sp,
        )

        Spacer(Modifier.weight(0.4f))

        if (hasChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun UKPassportLayout(goldColor: Color, hasChip: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        Text(
            text = "BRITISH PASSPORT",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = goldColor,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.weight(0.2f))

        UKRoyalCoatOfArms(color = goldColor, modifier = Modifier.size(100.dp))

        Spacer(Modifier.weight(0.15f))

        Text(
            text = "UNITED KINGDOM OF\nGREAT BRITAIN AND\nNORTHERN IRELAND",
            fontSize = 7.sp,
            fontWeight = FontWeight.SemiBold,
            color = goldColor,
            textAlign = TextAlign.Center,
            lineHeight = 9.sp,
        )

        Spacer(Modifier.weight(0.3f))

        if (hasChip) {
            BiometricChipIcon(color = goldColor.copy(alpha = 0.6f), modifier = Modifier.size(width = 32.dp, height = 20.dp))
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SwissPassportLayout(goldColor: Color) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 16.dp)
                .size(70.dp),
        ) {
            SwissCross(color = goldColor, modifier = Modifier.fillMaxSize())
        }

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

        BiometricChipIcon(
            color = goldColor.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp)
                .size(width = 32.dp, height = 20.dp),
        )
    }
}

// MARK: - ICAO Biometric Chip Symbol

@Composable
fun BiometricChipIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.height * 0.12f
        val circleR = minOf(size.width, size.height) * 0.22f
        val centerX = size.width / 2
        val centerY = size.height / 2

        drawRoundRect(
            color = color,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.2f),
            style = Stroke(width = strokeW),
        )

        drawCircle(
            color = color,
            radius = circleR,
            center = Offset(centerX, centerY),
            style = Stroke(width = strokeW),
        )

        drawLine(
            color = color,
            start = Offset(strokeW, centerY),
            end = Offset(centerX - circleR - strokeW / 2, centerY),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt,
        )

        drawLine(
            color = color,
            start = Offset(centerX + circleR + strokeW / 2, centerY),
            end = Offset(size.width - strokeW, centerY),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt,
        )
    }
}

// MARK: - Swiss Cross

@Composable
private fun SwissCross(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val armWidth = size.width * 0.3f
        val armLength = size.width

        drawRect(
            color = color,
            topLeft = Offset((size.width - armWidth) / 2, 0f),
            size = Size(armWidth, armLength),
        )
        drawRect(
            color = color,
            topLeft = Offset(0f, (size.height - armWidth) / 2),
            size = Size(armLength, armWidth),
        )
    }
}

// MARK: - Rich Vietnam Coat of Arms (64×64 coord space design)

@Composable
private fun RichVietnamCoatOfArms(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scale = minOf(size.width, size.height) / 64f

        // Circular emblem disc with gold border
        val discCenter = Offset(32f * scale, 26f * scale)
        val discRadius = 17f * scale

        // Outer circle border
        drawCircle(
            color = color,
            radius = discRadius,
            center = discCenter,
            style = Stroke(width = 1.5f * scale),
        )

        // Subtle embossed interior
        drawCircle(
            color = color.copy(alpha = 0.12f),
            radius = discRadius - 1.5f * scale,
            center = discCenter,
        )

        // Sharp 5-pointed gold star centered
        drawFilledStar(color, discCenter, 10f * scale, 5)

        // Left rice wreath
        drawRichWreath(color, scale, isLeft = true)
        // Right rice wreath
        drawRichWreath(color, scale, isLeft = false)

        // Toothed gold cogwheel at bottom center
        drawRichCogwheel(color, scale)

        // Solid curved gold ribbon banner
        drawRichRibbon(color, scale)
    }
}

// Legacy alias for backward compatibility
@Composable
private fun VietnamCoatOfArms(color: Color, modifier: Modifier = Modifier) {
    RichVietnamCoatOfArms(color = color, modifier = modifier)
}

private fun DrawScope.drawFilledStar(color: Color, center: Offset, radius: Float, points: Int) {
    val path = Path()
    val innerRadius = radius * 0.4f

    for (i in 0 until points * 2) {
        val angle = (i * PI / points - PI / 2).toFloat()
        val r = if (i % 2 == 0) radius else innerRadius
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawPath(path, color)
}

private fun DrawScope.drawRichWreath(color: Color, scale: Float, isLeft: Boolean) {
    // Plump curved stalk arc
    val path = Path()
    if (isLeft) {
        path.moveTo(12f * scale, 28f * scale)
        path.quadraticTo(6f * scale, 44f * scale, 26f * scale, 52f * scale)
    } else {
        path.moveTo(52f * scale, 28f * scale)
        path.quadraticTo(58f * scale, 44f * scale, 38f * scale, 52f * scale)
    }
    drawPath(path, color, style = Stroke(width = 1.2f * scale))

    // Filled gold oval rice grains along the arc
    val grainPositions = if (isLeft) {
        listOf(
            Triple(10f, 32f, -50f), Triple(8f, 38f, -35f), Triple(8f, 44f, -20f),
            Triple(12f, 48f, -5f), Triple(18f, 51f, 15f), Triple(24f, 52f, 30f)
        )
    } else {
        listOf(
            Triple(54f, 32f, 50f), Triple(56f, 38f, 35f), Triple(56f, 44f, 20f),
            Triple(52f, 48f, 5f), Triple(46f, 51f, -15f), Triple(40f, 52f, -30f)
        )
    }

    for ((x, y, angleDeg) in grainPositions) {
        rotate(angleDeg, pivot = Offset(x * scale, y * scale)) {
            drawOval(
                color = color,
                topLeft = Offset((x - 2.5f) * scale, (y - 1f) * scale),
                size = Size(5f * scale, 2f * scale),
            )
        }
    }
}

private fun DrawScope.drawRichCogwheel(color: Color, scale: Float) {
    val cx = 32f * scale
    val cy = 54f * scale
    val innerR = 3.5f * scale
    val outerR = 5.5f * scale
    val teeth = 10

    // Inner circle
    drawCircle(color = color, radius = innerR, center = Offset(cx, cy))

    // Teeth
    for (i in 0 until teeth) {
        val angle = i * 2 * PI.toFloat() / teeth - PI.toFloat() / 2
        val x1 = cx + cos(angle - 0.2f) * innerR
        val y1 = cy + sin(angle - 0.2f) * innerR
        val x2 = cx + cos(angle + 0.2f) * innerR
        val y2 = cy + sin(angle + 0.2f) * innerR
        val x3 = cx + cos(angle) * outerR
        val y3 = cy + sin(angle) * outerR

        val toothPath = Path().apply {
            moveTo(x1, y1)
            lineTo(x3, y3)
            lineTo(x2, y2)
            close()
        }
        drawPath(toothPath, color)
    }
}

private fun DrawScope.drawRichRibbon(color: Color, scale: Float) {
    val ribbonPath = Path().apply {
        moveTo(16f * scale, 56f * scale)
        quadraticTo(32f * scale, 60f * scale, 48f * scale, 56f * scale)
        lineTo(46f * scale, 60f * scale)
        quadraticTo(32f * scale, 63f * scale, 18f * scale, 60f * scale)
        close()
    }
    drawPath(ribbonPath, color)
}

/** Simple wreath branch for France RF / Generic emblems (not Vietnam). */
private fun DrawScope.drawWreathBranch(color: Color, isLeft: Boolean) {
    val direction = if (isLeft) -1f else 1f
    val startX = if (isLeft) size.width * 0.35f else size.width * 0.65f
    val path = Path()
    for (i in 0 until 8) {
        val t = i / 7f
        val y = size.height * (0.75f - t * 0.55f)
        val curve = sin(t * PI.toFloat()) * size.width * 0.25f * direction
        val x = startX + curve
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color, style = Stroke(width = 2f))
}

private fun DrawScope.drawRibbon(color: Color) {
    val path = Path().apply {
        moveTo(size.width * 0.2f, size.height * 0.85f)
        quadraticTo(size.width * 0.5f, size.height * 0.78f, size.width * 0.8f, size.height * 0.85f)
        lineTo(size.width * 0.78f, size.height * 0.9f)
        quadraticTo(size.width * 0.5f, size.height * 0.84f, size.width * 0.22f, size.height * 0.9f)
        close()
    }
    drawPath(path, color)
}

// MARK: - Singapore Coat of Arms

@Composable
private fun SingaporeCoatOfArms(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawShield(color, size.width * 0.5f, size.height * 0.55f, size.width * 0.35f)
        drawCrescentAndStars(color, size.width * 0.5f, size.height * 0.4f)
        drawRibbon(color)
    }
}

private fun DrawScope.drawShield(color: Color, cx: Float, cy: Float, shieldW: Float) {
    val path = Path().apply {
        moveTo(cx - shieldW / 2, cy - shieldW * 0.4f)
        lineTo(cx - shieldW / 2, cy + shieldW * 0.2f)
        quadraticTo(cx - shieldW / 2, cy + shieldW * 0.5f, cx, cy + shieldW * 0.6f)
        quadraticTo(cx + shieldW / 2, cy + shieldW * 0.5f, cx + shieldW / 2, cy + shieldW * 0.2f)
        lineTo(cx + shieldW / 2, cy - shieldW * 0.4f)
        lineTo(cx, cy - shieldW * 0.5f)
        close()
    }
    drawPath(path, color, style = Stroke(width = 2f))
}

private fun DrawScope.drawCrescentAndStars(color: Color, cx: Float, cy: Float) {
    val crescentR = size.width * 0.08f

    drawArc(
        color = color,
        startAngle = 30f,
        sweepAngle = 300f,
        useCenter = false,
        topLeft = Offset(cx - crescentR, cy - crescentR - size.height * 0.1f),
        size = Size(crescentR * 2, crescentR * 2),
        style = Stroke(width = 1.5f),
    )

    val starY = cy + size.height * 0.02f
    val starSpacing = size.width * 0.05f
    for (i in -2..2) {
        drawFilledStar(color, Offset(cx + i * starSpacing, starY), size.width * 0.025f, 5)
    }
}

// MARK: - Imperial Chrysanthemum

@Composable
private fun ImperialChrysanthemum(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val outerRadius = minOf(size.width, size.height) / 2 * 0.9f
        val innerRadius = outerRadius * 0.35f

        for (i in 0 until 16) {
            val angle = (i * PI / 8 - PI / 2).toFloat()
            val petalPath = Path().apply {
                val tipX = centerX + cos(angle) * outerRadius
                val tipY = centerY + sin(angle) * outerRadius
                val baseX = centerX + cos(angle) * innerRadius
                val baseY = centerY + sin(angle) * innerRadius
                val ctrl1X = centerX + cos(angle - 0.15f) * outerRadius * 0.7f
                val ctrl1Y = centerY + sin(angle - 0.15f) * outerRadius * 0.7f
                val ctrl2X = centerX + cos(angle + 0.15f) * outerRadius * 0.7f
                val ctrl2Y = centerY + sin(angle + 0.15f) * outerRadius * 0.7f

                moveTo(baseX, baseY)
                quadraticTo(ctrl1X, ctrl1Y, tipX, tipY)
                quadraticTo(ctrl2X, ctrl2Y, baseX, baseY)
                close()
            }
            drawPath(petalPath, color)
        }

        drawCircle(color, innerRadius * 0.6f, Offset(centerX, centerY))
    }
}

// MARK: - US Great Seal Eagle

@Composable
private fun USGreatSealEagle(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val shieldW = size.width * 0.25f
        val shieldH = size.height * 0.35f

        val wingPath = Path().apply {
            moveTo(centerX, size.height * 0.35f)
            quadraticTo(size.width * 0.2f, size.height * 0.25f, 0f, size.height * 0.15f)
            moveTo(centerX, size.height * 0.35f)
            quadraticTo(size.width * 0.8f, size.height * 0.25f, size.width, size.height * 0.15f)
        }
        drawPath(wingPath, color, style = Stroke(width = 2f))

        drawShield(color, centerX, size.height * 0.5f, shieldW)

        for (i in 0..6) {
            val x = centerX - shieldW * 0.4f + i * shieldW * 0.13f
            drawLine(
                color = color,
                start = Offset(x, size.height * 0.75f),
                end = Offset(x, size.height * 0.9f),
                strokeWidth = 1.5f,
            )
        }

        drawCircle(color, size.width * 0.05f, Offset(centerX, size.height * 0.18f), style = Stroke(width = 2f))
    }
}

// MARK: - France RF Emblem

@Composable
private fun FranceRFEmblem(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWreathBranch(color, isLeft = true)
            drawWreathBranch(color, isLeft = false)
        }
        Text(
            text = "RF",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = color,
        )
    }
}

// MARK: - UK Royal Coat of Arms

@Composable
private fun UKRoyalCoatOfArms(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2

        val crownPath = Path().apply {
            moveTo(centerX - size.width * 0.15f, size.height * 0.2f)
            lineTo(centerX - size.width * 0.1f, size.height * 0.1f)
            lineTo(centerX - size.width * 0.05f, size.height * 0.15f)
            lineTo(centerX, size.height * 0.05f)
            lineTo(centerX + size.width * 0.05f, size.height * 0.15f)
            lineTo(centerX + size.width * 0.1f, size.height * 0.1f)
            lineTo(centerX + size.width * 0.15f, size.height * 0.2f)
        }
        drawPath(crownPath, color, style = Stroke(width = 2f))

        drawShield(color, centerX, size.height * 0.5f, size.width * 0.3f)

        val lionPath = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.75f)
            lineTo(size.width * 0.15f, size.height * 0.5f)
            quadraticTo(size.width * 0.2f, size.height * 0.35f, size.width * 0.25f, size.height * 0.3f)
        }
        drawPath(lionPath, color, style = Stroke(width = 1.5f))

        val unicornPath = Path().apply {
            moveTo(size.width * 0.9f, size.height * 0.75f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
            quadraticTo(size.width * 0.8f, size.height * 0.35f, size.width * 0.75f, size.height * 0.3f)
            lineTo(size.width * 0.72f, size.height * 0.15f)
        }
        drawPath(unicornPath, color, style = Stroke(width = 1.5f))

        drawRibbon(color)
    }
}

// MARK: - Generic Wreath Emblem

@Composable
private fun GenericWreathEmblem(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            drawWreathBranch(color, isLeft = true)
            drawWreathBranch(color, isLeft = false)

            val cx = size.width / 2
            val cy = size.height / 2
            val r = minOf(size.width, size.height) * 0.25f

            drawCircle(color, r, Offset(cx, cy), style = Stroke(width = 1.5f))
            drawOval(color, Offset(cx - r * 0.4f, cy - r), Size(r * 0.8f, r * 2), style = Stroke(width = 1f))
            drawLine(color, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1f)
        }
    }
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
