package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MorseViewModel
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.DuoBadge
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoOutlinedButton
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.DuoSectionHeader
import com.example.ui.components.HeartsDialog
import com.example.ui.components.MascotCharacter
import com.example.ui.components.StreakDetailsDialog
import com.example.ui.components.readableAccent
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoGold
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight
import com.example.ui.theme.DuoOrange
import com.example.ui.theme.DuoPurple
import com.example.ui.theme.DuoRed
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()

    val userProfile by viewModel.userProfile.collectAsState()
    val streakState by viewModel.streakDisplayState.collectAsState()
    val heartsState by viewModel.heartsState.collectAsState()
    val currentUser by viewModel.authManager.currentUser.collectAsState()
    val isAuthLoading by viewModel.authManager.isLoading.collectAsState()
    val authError by viewModel.authManager.authError.collectAsState()
    var showStreakDetails by remember { mutableStateOf(false) }
    var showHeartsDialog by remember { mutableStateOf(false) }

    val levelProgress = (userProfile.totalXp % 100) / 100f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("profile_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Hero Profile Banner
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
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(DuoBlue.copy(alpha = if (isDark) 0.22f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    MascotCharacter(costumeId = userProfile.equippedCostumeId, size = 94.dp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (currentUser != null) (currentUser?.displayName ?: "Operator") else userProfile.displayName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )

                val userEmail = currentUser?.email
                if (!userEmail.isNullOrBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                DuoBadge(
                    text = "LEVEL ${userProfile.level} OPERATOR",
                    backgroundColor = DuoGold,
                    contentColor = Color(0xFF3D2A00)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "${userProfile.totalXp} XP",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "${100 - (userProfile.totalXp % 100)} XP to Lvl ${userProfile.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    DuoProgressBar(
                        progress = levelProgress,
                        fillColor = DuoGreen,
                        height = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Streak DuoCard
        val streakColor = Color(streakState.fireTier.midColorHex)
        DuoCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_streak_card"),
            shape = RoundedCornerShape(20.dp),
            borderColor = streakColor,
            onClick = { showStreakDetails = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedStreakFlame(
                    tier = streakState.fireTier,
                    size = 54.dp,
                    isActive = streakState.isLitToday,
                    isAtRisk = streakState.isAtRisk
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${streakState.activeCount}-day streak",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = "${streakState.fireTier.title} • Best: ${streakState.longestStreak} days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                DuoBadge(
                    text = if (streakState.isLitToday) "LIT" else "VIEW",
                    backgroundColor = streakColor
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Authentic Duolingo 2x2 Statistics Grid
        DuoSectionHeader(title = "Statistics")
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DuoStatTile(
                icon = Icons.Default.Radio,
                accent = DuoPurple,
                value = "${userProfile.completedMissionIds.size} / 4",
                label = "SOS Rescues",
                modifier = Modifier.weight(1f)
            )
            DuoStatTile(
                icon = Icons.Default.MilitaryTech,
                accent = DuoGreen,
                value = "${userProfile.completedLessonIds.size} / 6",
                label = "Levels Cleared",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DuoStatTile(
                icon = Icons.Default.EmojiEvents,
                accent = DuoGold,
                value = "${userProfile.quizHighScore} pts",
                label = "Top Quiz",
                modifier = Modifier.weight(1f)
            )
            DuoStatTile(
                icon = Icons.Default.Diamond,
                accent = DuoBlue,
                value = "${userProfile.gems}",
                label = "Gems",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        DuoCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = DuoRed.copy(alpha = 0.65f),
            onClick = { showHeartsDialog = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = DuoRed, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${heartsState.currentHearts} / ${heartsState.maxHearts} Hearts",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = if (heartsState.isFull) "Full hearts ready" else "Auto-refills in ${heartsState.formattedCountdown()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                DuoBadge(text = "MANAGE", backgroundColor = DuoRed, contentColor = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cloud Backup DuoCard
        DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val syncTint = if (currentUser != null) {
                        if (isDark) DuoGreenTextDark else DuoGreenTextLight
                    } else DuoBlue
                    Icon(
                        if (currentUser != null) Icons.Default.CloudDone else Icons.Default.Sync,
                        contentDescription = null,
                        tint = syncTint
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (currentUser != null) "Cloud Sync Active" else "Save Your Progress",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (currentUser != null) {
                        "Your XP, streaks, hearts, and missions are synced to Firebase."
                    } else {
                        "Sign in with Google to back up your streak, gems, and lessons across devices."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val errorMsg = authError
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (currentUser == null) {
                    DuoButton(
                        onClick = { scope.launch { viewModel.authManager.signInWithGoogle(context) } },
                        enabled = !isAuthLoading,
                        containerColor = DuoBlue,
                        lipColor = DuoBlueLip,
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button")
                    ) {
                        if (isAuthLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SIGNING IN...", fontWeight = FontWeight.Black)
                        } else {
                            Text("SIGN IN WITH GOOGLE", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                        }
                    }
                } else {
                    DuoOutlinedButton(
                        onClick = { scope.launch { viewModel.authManager.signOut() } },
                        accentColor = DuoRed,
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button")
                    ) {
                        Text("SIGN OUT", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sound Settings DuoCard
        DuoCard(modifier = Modifier.fillMaxWidth(), lipHeight = 5.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                DuoSectionHeader(title = "Sound Preferences")
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Speed", fontWeight = FontWeight.Bold)
                    Text("${userProfile.wpmSetting} WPM", fontWeight = FontWeight.Black, color = DuoBlue)
                }
                Slider(
                    value = userProfile.wpmSetting.toFloat(),
                    onValueChange = { viewModel.setWpm(it.toInt()) },
                    valueRange = 5f..30f,
                    colors = SliderDefaults.colors(thumbColor = DuoBlue, activeTrackColor = DuoBlue)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tone Pitch", fontWeight = FontWeight.Bold)
                    Text("${userProfile.toneHzSetting} Hz", fontWeight = FontWeight.Black, color = DuoOrange)
                }
                Slider(
                    value = userProfile.toneHzSetting.toFloat(),
                    onValueChange = { viewModel.setToneHz(it.toInt()) },
                    valueRange = 400f..950f,
                    colors = SliderDefaults.colors(thumbColor = DuoOrange, activeTrackColor = DuoOrange)
                )
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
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
            onBuyRefill = { viewModel.refillHeartsWithGems() },
            onDismiss = { showHeartsDialog = false }
        )
    }
}

@Composable
private fun DuoStatTile(
    icon: ImageVector,
    accent: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    DuoCard(modifier = modifier, lipHeight = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent.readableAccent(isDark),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
