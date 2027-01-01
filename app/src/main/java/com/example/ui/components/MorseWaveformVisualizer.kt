package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dynamic frosted-glass audio waveform visualizer synced to real-time Morse playback.
 * Displays both harmonic equalizer bars and a luminous oscilloscope sine ribbon that
 * flare up during every Dit (•) and Dah (—) pulse and settle smoothly during silence.
 */
@Composable
fun MorseWaveformVisualizer(
    isPlaying: Boolean,
    isToneActive: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 76.dp,
    barCount: Int = 23,
    showStatusLabel: Boolean = true
) {
    val isDark = isSystemInDarkTheme()
    val infiniteTransition = rememberInfiniteTransition(label = "morse_waveform_anim")

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveform_phase"
    )

    val idleBreath by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_breath"
    )

    // Smooth energy envelope: bursts high on active Morse pulse, stays gently warm during gap, calm when idle
    val targetEnergy = when {
        isToneActive -> 1.0f
        isPlaying -> 0.28f
        else -> idleBreath
    }
    val energy by animateFloatAsState(
        targetValue = targetEnergy,
        animationSpec = spring(
            dampingRatio = if (isToneActive) 0.55f else 0.78f,
            stiffness = if (isToneActive) Spring.StiffnessHigh else Spring.StiffnessMediumLow
        ),
        label = "waveform_energy"
    )

    val activeAccent by animateColorAsState(
        targetValue = when {
            isToneActive -> Color(0xFF38BDF8) // Vibrant cyan-blue pulse
            isPlaying -> Color(0xFF58CC02)    // Warm listening green between pulses
            else -> if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
        },
        animationSpec = tween(durationMillis = 140),
        label = "waveform_accent"
    )

    val secondaryAccent by animateColorAsState(
        targetValue = when {
            isToneActive -> Color(0xFF818CF8)
            isPlaying -> Color(0xFF22D3EE)
            else -> if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
        },
        animationSpec = tween(durationMillis = 180),
        label = "waveform_secondary"
    )

    val containerShape = RoundedCornerShape(22.dp)

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("morse_waveform_visualizer"),
        shape = containerShape,
        tintColor = if (isToneActive) Color(0xFF1CB0F6) else null,
        accentBorderColor = if (isToneActive) Color(0xFF38BDF8) else if (isPlaying) Color(0xFF58CC02).copy(alpha = 0.65f) else null,
        borderWidth = if (isToneActive) 1.5.dp else 1.dp,
        glassAlpha = if (isToneActive) 0.85f else 0.92f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showStatusLabel) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(activeAccent)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isToneActive -> "SIGNAL PULSE"
                                isPlaying -> "PLAYING MORSE..."
                                else -> "AUDIO WAVEFORM"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = if (isToneActive || isPlaying) activeAccent.readableAccent(isDark) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = if (isToneActive) "ON" else if (isPlaying) "GAP" else "READY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        color = if (isToneActive) {
                            if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
                        } else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val midY = h / 2f

                // 1. Soft center glow bloom while tone is actively sounding
                if (energy > 0.3f) {
                    val glowRadius = (w * 0.42f * energy.coerceAtMost(1f)).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                activeAccent.copy(alpha = 0.28f * energy),
                                Color.Transparent
                            ),
                            center = Offset(w / 2f, midY),
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = Offset(w / 2f, midY)
                    )
                }

                // 2. Symmetrical harmonic equalizer bars
                val slotWidth = w / barCount
                val barWidth = (slotWidth * 0.46f).coerceIn(3.dp.toPx(), 6.dp.toPx())
                val maxBarHalfHeight = h * 0.44f
                val minBarHalfHeight = 3.dp.toPx()

                for (i in 0 until barCount) {
                    val normalized = (i.toFloat() / (barCount - 1).coerceAtLeast(1)) // 0..1
                    val distFromCenter = abs(normalized - 0.5f) * 2f // 0 at center, 1 at edges
                    val envelope = (1f - distFromCenter * 0.65f).coerceIn(0.25f, 1f)

                    val harmonic = 0.55f +
                        0.30f * sin(wavePhase * 2f + i * 0.68f) +
                        0.15f * cos(wavePhase * 3f - i * 1.15f)

                    val barHalfHeight = (minBarHalfHeight +
                        (maxBarHalfHeight - minBarHalfHeight) * envelope * harmonic.coerceIn(0.1f, 1f) * energy)
                        .coerceIn(minBarHalfHeight, maxBarHalfHeight)

                    val x = i * slotWidth + (slotWidth - barWidth) / 2f
                    val barBrush = Brush.verticalGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = (0.45f + 0.55f * energy).coerceIn(0f, 1f)),
                            secondaryAccent.copy(alpha = (0.35f + 0.55f * energy).coerceIn(0f, 1f))
                        ),
                        startY = midY - barHalfHeight,
                        endY = midY + barHalfHeight
                    )

                    drawRoundRect(
                        brush = barBrush,
                        topLeft = Offset(x, midY - barHalfHeight),
                        size = Size(barWidth, barHalfHeight * 2f),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }

                // 3. Luminous continuous oscilloscope sine wave across the center
                val path = Path()
                val steps = 72
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    val x = t * w
                    val edgeFade = sin(t * PI.toFloat()) // cleanly tapered to 0 at left/right edges
                    val waveY = sin(t * (6 * PI.toFloat()) - wavePhase * 2.5f) *
                        (h * 0.28f) * edgeFade * energy
                    val y = midY + waveY
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isToneActive) 0.92f else 0.35f),
                            activeAccent.copy(alpha = if (isToneActive) 0.95f else 0.45f),
                            Color.White.copy(alpha = if (isToneActive) 0.92f else 0.35f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(
                        width = if (isToneActive) 2.5.dp.toPx() else 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}
