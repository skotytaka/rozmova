package app.rozmova.engine

import app.rozmova.content.Gloss
import app.rozmova.content.Phrase

enum class Tone { FRIENDLY, NEUTRAL, SHORT }

/**
 * Turns a thought in Ukrainian or English into the course language without a network.
 * It matches against the phrasebook and, failing that, offers word-by-word hints
 * so the learner can build the sentence themselves.
 */
class OfflineTranslator(private val phrasebook: List<Phrase>, private val lexicon: Lexicon) {

    sealed interface Result {
        data class Match(val phrase: Phrase, val alternatives: List<Phrase>) : Result
        data class Hints(val words: List<Pair<String, Gloss>>) : Result
        data object Nothing : Result
    }

    fun translate(input: String): Result {
        val text = Text.searchable(input)
        val ranked = phrasebook
            .map { it to score(it, text) }
            .filter { it.second >= 0.5f }
            .sortedByDescending { it.second }
        if (ranked.isNotEmpty()) {
            return Result.Match(ranked.first().first, ranked.drop(1).take(2).map { it.first })
        }
        val hints = Text.words(input)
            .filter { it.length >= 3 && it.lowercase() !in stopWords }
            .mapNotNull { word -> lexicon.reverse(word).firstOrNull()?.let { word to it } }
            .distinctBy { it.second.lemma }
        return if (hints.isEmpty()) Result.Nothing else Result.Hints(hints)
    }

    /** Share of trigger groups matched, with a small bonus for longer (more specific) matches. */
    private fun score(phrase: Phrase, text: String): Float {
        var matched = 0
        var matchedChars = 0
        for (group in phrase.triggers) {
            val hit = group.split('|').filter { it.isNotBlank() && text.contains(it) }.maxByOrNull { it.length }
            if (hit != null) {
                matched++
                matchedChars += hit.length
            }
        }
        if (matched == 0) return 0f
        return matched.toFloat() / phrase.triggers.size + matchedChars / 1000f
    }

    private companion object {
        val stopWords = setOf(
            "the", "and", "but", "that", "this", "you", "are", "was", "with", "for", "have", "has",
            "що", "як", "але", "це", "він", "вона", "вони", "мені", "мене", "тебе", "так", "там", "тут", "для", "або",
        )
    }
}
