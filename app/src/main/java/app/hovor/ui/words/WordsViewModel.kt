package app.hovor.ui.words

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.hovor.AppContainer
import app.hovor.core.Lang
import app.hovor.core.localized
import app.hovor.data.Counter
import app.hovor.data.SavedWord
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
    /** True: show the Slovak word and pick its meaning. False: the other way round. */
    val fromSlovak: Boolean,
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

class WordsViewModel(private val c: AppContainer) : ViewModel() {

    val state = c.repo.state

    private val _recall = MutableStateFlow<Recall?>(null)
    val recall: StateFlow<Recall?> = _recall.asStateFlow()

    private var timer: Job? = null
    private var queue = ArrayDeque<SavedWord>()

    fun meaningOf(word: SavedWord, lang: Lang): String =
        word.meanings[lang.code] ?: word.meanings.values.firstOrNull().orEmpty()

    fun dueCount() = c.repo.dueWords().size

    fun useInChat(word: SavedWord) = c.ui.insertIntoChat(word.sk)

    fun remove(word: SavedWord) = c.repo.removeWord(word.sk)

    fun add(sk: String, meaning: String, note: String): Boolean {
        if (sk.isBlank() || meaning.isBlank()) return false
        val saved = c.repo.saveWord(sk, mapOf(c.repo.lang.code to meaning.trim()), note)
        if (saved) c.repo.award(5, localized { it.rewardNewWord })
        return saved
    }

    // Recall game

    fun startRecall() {
        val words = state.value.words
        if (words.size < MIN_WORDS) return
        val due = c.repo.dueWords().shuffled()
        val rest = words.filterNot { w -> due.any { it.sk == w.sk } }.shuffled()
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
        c.repo.review(q.word.sk, correct)
        if (correct) {
            c.effects.success()
            c.repo.award(5, localized { it.rewardRecall })
        } else {
            c.effects.miss()
        }
        val wrong = if (correct) null else q.word.sk to meaningOf(q.word, c.repo.lang)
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
        val words = state.value.words
        if (words.size < MIN_WORDS) return null
        if (queue.isEmpty()) queue = ArrayDeque(words.shuffled())
        val word = queue.removeFirst()
        val lang = c.repo.lang
        val fromSlovak = Math.random() < 0.5
        val others = words.filter { it.sk != word.sk }.shuffled().take(3)
        return if (fromSlovak) {
            val answer = meaningOf(word, lang)
            RecallQuestion(word, true, word.sk, (others.map { meaningOf(it, lang) } + answer).distinct().shuffled(), answer)
        } else {
            RecallQuestion(word, false, meaningOf(word, lang), (others.map { it.sk } + word.sk).shuffled(), word.sk)
        }
    }

    override fun onCleared() {
        timer?.cancel()
    }

    companion object {
        const val MIN_WORDS = 4
    }
}
