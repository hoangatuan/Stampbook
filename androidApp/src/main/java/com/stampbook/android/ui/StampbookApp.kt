package com.stampbook.android.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.outlined.AirplaneTicket
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stampbook.shared.StampbookSdk

private val Navy = Color(0xFF1F2A44)
private val Paper = Color(0xFFF6F0E4)
private val Gold = Color(0xFFC9A227)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StampbookApp(sdk: StampbookSdk) {
    val viewModel: StampbookViewModel = viewModel(factory = StampbookViewModel.factory(sdk))
    val passport by viewModel.passport.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val stamps by viewModel.stamps.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val needsOnboarding by viewModel.needsOnboarding.collectAsStateWithLifecycle()
    val pendingStampPlacement by viewModel.pendingStampPlacement.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    // Check if onboarding is needed
    LaunchedEffect(needsOnboarding, passport) {
        if (needsOnboarding && passport != null) {
            showOnboarding = true
        }
    }

    // Switch to Passport tab when stamp placement starts
    LaunchedEffect(pendingStampPlacement) {
        if (pendingStampPlacement != null) {
            tab = 0
        }
    }

    LaunchedEffect(message) {
        val text = message ?: return@LaunchedEffect
        snackbar.showSnackbar(text)
        viewModel.clearMessage()
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            secondary = Gold,
            background = Paper,
            surface = Color(0xFFFFFBF4),
        ),
    ) {
        if (showOnboarding) {
            OnboardingScreen(
                sdk = sdk,
                onComplete = {
                    showOnboarding = false
                    viewModel.completeOnboarding()
                },
            )
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbar) },
                floatingActionButton = {
                    // Hide FAB when in stamp placement mode
                    if (pendingStampPlacement == null) {
                        FloatingActionButton(
                            onClick = { showAdd = true },
                            containerColor = Gold,
                            contentColor = Navy,
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add boarding pass")
                        }
                    }
                },
                // Hide bottom Passport/Tickets bar completely during stamp placement
                bottomBar = {
                    if (pendingStampPlacement == null) {
                        NavigationBar(
                            containerColor = Color(0xFFF9F5EC),
                            contentColor = Navy,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = Color(0xFFEAE2D3),
                                shape = RoundedCornerShape(0),
                            ),
                        ) {
                            NavigationBarItem(
                                selected = tab == 0,
                                onClick = { tab = 0 },
                                icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null) },
                                label = { Text("Passport") },
                            )
                            NavigationBarItem(
                                selected = tab == 1,
                                onClick = { tab = 1 },
                                icon = { Icon(Icons.AutoMirrored.Outlined.AirplaneTicket, contentDescription = null) },
                                label = { Text("Tickets") },
                            )
                        }
                    }
                },
                contentWindowInsets = if (pendingStampPlacement != null) {
                    WindowInsets(0, 0, 0, 0)
                } else {
                    ScaffoldDefaults.contentWindowInsets
                },
            ) { padding ->
                val contentPadding = if (pendingStampPlacement != null) {
                    PaddingValues(0.dp)
                } else {
                    padding
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                ) {
                    if (tab == 0) {
                        PassportScreen(
                            passport = passport,
                            stamps = stamps,
                            sdk = sdk,
                            pendingStampPlacement = pendingStampPlacement,
                            onStampPlaced = { stampId, pageNumber, posX, posY ->
                                viewModel.placeStamp(stampId, pageNumber, posX, posY)
                            },
                            onCancelStampPlacement = { viewModel.cancelStampPlacement() },
                            onAddVisaPage = { onCreated -> viewModel.addVisaPage(onCreated) },
                        )
                    } else {
                        TicketBoxScreen(tickets = tickets, stamps = stamps, sdk = sdk)
                    }
                }
            }

            if (showAdd) {
                ModalBottomSheet(
                    onDismissRequest = { showAdd = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                ) {
                    CreateFlightScreen(
                        viewModel = viewModel,
                        onDismiss = { showAdd = false },
                    )
                }
            }
        }
    }
}
