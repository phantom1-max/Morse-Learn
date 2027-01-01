package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.ui.MorseViewModel
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.SignalLamp
import com.example.ui.components.TelegraphKey
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurface
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenSoftDark
import com.example.ui.theme.DuoGreenSoftLight
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightLip
import com.example.ui.theme.DuoLightSurface
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedLip
import com.example.ui.theme.DuoRedSoftDark
import com.example.ui.theme.DuoRedSoftLight
import com.example.ui.theme.DuoRedTextDark
import com.example.ui.theme.JetBrainsMonoFontFamily

data class QuizQuestion(
    val targetChar: Char,
    val morseCode: String,
    val options: List<String>
)

@Composable
fun QuizScreen(viewModel: MorseViewModel) {
    val isDark = isSystemInDarkTheme()
    var quizMode by remember { mutableIntStateOf(0) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    val isLampLit by viewModel.isLampLit.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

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

    LaunchedEffect(questionIndex, quizMode) {
        selectedOption = null
        isAnswerCorrect = null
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
            viewModel.onCorrectAnswer()
        } else {
            viewModel.onWrongAnswer()
        }
    }

    fun nextQuestion() {
        if (questionIndex + 1 < questions.size) {
            questionIndex++
        } else {
            isQuizCompleted = true
            viewModel.playVictorySound()
            val modeLabel = if (quizMode == 2) "transmit" else "receive"
            viewModel.recordQuizCompletion(modeLabel, score, questions.size)
        }
    }

    fun restartQuiz() {
        questionIndex = 0
        score = 0
        isQuizCompleted = false
        selectedOption = null
        isAnswerCorrect = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("quiz_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TabRow(
            selectedTabIndex = quizMode,
            containerColor = if (isDark) DuoDarkSurface else DuoLightSurface,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, if (isDark) DuoDarkBorder else DuoLightBorder, RoundedCornerShape(14.dp))
        ) {
            Tab(selected = quizMode == 0, onClick = { quizMode = 0; restartQuiz() }, text = { Text("Audio", fontWeight = FontWeight.Black) })
            Tab(selected = quizMode == 1, onClick = { quizMode = 1; restartQuiz() }, text = { Text("Flash", fontWeight = FontWeight.Black) })
            Tab(selected = quizMode == 2, onClick = { quizMode = 2; restartQuiz() }, text = { Text("Key", fontWeight = FontWeight.Black) })
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isQuizCompleted) {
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
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.White)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("CHALLENGE COMPLETE!", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Score: $score / ${questions.size} (${(score * 100) / questions.size}%)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                    Text(
                        text = "+${score * 15} XP Earned",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    DuoButton(
                        onClick = { restartQuiz() },
                        containerColor = Color.White,
                        lipColor = Color(0xFFD6D6D6),
                        contentColor = Color(0xFF216600),
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("restart_quiz_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RETAKE CHALLENGE", fontWeight = FontWeight.Black)
                    }
                }
            }
        } else if (currentQuestion != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DuoProgressBar(
                    progress = (questionIndex + 1).toFloat() / questions.size,
                    fillColor = DuoGreen,
                    height = 14.dp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${questionIndex + 1}/${questions.size}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (quizMode == 1) {
                        SignalLamp(isLit = isLampLit, size = 110.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Watch the flash pattern!", style = MaterialTheme.typography.bodyMedium)
                    } else if (quizMode == 0) {
                        SignalLamp(isLit = isLampLit, size = 80.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Listen to the tone rhythm!", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Key the Morse code for:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(DuoBlue)
                                .border(3.dp, DuoBlueLip, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentQuestion.targetChar.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                        }
                    }

                    if (quizMode != 2) {
                        Spacer(modifier = Modifier.height(14.dp))
                        DuoButton(
                            onClick = { viewModel.playMorseString(currentQuestion.morseCode) },
                            containerColor = DuoBlue,
                            lipColor = DuoBlueLip,
                            height = 48.dp,
                            modifier = Modifier.testTag("replay_quiz_audio_button")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("REPLAY SIGNAL", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (quizMode != 2) {
                Text(
                    text = "Which character was sent?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQuestion.options.forEach { option ->
                        val isSelected = selectedOption == option
                        val isCorrectOption = option.equals(currentQuestion.targetChar.toString(), ignoreCase = true)
                        val container = when {
                            selectedOption != null && isCorrectOption -> DuoGreen
                            selectedOption != null && isSelected -> DuoRed
                            isDark -> DuoDarkSurface
                            else -> DuoLightSurface
                        }
                        val lip = when {
                            selectedOption != null && isCorrectOption -> DuoGreenLip
                            selectedOption != null && isSelected -> DuoRedLip
                            isDark -> Color(0xFF0E171B)
                            else -> DuoLightLip
                        }
                        val fg = when {
                            selectedOption != null && (isCorrectOption || isSelected) -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        DuoButton(
                            onClick = { handleAnswer(option) },
                            containerColor = container,
                            lipColor = lip,
                            contentColor = fg,
                            border = if (selectedOption == null) {
                                BorderStroke(2.dp, if (isDark) DuoDarkBorder else DuoLightBorder)
                            } else null,
                            height = 52.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$option")
                        ) {
                            Text(option, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            } else {
                TelegraphKey(
                    morsePlayer = viewModel.morsePlayer,
                    frequencyHz = userProfile.toneHzSetting,
                    wpm = userProfile.wpmSetting,
                    onMorseUpdated = { morse, _ ->
                        if (morse.trim() == currentQuestion.morseCode) {
                            handleAnswer(currentQuestion.targetChar.toString())
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Expected: ${currentQuestion.morseCode}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selectedOption != null) {
                Spacer(modifier = Modifier.height(16.dp))
                val isCorrect = isAnswerCorrect == true
                val feedbackBg = if (isCorrect) {
                    if (isDark) DuoGreenSoftDark else DuoGreenSoftLight
                } else {
                    if (isDark) DuoRedSoftDark else DuoRedSoftLight
                }
                val titleColor = if (isCorrect) {
                    if (isDark) DuoGreenTextDark else Color(0xFF216600)
                } else {
                    if (isDark) DuoRedTextDark else Color(0xFF991B1B)
                }

                DuoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = feedbackBg,
                    borderColor = if (isCorrect) DuoGreen else DuoRed,
                    lipColor = if (isCorrect) DuoGreenLip else DuoRedLip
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
                                text = if (isCorrect) "Correct! +15 XP" else "Incorrect! (-1 heart)",
                                fontWeight = FontWeight.Black,
                                color = titleColor
                            )
                            Text(
                                text = "${currentQuestion.targetChar} = ${currentQuestion.morseCode}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                                color = titleColor
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        DuoButton(
                            onClick = { nextQuestion() },
                            containerColor = if (isCorrect) DuoGreen else DuoRed,
                            lipColor = if (isCorrect) DuoGreenLip else DuoRedLip,
                            height = 44.dp,
                            lipHeight = 3.dp,
                            modifier = Modifier.testTag("next_quiz_question_button")
                        ) {
                            Text(
                                text = if (questionIndex + 1 < questions.size) "NEXT" else "RESULTS",
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
