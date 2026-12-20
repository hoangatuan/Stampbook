package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.outlined.AirplaneTicket
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stampbook.shared.StampbookSdk

private val Navy = Color(0xFF1F2A44)
private val Paper = Color(0xFFF5EFE4)
private val TabBarCream = Color(0xFFF9F5EC)
private val TabBarBorder = Color(0xFFEAE2D3)
private val Gold = Color(0xFFC9A227)
private val TabMuted = Color(0xFF8A8274)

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
    val inStampMode = pendingStampPlacement != null

    LaunchedEffect(needsOnboarding, passport) {
        if (needsOnboarding && passport != null) {
            showOnboarding = true
        }
    }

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
                containerColor = Paper,
                contentColor = Navy,
                snackbarHost = { SnackbarHost(snackbar) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Paper),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            // Stable 14dp clearance above tab bar — no FAB spacer jumps
                            .padding(bottom = if (inStampMode) 0.dp else 14.dp),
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

                    if (!inStampMode) {
                        CreamTabBar(
                            selectedTab = tab,
                            onSelectTab = { tab = it },
                            onAdd = { showAdd = true },
                        )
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

@Composable
private fun CreamTabBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TabBarCream)
            .border(width = 1.dp, color = TabBarBorder, shape = RoundedCornerShape(0))
            .navigationBarsPadding()
            .padding(top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        TabItem(
            title = "Passport",
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            selected = selectedTab == 0,
            onClick = { onSelectTab(0) },
            modifier = Modifier.weight(1f),
        )

        // Gold + centered in cream tab bar (lifted at most 6dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(3.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.12f))
                    .background(Gold, CircleShape)
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add boarding pass",
                    tint = Navy,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        TabItem(
            title = "Tickets",
            icon = Icons.AutoMirrored.Outlined.AirplaneTicket,
            selected = selectedTab == 1,
            onClick = { onSelectTab(1) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TabItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (selected) Navy else TabMuted,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            color = if (selected) Navy else TabMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
