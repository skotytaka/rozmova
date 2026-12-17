package app.rozmova

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.LocalStrings
import app.rozmova.core.Strings
import app.rozmova.ui.RozmovaRoot
import app.rozmova.ui.MainViewModel
import app.rozmova.ui.Screens
import app.rozmova.ui.setup.SetupScreen
import app.rozmova.ui.chat.ChatViewModel
import app.rozmova.ui.components.AppActions
import app.rozmova.ui.components.LocalActions
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.quests.QuestsViewModel
import app.rozmova.ui.say.SayViewModel
import app.rozmova.ui.speed.SpeedViewModel
import app.rozmova.ui.theme.RozmovaTheme
import app.rozmova.ui.theme.Palette
import app.rozmova.ui.words.WordsViewModel
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as RozmovaApp).container }
    private val factory by lazy { ContainerFactory(container) }

    private val main: MainViewModel by viewModels { factory }

    private var onSpeech: ((String) -> Unit)? = null

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val heard = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!heard.isNullOrBlank()) onSpeech?.invoke(heard)
        onSpeech = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val dark = SystemBarStyle.dark(Palette.Panel.toArgb())
        enableEdgeToEdge(statusBarStyle = dark, navigationBarStyle = dark)
        super.onCreate(savedInstanceState)

        setContent {
            val state by main.state.collectAsStateWithLifecycle()
            val lang = Lang.fromCode(state.settings.lang)
            val course = state.course
            val actions = remember {
                AppActions(
                    speak = main::speak,
                    listen = ::listen,
                    lookup = main::lookup,
                )
            }
            RozmovaTheme {
                CompositionLocalProvider(
                    LocalStrings provides Strings.of(lang, course),
                    LocalLang provides lang,
                    LocalActions provides actions,
                ) {
                    if (course == null) SetupScreen(main) else RozmovaRoot(main, remember(course) { screensFor(course) })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        main.onResume()
    }

    /** Each course keeps its own screen ViewModels, so switching courses keeps every screen's state. */
    private fun screensFor(course: Course): Screens {
        val provider = ViewModelProvider(viewModelStore, CourseFactory(container, course))
        fun <T : ViewModel> get(type: Class<T>) = provider["${course.code}:${type.simpleName}", type]
        return Screens(
            course = course,
            chat = get(ChatViewModel::class.java),
            quests = get(QuestsViewModel::class.java),
            say = get(SayViewModel::class.java),
            speed = get(SpeedViewModel::class.java),
            words = get(WordsViewModel::class.java),
        )
    }

    /** Uses the system recogniser for the course language; partial results aren't worth the extra permission. */
    private fun listen(onResult: (String) -> Unit) {
        val course = main.state.value.course ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, course.localeTag)
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "${course.flag} ${course.nativeName}…")
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        onSpeech = onResult
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            onSpeech = null
            val lang = Lang.fromCode(main.state.value.settings.lang)
            Toast.makeText(this, Strings.of(lang, course).noRecognizer, Toast.LENGTH_SHORT).show()
        }
    }
}

private class ContainerFactory(private val c: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MainViewModel::class.java -> MainViewModel(c)
        else -> error("Unknown ViewModel ${modelClass.name}")
    } as T
}

private class CourseFactory(private val c: AppContainer, private val course: Course) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        ChatViewModel::class.java -> ChatViewModel(c, course)
        QuestsViewModel::class.java -> QuestsViewModel(c, course)
        SayViewModel::class.java -> SayViewModel(c, course)
        SpeedViewModel::class.java -> SpeedViewModel(c, course)
        WordsViewModel::class.java -> WordsViewModel(c, course)
        else -> error("Unknown ViewModel ${modelClass.name}")
    } as T
}
