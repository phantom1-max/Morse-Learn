package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.StreakFireTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated multi-layer Canvas flame supporting 6 distinct fire visuals:
 * Dormant Ember, Amber Spark, Solar Blaze, Cobalt Plasma, Amethyst Nova, and Mythic Phoenix.
 */
@Composable
fun AnimatedStreakFlame(
    tier: StreakFireTier,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isActive: Boolean = true,
    isAtRisk: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streak_flame_anim")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 1500 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_phase"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 720 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_pulse"
    )

    val sparkRise by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spark_rise"
    )

    val outerColor = Color(tier.outerColorHex)
    val midColor = Color(tier.midColorHex)
    val coreColor = Color(tier.coreColorHex)
    val sparkColor = Color(tier.sparkColorHex)

    val dimmedAlpha = when {
        tier == StreakFireTier.DORMANT -> 0.55f
        isAtRisk && !isActive -> 0.62f
        else -> 1f
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val baseY = h * 0.86f

        val swayMain = sin(phase) * w * if (isActive) 0.045f else 0.015f
        val swaySecondary = cos(phase * 1.4f) * w * if (isActive) 0.055f else 0.012f
        val heightStretch = if (isActive) pulse else (0.95f + (pulse - 1f) * 0.35f)

        // 1. Soft atmospheric radial glow behind the flame
        if (tier != StreakFireTier.DORMANT) {
            val glowRadius = (w * (0.48f * pulse)).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        midColor.copy(alpha = (if (isActive) 0.42f else 0.16f)),
                        outerColor.copy(alpha = (if (isActive) 0.16f else 0.04f)),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.58f),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(cx, h * 0.58f)
            )
        }

        // 2. Orbiting energy ring for high tiers (Cobalt Plasma, Amethyst Nova, Mythic Phoenix)
        if (isActive && tier.minDays >= 7) {
            val ringRadius = w * 0.38f
            val ringColor = if (tier == StreakFireTier.MYTHIC_PHOENIX) Color(0xFFFFD740) else sparkColor
            drawCircle(
                color = ringColor.copy(alpha = 0.25f + 0.12f * sin(phase)),
                radius = ringRadius * (0.96f + 0.05f * sin(phase)),
                center = Offset(cx, h * 0.56f),
                style = Stroke(width = w * 0.025f)
            )
        }

        // 3. Extra twin licking side wings for Solar Blaze and higher
        if (tier.minDays >= 3 && (isActive || isAtRisk)) {
            val leftWing = Path().apply {
                moveTo(cx - w * 0.10f, baseY - h * 0.04f)
                cubicTo(
                    cx - w * 0.44f, baseY - h * 0.18f,
                    cx - w * 0.36f + swaySecondary, h * 0.36f,
                    cx - w * 0.18f - swaySecondary * 0.5f, h * 0.22f
                )
                cubicTo(
                    cx - w * 0.16f, h * 0.42f,
                    cx - w * 0.08f, h * 0.54f,
                    cx - w * 0.04f, baseY - h * 0.04f
                )
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx + w * 0.10f, baseY - h * 0.04f)
                cubicTo(
                    cx + w * 0.44f, baseY - h * 0.18f,
                    cx + w * 0.36f - swaySecondary, h * 0.38f,
                    cx + w * 0.20f + swaySecondary * 0.5f, h * 0.24f
                )
                cubicTo(
                    cx + w * 0.16f, h * 0.42f,
                    cx + w * 0.08f, h * 0.54f,
                    cx + w * 0.04f, baseY - h * 0.04f
                )
                close()
            }
            val wingBrush = Brush.verticalGradient(
                colors = listOf(midColor.copy(alpha = dimmedAlpha * 0.9f), outerColor.copy(alpha = dimmedAlpha * 0.85f)),
                startY = h * 0.18f,
                endY = baseY
            )
            drawPath(leftWing, brush = wingBrush)
            drawPath(rightWing, brush = wingBrush)
        }

        // 4. Outer organic flame silhouette
        val tipY = (h * (if (tier.minDays >= 7) 0.09f else 0.14f)) / heightStretch.coerceAtLeast(0.88f)
        val outerFlame = Path().apply {
            moveTo(cx, baseY)
            cubicTo(
                cx - w * 0.36f, baseY - h * 0.02f,
                cx - w * 0.34f, h * 0.46f,
                cx - w * 0.10f + swayMain * 0.4f, h * 0.34f
            )
            cubicTo(
                cx - w * 0.02f + swayMain, h * 0.24f,
                cx + swayMain * 0.8f, tipY + h * 0.08f,
                cx + swayMain, tipY.coerceAtLeast(h * 0.04f)
            )
            cubicTo(
                cx + w * 0.14f + swayMain * 0.6f, h * 0.26f,
                cx + w * 0.22f - swaySecondary * 0.4f, h * 0.32f,
                cx + w * 0.20f, h * 0.40f
            )
            cubicTo(
                cx + w * 0.36f, h * 0.52f,
                cx + w * 0.34f, baseY - h * 0.02f,
                cx, baseY
            )
            close()
        }

        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    midColor.copy(alpha = dimmedAlpha),
                    outerColor.copy(alpha = dimmedAlpha)
                ),
                startY = tipY,
                endY = baseY
            )
        )

        // 5. Middle luminous flame tongue
        val midTipY = h * 0.32f - (heightStretch - 1f) * h * 0.12f
        val midFlame = Path().apply {
            moveTo(cx, baseY - h * 0.03f)
            cubicTo(
                cx - w * 0.22f, baseY - h * 0.06f,
                cx - w * 0.20f, h * 0.56f,
                cx + swaySecondary * 0.4f, midTipY
            )
            cubicTo(
                cx + w * 0.20f, h * 0.56f,
                cx + w * 0.22f, baseY - h * 0.06f,
                cx, baseY - h * 0.03f
            )
            close()
        }

        drawPath(
            path = midFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    coreColor.copy(alpha = dimmedAlpha * 0.92f),
                    midColor.copy(alpha = dimmedAlpha * 0.95f)
                ),
                startY = midTipY,
                endY = baseY
            )
        )

        // 6. Hot white-tinted inner heart droplet
        val coreFlame = Path().apply {
            moveTo(cx, baseY - h * 0.07f)
            cubicTo(
                cx - w * 0.12f, baseY - h * 0.10f,
                cx - w * 0.11f, h * 0.62f,
                cx + swayMain * 0.25f, h * 0.52f
            )
            cubicTo(
                cx + w * 0.11f, h * 0.62f,
                cx + w * 0.12f, baseY - h * 0.10f,
                cx, baseY - h * 0.07f
            )
            close()
        }
        drawPath(
            path = coreFlame,
            color = coreColor.copy(alpha = if (isActive) 0.95f else 0.55f)
        )

        // 7. Rising animated ember sparks (active flames only)
        if (isActive && tier != StreakFireTier.DORMANT) {
            val sparkCount = when {
                tier.minDays >= 30 -> 6
                tier.minDays >= 14 -> 5
                tier.minDays >= 7 -> 4
                else -> 3
            }
            for (i in 0 until sparkCount) {
                val offsetProgress = (sparkRise + i.toFloat() / sparkCount) % 1f
                val sparkY = baseY - h * 0.20f - offsetProgress * (h * 0.68f)
                val driftX = sin(phase + i * 2.1f) * w * 0.14f + (if (i % 2 == 0) -1 else 1) * w * 0.16f
                val sparkAlpha = (1f - offsetProgress) * 0.95f
                val sparkRadius = w * (0.028f + 0.015f * (1f - offsetProgress))
                drawCircle(
                    color = (if (tier == StreakFireTier.MYTHIC_PHOENIX && i % 2 == 0) Color(0xFFFFD740) else sparkColor)
                        .copy(alpha = sparkAlpha),
                    radius = sparkRadius,
                    center = Offset(cx + driftX, sparkY)
                )
            }
        }
    }
}
