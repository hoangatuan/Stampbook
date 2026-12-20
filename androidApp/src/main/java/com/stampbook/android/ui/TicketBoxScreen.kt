package com.stampbook.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp

@Composable
fun TicketBoxScreen(
    tickets: List<FlightTicket>,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
) {
    if (tickets.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No boarding passes yet. Tap + to collect one.", color = Color(0xFF1F2A44))
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7DCC4)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(tickets, key = { it.id }) { ticket ->
            val stamp = stamps.firstOrNull { it.ticketId == ticket.id }
            BoardingPassCard(ticket = ticket, stamp = stamp, accentHex = sdk.airline(ticket.airlineCode).accentHex)
        }
    }
}

@Composable
private fun BoardingPassCard(
    ticket: FlightTicket,
    stamp: PassportStamp?,
    accentHex: String,
) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, label = "ticket-flip")
    val accent = parseHex(accentHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable { flipped = !flipped },
    ) {
        if (rotation <= 90f) {
            TicketFront(ticket = ticket, accent = accent)
        } else {
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                TicketBack(ticket = ticket, stamp = stamp, accent = accent)
            }
        }
    }
}

@Composable
private fun TicketFront(ticket: FlightTicket, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFBF4), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(ticket.airlineName, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(ticket.flightNumber, color = Color.White, fontFamily = FontFamily.Monospace)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AirportCode(ticket.originIata)
            Text("  →  ", color = Color(0xFF1F2A44), fontSize = 22.sp)
            AirportCode(ticket.destinationIata)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(ticket.flightDateIso, color = Color(0xFF1F2A44))
                Text(
                    listOfNotNull(ticket.seat?.let { "Seat $it" }, ticket.cabinClass?.let { "Cabin $it" })
                        .joinToString(" · ")
                        .ifBlank { "Boarding pass" },
                    color = Color(0xFF1F2A44).copy(alpha = 0.7f),
                    fontSize = 13.sp,
                )
            }
        }
        // Perforated stub divider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Color(0xFFD7C49A)),
            )
            Text("  ✂  ", color = Color(0xFFD7C49A))
            Box(
                Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Color(0xFFD7C49A)),
            )
        }
        Text(
            text = ticket.passengerName ?: "Passenger",
            modifier = Modifier.padding(16.dp),
            color = Color(0xFF1F2A44),
        )
    }
}

@Composable
private fun TicketBack(ticket: FlightTicket, stamp: PassportStamp?, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFBF4), RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text("Paired stamp", color = accent, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (stamp == null) {
            Text("No stamp linked to this ticket.", color = Color(0xFF1F2A44))
        } else {
            Text("${stamp.stampType.name} · ${stamp.countryName}", style = MaterialTheme.typography.titleMedium)
            Text("${stamp.cityName} (${stamp.airportIata})")
            Text("Passport page ${stamp.pageNumber}, slot ${stamp.slotIndex + 1}")
            Text(stamp.stampDateIso, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(8.dp))
        Text("Tap to flip back", color = Color(0xFF1F2A44).copy(alpha = 0.55f), fontSize = 12.sp)
        Text("${ticket.originIata} → ${ticket.destinationIata}", color = Color(0xFF1F2A44).copy(alpha = 0.55f))
    }
}

@Composable
private fun AirportCode(code: String) {
    Text(code, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color(0xFF1F2A44))
}

private fun parseHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF3D4A5C
    return Color(0xFF000000 or value)
}
