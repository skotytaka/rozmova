package app.hovor.ui

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.hovor.MainActivity
import app.hovor.core.Strings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Walks through every screen once to make sure the whole app renders and reacts without crashing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AppSmokeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val s = Strings.uk

    @Test
    fun everyScreenOpens() {
        // Chat: send a message and get Samo's answer.
        rule.onAllNodesWithText("Samo").onFirst().assertExists()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Inak neviem, čiže asi áno.")
        rule.onNodeWithContentDescription(s.send).performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Inak neviem, čiže asi áno.").onFirst().assertExists()

        // Quests: start the first one and pick an answer.
        rule.onNodeWithText(s.navQuests).performClick()
        rule.onAllNodesWithText("▶ ${s.questStart}").onFirst().performClick()
        rule.onNodeWithText("← ${s.questBack}").assertExists()
        rule.onNodeWithText("← ${s.questBack}").performClick()

        // Say it: translate a preset offline.
        rule.onNodeWithText(s.navSay).performClick()
        rule.onNodeWithText("«${s.sayPresets.first()}»").performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("🔥 ${s.liveVersion}", substring = true).onFirst().assertExists()

        // Speed round: start the timer.
        rule.onNodeWithText(s.navSpeed).performClick()
        rule.onNodeWithText("▶ ${s.speedStart}").performClick()
        rule.onNodeWithText(s.speedHit).assertExists()

        // Words: starter words are there and the recall game starts.
        rule.onNodeWithText(s.navWords).performClick()
        rule.onAllNodesWithText("čiže").onFirst().assertExists()
        rule.onNodeWithText("▶ ${s.recallPlay}").performClick()
        rule.onAllNodesWithText("⏱", substring = true).onFirst().assertExists()

        // Settings sheet opens.
        rule.onNodeWithText("⚙").performClick()
        rule.onNodeWithText(s.settingsTitle).assertExists()
    }
}
