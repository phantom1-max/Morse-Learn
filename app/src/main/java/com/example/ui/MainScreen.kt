package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.GlassPillNavBar
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.liquidGlass
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.StoryModeScreen

data class NavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MorseViewModel = viewModel()) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showHeroWelcome by rememberSaveable { mutableStateOf(true) }
    var isLessonActive by remember { mutableStateOf(false) }
    val userProfile by viewModel.userProfile.collectAsState()
    val pendingStreakCelebration by viewModel.pendingStreakCelebration.collectAsState()

    val streakCelebration = pendingStreakCelebration
    if (showHeroWelcome) {
        com.example.ui.components.HeroWelcomeDialog(
            viewModel = viewModel,
            onDismiss = { showHeroWelcome = false }
        )
    } else if (streakCelebration != null) {
        com.example.ui.components.StreakRenewedCelebrationDialog(
            event = streakCelebration,
            onDismiss = { viewModel.dismissStreakCelebration() }
        )
    }

    val navItems = listOf(
        NavItem("Learn", Icons.Filled.School, Icons.Outlined.School, "tab_learn"),
        NavItem("Story SOS", Icons.Filled.Radio, Icons.Outlined.Radio, "tab_story"),
        NavItem("Practice", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq, "tab_practice"),
        NavItem("Shop", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "tab_shop"),
        NavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
    )

    // Handle system back gesture
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle luminous orbs behind the app so every translucent glass surface glows naturally
        AmbientGlassBackdrop()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.statusBars,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))) togetherWith fadeOut()
                            },
                            label = "top_bar_title_anim"
                        ) { tab ->
                            Text(
                                text = when (tab) {
                                    0 -> "Morse Path"
                                    1 -> "SOS Stories"
                                    2 -> "Practice Lab"
                                    3 -> "Gem Shop"
                                    else -> "Profile"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.2.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(
                                initialScale = 0.97f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )) togetherWith fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                    },
                    label = "main_tab_transition"
                ) { tab ->
                    when (tab) {
                        0 -> LessonsScreen(
                            viewModel = viewModel,
                            onLessonActiveChanged = { active -> isLessonActive = active }
                        )
                        1 -> StoryModeScreen(viewModel = viewModel)
                        2 -> PracticeScreen(viewModel = viewModel)
                        3 -> ShopScreen(viewModel = viewModel)
                        4 -> ProfileScreen(viewModel = viewModel)
                    }
                }

                // Floating iPhone-style translucent glass pill navigation bar
                AnimatedVisibility(
                    visible = !(selectedTab == 0 && isLessonActive),
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    GlassPillNavBar(
                        items = navItems,
                        selectedIndex = selectedTab,
                        onItemSelected = { index -> selectedTab = index }
                    )
                }
            }
        }
    }
}
