package com.stampbook.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.AirlineLiveryPalette
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp

private val ThermalPaper = Color(0xFFFFFBF4)
private val PerforationGray = Color(0xFFD7C49A)
private val Navy = Color(0xFF1F2A44)

/**
 * V1 · Tactile Thermal Tear-Off Stub boarding pass design.
 */
@Composable
fun ThermalBoardingPass(
    ticket: FlightTicket,
    stamp: PassportStamp?,
    livery: AirlineLiveryPalette,
    originCity: String = "",
    destinationCity: String = "",
    modifier: Modifier = Modifier,
) {
    var stubDetached by remember { mutableStateOf(false) }
    val stubOffset by animateFloatAsState(
        targetValue = if (stubDetached) 20f else 0f,
        label = "stub-offset",
    )
    val stubAlpha by animateFloatAsState(
        targetValue = if (stubDetached) 0.7f else 1f,
        label = "stub-alpha",
    )

    val primaryColor = parseHex(livery.primaryHex)
    val textColor = parseHex(livery.textHex)
    val displayOriginCity = originCity.ifEmpty { ticket.originIata }
    val displayDestCity = destinationCity.ifEmpty { ticket.destinationIata }

    BoxWithConstraints(modifier = modifier) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            HorizontalBoardingPass(
                ticket = ticket,
                livery = livery,
                primaryColor = primaryColor,
                textColor = textColor,
                originCity = displayOriginCity,
                destinationCity = displayDestCity,
                stubDetached = stubDetached,
                stubOffset = stubOffset,
                stubAlpha = stubAlpha,
                onToggleStub = { stubDetached = !stubDetached },
            )
        } else {
            VerticalBoardingPass(
                ticket = ticket,
                livery = livery,
                primaryColor = primaryColor,
                textColor = textColor,
                originCity = displayOriginCity,
                destinationCity = displayDestCity,
                stubDetached = stubDetached,
                stubOffset = stubOffset,
                stubAlpha = stubAlpha,
                onToggleStub = { stubDetached = !stubDetached },
            )
        }
    }
}

@Composable
private fun VerticalBoardingPass(
    ticket: FlightTicket,
    livery: AirlineLiveryPalette,
    primaryColor: Color,
    textColor: Color,
    originCity: String,
    destinationCity: String,
    stubDetached: Boolean,
    stubOffset: Float,
    stubAlpha: Float,
    onToggleStub: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(ThermalPaper)
            .clickable(onClick = onToggleStub),
    ) {
        // Airline header
        AirlineHeader(ticket, livery, primaryColor, textColor)

        // Route section
        RouteSection(ticket, primaryColor, originCity, destinationCity)

        // Metadata section
        MetadataSection(ticket)

        // Passenger section
        PassengerSection(ticket)

        // Perforation line
        PerforationLine()

        // Tear-off stub
        Box(
            modifier = Modifier
                .offset(y = stubOffset.dp)
                .alpha(stubAlpha),
        ) {
            StubSection(ticket)
        }
    }
}

@Composable
private fun HorizontalBoardingPass(
    ticket: FlightTicket,
    livery: AirlineLiveryPalette,
    primaryColor: Color,
    textColor: Color,
    originCity: String,
    destinationCity: String,
    stubDetached: Boolean,
    stubOffset: Float,
    stubAlpha: Float,
    onToggleStub: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(ThermalPaper)
            .clickable(onClick = onToggleStub),
    ) {
        // Main pass
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        ) {
            AirlineHeader(ticket, livery, primaryColor, textColor)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Route
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ticket.originIata,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Navy,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Default.Flight,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = ticket.destinationIata,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Navy,
                    )
                }

                // Metadata
                Column(horizontalAlignment = Alignment.End) {
                    MetadataItem("GATE", ticket.gate ?: "—")
                    MetadataItem("SEAT", ticket.seat ?: "—")
                }
            }

            // Passenger
            Text(
                text = ticket.passengerName ?: "PASSENGER",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Navy,
                fontWeight = FontWeight.Medium,
            )
        }

        // Vertical perforation
        VerticalPerforationLine()

        // Stub
        Box(
            modifier = Modifier
                .width(100.dp)
                .offset(x = stubOffset.dp)
                .alpha(stubAlpha),
        ) {
            val flightLabel = buildFlightLabel(ticket.airlineCode, ticket.flightNumber)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                BarcodeView(modifier = Modifier.size(60.dp, 40.dp))
                Spacer(Modifier.height(8.dp))
                if (flightLabel.isNotEmpty()) {
                    Text(
                        text = flightLabel,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Navy.copy(alpha = 0.6f),
                    )
                }
                Text(
                    text = ticket.seat ?: "—",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Navy,
                )
            }
        }
    }
}

