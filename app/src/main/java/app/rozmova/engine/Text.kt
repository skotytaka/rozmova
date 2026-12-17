package app.rozmova.engine

import java.text.Normalizer

object Text {
    private val letters = Regex("[\\p{L}]+(?:['’][\\p{L}]+)?")
    private val marks = Regex("\\p{M}+")
    private val cyrillic = Regex("[\\u0400-\\u04FF]")

    /** Lower-cases and strips diacritics: "Ďakujem" -> "dakujem". */
    fun fold(word: String): String =
        marks.replace(Normalizer.normalize(word.lowercase(), Normalizer.Form.NFD), "")

    fun words(text: String): List<String> = letters.findAll(text).map { it.value }.toList()

    fun hasCyrillic(text: String) = cyrillic.containsMatchIn(text)

    /** Pads with spaces and collapses punctuation so triggers can match on word boundaries. */
    fun searchable(text: String): String =
        " " + text.lowercase().replace('’', '\'').replace(Regex("[^\\p{L}\\p{N}']+"), " ").trim() + " "

    /** Splits a sentence into word and non-word runs, keeping everything so it can be re-joined. */
    fun segments(text: String): List<Segment> {
        val out = mutableListOf<Segment>()
        var last = 0
        for (match in letters.findAll(text)) {
            if (match.range.first > last) out += Segment(text.substring(last, match.range.first), false)
            out += Segment(match.value, true)
            last = match.range.last + 1
        }
        if (last < text.length) out += Segment(text.substring(last), false)
        return out
    }

    data class Segment(val text: String, val isWord: Boolean)
}
