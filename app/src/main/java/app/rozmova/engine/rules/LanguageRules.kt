package app.rozmova.engine.rules

import app.rozmova.core.Course
import app.rozmova.core.Tr
import app.rozmova.engine.Lexicon
import app.rozmova.engine.PhraseChecker

/** Grammar and usage checks specific to one course language. */
interface LanguageRules {

    /** Look-alike words from other languages, mapped to what to say instead. */
    val borrowed: Map<String, String>

    /** Words that look familiar to Ukrainian speakers but mean something else. */
    val falseFriends: Map<String, Tr>

    /** Shown when a longer phrase has no linking words. */
    val linkerTip: Tr

    val checksDiacritics: Boolean get() = true

    /** Message for words written in lower case that must be capitalised, or null to skip the check. */
    val capitalMessage: ((String) -> Tr)? get() = null

    /** A spelling without special letters (like "fuer" for "für") that should be fixed. */
    fun spellingVariant(word: String, lexicon: Lexicon): String? = null

    fun apply(draft: PhraseChecker.Draft)

    companion object {
        fun of(course: Course): LanguageRules = when (course) {
            Course.SK -> SlovakRules
            Course.EN -> EnglishRules
            Course.DE -> GermanRules
        }
    }
}
