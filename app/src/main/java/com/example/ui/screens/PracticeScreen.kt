package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.ui.MorseViewModel
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoSectionHeader
import com.example.ui.components.ShortLongKeypad
import com.example.ui.components.SignalLamp
import com.example.ui.components.TelegraphKey
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoOrange
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedLip
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PracticeScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    var inputText by remember { mutableStateOf("SOS MAYDAY") }
    val morseCode = remember(inputText) { MorseEngine.textToMorse(inputText) }

    val isLampLit by viewModel.isLampLit.collectAsState()
    val isPlaying by viewModel.isPlayingAudio.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val quickPresets = listOf("SOS", "MAYDAY", "CQ CQ", "HELLO", "RADIO", "73", "HELP")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("practice_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Hero Signal Lamp DuoCard
        DuoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            lipHeight = 5.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SignalLamp(
                    isLit = isLampLit,
                    size = 108.dp,
                    label = if (isPlaying) "TRANSMITTING..." else "BEACON READY"
                )
                Spacer(modifier = Modifier.height(16.dp))
                DuoButton(
                    onClick = {
                        if (isPlaying) viewModel.stopAudio()
                        else viewModel.playMorseString(morseCode)
                    },
                    containerColor = if (isPlaying) DuoRed else DuoGreen,
                    lipColor = if (isPlaying) DuoRedLip else DuoGreenLip,
                    height = 52.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_morse_button")
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Stop" else "Play"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "STOP SIGNAL" else "TRANSMIT AUDIO & FLASH",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Text-to-Morse Converter DuoCard
        DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                DuoSectionHeader(title = "Text to Morse")
                Text(
                    text = "Type any message or tap a quick phrase.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(80) },
                    label = { Text("Enter plain text") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DuoBlue,
                        unfocusedBorderColor = if (isDark) DuoDarkBorder else DuoLightBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_text_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPresets) { preset ->
                        val selected = inputText.equals(preset, ignoreCase = true)
                        DuoButton(
                            onClick = { inputText = preset },
                            containerColor = if (selected) DuoBlue else if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
                            lipColor = if (selected) DuoBlueLip else if (isDark) Color(0xFF0E171B) else Color(0xFFD6D6D6),
                            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            height = 38.dp,
                            lipHeight = 3.dp,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(preset, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color(0xFF131F24) else Color(0xFFF7F7F7))
                        .border(2.dp, if (isDark) DuoDarkBorder else DuoLightBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MORSE STREAM",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = DuoOrange
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (morseCode.isEmpty()) "• —" else morseCode,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Morse Code", morseCode))
                                Toast.makeText(context, "Morse code copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_morse_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Morse code", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Signal Tuning DuoCard
        DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                DuoSectionHeader(title = "Signal Tuning")
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Speed", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text("${userProfile.wpmSetting} WPM", fontWeight = FontWeight.Black, color = DuoBlue)
                }
                Slider(
                    value = userProfile.wpmSetting.toFloat(),
                    onValueChange = { viewModel.setWpm(it.toInt()) },
                    valueRange = 5f..30f,
                    steps = 24,
                    colors = SliderDefaults.colors(thumbColor = DuoBlue, activeTrackColor = DuoBlue),
                    modifier = Modifier.testTag("wpm_slider")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tone Pitch", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text("${userProfile.toneHzSetting} Hz", fontWeight = FontWeight.Black, color = DuoGreen)
                }
                Slider(
                    value = userProfile.toneHzSetting.toFloat(),
                    onValueChange = { viewModel.setToneHz(it.toInt()) },
                    valueRange = 400f..950f,
                    steps = 11,
                    colors = SliderDefaults.colors(thumbColor = DuoGreen, activeTrackColor = DuoGreen),
                    modifier = Modifier.testTag("tone_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        DuoSectionHeader(title = "Free Telegraph Key")
        Spacer(modifier = Modifier.height(8.dp))
        TelegraphKey(
            morsePlayer = viewModel.morsePlayer,
            frequencyHz = userProfile.toneHzSetting,
            wpm = userProfile.wpmSetting,
            onMorseUpdated = { _, _ -> }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DuoSectionHeader(title = "Short & Long Pads")
        Spacer(modifier = Modifier.height(6.dp))
        ShortLongKeypad(
            morsePlayer = viewModel.morsePlayer,
            wpm = userProfile.wpmSetting,
            frequencyHz = userProfile.toneHzSetting,
            onSymbolAdded = { symbol ->
                inputText = if (inputText.isEmpty()) symbol else "$inputText$symbol"
            }
        )

        Spacer(modifier = Modifier.height(108.dp))
    }
}
