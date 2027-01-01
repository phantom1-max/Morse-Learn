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

            // Open and close hearts dialog from the top-right heart pill
            composeRule.onNodeWithTag("hearts_pill").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hearts_dialog").assertExists()
            composeRule.onNodeWithTag("close_hearts_dialog_button").performClick()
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

    @Test
    fun mainActivity_noTextCrushedToSingleLetterPerLine() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitForIdle()

            val issues = mutableListOf<String>()
            fun assertNoCrushedText(screenName: String) {
                val allNodes = composeRule.onAllNodes(androidx.compose.ui.test.hasText("", substring = true))
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                for (node in allNodes) {
                    val texts = node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
                    val raw = texts.joinToString(" ") { it.text }.trim()
                    if (raw.length >= 4 && !raw.contains('\n')) {
                        val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                        val action = node.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { null }
                        val ok = action?.action?.invoke(results) == true
                        if (ok && results.isNotEmpty()) {
                            val layout = results.first()
                            if (layout.lineCount >= raw.replace(" ", "").length.coerceAtLeast(3) || node.size.width <= 0) {
                                issues.add("[$screenName] '$raw' lineCount=${layout.lineCount} size=${node.size}")
                            }
                        }
                    }
                }
            }

            assertNoCrushedText("HeroWelcomeDialog")
            composeRule.onNodeWithText("START OPERATING").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("LessonsScreen")

            composeRule.onNodeWithTag("daily_streak_pill").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("StreakDetailsDialog")
            composeRule.onNodeWithText("KEEP GOING").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("hearts_pill").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("HeartsDialog")
            composeRule.onNodeWithTag("close_hearts_dialog_button").performClick()
            composeRule.waitForIdle()

            val firstNode = com.example.data.MorsePathData.NODES.first()
            composeRule.onNodeWithContentDescription(firstNode.title).performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("LessonPreviewSheet")
            composeRule.onNodeWithTag("start_lesson_button").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("DuolingoLessonView")
            composeRule.onNodeWithTag("lesson_close_button").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("LessonExitDialog")
            composeRule.onNodeWithText("END SESSION").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("tab_story").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("StoryModeScreen")

            composeRule.onNodeWithTag("tab_practice").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("PracticeScreen")

            composeRule.onNodeWithTag("tab_shop").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("ShopScreen")

            composeRule.onNodeWithTag("tab_profile").performClick()
            composeRule.waitForIdle()
            assertNoCrushedText("ProfileScreen")

            org.junit.Assert.assertTrue(
                "Crushed text found:\n" + issues.joinToString("\n"),
                issues.isEmpty()
            )
        }
    }
}
