package app.rozmova.ui.say

import androidx.lifecycle.viewModelScope
import app.rozmova.AppContainer
import app.rozmova.ai.AiCheck
import app.rozmova.ai.AiTranslation
import app.rozmova.core.Course
import app.rozmova.core.localized
import app.rozmova.engine.OfflineTranslator
import app.rozmova.engine.PhraseChecker
import app.rozmova.engine.Tone
import app.rozmova.ui.CourseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TranslateResult {
    data object Loading : TranslateResult
    data class Ai(val result: AiTranslation) : TranslateResult
    data class Offline(val result: OfflineTranslator.Result) : TranslateResult
}

sealed interface CheckResult {
    data object Loading : CheckResult
    data class Ai(val text: String, val result: AiCheck) : CheckResult
    data class Offline(val report: PhraseChecker.Report) : CheckResult
}

class SayViewModel(c: AppContainer, course: Course) : CourseViewModel(c, course) {

    val thought = MutableStateFlow("")
    val phrase = MutableStateFlow("")
    val tone = MutableStateFlow(Tone.FRIENDLY)

    private val _translation = MutableStateFlow<TranslateResult?>(null)
    val translation: StateFlow<TranslateResult?> = _translation.asStateFlow()

    private val _check = MutableStateFlow<CheckResult?>(null)
    val check: StateFlow<CheckResult?> = _check.asStateFlow()

    private var lastTranslated = ""
    private var lastChecked = ""

    init {
        viewModelScope.launch {
            c.ui.checkRequest.collect { request ->
                // Every course has its own screen; only the one on display takes the hand-off.
                if (request != null && state.value.activeCourse == course.code) {
                    phrase.value = request
                    c.ui.checkRequest.value = null
                    runCheck()
                }
            }
        }
    }

    fun translate() {
        val text = thought.value.trim()
        if (text.isEmpty() || _translation.value == TranslateResult.Loading) return
        if (text != lastTranslated) c.repo.award(15, localized { it.rewardSay }, course)
        lastTranslated = text
        val lang = c.repo.lang
        if (!c.tutor.isEnabled) {
            _translation.value = TranslateResult.Offline(kit.translator.translate(text))
            return
        }
        _translation.value = TranslateResult.Loading
        viewModelScope.launch {
            _translation.value = runCatching { c.tutor.translate(text, tone.value, lang, course) }
                .map { TranslateResult.Ai(it) as TranslateResult }
                .getOrElse { TranslateResult.Offline(kit.translator.translate(text)) }
        }
    }

    fun runCheck() {
        val text = phrase.value.trim()
        if (text.isEmpty() || _check.value == CheckResult.Loading) return
        if (text != lastChecked) c.repo.award(10, localized { it.rewardCheck }, course)
        lastChecked = text
        val lang = c.repo.lang
        if (!c.tutor.isEnabled) {
            _check.value = CheckResult.Offline(kit.checker.check(text))
            return
        }
        _check.value = CheckResult.Loading
        viewModelScope.launch {
            _check.value = runCatching { c.tutor.check(text, lang, course) }
                .map { CheckResult.Ai(text, it) as CheckResult }
                .getOrElse { CheckResult.Offline(kit.checker.check(text)) }
        }
    }
}
