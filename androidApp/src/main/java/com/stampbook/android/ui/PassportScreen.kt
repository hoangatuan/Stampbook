package com.stampbook.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp

private val Ink = Color(0xFF8C2F2F)
private val PagePaper = Color(0xFFF3E6C8)
private val CoverNavy = Color(0xFF1F2A44)

@Composable
fun PassportScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
) {
    val pageCount = maxOf(1, stamps.maxOfOrNull { it.pageNumber } ?: 1)
    val countries = stamps.map { it.countryCode }.toSet().size
    val airports = stamps.map { it.airportIata }.toSet().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7DCC4))
            .padding(16.dp),
    ) {
        Text(
            text = passport?.displayName ?: "Stampbook",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = CoverNavy,
        )
        Text(
            text = "$countries countries · $airports airports · ${stamps.size} stamps",
            color = CoverNavy.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Foldables and tablets get a two-page spread; phones swipe one page at a time.
            val spread = maxWidth >= 600.dp
            if (spread) {
                val spreads = ((pageCount + 1) / 2)
                val pagerState = rememberPagerState(pageCount = { spreads.coerceAtLeast(1) })
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { spreadIndex ->
                    val leftPage = spreadIndex * 2 + 1
                    val rightPage = leftPage + 1
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PassportPage(
                            pageNumber = leftPage,
                            stamps = stamps.filter { it.pageNumber == leftPage },
                            modifier = Modifier.weight(1f),
                        )
                        if (rightPage <= pageCount) {
                            PassportPage(
                                pageNumber = rightPage,
                                stamps = stamps.filter { it.pageNumber == rightPage },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            CoverPage(passport = passport, modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                val pagerState = rememberPagerState(pageCount = { pageCount + 1 })
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
                    if (index == 0) {
                        CoverPage(passport = passport, modifier = Modifier.fillMaxSize())
                    } else {
                        PassportPage(
                            pageNumber = index,
                            stamps = stamps.filter { it.pageNumber == index },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverPage(passport: Passport?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(CoverNavy, RoundedCornerShape(12.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("PASSPORT", color = Color(0xFFC9A227), letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                text = passport?.displayName ?: "Traveler",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = passport?.homeAirportIata ?: "SIN",
                color = Color.White.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun PassportPage(
    pageNumber: Int,
    stamps: List<PassportStamp>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(PagePaper, RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFD7C49A), RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        Text(
            text = "Page $pageNumber",
            color = CoverNavy.copy(alpha = 0.55f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (col in 0 until 2) {
                        val slot = row * 2 + col
                        val stamp = stamps.firstOrNull { it.slotIndex == slot }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (stamp != null) {
                                StampBadge(stamp)
                            } else {
                                EmptySlot()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StampBadge(stamp: PassportStamp) {
    Column(
        modifier = Modifier
            .rotate(stamp.rotationDeg.toFloat())
            .border(2.dp, Ink, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stamp.stampType.name, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(stamp.countryName.uppercase(), color = Ink, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("${stamp.cityName} · ${stamp.airportIata}", color = Ink, fontSize = 12.sp)
        Text(stamp.stampDateIso, color = Ink, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
    }
}

@Composable
private fun EmptySlot() {
    Box(
        modifier = Modifier
            .size(92.dp)
            .border(1.dp, Color(0xFFD7C49A), RoundedCornerShape(10.dp)),
    )
}
