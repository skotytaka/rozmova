package app.hovor.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.hovor.AppContainer
import app.hovor.content.Line
import app.hovor.content.Linkers
import app.hovor.content.Topics
import app.hovor.core.Lang
import app.hovor.core.Tr
import app.hovor.core.localized
import app.hovor.data.ChatEntry
import app.hovor.data.Counter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(private val c: AppContainer) : ViewModel() {

    val state = c.repo.state
    val draft = c.ui.chatDraft

    private val _typing = MutableStateFlow(false)
    val typing: StateFlow<Boolean> = _typing.asStateFlow()

    /** Suggested answers; replaced by whatever the latest reply offers. */
    private val _suggestions = MutableStateFlow(currentTurnSuggestions())
    val suggestions: StateFlow<List<Line>> = _suggestions.asStateFlow()

    private val _fallbackNotice = MutableStateFlow(false)
    val fallbackNotice: StateFlow<Boolean> = _fallbackNotice.asStateFlow()

    init {
        if (state.value.chat.isEmpty()) startTopic(state.value.topicId)
    }

    fun setDraft(text: String) {
        draft.value = text
    }

    fun startTopic(id: String) {
        val topic = Topics.byId(id)
        val opener = topic.turns.first()
        c.repo.update { it.copy(topicId = topic.id, topicTurn = 0, chat = listOf(botEntry(opener.samo.sk, opener.samo.tr, opener.tip, false))) }
        _suggestions.value = opener.suggestions
        _fallbackNotice.value = false
    }

    fun randomTopic() {
        val others = Topics.all.filter { it.id != state.value.topicId }
        startTopic(others.random().id)
    }

    fun toggleTranslation(id: Long) = c.repo.update { s ->
        s.copy(chat = s.chat.map { if (it.id == id) it.copy(showTranslation = !it.showTranslation) else it })
    }

    fun toggleAllTranslations() = c.repo.updateSettings { it.copy(showAllTranslations = !it.showAllTranslations) }

    fun lastUserMessage(): String? = state.value.chat.lastOrNull { it.fromUser }?.sk

    fun checkLast() {
        lastUserMessage()?.let(c.ui::sendToChecker)
    }

    fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || _typing.value) return
        draft.value = ""
        val history = state.value.chat
        c.repo.appendChat(ChatEntry(id = nextId(), fromUser = true, sk = text))

        val linkers = Linkers.found(text)
        c.repo.track(Counter.MESSAGES)
        if (linkers.isNotEmpty()) {
            c.repo.track(Counter.LINKERS, linkers.size)
            c.repo.award(25, localized { it.rewardLinker })
        } else {
            c.repo.award(10, localized { it.rewardMessage })
        }

        _typing.value = true
        viewModelScope.launch {
            val lang = c.repo.lang
            val topic = Topics.byId(state.value.topicId)
            var usedAi = false
            if (c.tutor.isEnabled) {
                runCatching { c.tutor.reply(history, text, topic.title[Lang.EN], state.value.settings.energy, lang) }
                    .onSuccess { reply ->
                        usedAi = true
                        c.repo.appendChat(
                            ChatEntry(
                                id = nextId(),
                                fromUser = false,
                                sk = reply.sk,
                                translations = mapOf(lang.code to reply.translation),
                                tips = if (reply.tip.isBlank()) emptyMap() else mapOf(lang.code to reply.tip),
                                viaAi = true,
                            ),
                        )
                        _suggestions.value = emptyList()
                        speakIfWanted(reply.sk)
                    }
                _fallbackNotice.value = !usedAi
            }
            if (!usedAi) {
                val reply = c.samo.reply(text, topic, state.value.topicTurn)
                c.repo.update { it.copy(topicTurn = reply.nextTurn) }
                c.repo.appendChat(botEntry(reply.line.sk, reply.line.tr, reply.tip, false))
                _suggestions.value = reply.suggestions
                speakIfWanted(reply.line.sk)
            }
            _typing.value = false
        }
    }

    private fun speakIfWanted(text: String) {
        if (state.value.settings.autoSpeak) c.voice.speak(text)
    }

    private fun currentTurnSuggestions(): List<Line> {
        val s = state.value
        val topic = Topics.byId(s.topicId)
        return topic.turns.getOrNull(s.topicTurn)?.suggestions ?: topic.turns.first().suggestions
    }

    private fun botEntry(sk: String, translation: Tr, tip: Tr?, viaAi: Boolean) = ChatEntry(
        id = nextId(),
        fromUser = false,
        sk = sk,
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
