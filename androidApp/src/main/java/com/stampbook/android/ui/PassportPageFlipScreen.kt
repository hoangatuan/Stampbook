package com.stampbook.android.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.random.Random
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportCoverVariant
import com.stampbook.shared.model.PassportStamp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Navy = Color(0xFF1F2A44)
private val PaperBg = Color(0xFFF6F0E4)
private val Gold = Color(0xFFC9A227)
private val MutedText = Color(0xFF5A5346)

/**
 * V3 · 3D Hardcover Spine Flip passport with focused stamp placement mode.
 */
@Composable
fun PassportPageFlipScreen(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pageCount: Int = maxOf(1, stamps.maxOfOrNull { it.pageNumber } ?: 1),
    isStampPlacementMode: Boolean = false,
    stampCountryCode: String? = null,
    pendingStampId: String? = null,
    targetPage: Int = 1,
    confirmationRoute: String? = null,
    onStampPlaced: ((Int, Double, Double) -> Unit)? = null,
    onCancelStampPlacement: (() -> Unit)? = null,
    onAddVisaPage: (((Int) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val totalPages = pageCount + 1 // Cover + visa pages
    var currentPage by remember { mutableIntStateOf(0) }
    val flipAngle = remember { Animatable(0f) }
    var isFlipping by remember { mutableStateOf(false) }
    /** +1 forward, -1 backward */
    var flipDirection by remember { mutableIntStateOf(0) }
    var awaitingTap by remember { mutableStateOf(true) }
    var showLanding by remember { mutableStateOf(false) }
    var landingScale by remember { mutableFloatStateOf(1.25f) }
    var landingX by remember { mutableFloatStateOf(0f) }
    var landingY by remember { mutableFloatStateOf(0f) }
    var pendingPlace by remember { mutableStateOf<Triple<Int, Double, Double>?>(null) }
    val scope = rememberCoroutineScope()

    val remainingAhead = maxOf(0, totalPages - 1 - currentPage)
    val visibleRightLayers = minOf(remainingAhead, 3)

    val stampsOnCurrent = stamps.count {
        it.pageNumber == currentPage && it.id != pendingStampId
    }
    val canAddNewPage = currentPage == pageCount && stampsOnCurrent >= 1 && currentPage > 0
    val pendingStamp = stamps.firstOrNull { it.id == pendingStampId }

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

    val animatedLandingScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = landingScale,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 400f),
        label = "landing-scale",
    )

    LaunchedEffect(isStampPlacementMode) {
        if (isStampPlacementMode) {
            if (currentPage == 0) {
                currentPage = maxOf(1, minOf(targetPage, pageCount))
            }
            awaitingTap = true
            showLanding = false
            pendingPlace = null
        }
    }

    fun flipForward() {
        if (isFlipping || currentPage >= pageCount) return
        scope.launch {
            flipDirection = 1
            isFlipping = true
            flipAngle.snapTo(0f)
            flipAngle.animateTo(-90f, tween(400))
            currentPage += 1
            flipAngle.snapTo(0f)
            isFlipping = false
            flipDirection = 0
        }
    }

    fun flipBackward() {
        if (isFlipping || currentPage <= 0) return
        if (isStampPlacementMode && currentPage <= 1) return
        scope.launch {
            flipDirection = -1
            isFlipping = true
            // Exact inverse: previous page starts at -90° and sweeps to 0°
            flipAngle.snapTo(-90f)
            flipAngle.animateTo(0f, tween(400))
            currentPage -= 1
            flipAngle.snapTo(0f)
            isFlipping = false
            flipDirection = 0
        }
    }

    fun flipToPage(page: Int) {
        val target = maxOf(0, page)
        if (target == currentPage) return
        when {
            target == currentPage + 1 -> {
                // Don't rely on pageCount (passport flow may lag one frame after addVisaPage)
                scope.launch {
                    flipDirection = 1
                    isFlipping = true
                    flipAngle.snapTo(0f)
                    flipAngle.animateTo(-90f, tween(400))
                    currentPage = target
                    flipAngle.snapTo(0f)
                    isFlipping = false
                    flipDirection = 0
                }
            }
            target == currentPage - 1 -> flipBackward()
            else -> currentPage = target
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBg),
    ) {
        if (isStampPlacementMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Stamp your passport",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF1A1D24),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Cancel",
                    color = Color.Red,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {
                        awaitingTap = true
                        showLanding = false
                        onCancelStampPlacement?.invoke()
                    },
                )
            }

            confirmationRoute?.let { route ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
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
                Spacer(Modifier.height(10.dp))
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(isStampPlacementMode, currentPage, pageCount, isFlipping) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragEnd = {
                            if (isFlipping) return@detectHorizontalDragGestures
                            when {
                                totalDrag < -40f -> flipForward()
                                totalDrag > 40f -> flipBackward()
                            }
                            totalDrag = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            SinglePageLayout(
                passport = passport,
                stamps = stamps,
                sdk = sdk,
                currentPage = currentPage,
                animatedAngle = flipAngle.value,
                flipDirection = flipDirection,
                isFlipping = isFlipping,
                pendingStampId = pendingStampId,
                pendingStamp = pendingStamp,
                isStampPlacementMode = isStampPlacementMode,
                stampCountryCode = stampCountryCode,
                awaitingTap = awaitingTap,
                showLanding = showLanding,
                landingScale = animatedLandingScale,
                landingX = landingX,
                landingY = landingY,
                visibleRightLayers = visibleRightLayers,
                coverSpineColor = coverSpineColor,
                onStampTap = { page, xPx, yPx, pageW, pageH ->
                    if (!awaitingTap || page != currentPage || page <= 0) return@SinglePageLayout
                    val margin = 0.1
                    val posX = (xPx / pageW).toDouble().coerceIn(margin, 1.0 - margin)
                    val posY = (yPx / pageH).toDouble().coerceIn(margin, 1.0 - margin)
                    awaitingTap = false
                    landingX = xPx
                    landingY = yPx
                    landingScale = 1.25f
                    showLanding = true
                    landingScale = 1.0f
                    pendingPlace = Triple(page, posX, posY)
                },
            )
        }

        if (isStampPlacementMode) {
            val city = pendingStamp?.cityName ?: stampCountryCode ?: "here"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Tap anywhere on the page to stamp $city",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MutedText,
                )
                if (canAddNewPage) {
                    NewPagePill {
                        onAddVisaPage?.invoke { page -> flipToPage(page) }
                    }
                }
            }
        } else if (canAddNewPage) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                NewPagePill {
                    onAddVisaPage?.invoke { page -> flipToPage(page) }
                }
            }
        }
    }

    // After landing spring, persist placement and exit mode
    LaunchedEffect(pendingPlace) {
        val place = pendingPlace ?: return@LaunchedEffect
        delay(350)
        onStampPlaced?.invoke(place.first, place.second, place.third)
        showLanding = false
        pendingPlace = null
    }
}

