package app.rozmova.ui

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.rozmova.MainActivity
import app.rozmova.core.Course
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

    @Test
    fun everyScreenOpens() {
        val s = rule.finishSetup(Course.SK)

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

    @Test
    fun secondCourseRunsAlongside() {
        rule.finishSetup(Course.DE)
        rule.onAllNodesWithText("Lukas").onFirst().assertExists()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Also, ich bin heute ein bisschen müde.")
        val de = app.rozmova.core.Strings.of(app.rozmova.core.Lang.UK, Course.DE)
        rule.onNodeWithContentDescription(de.send).performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Also, ich bin heute ein bisschen müde.").onFirst().assertExists()

        // Add English from settings and check the chat partner changes.
        rule.onNodeWithText("⚙").performClick()
        rule.onNodeWithText(de.coursesTitle, substring = true).assertExists()
        rule.onAllNodesWithText("${Course.EN.flag} ${de.courseName(Course.EN)}").onFirst().performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Emma").onFirst().assertExists()
    }
}
