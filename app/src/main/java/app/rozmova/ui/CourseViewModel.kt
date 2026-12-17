package app.rozmova.ui

import androidx.lifecycle.ViewModel
import app.rozmova.AppContainer
import app.rozmova.content.CourseContent
import app.rozmova.core.Course
import app.rozmova.data.AppState
import app.rozmova.data.CourseProgress
import app.rozmova.engine.CourseKit
import kotlinx.coroutines.flow.StateFlow

/** A screen's ViewModel bound to one course; each course gets its own instance. */
abstract class CourseViewModel(protected val c: AppContainer, val course: Course) : ViewModel() {

    val state: StateFlow<AppState> = c.repo.state

    protected val kit: CourseKit get() = c.kit(course)

    val content: CourseContent get() = kit.content

    protected val progress: CourseProgress get() = state.value.progress(course)
}
