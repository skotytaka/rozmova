package app.rozmova.ui

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.Strings

/** Clicks through the first-run setup with Ukrainian UI and the given course, and returns that course's strings. */
fun AndroidComposeTestRule<*, *>.finishSetup(course: Course, beforeStart: (String) -> Unit = {}) = run {
    val blank = Strings.of(Lang.UK, null)
    onNodeWithText(blank.next).performClick()
    onNodeWithText("${course.flag}  ${blank.courseName(course)}").performClick()
    val s = Strings.of(Lang.UK, course)
    onNodeWithText(s.next).performClick()
    onNodeWithText(s.next).performClick()
    beforeStart("setup")
    onNodeWithText("🚀 ${s.start}").performClick()
    waitForIdle()
    s
}
