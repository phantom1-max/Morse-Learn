package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.ui.MorseViewModel
import com.example.ui.components.SignalLamp
import com.example.ui.components.TelegraphKey

data class QuizQuestion(
    val targetChar: Char,
    val morseCode: String,
    val options: List<String>
)

@Composable
fun QuizScreen(viewModel: MorseViewModel) {
    var quizMode by remember { mutableIntStateOf(0) } // 0 = Audio Decode, 1 = Flash Decode, 2 = Key Transmit
    var questionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    val isLampLit by viewModel.isLampLit.collectAsState()
    val isPlaying by viewModel.isPlayingAudio.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    // Generate questions from Morse Alphabet
    val alphabet = ('A'..'Z').toList()
    val questions = remember(quizMode) {
        val shuffled = alphabet.shuffled().take(10)
        shuffled.map { ch ->
            val correct = ch.toString()
            val wrong = alphabet.filter { it != ch }.shuffled().take(3).map { it.toString() }
            val options = (wrong + correct).shuffled()
            QuizQuestion(ch, MorseEngine.CHAR_TO_MORSE[ch] ?: "", options)
        }
    }

    val currentQuestion = questions.getOrNull(questionIndex)
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswerCorrect by remember { mutableStateOf<Boolean?>(null) }
    var userKeyedMorse by remember { mutableStateOf("") }

    // Auto-play sound or flash on question load
    LaunchedEffect(questionIndex, quizMode) {
        selectedOption = null
        isAnswerCorrect = null
        userKeyedMorse = ""
        currentQuestion?.let {
            if (quizMode == 0 || quizMode == 1) {
                viewModel.playMorseString(it.morseCode)
            }
        }
    }

    fun handleAnswer(answer: String) {
        if (selectedOption != null || currentQuestion == null) return
        selectedOption = answer
        val correct = answer.equals(currentQuestion.targetChar.toString(), ignoreCase = true)
        isAnswerCorrect = correct
        if (correct) {
            score++
        }
    }

    fun nextQuestion() {
        if (questionIndex + 1 < questions.size) {
            questionIndex++
        } else {
            isQuizCompleted = true
            val modeLabel = when (quizMode) {
                0 -> "receive"
                1 -> "receive"
                else -> "transmit"
            }
            viewModel.recordQuizCompletion(modeLabel, score, questions.size)
        }
    }

    fun restartQuiz() {
        questionIndex = 0
        score = 0
        isQuizCompleted = false
        selectedOption = null
        isAnswerCorrect = null
        userKeyedMorse = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("quiz_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode Selector Tab Row
        TabRow(
            selectedTabIndex = quizMode,
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
        ) {
            Tab(selected = quizMode == 0, onClick = { quizMode = 0; restartQuiz() }, text = { Text("Audio Decode") })
            Tab(selected = quizMode == 1, onClick = { quizMode = 1; restartQuiz() }, text = { Text("Visual Flash") })
            Tab(selected = quizMode == 2, onClick = { quizMode = 2; restartQuiz() }, text = { Text("Key Transmit") })
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isQuizCompleted) {
            // QUIZ COMPLETION SUMMARY
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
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
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "CHALLENGE COMPLETE!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Score: $score / ${questions.size} (${(score * 100) / questions.size}% accuracy)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "+${score * 15} XP Earned • Cloud Progress Synced",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { restartQuiz() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("restart_quiz_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retake Challenge")
                    }
                }
            }
        } else if (currentQuestion != null) {
            // ACTIVE QUIZ QUESTION
            // Progress Bar & Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${questionIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score: $score",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Question Presenter Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (quizMode == 1) {
                        // Visual Flash Mode
                        SignalLamp(isLit = isLampLit, size = 110.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Watch the lantern pulses carefully!", style = MaterialTheme.typography.bodyMedium)
                    } else if (quizMode == 0) {
                        // Audio Decode Mode
                        SignalLamp(isLit = isLampLit, size = 80.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Listen to the tone rhythm!", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        // Key Transmit Mode
                        Text("Transmit the Morse code for:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentQuestion.targetChar.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (quizMode != 2) {
                        Button(
                            onClick = { viewModel.playMorseString(currentQuestion.morseCode) },
                            modifier = Modifier.testTag("replay_quiz_audio_button")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Replay Signal")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (quizMode != 2) {
                // Multiple Choice Answers
                Text(
                    text = "Which character was transmitted?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentQuestion.options.forEach { option ->
                        val isSelected = selectedOption == option
                        val isCorrectOption = option.equals(currentQuestion.targetChar.toString(), ignoreCase = true)
                        val buttonColor = if (selectedOption != null) {
                            if (isCorrectOption) Color(0xFF2E7D32)
                            else if (isSelected) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }

                        Button(
                            onClick = { handleAnswer(option) },
                            enabled = selectedOption == null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonColor,
                                contentColor = if (selectedOption != null && (isCorrectOption || isSelected)) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_option_$option")
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            } else {
                // Key Transmit Mode with Interactive Telegraph Key
                TelegraphKey(
                    morsePlayer = viewModel.morsePlayer,
                    frequencyHz = userProfile.toneHzSetting,
                    wpm = userProfile.wpmSetting,
                    onMorseUpdated = { morse, _ ->
                        userKeyedMorse = morse
                        if (morse.trim() == currentQuestion.morseCode) {
                            handleAnswer(currentQuestion.targetChar.toString())
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Expected Morse: \"${currentQuestion.morseCode}\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Next Question Action Bar
            if (selectedOption != null) {
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isAnswerCorrect == true) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isAnswerCorrect == true) "Correct! +15 XP" else "Incorrect!",
                                fontWeight = FontWeight.Bold,
                                color = if (isAnswerCorrect == true) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Text(
                                text = "${currentQuestion.targetChar} = ${currentQuestion.morseCode}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = Color.Black.copy(alpha = 0.7f)
                            )
                        }

                        Button(
                            onClick = { nextQuestion() },
                            modifier = Modifier.testTag("next_quiz_question_button")
                        ) {
                            Text(if (questionIndex + 1 < questions.size) "Next" else "View Results")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
