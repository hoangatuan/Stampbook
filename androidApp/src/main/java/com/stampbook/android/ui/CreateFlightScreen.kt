package com.stampbook.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.Airport
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DeepNavy = Color(0xFF162646)
private val InkDark = Color(0xFF1A1D24)
private val BorderColor = Color(0xFFE4DFD3)
private val BgColor = Color(0xFFFAF8F4)
private val FieldBg = Color(0xFFF5F3EF)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateFlightScreen(
    viewModel: StampbookViewModel,
    onDismiss: () -> Unit,
) {
    var originAirport by remember { mutableStateOf<Airport?>(null) }
    var destinationAirport by remember { mutableStateOf<Airport?>(null) }
    var flightDate by remember { mutableStateOf(LocalDate.now()) }
    var useToday by remember { mutableStateOf(true) }

    var showOptionalDetails by remember { mutableStateOf(false) }
    var airlineCode by remember { mutableStateOf("") }
    var flightNumber by remember { mutableStateOf("") }
    var seat by remember { mutableStateOf("") }
    var gate by remember { mutableStateOf("") }

    var showOriginPicker by remember { mutableStateOf(false) }
    var showDestinationPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val canSave = originAirport != null && destinationAirport != null
    val quickOrigins = listOf("SIN", "SGN", "HKG", "BKK")
    val quickDestinations = listOf(
        "NRT" to "Tokyo",
        "CDG" to "Paris",
        "DPS" to "Bali",
        "ZRH" to "Zurich",
        "ICN" to "Seoul",
        "LHR" to "London",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor),
    ) {
        // Top bar: New flight + Scan Barcode + Close
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "New flight",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Scan Barcode",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DeepNavy,
                modifier = Modifier
                    .border(1.dp, BorderColor, RoundedCornerShape(50))
                    .background(Color.White, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = InkDark)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // FROM
            SectionLabel("FROM")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickOrigins.forEach { iata ->
                    QuickPill(
                        text = iata,
                        selected = originAirport?.iata == iata,
                        onClick = { originAirport = viewModel.airport(iata) },
                    )
                }
                SearchPill(onClick = { showOriginPicker = true })
            }

            // TO · DESTINATION
            SectionLabel("TO · DESTINATION")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickDestinations.forEach { (iata, city) ->
                    QuickPill(
                        text = "$iata · $city",
                        selected = destinationAirport?.iata == iata,
                        onClick = { destinationAirport = viewModel.airport(iata) },
                    )
                }
                SearchPill(onClick = { showDestinationPicker = true })
            }

            // DATE
            SectionLabel("DATE")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickPill(
                    text = "Today",
                    selected = useToday,
                    onClick = {
                        useToday = true
                        flightDate = LocalDate.now()
                    },
                )
                QuickPill(
                    text = flightDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)),
                    selected = !useToday,
                    onClick = { showDatePicker = true },
                )
            }

            // Optional details card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showOptionalDetails = !showOptionalDetails }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Optional details (add now or later)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkDark,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showOptionalDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = InkDark.copy(alpha = 0.5f),
                    )
                }

                AnimatedVisibility(visible = showOptionalDetails) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailField("Airline", "SQ", airlineCode, { airlineCode = it }, Modifier.weight(1f))
                            DetailField("Flight #", "123", flightNumber, { flightNumber = it }, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailField("Seat", "12A", seat, { seat = it }, Modifier.weight(1f))
                            DetailField("Gate", "B22", gate, { gate = it }, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            // Live route preview
            if (originAirport != null && destinationAirport != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = originAirport!!.iata,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InkDark,
                    )
                    Icon(Icons.Default.Flight, contentDescription = null, tint = InkDark.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                    Text(
                        text = if (useToday) "Today" else flightDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkDark.copy(alpha = 0.6f),
                    )
                    Text(
                        text = destinationAirport!!.iata,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InkDark,
                    )
                }
            }

            Spacer(Modifier.height(80.dp))
        }

        // Complete button
        Button(
            onClick = {
                val origin = originAirport ?: return@Button
                val dest = destinationAirport ?: return@Button
                isSaving = true
                viewModel.createFlight(
                    originIata = origin.iata,
                    destinationIata = dest.iata,
                    flightDateIso = flightDate.toString(),
                    airlineCode = airlineCode,
                    flightNumber = flightNumber,
                    seat = seat.ifEmpty { null },
                    gate = gate.ifEmpty { null },
                ) { success ->
                    isSaving = false
                    if (success) onDismiss()
                }
            },
            enabled = canSave && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepNavy,
                contentColor = Color.White,
                disabledContainerColor = DeepNavy.copy(alpha = 0.4f),
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            if (isSaving) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Complete", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    if (showOriginPicker) {
        AirportPickerSheet(
            title = "From",
            airports = viewModel.allAirports(),
            onSearch = { viewModel.searchAirports(it) },
            onSelect = {
                originAirport = it
                showOriginPicker = false
            },
            onDismiss = { showOriginPicker = false },
        )
    }
    if (showDestinationPicker) {
        AirportPickerSheet(
            title = "To · Destination",
            airports = viewModel.allAirports(),
            onSearch = { viewModel.searchAirports(it) },
            onSelect = {
                destinationAirport = it
                showDestinationPicker = false
            },
            onDismiss = { showDestinationPicker = false },
        )
    }
    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = flightDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        flightDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        useToday = flightDate == LocalDate.now()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
        color = InkDark.copy(alpha = 0.6f),
    )
}

@Composable
private fun QuickPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = if (selected) Color.White else InkDark,
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(if (selected) DeepNavy else Color.White, RoundedCornerShape(50))
            .border(1.dp, if (selected) DeepNavy else BorderColor, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun SearchPill(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(Color.White, RoundedCornerShape(50))
            .border(1.dp, BorderColor, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = InkDark.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
        Text("Search...", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkDark.copy(alpha = 0.6f))
    }
}

@Composable
private fun DetailField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = InkDark.copy(alpha = 0.5f))
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(fontSize = 14.sp, color = InkDark),
            cursorBrush = SolidColor(DeepNavy),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FieldBg, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    if (value.isEmpty()) {
                        Text(placeholder, fontSize = 14.sp, color = InkDark.copy(alpha = 0.35f))
                    }
                    inner()
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AirportPickerSheet(
    title: String,
    airports: List<Airport>,
    onSearch: (String) -> List<Airport>,
    onSelect: (Airport) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = if (query.isBlank()) airports else onSearch(query)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
            Spacer(Modifier.height(12.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                textStyle = TextStyle(fontSize = 16.sp, color = InkDark),
                cursorBrush = SolidColor(DeepNavy),
                decorationBox = { inner ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FieldBg, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = InkDark.copy(alpha = 0.5f))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            if (query.isEmpty()) Text("Search airports or cities", color = InkDark.copy(alpha = 0.4f))
                            inner()
                        }
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(400.dp)) {
                items(results, key = { it.iata }) { airport ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(airport) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = airport.iata,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = DeepNavy,
                            modifier = Modifier.width(52.dp),
                        )
                        Column {
                            Text(airport.city, color = InkDark)
                            Text(airport.name, fontSize = 12.sp, color = InkDark.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}
