package com.stampbook.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stampbook.shared.geo.FlightRoutePair
import com.stampbook.shared.geo.MapProjection
import com.stampbook.shared.model.FlightTicket

private val MapNavy = Color(0xFF1A2B4C)
private val Brass = Color(0xFFC9A227)
private val BrightGold = Color(0xFFF5D061)

@Composable
fun RouteMapCard(
    routes: List<FlightRoutePair>,
    selectedTicket: FlightTicket?,
    kpiLabel: String,
    routePill: String?,
    onClearSelection: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bounds = MapProjection.boundsForRoutes(routes)
    val textMeasurer = rememberTextMeasurer()
    val shape = RoundedCornerShape(20.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(shape)
            .background(MapNavy)
            .border(1.dp, Brass.copy(alpha = 0.55f), shape)
            .clickable { onClearSelection() },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Graticule
            for (i in 1 until 6) {
                val x = size.width * i / 6f
                val y = size.height * i / 6f
                drawLine(Color.White.copy(alpha = 0.07f), Offset(x, 0f), Offset(x, size.height), 1f)
                drawLine(Color.White.copy(alpha = 0.07f), Offset(0f, y), Offset(size.width, y), 1f)
            }

            // Soft coastline blobs
            val blobs = listOf(
                floatArrayOf(0.12f, 0.28f, 0.22f, 0.18f),
                floatArrayOf(0.38f, 0.22f, 0.18f, 0.14f),
                floatArrayOf(0.58f, 0.35f, 0.28f, 0.20f),
                floatArrayOf(0.72f, 0.55f, 0.16f, 0.18f),
                floatArrayOf(0.22f, 0.62f, 0.20f, 0.14f),
            )
            blobs.forEach { b ->
                drawOval(
                    color = Color.White.copy(alpha = 0.045f),
                    topLeft = Offset(size.width * b[0], size.height * b[1]),
                    size = Size(size.width * b[2], size.height * b[3]),
                )
            }

            val selectedOrigin = selectedTicket?.originIata?.uppercase()
            val selectedDest = selectedTicket?.destinationIata?.uppercase()

            routes.forEach { route ->
                val isSelected = selectedOrigin == route.originIata.uppercase() &&
                    selectedDest == route.destinationIata.uppercase()
                val dimmed = selectedTicket != null && !isSelected
                val points = MapProjection.greatCirclePoints(
                    route.originLat,
                    route.originLon,
                    route.destLat,
                    route.destLon,
                    48,
                )
                if (points.size < 2) return@forEach
                val path = Path()
                points.forEachIndexed { index, point ->
                    val projected = MapProjection.project(point.lat, point.lon, bounds)
                    val x = size.width * projected.x.toFloat()
                    val y = size.height * projected.y.toFloat()
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = if (isSelected) BrightGold else Brass.copy(alpha = if (dimmed) 0.22f else 0.85f),
                    style = Stroke(
                        width = if (isSelected) 3.2f else 1.6f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            val seen = mutableSetOf<String>()
            routes.forEach { route ->
                listOf(
                    Triple(route.originIata, route.originLat, route.originLon),
                    Triple(route.destinationIata, route.destLat, route.destLon),
                ).forEach { (codeRaw, lat, lon) ->
                    val code = codeRaw.uppercase()
                    if (!seen.add(code)) return@forEach
                    val projected = MapProjection.project(lat, lon, bounds)
                    val center = Offset(
                        size.width * projected.x.toFloat(),
                        size.height * projected.y.toFloat(),
                    )
                    val highlighted = code == selectedOrigin || code == selectedDest
                    val radius = if (highlighted) 4.5f else 3f
                    drawCircle(
                        color = if (highlighted) {
                            BrightGold
                        } else {
                            Brass.copy(alpha = if (selectedTicket == null) 0.95f else 0.35f)
                        },
                        radius = radius,
                        center = center,
                    )
                    val label = textMeasurer.measure(
                        text = code,
                        style = TextStyle(
                            color = Color.White.copy(
                                alpha = if (highlighted || selectedTicket == null) 0.9f else 0.35f,
                            ),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                        ),
                    )
                    drawText(
                        textLayoutResult = label,
                        topLeft = Offset(center.x + 6f, center.y - 8f),
                    )
                }
            }
        }

        if (routePill != null) {
            Text(
                text = routePill,
                color = Color(0xFF1F2A44),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable { onExpand() },
            contentAlignment = Alignment.Center,
        ) {
            Text("⤢", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Text(
            text = kpiLabel,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.38f))
                .padding(vertical = 10.dp)
                .padding(horizontal = 12.dp),
        )
    }
}
