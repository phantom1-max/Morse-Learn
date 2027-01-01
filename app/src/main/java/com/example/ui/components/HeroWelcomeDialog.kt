package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.MorseViewModel
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightSurfaceVariant

@Composable
fun HeroWelcomeDialog(
    viewModel: MorseViewModel,
    onDismiss: () -> Unit
) {
    var autoPlay by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(true) }
    var visible by remember { mutableStateOf(false) }
    val isDark = isSystemInDarkTheme()

    LaunchedEffect(Unit) { visible = true }

    val dialogScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.84f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "hero_dialog_scale"
    )

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = DuoGreen,
        checkedBorderColor = DuoGreenLip,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = if (isDark) Color(0xFF37464F) else Color(0xFFCFCFCF),
        uncheckedBorderColor = Color.Transparent
    )

    val rowBg = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant
    val rowBorder = if (isDark) DuoDarkBorder else DuoLightBorder

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DuoDialogSurface(
            accentBorder = DuoGreen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .scale(dialogScale)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DuoBadge(
                    text = "Welcome Cadet",
                    backgroundColor = DuoBlue,
                    contentColor = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                MascotCharacter(
                    costumeId = "classic",
                    speechBubbleText = "Ready to master Morse code in 5 min a day?",
                    size = 112.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "MORSE LEARN",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (isDark) DuoGreenTextDark else DuoGreenTextLight,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Pick your audio & vibration settings before starting your first lesson.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Auto-play audio preference DuoCard
                DuoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    containerColor = rowBg,
                    borderColor = rowBorder,
                    lipHeight = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Play Exercise Audio",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Play Morse sound automatically in lessons",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = autoPlay,
                            onCheckedChange = {
                                autoPlay = it
                                viewModel.setAutoPlayAudio(it)
                            },
                            colors = switchColors
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Haptics preference DuoCard
                DuoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    containerColor = rowBg,
                    borderColor = rowBorder,
                    lipHeight = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Haptic Vibration",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pulse gently on dit and dah taps",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = haptics,
                            onCheckedChange = {
                                haptics = it
                                viewModel.setHapticsEnabled(it)
                            },
                            colors = switchColors
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                DuoButton(
                    onClick = onDismiss,
                    containerColor = DuoGreen,
                    lipColor = DuoGreenLip,
                    contentColor = Color.White,
                    height = 54.dp,
                    lipHeight = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "START OPERATING",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.9.sp
                    )
                }
            }
        }
    }
}
