package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MorsePathData
import com.example.data.PathNode
import com.example.ui.MorseViewModel
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoOutlinedButton
import com.example.ui.components.DuoStatPill
import com.example.ui.components.DuolingoLessonView
import com.example.ui.components.DuolingoNode
import com.example.ui.components.HeartsDialog
import com.example.ui.components.MascotCharacter
import com.example.ui.components.NodeState
import com.example.ui.components.StreakDetailsDialog
import com.example.ui.components.deepenForWhiteText
import com.example.ui.components.duoLipColor
import com.example.ui.components.readableAccent
import com.example.ui.theme.DuoBlue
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
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightSurface
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedTextDark
import com.example.ui.theme.DuoRedTextLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.sin

/**
 * Full Duolingo-style learning path screen with chunky top stat pills,
 * 3D-lipped unit banners, winding serpentine lesson nodes, and tactile bottom sheets.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonsScreen(
    viewModel: MorseViewModel,
    onLessonActiveChanged: (Boolean) -> Unit = {}
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val streakState by viewModel.streakDisplayState.collectAsState()
    val heartsState by viewModel.heartsState.collectAsState()
    val isDark = isSystemInDarkTheme()
    val allNodes = MorsePathData.NODES

    var previewNode by remember { mutableStateOf<PathNode?>(null) }
    var activeLessonNode by remember { mutableStateOf<PathNode?>(null) }
    var selectedGuidebookUnit by remember { mutableStateOf<Int?>(null) }
    var showStreakDetails by remember { mutableStateOf(false) }
    var showHeartsDialog by remember { mutableStateOf(false) }
    var outOfHeartsPrompt by remember { mutableStateOf(false) }

    LaunchedEffect(activeLessonNode) {
        onLessonActiveChanged(activeLessonNode != null)
    }

    val previewSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val guidebookSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val nodesByUnit = remember(allNodes) {
        allNodes.groupBy { it.unitNumber }
    }

    val firstUncompletedIndex = allNodes.indexOfFirst { !userProfile.completedLessonIds.contains(it.id) }
    val activeIndex = if (firstUncompletedIndex == -1) allNodes.size - 1 else firstUncompletedIndex

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("duolingo_lessons_screen")
        ) {
            // TOP DUOLINGO STATS BAR (Streak, Gems, Level, Hearts)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Streak Pill
                val streakAccent = Color(streakState.fireTier.midColorHex)
                val streakTextColor = streakAccent.readableAccent(isDark)
                DuoStatPill(
                    accentColor = streakAccent,
                    onClick = { showStreakDetails = true },
                    modifier = Modifier
                        .weight(0.84f)
                        .testTag("daily_streak_pill")
                ) {
                    AnimatedStreakFlame(
                        tier = streakState.fireTier,
                        size = 18.dp,
                        isActive = streakState.isLitToday,
                        isAtRisk = streakState.isAtRisk
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${streakState.activeCount}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = streakTextColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Gems Pill
                val gemsColor = if (isDark) DuoBlueTextDark else DuoBlueTextLight
                DuoStatPill(
                    accentColor = DuoBlue,
                    modifier = Modifier.weight(1.06f)
                ) {
                    Icon(
                        Icons.Default.Diamond,
                        contentDescription = "Gems",
                        tint = gemsColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${userProfile.gems}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = gemsColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Level Pill
                val levelColor = if (isDark) DuoGoldTextDark else DuoGoldTextLight
                DuoStatPill(
                    accentColor = DuoGold,
                    modifier = Modifier.weight(1.26f)
                ) {
                    Icon(
                        Icons.Default.MilitaryTech,
                        contentDescription = "Level",
                        tint = levelColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Lvl ${userProfile.level}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = levelColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Hearts Pill
                val heartColor = if (isDark) DuoRedTextDark else DuoRedTextLight
                DuoStatPill(
                    accentColor = DuoRed,
                    onClick = {
                        outOfHeartsPrompt = false
                        showHeartsDialog = true
                    },
                    modifier = Modifier
                        .weight(0.84f)
                        .testTag("hearts_pill")
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Hearts",
                        tint = heartColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${heartsState.currentHearts}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = heartColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // WINDING SERPENTINE LEARNING PATH
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cheerful Dash & Dot Coach Banner
                item(key = "top_mascot_stage") {
                    Spacer(modifier = Modifier.height(6.dp))
                    DuoCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MascotCharacter(
                                costumeId = userProfile.equippedCostumeId,
                                size = 76.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DASH & DOT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap the active circle to start your next Morse lesson!",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                nodesByUnit.forEach { (unitNumber, unitNodes) ->
                    val rawUnitColor = Color(unitNodes.first().unitColorHex)
                    val unitFaceColor = rawUnitColor.deepenForWhiteText()
                    val unitLipColor = duoLipColor(unitFaceColor)

                    // CHUNKY 3D UNIT HEADER BANNER
                    item(key = "unit_header_$unitNumber") {
                        Spacer(modifier = Modifier.height(20.dp))
                        DuoCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unit_banner_$unitNumber"),
                            shape = RoundedCornerShape(20.dp),
                            containerColor = unitFaceColor,
                            borderColor = unitFaceColor,
                            lipColor = unitLipColor,
                            borderWidth = 0.dp,
                            lipHeight = 5.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = unitNodes.first().unitTitle.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = unitNodes.first().subtitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                DuoButton(
                                    onClick = { selectedGuidebookUnit = unitNumber },
                                    containerColor = unitFaceColor,
                                    lipColor = Color(0xFF0A1419).copy(alpha = 0.34f),
                                    contentColor = Color.White,
                                    height = 42.dp,
                                    lipHeight = 3.dp,
                                    cornerRadius = 14.dp,
                                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.45f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.MenuBook,
                                        contentDescription = "Guidebook",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Guide",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(22.dp))
                    }

                    // SERPENTINE CIRCULAR NODES
                    itemsIndexed(unitNodes) { _, node ->
                        val globalIndex = allNodes.indexOf(node)
                        val state = when {
                            userProfile.completedLessonIds.contains(node.id) -> NodeState.COMPLETED
                            globalIndex == activeIndex -> NodeState.ACTIVE
                            else -> NodeState.LOCKED
                        }

                        val curveAngle = (globalIndex * 1.15f)
                        val xOffsetDp = (sin(curveAngle) * 62f).dp

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(x = xOffsetDp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DuolingoNode(
                                node = node,
                                state = state,
                                onClick = { previewNode = node }
                            )

                            if (globalIndex < allNodes.size - 1) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    repeat(3) {
                                        Box(
                                            modifier = Modifier
                                                .padding(vertical = 2.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (state == NodeState.COMPLETED) DuoGreen
                                                    else if (isDark) DuoDarkBorder
                                                    else DuoLightBorder
                                                )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            } else {
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(112.dp))
                }
            }
        }

        // LESSON PREVIEW BOTTOM SHEET
        previewNode?.let { node ->
            val isCompleted = userProfile.completedLessonIds.contains(node.id)
            val sheetBg = if (isDark) DuoDarkSurface else DuoLightSurface

            ModalBottomSheet(
                onDismissRequest = { previewNode = null },
                sheetState = previewSheetState,
                containerColor = sheetBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        speechBubbleText = if (isCompleted) "Ready to practice ${node.title}?" else "Let's learn ${node.title}!",
                        size = 108.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                    )

                    Text(
                        text = node.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        node.characters.forEach { ch ->
                            DuoCard(
                                onClick = { viewModel.playMorseString(ch.code) },
                                shape = RoundedCornerShape(14.dp),
                                containerColor = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
                                lipHeight = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${ch.char} ",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = ch.code,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    DuoButton(
                        onClick = {
                            if (heartsState.isEmpty) {
                                previewNode = null
                                outOfHeartsPrompt = true
                                showHeartsDialog = true
                            } else {
                                val target = previewNode
                                previewNode = null
                                activeLessonNode = target
                            }
                        },
                        containerColor = DuoGreen,
                        lipColor = DuoGreenLip,
                        contentColor = Color.White,
                        height = 54.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_lesson_button")
                    ) {
                        Text(
                            text = if (isCompleted) "PRACTICE +${node.xpReward} XP • +15 💎" else "START +${node.xpReward} XP • +15 💎",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // FULL-SCREEN DUOLINGO LESSON
        AnimatedVisibility(
            visible = activeLessonNode != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            activeLessonNode?.let { node ->
                DuolingoLessonView(
                    node = node,
                    viewModel = viewModel,
                    onClose = { activeLessonNode = null },
                    onCompleted = {}
                )
            }
        }

        // UNIT GUIDEBOOK SHEET
        selectedGuidebookUnit?.let { guidebookUnit ->
            val unitNodes = nodesByUnit[guidebookUnit] ?: emptyList()
            val unitChars = unitNodes.flatMap { it.characters }.distinctBy { it.char }
            val sheetBg = if (isDark) DuoDarkSurface else DuoLightSurface

            ModalBottomSheet(
                onDismissRequest = { selectedGuidebookUnit = null },
                sheetState = guidebookSheetState,
                containerColor = sheetBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Unit $selectedGuidebookUnit Guidebook",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap any speaker to hear its exact Morse rhythm:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    unitChars.forEach { morseChar ->
                        DuoCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            containerColor = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant,
                            lipHeight = 3.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(DuoBlue)
                                        .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = morseChar.char.toString(),
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = morseChar.code,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 2.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${morseChar.phonetic} • ${morseChar.mnemonic}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(onClick = { viewModel.playMorseString(morseChar.code) }) {
                                    Icon(
                                        Icons.Default.VolumeUp,
                                        contentDescription = "Play sound",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    DuoOutlinedButton(
                        onClick = { selectedGuidebookUnit = null },
                        accentColor = DuoBlue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("GOT IT", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        if (showStreakDetails) {
            StreakDetailsDialog(
                state = streakState,
                onDismiss = { showStreakDetails = false }
            )
        }

        if (showHeartsDialog) {
            HeartsDialog(
                state = heartsState,
                gems = userProfile.gems,
                outOfHeartsWarning = outOfHeartsPrompt,
                onBuyRefill = {
                    val ok = viewModel.refillHeartsWithGems()
                    if (ok) outOfHeartsPrompt = false
                },
                onDismiss = {
                    showHeartsDialog = false
                    outOfHeartsPrompt = false
                }
            )
        }
    }
}
