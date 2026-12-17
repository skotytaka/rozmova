package app.rozmova

import android.app.Application
import app.rozmova.ai.AiTutor
import app.rozmova.content.Courses
import app.rozmova.core.Course
import app.rozmova.data.KeyVault
import app.rozmova.data.ProgressRepository
import app.rozmova.engine.CourseKit
import app.rozmova.engine.Lexicon
import app.rozmova.speech.Effects
import app.rozmova.speech.Voice
import app.rozmova.ui.SharedUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.ConcurrentHashMap

class RozmovaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency wiring; the graph is small enough not to need a DI framework. */
class AppContainer(private val app: Application) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val repo = ProgressRepository(app, scope)
    val keys = KeyVault(app)
    val tutor = AiTutor(repo, keys)
    val voice = Voice(app)
    val effects = Effects()
    val ui = SharedUiState()

    private val kits = ConcurrentHashMap<Course, CourseKit>()

    /** Engines for [course]; the dictionary is read from assets the first time. */
    fun kit(course: Course): CourseKit = kits.getOrPut(course) {
        val content = Courses.of(course)
        CourseKit(content, Lexicon.load(app, content.lexiconAsset))
    }
}
