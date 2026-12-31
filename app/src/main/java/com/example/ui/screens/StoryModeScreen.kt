package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryMission
import com.example.data.StoryMissionsData
import com.example.morse.MorseEngine
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.MorseViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SignalLamp
import com.example.ui.components.TelegraphKey
import com.example.ui.components.bouncyPressScale

@Composable
fun StoryModeScreen(viewModel: MorseViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    var selectedMission by remember { mutableStateOf<StoryMission?>(null) }

    if (selectedMission == null) {
        MissionSelectionList(
            missions = StoryMissionsData.MISSIONS,
            completedMissionIds = userProfile.completedMissionIds,
            onSelectMission = { selectedMission = it }
        )
    } else {
        MissionPlaythrough(
            mission = selectedMission!!,
            viewModel = viewModel,
            onBack = { selectedMission = null },
            onMissionComplete = {
                viewModel.completeMission(selectedMission!!)
            }
        )
    }
}

@Composable
private fun MissionSelectionList(
    missions: List<StoryMission>,
    completedMissionIds: List<String>,
    onSelectMission: (StoryMission) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("story_mission_list"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                tintColor = Color(0xFF3949AB),
                glassAlpha = 0.78f
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Radio,
                            contentDescription = null,
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SOS EMERGENCY RESCUE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Intercept real-time Morse distress calls from stranded vessels, trapped explorers, and damaged outposts. Decode transmissions and key back survival commands to save lives!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                    )
                }
            }
        }

        item {
            Text(
                text = "Emergency Dispatch Scenarios",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(missions) { mission ->
            val isCompleted = completedMissionIds.contains(mission.id)
            val isLocked = mission.chapter > 1 && !completedMissionIds.contains(missions[mission.chapter - 2].id)
            val missionInteraction = remember { MutableInteractionSource() }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .bouncyPressScale(missionInteraction, pressedScale = 0.96f)
                    .clickable(
                        interactionSource = missionInteraction,
                        indication = null,
                        enabled = !isLocked
                    ) { onSelectMission(mission) }
                    .testTag("mission_card_${mission.id}"),
                shape = RoundedCornerShape(20.dp),
                tintColor = if (isCompleted) Color(0xFF2E7D32) else null,
                accentBorderColor = if (isCompleted) Color(0xFF4ADE80) else null,
                glassAlpha = if (isLocked) 0.50f else 1f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) Color(0xFF2E7D32)
                                else if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.errorContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color.White)
                        } else if (isLocked) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Icon(Icons.Default.Warning, contentDescription = "Distress", tint = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CHAPTER ${mission.chapter}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (mission.urgencyLevel == "Critical") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = mission.urgencyLevel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (mission.urgencyLevel == "Critical") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = mission.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${mission.characterName} • ${mission.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!isLocked && !isCompleted) {
                        Button(
                            onClick = { onSelectMission(mission) },
                            modifier = Modifier.testTag("respond_button_${mission.id}")
                        ) {
                            Text("Respond")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}

@Composable
private fun MissionPlaythrough(
    mission: StoryMission,
    viewModel: MorseViewModel,
    onBack: () -> Unit,
    onMissionComplete: () -> Unit
) {
    var stage by remember { mutableIntStateOf(1) } // 1 = Receive & Decode, 2 = Key Reply, 3 = Debrief Success
    var decodedInput by remember { mutableStateOf("") }
    var decodeError by remember { mutableStateOf<String?>(null) }
    var showHint by remember { mutableStateOf(false) }

    var userReplyKeyed by remember { mutableStateOf("") }
    var replyMatchSuccess by remember { mutableStateOf(false) }

    val isLampLit by viewModel.isLampLit.collectAsState()
    val isPlaying by viewModel.isPlayingAudio.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("mission_playthrough_screen")
    ) {
        // Back bar & Mission header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to missions")
            }
            Column {
                Text(
                    text = "CHAPTER ${mission.chapter}: ${mission.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${mission.characterName} (${mission.characterRole})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Scenario Briefing Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INCIDENT BRIEFING • ${mission.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mission.briefing,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (stage == 1) {
            // STAGE 1: RECEIVE & DECODE INCOMING SOS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "INCOMING OPTICAL & RADIO TRANSMISSION",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SignalLamp(
                        isLit = isLampLit,
                        size = 100.dp,
                        label = if (isPlaying) "INTERCEPTING SOS SIGNAL" else "SIGNAL READY"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Raw Morse code visualization
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = mission.incomingMorse,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isPlaying) {
                                    viewModel.stopAudio()
                                } else {
                                    viewModel.playMorseString(mission.incomingMorse)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("play_sos_button")
                        ) {
                            Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPlaying) "Stop Signal" else "Play Signal Tones & Flash")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Hint toggle
                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showHint) "Hide Translation Hint" else "Need a Hint?")
                    }

                    AnimatedVisibility(visible = showHint) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = mission.incomingAudioHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // User Transcript Input
                    OutlinedTextField(
                        value = decodedInput,
                        onValueChange = {
                            decodedInput = it.uppercase()
                            decodeError = null
                        },
                        label = { Text("Enter decoded distress message") },
                        placeholder = { Text("e.g. SOS...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("decode_input_field"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (decodeError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = decodeError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (decodedInput.trim().equals(mission.incomingTranscript.trim(), ignoreCase = true)) {
                                viewModel.stopAudio()
                                stage = 2
                            } else {
                                decodeError = "Transmission decipher incorrect. Check the Morse dots and dashes."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_transcript_button")
                    ) {
                        Text("Confirm Decoded SOS")
                    }
                }
            }
        } else if (stage == 2) {
            // STAGE 2: TRANSMIT RESCUE REPLY VIA TELEGRAPH KEY
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "TWO-WAY MORSE RESPONSE REQUIRED",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mission.replyPrompt,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Target Transmission: \"${mission.expectedReplyText}\" (${mission.expectedReplyMorse})",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Telegraph key for keyed transmission
                    TelegraphKey(
                        morsePlayer = viewModel.morsePlayer,
                        frequencyHz = userProfile.toneHzSetting,
                        wpm = userProfile.wpmSetting,
                        onMorseUpdated = { _, decodedText ->
                            userReplyKeyed = decodedText
                            if (decodedText.trim().equals(mission.expectedReplyText.trim(), ignoreCase = true)) {
                                replyMatchSuccess = true
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Direct Send / Transmit Confirmation Button
                    Button(
                        onClick = {
                            viewModel.stopAudio()
                            stage = 3
                            onMissionComplete()
                        },
                        enabled = replyMatchSuccess || userReplyKeyed.trim().equals(mission.expectedReplyText.trim(), ignoreCase = true),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("send_reply_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (replyMatchSuccess) "Transmit Signal to ${mission.characterName}!" else "Key \"${mission.expectedReplyText}\" above to send"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Auto-fill assist for learners
                    FilledTonalButton(
                        onClick = {
                            replyMatchSuccess = true
                            userReplyKeyed = mission.expectedReplyText
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Auto-Key Assist (\"${mission.expectedReplyText}\")")
                    }
                }
            }
        } else {
            // STAGE 3: MISSION DEBRIEF & RESCUE SUCCESS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1B5E20)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "RESCUE CONFIRMED!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = mission.outcomeSuccess,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.95f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "+${mission.xpReward} XP EARNED • MISSION LOG RECORDED",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = Color(0xFFFFD54F),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF1B5E20)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("return_dispatch_button")
                    ) {
                        Text("Return to Dispatch Center", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}
