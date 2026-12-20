package com.stampbook.android.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.PassportCoverPalette
import com.stampbook.shared.model.PassportCoverVariant
import kotlinx.coroutines.launch

private val Navy = Color(0xFF1F2A44)
private val Paper = Color(0xFFF5F2EA)
private val Gold = Color(0xFFC9A227)

/**
 * V3 · Visual Passport Tile Grid — Nationality-first 2-step onboarding flow.
 */
@Composable
fun OnboardingScreen(
    sdk: StampbookSdk,
    onComplete: () -> Unit,
) {
    var step by remember { mutableStateOf(OnboardingStep.SelectNationality) }
    var selectedNationality by remember { mutableStateOf<NationalityEntry?>(null) }
    var selectedVariant by remember { mutableStateOf(PassportCoverVariant.STANDARD) }
    var holderName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper),
    ) {
        AnimatedContent(targetState = step, label = "onboarding-step") { currentStep ->
            when (currentStep) {
                OnboardingStep.SelectNationality -> NationalitySelectionStep(
                    sdk = sdk,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectNationality = { nationality ->
                        selectedNationality = nationality
                        selectedVariant = nationality.defaultVariant
                        step = OnboardingStep.PassportReveal
                    },
                )
                OnboardingStep.PassportReveal -> PassportRevealStep(
                    sdk = sdk,
                    nationality = selectedNationality!!,
                    selectedVariant = selectedVariant,
                    holderName = holderName,
                    onVariantChange = { selectedVariant = it },
                    onHolderNameChange = { holderName = it },
                    onBack = { step = OnboardingStep.SelectNationality },
                    onComplete = {
                        scope.launch {
                            sdk.updatePassportNationality(
                                nationalityCode = selectedNationality!!.iso2,
                                holderName = holderName.trim().ifEmpty { "TRAVELER" },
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

private enum class OnboardingStep {
    SelectNationality,
    PassportReveal,
}

// MARK: - Step 1: Nationality Selection

@Composable
private fun NationalitySelectionStep(
    sdk: StampbookSdk,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectNationality: (NationalityEntry) -> Unit,
) {
    val allNationalities = remember { sdk.allNationalities() }
    val filteredNationalities = remember(searchQuery) {
        if (searchQuery.isEmpty()) allNationalities
        else {
            val query = searchQuery.lowercase()
            allNationalities.filter {
                it.iso2.lowercase().contains(query) ||
                it.iso3.lowercase().contains(query) ||
                it.displayName.lowercase().contains(query) ||
                (it.nativeName?.lowercase()?.contains(query) == true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Choose your nationality",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Navy,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Your passport cover will match your country",
                fontSize = 14.sp,
                color = Navy.copy(alpha = 0.6f),
            )
        }

        // Search bar
        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        )

        // Grid of passport tiles
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filteredNationalities, key = { it.iso2 }) { nationality ->
                val palette = sdk.coverPaletteFor(nationality.iso2, null)
                PassportTile(
                    nationality = nationality,
                    palette = palette,
                    onClick = { onSelectNationality(nationality) },
                )
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(10.dp))
            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isEmpty()) {
                            Text("Search country or code", color = Color.Gray)
                        }
                        innerTextField()
                    }
                },
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun PassportTile(
    nationality: NationalityEntry,
    palette: PassportCoverPalette,
    onClick: () -> Unit,
) {
    val leatherColor = parseHexColor(palette.primaryLeather)
    val goldColor = parseHexColor(palette.goldFoilInk)

    Column(
        modifier = Modifier
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mini passport cover
        Box(
            modifier = Modifier
                .size(80.dp, 110.dp)
                .shadow(2.dp, RoundedCornerShape(6.dp))
                .clip(RoundedCornerShape(6.dp))
                .background(leatherColor),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(1.dp, goldColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Create,
                        contentDescription = null,
                        tint = goldColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "PASSPORT",
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Bold,
                    color = goldColor,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Flag and country name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = flagEmoji(nationality.iso2),
                fontSize = 18.sp,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = nationality.displayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Navy,
                maxLines = 1,
            )
        }
    }
}

// MARK: - Step 2: Passport Reveal

@Composable
private fun PassportRevealStep(
    sdk: StampbookSdk,
    nationality: NationalityEntry,
    selectedVariant: PassportCoverVariant,
    holderName: String,
    onVariantChange: (PassportCoverVariant) -> Unit,
    onHolderNameChange: (String) -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Navy)
            }
            Text(
                text = "Change country",
                fontSize = 14.sp,
                color = Navy,
            )
        }

        Spacer(Modifier.height(16.dp))

        // Header
        Text(
            text = "Your ${nationality.displayName} Passport",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = Navy,
        )

        Spacer(Modifier.height(24.dp))

        // Passport preview
        val palette = sdk.coverPaletteFor(nationality.iso2, selectedVariant)
        AuthenticPassportCover(
            nationality = nationality,
            palette = palette,
            modifier = Modifier.size(220.dp, 310.dp),
        )

        Spacer(Modifier.height(24.dp))

        // Edition toggle (if multiple variants)
        if (nationality.variants.size > 1) {
            Text(
                text = "Edition",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Navy.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                nationality.variants.forEach { variantEntry ->
                    EditionPill(
                        label = variantLabel(variantEntry.variant),
                        color = parseHexColor(variantEntry.palette.primaryLeather),
                        isSelected = selectedVariant == variantEntry.variant,
                        onClick = { onVariantChange(variantEntry.variant) },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Holder name input
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = "Holder Name (for Bio-Data Page)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Navy.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(8.dp))
            BasicTextField(
                value = holderName,
                onValueChange = { onHolderNameChange(it.uppercase()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Box {
                        if (holderName.isEmpty()) {
                            Text("Enter your name", color = Color.Gray)
                        }
                        innerTextField()
                    }
                },
            )
        }

        Spacer(Modifier.height(16.dp))

        // MRZ Preview
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = "MRZ Preview",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Navy.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(6.dp))
            val mrzPreview = sdk.generateMrzPreview(
                nationality.iso2,
                holderName.ifEmpty { "TRAVELER" },
            )
            Text(
                text = mrzPreview,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Navy,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(10.dp),
            )
        }

        Spacer(Modifier.height(32.dp))

        // Sign & Issue CTA
        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Default.Create, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign & Issue", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EditionPill(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f))
            .then(if (isSelected) Modifier.border(2.dp, color, RoundedCornerShape(20.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Navy,
        )
    }
}

// MARK: - Helpers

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
