package app.rozmova.ui.words

import androidx.lifecycle.viewModelScope
import app.rozmova.AppContainer
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.localized
import app.rozmova.data.Counter
import app.rozmova.data.SavedWord
import app.rozmova.ui.CourseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class RecallQuestion(
    val word: SavedWord,
    /** True: show the word and pick its meaning. False: the other way round. */
    val fromWord: Boolean,
    val prompt: String,
    val options: List<String>,
    val answer: String,
)

data class Recall(
    val secondsLeft: Int = RECALL_SECONDS,
    val correct: Int = 0,
    val question: RecallQuestion? = null,
    /** Set after a wrong pick so the right answer is shown before moving on. */
    val wrong: Pair<String, String>? = null,
    val picked: String? = null,
    val over: Boolean = false,
) {
    companion object {
        const val RECALL_SECONDS = 45
    }
}

class WordsViewModel(c: AppContainer, course: Course) : CourseViewModel(c, course) {

    private val _recall = MutableStateFlow<Recall?>(null)
    val recall: StateFlow<Recall?> = _recall.asStateFlow()

    private var timer: Job? = null
    private var queue = ArrayDeque<SavedWord>()

    fun meaningOf(word: SavedWord, lang: Lang): String =
        word.meanings[lang.code] ?: word.meanings.values.firstOrNull().orEmpty()

    fun dueCount() = c.repo.dueWords(course).size

    fun useInChat(word: SavedWord) = c.ui.insertIntoChat(word.text)

    fun remove(word: SavedWord) = c.repo.removeWord(course, word.text)

    fun add(word: String, meaning: String, note: String): Boolean {
        if (word.isBlank() || meaning.isBlank()) return false
        val saved = c.repo.saveWord(course, word, mapOf(c.repo.lang.code to meaning.trim()), note)
        if (saved) c.repo.award(5, localized { it.rewardNewWord }, course)
        return saved
    }

    // Recall game

    fun startRecall() {
        val words = progress.words
        if (words.size < MIN_WORDS) return
        val due = c.repo.dueWords(course).shuffled()
        val rest = words.filterNot { w -> due.any { it.text == w.text } }.shuffled()
        queue = ArrayDeque(due + rest)
        _recall.value = Recall(question = nextQuestion())
        timer?.cancel()
        timer = viewModelScope.launch {
            while (isActive && (_recall.value?.secondsLeft ?: 0) > 0) {
                delay(1_000)
                _recall.update { it?.copy(secondsLeft = it.secondsLeft - 1) }
            }
            finishRecall()
        }
    }

    fun pick(option: String) {
        val r = _recall.value ?: return
        val q = r.question ?: return
        if (r.over || r.picked != null) return
        val correct = option == q.answer
        c.repo.review(course, q.word.text, correct)
        if (correct) {
            c.effects.success()
            c.repo.award(5, localized { it.rewardRecall }, course)
        } else {
            c.effects.miss()
        }
        val wrong = if (correct) null else q.word.text to meaningOf(q.word, c.repo.lang)
        _recall.update { it?.copy(picked = option, correct = it.correct + if (correct) 1 else 0, wrong = wrong) }
        viewModelScope.launch {
            delay(if (correct) 450 else 1_600)
            _recall.update { if (it == null || it.over) it else it.copy(question = nextQuestion(), picked = null, wrong = null) }
        }
    }

    fun closeRecall() {
        timer?.cancel()
        _recall.value = null
    }

    private fun finishRecall() {
        val r = _recall.value ?: return
        if (r.over) return
        if (r.correct > 0) c.repo.track(Counter.PRACTICE)
        _recall.value = r.copy(over = true, secondsLeft = 0)
    }

    private fun nextQuestion(): RecallQuestion? {
        val words = progress.words
        if (words.size < MIN_WORDS) return null
        if (queue.isEmpty()) queue = ArrayDeque(words.shuffled())
        val word = queue.removeFirst()
        val lang = c.repo.lang
        val fromWord = Math.random() < 0.5
        val others = words.filter { it.text != word.text }.shuffled().take(3)
        return if (fromWord) {
            val answer = meaningOf(word, lang)
            RecallQuestion(word, true, word.text, (others.map { meaningOf(it, lang) } + answer).distinct().shuffled(), answer)
        } else {
            RecallQuestion(word, false, meaningOf(word, lang), (others.map { it.text } + word.text).shuffled(), word.text)
        }
    }

    override fun onCleared() {
        timer?.cancel()
    }

    companion object {
        const val MIN_WORDS = 4
    }
}
