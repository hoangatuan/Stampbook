package com.stampbook.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.AirlineLiveryPalette
import com.stampbook.shared.model.FlightTicket

private val Paper = Color(0xFFF5EFE4)
private val Thermal = Color(0xFFFFFBF4)
private val Navy = Color(0xFF1F2A44)
private val Perforation = Color(0xFFD7C49A)

@Composable
fun WalletPassStack(
    tickets: List<FlightTicket>,
    selectedTicketId: String?,
    stampBadge: (FlightTicket) -> String,
    distanceLabel: (FlightTicket) -> String,
    livery: (FlightTicket) -> AirlineLiveryPalette,
    originCity: (FlightTicket) -> String,
    destinationCity: (FlightTicket) -> String,
    onSelect: (FlightTicket) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tickets.forEach { ticket ->
            WalletPassCard(
                ticket = ticket,
                expanded = selectedTicketId == ticket.id,
                badge = stampBadge(ticket),
                distanceLabel = distanceLabel(ticket),
                livery = livery(ticket),
                originCity = originCity(ticket),
                destinationCity = destinationCity(ticket),
                onTap = { onSelect(ticket) },
            )
        }
    }
}

@Composable
private fun WalletPassCard(
    ticket: FlightTicket,
    expanded: Boolean,
    badge: String,
    distanceLabel: String,
    livery: AirlineLiveryPalette,
    originCity: String,
    destinationCity: String,
    onTap: () -> Unit,
) {
    val primary = parseHexColor(livery.primaryHex)
    val textOnHeader = parseHexColor(livery.textHex)
    val stamped = badge.contains("Stamped", ignoreCase = true)
    val pending = badge.contains("Tap to Stamp", ignoreCase = true) ||
        badge.equals("Pending", ignoreCase = true)
    val domestic = badge.equals("Domestic", ignoreCase = true)
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = if (expanded) (-4).dp else 0.dp)
            .shadow(if (expanded) 10.dp else 4.dp, shape, clip = false)
            .clip(shape)
            .background(Thermal)
            .border(1.dp, Color(0xFFE6DEC8), shape)
            .clickable(onClick = onTap),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(primary)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ticket.airlineName.ifBlank { ticket.airlineCode },
                color = textOnHeader,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = ticket.flightNumber,
                color = textOnHeader.copy(alpha = 0.92f),
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            )
            Text(" · ", color = textOnHeader.copy(alpha = 0.55f))
            Text(
                text = ticket.flightDateIso,
                color = textOnHeader.copy(alpha = 0.92f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${ticket.originIata} ✈ ${ticket.destinationIata}",
                color = Navy,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = badge,
                color = when {
                    stamped -> Color(0xFF3D6B4F)
                    pending -> Color(0xFF5C4A12)
                    domestic -> Color(0xFF6B7280)
                    else -> Color(0xFF8A8274)
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        when {
                            stamped -> Color(0xFFE7F2E8)
                            pending -> Color(0xFFE4C56A)
                            domestic -> Color(0xFFECE8E0)
                            else -> Color(0xFFF0EBE0)
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                PerforationRow()
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CityBlock(ticket.originIata, originCity, Alignment.Start, Modifier.weight(1f))
                        Icon(Icons.Filled.Flight, contentDescription = null, tint = primary)
                        CityBlock(ticket.destinationIata, destinationCity, Alignment.End, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth()) {
                        Meta("DISTANCE", distanceLabel, Modifier.weight(1f))
                        Meta("SEAT", ticket.seat ?: "—", Modifier.weight(1f))
                        Meta("GATE", ticket.gate ?: "—", Modifier.weight(1f))
                        Meta("CABIN", cabinName(ticket.cabinClass), Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("PNR", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = ticket.pnr ?: "—",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Navy,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = badge,
                            color = if (stamped) Color(0xFF3D6B4F) else Color(0xFF8A8274),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    BarcodeStrip()
                }
            }
        }
    }
}

@Composable
private fun PerforationRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .offset(x = (-9).dp)
                .clip(CircleShape)
                .background(Paper),
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Perforation.copy(alpha = 0.7f)),
        )
        Box(
            Modifier
                .size(18.dp)
                .offset(x = 9.dp)
                .clip(CircleShape)
                .background(Paper),
        )
    }
}

@Composable
private fun CityBlock(
    code: String,
    city: String,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Navy)
        Text(city, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
private fun Meta(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Navy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BarcodeStrip() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.03f))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(36) { i ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 1.dp)
                    .width(((i % 4) + 1).dp)
                    .height(34.dp)
                    .background(Navy.copy(alpha = if (i % 3 == 0) 0.85f else 0.35f)),
            )
        }
    }
}

private fun cabinName(code: String?): String = when (code?.uppercase()) {
    "F" -> "First"
    "J", "C" -> "Business"
    "W" -> "Premium"
    "Y", "M" -> "Economy"
    null, "" -> "—"
    else -> code
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
