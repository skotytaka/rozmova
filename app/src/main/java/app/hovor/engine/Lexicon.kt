package app.hovor.engine

import android.content.Context
import app.hovor.content.Gloss
import app.hovor.content.Register
import app.hovor.core.Tr
import app.hovor.core.tr

/** Offline Slovak dictionary backed by assets/lexicon.txt. */
class Lexicon private constructor(private val entries: List<Gloss>) {

    private val byForm = HashMap<String, Gloss>()
    private val byFolded = HashMap<String, MutableList<Gloss>>()

    init {
        for (entry in entries) {
            for (form in listOf(entry.lemma) + entry.forms) {
                byForm.putIfAbsent(form.lowercase(), entry)
                byFolded.getOrPut(Text.fold(form)) { mutableListOf() }.let { if (entry !in it) it += entry }
            }
        }
    }

    val size get() = entries.size

    data class Hit(val gloss: Gloss, val query: String, val kind: Kind)

    enum class Kind { EXACT, NO_DIACRITICS, STEM }

    fun lookup(raw: String): Hit? {
        val word = raw.trim().lowercase()
        if (word.isEmpty()) return null
        byForm[word]?.let { return Hit(it, raw, Kind.EXACT) }
        byFolded[Text.fold(word)]?.singleOrNull()?.let { return Hit(it, raw, Kind.NO_DIACRITICS) }
        return stemGuess(word)?.let { Hit(it, raw, Kind.STEM) }
    }

    /** Last resort: drop common endings and look for a form sharing the stem. */
    private fun stemGuess(word: String): Gloss? {
        if (word.length < 5) return null
        for (cut in 1..3) {
            val stem = word.dropLast(cut)
            if (stem.length < 4) break
            byForm.entries.firstOrNull { (form, _) -> form.length >= stem.length && form.startsWith(stem) }
                ?.let { return it.value }
        }
        return null
    }

    /** Reverse lookup for the offline translator: finds Slovak words whose meaning mentions [word]. */
    fun reverse(word: String, limit: Int = 1): List<Gloss> {
        val needle = word.lowercase()
        if (needle.length < 3) return emptyList()
        return entries.asSequence()
            .filter { gloss -> gloss.meaningsLower.any { it.split(" / ", ", ", "; ").any { part -> part.trim().startsWith(needle) } } }
            .take(limit)
            .toList()
    }

    fun knows(word: String) = lookup(word)?.kind == Kind.EXACT

    /** "dakujem" -> "ďakujem" when the plain spelling is not itself a word. */
    fun suggestDiacritics(word: String): String? {
        val lower = word.lowercase()
        if (byForm.containsKey(lower)) return null
        val candidates = byFolded[Text.fold(lower)] ?: return null
        return candidates.asSequence()
            .flatMap { (listOf(it.lemma) + it.forms).asSequence() }
            .firstOrNull { Text.fold(it) == Text.fold(lower) && it != lower }
    }

    companion object {
        fun load(context: Context): Lexicon =
            context.assets.open("lexicon.txt").bufferedReader().useLines(::fromLines)

        fun fromLines(lines: Sequence<String>): Lexicon = Lexicon(lines.mapNotNull(::parse).toList())

        private fun parse(line: String): Gloss? {
            if (line.isBlank() || line.startsWith("#")) return null
            val p = line.split('|')
            if (p.size < 5) return null
            fun note(uk: String?, en: String?): Tr? =
                if (uk.isNullOrBlank() && en.isNullOrBlank()) null else tr(uk.orEmpty(), en ?: uk.orEmpty())
            return Gloss(
                lemma = p[0],
                forms = p[1].split(',').map { it.trim() }.filter { it.isNotEmpty() },
                register = when (p[2]) {
                    "c" -> Register.COLLOQUIAL
                    "s" -> Register.SLANG
                    "f" -> Register.FILLER
                    "o" -> Register.FORMAL
                    else -> Register.NEUTRAL
                },
                meaning = tr(p[3], p[4]),
                example = p.getOrElse(5) { "" },
                note = note(p.getOrNull(6), p.getOrNull(7)),
            )
        }
    }
}

private val Gloss.meaningsLower: List<String>
    get() = app.hovor.core.Lang.entries.map { meaning[it].lowercase() }
