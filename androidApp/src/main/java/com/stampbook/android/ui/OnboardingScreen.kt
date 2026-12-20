package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverVariant
import kotlinx.coroutines.launch

private val Navy = Color(0xFF1F2A44)
private val Gold = Color(0xFFC9A227)
private val Paper = Color(0xFFE7DCC4)

enum class OnboardingStep {
    NATIONALITY,
    NAME,
    PREVIEW,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    sdk: StampbookSdk,
    onComplete: () -> Unit,
) {
    var step by remember { mutableStateOf(OnboardingStep.NATIONALITY) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedNationality by remember { mutableStateOf<NationalityEntry?>(null) }
    var holderName by remember { mutableStateOf("") }
    var selectedVariant by remember { mutableStateOf(PassportCoverVariant.STANDARD) }
    val scope = rememberCoroutineScope()

    val filteredNationalities = remember(searchQuery) {
        sdk.searchNationalities(searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (step) {
                            OnboardingStep.NATIONALITY -> "Select Nationality"
                            OnboardingStep.NAME -> "Your Details"
                            OnboardingStep.PREVIEW -> "Preview"
                        },
                    )
                },
                navigationIcon = {
                    if (step != OnboardingStep.NATIONALITY) {
                        IconButton(onClick = {
                            step = when (step) {
                                OnboardingStep.NAME -> OnboardingStep.NATIONALITY
                                OnboardingStep.PREVIEW -> OnboardingStep.NAME
                                else -> step
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                ),
            )
        },
        containerColor = Paper,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (step) {
                OnboardingStep.NATIONALITY -> {
                    NationalityStep(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        nationalities = filteredNationalities,
                        selectedNationality = selectedNationality,
                        onNationalitySelected = { nationality ->
                            selectedNationality = nationality
                            selectedVariant = nationality.defaultVariant
                        },
                        onContinue = { step = OnboardingStep.NAME },
                    )
                }

                OnboardingStep.NAME -> {
                    NameStep(
                        holderName = holderName,
                        onHolderNameChange = { holderName = it },
                        nationality = selectedNationality,
                        selectedVariant = selectedVariant,
                        onVariantSelected = { selectedVariant = it },
                        onContinue = { step = OnboardingStep.PREVIEW },
                    )
                }

                OnboardingStep.PREVIEW -> {
                    PreviewStep(
                        nationality = selectedNationality!!,
                        variant = selectedVariant,
                        holderName = holderName,
                        onComplete = {
                            scope.launch {
                                sdk.updatePassportNationality(
                                    nationalityCode = selectedNationality!!.iso2,
                                    holderName = holderName.trim(),
                                    coverVariant = selectedVariant,
                                )
                                onComplete()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NationalityStep(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    nationalities: List<NationalityEntry>,
    selectedNationality: NationalityEntry?,
    onNationalitySelected: (NationalityEntry) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "Select Your Nationality",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Navy,
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Search countries...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(nationalities, key = { it.iso2 }) { nationality ->
                NationalityRow(
                    nationality = nationality,
                    isSelected = selectedNationality?.iso2 == nationality.iso2,
                    onClick = { onNationalitySelected(nationality) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onContinue,
            enabled = selectedNationality != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
        ) {
            Text("Continue", modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun NationalityRow(
    nationality: NationalityEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Gold.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Flag emoji
        Text(
            text = flagEmoji(nationality.iso2),
            fontSize = 24.sp,
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nationality.displayName,
                fontWeight = FontWeight.Medium,
                color = Navy,
            )
            nationality.nativeName?.let { native ->
                Text(
                    text = native,
                    fontSize = 12.sp,
                    color = Navy.copy(alpha = 0.6f),
                )
            }
        }

        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = Gold,
            )
        }
    }
}

@Composable
private fun NameStep(
    holderName: String,
    onHolderNameChange: (String) -> Unit,
    nationality: NationalityEntry?,
    selectedVariant: PassportCoverVariant,
    onVariantSelected: (PassportCoverVariant) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Enter Your Name",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Navy,
        )

        Text(
            text = "As shown on your passport",
            color = Navy.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = holderName,
            onValueChange = onHolderNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        // Variant selection for countries with multiple variants (e.g., Vietnam)
        nationality?.let { nat ->
            if (nat.variants.size > 1) {
                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Passport Cover Style",
                    fontWeight = FontWeight.SemiBold,
                    color = Navy,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(12.dp))

                nat.variants.forEach { variantEntry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onVariantSelected(variantEntry.variant) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(variantEntry.palette.primaryLeather))
                                .then(
                                    if (selectedVariant == variantEntry.variant) {
                                        Modifier.border(2.dp, Gold, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                ),
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = variantLabel(variantEntry.variant),
                            color = Navy,
                            modifier = Modifier.weight(1f),
                        )

                        if (selectedVariant == variantEntry.variant) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Gold,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onContinue,
            enabled = holderName.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
        ) {
            Text("Preview Passport", modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun PreviewStep(
    nationality: NationalityEntry,
    variant: PassportCoverVariant,
    holderName: String,
    onComplete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Your Passport",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Navy,
        )

        Spacer(Modifier.height(24.dp))

        AuthenticPassportCover(
            nationality = nationality,
            variant = variant,
            holderName = holderName,
            modifier = Modifier
                .width(240.dp)
                .height(340.dp),
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold),
        ) {
            Text(
                "Open My Passport",
                color = Navy,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}

private fun flagEmoji(iso2: String): String {
    val base = 0x1F1E6 - 'A'.code
    return iso2.uppercase().map { char ->
        String(Character.toChars(base + char.code))
    }.joinToString("")
}

private fun variantLabel(variant: PassportCoverVariant): String = when (variant) {
    PassportCoverVariant.STANDARD -> "Standard"
    PassportCoverVariant.VIETNAM_NAVY -> "New Deep Navy"
    PassportCoverVariant.VIETNAM_GREEN -> "Classic Dark Green"
    PassportCoverVariant.JAPAN_CRIMSON -> "10-Year Crimson"
    PassportCoverVariant.JAPAN_NAVY -> "5-Year Navy"
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}
