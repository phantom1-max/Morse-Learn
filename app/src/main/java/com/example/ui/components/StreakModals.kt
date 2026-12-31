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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive frosted-glass dialog showing the user's daily streak, 7-day calendar strip,
 * current fire tier, and the full gallery of evolving fire types to unlock.
 */
@Composable
fun StreakDetailsDialog(
    state: StreakDisplayState,
    onDismiss: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val dialogShape = RoundedCornerShape(28.dp)
    val primaryText = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    val tierColor = Color(state.fireTier.midColorHex)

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

    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1A2639).copy(alpha = 0.96f), Color(0xFF0F172A).copy(alpha = 0.97f))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.97f), Color(0xFFF1F5FB).copy(alpha = 0.97f))
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .scale(scale)
                .clip(dialogShape)
                .background(bgBrush)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            tierColor.copy(alpha = 0.72f),
                            Color.White.copy(alpha = if (isDark) 0.20f else 0.80f),
                            tierColor.copy(alpha = 0.35f)
                        )
                    ),
                    shape = dialogShape
                )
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
                    text = "${state.activeCount} DAY STREAK",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = primaryText
                )

                Text(
                    text = state.fireTier.title.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    ),
                    color = tierColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (state.isLitToday) Color(0xFF58CC02).copy(alpha = 0.18f)
                            else Color(0xFFFF9600).copy(alpha = 0.18f)
                        )
                        .border(
                            1.dp,
                            if (state.isLitToday) Color(0xFF58CC02) else Color(0xFFFF9600),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when {
                            state.isLitToday -> "RENEWED FOR TODAY"
                            state.isAtRisk -> "FINISH 1 LESSON OR STORY TO RENEW!"
                            else -> "FINISH 1 LESSON OR STORY TO IGNITE!"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = if (state.isLitToday) Color(0xFF7BE828) else Color(0xFFFFB74D),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 7-Day Activity Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isDark) Color.White.copy(alpha = 0.06f)
                            else Color(0xFF0F172A).copy(alpha = 0.04f)
                        )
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
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (day.isToday) tierColor else secondaryText
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            day.isCompleted -> tierColor.copy(alpha = 0.22f)
                                            day.isToday -> Color.White.copy(alpha = 0.10f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = if (day.isToday) 1.5.dp else 1.dp,
                                        color = when {
                                            day.isCompleted -> tierColor
                                            day.isToday -> Color.White.copy(alpha = 0.50f)
                                            else -> secondaryText.copy(alpha = 0.28f)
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

                Spacer(modifier = Modifier.height(14.dp))

                // Current vs Best stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFE2E8F0).copy(alpha = 0.5f))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.activeCount}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = tierColor
                            )
                            Text(
                                text = "Current Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryText
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFE2E8F0).copy(alpha = 0.5f))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.longestStreak}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFFFFD54F)
                            )
                            Text(
                                text = "Best Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "FIRE EVOLUTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = secondaryText,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StreakFireTier.UNLOCKABLE_TIERS.forEach { tier ->
                        val unlocked = state.longestStreak >= tier.minDays
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(78.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (unlocked) Color(tier.midColorHex).copy(alpha = 0.14f)
                                    else Color.White.copy(alpha = if (isDark) 0.04f else 0.35f)
                                )
                                .border(
                                    1.dp,
                                    if (unlocked) Color(tier.midColorHex).copy(alpha = 0.70f)
                                    else secondaryText.copy(alpha = 0.22f),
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
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (unlocked) primaryText else secondaryText,
                                maxLines = 1
                            )
                            Text(
                                text = "${tier.minDays}d+",
                                fontSize = 10.sp,
                                color = if (unlocked) Color(tier.midColorHex) else secondaryText.copy(alpha = 0.75f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val closeInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onDismiss,
                    interactionSource = closeInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tierColor,
                        contentColor = if (tierColor == Color(0xFF00B0FF) || tierColor == Color(0xFF00E5FF) || tierColor == Color(0xFFFF9600)) Color(0xFF081421) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .bouncyPressScale(closeInteraction, pressedScale = 0.94f)
                ) {
                    Text("KEEP GOING", fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
        }
    }
}

/**
 * Bouncy celebration modal triggered when completing a lesson or story mission
 * ignites or renews the daily streak.
 */
@Composable
fun StreakRenewedCelebrationDialog(
    event: StreakRenewalEvent,
    onDismiss: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val tierColor = Color(event.newTier.midColorHex)
    val sparkColor = Color(event.newTier.sparkColorHex)
    val primaryText = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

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

    val dialogShape = RoundedCornerShape(30.dp)
    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1B2840).copy(alpha = 0.97f), Color(0xFF0D1422).copy(alpha = 0.98f))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.98f), Color(0xFFF1F5FB).copy(alpha = 0.98f))
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .scale(cardScale)
                .clip(dialogShape)
                .background(bgBrush)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(tierColor, sparkColor, Color.White.copy(alpha = 0.65f), tierColor)
                    ),
                    shape = dialogShape
                )
                .testTag("streak_renewed_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Big animated flame inside bursting spark ring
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
                        letterSpacing = 1.sp
                    ),
                    color = tierColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$displayedCount",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = primaryText
                )

                Text(
                    text = if (event.newStreak == 1) "DAY IN A ROW" else "DAYS IN A ROW",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = secondaryText
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(tierColor.copy(alpha = 0.16f))
                        .border(1.dp, tierColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${event.newTier.title} • Renewed via ${event.sourceLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = primaryText
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                val okInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onDismiss,
                    interactionSource = okInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF58CC02),
                        contentColor = Color(0xFF0A2400)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .bouncyPressScale(okInteraction, pressedScale = 0.94f)
                        .testTag("streak_celebration_ok_button")
                ) {
                    Text("AWESOME!", fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
        }
    }
}
