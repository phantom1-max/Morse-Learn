package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.HeartsState
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoBlueTextDark
import com.example.ui.theme.DuoBlueTextLight
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGoldTextDark
import com.example.ui.theme.DuoGoldTextLight
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight
import com.example.ui.theme.DuoLightSurfaceVariant
import com.example.ui.theme.DuoRed
import com.example.ui.theme.DuoRedTextDark
import com.example.ui.theme.DuoRedTextLight

@Composable
fun HeartsDialog(
    state: HeartsState,
    gems: Int,
    onBuyRefill: () -> Unit,
    onDismiss: () -> Unit,
    outOfHeartsWarning: Boolean = false
) {
    val isDark = isSystemInDarkTheme()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val dialogScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "hearts_dialog_scale"
    )

    val pulseTransition = rememberInfiniteTransition(label = "heart_pulse")
    val heartPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_pulse_scale"
    )

    val heartRed = if (isDark) DuoRedTextDark else DuoRedTextLight
    val gemColor = if (isDark) DuoBlueTextDark else DuoBlueTextLight
    val greenColor = if (isDark) DuoGreenTextDark else DuoGreenTextLight
    val timerColor = if (isDark) DuoGoldTextDark else DuoGoldTextLight
    val rowBg = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant
    val canAffordRefill = !state.isFull && gems >= state.gemRefillCost

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DuoDialogSurface(
            accentBorder = if (state.isFull) DuoGreen else DuoRed,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .scale(dialogScale)
                .testTag("hearts_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(state.maxHearts) { idx ->
                        val filled = idx < state.currentHearts
                        Icon(
                            imageVector = if (filled) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (filled) "Full heart" else "Empty heart",
                            tint = if (filled) heartRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .size(34.dp)
                                .scale(if (filled && idx == state.currentHearts - 1) heartPulse else 1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        outOfHeartsWarning || state.isEmpty -> "Out of hearts!"
                        state.isFull -> "Hearts are full!"
                        else -> "${state.currentHearts} / ${state.maxHearts} hearts"
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = if (state.isFull) greenColor else heartRed,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = when {
                        outOfHeartsWarning || state.isEmpty ->
                            "Refill with gems, finish a lesson, or wait for the 3-hour refill."
                        state.isFull ->
                            "Every wrong answer costs 1 heart."
                        else ->
                            "Refills automatically to 5 every 3 hours."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                HeartInfoRow(
                    icon = Icons.Default.Schedule,
                    accent = if (state.isFull) greenColor else timerColor,
                    title = if (state.isFull) "Auto-Refill Ready" else "Next Full Refill (3 hr)",
                    subtitle = if (state.isFull) "All 5 hearts available" else "Refills in ${state.formattedCountdown()}",
                    rowBg = rowBg
                )

                Spacer(modifier = Modifier.height(10.dp))

                HeartInfoRow(
                    icon = Icons.Default.School,
                    accent = greenColor,
                    title = "Complete a Lesson",
                    subtitle = "Earn +1 heart for each lesson or mission",
                    rowBg = rowBg
                )

                Spacer(modifier = Modifier.height(10.dp))

                HeartInfoRow(
                    icon = Icons.Default.Diamond,
                    accent = gemColor,
                    title = "Refill with Gems",
                    subtitle = "You have $gems gems • Full refill: ${state.gemRefillCost}",
                    rowBg = rowBg
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (!state.isFull) {
                    DuoButton(
                        onClick = onBuyRefill,
                        enabled = canAffordRefill,
                        containerColor = DuoBlue,
                        lipColor = DuoBlueLip,
                        contentColor = Color.White,
                        height = 50.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("refill_hearts_button")
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (canAffordRefill) "REFILL TO 5 (${state.gemRefillCost} GEMS)" else "NEED ${state.gemRefillCost} GEMS",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_hearts_dialog_button")
                ) {
                    Text(
                        text = if (state.isFull) "GOT IT" else "CLOSE",
                        fontWeight = FontWeight.Black,
                        color = if (state.isFull) greenColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HeartInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    rowBg: Color
) {
    DuoCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        containerColor = rowBg,
        borderColor = accent.copy(alpha = 0.45f),
        lipHeight = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
