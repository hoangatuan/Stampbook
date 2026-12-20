package com.stampbook.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.Airport
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF1E2845)
private val Gold = Color(0xFFC9A326)
private val Cream = Color(0xFFF5F0E6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateFlightScreen(
    viewModel: StampbookViewModel,
    onDismiss: () -> Unit,
) {
    var originAirport by remember { mutableStateOf<Airport?>(null) }
    var destinationAirport by remember { mutableStateOf<Airport?>(null) }
    var flightDate by remember { mutableStateOf(LocalDate.now()) }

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Flight") },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
            )
        },
        containerColor = Cream,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Route Section
            AirportButton(
                label = "From",
                airport = originAirport,
                onClick = { showOriginPicker = true },
            )
            AirportButton(
                label = "To",
                airport = destinationAirport,
                onClick = { showDestinationPicker = true },
            )

            // Date Section
            Column {
                Text(
                    "Date",
                    fontSize = 14.sp,
                    color = Navy.copy(alpha = 0.6f),
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                ) {
                    Text(
                        flightDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")),
                        color = Navy,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            // Optional Details Section
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { showOptionalDetails = !showOptionalDetails }
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Optional flight details", color = Navy)
                        Icon(
                            if (showOptionalDetails) Icons.Default.KeyboardArrowUp
                            else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Navy.copy(alpha = 0.6f),
                        )
                    }
                }

                AnimatedVisibility(visible = showOptionalDetails) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DetailField(label = "Airline", placeholder = "e.g. SQ", value = airlineCode) { airlineCode = it }
                        DetailField(label = "Flight #", placeholder = "e.g. 123", value = flightNumber) { flightNumber = it }
                        DetailField(label = "Seat", placeholder = "e.g. 12A", value = seat) { seat = it }
                        DetailField(label = "Gate", placeholder = "e.g. B22", value = gate) { gate = it }

                        // Quick sample button
                        TextButton(
                            onClick = {
                                val routes = listOf(
                                    Triple("SIN", "NRT", Pair("SQ", "12")),
                                    Triple("SFO", "NRT", Pair("JL", "1")),
                                    Triple("LHR", "SIN", Pair("SQ", "317")),
                                    Triple("SIN", "ZRH", Pair("LX", "179")),
                                    Triple("HND", "SIN", Pair("NH", "841")),
                                )
                                val route = routes.random()
                                originAirport = viewModel.airport(route.first)
                                destinationAirport = viewModel.airport(route.second)
                                airlineCode = route.third.first
                                flightNumber = route.third.second
                                seat = "12A"
                                gate = "B${(10..40).random()}"
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "✨ Quick sample flight",
                                color = Navy.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (canSave && !isSaving) {
                        isSaving = true
                        viewModel.createFlight(
                            originIata = originAirport!!.iata,
                            destinationIata = destinationAirport!!.iata,
                            flightDateIso = flightDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                            airlineCode = airlineCode,
                            flightNumber = flightNumber,
                            seat = seat.takeIf { it.isNotEmpty() },
                            gate = gate.takeIf { it.isNotEmpty() },
                        ) { success ->
                            isSaving = false
                            if (success) {
                                onDismiss()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = canSave && !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    disabledContainerColor = Gold.copy(alpha = 0.4f),
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        "Save & Stamp",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Navy,
                    )
                }
            }
        }
    }

    // Airport Pickers
    if (showOriginPicker) {
        AirportPickerSheet(
            title = "From",
            viewModel = viewModel,
            selection = originAirport,
            onSelect = {
                originAirport = it
                showOriginPicker = false
            },
            onDismiss = { showOriginPicker = false },
        )
    }

    if (showDestinationPicker) {
        AirportPickerSheet(
            title = "To",
            viewModel = viewModel,
            selection = destinationAirport,
            onSelect = {
                destinationAirport = it
                showDestinationPicker = false
            },
            onDismiss = { showDestinationPicker = false },
        )
    }

    // Date Picker
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = flightDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        flightDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun AirportButton(
    label: String,
    airport: Airport?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    label,
                    color = Navy.copy(alpha = 0.6f),
                    modifier = Modifier.width(50.dp),
                )
                if (airport != null) {
                    Text(
                        "${airport.iata} · ${airport.city}",
                        color = Navy,
                        fontWeight = FontWeight.Medium,
                    )
                } else {
                    Text(
                        "Select airport",
                        color = Navy.copy(alpha = 0.4f),
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Navy.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                color = Navy.copy(alpha = 0.6f),
                modifier = Modifier.width(70.dp),
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Navy, fontSize = 16.sp),
                cursorBrush = SolidColor(Navy),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) {
                            Text(placeholder, color = Navy.copy(alpha = 0.4f))
                        }
                        innerTextField()
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AirportPickerSheet(
    title: String,
    viewModel: StampbookViewModel,
    selection: Airport?,
    onSelect: (Airport) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val airports = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            viewModel.allAirports()
        } else {
            viewModel.searchAirports(searchQuery)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // Search bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F0F0))
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 16.sp),
                        cursorBrush = SolidColor(Navy),
                        decorationBox = { innerTextField ->
                            Box {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        "Search airports or cities",
                                        color = Color.Gray,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                }
            }

            // Airport list
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(airports) { airport ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(airport) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                airport.iata,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Navy,
                                modifier = Modifier.width(50.dp),
                            )
                            Column {
                                Text(airport.city, color = Navy)
                                Text(
                                    airport.name,
                                    fontSize = 12.sp,
                                    color = Navy.copy(alpha = 0.6f),
                                )
                            }
                        }
                        if (selection?.iata == airport.iata) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Navy,
                            )
                        }
                    }
                }
            }
        }
    }
}
