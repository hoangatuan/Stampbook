package com.stampbook.android.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.StampLandmarkIcon
import com.stampbook.shared.model.StampShape

/**
 * Style B · Illustrated Collector stamp rendering with country-specific designs.
 */
@Composable
fun IllustratedStampBadge(
    stamp: PassportStamp,
    sdk: StampbookSdk,
    modifier: Modifier = Modifier,
) {
    val style = sdk.resolveStampStyle(stamp)
    val template = style.template
    val primaryInk = parseHex(template.primaryInkHex)
    val secondaryInk = parseHex(template.secondaryInkHex)

    Box(
        modifier = modifier
            .rotate(stamp.rotationDeg.toFloat()),
        contentAlignment = Alignment.Center,
    ) {
        when (template.shape) {
            StampShape.OVAL -> OvalStamp(
                stamp = stamp,
                style = style,
                primaryInk = primaryInk,
                secondaryInk = secondaryInk,
            )

            StampShape.ROUNDED_RECT -> RoundedRectStamp(
                stamp = stamp,
                style = style,
                primaryInk = primaryInk,
                secondaryInk = secondaryInk,
            )

            StampShape.SQUARE -> SquareStamp(
                stamp = stamp,
                style = style,
                primaryInk = primaryInk,
                secondaryInk = secondaryInk,
            )

            StampShape.HEXAGON, StampShape.OCTAGON -> OctagonStamp(
                stamp = stamp,
                style = style,
                primaryInk = primaryInk,
                secondaryInk = secondaryInk,
            )

            StampShape.SCHENGEN_RECT -> SchengenStamp(
                stamp = stamp,
                style = style,
                primaryInk = primaryInk,
                secondaryInk = secondaryInk,
            )
        }
    }
}


@Composable
private fun StampDateText(
    date: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = date,
        color = color,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = TextAlign.Center,
        autoSize = TextAutoSize.StepBased(
            minFontSize = fontSize * 0.75f,
            maxFontSize = fontSize,
        ),
        modifier = modifier,
    )
}


@Composable
private fun OvalStamp(
    stamp: PassportStamp,
    style: com.stampbook.shared.model.ResolvedStampStyle,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val template = style.template

    Column(
        modifier = Modifier
            .border(2.5.dp, primaryInk, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = template.headerText,
            color = primaryInk,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 9.sp,
        )

        Spacer(Modifier.height(4.dp))

        LandmarkIcon(template.landmarkIcon, primaryInk, Modifier.size(20.dp))

        Text(
            text = stamp.airportIata,
            color = primaryInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )

        StampDateText(
            date = style.formattedDate,
            color = primaryInk,
            fontSize = 9.sp,
        )

        if (template.showAirplaneIcon) {
            Icon(
                Icons.Default.Flight,
                contentDescription = null,
                tint = primaryInk,
                modifier = Modifier.size(10.dp),
            )
        }
    }
}