@Composable
private fun AirlineHeader(
    ticket: FlightTicket,
    livery: AirlineLiveryPalette,
    primaryColor: Color,
    textColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(primaryColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = ticket.airlineName.ifEmpty { "Boarding Pass" },
            color = textColor,
            fontWeight = FontWeight.SemiBold,
        )

        if (ticket.flightNumber.isNotEmpty()) {
            Text(
                text = ticket.flightNumber,
                color = textColor,
                fontFamily = FontFamily.Monospace,
            )
        }
    }

    // Stripe accent
    if (livery.hasStripe && livery.stripeColors.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
        ) {
            livery.stripeColors.forEach { stripeHex ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(parseHex(stripeHex)),
                )
            }
        }
    }
}

@Composable
private fun RouteSection(
    ticket: FlightTicket,
    primaryColor: Color,
    originCity: String = "",
    destinationCity: String = "",
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Origin
        Column {
            Text(
                text = ticket.originIata,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Navy,
            )
            if (originCity.isNotEmpty() && originCity != ticket.originIata) {
                Text(
                    text = originCity,
                    fontSize = 12.sp,
                    color = Navy.copy(alpha = 0.6f),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        // Arrow with airplane
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Default.Flight,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(24.dp),
            )
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(1.dp)
                    .background(primaryColor),
            )
        }

        Spacer(Modifier.width(12.dp))

        // Destination
        Column {
            Text(
                text = ticket.destinationIata,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Navy,
            )
            if (destinationCity.isNotEmpty() && destinationCity != ticket.destinationIata) {
                Text(
                    text = destinationCity,
                    fontSize = 12.sp,
                    color = Navy.copy(alpha = 0.6f),
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Date and cabin
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = ticket.flightDateIso,
                color = Navy,
                fontWeight = FontWeight.Medium,
            )
            ticket.cabinClass?.let { cabin ->
                Text(
                    text = cabinClassName(cabin),
                    color = Navy.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun MetadataSection(ticket: FlightTicket) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.03f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        MetadataColumn("BOARD", "NOW")
        MetadataColumn("GATE", ticket.gate ?: "—")
        MetadataColumn("SEAT", ticket.seat ?: "—")
        MetadataColumn("SEQ", "001")
    }
}

@Composable
private fun MetadataColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = Navy.copy(alpha = 0.6f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            color = Navy,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun MetadataItem(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label: ",
            color = Navy.copy(alpha = 0.6f),
            fontSize = 10.sp,
        )
        Text(
            text = value,
            color = Navy,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun PassengerSection(ticket: FlightTicket) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "PASSENGER",
                color = Navy.copy(alpha = 0.6f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = ticket.passengerName ?: "PASSENGER",
                color = Navy,
                fontWeight = FontWeight.Medium,
            )
        }

        ticket.pnr?.let { pnr ->
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PNR",
                    color = Navy.copy(alpha = 0.6f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = pnr,
                    color = Navy,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun PerforationLine() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left notch
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(x = (-10).dp)
                .clip(CircleShape)
                .background(Color(0xFFE7DCC4)),
        )

        // Dashed line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    color = PerforationGray,
                ),
        )

        // Right notch
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(x = 10.dp)
                .clip(CircleShape)
                .background(Color(0xFFE7DCC4)),
        )
    }
}

@Composable
private fun VerticalPerforationLine() {
    Column(
        modifier = Modifier
            .width(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top notch
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(y = (-10).dp)
                .clip(CircleShape)
                .background(Color(0xFFE7DCC4)),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .width(1.dp)
                .background(PerforationGray),
        )

        // Bottom notch
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(y = 10.dp)
                .clip(CircleShape)
                .background(Color(0xFFE7DCC4)),
        )
    }
}

@Composable
private fun StubSection(ticket: FlightTicket) {
    val flightLabel = buildFlightLabel(ticket.airlineCode, ticket.flightNumber)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BarcodeView(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 24.dp),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (flightLabel.isNotEmpty()) {
                Text(
                    text = flightLabel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Navy.copy(alpha = 0.6f),
                )
                Text(
                    text = " • ",
                    color = Navy.copy(alpha = 0.6f),
                )
            }
            Text(
                text = ticket.seat ?: "—",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Navy.copy(alpha = 0.6f),
            )
            Text(
                text = " • ",
                color = Navy.copy(alpha = 0.6f),
            )
            Text(
                text = "GATE ${ticket.gate ?: "—"}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Navy.copy(alpha = 0.6f),
            )
        }
    }
}

private fun buildFlightLabel(airlineCode: String, flightNumber: String): String {
    if (airlineCode.isEmpty() && flightNumber.isEmpty()) return ""
    if (airlineCode.isEmpty()) return flightNumber
    if (flightNumber.isEmpty()) return airlineCode
    return "$airlineCode $flightNumber"
}

@Composable
private fun BarcodeView(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        val widths = listOf(1, 2, 1, 3, 2, 1, 2, 1, 3, 1)
        repeat(50) { i ->
            Box(
                modifier = Modifier
                    .width(widths[i % widths.size].dp)
                    .height(50.dp)
                    .background(Color.Black),
            )
            Spacer(Modifier.width(1.dp))
        }
    }
}

private fun cabinClassName(code: String): String = when (code.uppercase()) {
    "F" -> "First"
    "J", "C" -> "Business"
    "W" -> "Premium Economy"
    "Y" -> "Economy"
    else -> code
}

private fun parseHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
