// =============================================================================
// ui/components/StarRating.kt
// Interactive 5-star row with Figma-matched glow on active stars
// =============================================================================
package com.sleeptracker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import com.sleeptracker.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// Public composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Renders 5 interactive stars.
 * Active stars show a soft outer glow (drawn via Canvas bloom layer).
 *
 * @param rating       Currently selected rating 1–5.
 * @param onRatingChange Callback receiving new rating when user taps a star.
 * @param starSize     Diameter of each star in dp (Figma: 32 dp).
 * @param spacing      Gap between stars in dp (Figma: 8 dp).
 */
@Composable
fun StarRating(
    rating          : Int,
    onRatingChange  : (Int) -> Unit,
    modifier        : Modifier = Modifier,
    starSize        : Dp = 32.dp,
    spacing         : Dp = 8.dp,
) {
    Row(
        modifier             = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment    = Alignment.CenterVertically,
    ) {
        for (i in 1..5) {
            StarItem(
                index          = i,
                filled         = i <= rating,
                starSize       = starSize,
                onTap          = { onRatingChange(i) },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Single star
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StarItem(
    index   : Int,
    filled  : Boolean,
    starSize: Dp,
    onTap   : () -> Unit,
) {
    // Animate scale on tap (tiny bounce feedback)
    val scale = remember { Animatable(1f) }
    val glow  = remember { Animatable(0f) }

    LaunchedEffect(filled) {
        if (filled) {
            scale.animateTo(1.2f, tween(80))
            scale.animateTo(1.0f, tween(120, easing = BounceEasing))
            glow.animateTo(1f, tween(200))
        } else {
            glow.animateTo(0f, tween(150))
        }
    }

    val glowAlpha  by glow.asState()
    val scaleValue by scale.asState()

    Canvas(
        modifier = Modifier
            .size(starSize)
            .graphicsLayer(scaleX = scaleValue, scaleY = scaleValue)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onTap,
            )
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension / 2f

        // Glow bloom (drawn beneath star)
        if (glowAlpha > 0f) {
            drawCircle(
                brush  = Brush.radialGradient(
                    colors  = listOf(
                        StarGlow.copy(alpha = 0.55f * glowAlpha),
                        StarGlow.copy(alpha = 0.20f * glowAlpha),
                        Color.Transparent,
                    ),
                    center  = Offset(cx, cy),
                    radius  = outerR * 1.8f,
                ),
                radius = outerR * 1.8f,
                center = Offset(cx, cy),
            )
        }

        // Star path
        val path = buildStarPath(cx, cy, outerR * 0.95f, outerR * 0.42f, 5)
        if (filled) {
            drawPath(path, color = StarActive)
        } else {
            drawPath(
                path  = path,
                color = StarInactive,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 1.5.dp.toPx()
                )
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Star geometry helper
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Builds a 5-pointed star [Path] centred at ([cx], [cy]).
 * @param outerRadius Tip-to-centre distance.
 * @param innerRadius Inner notch-to-centre distance (≈ 0.4 × outer for classic star).
 * @param points Number of points (5 for standard star).
 */
private fun buildStarPath(
    cx          : Float,
    cy          : Float,
    outerRadius : Float,
    innerRadius : Float,
    points      : Int = 5,
): Path {
    val path        = Path()
    val angleStep   = Math.PI / points   // half-step between outer and inner points
    val startAngle  = -Math.PI / 2       // point upward

    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle  = startAngle + i * angleStep
        val x = cx + (radius * Math.cos(angle)).toFloat()
        val y = cy + (radius * Math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

// ─────────────────────────────────────────────────────────────────────────────
// Custom easing
// ─────────────────────────────────────────────────────────────────────────────

private val BounceEasing = Easing { f ->
    val n1 = 7.5625f
    val d1 = 2.75f
    var x  = f
    return@Easing when {
        x < 1f / d1  -> n1 * x * x
        x < 2f / d1  -> { x -= 1.5f / d1; n1 * x * x + 0.75f }
        x < 2.5f / d1 -> { x -= 2.25f / d1; n1 * x * x + 0.9375f }
        else          -> { x -= 2.625f / d1; n1 * x * x + 0.984375f }
    }
}