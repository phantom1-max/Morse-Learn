package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Ensures an accent color remains crisply legible as text/icon against dark navy or light glass.
 */
fun Color.readableAccent(isDark: Boolean): Color {
    val lum = luminance()
    return if (isDark) {
        if (lum < 0.36f) lerp(this, Color.White, 0.45f) else this
    } else {
        if (lum > 0.24f) lerp(this, Color(0xFF0F172A), 0.52f) else this
    }
}

/**
 * Deepens bright banner/button fills so white foreground text has strong contrast.
 */
fun Color.deepenForWhiteText(): Color {
    val lum = luminance()
    return when {
        lum > 0.45f -> lerp(this, Color(0xFF0F172A), 0.46f)
        lum > 0.28f -> lerp(this, Color(0xFF0F172A), 0.32f)
        else -> this
    }
}

/**
 * Picks dark ink on bright fills or crisp white on darker fills.
 */
fun Color.readableContentColor(): Color {
    return if (luminance() > 0.42f) Color(0xFF0F172A) else Color.White
}

/**
 * Applies a layered iPhone-style frosted/liquid glass surface with
 * translucent vertical tint, top specular sheen, and crisp rim highlight border.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    accentBorderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    glassAlpha: Float = 1f
): Modifier {
    val isDark = isSystemInDarkTheme()

    val baseBrush = if (tintColor != null) {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    lerp(Color(0xFF1A2538), tintColor, 0.28f).copy(alpha = (0.76f * glassAlpha).coerceIn(0f, 0.96f)),
                    lerp(Color(0xFF101826), tintColor, 0.16f).copy(alpha = (0.68f * glassAlpha).coerceIn(0f, 0.94f))
                )
            } else {
                listOf(
                    lerp(Color.White, tintColor, 0.18f).copy(alpha = (0.88f * glassAlpha).coerceIn(0f, 0.97f)),
                    lerp(Color(0xFFF1F5FB), tintColor, 0.12f).copy(alpha = (0.80f * glassAlpha).coerceIn(0f, 0.95f))
                )
            }
        )
    } else if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF223147).copy(alpha = (0.72f * glassAlpha).coerceIn(0f, 0.96f)),
                Color(0xFF141D2C).copy(alpha = (0.62f * glassAlpha).coerceIn(0f, 0.94f)),
                Color(0xFF0E1522).copy(alpha = (0.68f * glassAlpha).coerceIn(0f, 0.95f))
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.88f * glassAlpha).coerceIn(0f, 0.97f)),
                Color(0xFFEBF2FA).copy(alpha = (0.76f * glassAlpha).coerceIn(0f, 0.95f)),
                Color.White.copy(alpha = (0.84f * glassAlpha).coerceIn(0f, 0.96f))
            )
        )
    }

    val sheenBrush = if (isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.16f),
                0.35f to Color.White.copy(alpha = 0.03f),
                1.0f to Color.Transparent
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.58f),
                0.40f to Color.White.copy(alpha = 0.10f),
                1.0f to Color.Transparent
            )
        )
    }

    val borderBrush = if (accentBorderColor != null) {
        Brush.linearGradient(
            colors = listOf(
                accentBorderColor.copy(alpha = 0.85f),
                Color.White.copy(alpha = if (isDark) 0.30f else 0.70f),
                accentBorderColor.copy(alpha = 0.55f)
            )
        )
    } else if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.08f),
                Color(0xFF8CC5FF).copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.90f),
                Color(0xFF90A4AE).copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.75f)
            )
        )
    }

    return this
        .clip(shape)
        .background(baseBrush)
        .background(sheenBrush)
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}

/**
 * Tactile spring-based bouncy press scale feedback for buttons, cards, and chips.
 */
@Composable
fun Modifier.bouncyPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncy_press_scale"
    )
    return this.scale(scale)
}

/**
 * Reusable frosted glass container card matching the iPhone liquid glass bottom bar.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color? = null,
    accentBorderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    glassAlpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(
            shape = shape,
            tintColor = tintColor,
            accentBorderColor = accentBorderColor,
            borderWidth = borderWidth,
            glassAlpha = glassAlpha
        )
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

/**
 * Soft ambient radial glow orbs placed behind the main app canvas so translucent
 * glass cards, pills, and navigation chrome show luminous depth underneath.
 */
@Composable
fun AmbientGlassBackdrop(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val baseBg = if (isDark) Color(0xFF131F24) else Color(0xFFFFFFFF)
    val orb1 = if (isDark) Color(0xFF1CB0F6).copy(alpha = 0.08f) else Color(0xFF1CB0F6).copy(alpha = 0.07f)
    val orb2 = if (isDark) Color(0xFF58CC02).copy(alpha = 0.07f) else Color(0xFF58CC02).copy(alpha = 0.06f)
    val orb3 = if (isDark) Color(0xFFCE82FF).copy(alpha = 0.06f) else Color(0xFFCE82FF).copy(alpha = 0.05f)
    val orb4 = if (isDark) Color(0xFFFFC800).copy(alpha = 0.05f) else Color(0xFFFFC800).copy(alpha = 0.05f)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb1, Color.Transparent),
                center = Offset(w * 0.18f, h * 0.14f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.18f, h * 0.14f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb2, Color.Transparent),
                center = Offset(w * 0.85f, h * 0.42f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.85f, h * 0.42f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb3, Color.Transparent),
                center = Offset(w * 0.20f, h * 0.82f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.20f, h * 0.82f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb4, Color.Transparent),
                center = Offset(w * 0.82f, h * 0.90f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.82f, h * 0.90f)
        )
    }
}
