package app.rozmova.ui

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.rozmova.MainActivity
import app.rozmova.core.Course
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Renders each tab to build/screenshots for a quick visual check. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val out = File("build/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(android.graphics.Canvas(bitmap)) }
        File(out, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun tabs() {
        shot("0-setup")
        val s = rule.finishSetup(Course.SK) { shot("0-setup-goal") }
        shot("1-chat")
        rule.onNodeWithText(s.navQuests).performClick(); shot("2-quests")
        rule.onNodeWithText(s.navSay).performClick()
        rule.onNodeWithText("«${s.sayPresets[1]}»").performClick(); shot("3-say")
        rule.onNodeWithText(s.navSpeed).performClick(); shot("4-speed")
        rule.onNodeWithText(s.navWords).performClick(); shot("5-words")
    }

    @Test
    fun germanCourse() {
        val s = rule.finishSetup(Course.DE)
        shot("6-de-chat")
        rule.onNodeWithText(s.navSay).performClick()
        rule.onNodeWithText("«${s.sayPresets[0]}»").performClick(); shot("7-de-say")
    }

    @Test
    fun englishCourse() {
        val s = rule.finishSetup(Course.EN)
        shot("8-en-chat")
        rule.onNodeWithText("⚙").performClick(); shot("9-en-settings")
    }
}
