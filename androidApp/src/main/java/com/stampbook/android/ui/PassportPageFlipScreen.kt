package com.stampbook.android.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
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
    confirmationRoute: String? = null,
    onStampPlaced: ((Int, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val pageCount = maxOf(1, stamps.maxOfOrNull { it.pageNumber } ?: 1)
    val totalPages = pageCount + 1 // Cover + visa pages
    var currentPage by remember { mutableIntStateOf(0) }
    var flipAngle by remember { mutableFloatStateOf(0f) }
    var isFlipping by remember { mutableStateOf(false) }

    val remainingAhead = maxOf(0, totalPages - 1 - currentPage)
    val visibleRightLayers = minOf(remainingAhead, 3)

    val coverSpineColor = remember(passport) {
        val code = passport?.nationalityCode
        if (!code.isNullOrBlank()) {
            val variant = variantFromString(passport.coverVariant)
            val palette = sdk.coverPaletteFor(code, variant)
            parseCoverHex(palette.primaryLeather)
        } else {
            Navy
        }
    }

    val animatedAngle by animateFloatAsState(
        targetValue = flipAngle,
        animationSpec = tween(durationMillis = 400),
        label = "flip-angle",
        finishedListener = {
            if (isFlipping) {
                when {
                    flipAngle < 0f && currentPage < pageCount -> currentPage++
                    flipAngle > 0f && currentPage > 0 -> currentPage--
                }
                flipAngle = 0f
                isFlipping = false
            }
        },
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
        // Cancel only during stamp placement (no Previous / Cover / Next chrome)
        if (isStampPlacementMode && onCancelStampPlacement != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onCancelStampPlacement) {
                    Text("Cancel", color = Color.Red, fontSize = 14.sp)
                }
            }
        }

        // Confirmation + stamp banners ABOVE the passport card (never cover VISAS / 01)
        if (isStampPlacementMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                confirmationRoute?.let { ConfirmationBanner(route = it) }
                stampCountryCode?.let { StampPlacementBanner(country = it) }
            }
        }

        // Passport card with physical book fore-edge layers
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(isStampPlacementMode, currentPage, pageCount) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (isFlipping) return@detectHorizontalDragGestures
                            when {
                                flipAngle < -30f && currentPage < pageCount -> {
                                    isFlipping = true
                                    flipAngle = -180f
                                }
                                flipAngle > 30f && currentPage > 0 &&
                                    !(isStampPlacementMode && currentPage <= 1) -> {
                                    isFlipping = true
                                    flipAngle = 180f
                                }
                                else -> flipAngle = 0f
                            }
                        },
                    ) { _, dragAmount ->
                        if (!isFlipping) {
                            flipAngle = (flipAngle + dragAmount * 0.3f).coerceIn(-90f, 90f)
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            SinglePageLayout(
                passport = passport,
                stamps = stamps,
                sdk = sdk,
                currentPage = currentPage,
                animatedAngle = animatedAngle,
                pendingStampId = pendingStampId,
                isStampPlacementMode = isStampPlacementMode,
                visibleRightLayers = visibleRightLayers,
                coverSpineColor = coverSpineColor,
                onStampPlaced = onStampPlaced,
            )
        }
    }
}

