package app.rozmova.content

import app.rozmova.content.de.GermanCourse
import app.rozmova.content.en.EnglishCourse
import app.rozmova.content.sk.SlovakCourse
import app.rozmova.core.Course

object Courses {
    fun of(course: Course): CourseContent = when (course) {
        Course.SK -> SlovakCourse
        Course.EN -> EnglishCourse
        Course.DE -> GermanCourse
    }
}
