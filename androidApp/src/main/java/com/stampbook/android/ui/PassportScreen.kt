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
    onStampPlaced: ((String, Int, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
    onAddVisaPage: (((Int) -> Unit) -> Unit)? = null,
) {
    val countries = stamps.map { it.countryCode }.toSet().size
    val airports = stamps.map { it.airportIata }.toSet().size
    val inPlacement = pendingStampPlacement != null
    val pageCount = maxOf(
        passport?.visaPageCount ?: 1,
        stamps.maxOfOrNull { it.pageNumber } ?: 1,
        1,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7DCC4))
            .padding(if (inPlacement) 0.dp else 16.dp),
    ) {
        if (!inPlacement) {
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
        }

        PassportPageFlipScreen(
            passport = passport,
            stamps = stamps,
            sdk = sdk,
            pageCount = pageCount,
            modifier = Modifier.fillMaxSize(),
            isStampPlacementMode = inPlacement,
            stampCountryCode = pendingStampPlacement?.countryCode,
            pendingStampId = pendingStampPlacement?.stampId,
            targetPage = pendingStampPlacement?.pageNumber ?: 1,
            confirmationRoute = pendingStampPlacement?.let {
                "${it.originIata} → ${it.destinationIata}"
            },
            onStampPlaced = { pageNumber, posX, posY ->
                pendingStampPlacement?.let { pending ->
                    onStampPlaced?.invoke(pending.stampId, pageNumber, posX, posY)
                }
            },
            onCancelStampPlacement = onCancelStampPlacement,
            onAddVisaPage = onAddVisaPage,
        )
    }
}
