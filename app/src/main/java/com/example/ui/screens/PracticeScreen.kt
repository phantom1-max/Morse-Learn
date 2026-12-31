package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.ui.MorseViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SignalLamp
import com.example.ui.components.ShortLongKeypad
import com.example.ui.components.TelegraphKey

@Composable
fun PracticeScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("SOS MAYDAY") }
    val morseCode = remember(inputText) { MorseEngine.textToMorse(inputText) }

    val isLampLit by viewModel.isLampLit.collectAsState()
    val isPlaying by viewModel.isPlayingAudio.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val quickPresets = listOf(
        "SOS", "MAYDAY", "CQ CQ", "HELLO WORLD", "RADIO", "73", "HELP"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("practice_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Frosted Glass Signal Lamp Display
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SignalLamp(
                    isLit = isLampLit,
                    size = 110.dp,
                    label = if (isPlaying) "SIGNAL LAMP ACTIVE" else "OPTICAL BEACON READY"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Playback and Stop Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isPlaying) {
                                viewModel.stopAudio()
                            } else {
                                viewModel.playMorseString(morseCode)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_morse_button")
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Stop" else "Play"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isPlaying) "Stop Audio & Flash" else "Transmit Audio & Flash")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Free-Form Text to Morse Converter
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Text to Morse Converter",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Type any text below to instantly convert into Morse signals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(80) },
                    label = { Text("Enter plain text") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_text_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Presets
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPresets) { preset ->
                        FilterChip(
                            selected = inputText.equals(preset, ignoreCase = true),
                            onClick = { inputText = preset },
                            label = { Text(preset) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Converted Morse Code Result Box
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MORSE CODE STREAM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (morseCode.isEmpty()) "• —" else morseCode,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Morse Code", morseCode)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Morse code copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_morse_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Morse code")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Glass Signal Tuning Controls (Speed & Pitch)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Signal Calibration",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                // WPM Speed Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Transmission Speed", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${userProfile.wpmSetting} WPM",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = userProfile.wpmSetting.toFloat(),
                    onValueChange = { viewModel.setWpm(it.toInt()) },
                    valueRange = 5f..30f,
                    steps = 24,
                    modifier = Modifier.testTag("wpm_slider")
                )

                // Tone Frequency Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tone Audio Pitch", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${userProfile.toneHzSetting} Hz",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = userProfile.toneHzSetting.toFloat(),
                    onValueChange = { viewModel.setToneHz(it.toInt()) },
                    valueRange = 400f..950f,
                    steps = 11,
                    modifier = Modifier.testTag("tone_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Keyer for Self-Paced Transmitting
        Text(
            text = "Self-Paced Keying Lab",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            text = "Key your own Morse code symbols to test your rhythm and accuracy.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        TelegraphKey(
            morsePlayer = viewModel.morsePlayer,
            frequencyHz = userProfile.toneHzSetting,
            wpm = userProfile.wpmSetting,
            onMorseUpdated = { _, _ -> }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Short & Long Bottom Corner Keypad",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            text = "Tap the chunky bottom corner boxes to input short and long pulses.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        ShortLongKeypad(
            morsePlayer = viewModel.morsePlayer,
            wpm = userProfile.wpmSetting,
            frequencyHz = userProfile.toneHzSetting,
            onSymbolAdded = { symbol ->
                inputText = if (inputText.isEmpty()) symbol else "$inputText$symbol"
            }
        )

        Spacer(modifier = Modifier.height(104.dp))
    }
}
