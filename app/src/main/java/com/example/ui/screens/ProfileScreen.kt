package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.MorseViewModel
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.GlassCard
import com.example.ui.components.StreakDetailsDialog
import com.example.ui.components.bouncyPressScale
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val userProfile by viewModel.userProfile.collectAsState()
    val streakState by viewModel.streakDisplayState.collectAsState()
    val currentUser by viewModel.authManager.currentUser.collectAsState()
    val isAuthLoading by viewModel.authManager.isLoading.collectAsState()
    val authError by viewModel.authManager.authError.collectAsState()
    var showStreakDetails by remember { mutableStateOf(false) }

    val levelProgress = (userProfile.totalXp % 100) / 100f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("profile_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glass User Identity Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            tintColor = Color(0xFF3949AB),
            glassAlpha = 0.72f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                com.example.ui.components.MascotCharacter(
                    costumeId = userProfile.equippedCostumeId,
                    size = 100.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (currentUser != null) (currentUser?.displayName ?: "Operator") else userProfile.displayName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                val userEmail = currentUser?.email
                if (!userEmail.isNullOrBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "RANK: LEVEL ${userProfile.level} OPERATOR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // XP Progress Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${userProfile.totalXp} Total XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${100 - (userProfile.totalXp % 100)} XP to Next Rank",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Streak & Fire Tier Glass Card
        val streakCardInteraction = remember { MutableInteractionSource() }
        val streakColor = Color(streakState.fireTier.midColorHex)
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .bouncyPressScale(streakCardInteraction, pressedScale = 0.96f)
                .clickable(
                    interactionSource = streakCardInteraction,
                    indication = null
                ) { showStreakDetails = true }
                .testTag("profile_streak_card"),
            shape = RoundedCornerShape(22.dp),
            tintColor = streakColor,
            accentBorderColor = streakColor.copy(alpha = 0.72f),
            glassAlpha = 0.65f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedStreakFlame(
                    tier = streakState.fireTier,
                    size = 56.dp,
                    isActive = streakState.isLitToday,
                    isAtRisk = streakState.isAtRisk
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${streakState.activeCount}-Day Streak • ${streakState.fireTier.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            streakState.isLitToday -> "Lit for today! Best: ${streakState.longestStreak} days."
                            streakState.isAtRisk -> "Complete 1 lesson or story today to renew!"
                            else -> "Finish 1 lesson or story to ignite your fire!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Glass Cloud Synchronization Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (currentUser != null) Icons.Default.CloudDone else Icons.Default.Sync,
                        contentDescription = null,
                        tint = if (currentUser != null) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (currentUser != null) "Cloud Sync Active" else "Cloud Backup & Sync",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (currentUser != null) {
                        "Your lessons, quiz scores, and SOS rescue mission logs are continuously backed up to Firebase Firestore."
                    } else {
                        "Sign in with Google to protect your XP, save high scores, and sync your progress across any Android device."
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
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (currentUser == null) {
                    Button(
                        onClick = {
                            scope.launch {
                                viewModel.authManager.signInWithGoogle(context)
                            }
                        },
                        enabled = !isAuthLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isAuthLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Signing in with Google...")
                        } else {
                            Text("Sign in with Google")
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                viewModel.authManager.signOut()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Text("Sign Out")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lifetime Accomplishments Grid
        Text(
            text = "Operator Record",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Missions Glass Card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${userProfile.completedMissionIds.size} / 4",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("SOS Rescues", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Lessons Glass Card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${userProfile.completedLessonIds.size} / 6",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("Levels Cleared", style = MaterialTheme.typography.bodySmall)
                }
            }

            // High Score Glass Card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${userProfile.quizHighScore} pts",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("Top Quiz", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Gems Glass Card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                tintColor = Color(0xFF1CB0F6),
                glassAlpha = 0.55f
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Diamond, contentDescription = null, tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${userProfile.gems}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("Gems", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Glass Tone & WPM Settings
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Acoustic & Telegraph Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Speed Preference")
                    Text("${userProfile.wpmSetting} WPM", fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = userProfile.wpmSetting.toFloat(),
                    onValueChange = { viewModel.setWpm(it.toInt()) },
                    valueRange = 5f..30f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tone Audio Pitch")
                    Text("${userProfile.toneHzSetting} Hz", fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = userProfile.toneHzSetting.toFloat(),
                    onValueChange = { viewModel.setToneHz(it.toInt()) },
                    valueRange = 400f..950f
                )
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }

    if (showStreakDetails) {
        StreakDetailsDialog(
            state = streakState,
            onDismiss = { showStreakDetails = false }
        )
    }
}
