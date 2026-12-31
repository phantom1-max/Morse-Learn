package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MorsePathData
import com.example.data.PathNode
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.MorseViewModel
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.DuolingoLessonView
import com.example.ui.components.DuolingoNode
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotCharacter
import com.example.ui.components.NodeState
import com.example.ui.components.StreakDetailsDialog
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.liquidGlass
import kotlin.math.sin

/**
 * Duolingo-style learning path screen with winding serpentine circular lesson nodes,
 * unit banner headers, streak counter, mascot character, and interactive bite-sized lesson modals.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonsScreen(
    viewModel: MorseViewModel,
    onLessonActiveChanged: (Boolean) -> Unit = {}
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val streakState by viewModel.streakDisplayState.collectAsState()
    val allNodes = MorsePathData.NODES

    var previewNode by remember { mutableStateOf<PathNode?>(null) }
    var activeLessonNode by remember { mutableStateOf<PathNode?>(null) }
    var selectedGuidebookUnit by remember { mutableStateOf<Int?>(null) }
    var showStreakDetails by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(activeLessonNode) {
        onLessonActiveChanged(activeLessonNode != null)
    }

    val previewSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val guidebookSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Group nodes by Unit
    val nodesByUnit = remember(allNodes) {
        allNodes.groupBy { it.unitNumber }
    }

    // Determine state of each node
    // The first uncompleted node is ACTIVE, prior are COMPLETED, subsequent are LOCKED
    val firstUncompletedIndex = allNodes.indexOfFirst { !userProfile.completedLessonIds.contains(it.id) }
    val activeIndex = if (firstUncompletedIndex == -1) allNodes.size - 1 else firstUncompletedIndex

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("duolingo_lessons_screen")
        ) {
            // TOP GLASS STATS PILL BAR (Streak, Gems, Level)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Animated Daily Streak Glass Pill (tap to inspect fire tiers & 7-day calendar)
                val streakInteraction = remember { MutableInteractionSource() }
                val streakColor = Color(streakState.fireTier.midColorHex)
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    tintColor = streakColor,
                    accentBorderColor = if (streakState.isLitToday) streakColor else Color(0xFFFFB74D).copy(alpha = 0.55f),
                    modifier = Modifier
                        .weight(1f)
                        .bouncyPressScale(streakInteraction, pressedScale = 0.90f)
                        .clickable(
                            interactionSource = streakInteraction,
                            indication = null
                        ) { showStreakDetails = true }
                        .testTag("daily_streak_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedStreakFlame(
                            tier = streakState.fireTier,
                            size = 24.dp,
                            isActive = streakState.isLitToday,
                            isAtRisk = streakState.isAtRisk
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${streakState.activeCount}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = streakColor
                        )
                    }
                }

                // Gems Glass Pill
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    tintColor = Color(0xFF1CB0F6),
                    accentBorderColor = Color(0xFF4FC3F7),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Diamond,
                            contentDescription = "Gems",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${userProfile.gems}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFF38BDF8)
                        )
                    }
                }

                // Level Badge Glass Pill
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    tintColor = Color(0xFFFFC800),
                    accentBorderColor = Color(0xFFFFE082),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.MilitaryTech,
                            contentDescription = "Level",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Lvl ${userProfile.level}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFFFFD54F)
                        )
                    }
                }
            }

            // WINDING SNAKE PATH OF CIRCULAR NODES
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Frosted Glass Mascot Cheering Banner
                item(key = "top_mascot_stage") {
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MascotCharacter(
                                costumeId = userProfile.equippedCostumeId,
                                size = 80.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DASH & DOT SAY:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap the next circle on the path to start your lesson and earn XP & Gems!",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                nodesByUnit.forEach { (unitNumber, unitNodes) ->
                    val unitThemeColor = Color(unitNodes.first().unitColorHex)

                    // UNIT HEADER GLASS BANNER
                    item(key = "unit_header_$unitNumber") {
                        Spacer(modifier = Modifier.height(24.dp))
                        val guidebookInteraction = remember { MutableInteractionSource() }
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unit_banner_$unitNumber"),
                            shape = RoundedCornerShape(22.dp),
                            tintColor = unitThemeColor,
                            accentBorderColor = unitThemeColor
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(unitThemeColor.copy(alpha = 0.72f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = unitNodes.first().unitTitle.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 1.sp
                                            ),
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = unitNodes.first().subtitle,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Box(
                                        modifier = Modifier
                                            .bouncyPressScale(guidebookInteraction, pressedScale = 0.90f)
                                            .liquidGlass(
                                                shape = RoundedCornerShape(14.dp),
                                                tintColor = Color.White,
                                                accentBorderColor = Color.White,
                                                glassAlpha = 0.8f
                                            )
                                            .clickable(
                                                interactionSource = guidebookInteraction,
                                                indication = null
                                            ) { selectedGuidebookUnit = unitNumber }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                        Icon(Icons.Default.MenuBook, contentDescription = "Guidebook", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Guidebook", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // SERPENTINE CIRCULAR NODES FOR THIS UNIT
                    itemsIndexed(unitNodes) { _, node ->
                        val globalIndex = allNodes.indexOf(node)
                        val state = when {
                            userProfile.completedLessonIds.contains(node.id) -> NodeState.COMPLETED
                            globalIndex == activeIndex -> NodeState.ACTIVE
                            else -> NodeState.LOCKED
                        }

                        // Sinuous serpentine horizontal curving offset: -65dp to +65dp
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

                            // Connecting path dots to the next node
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
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (state == NodeState.COMPLETED) Color(0xFF58CC02)
                                                    else Color(0xFFE5E5E5)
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

        // LESSON NODE PREVIEW BOTTOM SHEET (Like Duolingo when tapping a circle!)
        if (previewNode != null) {
            val node = previewNode!!
            val isCompleted = userProfile.completedLessonIds.contains(node.id)

            ModalBottomSheet(
                onDismissRequest = { previewNode = null },
                sheetState = previewSheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        speechBubbleText = if (isCompleted) "Practice ${node.title} again!" else "Let's learn ${node.title}!",
                        size = 110.dp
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

                    // Characters in this lesson
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        node.characters.forEach { ch ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { viewModel.playMorseString(ch.code) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${ch.char} ",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp
                                    )
                                    Text(
                                        text = ch.code,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Chunky Green "START" button
                    Button(
                        onClick = {
                            val target = previewNode
                            previewNode = null
                            activeLessonNode = target
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF58CC02)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_lesson_button")
                    ) {
                        Text(
                            text = if (isCompleted) "PRACTICE (+${node.xpReward} XP, +15 💎)" else "START (+${node.xpReward} XP, +15 💎)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // FULL SCREEN DUOLINGO LESSON MODAL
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
                    onCompleted = {
                        // Node completed, XP and Gems recorded, unlocks next circle
                    }
                )
            }
        }

        // UNIT GUIDEBOOK BOTTOM SHEET
        if (selectedGuidebookUnit != null) {
            val unitNodes = nodesByUnit[selectedGuidebookUnit!!] ?: emptyList()
            val unitChars = unitNodes.flatMap { it.characters }.distinctBy { it.char }

            ModalBottomSheet(
                onDismissRequest = { selectedGuidebookUnit = null },
                sheetState = guidebookSheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Unit ${selectedGuidebookUnit} Reference Guidebook",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Symbols and acoustic rhythms covered in this unit:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    unitChars.forEach { morseChar ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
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
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = morseChar.char.toString(),
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 20.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = morseChar.code,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 2.sp
                                        ),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Text(
                                        text = "${morseChar.phonetic} • ${morseChar.mnemonic}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.playMorseString(morseChar.code) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Play sound")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { selectedGuidebookUnit = null },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Close Guidebook")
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
    }
}
