package app.hovor.data

import kotlinx.serialization.Serializable

enum class Energy { LOW, NORMAL, HIGH }

@Serializable
data class Settings(
    val lang: String = "uk",
    val energy: Energy = Energy.NORMAL,
    val sound: Boolean = true,
    val speechRate: Float = 0.9f,
    val autoSpeak: Boolean = false,
    val showAllTranslations: Boolean = false,
    /** Selected AI provider id, or null for offline mode. */
    val provider: String? = null,
    /** Model override per provider id. */
    val models: Map<String, String> = emptyMap(),
)

@Serializable
data class SavedWord(
    val sk: String,
    /** Meaning keyed by language code, so switching languages keeps what we know. */
    val meanings: Map<String, String>,
    val note: String = "",
    /** Leitner box 0..5; higher boxes come back less often. */
    val box: Int = 0,
    val dueDay: Long = 0,
    val addedAt: Long = 0,
)

@Serializable
data class ChatEntry(
    val id: Long,
    val fromUser: Boolean,
    val sk: String,
    val translations: Map<String, String> = emptyMap(),
    val tips: Map<String, String> = emptyMap(),
    val showTranslation: Boolean = false,
    val viaAi: Boolean = false,
)

@Serializable
data class Daily(
    val day: Long = -1,
    val messages: Int = 0,
    val linkers: Int = 0,
    val lookups: Int = 0,
    val practice: Int = 0,
    val xp: Int = 0,
    val claimed: Set<String> = emptySet(),
)

@Serializable
data class AppState(
    val xp: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDay: Long = -1,
    val daily: Daily = Daily(),
    val completedQuests: Set<String> = emptySet(),
    val words: List<SavedWord> = emptyList(),
    val chat: List<ChatEntry> = emptyList(),
    val topicId: String = "daily",
    val topicTurn: Int = 0,
    val speedBest: Int = 0,
    val settings: Settings = Settings(),
    val seeded: Boolean = false,
)
