package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.morse.MorseTonePlayer
import kotlinx.coroutines.launch

/**
 * Interactive Telegraph Key component featuring Straight Key (physical hold/release timing)
 * and Precision Dual Paddle (Dit & Dah buttons) modes.
 */
@Composable
fun TelegraphKey(
    morsePlayer: MorseTonePlayer,
    frequencyHz: Int = 650,
    wpm: Int = 15,
    onMorseUpdated: (currentMorse: String, decodedText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var keyingMode by remember { mutableIntStateOf(0) } // 0 = Paddle, 1 = Straight Key
    var morseBuffer by remember { mutableStateOf("") }
    val decodedText = remember(morseBuffer) { MorseEngine.morseToText(morseBuffer) }
    val scope = rememberCoroutineScope()
    val currentFrequencyHz by rememberUpdatedState(frequencyHz)
    val currentWpm by rememberUpdatedState(wpm)

    DisposableEffect(Unit) {
        onDispose {
            morsePlayer.stopContinuousTone()
        }
    }

    fun appendSymbol(symbol: String) {
        morseBuffer = if (morseBuffer.isEmpty()) symbol else "$morseBuffer$symbol"
        onMorseUpdated(morseBuffer, MorseEngine.morseToText(morseBuffer))
    }

    fun appendLetterSpace() {
        if (morseBuffer.isNotEmpty() && !morseBuffer.endsWith(" ")) {
            morseBuffer = "$morseBuffer "
            onMorseUpdated(morseBuffer, MorseEngine.morseToText(morseBuffer))
        }
    }

    fun appendWordSpace() {
        if (morseBuffer.isNotEmpty() && !morseBuffer.endsWith(" / ")) {
            morseBuffer = "$morseBuffer / "
            onMorseUpdated(morseBuffer, MorseEngine.morseToText(morseBuffer))
        }
    }

    fun backspace() {
        if (morseBuffer.isNotEmpty()) {
            morseBuffer = if (morseBuffer.endsWith(" / ")) {
                morseBuffer.dropLast(3)
            } else {
                morseBuffer.dropLast(1)
            }
            onMorseUpdated(morseBuffer, MorseEngine.morseToText(morseBuffer))
        }
    }

    fun clear() {
        morseBuffer = ""
        onMorseUpdated("", "")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("telegraph_key_panel"),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Decoded Output & Morse Display
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE TRANSMISSION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(
                                onClick = { backspace() },
                                modifier = Modifier.testTag("key_backspace_button")
                            ) {
                                Icon(Icons.Default.Backspace, contentDescription = "Backspace", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { clear() },
                                modifier = Modifier.testTag("key_clear_button")
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear all", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Decoded text
                    Text(
                        text = if (decodedText.isEmpty()) "Start keying Morse code..." else decodedText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (decodedText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)
                        else MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Raw Morse code dots and dashes
                    Text(
                        text = if (morseBuffer.isEmpty()) "• • •" else morseBuffer,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Selector: Paddle Key vs Straight Key
            TabRow(
                selectedTabIndex = keyingMode,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .fillMaxWidth()
            ) {
                Tab(
                    selected = keyingMode == 0,
                    onClick = { keyingMode = 0 },
                    text = { Text("Precision Paddle") }
                )
                Tab(
                    selected = keyingMode == 1,
                    onClick = { keyingMode = 1 },
                    text = { Text("Straight Key (Hold)") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (keyingMode == 0) {
                // Precision Dual Paddle Mode: [DIT] & [DAH]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dit button
                    Button(
                        onClick = {
                            scope.launch {
                                morsePlayer.playSinglePulse(MorseEngine.ditDurationMs(wpm), frequencyHz)
                            }
                            appendSymbol(".")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                            .testTag("paddle_dit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("•", fontSize = 32.sp, fontWeight = FontWeight.Black)
                            Text("DIT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Dah button
                    Button(
                        onClick = {
                            scope.launch {
                                morsePlayer.playSinglePulse(MorseEngine.dahDurationMs(wpm), frequencyHz)
                            }
                            appendSymbol("-")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                            .testTag("paddle_dah_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("—", fontSize = 32.sp, fontWeight = FontWeight.Black)
                            Text("DAH", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Spacing Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { appendLetterSpace() },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("letter_space_button")
                    ) {
                        Text("Letter Space", style = MaterialTheme.typography.labelMedium)
                    }

                    FilledTonalButton(
                        onClick = { appendWordSpace() },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("word_space_button")
                    ) {
                        Icon(Icons.Default.SpaceBar, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Word Space", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                // Straight Key Mode: Press and Hold with Duration Measurement
                var isPressed by remember { mutableStateOf(false) }
                var pressStartTime by remember { mutableLongStateOf(0L) }
                val keyScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.94f else 1.0f,
                    label = "straight_key_scale"
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Press and hold: Short tap = Dit (•), Hold = Dah (—)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .scale(keyScale)
                            .shadow(
                                elevation = if (isPressed) 2.dp else 10.dp,
                                shape = CircleShape,
                                spotColor = Color(0xFFFFB300)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (isPressed) {
                                        listOf(Color(0xFFFFC107), Color(0xFFFFA000), Color(0xFFD48800))
                                    } else {
                                        listOf(Color(0xFFFFD54F), Color(0xFFFFB300), Color(0xFF8D6E63))
                                    }
                                )
                            )
                            .border(
                                width = 4.dp,
                                color = if (isPressed) Color(0xFFFFEB3B) else Color(0xFF5D4037),
                                shape = CircleShape
                            )
                            .testTag("straight_key_knob")
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown()
                                    isPressed = true
                                    pressStartTime = System.currentTimeMillis()
                                    morsePlayer.startContinuousTone(currentFrequencyHz)

                                    val releasedUp = try {
                                        waitForUpOrCancellation() != null
                                    } finally {
                                        isPressed = false
                                        morsePlayer.stopContinuousTone()
                                    }

                                    if (releasedUp) {
                                        val holdDuration = System.currentTimeMillis() - pressStartTime
                                        val threshold = (MorseEngine.ditDurationMs(currentWpm) * 1.8).toLong()
                                        if (holdDuration < threshold) {
                                            appendSymbol(".")
                                        } else {
                                            appendSymbol("-")
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isPressed) "TRANSMITTING" else "KEY DOWN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (isPressed) Color(0xFF1B0000) else Color(0xFF3E2723)
                            )
                            Text(
                                text = if (isPressed) "▲" else "▼",
                                fontSize = 18.sp,
                                color = if (isPressed) Color(0xFF1B0000) else Color(0xFF3E2723)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { appendLetterSpace() },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("End Letter")
                        }
                        OutlinedButton(
                            onClick = { appendWordSpace() },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("End Word")
                        }
                    }
                }
            }
        }
    }
}
