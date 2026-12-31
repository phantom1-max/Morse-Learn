package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Exercise
import com.example.data.PathNode
import com.example.morse.MorseEngine
import com.example.ui.MorseViewModel
import kotlinx.coroutines.launch

/**
 * Duolingo-style interactive lesson experience with smooth progress bar,
 * bite-sized exercises, immediate feedback drawers, and completion rewards.
 */
@Composable
fun DuolingoLessonView(
    node: PathNode,
    viewModel: MorseViewModel,
    onClose: () -> Unit,
    onCompleted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswerCorrect by remember { mutableStateOf<Boolean?>(null) }
    var userKeyedInput by remember { mutableStateOf("") }
    var isLessonFinished by remember { mutableStateOf(false) }
    var lives by remember { mutableIntStateOf(5) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }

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

    val progress by animateFloatAsState(
        targetValue = if (exercises.isEmpty()) 0f else (exerciseIndex + 1).toFloat() / exercises.size,
        label = "lesson_progress"
    )

    // Play sound/flash automatically when entering exercise
    LaunchedEffect(exerciseIndex) {
        viewModel.stopAudio()
        selectedOption = null
        isAnswerCorrect = null
        userKeyedInput = ""

        when (val ex = currentExercise) {
            is Exercise.Intro -> {
                viewModel.playMorseString(ex.character.code)
            }
            is Exercise.ListenChoice -> {
                viewModel.playMorseString(ex.morseCode)
            }
            is Exercise.FlashChoice -> {
                viewModel.playMorseString(ex.morseCode)
            }
            is Exercise.ShortLong -> {
                viewModel.playMorseString(if (ex.isLong) "-" else ".")
            }
            else -> {}
        }
    }

    fun submitAnswer(choice: String, expected: String) {
        selectedOption = choice
        val correct = choice.equals(expected, ignoreCase = true)
        isAnswerCorrect = correct
        if (!correct && lives > 1) {
            lives--
        }
    }

    fun advanceExercise() {
        if (exerciseIndex + 1 < exercises.size) {
            exerciseIndex++
        } else {
            isLessonFinished = true
            viewModel.completePathNode(node)
            onCompleted()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("duolingo_lesson_view"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Top Duolingo Bar: 'X' button, Green Progress Bar, Hearts Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { requestExit() },
                    modifier = Modifier.testTag("lesson_close_button")
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.lesson_close_description),
                        modifier = Modifier.size(24.dp)
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp)),
                    color = Color(0xFF58CC02), // Duolingo green
                    trackColor = Color(0xFFE5E5E5)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Lives",
                        tint = Color(0xFFFF4B4B), // Duolingo heart red
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$lives",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFF4B4B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLessonFinished) {
                // LESSON FINISHED CELEBRATION
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        speechBubbleText = "Incredible rhythm! You nailed it!",
                        size = 130.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "LESSON COMPLETE!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF58CC02)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "You mastered ${node.title}!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFC800).copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFFC800))
                    ) {
                        Text(
                            text = "+${node.xpReward} XP GAINED • +15 💎 GEMS",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFD48800),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF58CC02)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("duolingo_finish_button")
                    ) {
                        Text("CONTINUE", fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            } else if (currentExercise != null) {
                // ACTIVE EXERCISE
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentExercise) {
                        is Exercise.Intro -> {
                            Text(
                                text = "New Character Alert!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentExercise.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Large 3D Character Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = currentExercise.character.char.toString(),
                                        fontSize = 80.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentExercise.character.code,
                                        fontSize = 36.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 4.sp,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Rhythm: ${currentExercise.character.phonetic}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Mnemonic: ${currentExercise.character.mnemonic}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    MorseWaveformVisualizer(
                                        isPlaying = isPlayingAudio,
                                        isToneActive = isLampLit,
                                        height = 56.dp
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = { viewModel.playMorseString(currentExercise.character.code) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Listen to Rhythm")
                                    }
                                }
                            }
                        }

                        is Exercise.ListenChoice -> {
                            Text(
                                text = currentExercise.prompt,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            MorseWaveformVisualizer(
                                isPlaying = isPlayingAudio,
                                isToneActive = isLampLit,
                                height = 74.dp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { viewModel.playMorseString(currentExercise.morseCode) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Play Morse Sound")
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // 2x2 grid of chunky option tiles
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
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            SignalLamp(isLit = isLampLit, size = 86.dp)

                            Spacer(modifier = Modifier.height(12.dp))

                            MorseWaveformVisualizer(
                                isPlaying = isPlayingAudio,
                                isToneActive = isLampLit,
                                height = 52.dp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { viewModel.playMorseString(currentExercise.morseCode) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Replay Signal Lamp Flash")
                            }

                            Spacer(modifier = Modifier.height(18.dp))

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
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            SignalLamp(isLit = isLampLit, size = 86.dp)

                            Spacer(modifier = Modifier.height(12.dp))

                            MorseWaveformVisualizer(
                                isPlaying = isPlayingAudio,
                                isToneActive = isLampLit,
                                height = 58.dp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    viewModel.playMorseString(if (currentExercise.isLong) "-" else ".")
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen Again")
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            if (!showSquares) {
                                Button(
                                    onClick = { showSquares = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF58CC02)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("short_long_next_button")
                                ) {
                                    Text("NEXT", fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    val isShortSelected = selectedOption == "short"
                                    val isLongSelected = selectedOption == "long"
                                    val isShortCorrect = isAnswerCorrect != null && !currentExercise.isLong
                                    val isShortWrong = isAnswerCorrect != null && isShortSelected && currentExercise.isLong
                                    val isLongCorrect = isAnswerCorrect != null && currentExercise.isLong
                                    val isLongWrong = isAnswerCorrect != null && isLongSelected && !currentExercise.isLong

                                    val shortTextColor = when {
                                        isShortCorrect -> Color(0xFF1B5E20)
                                        isShortWrong -> Color(0xFFB71C1C)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    val longTextColor = when {
                                        isLongCorrect -> Color(0xFF1B5E20)
                                        isLongWrong -> Color(0xFFB71C1C)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    // SHORT square
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(130.dp)
                                            .clickable(enabled = isAnswerCorrect == null) {
                                                selectedOption = "short"
                                                isAnswerCorrect = !currentExercise.isLong
                                            }
                                            .testTag("short_square"),
                                        shape = RoundedCornerShape(20.dp),
                                        color = when {
                                            isAnswerCorrect != null && !currentExercise.isLong -> Color(0xFFD7FFB8)
                                            isAnswerCorrect != null && isShortSelected && currentExercise.isLong -> Color(0xFFFFDFE0)
                                            isShortSelected -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            3.dp,
                                            when {
                                                isAnswerCorrect != null && !currentExercise.isLong -> Color(0xFF58CC02)
                                                isShortSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        ),
                                        shadowElevation = if (isAnswerCorrect != null) 6.dp else 4.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("•", fontSize = 36.sp, fontWeight = FontWeight.Black, color = shortTextColor)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "SHORT",
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 1.sp,
                                                    color = shortTextColor
                                                )
                                            }
                                        }
                                    }

                                    // LONG square
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(130.dp)
                                            .clickable(enabled = isAnswerCorrect == null) {
                                                selectedOption = "long"
                                                isAnswerCorrect = currentExercise.isLong
                                            }
                                            .testTag("long_square"),
                                        shape = RoundedCornerShape(20.dp),
                                        color = when {
                                            isAnswerCorrect != null && currentExercise.isLong -> Color(0xFFD7FFB8)
                                            isAnswerCorrect != null && isLongSelected && !currentExercise.isLong -> Color(0xFFFFDFE0)
                                            isLongSelected -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            3.dp,
                                            when {
                                                isAnswerCorrect != null && currentExercise.isLong -> Color(0xFF58CC02)
                                                isLongSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        ),
                                        shadowElevation = if (isAnswerCorrect != null) 6.dp else 4.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("—", fontSize = 36.sp, fontWeight = FontWeight.Black, color = longTextColor)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "LONG",
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 1.sp,
                                                    color = longTextColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is Exercise.KeyInput -> {
                            Text(
                                text = currentExercise.prompt,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentExercise.targetChar.toString(),
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Keyed output display
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            ) {
                                Text(
                                    text = if (userKeyedInput.isEmpty()) "Tap buttons below..." else userKeyedInput,
                                    fontSize = 24.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            ShortLongKeypad(
                                morsePlayer = viewModel.morsePlayer,
                                wpm = userProfile.wpmSetting,
                                frequencyHz = userProfile.toneHzSetting,
                                onSymbolAdded = { symbol ->
                                    userKeyedInput += symbol
                                    if (userKeyedInput == currentExercise.expectedMorse) {
                                        isAnswerCorrect = true
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { userKeyedInput = "" },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Clear Input")
                            }
                        }
                    }
                }

                // BOTTOM DUOLINGO DRAWER ON SUBMIT OR INTRO
                Spacer(modifier = Modifier.height(12.dp))

                if (currentExercise is Exercise.Intro) {
                    Button(
                        onClick = { advanceExercise() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF58CC02)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("CONTINUE", fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                } else if (isAnswerCorrect != null) {
                    val isCorrect = isAnswerCorrect == true
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) Color(0xFFD7FFB8) else Color(0xFFFFDFE0)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isCorrect) "NICELY DONE!" else "CORRECT SOLUTION:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = if (isCorrect) Color(0xFF58CC02) else Color(0xFFEA2B2B)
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
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFEA2B2B)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { advanceExercise() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCorrect) Color(0xFF58CC02) else Color(0xFFEA2B2B)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("duolingo_continue_button")
                            ) {
                                Text("CONTINUE", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        if (showExitConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showExitConfirmDialog = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                modifier = Modifier
                    .liquidGlass(
                        shape = RoundedCornerShape(28.dp),
                        glassAlpha = 0.45f
                    )
                    .testTag("lesson_exit_dialog"),
                icon = {
                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        size = 84.dp
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.lesson_exit_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.lesson_exit_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showExitConfirmDialog = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1CB0F6),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("lesson_exit_keep_learning_button")
                        ) {
                            Text(
                                text = stringResource(R.string.lesson_exit_keep_learning),
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                        TextButton(
                            onClick = {
                                showExitConfirmDialog = false
                                onClose()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFFF4B4B)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("lesson_exit_confirm_button")
                        ) {
                            Text(
                                text = stringResource(R.string.lesson_exit_confirm),
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            )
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
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isAnswerChecked && isCorrect -> Color(0xFF58CC02)
        isAnswerChecked && isSelected && !isCorrect -> Color(0xFFEA2B2B)
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val backgroundColor = when {
        isAnswerChecked && isCorrect -> Color(0xFFD7FFB8)
        isAnswerChecked && isSelected && !isCorrect -> Color(0xFFFFDFE0)
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }

    val textColor = when {
        isAnswerChecked && isCorrect -> Color(0xFF1B5E20)
        isAnswerChecked && isSelected && !isCorrect -> Color(0xFFB71C1C)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val tileInteraction = remember { MutableInteractionSource() }
    val tileShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .height(72.dp)
            .bouncyPressScale(tileInteraction, pressedScale = 0.93f)
            .let { mod ->
                if (isAnswerChecked && (isCorrect || isSelected)) {
                    mod
                        .clip(tileShape)
                        .background(backgroundColor)
                        .border(2.dp, borderColor, tileShape)
                } else {
                    mod.liquidGlass(
                        shape = tileShape,
                        tintColor = if (isSelected) MaterialTheme.colorScheme.primary else null,
                        accentBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else null
                    )
                }
            }
            .clickable(
                interactionSource = tileInteraction,
                indication = null,
                enabled = !isAnswerChecked,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = option,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
    }
}
