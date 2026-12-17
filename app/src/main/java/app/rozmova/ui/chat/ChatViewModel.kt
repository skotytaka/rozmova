package app.rozmova.ui.chat

import androidx.lifecycle.viewModelScope
import app.rozmova.AppContainer
import app.rozmova.content.Line
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.Tr
import app.rozmova.core.localized
import app.rozmova.data.ChatEntry
import app.rozmova.data.Counter
import app.rozmova.ui.CourseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(c: AppContainer, course: Course) : CourseViewModel(c, course) {

    val draft = c.ui.chatDraft

    private val _typing = MutableStateFlow(false)
    val typing: StateFlow<Boolean> = _typing.asStateFlow()

    /** Suggested answers; replaced by whatever the latest reply offers. */
    private val _suggestions = MutableStateFlow(currentTurnSuggestions())
    val suggestions: StateFlow<List<Line>> = _suggestions.asStateFlow()

    private val _fallbackNotice = MutableStateFlow(false)
    val fallbackNotice: StateFlow<Boolean> = _fallbackNotice.asStateFlow()

    init {
        if (progress.chat.isEmpty()) startTopic(progress.topicId)
    }

    fun setDraft(text: String) {
        draft.value = text
    }

    fun startTopic(id: String) {
        val topic = content.topic(id)
        val opener = topic.turns.first()
        c.repo.updateCourse(course) { it.copy(topicId = topic.id, topicTurn = 0, chat = listOf(botEntry(opener.prompt.text, opener.prompt.tr, opener.tip, false))) }
        _suggestions.value = opener.suggestions
        _fallbackNotice.value = false
    }

    fun randomTopic() {
        val others = content.topics.filter { it.id != progress.topicId }
        startTopic(others.random().id)
    }

    fun toggleTranslation(id: Long) = c.repo.updateCourse(course) { p ->
        p.copy(chat = p.chat.map { if (it.id == id) it.copy(showTranslation = !it.showTranslation) else it })
    }

    fun toggleAllTranslations() = c.repo.updateSettings { it.copy(showAllTranslations = !it.showAllTranslations) }

    fun lastUserMessage(): String? = progress.chat.lastOrNull { it.fromUser }?.text

    fun checkLast() {
        lastUserMessage()?.let(c.ui::sendToChecker)
    }

    fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || _typing.value) return
        draft.value = ""
        val history = progress.chat
        c.repo.appendChat(course, ChatEntry(id = nextId(), fromUser = true, text = text))

        val linkers = content.linkers.found(text)
        c.repo.track(Counter.MESSAGES)
        if (linkers.isNotEmpty()) {
            c.repo.track(Counter.LINKERS, linkers.size)
            c.repo.award(25, localized { it.rewardLinker }, course)
        } else {
            c.repo.award(10, localized { it.rewardMessage }, course)
        }

        _typing.value = true
        viewModelScope.launch {
            val lang = c.repo.lang
            val topic = content.topic(progress.topicId)
            var usedAi = false
            if (c.tutor.isEnabled) {
                runCatching { c.tutor.reply(history, text, topic.title[Lang.EN], state.value.settings.energy, lang, course, progress.level) }
                    .onSuccess { reply ->
                        usedAi = true
                        c.repo.appendChat(
                            course,
                            ChatEntry(
                                id = nextId(),
                                fromUser = false,
                                text = reply.text,
                                translations = mapOf(lang.code to reply.translation),
                                tips = if (reply.tip.isBlank()) emptyMap() else mapOf(lang.code to reply.tip),
                                viaAi = true,
                            ),
                        )
                        _suggestions.value = emptyList()
                        speakIfWanted(reply.text)
                    }
                _fallbackNotice.value = !usedAi
            }
            if (!usedAi) {
                val reply = kit.partner.reply(text, topic, progress.topicTurn)
                c.repo.updateCourse(course) { it.copy(topicTurn = reply.nextTurn) }
                c.repo.appendChat(course, botEntry(reply.line.text, reply.line.tr, reply.tip, false))
                _suggestions.value = reply.suggestions
                speakIfWanted(reply.line.text)
            }
            _typing.value = false
        }
    }

    private fun speakIfWanted(text: String) {
        if (state.value.settings.autoSpeak) c.voice.speak(text)
    }

    private fun currentTurnSuggestions(): List<Line> {
        val topic = content.topic(progress.topicId)
        return topic.turns.getOrNull(progress.topicTurn)?.suggestions ?: topic.turns.first().suggestions
    }

    private fun botEntry(sk: String, translation: Tr, tip: Tr?, viaAi: Boolean) = ChatEntry(
        id = nextId(),
        fromUser = false,
        text = sk,
        translations = Lang.entries.associate { it.code to translation[it] },
        tips = tip?.let { t -> Lang.entries.associate { it.code to t[it] } }.orEmpty(),
        viaAi = viaAi,
    )

    private var lastId = 0L

    private fun nextId(): Long {
        lastId = maxOf(System.currentTimeMillis(), lastId + 1)
        return lastId
    }
}