@Composable
private fun NewPagePill(onClick: () -> Unit) {
    Text(
        text = "+ New page",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF162646),
        modifier = Modifier
            .border(1.5.dp, Gold, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun SinglePageLayout(
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    currentPage: Int,
    animatedAngle: Float,
    flipDirection: Int,
    isFlipping: Boolean,
    pendingStampId: String?,
    pendingStamp: PassportStamp?,
    isStampPlacementMode: Boolean,
    stampCountryCode: String?,
    awaitingTap: Boolean,
    showLanding: Boolean,
    landingScale: Float,
    landingX: Float,
    landingY: Float,
    visibleRightLayers: Int,
    coverSpineColor: Color,
    onStampTap: (page: Int, xPx: Float, yPx: Float, pageW: Float, pageH: Float) -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // 24dp each side so +12dp fore-edge never clips
        val pageWidth = minOf(maxWidth - 48.dp, 360.dp)
        val pageHeight = pageWidth * 1.4f
        val destinationPage = (currentPage + flipDirection).coerceIn(0, Int.MAX_VALUE)

        val foreEdgeSpecs = listOf(
            ForeEdgeSpec(4.dp, 3.dp, Color(0xFFF4EDE0), Color(0xFFC4BAA6)),
            ForeEdgeSpec(8.dp, 6.dp, Color(0xFFEAE0CE), Color(0xFFB8AE98)),
            ForeEdgeSpec(12.dp, 9.dp, Color(0xFFE0D4BE), Color(0xFFABA08A)),
        )

        Box(
            modifier = Modifier.size(pageWidth + 12.dp, pageHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            for (i in 0 until visibleRightLayers) {
                val spec = foreEdgeSpecs[i]
                Box(
                    modifier = Modifier
                        .offset(x = spec.offset)
                        .size(pageWidth, pageHeight - spec.inset * 2)
                        .clip(RoundedCornerShape(8.dp))
                        .background(spec.fill)
                        .border(0.75.dp, spec.border, RoundedCornerShape(8.dp)),
                )
            }

            if (currentPage > 0 || (isFlipping && destinationPage > 0)) {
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

            Box(
                modifier = Modifier
                    .size(pageWidth, pageHeight)
                    .shadow(2.dp, RoundedCornerShape(8.dp), ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
                    .graphicsLayer {
                        // Subtle right-side lift above fore-edge sheets
                        shadowElevation = 2.dp.toPx()
                    },
            ) {
                when {
                    isFlipping && flipDirection == 1 -> {
                        // Forward: destination under; outgoing 0 → -90
                        PageLayer(
                            page = destinationPage,
                            passport = passport,
                            stamps = stamps,
                            sdk = sdk,
                            pendingStampId = pendingStampId,
                            pendingStamp = pendingStamp,
                            isStampPlacementMode = false,
                            stampCountryCode = stampCountryCode,
                            awaitingTap = false,
                            showLanding = false,
                            landingScale = 1f,
                            landingX = 0f,
                            landingY = 0f,
                            onStampTap = null,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationY = animatedAngle
                                    cameraDistance = 12f * density.density
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                },
                        ) {
                            PageLayer(
                                page = currentPage,
                                passport = passport,
                                stamps = stamps,
                                sdk = sdk,
                                pendingStampId = pendingStampId,
                                pendingStamp = pendingStamp,
                                isStampPlacementMode = false,
                                stampCountryCode = stampCountryCode,
                                awaitingTap = false,
                                showLanding = false,
                                landingScale = 1f,
                                landingX = 0f,
                                landingY = 0f,
                                onStampTap = null,
                            )
                        }
                    }
                    isFlipping && flipDirection == -1 -> {
                        // Backward: current under; previous on top -90 → 0
                        PageLayer(
                            page = currentPage,
                            passport = passport,
                            stamps = stamps,
                            sdk = sdk,
                            pendingStampId = pendingStampId,
                            pendingStamp = pendingStamp,
                            isStampPlacementMode = false,
                            stampCountryCode = stampCountryCode,
                            awaitingTap = false,
                            showLanding = false,
                            landingScale = 1f,
                            landingX = 0f,
                            landingY = 0f,
                            onStampTap = null,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationY = animatedAngle
                                    cameraDistance = 12f * density.density
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                },
                        ) {
                            PageLayer(
                                page = destinationPage,
                                passport = passport,
                                stamps = stamps,
                                sdk = sdk,
                                pendingStampId = pendingStampId,
                                pendingStamp = pendingStamp,
                                isStampPlacementMode = false,
                                stampCountryCode = stampCountryCode,
                                awaitingTap = false,
                                showLanding = false,
                                landingScale = 1f,
                                landingX = 0f,
                                landingY = 0f,
                                onStampTap = null,
                            )
                        }
                    }
                    else -> {
                        PageLayer(
                            page = currentPage,
                            passport = passport,
                            stamps = stamps,
                            sdk = sdk,
                            pendingStampId = pendingStampId,
                            pendingStamp = pendingStamp,
                            isStampPlacementMode = isStampPlacementMode,
                            stampCountryCode = stampCountryCode,
                            awaitingTap = awaitingTap,
                            showLanding = showLanding,
                            landingScale = landingScale,
                            landingX = landingX,
                            landingY = landingY,
                            onStampTap = { x, y, w, h ->
                                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                onStampTap(currentPage, x, y, w, h)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageLayer(
    page: Int,
    passport: Passport?,
    stamps: List<PassportStamp>,
    sdk: StampbookSdk,
    pendingStampId: String?,
    pendingStamp: PassportStamp?,
    isStampPlacementMode: Boolean,
    stampCountryCode: String?,
    awaitingTap: Boolean,
    showLanding: Boolean,
    landingScale: Float,
    landingX: Float,
    landingY: Float,
    onStampTap: ((x: Float, y: Float, w: Float, h: Float) -> Unit)?,
) {
    if (page == 0) {
        PassportCoverContent(passport = passport, sdk = sdk)
    } else {
        PassportPageContent(
            page = page,
            stamps = stamps.filter { it.pageNumber == page },
            sdk = sdk,
            pendingStampId = pendingStampId,
            pendingStamp = pendingStamp,
            isStampPlacementMode = isStampPlacementMode,
            stampCountryCode = stampCountryCode,
            awaitingTap = awaitingTap,
            showLanding = showLanding,
            landingScale = landingScale,
            landingX = landingX,
            landingY = landingY,
            onStampPlaced = onStampTap,
        )
    }
}

@Composable
private fun PassportCoverContent(
    passport: Passport?,
    sdk: StampbookSdk,
) {
    if (passport != null && !passport.nationalityCode.isNullOrBlank()) {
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
            Spacer(modifier = Modifier.height(8.dp))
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
    pendingStamp: PassportStamp?,
    isStampPlacementMode: Boolean,
    stampCountryCode: String?,
    awaitingTap: Boolean,
    showLanding: Boolean,
    landingScale: Float,
    landingX: Float,
    landingY: Float,
    onStampPlaced: ((Float, Float, Float, Float) -> Unit)?,
) {
    val visibleStamps = stamps.filter { it.id != pendingStampId }
    val gridStamps = visibleStamps.filter { it.posX == 0.5 && it.posY == 0.5 }
    val freePlacedStamps = visibleStamps.filter { it.posX != 0.5 || it.posY != 0.5 }

    val passportPaperColor = Color(0xFFFBF7EE)
    val tanDotColor = Color(0x1FB4A078)
    val blueDotColor = Color(0x1A78969A)
    val textColor = Color(0xFF5A5346)
    val footerColor = Color(0xFF6A6254)

    val infinite = rememberInfiniteTransition(label = "waiting-pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse-scale",
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse-alpha",
    )
    val ghostBob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ghost-bob",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(passportPaperColor)
            .border(1.dp, Color(0xFFD9CFC0), RoundedCornerShape(8.dp))
            .drawBehind {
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
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Transparent),
                        startX = 0f,
                        endX = 12.dp.toPx(),
                    ),
                    size = Size(12.dp.toPx(), size.height),
                )
            }
            .pointerInput(isStampPlacementMode, page, awaitingTap) {
                if (isStampPlacementMode && page > 0 && awaitingTap) {
                    detectTapGestures { offset ->
                        onStampPlaced?.invoke(offset.x, offset.y, size.width.toFloat(), size.height.toFloat())
                    }
                }
            },
    ) {
        val pageW = constraints.maxWidth.toFloat()
        val pageH = constraints.maxHeight.toFloat()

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

        // Waiting-to-tap: pulsing dashed ring + floating ghost in an open spot
        if (isStampPlacementMode && awaitingTap && !showLanding) {
            val dest = stampCountryCode ?: pendingStamp?.countryCode ?: "••"
            val (hintXf, hintYf) = openHintPosition(
                stamps = visibleStamps,
                pageW = pageW,
                pageH = pageH,
            )
            val hintX = hintXf.roundToInt()
            val hintY = hintYf.roundToInt()
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(hintX - 59.dp.roundToPx(), hintY - 59.dp.roundToPx())
                    }
                    .size(118.dp)
                    .scale(pulse)
                    .drawBehind {
                        drawCircle(
                            color = Gold.copy(alpha = pulseAlpha),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                            ),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(100.dp)
                        .padding(horizontal = 12.dp),
                ) {
                    Text("◉", fontSize = 13.sp, color = Gold.copy(alpha = 0.9f))
                    Text(
                        text = "Tap anywhere\nto stamp",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 12.sp,
                    )
                    Text(
                        text = "· $dest ·",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF162646),
                    )
                }
            }

            pendingStamp?.let { stamp ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                hintX - 36.dp.roundToPx(),
                                hintY - 36.dp.roundToPx() + (ghostBob.dp.toPx() - 52.dp.toPx()).roundToInt(),
                            )
                        }
                        .size(72.dp)
                        .graphicsLayer { alpha = 0.38f },
                ) {
                    IllustratedStampBadge(stamp = stamp, sdk = sdk)
                }
            }
        }

        // Landing spring overlay
        if (showLanding && pendingStamp != null) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (landingX - 44.dp.toPx()).roundToInt(),
                            (landingY - 44.dp.toPx()).roundToInt(),
                        )
                    }
                    .size(88.dp)
                    .scale(landingScale),
            ) {
                IllustratedStampBadge(stamp = pendingStamp, sdk = sdk)
            }
        }
    }
}

/** Pick the candidate that maximizes minimum distance to existing stamps. */
private fun openHintPosition(
    stamps: List<PassportStamp>,
    pageW: Float,
    pageH: Float,
): Pair<Float, Float> {
    val candidates = listOf(
        0.72f to 0.28f,
        0.72f to 0.68f,
        0.28f to 0.28f,
        0.28f to 0.68f,
        0.50f to 0.50f,
    )
    var best = candidates.first()
    var bestScore = Float.NEGATIVE_INFINITY
    for ((nx, ny) in candidates) {
        val x = nx * pageW
        val y = ny * pageH
        val minDist = stamps.minOfOrNull { stamp ->
            val dx = (stamp.posX.toFloat() * pageW) - x
            val dy = (stamp.posY.toFloat() * pageH) - y
            kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        } ?: Float.POSITIVE_INFINITY
        if (minDist > bestScore) {
            bestScore = minDist
            best = nx to ny
        }
    }
    return (best.first * pageW) to (best.second * pageH)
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
