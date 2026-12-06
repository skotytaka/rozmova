package app.hovor.data

import android.content.Context
import androidx.core.util.AtomicFile
import app.hovor.core.Lang
import app.hovor.core.Tr
import app.hovor.core.tr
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

enum class Mission(val counter: Counter, val target: Int, val xp: Int, val label: Tr) {
    CHAT(Counter.MESSAGES, 3, 20, tr("Напиши Samovi 3 повідомлення", "Send Samo 3 messages")),
    LINK(Counter.LINKERS, 2, 25, tr("Використай 2 живі зв'язки (inak, čiže…)", "Use 2 linking words (inak, čiže…)")),
    LOOKUP(Counter.LOOKUPS, 3, 20, tr("Розбери 3 слова дотиком", "Look up 3 words by tapping them")),
    PRACTICE(Counter.PRACTICE, 1, 30, tr("Пройди квест, бліц або повторення", "Finish a quest, speed round or review")),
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
        if (!_state.value.seeded) update { it.copy(words = StarterWords.all(today()), seeded = true) }
    }

    val lang: Lang get() = Lang.fromCode(_state.value.settings.lang)

    fun update(transform: (AppState) -> AppState) {
        _state.update(transform)
        scheduleSave()
    }

    fun updateSettings(transform: (Settings) -> Settings) = update { it.copy(settings = transform(it.settings)) }

    /** Resets the daily counters when the date changes; call when the app comes to the foreground. */
    fun refreshDay() {
        val today = today()
        if (_state.value.daily.day != today) update { it.copy(daily = Daily(day = today)) }
    }

    /** Streak as the user should see it: a missed day shows as broken until they practise again. */
    fun visibleStreak(state: AppState = _state.value): Int =
        if (state.lastActiveDay >= today() - 1) state.streak else 0

    fun award(xp: Int, reason: Tr) {
        if (xp <= 0) return
        update { s ->
            val marked = markActive(s)
            marked.copy(xp = marked.xp + xp, daily = marked.daily.copy(xp = marked.daily.xp + xp))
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
                award(mission.xp, tr("Місія: ", "Mission: ") + mission.label)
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

    fun hasWord(sk: String) = _state.value.words.any { it.sk.equals(sk, ignoreCase = true) }

    fun saveWord(sk: String, meanings: Map<String, String>, note: String): Boolean {
        if (hasWord(sk)) return false
        val word = SavedWord(sk.trim(), meanings, note.trim(), box = 0, dueDay = today(), addedAt = System.currentTimeMillis())
        update { it.copy(words = listOf(word) + it.words) }
        return true
    }

    fun removeWord(sk: String) = update { s -> s.copy(words = s.words.filterNot { it.sk == sk }) }

    fun review(sk: String, correct: Boolean) {
        val today = today()
        update { s ->
            s.copy(
                words = s.words.map { w ->
                    if (w.sk != sk) w
                    else if (correct) {
                        val box = (w.box + 1).coerceAtMost(INTERVALS.lastIndex)
                        w.copy(box = box, dueDay = today + INTERVALS[box])
                    } else w.copy(box = 0, dueDay = today)
                },
            )
        }
    }

    fun dueWords(state: AppState = _state.value): List<SavedWord> = state.words.filter { it.dueDay <= today() }

    // Chat

    fun appendChat(entry: ChatEntry) = update { s -> s.copy(chat = (s.chat + entry).takeLast(MAX_CHAT)) }

    fun resetProgress() {
        val keep = _state.value.settings
        _state.value = AppState(settings = keep, words = StarterWords.all(today()), seeded = true, daily = Daily(day = today()))
        scheduleSave()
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
