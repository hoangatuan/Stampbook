package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(tickets, key = { it.id }) { ticket ->
            val stamp = stamps.firstOrNull { it.ticketId == ticket.id }
            val livery = sdk.airlineLivery(ticket.airlineCode)
            ThermalBoardingPass(
                ticket = ticket,
                stamp = stamp,
                livery = livery,
                originCity = sdk.cityForAirport(ticket.originIata),
                destinationCity = sdk.cityForAirport(ticket.destinationIata),
            )
        }
    }
}
