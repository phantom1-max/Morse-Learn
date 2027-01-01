package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.morse.MorseTonePlayer
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoOrange
import com.example.ui.theme.DuoOrangeLip
import kotlinx.coroutines.launch

/**
 * Chunky Duolingo-style 3D lip telegraph pads for SHORT (• Dit) and LONG (— Dah).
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DuoKeyPad(
            symbol = "•",
            label = "SHORT",
            faceColor = DuoBlue,
            lipColor = DuoBlueLip,
            testTag = "short_button_corner",
            onClick = {
                scope.launch {
                    morsePlayer.playSinglePulse(MorseEngine.ditDurationMs(wpm), frequencyHz)
                }
                onSymbolAdded(".")
            },
            modifier = Modifier.weight(1f)
        )

        DuoKeyPad(
            symbol = "—",
            label = "LONG",
            faceColor = DuoOrange,
            lipColor = DuoOrangeLip,
            testTag = "long_button_corner",
            onClick = {
                scope.launch {
                    morsePlayer.playSinglePulse(MorseEngine.dahDurationMs(wpm), frequencyHz)
                }
                onSymbolAdded("-")
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DuoKeyPad(
    symbol: String,
    label: String,
    faceColor: Color,
    lipColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 6.dp
    val pressY by animateDpAsState(
        targetValue = if (isPressed) lipHeight else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "duo_keypad_press"
    )
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .height(108.dp + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        // Solid 3D bottom lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(lipColor)
        )
        // Depressible tactile face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .offset(y = pressY)
                .clip(shape)
                .background(faceColor),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = symbol,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}
