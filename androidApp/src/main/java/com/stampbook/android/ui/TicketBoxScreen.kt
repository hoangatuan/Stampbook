package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.PassportStamp

private val Paper = Color(0xFFF5EFE4)
private val Navy = Color(0xFF1F2A44)
private val PillCream = Color(0xFFFBF7EE)
private val PillBorder = Color(0xFFDDD3BE)
private val Brass = Color(0xFFC9A227)
private val Muted = Color(0xFF8A8274)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketBoxScreen(
    tickets: List<FlightTicket>,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
) {
    if (tickets.isEmpty()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Paper),
            contentAlignment = Alignment.Center,
        ) {
            Text("No boarding passes yet. Tap + to collect one.", color = Navy)
        }
        return
    }

    var yearFilter by remember { mutableStateOf("All") }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var showExpandedMap by remember { mutableStateOf(false) }

    val years = remember(tickets) { sdk.availableFlightYears(tickets) }
    val yearOptions = remember(years) { listOf("All") + years.map { it.toString() } }
    val stats = remember(tickets, yearFilter) { sdk.ticketStatsForYear(tickets, yearFilter) }
    val visibleTickets = remember(tickets, yearFilter) { sdk.filterTicketsByYear(tickets, yearFilter) }
    val selectedTicket = visibleTickets.firstOrNull { it.id == selectedTicketId }
    val routePill = selectedTicket?.let {
        val km = sdk.flightDistanceKm(it.originIata, it.destinationIata)
        sdk.routePillLabel(it.originIata, it.destinationIata, km)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tickets",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp,
                    color = Navy,
                )
                Spacer(Modifier.height(12.dp))
                YearFilterRow(
                    options = yearOptions,
                    selected = yearFilter,
                    onSelect = {
                        yearFilter = it
                        selectedTicketId = null
                    },
                )
            }
        }

        item {
            RouteMapCard(
                routes = stats.routes,
                selectedTicket = selectedTicket,
                kpiLabel = sdk.kpiStripLabel(stats),
                routePill = routePill,
                onClearSelection = { selectedTicketId = null },
                onExpand = { showExpandedMap = true },
            )
        }

        item {
            WalletPassStack(
                tickets = visibleTickets,
                selectedTicketId = selectedTicketId,
                stampBadge = { ticket ->
                    val page = sdk.stampedPageForTicket(ticket.id, stamps)
                    sdk.stampedBadgeLabel(page)
                },
                distanceLabel = { ticket ->
                    val km = sdk.flightDistanceKm(ticket.originIata, ticket.destinationIata)
                    "${sdk.formatKm(km)} km"
                },
                livery = { sdk.airlineLivery(it.airlineCode) },
                originCity = { sdk.cityForAirport(it.originIata) },
                destinationCity = { sdk.cityForAirport(it.destinationIata) },
                onSelect = { ticket ->
                    selectedTicketId = if (selectedTicketId == ticket.id) null else ticket.id
                },
            )
        }
    }

    if (showExpandedMap) {
        ModalBottomSheet(
            onDismissRequest = { showExpandedMap = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Paper,
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "Route Map",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    color = Navy,
                )
                Spacer(Modifier.height(12.dp))
                RouteMapCard(
                    routes = stats.routes,
                    selectedTicket = selectedTicket,
                    kpiLabel = sdk.kpiStripLabel(stats),
                    routePill = routePill,
                    onClearSelection = { selectedTicketId = null },
                    onExpand = { showExpandedMap = false },
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun YearFilterRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Text(
                text = option,
                color = if (isSelected) Navy else Muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) PillCream else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) Brass else PillBorder,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .clickable { onSelect(option) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}
