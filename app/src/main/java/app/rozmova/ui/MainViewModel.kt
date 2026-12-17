package app.rozmova.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rozmova.AppContainer
import app.rozmova.ai.AiException
import app.rozmova.ai.AiProvider
import app.rozmova.content.Register
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.localized
import app.rozmova.data.AppState
import app.rozmova.data.Counter
import app.rozmova.data.Energy
import app.rozmova.data.Level
import app.rozmova.engine.Lexicon
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WordSheet(
    val word: String,
    val sentence: String?,
    val lemma: String? = null,
    val meaning: String? = null,
    val register: Register? = null,
    val usage: String? = null,
    val example: String? = null,
    /** How the tapped form relates to the dictionary entry, if not exact. */
    val formKind: Lexicon.Kind? = null,
    val loading: Boolean = false,
    val notFound: Boolean = false,
    val viaAi: Boolean = false,
    val saved: Boolean = false,
    /** Meanings in every language we know, stored with the word when saved. */
    val meanings: Map<String, String> = emptyMap(),
)

data class ProviderUi(
    val testing: Boolean = false,
    val result: String? = null,
    val success: Boolean = false,
    val models: List<String> = emptyList(),
)

class MainViewModel(private val c: AppContainer) : ViewModel() {

    val state: StateFlow<AppState> = c.repo.state
    val rewards = c.repo.rewards
    val tab = c.ui.tab
    val voiceStatus = c.voice.status

    private val _sheet = MutableStateFlow<WordSheet?>(null)
    val sheet: StateFlow<WordSheet?> = _sheet.asStateFlow()

