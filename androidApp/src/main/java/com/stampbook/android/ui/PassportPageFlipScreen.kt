package com.stampbook.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportCoverVariant
import com.stampbook.shared.model.PassportStamp

private val Navy = Color(0xFF1F2A44)
private val PagePaper = Color(0xFFFAF6EC)
private val GuillocheGray = Color(0xFFE6E0D0)

/**
 * V1 · 3D Hardcover Spine Flip passport page navigation with graphicsLayer rotationY.
 */
@Composable
fun PassportPageFlipScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    modifier: Modifier = Modifier,
) {
    val pageCount = maxOf(1, stamps.maxOfOrNull { it.pageNumber } ?: 1)
    var currentPage by remember { mutableIntStateOf(0) } // 0 = cover
    var flipAngle by remember { mutableStateOf(0f) }
    var isFlipping by remember { mutableStateOf(false) }

    val animatedAngle by animateFloatAsState(
        targetValue = flipAngle,
        animationSpec = tween(durationMillis = 400),
        label = "flip-angle",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F0E4))
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (flipAngle < -30f && currentPage < pageCount) {
                            currentPage++
                        } else if (flipAngle > 30f && currentPage > 0) {
                            currentPage--
                        }
                        flipAngle = 0f
                    },
                ) { _, dragAmount ->
                    if (!isFlipping) {
                        flipAngle = (flipAngle + dragAmount * 0.3f).coerceIn(-90f, 90f)
                    }
                }
            },
    ) {
        val isSpread = maxWidth >= 600.dp

        if (isSpread) {
            SpreadLayout(
                passport = passport,
                stamps = stamps,
                sdk = sdk,
                currentPage = currentPage,
                pageCount = pageCount,
                onPrevPage = { if (currentPage > 0) currentPage-- },
                onNextPage = { if (currentPage < pageCount) currentPage++ },
            )
        } else {
            SinglePageLayout(
                passport = passport,
                stamps = stamps,
                sdk = sdk,
                currentPage = currentPage,
                pageCount = pageCount,
                flipAngle = animatedAngle,
                onPrevPage = { if (currentPage > 0) currentPage-- },
                onNextPage = { if (currentPage < pageCount) currentPage++ },
            )
        }
    }
}

@Composable
private fun SinglePageLayout(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    currentPage: Int,
    pageCount: Int,
    flipAngle: Float,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Page content with 3D rotation
        Box(
            modifier = Modifier
                .width(320.dp)
                .height(450.dp)
                .graphicsLayer {
                    rotationY = flipAngle
                    cameraDistance = 12f * density
                },
        ) {
            if (currentPage == 0) {
                PassportCoverContent(passport, sdk)
            } else {
                PassportPageContent(
                    pageNumber = currentPage,
                    stamps = stamps.filter { it.pageNumber == currentPage },
                    sdk = sdk,
                )
            }
        }

        // Navigation controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (currentPage > 0) {
                IconButton(onClick = onPrevPage) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        tint = Navy.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }

            if (currentPage < pageCount) {
                IconButton(onClick = onNextPage) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next",
                        tint = Navy.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
        }

        // Page indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (page in 0..pageCount) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (page == currentPage) Navy else Color.Gray.copy(alpha = 0.3f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun SpreadLayout(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    currentPage: Int,
    pageCount: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Left page
            Box(modifier = Modifier.weight(1f)) {
                if (currentPage == 0) {
                    PassportCoverContent(passport, sdk)
                } else {
                    PassportPageContent(
                        pageNumber = currentPage,
                        stamps = stamps.filter { it.pageNumber == currentPage },
                        sdk = sdk,
                    )
                }
            }

            // Center spine
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(400.dp)
                    .background(Color(0xFFD7CDB8)),
            )

            // Right page
            Box(modifier = Modifier.weight(1f)) {
                val rightPage = currentPage + 1
                if (rightPage <= pageCount) {
                    PassportPageContent(
                        pageNumber = rightPage,
                        stamps = stamps.filter { it.pageNumber == rightPage },
                        sdk = sdk,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PagePaper, RoundedCornerShape(8.dp)),
                    )
                }
            }
        }

        // Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (currentPage > 0) {
                IconButton(
                    onClick = onPrevPage,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        tint = Navy,
                        modifier = Modifier.size(48.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(56.dp))
            }

            if (currentPage + 1 < pageCount) {
                IconButton(
                    onClick = onNextPage,
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next",
                        tint = Navy,
                        modifier = Modifier.size(48.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(56.dp))
            }
        }
    }
}

@Composable
private fun PassportCoverContent(
    passport: Passport?,
    sdk: StampbookSdk,
) {
    val nationalityCode = passport?.nationalityCode
    val nationality: NationalityEntry? = nationalityCode?.let { sdk.nationality(it) }
    val variant = passport?.coverVariant?.let {
        runCatching { PassportCoverVariant.valueOf(it) }.getOrNull()
    } ?: PassportCoverVariant.STANDARD

    if (nationality != null) {
        AuthenticPassportCover(
            nationality = nationality,
            variant = variant,
            holderName = passport.holderName ?: passport.displayName,
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        // Fallback cover
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "PASSPORT",
                    color = Color(0xFFC9A227),
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = passport?.displayName ?: "Traveler",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun PassportPageContent(
    pageNumber: Int,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PagePaper, RoundedCornerShape(8.dp))
            .border(1.dp, GuillocheGray, RoundedCornerShape(8.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            Text(
                text = "Page $pageNumber",
                color = Navy.copy(alpha = 0.55f),
                fontSize = 12.sp,
            )

            Spacer(Modifier.height(8.dp))

            // 2x2 stamp grid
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
                                    IllustratedStampBadge(
                                        stamp = stamp,
                                        sdk = sdk,
                                    )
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
}

@Composable
private fun EmptySlot() {
    Box(
        modifier = Modifier
            .size(92.dp)
            .border(
                width = 1.dp,
                color = Color(0xFFD7C49A),
                shape = RoundedCornerShape(10.dp),
            ),
    )
}
