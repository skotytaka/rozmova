package app.rozmova.ui

import kotlinx.coroutines.flow.MutableStateFlow

enum class Tab(val emoji: String) { CHAT("💬"), QUESTS("🎯"), SAY("🧠"), SPEED("⚡"), WORDS("📦") }

/** Cross-screen hand-offs: inserting a word into the chat, sending a phrase to the checker. */
class SharedUiState {
    val tab = MutableStateFlow(Tab.CHAT)
    val chatDraft = MutableStateFlow("")
    val checkRequest = MutableStateFlow<String?>(null)

    fun insertIntoChat(text: String) {
        val current = chatDraft.value.trimEnd()
        chatDraft.value = if (current.isEmpty()) "$text " else "$current $text "
        tab.value = Tab.CHAT
    }

    fun sendToChecker(text: String) {
        checkRequest.value = text
        tab.value = Tab.SAY
    }
}
