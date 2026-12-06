package app.hovor.ui.say

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.hovor.AppContainer
import app.hovor.ai.AiCheck
import app.hovor.ai.AiTranslation
import app.hovor.core.localized
import app.hovor.engine.OfflineTranslator
import app.hovor.engine.PhraseChecker
import app.hovor.engine.Tone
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

class SayViewModel(private val c: AppContainer) : ViewModel() {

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
                if (request != null) {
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
        if (text != lastTranslated) c.repo.award(15, localized { it.rewardSay })
        lastTranslated = text
        val lang = c.repo.lang
        if (!c.tutor.isEnabled) {
            _translation.value = TranslateResult.Offline(c.translator.translate(text))
            return
        }
        _translation.value = TranslateResult.Loading
        viewModelScope.launch {
            _translation.value = runCatching { c.tutor.translate(text, tone.value, lang) }
                .map { TranslateResult.Ai(it) as TranslateResult }
                .getOrElse { TranslateResult.Offline(c.translator.translate(text)) }
        }
    }

    fun runCheck() {
        val text = phrase.value.trim()
        if (text.isEmpty() || _check.value == CheckResult.Loading) return
        if (text != lastChecked) c.repo.award(10, localized { it.rewardCheck })
        lastChecked = text
        val lang = c.repo.lang
        if (!c.tutor.isEnabled) {
            _check.value = CheckResult.Offline(c.checker.check(text))
            return
        }
        _check.value = CheckResult.Loading
        viewModelScope.launch {
            _check.value = runCatching { c.tutor.check(text, lang) }
                .map { CheckResult.Ai(text, it) as CheckResult }
                .getOrElse { CheckResult.Offline(c.checker.check(text)) }
        }
    }
}
