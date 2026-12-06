package app.hovor

import android.app.Application
import app.hovor.ai.AiTutor
import app.hovor.data.KeyVault
import app.hovor.data.ProgressRepository
import app.hovor.engine.Lexicon
import app.hovor.engine.OfflineTranslator
import app.hovor.engine.PhraseChecker
import app.hovor.engine.SamoBot
import app.hovor.speech.Effects
import app.hovor.speech.SlovakVoice
import app.hovor.ui.SharedUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class HovorApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency wiring; the graph is small enough not to need a DI framework. */
class AppContainer(app: Application) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val repo = ProgressRepository(app, scope)
    val keys = KeyVault(app)
    val lexicon by lazy { Lexicon.load(app) }
    val translator by lazy { OfflineTranslator(lexicon) }
    val checker by lazy { PhraseChecker(lexicon) }
    val samo by lazy { SamoBot(translator) }
    val tutor = AiTutor(repo, keys)
    val voice = SlovakVoice(app)
    val effects = Effects()
    val ui = SharedUiState()
}
