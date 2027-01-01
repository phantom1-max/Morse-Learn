package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PathNode
import com.example.data.PathNodeType

enum class NodeState {
    COMPLETED,
    ACTIVE,
    LOCKED
}

/**
 * Authentic Duolingo-style 3D circular lesson node with a chunky base bevel,
 * status badges, and floating animated "START" tooltip.
 */
@Composable
fun DuolingoNode(
    node: PathNode,
    state: NodeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val baseThemeColor = Color(node.unitColorHex)
    val (faceColor, shadowColor) = when (state) {
        NodeState.COMPLETED -> Pair(Color(0xFF58CC02), Color(0xFF46A302)) // Duolingo iconic green
        NodeState.ACTIVE -> Pair(baseThemeColor, darkenColor(baseThemeColor, 0.75f))
        NodeState.LOCKED -> Pair(Color(0xFFE5E5E5), Color(0xFFAFAFAF))
    }

    val iconColor = when (state) {
        NodeState.COMPLETED -> Color.White
        NodeState.ACTIVE -> Color.White
        NodeState.LOCKED -> Color(0xFF737373)
    }

    // Gentle floating animation for active start tooltip
    val infiniteTransition = rememberInfiniteTransition(label = "tooltip_bounce")
    val tooltipOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooltip_offset"
    )

    Column(
        modifier = modifier.testTag("duolingo_node_${node.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating "START" tooltip above the active node
        if (state == NodeState.ACTIVE) {
            Column(
                modifier = Modifier
                    .offset(y = tooltipOffset.dp)
                    .graphicsLayer { clip = false },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Text(
                        text = "START",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = baseThemeColor.readableAccent(isDark = false),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Downward pointer arrow triangle
                Canvas(modifier = Modifier.size(12.dp, 8.dp)) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(this@Canvas.size.width, 0f)
                        lineTo(this@Canvas.size.width / 2, this@Canvas.size.height)
                        close()
                    }
                    drawPath(path, color = Color.White)
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Chunky 3D Circular Node with bouncy spring press
        Box(
            modifier = Modifier
                .size(size)
                .bouncyPressScale(interactionSource, pressedScale = 0.91f)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = state != NodeState.LOCKED,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            // Darker bottom bevel/shadow (creates physical 3D button appearance)
            Box(
                modifier = Modifier
                    .size(size)
                    .offset(y = 6.dp)
                    .clip(CircleShape)
                    .background(shadowColor)
            )

            // Top interactive face that depresses smoothly when tapped
            val pressDepressY by animateDpAsState(
                targetValue = if (isPressed) 5.dp else 0.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "node_depress_y"
            )
            Box(
                modifier = Modifier
                    .size(size)
                    .offset(y = pressDepressY)
                    .clip(CircleShape)
                    .background(faceColor),
                contentAlignment = Alignment.Center
            ) {
                // Glossy glass top inner highlight sheen & rim
                Canvas(modifier = Modifier.size(size)) {
                    drawCircle(
                        color = Color.White.copy(alpha = if (state == NodeState.LOCKED) 0.35f else 0.28f),
                        radius = this.size.width * 0.42f,
                        center = Offset(this.size.width * 0.5f, this.size.height * 0.38f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = if (state == NodeState.LOCKED) 0.25f else 0.42f),
                        radius = this.size.width * 0.485f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                    )
                }

                // Node Center Icon
                val icon = when {
                    state == NodeState.LOCKED -> Icons.Default.Lock
                    state == NodeState.COMPLETED -> Icons.Default.Check
                    node.nodeType == PathNodeType.TROPHY -> Icons.Default.EmojiEvents
                    node.nodeType == PathNodeType.BOOK -> Icons.Default.MenuBook
                    node.nodeType == PathNodeType.RADIO -> Icons.Default.Radio
                    node.nodeType == PathNodeType.KEY -> Icons.Default.TouchApp
                    node.nodeType == PathNodeType.FLASH -> Icons.Default.Bolt
                    else -> Icons.Default.Star
                }

                Icon(
                    imageVector = icon,
                    contentDescription = node.title,
                    tint = iconColor,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Completed 3-Star Crown Badge
            if (state == NodeState.COMPLETED) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFC800)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun darkenColor(color: Color, factor: Float): Color {
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}
