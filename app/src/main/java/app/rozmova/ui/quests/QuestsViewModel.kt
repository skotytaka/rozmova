package app.rozmova.ui.quests

import androidx.lifecycle.viewModelScope
import app.rozmova.AppContainer
import app.rozmova.content.Line
import app.rozmova.content.Quest
import app.rozmova.core.Course
import app.rozmova.core.localizedFor
import app.rozmova.data.Counter
import app.rozmova.engine.PhraseChecker
import app.rozmova.engine.Text
import app.rozmova.ui.CourseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LogItem {
    data class Npc(val line: Line) : LogItem
    data class Player(val text: String, val feedback: String? = null, val better: String? = null) : LogItem
    data class Finished(val xp: Int, val goalMet: Boolean, val outro: Line) : LogItem
}

data class Arena(
    val quest: Quest,
    val step: Int = 0,
    val log: List<LogItem> = listOf(LogItem.Npc(quest.steps.first().npc)),
    val goalMet: Boolean = false,
    val busy: Boolean = false,
    val finished: Boolean = false,
    val notice: String? = null,
)

class QuestsViewModel(c: AppContainer, course: Course) : CourseViewModel(c, course) {

    private val _arena = MutableStateFlow<Arena?>(null)
    val arena: StateFlow<Arena?> = _arena.asStateFlow()

    fun start(id: String) {
        val quest = content.quest(id) ?: return
        _arena.value = Arena(quest)
    }

    fun close() {
        _arena.value = null
    }

    fun choose(line: Line) = advance(line.text, feedback = null, better = null)

    /** Free answers get checked first; Cyrillic is gently bounced back. */
    fun answer(raw: String, wrongScriptMessage: String) {
        val text = raw.trim()
        val arena = _arena.value ?: return
        if (text.isEmpty() || arena.busy || arena.finished) return
        if (Text.hasCyrillic(text)) {
            _arena.update { it?.copy(notice = wrongScriptMessage) }
            return
        }
        _arena.update { it?.copy(busy = true, notice = null) }
        viewModelScope.launch {
            val lang = c.repo.lang
            val situation = arena.quest.steps[arena.step].npc.text
            val (feedback, better) = if (c.tutor.isEnabled) {
                runCatching { c.tutor.check(text, lang, course, situation) }
                    .map { check ->
                        val issues = check.issues.joinToString("; ") { "${it.fragment} → ${it.fix}" }
                        (check.praise.takeIf { issues.isBlank() } ?: issues) to check.corrected.takeIf { !it.equals(text, ignoreCase = true) && it.isNotBlank() }
                    }
                    .getOrElse { offlineFeedback(text) }
            } else {
                offlineFeedback(text)
            }
            advance(text, feedback, better)
        }
    }

    private fun offlineFeedback(text: String): Pair<String?, String?> {
        val report = kit.checker.check(text)
        val main = report.findings.firstOrNull { it.severity >= PhraseChecker.Severity.TIP }
        return main?.message?.get(c.repo.lang) to report.corrected
    }

    private fun advance(text: String, feedback: String?, better: String?) {
        val arena = _arena.value ?: return
        if (arena.finished) return
        val usedGoal = arena.goalMet || arena.quest.goalWords.any { text.contains(it, ignoreCase = true) }
        val nextStep = arena.step + 1
        val log = arena.log + LogItem.Player(text, feedback, better)
        if (nextStep < arena.quest.steps.size) {
            _arena.value = arena.copy(
                step = nextStep,
                log = log + LogItem.Npc(arena.quest.steps[nextStep].npc),
                goalMet = usedGoal,
                busy = false,
                notice = null,
            )
            return
        }
        val firstTime = arena.quest.id !in progress.completedQuests
        val xp = (if (firstTime) arena.quest.xp else 20) + if (usedGoal) 20 else 0
        c.repo.updateCourse(course) { it.copy(completedQuests = it.completedQuests + arena.quest.id) }
        c.repo.award(xp, localizedFor { s, lang -> s.rewardQuest(arena.quest.title[lang]) }, course)
        c.repo.track(Counter.PRACTICE)
        c.effects.success()
        _arena.value = arena.copy(
            log = log + LogItem.Finished(xp, usedGoal, arena.quest.outro),
            goalMet = usedGoal,
            busy = false,
            finished = true,
        )
    }
}
