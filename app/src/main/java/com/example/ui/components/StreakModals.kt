package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StreakDisplayState
import com.example.data.StreakFireTier
import com.example.data.StreakRenewalEvent
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGoldTextDark
import com.example.ui.theme.DuoGoldTextLight
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StreakDetailsDialog(
    state: StreakDisplayState,
    onDismiss: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val tierColor = Color(state.fireTier.midColorHex)
    val tierTextColor = tierColor.readableAccent(isDark)
    val panelBg = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant
    val panelBorder = if (isDark) DuoDarkBorder else DuoLightBorder

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.85f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "streak_details_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DuoDialogSurface(
            accentBorder = tierColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .scale(scale)
                .testTag("streak_details_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedStreakFlame(
                    tier = state.fireTier,
                    size = 96.dp,
                    isActive = state.isLitToday,
                    isAtRisk = state.isAtRisk
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${state.activeCount} day streak",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )

                Text(
                    text = state.fireTier.title.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = tierTextColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                DuoBadge(
                    text = when {
                        state.isLitToday -> "Renewed for today"
                        state.isAtRisk -> "Do 1 lesson or story to renew"
                        else -> "Do 1 lesson or story to ignite"
                    },
                    backgroundColor = if (state.isLitToday) DuoGreen else DuoOrange,
                    contentColor = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 7-Day Activity Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(panelBg)
                        .border(2.dp, panelBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    state.recentDays.forEach { day ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = day.dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = if (day.isToday) tierTextColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            day.isCompleted -> tierColor.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = when {
                                            day.isCompleted -> tierColor
                                            day.isToday -> tierColor.copy(alpha = 0.55f)
                                            else -> panelBorder
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day.isCompleted) {
                                    AnimatedStreakFlame(
                                        tier = if (state.fireTier == StreakFireTier.DORMANT) StreakFireTier.AMBER_SPARK else state.fireTier,
                                        size = 22.dp,
                                        isActive = true
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DuoCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = panelBg,
                        lipHeight = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${state.activeCount}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = tierTextColor
                            )
                            Text(
                                text = "Current",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DuoCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = panelBg,
                        lipHeight = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${state.longestStreak}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = if (isDark) DuoGoldTextDark else DuoGoldTextLight
                            )
                            Text(
                                text = "Best",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "FIRE EVOLUTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StreakFireTier.UNLOCKABLE_TIERS.forEach { tier ->
                        val unlocked = state.longestStreak >= tier.minDays
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (unlocked) Color(tier.midColorHex).copy(alpha = 0.16f) else panelBg
                                )
                                .border(
                                    2.dp,
                                    if (unlocked) Color(tier.midColorHex) else panelBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            AnimatedStreakFlame(
                                tier = tier,
                                size = 34.dp,
                                isActive = unlocked,
                                isAtRisk = !unlocked
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tier.title.split(" ").last(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                maxLines = 1
                            )
                            Text(
                                text = "${tier.minDays}d+",
                                fontSize = 10.sp,
                                color = if (unlocked) Color(tier.midColorHex).readableAccent(isDark) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                DuoButton(
                    onClick = onDismiss,
                    containerColor = tierColor,
                    lipColor = duoLipColor(tierColor),
                    contentColor = tierColor.readableContentColor(),
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("KEEP GOING", fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
        }
    }
}

@Composable
fun StreakRenewedCelebrationDialog(
    event: StreakRenewalEvent,
    onDismiss: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val tierColor = Color(event.newTier.midColorHex)
    val sparkColor = Color(event.newTier.sparkColorHex)

    var animateTarget by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateTarget = true }

    val cardScale by animateFloatAsState(
        targetValue = if (animateTarget) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "streak_celebration_scale"
    )

    val displayedCount by animateIntAsState(
        targetValue = if (animateTarget) event.newStreak else event.previousStreak,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "streak_counter_roll"
    )

    val infinite = rememberInfiniteTransition(label = "celebration_sparks")
    val burstPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "burst_phase"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DuoDialogSurface(
            accentBorder = tierColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .scale(cardScale)
                .testTag("streak_renewed_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(144.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val rBase = size.width * 0.40f
                        for (i in 0 until 12) {
                            val angle = burstPhase + i * (2 * PI.toFloat() / 12f)
                            val wobble = sin(burstPhase * 2f + i) * 8.dp.toPx()
                            val px = center.x + cos(angle) * (rBase + wobble)
                            val py = center.y + sin(angle) * (rBase + wobble)
                            drawCircle(
                                color = if (i % 2 == 0) sparkColor else tierColor,
                                radius = (if (i % 3 == 0) 5.dp else 3.dp).toPx(),
                                center = Offset(px, py)
                            )
                        }
                    }
                    AnimatedStreakFlame(
                        tier = event.newTier,
                        size = 108.dp,
                        isActive = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when {
                        event.tierUnlocked -> "NEW FIRE UNLOCKED!"
                        event.isFirstSpark -> "STREAK IGNITED!"
                        else -> "STREAK RENEWED!"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = tierColor.readableAccent(isDark),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "$displayedCount",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (event.newStreak == 1) "DAY IN A ROW" else "DAYS IN A ROW",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                DuoBadge(
                    text = "${event.newTier.title} • ${event.sourceLabel}",
                    backgroundColor = tierColor
                )

                Spacer(modifier = Modifier.height(22.dp))

                DuoButton(
                    onClick = onDismiss,
                    containerColor = DuoGreen,
                    lipColor = DuoGreenLip,
                    contentColor = Color.White,
                    height = 52.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("streak_celebration_ok_button")
                ) {
                    Text("AWESOME!", fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
        }
    }
}