@Composable
private fun RoundedRectStamp(
    stamp: PassportStamp,
    style: com.stampbook.shared.model.ResolvedStampStyle,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val template = style.template
    val cornerRadius = if (template.entryRounded) 10.dp else 4.dp

    Column(
        modifier = Modifier
            .border(2.5.dp, primaryInk, RoundedCornerShape(cornerRadius))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = template.headerText,
            color = primaryInk,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 9.sp,
        )

        Spacer(Modifier.height(3.dp))

        LandmarkIcon(template.landmarkIcon, primaryInk, Modifier.size(18.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stamp.airportIata,
                color = primaryInk,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
            Text(
                text = " • ",
                color = primaryInk,
                fontSize = 8.sp,
            )
            StampDateText(
            date = style.formattedDate,
            color = primaryInk,
            fontSize = 9.sp,
        )
        }

        template.authorityText?.let { authority ->
            Text(
                text = authority,
                color = secondaryInk,
                fontSize = 6.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun SquareStamp(
    stamp: PassportStamp,
    style: com.stampbook.shared.model.ResolvedStampStyle,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val template = style.template

    Column(
        modifier = Modifier
            .border(2.5.dp, primaryInk, RoundedCornerShape(4.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = template.headerText,
            color = primaryInk,
            fontSize = 6.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 8.sp,
        )

        Spacer(Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            LandmarkIcon(template.landmarkIcon, primaryInk, Modifier.size(22.dp))

            if (template.showMiniQr) {
                Spacer(Modifier.width(4.dp))
                MiniQrCode(primaryInk)
            }
        }

        Text(
            text = stamp.airportIata,
            color = primaryInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )

        StampDateText(
            date = style.formattedDate,
            color = primaryInk,
            fontSize = 8.sp,
        )

        template.additionalText?.let { additional ->
            Text(
                text = additional,
                color = secondaryInk,
                fontSize = 5.5.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun OctagonStamp(
    stamp: PassportStamp,
    style: com.stampbook.shared.model.ResolvedStampStyle,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val template = style.template

    Column(
        modifier = Modifier
            .border(2.5.dp, primaryInk, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = template.headerText,
            color = primaryInk,
            fontSize = 6.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 8.sp,
        )

        Spacer(Modifier.height(2.dp))

        LandmarkIcon(template.landmarkIcon, primaryInk, Modifier.size(16.dp))

        Text(
            text = stamp.airportIata,
            color = primaryInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )

        StampDateText(
            date = style.formattedDate,
            color = primaryInk,
            fontSize = 8.sp,
        )

        template.authorityText?.let { authority ->
            Text(
                text = authority,
                color = secondaryInk,
                fontSize = 5.5.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun SchengenStamp(
    stamp: PassportStamp,
    style: com.stampbook.shared.model.ResolvedStampStyle,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val template = style.template
    val cornerRadius = if (template.entryRounded) 8.dp else 2.dp

    Column(
        modifier = Modifier
            .border(2.dp, primaryInk, RoundedCornerShape(cornerRadius))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // EU 12-star ring with country code
        if (template.showEuStars) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stamp.countryCode,
                    color = primaryInk,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        LandmarkIcon(template.landmarkIcon, primaryInk, Modifier.size(14.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stamp.airportIata,
                color = primaryInk,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )

            if (template.showAirplaneIcon) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Default.Flight,
                    contentDescription = null,
                    tint = primaryInk,
                    modifier = Modifier.size(10.dp),
                )
            }

            Spacer(Modifier.width(4.dp))

            StampDateText(
            date = style.formattedDate,
            color = primaryInk,
            fontSize = 8.sp,
        )
        }
    }
}

@Composable
private fun LandmarkIcon(
    landmark: StampLandmarkIcon,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when (landmark) {
        StampLandmarkIcon.MT_FUJI_SAKURA -> Icons.Default.Landscape
        StampLandmarkIcon.JEWEL_CHANGI -> Icons.Default.LocationCity
        StampLandmarkIcon.LOTUS_LANDMARK -> Icons.Default.Park
        StampLandmarkIcon.WAT_ARUN -> Icons.Default.AccountBalance
        StampLandmarkIcon.TAEGEUK_SEOUL_TOWER -> Icons.Default.LocationCity
        StampLandmarkIcon.GOLDEN_GATE_LIBERTY -> Icons.Default.LocationCity
        StampLandmarkIcon.CROWN_BIG_BEN -> Icons.Default.LocationCity
        StampLandmarkIcon.EIFFEL_TOWER -> Icons.Default.LocationCity
        StampLandmarkIcon.BRANDENBURG_GATE -> Icons.Default.LocationCity
        StampLandmarkIcon.COLOSSEUM -> Icons.Default.AccountBalance
        StampLandmarkIcon.SAGRADA_FAMILIA -> Icons.Default.AccountBalance
        StampLandmarkIcon.WINDMILL -> Icons.Default.Park
        StampLandmarkIcon.PETRONAS_TOWERS -> Icons.Default.LocationCity
        StampLandmarkIcon.BALI_GATE_GARUDA -> Icons.Default.AccountBalance
        StampLandmarkIcon.TAIPEI_101 -> Icons.Default.LocationCity
        StampLandmarkIcon.SYDNEY_OPERA_HOUSE -> Icons.Default.LocationCity
        StampLandmarkIcon.MATTERHORN_SWISS_CROSS -> Icons.Default.Landscape
        StampLandmarkIcon.MAPLE_LEAF -> Icons.Default.Park
        StampLandmarkIcon.BURJ_KHALIFA -> Icons.Default.LocationCity
        StampLandmarkIcon.AIRPLANE -> Icons.Default.Flight
        StampLandmarkIcon.GLOBE -> Icons.Default.Public
        StampLandmarkIcon.NONE -> Icons.Default.Public
    }

    Icon(
        icon,
        contentDescription = null,
        tint = color,
        modifier = modifier,
    )
}

@Composable
private fun MiniQrCode(color: Color) {
    Column {
        for (row in 0 until 4) {
            Row {
                for (col in 0 until 4) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .padding(0.5.dp)
                            .then(
                                if ((row + col) % 2 == 0) {
                                    Modifier.border(1.dp, color, RoundedCornerShape(0.5.dp))
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }
    }
}

private fun parseHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