@Composable
private fun ConfirmationBanner(route: String) {
    Text(
        text = "Boarding pass added to Tickets · $route",
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(Color(0xFF2E8B57), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun StampPlacementBanner(country: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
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
    visibleRightLayers: Int,
    coverSpineColor: Color,
    onStampPlaced: ((Int, Double, Double) -> Unit)?,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Horizontal padding so +6pt fore-edge layers never clip the screen edge
        val pageWidth = minOf(maxWidth - 48.dp, 360.dp)
        val pageHeight = pageWidth * 1.4f
        val flipping = animatedAngle != 0f
        val destinationPage = when {
            animatedAngle < -45f -> currentPage + 1
            animatedAngle > 45f -> maxOf(0, currentPage - 1)
            else -> currentPage
        }

        val foreEdgeSpecs = listOf(
            ForeEdgeSpec(2.dp, 2.dp, Color(0xFFFAF7ED), Color(0xFFDDD5C4)),
            ForeEdgeSpec(4.dp, 4.dp, Color(0xFFF5EFE1), Color(0xFFD5CCB8)),
            ForeEdgeSpec(6.dp, 6.dp, Color(0xFFEDE5D4), Color(0xFFCFC5B0)),
        )

        Box(
            modifier = Modifier.size(pageWidth + 6.dp, pageHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            // Right fore-edge paper layers (behind active card)
            for (i in 0 until visibleRightLayers) {
                val spec = foreEdgeSpecs[i]
                Box(
                    modifier = Modifier
                        .offset(x = spec.offset)
                        .size(pageWidth, pageHeight - spec.inset * 2)
                        .clip(RoundedCornerShape(8.dp))
                        .background(spec.fill)
                        .border(0.5.dp, spec.border, RoundedCornerShape(8.dp)),
                )
            }

            // Left closed-cover spine when past Cover
            if (currentPage > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-3).dp)
                        .width(3.dp)
                        .height(pageHeight - 6.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(coverSpineColor.copy(alpha = 0.85f)),
                )
            }

            // Active passport card
            Box(modifier = Modifier.size(pageWidth, pageHeight)) {
                PageLayer(
                    page = if (flipping) destinationPage else currentPage,
                    passport = passport,
                    stamps = stamps,
                    sdk = sdk,
                    pendingStampId = pendingStampId,
                    isStampPlacementMode = isStampPlacementMode,
                    onStampPlaced = onStampPlaced,
                )

                if (flipping) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationY = animatedAngle
                                cameraDistance = 12f * density
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                alpha = if (kotlin.math.abs(animatedAngle) > 90f) 0f else 1f
                            },
                    ) {
                        PageLayer(
                            page = currentPage,
                            passport = passport,
                            stamps = stamps,
                            sdk = sdk,
                            pendingStampId = pendingStampId,
                            isStampPlacementMode = false,
                            onStampPlaced = null,
                        )
                    }
                }
            }
        }
    }
}

private data class ForeEdgeSpec(
    val offset: androidx.compose.ui.unit.Dp,
    val inset: androidx.compose.ui.unit.Dp,
    val fill: Color,
    val border: Color,
)

private fun parseCoverHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: 0xFF1F2A44
    return Color(0xFF000000 or value)
}

@Composable
private fun PageLayer(
    page: Int,
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pendingStampId: String?,
    isStampPlacementMode: Boolean,
    onStampPlaced: ((Int, Double, Double) -> Unit)?,
) {
    if (page == 0) {
        PassportCoverContent(passport = passport, sdk = sdk)
    } else {
        PassportPageContent(
            page = page,
            stamps = stamps.filter { it.pageNumber == page },
            sdk = sdk,
            pendingStampId = pendingStampId,
            isStampPlacementMode = isStampPlacementMode,
            onStampPlaced = { posX, posY ->
                onStampPlaced?.invoke(page, posX, posY)
            },
        )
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

    // Warm cream passport security paper (#FBF7EE)
    val passportPaperColor = Color(0xFFFBF7EE)
    val tanDotColor = Color(0x1FB4A078)  // Warm tan micro-dots
    val blueDotColor = Color(0x1A78969A) // Faint slate-blue micro-dots
    val textColor = Color(0xFF5A5346)
    val footerColor = Color(0xFF6A6254)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(passportPaperColor)
            .border(1.dp, Color(0xFFD9CFC0), RoundedCornerShape(8.dp))
            .drawBehind {
                // Authentic passport paper with scattered micro-dots (NO grid lines)
                val rng = Random(page * 31 + 7)
                val dotSpacing = 42f
                var dotIndex = 0
                var y = 20f
                while (y < size.height - 20f) {
                    var x = 20f
                    while (x < size.width - 20f) {
                        val offsetX = x + rng.nextFloat() * 16f - 8f
                        val offsetY = y + rng.nextFloat() * 16f - 8f
                        val dotColor = if (dotIndex % 3 == 0) blueDotColor else tanDotColor
                        val dotSize = 1.5f + rng.nextFloat()

                        drawCircle(
                            color = dotColor,
                            radius = dotSize,
                            center = Offset(offsetX, offsetY),
                        )
                        dotIndex++
                        x += dotSpacing
                    }
                    y += dotSpacing
                }

                // Subtle inner spine shadow along left edge
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Transparent),
                        startX = 0f,
                        endX = 12.dp.toPx(),
                    ),
                    size = Size(12.dp.toPx(), size.height),
                )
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
        // Page header: VISAS (left) and page number (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "VISAS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                letterSpacing = 2.sp,
                color = textColor,
            )
            Text(
                text = String.format("%02d", page),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                color = textColor,
            )
        }

        // Footer at bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 10.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = "STAMPBOOK · EDITION I",
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                letterSpacing = 1.5.sp,
                color = footerColor,
            )
        }

        // V3 Free-Place: Only render existing grid stamps, no empty placeholders
        if (gridStamps.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp).padding(top = 32.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(gridStamps.size) { index ->
                        IllustratedStampBadge(stamp = gridStamps[index], sdk = sdk)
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
