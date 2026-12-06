package app.hovor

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
import app.hovor.core.Lang
import app.hovor.core.LocalStrings
import app.hovor.core.Strings
import app.hovor.ui.HovorRoot
import app.hovor.ui.MainViewModel
import app.hovor.ui.Screens
import app.hovor.ui.chat.ChatViewModel
import app.hovor.ui.components.AppActions
import app.hovor.ui.components.LocalActions
import app.hovor.ui.components.LocalLang
import app.hovor.ui.quests.QuestsViewModel
import app.hovor.ui.say.SayViewModel
import app.hovor.ui.speed.SpeedViewModel
import app.hovor.ui.theme.HovorTheme
import app.hovor.ui.theme.Palette
import app.hovor.ui.words.WordsViewModel
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as HovorApp).container }
    private val factory by lazy { ContainerFactory(container) }

    private val main: MainViewModel by viewModels { factory }
    private val chat: ChatViewModel by viewModels { factory }
    private val quests: QuestsViewModel by viewModels { factory }
    private val say: SayViewModel by viewModels { factory }
    private val speed: SpeedViewModel by viewModels { factory }
    private val words: WordsViewModel by viewModels { factory }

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

        val screens = Screens(main, chat, quests, say, speed, words)
        setContent {
            val state by main.state.collectAsStateWithLifecycle()
            val lang = Lang.fromCode(state.settings.lang)
            val actions = remember {
                AppActions(
                    speak = main::speak,
                    listen = ::listen,
                    lookup = main::lookup,
                )
            }
            HovorTheme {
                CompositionLocalProvider(
                    LocalStrings provides Strings.of(lang),
                    LocalLang provides lang,
                    LocalActions provides actions,
                ) {
                    HovorRoot(screens)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        main.onResume()
    }

    /** Uses the system recogniser for Slovak; partial results aren't worth the extra permission. */
    private fun listen(onResult: (String) -> Unit) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sk-SK")
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "Hovor po slovensky…")
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        onSpeech = onResult
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            onSpeech = null
            val lang = Lang.fromCode(main.state.value.settings.lang)
            Toast.makeText(this, Strings.of(lang).noRecognizer, Toast.LENGTH_SHORT).show()
        }
    }
}

private class ContainerFactory(private val c: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MainViewModel::class.java -> MainViewModel(c)
        ChatViewModel::class.java -> ChatViewModel(c)
        QuestsViewModel::class.java -> QuestsViewModel(c)
        SayViewModel::class.java -> SayViewModel(c)
        SpeedViewModel::class.java -> SpeedViewModel(c)
        WordsViewModel::class.java -> WordsViewModel(c)
        else -> error("Unknown ViewModel ${modelClass.name}")
    } as T
}