    private val _provider = MutableStateFlow(ProviderUi())
    val provider: StateFlow<ProviderUi> = _provider.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            c.repo.state.collect { s ->
                c.effects.enabled = s.settings.sound
                c.voice.setRate(s.settings.speechRate)
                s.course?.let { c.voice.setLocale(it.locale) }
            }
        }
    }

    val lang: Lang get() = c.repo.lang

    fun visibleStreak(s: AppState) = c.repo.visibleStreak(s)
    fun dueCount(s: AppState) = s.course?.let { c.repo.dueWords(it, s).size } ?: 0
    fun missionProgress(s: AppState, mission: app.rozmova.data.Mission) = c.repo.progress(s.daily, mission)

    fun select(tab: Tab) {
        c.ui.tab.value = tab
    }

    fun onResume() {
        c.repo.refreshDay()
        c.voice.recheck()
    }

    fun speak(text: String) = c.voice.speak(text)

    fun playReward() = c.effects.reward()

    // Word lookup

    fun lookup(raw: String, sentence: String?) {
        val word = raw.trim().trim('„', '“', '"', '«', '»', '.', ',', '!', '?')
        val course = c.repo.state.value.course ?: return
        if (word.isEmpty()) return
        c.repo.track(Counter.LOOKUPS)
        val langCode = lang.code
        val hit = c.kit(course).lexicon.lookup(word)
        val saved = c.repo.hasWord(course, word) || (hit != null && c.repo.hasWord(course, hit.gloss.lemma))
        if (hit != null) {
            val g = hit.gloss
            _sheet.value = WordSheet(
                word = word,
                sentence = sentence,
                lemma = g.lemma,
                meaning = g.meaning[lang],
                register = g.register,
                usage = g.note?.get(lang),
                example = g.example.ifBlank { null },
                formKind = hit.kind.takeIf { !g.lemma.equals(word, ignoreCase = true) },
                saved = saved,
                meanings = Lang.entries.associate { it.code to g.meaning[it] },
            )
            return
        }
        _sheet.value = WordSheet(word, sentence, loading = c.tutor.isEnabled, notFound = !c.tutor.isEnabled, saved = saved)
        if (!c.tutor.isEnabled) return
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            runCatching { c.tutor.gloss(word, sentence, lang, course) }
                .onSuccess { g ->
                    _sheet.update { current ->
                        current?.takeIf { it.word == word }?.copy(
                            lemma = g.lemma.ifBlank { word },
                            meaning = g.meaning,
                            register = registerOf(g.register),
                            usage = g.note.ifBlank { null },
                            example = g.example.ifBlank { null },
                            loading = false,
                            viaAi = true,
                            meanings = mapOf(langCode to g.meaning),
                        )
                    }
                }
                .onFailure { _sheet.update { it?.copy(loading = false, notFound = true) } }
        }
    }

    fun dismissSheet() {
        aiJob?.cancel()
        _sheet.value = null
    }

    fun saveFromSheet() {
        val sheet = _sheet.value ?: return
        val course = c.repo.state.value.course ?: return
        val text = sheet.lemma?.takeIf { sheet.formKind != Lexicon.Kind.STEM } ?: sheet.word
        val meanings = sheet.meanings.ifEmpty { mapOf(lang.code to sheet.word) }
        if (c.repo.saveWord(course, text, meanings, sheet.usage.orEmpty())) {
            c.repo.award(10, localized { it.rewardLookupSave })
        }
        _sheet.update { it?.copy(saved = true) }
    }

    fun insertFromSheet() {
        _sheet.value?.let { c.ui.insertIntoChat(it.word) }
        dismissSheet()
    }

    // Settings

    fun setLang(lang: Lang) = c.repo.updateSettings { it.copy(lang = lang.code) }
    fun setDailyGoal(xp: Int) = c.repo.updateSettings { it.copy(dailyGoal = xp) }

    // Courses

    /** First-run setup: saves the choices and starts the first course. */
    fun finishSetup(lang: Lang, course: Course, level: Level, dailyGoal: Int, energy: Energy) {
        c.repo.updateSettings {
            it.copy(lang = lang.code, dailyGoal = dailyGoal, energy = energy, showAllTranslations = level == Level.A1)
        }
        c.repo.startCourse(course, level)
        c.ui.tab.value = Tab.CHAT
    }

    fun addCourse(course: Course, level: Level) {
        c.repo.startCourse(course, level)
        c.ui.chatDraft.value = ""
    }

    fun switchCourse(course: Course) {
        if (course == c.repo.state.value.course) return
        dismissSheet()
        c.voice.stop()
        c.ui.chatDraft.value = ""
        c.repo.switchCourse(course)
    }

    fun removeCourse(course: Course) = c.repo.removeCourse(course)

    fun setLevel(course: Course, level: Level) = c.repo.setLevel(course, level)
    fun setEnergy(energy: Energy) = c.repo.updateSettings { it.copy(energy = energy) }
    fun setSound(on: Boolean) = c.repo.updateSettings { it.copy(sound = on) }
    fun setAutoSpeak(on: Boolean) = c.repo.updateSettings { it.copy(autoSpeak = on) }
    fun setSpeechRate(rate: Float) = c.repo.updateSettings { it.copy(speechRate = rate) }
    fun installVoiceIntent() = c.voice.installVoiceIntent()

    fun selectProvider(provider: AiProvider?) {
        c.repo.updateSettings { it.copy(provider = provider?.id) }
        _provider.value = ProviderUi()
    }

    fun hasKey(provider: AiProvider) = c.keys.has(provider.id)

    fun modelFor(provider: AiProvider) = c.tutor.modelFor(provider)

    fun setModel(provider: AiProvider, model: String) =
        c.repo.updateSettings { it.copy(models = it.models + (provider.id to model.trim())) }

    fun saveKey(provider: AiProvider, key: String) {
        if (key.isNotBlank()) c.keys.put(provider.id, key)
    }

    fun clearKey(provider: AiProvider) {
        c.keys.put(provider.id, "")
        _provider.value = ProviderUi()
    }

    /** Uses the typed key if there is one, otherwise the stored key. */
    private fun keyFor(provider: AiProvider, typed: String): String? =
        typed.trim().ifBlank { null } ?: c.keys.get(provider.id)

    fun testProvider(provider: AiProvider, typedKey: String, failMessage: (String) -> String, okMessage: (String) -> String) {
        val key = keyFor(provider, typedKey) ?: return
        _provider.update { it.copy(testing = true, result = null) }
        viewModelScope.launch {
            runCatching { c.tutor.test(provider, key, modelFor(provider)) }
                .onSuccess { reply ->
                    c.keys.put(provider.id, key)
                    _provider.update { it.copy(testing = false, success = true, result = okMessage(reply)) }
                }
                .onFailure { e -> _provider.update { it.copy(testing = false, success = false, result = failMessage(describe(e))) } }
        }
    }

    fun loadModels(provider: AiProvider, typedKey: String, failMessage: (String) -> String) {
        val key = keyFor(provider, typedKey) ?: return
        _provider.update { it.copy(testing = true, result = null) }
        viewModelScope.launch {
            runCatching { c.tutor.listModels(provider, key) }
                .onSuccess { models -> _provider.update { it.copy(testing = false, models = models) } }
                .onFailure { e -> _provider.update { it.copy(testing = false, success = false, result = failMessage(describe(e))) } }
        }
    }

    fun resetCourse() {
        c.repo.state.value.course?.let(c.repo::resetCourse)
    }

    private fun describe(e: Throwable): String = when ((e as? AiException)?.kind) {
        AiException.Kind.AUTH -> "invalid key (401/403)"
        AiException.Kind.RATE_LIMIT -> "rate limited or server busy"
        AiException.Kind.NETWORK -> "no connection"
        AiException.Kind.NO_KEY -> "no key"
        else -> e.message?.take(140) ?: "unknown error"
    }

    private fun registerOf(name: String): Register = when (name.lowercase()) {
        "colloquial" -> Register.COLLOQUIAL
        "slang" -> Register.SLANG
        "filler" -> Register.FILLER
        "formal" -> Register.FORMAL
        else -> Register.NEUTRAL
    }
}
