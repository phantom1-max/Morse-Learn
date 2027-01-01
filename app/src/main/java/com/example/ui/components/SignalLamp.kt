package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Visual Morse code signal lantern simulating an optical signal shutter / beacon.
 * Emits dynamic radial glow and lens illumination when lit.
 */
@Composable
fun SignalLamp(
    isLit: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    label: String? = null
) {
    val glowAlpha by animateFloatAsState(
        targetValue = if (isLit) 0.95f else 0.15f,
        animationSpec = tween(durationMillis = if (isLit) 40 else 90, easing = FastOutSlowInEasing),
        label = "lamp_glow_alpha"
    )

    val coreColor by animateColorAsState(
        targetValue = if (isLit) Color(0xFFFFEB3B) else Color(0xFF424242),
        animationSpec = tween(durationMillis = 50),
        label = "lamp_core_color"
    )

    Column(
        modifier = modifier.testTag("signal_lamp_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (isLit) 16.dp else 2.dp,
                    shape = CircleShape,
                    spotColor = Color(0xFFFFC107)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Outer bezel
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF2C3437), Color(0xFF131718))
                        )
                    )
                    .border(3.dp, Color(0xFF5D6B70), CircleShape)
            )

            // Dynamic glow & lens reflection canvas
            Canvas(modifier = Modifier.size(size * 0.82f)) {
                val center = Offset(this.size.width / 2, this.size.height / 2)
                val radius = this.size.width / 2

                if (isLit) {
                    // Outer diffuse aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD54F).copy(alpha = 0.8f * glowAlpha),
                                Color(0xFFFFB300).copy(alpha = 0.4f * glowAlpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius * 1.3f
                        ),
                        radius = radius * 1.3f,
                        center = center
                    )
                }

                // Inner lens glass
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            coreColor,
                            if (isLit) Color(0xFFFFA000) else Color(0xFF212121),
                            if (isLit) Color(0xFFFF6F00) else Color(0xFF121212)
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )

                // Lens specular highlight reflection
                drawCircle(
                    color = Color.White.copy(alpha = if (isLit) 0.55f else 0.15f),
                    radius = radius * 0.32f,
                    center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f)
                )
            }
        }

        if (label != null) {
            Spacer(modifier = Modifier.height(6.dp))
            val isDark = androidx.compose.foundation.isSystemInDarkTheme()
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = if (isLit) {
                    if (isDark) Color(0xFFFFD54F) else Color(0xFF92400E)
                } else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
