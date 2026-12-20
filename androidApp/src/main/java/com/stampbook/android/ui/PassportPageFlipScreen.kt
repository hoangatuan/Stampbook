package com.stampbook.android.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.NationalityEntry
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportCoverPalette
import com.stampbook.shared.model.PassportCoverVariant
import com.stampbook.shared.model.PassportStamp

private val Navy = Color(0xFF1F2A44)
private val PagePaper = Color(0xFFFAF6EC)
private val GuillocheGray = Color(0xFFE6E0D0)
private val PaperBg = Color(0xFFF6F0E4)

/**
 * V3 · 3D Hardcover Spine Flip passport with navigation outside canvas and stamp placement mode.
 */
@Composable
fun PassportPageFlipScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    isStampPlacementMode: Boolean = false,
    stampCountryCode: String? = null,
    pendingStampId: String? = null,
    targetPage: Int = 1,
    onStampPlaced: ((Int, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val pageCount = maxOf(1, stamps.maxOfOrNull { it.pageNumber } ?: 1)
    var currentPage by remember { mutableIntStateOf(0) }
    var flipAngle by remember { mutableFloatStateOf(0f) }
    var isFlipping by remember { mutableStateOf(false) }

    val animatedAngle by animateFloatAsState(
        targetValue = flipAngle,
        animationSpec = tween(durationMillis = 400),
        label = "flip-angle",
    )

    // Auto-flip to target page when placement mode becomes active
    LaunchedEffect(isStampPlacementMode) {
        if (isStampPlacementMode && currentPage == 0) {
            currentPage = maxOf(1, targetPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBg),
    ) {
        // Top Navigation Bar (outside canvas)
        TopNavigationBar(
            currentPage = currentPage,
            pageCount = pageCount,
            isStampPlacementMode = isStampPlacementMode,
            onPrevious = {
                // During placement mode, don't go back to cover (page 0)
                if (currentPage > 0 && !isFlipping && !(isStampPlacementMode && currentPage <= 1)) {
                    currentPage--
                }
            },
            onNext = {
                if (currentPage < pageCount && !isFlipping) {
                    currentPage++
                }
            },
            onCancelStamp = onCancelStampPlacement,
        )

        // Page Content (stampable canvas)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(isStampPlacementMode) {
                    if (!isStampPlacementMode) {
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
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints {
                val isSpread = maxWidth >= 600.dp

                if (isSpread) {
                    SpreadLayout(
                        passport = passport,
                        stamps = stamps,
                        sdk = sdk,
                        currentPage = currentPage,
                        animatedAngle = animatedAngle,
                        pendingStampId = pendingStampId,
                        isStampPlacementMode = isStampPlacementMode,
                        onStampPlaced = onStampPlaced,
                    )
                } else {
                    SinglePageLayout(
                        passport = passport,
                        stamps = stamps,
                        sdk = sdk,
                        currentPage = currentPage,
                        animatedAngle = animatedAngle,
                        pendingStampId = pendingStampId,
                        isStampPlacementMode = isStampPlacementMode,
                        onStampPlaced = onStampPlaced,
                    )
                }
            }

            // Stamp placement banner
            if (isStampPlacementMode && stampCountryCode != null) {
                StampPlacementBanner(
                    country = stampCountryCode,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }

        // Bottom Pager Bar (outside canvas)
        BottomPagerBar(
            currentPage = currentPage,
            pageCount = pageCount,
            isStampPlacementMode = isStampPlacementMode,
            onPageSelect = { page ->
                if (page != currentPage && !isFlipping && !isStampPlacementMode) {
                    currentPage = page
                }
            },
        )
    }
}

@Composable
private fun TopNavigationBar(
    currentPage: Int,
    pageCount: Int,
    isStampPlacementMode: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCancelStamp: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PaperBg)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Previous button: allow during placement mode if page > 1 (don't go back to cover)
        if (currentPage > 0 && (!isStampPlacementMode || currentPage > 1)) {
            TextButton(
                onClick = onPrevious,
                enabled = !(isStampPlacementMode && currentPage <= 1),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = Navy,
                    modifier = Modifier.size(20.dp),
                )
                Text("Previous", color = Navy, fontSize = 14.sp)
            }
        } else {
            Spacer(Modifier.width(100.dp))
        }

        Text(
            text = if (currentPage == 0) "Cover" else "Page $currentPage",
            fontWeight = FontWeight.SemiBold,
            color = Navy,
            fontSize = 16.sp,
        )

        // Show Next and Cancel together during placement mode
        Row {
            if (currentPage < pageCount) {
                TextButton(onClick = onNext) {
                    Text("Next", color = Navy, fontSize = 14.sp)
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Navy,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (isStampPlacementMode && onCancelStamp != null) {
                TextButton(onClick = onCancelStamp) {
                    Text("Cancel", color = Color.Red, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomPagerBar(
    currentPage: Int,
    pageCount: Int,
    isStampPlacementMode: Boolean,
    onPageSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PaperBg)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        (0..pageCount).forEach { page ->
            // During placement mode, only disable cover (page 0)
            val enabled = !(isStampPlacementMode && page == 0)
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (page == currentPage) Navy
                        else Color.Gray.copy(alpha = 0.3f)
                    )
                    .clickable(enabled = enabled) { onPageSelect(page) },
            )
        }
    }
}

@Composable
private fun StampPlacementBanner(country: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(16.dp)
            .background(Navy.copy(alpha = 0.9f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.TouchApp,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Tap anywhere on the page to stamp $country",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SinglePageLayout(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    currentPage: Int,
    animatedAngle: Float,
    pendingStampId: String?,
    isStampPlacementMode: Boolean,
    onStampPlaced: ((Int, Double, Double) -> Unit)?,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val pageWidth = minOf(maxWidth - 32.dp, 360.dp)
        val pageHeight = pageWidth * 1.4f

        Box(
            modifier = Modifier
                .size(pageWidth, pageHeight)
                .graphicsLayer {
                    rotationY = animatedAngle
                    cameraDistance = 12f * density
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                },
        ) {
            if (currentPage == 0) {
                PassportCoverContent(passport = passport, sdk = sdk)
            } else {
                PassportPageContent(
                    page = currentPage,
                    stamps = stamps.filter { it.pageNumber == currentPage },
                    sdk = sdk,
                    pendingStampId = pendingStampId,
                    isStampPlacementMode = isStampPlacementMode,
                    onStampPlaced = { posX, posY ->
                        onStampPlaced?.invoke(currentPage, posX, posY)
                    },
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
    animatedAngle: Float,
    pendingStampId: String?,
    isStampPlacementMode: Boolean,
    onStampPlaced: ((Int, Double, Double) -> Unit)?,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val spreadWidth = minOf(maxWidth - 48.dp, 800.dp)
        val pageWidth = (spreadWidth - 16.dp) / 2
        val pageHeight = pageWidth * 1.3f

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left page
            Box(modifier = Modifier.size(pageWidth, pageHeight)) {
                if (currentPage == 0) {
                    PassportCoverContent(passport = passport, sdk = sdk)
                } else {
                    PassportPageContent(
                        page = currentPage,
                        stamps = stamps.filter { it.pageNumber == currentPage },
                        sdk = sdk,
                        pendingStampId = pendingStampId,
                        isStampPlacementMode = isStampPlacementMode,
                        onStampPlaced = { posX, posY ->
                            onStampPlaced?.invoke(currentPage, posX, posY)
                        },
                    )
                }
            }

            // Spine
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(pageHeight)
                    .background(Color(0xFFD9CFC0))
                    .drawBehind {
                        drawLine(
                            color = Color(0xFFBFB5A5),
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                        )
                    },
            )

            // Right page
            Box(modifier = Modifier.size(pageWidth, pageHeight)) {
                PassportPageContent(
                    page = currentPage + 1,
                    stamps = stamps.filter { it.pageNumber == currentPage + 1 },
                    sdk = sdk,
                    pendingStampId = pendingStampId,
                    isStampPlacementMode = isStampPlacementMode,
                    onStampPlaced = { posX, posY ->
                        onStampPlaced?.invoke(currentPage + 1, posX, posY)
                    },
                )
            }
        }
    }
}

@Composable
private fun PassportCoverContent(
    passport: Passport?,
    sdk: StampbookSdk,
) {
    if (passport != null &&
        !passport.nationalityCode.isNullOrBlank()
    ) {
        val nationality = sdk.nationality(passport.nationalityCode!!)
        if (nationality != null) {
            val variant = variantFromString(passport.coverVariant)
            val palette = sdk.coverPaletteFor(passport.nationalityCode!!, variant)
            AuthenticPassportCover(
                nationality = nationality,
                palette = palette,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            FallbackCover(displayName = passport.displayName)
        }
    } else {
        FallbackCover(displayName = passport?.displayName ?: "Traveler")
    }
}

@Composable
private fun FallbackCover(displayName: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Navy),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PASSPORT",
                color = Color(0xFFC9A227),
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = displayName,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
            )
        }
    }
}

@Composable
private fun PassportPageContent(
    page: Int,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pendingStampId: String?,
    isStampPlacementMode: Boolean,
    onStampPlaced: (Double, Double) -> Unit,
) {
    val view = LocalView.current

    // Filter out the pending stamp (not yet placed)
    val visibleStamps = stamps.filter { it.id != pendingStampId }
    // Stamps with default position go in the grid
    val gridStamps = visibleStamps.filter { it.posX == 0.5 && it.posY == 0.5 }
    // Stamps with custom position go in the free-place layer
    val freePlacedStamps = visibleStamps.filter { it.posX != 0.5 || it.posY != 0.5 }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(PagePaper)
            .border(1.dp, Color(0xFFD9CFC0), RoundedCornerShape(8.dp))
            .drawBehind {
                // Guilloché pattern
                val step = 40f
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(
                        color = GuillocheGray,
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), size.height),
                        strokeWidth = 0.5f,
                    )
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(
                        color = GuillocheGray,
                        start = Offset(0f, y.toFloat()),
                        end = Offset(size.width, y.toFloat()),
                        strokeWidth = 0.5f,
                    )
                }
            }
            .pointerInput(isStampPlacementMode, page) {
                if (isStampPlacementMode && page > 0) {
                    detectTapGestures { offset ->
                        val margin = 0.1
                        val posX = (offset.x / size.width).toDouble().coerceIn(margin, 1.0 - margin)
                        val posY = (offset.y / size.height).toDouble().coerceIn(margin, 1.0 - margin)

                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        onStampPlaced(posX, posY)
                    }
                }
            },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Page $page",
                fontSize = 12.sp,
                color = Color.Gray,
            )

            Spacer(Modifier.height(8.dp))

            // 2x2 stamp grid: only stamps with default position (posX == 0.5 && posY == 0.5)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(4) { slot ->
                    val stamp = gridStamps.firstOrNull { it.slotIndex == slot }
                    if (stamp != null) {
                        IllustratedStampBadge(stamp = stamp, sdk = sdk)
                    } else {
                        EmptyStampSlot()
                    }
                }
            }
        }

        // Free-placed stamps: stamps with custom position (posX != 0.5 || posY != 0.5)
        freePlacedStamps.forEach { stamp ->
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(
                        BiasAlignment(
                            horizontalBias = (stamp.posX.toFloat() * 2 - 1),
                            verticalBias = (stamp.posY.toFloat() * 2 - 1),
                        )
                    ),
            ) {
                IllustratedStampBadge(stamp = stamp, sdk = sdk)
            }
        }
    }
}

