// =============================================================================
// ui/components/SleepBarGraph.kt
// Bar graph redesigned to match reference image:
//   • Tall bars with arched / dome-shaped tops (rounded rect, large radius)
//   • Indigo-bottom → Amber-top gradient (same direction as reference)
//   • Ghost bars: dashed arch outline, no fill
//   • Single-letter day labels (M T W T F S S)
//   • Wide bars with generous spacing
// =============================================================================
package com.sleeptracker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.sleeptracker.ui.theme.*
import com.sleeptracker.viewmodel.DayBarState
import com.sleeptracker.viewmodel.formatDuration

@Composable
fun SleepBarGraph(
    bars      : List<DayBarState>,
    maxHours  : Float    = 10f,
    modifier  : Modifier = Modifier,
    onBarClick: (DayBarState) -> Unit = {},
) {
    val density      = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // Entrance animation
    val progress = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val anim by progress.asState()

    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    // Text styles
    val labelStyle = TextStyle(
        fontFamily  = InterFamily,
        fontWeight  = FontWeight.Medium,
        fontSize    = 13.sp,
        color       = TextSecondary,
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        val W          = size.width
        val H          = size.height
        val labelH     = with(density) { 28.dp.toPx() }
        val usableH    = H - labelH
        val count      = bars.size.coerceAtLeast(1)
        val slotW      = W / count

        // Bar dimensions — wide bars matching reference
        val barW       = (slotW * 0.62f).coerceAtMost(with(density) { 52.dp.toPx() })
        // Corner radius = half of barW so tops are fully domed (arch shape)
        val cornerR    = barW / 2f

        val strokePx   = with(density) { 1.8.dp.toPx() }
        val dashOn     = with(density) { 10.dp.toPx() }
        val dashOff    = with(density) { 6.dp.toPx() }

        bars.forEachIndexed { index, state ->
            val cx     = slotW * index + slotW / 2f
            val barLeft = cx - barW / 2f

            // ── Day label ────────────────────────────────────────────────────
            val letter = if (index < dayLetters.size) dayLetters[index] else "?"
            // Use actual day-of-week letter from date
            val dayLetter = when (state.date.dayOfWeek.value) {
                1 -> "M"; 2 -> "T"; 3 -> "W"; 4 -> "T"; 5 -> "F"; 6 -> "S"; 7 -> "S"
                else -> "?"
            }
            val lLayout = textMeasurer.measure(dayLetter, style = labelStyle)
            drawText(
                textLayoutResult = lLayout,
                topLeft = Offset(
                    x = cx - lLayout.size.width / 2f,
                    y = H - labelH + with(density) { 6.dp.toPx() },
                )
            )

            when (state) {
                // ── Solid gradient bar ────────────────────────────────────────
                is DayBarState.Logged -> {
                    val clampedH = (state.entry.durationHours / maxHours).coerceIn(0.15f, 1f)
                    val barH     = usableH * clampedH * anim
                    val barTop   = usableH - barH

                    // Gradient: indigo at bottom, amber at top (matching reference)
                    drawRoundRect(
                        brush        = Brush.verticalGradient(
                            colors   = listOf(
                                ratingTopColor(state.entry.rating),   // top = warm amber
                                ratingBottomColor(state.entry.rating) // bottom = deep indigo
                            ),
                            startY   = barTop,
                            endY     = barTop + barH,
                        ),
                        topLeft      = Offset(barLeft, barTop),
                        size         = Size(barW, barH),
                        cornerRadius  = CornerRadius(cornerR, cornerR),
                    )

                    // Subtle inner highlight on the dome top
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors  = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            startY  = barTop,
                            endY    = barTop + barH * 0.25f,
                        ),
                        topLeft      = Offset(barLeft, barTop),
                        size         = Size(barW, barH),
                        cornerRadius  = CornerRadius(cornerR, cornerR),
                    )
                }

                // ── Ghost dashed arch ─────────────────────────────────────────
                is DayBarState.Empty -> {
                    // Ghost bars are shorter — about 55% of max height
                    val ghostH   = usableH * 0.55f * anim
                    val barTop   = usableH - ghostH
                    val inset    = strokePx / 2f

                    val dashEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(dashOn, dashOff),
                        phase     = 0f,
                    )

                    drawRoundRect(
                        color        = if (state.isToday) AccentIndigo.copy(alpha = 0.55f)
                        else GhostBarStroke,
                        topLeft      = Offset(barLeft + inset, barTop + inset),
                        size         = Size(barW - strokePx, ghostH - strokePx),
                        cornerRadius  = CornerRadius(cornerR, cornerR),
                        style        = Stroke(
                            width      = strokePx,
                            pathEffect = dashEffect,
                        ),
                    )
                }
            }
        }
    }
}

// ── Gradient helpers: rating 1–5 maps to indigo→amber spectrum ───────────────

private fun ratingTopColor(rating: Int): Color = when (rating) {
    1    -> Color(0xFF8B7CF6)
    2    -> Color(0xFFB09AF8)
    3    -> Color(0xFFD4A950)
    4    -> Color(0xFFFFBB38)
    else -> Color(0xFFFFC14E)   // bright amber top
}

private fun ratingBottomColor(rating: Int): Color = when (rating) {
    1    -> Color(0xFF3B2FCF)
    2    -> Color(0xFF4A3BDC)
    3    -> Color(0xFF5444E0)
    4    -> Color(0xFF5B4BEB)
    else -> Color(0xFF5B4BEB)   // deep indigo bottom
}