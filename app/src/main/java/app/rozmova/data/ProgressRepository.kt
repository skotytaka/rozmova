package app.rozmova.data

import android.content.Context
import androidx.core.util.AtomicFile
import app.rozmova.content.Courses
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.Tr
import app.rozmova.core.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

/** A reward to celebrate in the UI. */
data class Reward(val xp: Int, val reason: Tr)

enum class Counter { MESSAGES, LINKERS, LOOKUPS, PRACTICE }

enum class Mission(val counter: Counter, val target: Int, val xp: Int) {
    CHAT(Counter.MESSAGES, 3, 20),
    LINK(Counter.LINKERS, 2, 25),
    LOOKUP(Counter.LOOKUPS, 3, 20),
    PRACTICE(Counter.PRACTICE, 1, 30);

    /** Missions name the partner and linking words of the course being practised. */
    fun label(course: Course?): Tr {
        val content = course?.let(Courses::of)
        val partner = content?.partner?.name
        val linkers = content?.linkers?.all?.take(2)?.joinToString()
        return when (this) {
            CHAT -> if (partner != null) tr("$partner чекає: надішли 3 повідомлення", "$partner is waiting: send 3 messages") else tr("Надішли 3 повідомлення в чаті", "Send 3 chat messages")
            LINK -> if (linkers != null) tr("Використай 2 живі зв'язки ($linkers…)", "Use 2 linking words ($linkers…)") else tr("Використай 2 живі зв'язки", "Use 2 linking words")
            LOOKUP -> tr("Розбери 3 слова дотиком", "Look up 3 words by tapping them")
            PRACTICE -> tr("Пройди квест, бліц або повторення", "Finish a quest, speed round or review")
        }
    }
}

/**
 * Single source of truth for progress and settings. State lives in memory and is
 * written to disk shortly after each change, atomically, so a crash never leaves
 * a half-written file.
 */
class ProgressRepository(context: Context, private val scope: CoroutineScope) {