@Composable
private fun EmptyStampSlot() {
    Box(
        modifier = Modifier
            .height(110.dp)
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFFD6C89A),
                shape = RoundedCornerShape(10.dp),
            ),
    )
}

private fun variantFromString(name: String?): PassportCoverVariant = when (name?.uppercase()) {
    "VIETNAM_NAVY" -> PassportCoverVariant.VIETNAM_NAVY
    "VIETNAM_GREEN" -> PassportCoverVariant.VIETNAM_GREEN
    "JAPAN_CRIMSON" -> PassportCoverVariant.JAPAN_CRIMSON
    "JAPAN_NAVY" -> PassportCoverVariant.JAPAN_NAVY
    else -> PassportCoverVariant.STANDARD
}

private data class BiasAlignment(
    val horizontalBias: Float,
    val verticalBias: Float,
) : Alignment {
    override fun align(
        size: androidx.compose.ui.unit.IntSize,
        space: androidx.compose.ui.unit.IntSize,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
    ): androidx.compose.ui.unit.IntOffset {
        val x = ((space.width - size.width) * ((horizontalBias + 1) / 2)).toInt()
        val y = ((space.height - size.height) * ((verticalBias + 1) / 2)).toInt()
        return androidx.compose.ui.unit.IntOffset(x, y)
    }
}
