package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryMission
import com.example.data.StoryMissionsData
import com.example.ui.MorseViewModel
import com.example.ui.components.DuoBadge
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoOutlinedButton
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.DuoSectionHeader
import com.example.ui.components.SignalLamp
import com.example.ui.components.TelegraphKey
import com.example.ui.components.duoLipColor
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGold
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenSoftDark
import com.example.ui.theme.DuoGreenSoftLight
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoOrange
import com.example.ui.theme.DuoPurple
import com.example.ui.theme.DuoPurpleLip
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedLip
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun StoryModeScreen(viewModel: MorseViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    var selectedMission by remember { mutableStateOf<StoryMission?>(null) }

    val activeMission = selectedMission
    if (activeMission == null) {
        MissionSelectionList(
            missions = StoryMissionsData.MISSIONS,
            completedMissionIds = userProfile.completedMissionIds,
            onSelectMission = { selectedMission = it }
        )
    } else {
        BackHandler {
            viewModel.stopAudio()
            selectedMission = null
        }
        MissionPlaythrough(
            mission = activeMission,
            viewModel = viewModel,
            onBack = {
                viewModel.stopAudio()
                selectedMission = null
            },
            onMissionComplete = {
                viewModel.completeMission(activeMission)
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
    val isDark = isSystemInDarkTheme()
    val heroFace = Color(0xFF7B42BC)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("story_mission_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            DuoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                containerColor = heroFace,
                borderColor = heroFace,
                lipColor = duoLipColor(heroFace),
                borderWidth = 0.dp,
                lipHeight = 5.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Radio,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SOS STORIES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = "Emergency Rescue Dispatch",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Decode live Morse distress calls and key back rescue replies to earn XP, 30 gems, and +1 heart!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                }
            }
        }

        item {
            DuoSectionHeader(
                title = "Mission Chapters",
                trailing = {
                    DuoBadge(
                        text = "${completedMissionIds.size}/${missions.size}",
                        backgroundColor = DuoGreen,
                        contentColor = Color.White
                    )
                }
            )
        }

        items(missions) { mission ->
            val isCompleted = completedMissionIds.contains(mission.id)
            val previousMission = missions.getOrNull(mission.chapter - 2)
            val isLocked = mission.chapter > 1 && previousMission != null && !completedMissionIds.contains(previousMission.id)
            val badgeFace = when {
                isCompleted -> DuoGreen
                isLocked -> if (isDark) Color(0xFF2B3B42) else Color(0xFFE5E5E5)
                mission.urgencyLevel == "Critical" -> DuoRed
                else -> DuoOrange
            }

            DuoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mission_card_${mission.id}"),
                shape = RoundedCornerShape(20.dp),
                containerColor = if (isCompleted) {
                    if (isDark) DuoGreenSoftDark else DuoGreenSoftLight
                } else null,
                borderColor = when {
                    isCompleted -> DuoGreen
                    !isLocked && mission.urgencyLevel == "Critical" -> DuoRed.copy(alpha = 0.65f)
                    else -> null
                },
                lipColor = if (isCompleted) DuoGreenLip else null,
                onClick = if (!isLocked) { { onSelectMission(mission) } } else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(badgeFace),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCompleted -> Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(28.dp))
                            isLocked -> Icon(Icons.Default.Lock, contentDescription = "Locked", tint = if (isDark) Color(0xFF7B8E97) else Color(0xFF8C8C8C), modifier = Modifier.size(24.dp))
                            else -> Icon(Icons.Default.Warning, contentDescription = "Distress", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CH ${mission.chapter}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                            DuoBadge(
                                text = mission.urgencyLevel,
                                backgroundColor = if (mission.urgencyLevel == "Critical") DuoRed else DuoOrange,
                                contentColor = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = mission.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "${mission.characterName} • ${mission.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!isLocked && !isCompleted) {
                            Spacer(modifier = Modifier.height(10.dp))
                            DuoButton(
                                onClick = { onSelectMission(mission) },
                                containerColor = DuoBlue,
                                lipColor = DuoBlueLip,
                                height = 40.dp,
                                lipHeight = 3.dp,
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                modifier = Modifier.testTag("respond_button_${mission.id}")
                            ) {
                                Text("RESPOND", fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(108.dp))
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
    val isDark = isSystemInDarkTheme()
    var stage by remember { mutableIntStateOf(1) }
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
            .padding(horizontal = 16.dp)
            .testTag("mission_playthrough_screen")
    ) {
        // Duolingo Story Top Progress Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to missions")
            }
            DuoProgressBar(
                progress = stage / 3f,
                fillColor = DuoPurple,
                height = 14.dp,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            DuoBadge(
                text = "CH ${mission.chapter}",
                backgroundColor = DuoPurple,
                contentColor = Color.White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Briefing DuoCard
        DuoCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
            borderColor = DuoRed.copy(alpha = 0.55f),
            lipHeight = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = DuoRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${mission.title.uppercase()} • ${mission.location}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                        color = DuoRed
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mission.briefing,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (stage == 1) {
            DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DECODE INCOMING SOS",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SignalLamp(
                        isLit = isLampLit,
                        size = 96.dp,
                        label = if (isPlaying) "INTERCEPTING SOS" else "SIGNAL READY"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF131F24) else Color(0xFFF7F7F7))
                            .border(2.dp, if (isDark) DuoDarkBorder else DuoLightBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mission.incomingMorse,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    DuoButton(
                        onClick = {
                            if (isPlaying) viewModel.stopAudio()
                            else viewModel.playMorseString(mission.incomingMorse)
                        },
                        containerColor = if (isPlaying) DuoRed else DuoBlue,
                        lipColor = if (isPlaying) DuoRedLip else DuoBlueLip,
                        height = 50.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("play_sos_button")
                    ) {
                        Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying) "STOP SIGNAL" else "PLAY SIGNAL & FLASH", fontWeight = FontWeight.Black)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    DuoOutlinedButton(
                        onClick = { showHint = !showHint },
                        height = 46.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showHint) "HIDE HINT" else "NEED A HINT?", fontWeight = FontWeight.Black)
                    }

                    AnimatedVisibility(visible = showHint) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DuoGold.copy(alpha = if (isDark) 0.16f else 0.22f))
                                .border(2.dp, DuoGold, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = mission.incomingAudioHint,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = decodedInput,
                        onValueChange = {
                            decodedInput = it.uppercase()
                            decodeError = null
                        },
                        label = { Text("Type decoded distress message") },
                        placeholder = { Text("e.g. SOS") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DuoBlue,
                            unfocusedBorderColor = if (isDark) DuoDarkBorder else DuoLightBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("decode_input_field")
                    )

                    decodeError?.let { errorText ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DuoButton(
                        onClick = {
                            if (decodedInput.trim().equals(mission.incomingTranscript.trim(), ignoreCase = true)) {
                                viewModel.stopAudio()
                                viewModel.onCorrectAnswer()
                                stage = 2
                            } else {
                                viewModel.onWrongAnswer()
                                decodeError = "Transmission incorrect. Check the dots & dashes. (-1 heart)"
                            }
                        },
                        containerColor = DuoGreen,
                        lipColor = DuoGreenLip,
                        height = 52.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_transcript_button")
                    ) {
                        Text("CHECK DECODED SOS", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                    }
                }
            }
        } else if (stage == 2) {
            DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DuoBlue.copy(alpha = if (isDark) 0.16f else 0.12f))
                            .border(2.dp, DuoBlue, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "TWO-WAY RESCUE REPLY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mission.replyPrompt,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Send: \"${mission.expectedReplyText}\" (${mission.expectedReplyMorse})",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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

                    Spacer(modifier = Modifier.height(14.dp))

                    DuoButton(
                        onClick = {
                            viewModel.stopAudio()
                            stage = 3
                            onMissionComplete()
                        },
                        enabled = replyMatchSuccess || userReplyKeyed.trim().equals(mission.expectedReplyText.trim(), ignoreCase = true),
                        containerColor = DuoGreen,
                        lipColor = DuoGreenLip,
                        height = 52.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_reply_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (replyMatchSuccess) "TRANSMIT REPLY" else "KEY \"${mission.expectedReplyText}\" FIRST",
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    DuoOutlinedButton(
                        onClick = {
                            replyMatchSuccess = true
                            userReplyKeyed = mission.expectedReplyText
                        },
                        accentColor = DuoPurple,
                        height = 46.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("AUTO-KEY ASSIST (\"${mission.expectedReplyText}\")", fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        } else {
            DuoCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = DuoGreen,
                borderColor = DuoGreen,
                lipColor = DuoGreenLip,
                borderWidth = 0.dp,
                lipHeight = 6.dp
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
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "RESCUE CONFIRMED!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = mission.outcomeSuccess,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.95f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DuoBadge(text = "+${mission.xpReward} XP", backgroundColor = DuoGold, contentColor = Color(0xFF3C2800))
                        DuoBadge(text = "+30 GEMS", backgroundColor = DuoBlue, contentColor = Color.White)
                        DuoBadge(text = "+1 HEART", backgroundColor = DuoRed, contentColor = Color.White)
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    DuoButton(
                        onClick = onBack,
                        containerColor = Color.White,
                        lipColor = Color(0xFFD6D6D6),
                        contentColor = Color(0xFF216600),
                        height = 52.dp,
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("return_dispatch_button")
                    ) {
                        Text("CONTINUE", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 0.8.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
    }
}
