package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Exercise
import com.example.data.PathNode
import com.example.ui.MorseViewModel
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoBlueSoftDark
import com.example.ui.theme.DuoBlueSoftLight
import com.example.ui.theme.DuoBlueTextDark
import com.example.ui.theme.DuoBlueTextLight
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurface
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGold
import com.example.ui.theme.DuoGoldTextDark
import com.example.ui.theme.DuoGoldTextLight
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenSoftDark
import com.example.ui.theme.DuoGreenSoftLight
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightLip
import com.example.ui.theme.DuoLightSurface
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedLip
import com.example.ui.theme.DuoRedSoftDark
import com.example.ui.theme.DuoRedSoftLight
import com.example.ui.theme.DuoRedTextDark
import com.example.ui.theme.DuoRedTextLight
import com.example.ui.theme.JetBrainsMonoFontFamily

/**
 * Complete end-to-end Duolingo lesson experience with glossy green progress bar,
 * real clickable hearts counter, chunky 3D option tiles, full-bleed feedback drawer,
 * sound effects, and 3-card victory rewards screen.
 */
@Composable
fun DuolingoLessonView(
    node: PathNode,
    viewModel: MorseViewModel,
    onClose: () -> Unit,
    onCompleted: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswerCorrect by remember { mutableStateOf<Boolean?>(null) }
    var userKeyedInput by remember { mutableStateOf("") }
    var isLessonFinished by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var showHeartsDialog by remember { mutableStateOf(false) }

    fun requestExit() {
        if (isLessonFinished) {
            onClose()
        } else {
            viewModel.stopAudio()
            showExitConfirmDialog = true
        }
    }

    BackHandler(enabled = true) {
        requestExit()
    }

    val exercises = node.exercises
    val currentExercise = exercises.getOrNull(exerciseIndex)
    val isLampLit by viewModel.isLampLit.collectAsState()
    val isPlayingAudio by viewModel.isPlayingAudio.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val heartsState by viewModel.heartsState.collectAsState()

    val progress by animateFloatAsState(
        targetValue = if (exercises.isEmpty()) 0f else if (isLessonFinished) 1f else (exerciseIndex + 1).toFloat() / exercises.size,
        label = "lesson_progress"
    )

    LaunchedEffect(exerciseIndex) {
        viewModel.stopAudio()
        selectedOption = null
        isAnswerCorrect = null
        userKeyedInput = ""

        if (userProfile.autoPlayAudio) {
            when (val ex = currentExercise) {
                is Exercise.Intro -> viewModel.playMorseString(ex.character.code)
                is Exercise.ListenChoice -> viewModel.playMorseString(ex.morseCode)
                is Exercise.FlashChoice -> viewModel.playMorseString(ex.morseCode)
                is Exercise.ShortLong -> viewModel.playMorseString(if (ex.isLong) "-" else ".")
                else -> {}
            }
        }
    }

    fun submitAnswer(choice: String, expected: String) {
        if (isAnswerCorrect != null) return
        selectedOption = choice
        val correct = choice.equals(expected, ignoreCase = true)
        isAnswerCorrect = correct
        if (correct) {
            viewModel.onCorrectAnswer()
        } else {
            viewModel.onWrongAnswer()
        }
    }

    fun advanceExercise() {
        if (heartsState.isEmpty && isAnswerCorrect == false) {
            showHeartsDialog = true
            return
        }
        if (exerciseIndex + 1 < exercises.size) {
            exerciseIndex++
        } else {
            isLessonFinished = true
            viewModel.completePathNode(node)
            onCompleted()
        }
    }

    val heartRed = if (isDark) DuoRedTextDark else DuoRedTextLight

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("duolingo_lesson_view"),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // Top Duolingo Bar: 'X' Close, Glossy Green Progress Bar, Clickable Hearts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { requestExit() },
                        modifier = Modifier.testTag("lesson_close_button")
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.lesson_close_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    DuoProgressBar(
                        progress = progress,
                        height = 16.dp,
                        fillColor = DuoGreen,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showHeartsDialog = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("lesson_hearts_button")
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Hearts",
                            tint = heartRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${heartsState.currentHearts}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = heartRed
                        )
                    }
                }

                if (isLessonFinished) {
                    // AUTHENTIC DUOLINGO LESSON COMPLETE SCREEN
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        MascotCharacter(
                            costumeId = userProfile.equippedCostumeId,
                            speechBubbleText = "Incredible rhythm! You nailed it!",
                            size = 138.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Lesson complete!",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp
                            ),
                            color = if (isDark) DuoGoldTextDark else DuoGoldTextLight
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "You mastered ${node.title}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // 3 Chunky Duolingo Reward Cards (XP / Gems / Heart)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DuoRewardCard(
                                title = "TOTAL XP",
                                value = "+${node.xpReward}",
                                accent = DuoGold,
                                icon = {
                                    Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            DuoRewardCard(
                                title = "GEMS",
                                value = "+15",
                                accent = DuoBlue,
                                icon = {
                                    Icon(Icons.Default.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            DuoRewardCard(
                                title = "HEARTS",
                                value = "+1",
                                accent = DuoRed,
                                icon = {
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(34.dp))

                        DuoButton(
                            onClick = onClose,
                            containerColor = DuoGreen,
                            lipColor = DuoGreenLip,
                            contentColor = Color.White,
                            height = 54.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("duolingo_finish_button")
                        ) {
                            Text("CONTINUE", fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                } else if (currentExercise != null) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))

                        when (currentExercise) {
                            is Exercise.Intro -> {
                                DuoBadge(
                                    text = "New Character",
                                    backgroundColor = DuoBlue,
                                    contentColor = Color.White,
                                    modifier = Modifier.align(Alignment.Start)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentExercise.explanation,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                DuoCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    containerColor = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
                                    lipHeight = 5.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = currentExercise.character.char.toString(),
                                            fontSize = 84.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = currentExercise.character.code,
                                            fontSize = 38.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 4.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Rhythm: ${currentExercise.character.phonetic}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (isDark) DuoGreenTextDark else DuoGreenTextLight
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentExercise.character.mnemonic,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))

                                        MorseWaveformVisualizer(
                                            isPlaying = isPlayingAudio,
                                            isToneActive = isLampLit,
                                            height = 56.dp
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        DuoButton(
                                            onClick = { viewModel.playMorseString(currentExercise.character.code) },
                                            containerColor = DuoBlue,
                                            lipColor = DuoBlueLip,
                                            height = 48.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("LISTEN TO RHYTHM", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                                        }
                                    }
                                }
                            }

                            is Exercise.ListenChoice -> {
                                Text(
                                    text = currentExercise.prompt,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                MorseWaveformVisualizer(
                                    isPlaying = isPlayingAudio,
                                    isToneActive = isLampLit,
                                    height = 72.dp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                DuoButton(
                                    onClick = { viewModel.playMorseString(currentExercise.morseCode) },
                                    containerColor = DuoBlue,
                                    lipColor = DuoBlueLip,
                                    height = 54.dp,
                                    modifier = Modifier.fillMaxWidth(0.76f)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("PLAY SOUND", fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    currentExercise.options.take(2).forEach { opt ->
                                        OptionTile(
                                            option = opt,
                                            isSelected = selectedOption == opt,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = opt.equals(currentExercise.targetChar.toString(), ignoreCase = true),
                                            onClick = { submitAnswer(opt, currentExercise.targetChar.toString()) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    currentExercise.options.drop(2).take(2).forEach { opt ->
                                        OptionTile(
                                            option = opt,
                                            isSelected = selectedOption == opt,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = opt.equals(currentExercise.targetChar.toString(), ignoreCase = true),
                                            onClick = { submitAnswer(opt, currentExercise.targetChar.toString()) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            is Exercise.FlashChoice -> {
                                Text(
                                    text = currentExercise.prompt,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                SignalLamp(isLit = isLampLit, size = 86.dp)

                                Spacer(modifier = Modifier.height(12.dp))

                                MorseWaveformVisualizer(
                                    isPlaying = isPlayingAudio,
                                    isToneActive = isLampLit,
                                    height = 50.dp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                DuoButton(
                                    onClick = { viewModel.playMorseString(currentExercise.morseCode) },
                                    containerColor = DuoBlue,
                                    lipColor = DuoBlueLip,
                                    height = 48.dp
                                ) {
                                    Text("REPLAY FLASH", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    currentExercise.options.take(2).forEach { opt ->
                                        OptionTile(
                                            option = opt,
                                            isSelected = selectedOption == opt,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = opt.equals(currentExercise.targetChar.toString(), ignoreCase = true),
                                            onClick = { submitAnswer(opt, currentExercise.targetChar.toString()) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    currentExercise.options.drop(2).take(2).forEach { opt ->
                                        OptionTile(
                                            option = opt,
                                            isSelected = selectedOption == opt,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = opt.equals(currentExercise.targetChar.toString(), ignoreCase = true),
                                            onClick = { submitAnswer(opt, currentExercise.targetChar.toString()) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            is Exercise.ShortLong -> {
                                var showSquares by remember(exerciseIndex) { mutableStateOf(false) }

                                Text(
                                    text = if (!showSquares) currentExercise.prompt else "Was the sound short or long?",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                SignalLamp(isLit = isLampLit, size = 86.dp)

                                Spacer(modifier = Modifier.height(12.dp))

                                MorseWaveformVisualizer(
                                    isPlaying = isPlayingAudio,
                                    isToneActive = isLampLit,
                                    height = 56.dp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                DuoButton(
                                    onClick = {
                                        viewModel.playMorseString(if (currentExercise.isLong) "-" else ".")
                                    },
                                    containerColor = DuoBlue,
                                    lipColor = DuoBlueLip,
                                    height = 48.dp
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("LISTEN AGAIN", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                if (!showSquares) {
                                    DuoButton(
                                        onClick = { showSquares = true },
                                        containerColor = DuoGreen,
                                        lipColor = DuoGreenLip,
                                        height = 54.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("short_long_next_button")
                                    ) {
                                        Text("NEXT", fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        val isShortSelected = selectedOption == "short"
                                        val isLongSelected = selectedOption == "long"

                                        OptionTile(
                                            option = "•\nSHORT",
                                            isSelected = isShortSelected,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = !currentExercise.isLong,
                                            onClick = {
                                                submitAnswer("short", if (currentExercise.isLong) "long" else "short")
                                            },
                                            height = 128.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("short_square")
                                        )

                                        OptionTile(
                                            option = "—\nLONG",
                                            isSelected = isLongSelected,
                                            isAnswerChecked = isAnswerCorrect != null,
                                            isCorrect = currentExercise.isLong,
                                            onClick = {
                                                submitAnswer("long", if (currentExercise.isLong) "long" else "short")
                                            },
                                            height = 128.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("long_square")
                                        )
                                    }
                                }
                            }

                            is Exercise.KeyInput -> {
                                Text(
                                    text = currentExercise.prompt,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .size(82.dp)
                                        .clip(CircleShape)
                                        .background(DuoBlue)
                                        .border(3.dp, DuoBlueLip, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentExercise.targetChar.toString(),
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                DuoCard(
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
                                    lipHeight = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (userKeyedInput.isEmpty()) "Tap SHORT / LONG below" else userKeyedInput,
                                            fontSize = if (userKeyedInput.isEmpty()) 15.sp else 28.sp,
                                            fontFamily = if (userKeyedInput.isEmpty()) MaterialTheme.typography.bodyMedium.fontFamily else JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (userKeyedInput.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                ShortLongKeypad(
                                    morsePlayer = viewModel.morsePlayer,
                                    wpm = userProfile.wpmSetting,
                                    frequencyHz = userProfile.toneHzSetting,
                                    onSymbolAdded = { symbol ->
                                        userKeyedInput += symbol
                                        if (isAnswerCorrect == null && userKeyedInput == currentExercise.expectedMorse) {
                                            isAnswerCorrect = true
                                            viewModel.onCorrectAnswer()
                                        } else if (isAnswerCorrect == null && userKeyedInput.length >= currentExercise.expectedMorse.length && userKeyedInput != currentExercise.expectedMorse) {
                                            isAnswerCorrect = false
                                            viewModel.onWrongAnswer()
                                        }
                                    }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                DuoOutlinedButton(
                                    onClick = { userKeyedInput = "" },
                                    height = 46.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("CLEAR INPUT", fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(150.dp))
                    }
                }
            }

            // FULL-BLEED AUTHENTIC DUOLINGO BOTTOM ACTION / FEEDBACK BAR
            if (!isLessonFinished && currentExercise is Exercise.Intro) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .border(
                            width = 1.dp,
                            color = if (isDark) DuoDarkBorder else DuoLightBorder
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    DuoButton(
                        onClick = { advanceExercise() },
                        containerColor = DuoGreen,
                        lipColor = DuoGreenLip,
                        height = 52.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CONTINUE", fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                    }
                }
            }

            AnimatedVisibility(
                visible = !isLessonFinished && isAnswerCorrect != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                ),
                exit = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                val isCorrect = isAnswerCorrect == true
                val drawerBg = if (isCorrect) {
                    if (isDark) DuoGreenSoftDark else DuoGreenSoftLight
                } else {
                    if (isDark) DuoRedSoftDark else DuoRedSoftLight
                }
                val titleColor = if (isCorrect) {
                    if (isDark) DuoGreenTextDark else Color(0xFF216600)
                } else {
                    if (isDark) DuoRedTextDark else Color(0xFF991B1B)
                }
                val badgeBg = if (isCorrect) DuoGreen else DuoRed

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(drawerBg)
                        .border(1.dp, badgeBg.copy(alpha = 0.35f))
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isCorrect) "Nicely done!" else "Correct solution:",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = titleColor
                            )
                            if (!isCorrect) {
                                val solution = when (val ex = currentExercise) {
                                    is Exercise.ListenChoice -> "${ex.targetChar} (${ex.morseCode})"
                                    is Exercise.FlashChoice -> "${ex.targetChar} (${ex.morseCode})"
                                    is Exercise.KeyInput -> "${ex.targetChar} (${ex.expectedMorse})"
                                    is Exercise.ShortLong -> if (ex.isLong) "LONG (—)" else "SHORT (•)"
                                    else -> ""
                                }
                                Text(
                                    text = solution,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = titleColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DuoButton(
                        onClick = { advanceExercise() },
                        containerColor = if (isCorrect) DuoGreen else DuoRed,
                        lipColor = if (isCorrect) DuoGreenLip else DuoRedLip,
                        contentColor = Color.White,
                        height = 52.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("duolingo_continue_button")
                    ) {
                        Text(
                            text = if (isCorrect) "CONTINUE" else "GOT IT",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }

        // DUOLINGO-STYLE EXIT CONFIRMATION DIALOG
        if (showExitConfirmDialog) {
            Dialog(
                onDismissRequest = { showExitConfirmDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                DuoDialogSurface(
                    accentBorder = DuoRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .testTag("lesson_exit_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MascotCharacter(
                            costumeId = userProfile.equippedCostumeId,
                            size = 92.dp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(R.string.lesson_exit_title),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.lesson_exit_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        DuoButton(
                            onClick = { showExitConfirmDialog = false },
                            containerColor = DuoBlue,
                            lipColor = DuoBlueLip,
                            contentColor = Color.White,
                            height = 52.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_exit_keep_learning_button")
                        ) {
                            Text(
                                text = stringResource(R.string.lesson_exit_keep_learning),
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = {
                                showExitConfirmDialog = false
                                onClose()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("lesson_exit_confirm_button")
                        ) {
                            Text(
                                text = stringResource(R.string.lesson_exit_confirm),
                                fontWeight = FontWeight.Black,
                                color = if (isDark) DuoRedTextDark else DuoRedTextLight,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }
        }

        if (showHeartsDialog) {
            HeartsDialog(
                state = heartsState,
                gems = userProfile.gems,
                outOfHeartsWarning = heartsState.isEmpty,
                onBuyRefill = {
                    val ok = viewModel.refillHeartsWithGems()
                    if (ok) showHeartsDialog = false
                },
                onDismiss = {
                    showHeartsDialog = false
                    if (heartsState.isEmpty) {
                        onClose()
                    }
                }
            )
        }
    }
}

@Composable
private fun DuoRewardCard(
    title: String,
    value: String,
    accent: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val lip = duoLipColor(accent)
    val innerBg = if (isDark) DuoDarkSurface else DuoLightSurface
    val textColor = accent.readableAccent(isDark)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(lip)
            .padding(bottom = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(accent)
                .padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                ),
                color = Color.White,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(innerBg)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        icon()
                    }
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionTile(
    option: String,
    isSelected: Boolean,
    isAnswerChecked: Boolean,
    isCorrect: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 76.dp
) {
    val isDark = isSystemInDarkTheme()
    val borderColor = when {
        isAnswerChecked && isCorrect -> DuoGreen
        isAnswerChecked && isSelected && !isCorrect -> DuoRed
        isSelected -> DuoBlue
        isDark -> DuoDarkBorder
        else -> DuoLightBorder
    }
    val lipColor = when {
        isAnswerChecked && isCorrect -> DuoGreenLip
        isAnswerChecked && isSelected && !isCorrect -> DuoRedLip
        isSelected -> DuoBlueLip
        isDark -> Color(0xFF0E171B)
        else -> DuoLightLip
    }
    val backgroundColor = when {
        isAnswerChecked && isCorrect -> if (isDark) DuoGreenSoftDark else DuoGreenSoftLight
        isAnswerChecked && isSelected && !isCorrect -> if (isDark) DuoRedSoftDark else DuoRedSoftLight
        isSelected -> if (isDark) DuoBlueSoftDark else DuoBlueSoftLight
        isDark -> DuoDarkSurface
        else -> DuoLightSurface
    }
    val textColor = when {
        isAnswerChecked && isCorrect -> if (isDark) DuoGreenTextDark else Color(0xFF216600)
        isAnswerChecked && isSelected && !isCorrect -> if (isDark) DuoRedTextDark else Color(0xFF991B1B)
        isSelected -> if (isDark) DuoBlueTextDark else DuoBlueTextLight
        else -> MaterialTheme.colorScheme.onSurface
    }

    val tileInteraction = remember { MutableInteractionSource() }
    val isPressed by tileInteraction.collectIsPressedAsState()
    val lipHeight = 4.dp
    val pressY by animateDpAsState(
        targetValue = if (isPressed && !isAnswerChecked) lipHeight else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "option_tile_press"
    )
    val tileShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .clickable(
                interactionSource = tileInteraction,
                indication = null,
                enabled = !isAnswerChecked,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(tileShape)
                .background(lipColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressY)
                .clip(tileShape)
                .background(backgroundColor)
                .border(BorderStroke(2.dp, borderColor), tileShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option,
                fontSize = if (option.length <= 2) 26.sp else 20.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}
