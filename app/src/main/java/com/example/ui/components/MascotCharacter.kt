package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CostumeCatalog

/**
 * Animated "Dash & Dot" mascot character (Dash on top with Dot below).
 * Renders custom costumes (Classic, Telegraph Operator, Captain, Astronaut, Cyberpunk, Grandmaster)
 * and optional speech bubbles for lively learning guidance.
 */
@Composable
fun MascotCharacter(
    costumeId: String = "classic",
    speechBubbleText: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    val costume = CostumeCatalog.COSTUMES.firstOrNull { it.id == costumeId } ?: CostumeCatalog.COSTUMES.first()

    // Breathing and hopping animation
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_anim")
    val dashBobY by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dash_bob"
    )

    val dotHopY by infiniteTransition.animateFloat(
        initialValue = 2f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_hop"
    )

    Column(
        modifier = modifier.testTag("mascot_character"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Optional Mascot Speech Bubble
        if (!speechBubbleText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = speechBubbleText,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF212121),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Mascot Canvas Drawing
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                if (w <= 0f || h <= 0f) return@Canvas

                val primaryColor = Color(costume.primaryColorHex)
                val accentColor = Color(costume.accentColorHex)

                // ----------------------------------------------------
                // 1. TOP CHARACTER: THE DASH (Rounded Capsule Bar)
                // ----------------------------------------------------
                val dashWidth = w * 0.76f
                val dashHeight = h * 0.44f
                val dashX = (w - dashWidth) / 2
                val dashY = h * 0.16f + dashBobY * 1.5f

                // Dash Body Shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = Offset(dashX, dashY + 4f),
                    size = Size(dashWidth, dashHeight),
                    cornerRadius = CornerRadius(dashHeight / 2, dashHeight / 2)
                )

                // Dash Body Gradient
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor, primaryColor.copy(alpha = 0.85f), Color.DarkGray.copy(alpha = 0.3f))
                    ),
                    topLeft = Offset(dashX, dashY),
                    size = Size(dashWidth, dashHeight),
                    cornerRadius = CornerRadius(dashHeight / 2, dashHeight / 2)
                )

                // Dash Eyes (Friendly cartoon eyes)
                val eyeRadius = dashHeight * 0.18f
                val leftEyeX = dashX + dashWidth * 0.36f
                val rightEyeX = dashX + dashWidth * 0.64f
                val eyeY = dashY + dashHeight * 0.46f

                // White sclera
                drawCircle(color = Color.White, radius = eyeRadius, center = Offset(leftEyeX, eyeY))
                drawCircle(color = Color.White, radius = eyeRadius, center = Offset(rightEyeX, eyeY))

                // Black pupils
                drawCircle(color = Color(0xFF1A1A1A), radius = eyeRadius * 0.65f, center = Offset(leftEyeX + 1f, eyeY))
                drawCircle(color = Color(0xFF1A1A1A), radius = eyeRadius * 0.65f, center = Offset(rightEyeX + 1f, eyeY))

                // Eye sparkles
                drawCircle(color = Color.White, radius = eyeRadius * 0.25f, center = Offset(leftEyeX - 1f, eyeY - 2f))
                drawCircle(color = Color.White, radius = eyeRadius * 0.25f, center = Offset(rightEyeX - 1f, eyeY - 2f))

                // Cute Smile
                val smilePath = Path().apply {
                    moveTo(dashX + dashWidth * 0.44f, dashY + dashHeight * 0.72f)
                    quadraticTo(
                        dashX + dashWidth * 0.5f, dashY + dashHeight * 0.84f,
                        dashX + dashWidth * 0.56f, dashY + dashHeight * 0.72f
                    )
                }
                drawPath(smilePath, color = Color(0xFF212121), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))

                // ----------------------------------------------------
                // COSTUME ACCESSORIES FOR THE DASH
                // ----------------------------------------------------
                when (costume.id) {
                    "classic" -> {
                        // Brass Headphone band & ear cups
                        drawArc(
                            color = accentColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(dashX + 4f, dashY - dashHeight * 0.3f),
                            size = Size(dashWidth - 8f, dashHeight * 0.7f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                        )
                        // Brass ear muff cups
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(dashX - 6f, dashY + dashHeight * 0.15f),
                            size = Size(10f, dashHeight * 0.55f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(dashX + dashWidth - 4f, dashY + dashHeight * 0.15f),
                            size = Size(10f, dashHeight * 0.55f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    "vintage_operator" -> {
                        // Green translucent telegraph visor
                        val visorPath = Path().apply {
                            moveTo(dashX + dashWidth * 0.15f, dashY + dashHeight * 0.2f)
                            lineTo(dashX + dashWidth * 0.85f, dashY + dashHeight * 0.2f)
                            lineTo(dashX + dashWidth * 0.95f, dashY + dashHeight * 0.4f)
                            lineTo(dashX + dashWidth * 0.05f, dashY + dashHeight * 0.4f)
                            close()
                        }
                        drawPath(visorPath, color = Color(0xCC2E7D32))
                        // Wire frame rim
                        drawRoundRect(
                            color = Color(0xFFC8E6C9),
                            topLeft = Offset(dashX + dashWidth * 0.2f, dashY + dashHeight * 0.18f),
                            size = Size(dashWidth * 0.6f, 4f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }

                    "maritime_captain" -> {
                        // Captain Cap crown & bill
                        val capTopPath = Path().apply {
                            moveTo(dashX + dashWidth * 0.2f, dashY + 4f)
                            quadraticTo(dashX + dashWidth * 0.5f, dashY - dashHeight * 0.35f, dashX + dashWidth * 0.8f, dashY + 4f)
                            close()
                        }
                        drawPath(capTopPath, color = Color(0xFF0D1B2A))
                        // Golden anchor emblem
                        drawCircle(color = Color(0xFFFFD700), radius = 5f, center = Offset(dashX + dashWidth * 0.5f, dashY - dashHeight * 0.08f))
                        // Black visor bill
                        drawRoundRect(
                            color = Color(0xFF1B1B1B),
                            topLeft = Offset(dashX + dashWidth * 0.12f, dashY + 2f),
                            size = Size(dashWidth * 0.76f, 8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    "space_explorer" -> {
                        // Glass astronaut bubble dome & gold radio dish
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.3f), Color(0x3300E5FF), Color.Transparent)
                            ),
                            radius = dashWidth * 0.45f,
                            center = Offset(dashX + dashWidth * 0.5f, dashY + dashHeight * 0.5f)
                        )
                        // Antenna dish on top
                        drawLine(
                            color = accentColor,
                            start = Offset(dashX + dashWidth * 0.5f, dashY),
                            end = Offset(dashX + dashWidth * 0.5f, dashY - 14f),
                            strokeWidth = 3f
                        )
                        drawCircle(color = accentColor, radius = 5f, center = Offset(dashX + dashWidth * 0.5f, dashY - 14f))
                    }

                    "cyber_hacker" -> {
                        // Glowing neon cyber visor across eyes
                        drawRoundRect(
                            color = Color(0xFF00E5FF).copy(alpha = 0.85f),
                            topLeft = Offset(dashX + dashWidth * 0.2f, eyeY - eyeRadius * 0.9f),
                            size = Size(dashWidth * 0.6f, eyeRadius * 1.8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    "grandmaster" -> {
                        // Golden Laurel Crown
                        val crownPath = Path().apply {
                            moveTo(dashX + dashWidth * 0.25f, dashY + 2f)
                            lineTo(dashX + dashWidth * 0.32f, dashY - 12f)
                            lineTo(dashX + dashWidth * 0.42f, dashY - 4f)
                            lineTo(dashX + dashWidth * 0.5f, dashY - 16f)
                            lineTo(dashX + dashWidth * 0.58f, dashY - 4f)
                            lineTo(dashX + dashWidth * 0.68f, dashY - 12f)
                            lineTo(dashX + dashWidth * 0.75f, dashY + 2f)
                            close()
                        }
                        drawPath(crownPath, color = Color(0xFFFFD700))
                    }
                }

                // ----------------------------------------------------
                // 2. BOTTOM CHARACTER: THE DOT (Hopping Lively Companion)
                // ----------------------------------------------------
                val dotRadius = w * 0.16f
                val dotX = w * 0.5f
                val dotY = h * 0.78f + dotHopY * 1.5f

                // Dot Shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.16f),
                    radius = dotRadius,
                    center = Offset(dotX, dotY + 4f)
                )

                // Dot Body (Glowing orb with matching theme color)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor, primaryColor),
                        center = Offset(dotX - 2f, dotY - 2f),
                        radius = dotRadius * 1.2f
                    ),
                    radius = dotRadius,
                    center = Offset(dotX, dotY)
                )

                // Dot Happy Face
                val dotEyeRadius = dotRadius * 0.2f
                val dotLeftEyeX = dotX - dotRadius * 0.35f
                val dotRightEyeX = dotX + dotRadius * 0.35f
                val dotEyeY = dotY - dotRadius * 0.1f

                drawCircle(color = Color.White, radius = dotEyeRadius, center = Offset(dotLeftEyeX, dotEyeY))
                drawCircle(color = Color.White, radius = dotEyeRadius, center = Offset(dotRightEyeX, dotEyeY))
                drawCircle(color = Color(0xFF121212), radius = dotEyeRadius * 0.6f, center = Offset(dotLeftEyeX, dotEyeY))
                drawCircle(color = Color(0xFF121212), radius = dotEyeRadius * 0.6f, center = Offset(dotRightEyeX, dotEyeY))

                // Tiny dot smile
                val dotSmilePath = Path().apply {
                    moveTo(dotX - dotRadius * 0.25f, dotY + dotRadius * 0.28f)
                    quadraticTo(dotX, dotY + dotRadius * 0.48f, dotX + dotRadius * 0.25f, dotY + dotRadius * 0.28f)
                }
                drawPath(dotSmilePath, color = Color(0xFF1A1A1A), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))

                // Specular reflection on Dot
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f),
                    radius = dotRadius * 0.28f,
                    center = Offset(dotX - dotRadius * 0.4f, dotY - dotRadius * 0.4f)
                )
            }
        }
    }
}
