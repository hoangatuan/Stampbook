package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp

private val CoverNavy = Color(0xFF1F2A44)

@Composable
fun PassportScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pendingStampPlacement: PendingStampPlacement? = null,
    onStampPlaced: ((String, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
) {
    val countries = stamps.map { it.countryCode }.toSet().size
    val airports = stamps.map { it.airportIata }.toSet().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7DCC4))
            .padding(16.dp),
    ) {
        Text(
            text = passport?.holderName ?: passport?.displayName ?: "Stampbook",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = CoverNavy,
        )
        Text(
            text = "$countries countries · $airports airports · ${stamps.size} stamps",
            color = CoverNavy.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(12.dp))

        // V3 · 3D Hardcover Spine Flip page navigation with free-place stamps
        PassportPageFlipScreen(
            passport = passport,
            stamps = stamps,
            sdk = sdk,
            modifier = Modifier.fillMaxSize(),
            isStampPlacementMode = pendingStampPlacement != null,
            stampCountryCode = pendingStampPlacement?.countryCode,
            pendingStampId = pendingStampPlacement?.stampId,
            targetPage = pendingStampPlacement?.pageNumber ?: 1,
            confirmationRoute = pendingStampPlacement?.let {
                "${it.originIata} → ${it.destinationIata}"
            },
            onStampPlaced = { pageNumber, posX, posY ->
                pendingStampPlacement?.let { pending ->
                    onStampPlaced?.invoke(pending.stampId, posX, posY)
                }
            },
            onCancelStampPlacement = onCancelStampPlacement,
        )
    }
}
