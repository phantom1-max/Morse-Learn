package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DuoDarkBorder
import com.example.ui.theme.DuoDarkSurface
import com.example.ui.theme.DuoDarkSurfaceVariant
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoLightBorder
import com.example.ui.theme.DuoLightLip
import com.example.ui.theme.DuoLightSurface
import com.example.ui.theme.DuoLightSurfaceVariant

/**
 * Computes the chunky solid bottom-lip color for any Duolingo surface fill.
 */
fun duoLipColor(color: Color): Color = lerp(color, Color(0xFF0A1419), 0.24f)

/**
 * Authentic Duolingo chunky 3D button with a solid bottom lip that physically presses down.
 */
@Composable
fun DuoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DuoGreen,
    lipColor: Color = duoLipColor(containerColor),
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    lipHeight: Dp = 4.dp,
    cornerRadius: Dp = 16.dp,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val isPressed by interactionSource.collectIsPressedAsState()

    val faceBg = if (enabled) {
        containerColor
    } else if (isDark) {
        Color(0xFF2B3B42)
    } else {
        Color(0xFFE5E5E5)
    }
    val bottomBg = if (enabled) {
        lipColor
    } else if (isDark) {
        Color(0xFF1F2B31)
    } else {
        Color(0xFFCFCFCF)
    }
    val fg = if (enabled) {
        contentColor
    } else if (isDark) {
        Color(0xFF7B8E97)
    } else {
        Color(0xFFAFAFAF)
    }

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "duo_button_press"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        // Bottom 3D lip matching the exact face width & height
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(bottomBg)
        )
        // Top depressible face
        Box(
            modifier = Modifier
                .offset(y = pressOffset)
                .clip(shape)
                .background(faceBg)
                .let { mod ->
                    if (border != null) mod.border(border, shape) else mod
                }
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    content = content
                )
            }
        }
    }
}

/**
 * Authentic Duolingo secondary outlined chunky button (Snow/Night surface with 2dp outline + lip).
 */
@Composable
fun DuoOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    lipHeight: Dp = 3.dp,
    cornerRadius: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) DuoDarkSurface else DuoLightSurface
    val borderCol = accentColor ?: if (isDark) DuoDarkBorder else DuoLightBorder
    val lipCol = if (accentColor != null) accentColor.copy(alpha = 0.65f) else if (isDark) Color(0xFF0E171B) else DuoLightLip
    val fg = accentColor?.readableAccent(isDark) ?: MaterialTheme.colorScheme.onSurface

    DuoButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = bg,
        lipColor = lipCol,
        contentColor = fg,
        enabled = enabled,
        height = height,
        lipHeight = lipHeight,
        cornerRadius = cornerRadius,
        border = BorderStroke(2.dp, borderCol),
        content = content
    )
}

/**
 * Authentic Duolingo chunky card with 2dp crisp outline and solid bottom 3D lip.
 */
@Composable
fun DuoCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    lipColor: Color? = null,
    borderWidth: Dp = 2.dp,
    lipHeight: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bg = containerColor ?: if (isDark) DuoDarkSurface else DuoLightSurface
    val stroke = borderColor ?: if (isDark) DuoDarkBorder else DuoLightBorder
    val bottomLip = lipColor ?: if (borderColor != null) {
        duoLipColor(borderColor)
    } else if (isDark) {
        DuoDarkBorder
    } else {
        DuoLightBorder
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (onClick != null && isPressed) lipHeight else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "duo_card_press"
    )

    Box(
        modifier = modifier
            .let { mod ->
                if (onClick != null) {
                    mod.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else mod
            }
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        // Bottom 3D lip shadow matching card width
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(bottomLip)
        )
        // Main card face
        Box(
            modifier = Modifier
                .offset(y = pressOffset)
                .clip(shape)
                .background(bg)
                .border(borderWidth, stroke, shape)
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
}

/**
 * Iconic thick Duolingo progress bar with glossy inner highlight stripe.
 */
@Composable
fun DuoProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    fillColor: Color = DuoGreen,
    trackColor: Color? = null
) {
    val isDark = isSystemInDarkTheme()
    val track = trackColor ?: if (isDark) Color(0xFF2B3B42) else Color(0xFFE5E5E5)
    val clamped = progress.coerceIn(0f, 1f)
    val pill = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .height(height)
            .clip(pill)
            .background(track)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.06f))
                    .fillMaxHeight()
                    .clip(pill)
                    .background(fillColor)
            ) {
                // Glossy inner highlight strip just like real Duolingo
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(height * 0.28f)
                        .align(Alignment.TopCenter)
                        .padding(top = height * 0.16f)
                        .clip(pill)
                        .background(Color.White.copy(alpha = 0.34f))
                )
            }
        }
    }
}

/**
 * Vibrant Duolingo pill badge.
 */
@Composable
fun DuoBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color = backgroundColor.readableContentColor(),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
        modifier = modifier
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            ),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

/**
 * Crisp Duolingo top-bar section stat pill with 2dp outline & bottom lip.
 */
@Composable
fun DuoStatPill(
    modifier: Modifier = Modifier,
    accentColor: Color,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) DuoDarkSurfaceVariant else DuoLightSurfaceVariant
    val border = accentColor.copy(alpha = if (isDark) 0.58f else 0.45f)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .let { mod ->
                if (onClick != null) {
                    mod
                        .bouncyPressScale(interactionSource, pressedScale = 0.91f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                } else mod
            }
            .padding(bottom = 2.5.dp),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.5.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accentColor.copy(alpha = if (isDark) 0.32f else 0.25f))
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(1.75.dp, border, RoundedCornerShape(16.dp))
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Bold uppercase Duolingo section label.
 */
@Composable
fun DuoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.2.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Chunky Duolingo modal shell with crisp 2dp border and solid bottom lip.
 */
@Composable
fun DuoDialogSurface(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(26.dp)
    val bg = if (isDark) DuoDarkSurface else DuoLightSurface
    val borderCol = accentBorder ?: if (isDark) DuoDarkBorder else DuoLightBorder
    val lipCol = if (accentBorder != null) duoLipColor(accentBorder) else if (isDark) Color(0xFF0C1418) else DuoLightLip

    Box(
        modifier = modifier.padding(bottom = 5.dp),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .clip(shape)
                .background(lipCol)
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bg)
                .border(2.5.dp, borderCol, shape)
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
}

/**
 * Chunky Duolingo green/blue/orange/red default button lip convenience helpers.
 */
val DuoPrimaryGreen = DuoGreen
val DuoPrimaryGreenLip = DuoGreenLip