    private val file = AtomicFile(File(context.filesDir, "progress.json"))
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false; coerceInputValues = true }

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _rewards = MutableSharedFlow<Reward>(extraBufferCapacity = 16)
    val rewards: SharedFlow<Reward> = _rewards

    private var saveJob: Job? = null

    init {
        refreshDay()
    }

    val lang: Lang get() = Lang.fromCode(_state.value.settings.lang)

    fun update(transform: (AppState) -> AppState) {
        _state.update(transform)
        scheduleSave()
    }

    fun updateSettings(transform: (Settings) -> Settings) = update { it.copy(settings = transform(it.settings)) }

    fun updateCourse(course: Course, transform: (CourseProgress) -> CourseProgress) = update { s ->
        s.copy(courses = s.courses + (course.code to transform(s.progress(course))))
    }

    // Courses

    /** Starts a course, or simply switches to it if it was started before. */
    fun startCourse(course: Course, level: Level) {
        update { s ->
            val existing = s.courses[course.code]
            val progress = existing ?: CourseProgress(
                level = level,
                words = starterWords(course),
                startedAt = System.currentTimeMillis(),
            )
            s.copy(courses = s.courses + (course.code to progress), activeCourse = course.code)
        }
    }

    fun switchCourse(course: Course) {
        if (course.code in _state.value.courses) update { it.copy(activeCourse = course.code) }
    }

    /** Removes a course and its progress; the active course moves to another one if needed. */
    fun removeCourse(course: Course) = update { s ->
        val rest = s.courses - course.code
        val active = if (s.activeCourse == course.code) s.copy(courses = rest).myCourses.firstOrNull()?.code else s.activeCourse
        s.copy(courses = rest, activeCourse = active)
    }

    fun setLevel(course: Course, level: Level) = updateCourse(course) { it.copy(level = level) }

    /** Resets the daily counters when the date changes; call when the app comes to the foreground. */
    fun refreshDay() {
        val today = today()
        if (_state.value.daily.day != today) update { it.copy(daily = Daily(day = today)) }
    }

    /** Streak as the user should see it: a missed day shows as broken until they practise again. */
    fun visibleStreak(state: AppState = _state.value): Int =
        if (state.lastActiveDay >= today() - 1) state.streak else 0

    /** Adds XP to [course], or to the active course when none is given. */
    fun award(xp: Int, reason: Tr, course: Course? = null) {
        if (xp <= 0) return
        val target = course ?: _state.value.course ?: return
        update { s ->
            val marked = markActive(s)
            val progress = marked.progress(target)
            marked.copy(
                daily = marked.daily.copy(xp = marked.daily.xp + xp),
                courses = marked.courses + (target.code to progress.copy(xp = progress.xp + xp)),
            )
        }
        _rewards.tryEmit(Reward(xp, reason))
    }

    /** Counts progress toward today's missions and pays out any that were just completed. */
    fun track(counter: Counter, amount: Int = 1) {
        refreshDay()
        update { s ->
            val d = s.daily
            s.copy(
                daily = when (counter) {
                    Counter.MESSAGES -> d.copy(messages = d.messages + amount)
                    Counter.LINKERS -> d.copy(linkers = d.linkers + amount)
                    Counter.LOOKUPS -> d.copy(lookups = d.lookups + amount)
                    Counter.PRACTICE -> d.copy(practice = d.practice + amount)
                },
            )
        }
        val daily = _state.value.daily
        for (mission in Mission.entries.filter { it.counter == counter }) {
            if (mission.name !in daily.claimed && progress(daily, mission) >= mission.target) {
                update { it.copy(daily = it.daily.copy(claimed = it.daily.claimed + mission.name)) }
                award(mission.xp, tr("Місія: ", "Mission: ") + mission.label(_state.value.course))
            }
        }
    }

    fun progress(daily: Daily, mission: Mission): Int = when (mission.counter) {
        Counter.MESSAGES -> daily.messages
        Counter.LINKERS -> daily.linkers
        Counter.LOOKUPS -> daily.lookups
        Counter.PRACTICE -> daily.practice
    }

    // Saved words and spaced repetition

    fun hasWord(course: Course, text: String) =
        _state.value.progress(course).words.any { it.text.equals(text.trim(), ignoreCase = true) }

    fun saveWord(course: Course, text: String, meanings: Map<String, String>, note: String): Boolean {
        if (text.isBlank() || hasWord(course, text)) return false
        val word = SavedWord(text.trim(), meanings, note.trim(), box = 0, dueDay = today(), addedAt = System.currentTimeMillis())
        updateCourse(course) { it.copy(words = listOf(word) + it.words) }
        return true
    }

    fun removeWord(course: Course, text: String) = updateCourse(course) { p -> p.copy(words = p.words.filterNot { it.text == text }) }

    fun review(course: Course, text: String, correct: Boolean) {
        val today = today()
        updateCourse(course) { p ->
            p.copy(
                words = p.words.map { w ->
                    if (w.text != text) w
                    else if (correct) {
                        val box = (w.box + 1).coerceAtMost(INTERVALS.lastIndex)
                        w.copy(box = box, dueDay = today + INTERVALS[box])
                    } else w.copy(box = 0, dueDay = today)
                },
            )
        }
    }

    fun dueWords(course: Course, state: AppState = _state.value): List<SavedWord> =
        state.progress(course).words.filter { it.dueDay <= today() }

    // Chat

    fun appendChat(course: Course, entry: ChatEntry) = updateCourse(course) { p -> p.copy(chat = (p.chat + entry).takeLast(MAX_CHAT)) }

    /** Clears progress in the active course only; other courses and settings stay. */
    fun resetCourse(course: Course) {
        val level = _state.value.progress(course).level
        updateCourse(course) {
            CourseProgress(level = level, words = starterWords(course), startedAt = it.startedAt)
        }
    }

    private fun starterWords(course: Course): List<SavedWord> {
        val today = today()
        return Courses.of(course).starterWords.map { w ->
            SavedWord(w.text, Lang.entries.associate { it.code to w.meaning[it] }, box = 1, dueDay = today)
        }
    }

    private fun markActive(s: AppState): AppState {
        val today = today()
        if (s.lastActiveDay == today) return s
        val streak = if (s.lastActiveDay == today - 1) s.streak + 1 else 1
        return s.copy(streak = streak, bestStreak = maxOf(s.bestStreak, streak), lastActiveDay = today)
    }

    private fun load(): AppState = runCatching {
        if (!file.baseFile.exists()) AppState()
        else json.decodeFromString(AppState.serializer(), file.readFully().decodeToString())
    }.getOrElse { AppState() }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = scope.launch(Dispatchers.IO) {
            delay(300)
            write(_state.value)
        }
    }

    private fun write(state: AppState) {
        val stream = file.startWrite()
        runCatching {
            stream.write(json.encodeToString(AppState.serializer(), state).encodeToByteArray())
            file.finishWrite(stream)
        }.onFailure { file.failWrite(stream) }
    }

    companion object {
        /** Days until a word comes back, indexed by Leitner box. */
        val INTERVALS = intArrayOf(0, 1, 2, 4, 8, 16)
        private const val MAX_CHAT = 80

        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
