package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.morse.MorseTonePlayer
import kotlinx.coroutines.launch

/**
 * Two very large chunky Duolingo-style glass pill buttons positioned at either side of the bottom corners
 * labeled "SHORT" (• Dit) and "LONG" (— Dah) with bouncy spring press animation and soft glow.
 */
@Composable
fun ShortLongKeypad(
    morsePlayer: MorseTonePlayer,
    wpm: Int,
    frequencyHz: Int,
    onSymbolAdded: (symbol: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val buttonShape = RoundedCornerShape(30.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SHORT (DIT •) Glass Pill
        val shortInteraction = remember { MutableInteractionSource() }
        val isShortPressed by shortInteraction.collectIsPressedAsState()
        val shortScale by animateFloatAsState(
            targetValue = if (isShortPressed) 0.92f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "short_scale"
        )
        val shortGlowAlpha by animateFloatAsState(
            targetValue = if (isShortPressed) 0.48f else 0.18f,
            label = "short_glow"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(112.dp)
                .scale(shortScale)
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xFF1CB0F6).copy(alpha = shortGlowAlpha),
                        topLeft = Offset(-3.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width + 6.dp.toPx(), size.height + 2.dp.toPx()),
                        cornerRadius = CornerRadius(33.dp.toPx(), 33.dp.toPx())
                    )
                }
                .clip(buttonShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF39C5FF).copy(alpha = 0.92f),
                            Color(0xFF129BE6).copy(alpha = 0.86f)
                        )
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.30f),
                            0.42f to Color.White.copy(alpha = 0.04f),
                            1.0f to Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.15f),
                            Color(0xFF7DD3FC).copy(alpha = 0.45f)
                        )
                    ),
                    shape = buttonShape
                )
                .clickable(
                    interactionSource = shortInteraction,
                    indication = null
                ) {
                    scope.launch {
                        morsePlayer.playSinglePulse(MorseEngine.ditDurationMs(wpm), frequencyHz)
                    }
                    onSymbolAdded(".")
                }
                .testTag("short_button_corner"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "•",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SHORT",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
            }
        }

        // LONG (DAH —) Glass Pill
        val longInteraction = remember { MutableInteractionSource() }
        val isLongPressed by longInteraction.collectIsPressedAsState()
        val longScale by animateFloatAsState(
            targetValue = if (isLongPressed) 0.92f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "long_scale"
        )
        val longGlowAlpha by animateFloatAsState(
            targetValue = if (isLongPressed) 0.48f else 0.18f,
            label = "long_glow"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(112.dp)
                .scale(longScale)
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xFFFF9600).copy(alpha = longGlowAlpha),
                        topLeft = Offset(-3.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width + 6.dp.toPx(), size.height + 2.dp.toPx()),
                        cornerRadius = CornerRadius(33.dp.toPx(), 33.dp.toPx())
                    )
                }
                .clip(buttonShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFB02E).copy(alpha = 0.92f),
                            Color(0xFFF58200).copy(alpha = 0.86f)
                        )
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.30f),
                            0.42f to Color.White.copy(alpha = 0.04f),
                            1.0f to Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.15f),
                            Color(0xFFFCD34D).copy(alpha = 0.45f)
                        )
                    ),
                    shape = buttonShape
                )
                .clickable(
                    interactionSource = longInteraction,
                    indication = null
                ) {
                    scope.launch {
                        morsePlayer.playSinglePulse(MorseEngine.dahDurationMs(wpm), frequencyHz)
                    }
                    onSymbolAdded("-")
                }
                .testTag("long_button_corner"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "—",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "LONG",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}
