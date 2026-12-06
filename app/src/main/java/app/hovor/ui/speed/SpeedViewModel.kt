package app.hovor.ui.speed

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.hovor.AppContainer
import app.hovor.content.Linkers
import app.hovor.content.SpeedCard
import app.hovor.content.SpeedCards
import app.hovor.core.localized
import app.hovor.data.Counter
import app.hovor.engine.Text
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class Phase { IDLE, RUNNING, OVER }

sealed interface SpeedFeedback {
    data class Hit(val points: Int, val linker: Boolean, val copied: Boolean) : SpeedFeedback
    data object NotSlovak : SpeedFeedback
}

data class SpeedState(
    val phase: Phase = Phase.IDLE,
    val secondsLeft: Int = ROUND_SECONDS,
    val score: Int = 0,
    val combo: Int = 1,
    val answered: Int = 0,
    val card: SpeedCard = SpeedCards.all.first(),
    val feedback: SpeedFeedback? = null,
    val newBest: Boolean = false,
) {
    companion object {
        const val ROUND_SECONDS = 60
    }
}

class SpeedViewModel(private val c: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(SpeedState(card = SpeedCards.all.random()))
    val state: StateFlow<SpeedState> = _state.asStateFlow()

    val best get() = c.repo.state.value.speedBest

    private var timer: Job? = null
    private var cardShownAt = 0L
    private val deck = ArrayDeque<SpeedCard>()

    fun start() {
        _state.value = SpeedState(phase = Phase.RUNNING, card = nextCard())
        cardShownAt = SystemClock.elapsedRealtime()
        timer?.cancel()
        timer = viewModelScope.launch {
            while (isActive && _state.value.secondsLeft > 0) {
                delay(1_000)
                _state.update { it.copy(secondsLeft = it.secondsLeft - 1) }
            }
            finish()
        }
    }

    fun skip() {
        if (_state.value.phase != Phase.RUNNING) return
        _state.update { it.copy(card = nextCard(), combo = 1, feedback = null) }
        cardShownAt = SystemClock.elapsedRealtime()
    }

    fun submit(raw: String): Boolean {
        val text = raw.trim()
        val s = _state.value
        if (s.phase != Phase.RUNNING || text.isEmpty()) return false
        if (Text.hasCyrillic(text)) {
            _state.update { it.copy(feedback = SpeedFeedback.NotSlovak) }
            return false
        }
        // A reply that takes too long breaks the combo: the point is to answer without overthinking.
        val quick = SystemClock.elapsedRealtime() - cardShownAt < COMBO_WINDOW_MS
        val combo = if (quick) (s.combo + 1).coerceAtMost(5) else 1
        val linker = Linkers.found(text).isNotEmpty()
        val copied = Text.fold(text) == Text.fold(s.card.starter.sk)
        val base = if (copied) 5 else 15
        val points = (base + if (linker && !copied) 10 else 0) * s.combo
        c.effects.success()
        _state.update {
            it.copy(
                score = it.score + points,
                combo = combo,
                answered = it.answered + 1,
                card = nextCard(),
                feedback = SpeedFeedback.Hit(points, linker, copied),
            )
        }
        cardShownAt = SystemClock.elapsedRealtime()
        return true
    }

    private fun finish() {
        val s = _state.value
        if (s.phase != Phase.RUNNING) return
        val newBest = s.score > c.repo.state.value.speedBest
        if (newBest) c.repo.update { it.copy(speedBest = s.score) }
        if (s.answered > 0) {
            c.repo.award((s.score / 3).coerceAtLeast(10), localized { it.rewardSpeed })
            c.repo.track(Counter.PRACTICE)
        }
        _state.update { it.copy(phase = Phase.OVER, secondsLeft = 0, newBest = newBest, feedback = null) }
    }

    private fun nextCard(): SpeedCard {
        if (deck.isEmpty()) deck.addAll(SpeedCards.all.shuffled())
        val next = deck.removeFirst()
        return if (next === _state.value.card && deck.isNotEmpty()) deck.removeFirst().also { deck.addLast(next) } else next
    }

    override fun onCleared() {
        timer?.cancel()
    }

    private companion object {
        const val COMBO_WINDOW_MS = 12_000L
    }
}
