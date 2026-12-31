package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavItem

/**
 * Floating iOS-style frosted/liquid glass pill navigation bar with a
 * spring-animated translucent active indicator capsule.
 */
@Composable
fun GlassPillNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val outerShape = RoundedCornerShape(36.dp)
    val innerPillShape = RoundedCornerShape(30.dp)

    // Layered frosted glass palette tuned for both dark navy and light themes
    val glassBaseBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1F2C40).copy(alpha = 0.78f),
                Color(0xFF121A27).copy(alpha = 0.68f),
                Color(0xFF0E1420).copy(alpha = 0.74f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.80f),
                Color(0xFFEAF0F7).copy(alpha = 0.68f),
                Color.White.copy(alpha = 0.76f)
            )
        )
    }

    val specularSheenBrush = if (isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.19f),
                0.38f to Color.White.copy(alpha = 0.04f),
                1.0f to Color.Transparent
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.62f),
                0.42f to Color.White.copy(alpha = 0.12f),
                1.0f to Color.Transparent
            )
        )
    }

    val rimBorderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.38f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.06f),
                Color(0xFF8CC5FF).copy(alpha = 0.24f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFF90A4AE).copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.80f)
            )
        )
    }

    val activeCapsuleBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.11f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFDCEBFF).copy(alpha = 0.72f)
            )
        )
    }

    val activeCapsuleBorder = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF90CAF9).copy(alpha = 0.40f)
            )
        )
    }

    val selectedContentColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0A66D6)
    val unselectedContentColor = if (isDark) Color.White.copy(alpha = 0.64f) else Color(0xFF334155).copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer soft floating drop halo drawn behind the translucent pill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .drawBehind {
                    val radius = size.height / 2f
                    // Soft wide ambient shadow so the glass pill clearly floats
                    drawRoundRect(
                        color = if (isDark) Color.Black.copy(alpha = 0.32f) else Color(0xFF0F172A).copy(alpha = 0.12f),
                        topLeft = Offset(x = -2.dp.toPx(), y = 6.dp.toPx()),
                        size = Size(width = size.width + 4.dp.toPx(), height = size.height),
                        cornerRadius = CornerRadius(radius + 2.dp.toPx(), radius + 2.dp.toPx())
                    )
                    // Crisp inner shadow rim right underneath the pill
                    drawRoundRect(
                        color = if (isDark) Color.Black.copy(alpha = 0.18f) else Color(0xFF0F172A).copy(alpha = 0.07f),
                        topLeft = Offset(x = 0f, y = 2.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(radius, radius)
                    )
                }
                .clip(outerShape)
                .background(glassBaseBrush)
                .background(specularSheenBrush)
                .border(width = 1.dp, brush = rimBorderBrush, shape = outerShape)
                .testTag("main_navigation_bar")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val tabWidth = maxWidth / items.size.coerceAtLeast(1)
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.64f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "glass_pill_indicator_offset"
                )

                // Subtle iPhone liquid-glass inner bottom reflection line
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = if (isDark) 0.18f else 0.48f),
                                        Color.Transparent
                                    )
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                                style = Stroke(width = 0.85.dp.toPx())
                            )
                        }
                )

                // Sliding active glass capsule
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(innerPillShape)
                        .background(activeCapsuleBrush)
                        .border(width = 0.9.dp, brush = activeCapsuleBorder, shape = innerPillShape)
                )

                // Tab items row
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = selectedIndex == index
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
                            animationSpec = tween(durationMillis = 180),
                            label = "nav_item_tint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.14f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "nav_item_scale"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .bouncyPressScale(interactionSource, pressedScale = 0.88f)
                                .clip(innerPillShape)
                                .semantics { selected = isSelected }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(
                                        bounded = true,
                                        color = if (isDark) Color.White else Color(0xFF0A66D6)
                                    ),
                                    role = Role.Tab,
                                    onClick = { onItemSelected(index) }
                                )
                                .testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = tint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(iconScale)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                color = tint,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
