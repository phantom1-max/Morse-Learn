package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AppStartupTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mainActivity_launchesWithoutFirebaseAndOpensStreakAndLesson() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitForIdle()
            composeRule.onNodeWithText("START OPERATING").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("main_navigation_bar").assertExists()

            // Open and close streak details dialog (renders all animated fire tiers)
            composeRule.onNodeWithTag("daily_streak_pill").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("streak_details_dialog").assertExists()
            composeRule.onNodeWithText("KEEP GOING").performClick()
            composeRule.waitForIdle()

            // Open first lesson node and verify waveform visualizer + exit dialog
            val firstNode = com.example.data.MorsePathData.NODES.first()
            composeRule.onNodeWithTag("duolingo_node_${firstNode.id}").assertExists()
            composeRule.onNodeWithContentDescription(firstNode.title).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("start_lesson_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("duolingo_lesson_view").assertExists()
            composeRule.onNodeWithTag("morse_waveform_visualizer").assertExists()
            composeRule.onNodeWithTag("lesson_close_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("lesson_exit_dialog").assertExists()
            composeRule.onNodeWithText("END SESSION").performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun mainActivity_launchesWithFirebaseAndRendersAllTabs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:123456789:android:abcdef")
                    .setApiKey("test-api-key")
                    .setProjectId("test-project")
                    .build()
            )
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitForIdle()
            composeRule.onNodeWithText("START OPERATING").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("main_navigation_bar").assertExists()
            composeRule.onNodeWithTag("tab_story").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("tab_practice").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("tab_shop").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("tab_profile").performClick()
            composeRule.waitForIdle()
        }
    }
}
