package app.rozmova.data

import app.rozmova.core.Course
import kotlinx.serialization.Serializable

enum class Energy { LOW, NORMAL, HIGH }

/** Self-assessed level; it shapes AI replies and how much help the app shows. */
enum class Level { A1, A2, B1, B2 }

@Serializable
data class Settings(
    val lang: String = "uk",
    val energy: Energy = Energy.NORMAL,
    val sound: Boolean = true,
    val speechRate: Float = 0.9f,
    val autoSpeak: Boolean = false,
    val showAllTranslations: Boolean = false,
    /** XP to earn per day; the Today sheet shows progress towards it. */
    val dailyGoal: Int = 60,
    /** Selected AI provider id, or null for offline mode. */
    val provider: String? = null,
    /** Model override per provider id. */
    val models: Map<String, String> = emptyMap(),
)

@Serializable
data class SavedWord(
    val text: String,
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
    val text: String,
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

/** Everything that belongs to one language being learned. */
@Serializable
data class CourseProgress(
    val level: Level = Level.A2,
    val xp: Int = 0,
    val completedQuests: Set<String> = emptySet(),
    val words: List<SavedWord> = emptyList(),
    val chat: List<ChatEntry> = emptyList(),
    val topicId: String = "",
    val topicTurn: Int = 0,
    val speedBest: Int = 0,
    val startedAt: Long = 0,
)

/**
 * Streak and daily missions are shared, because the habit is what matters;
 * XP, ranks, words and chats are kept per course.
 */
@Serializable
data class AppState(
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDay: Long = -1,
    val daily: Daily = Daily(),
    val courses: Map<String, CourseProgress> = emptyMap(),
    /** Null until the learner finishes the first-run setup. */
    val activeCourse: String? = null,
    val settings: Settings = Settings(),
) {
    val course: Course? get() = Course.fromCode(activeCourse)

    /** Courses in the order they were started. */
    val myCourses: List<Course>
        get() = courses.entries.sortedBy { it.value.startedAt }.mapNotNull { Course.fromCode(it.key) }

    fun progress(course: Course): CourseProgress = courses[course.code] ?: CourseProgress()

    val totalXp: Int get() = courses.values.sumOf { it.xp }
}
