package app.rozmova.engine

import app.rozmova.content.CourseContent
import app.rozmova.core.Lang
import app.rozmova.core.Tr
import app.rozmova.core.forms
import app.rozmova.core.tr
import app.rozmova.engine.rules.LanguageRules

/**
 * Rule-based checker for learner phrases. It cannot replace a real grammar engine,
 * but it catches the slips Ukrainian and English speakers make most often. The
 * checks every language shares live here; [LanguageRules] adds the rest.
 */
class PhraseChecker(
    private val content: CourseContent,
    private val lexicon: Lexicon,
    private val rules: LanguageRules,
) {

    enum class Severity { GOOD, INFO, TIP, ISSUE }

    data class Finding(val severity: Severity, val message: Tr, val fix: String? = null)

    data class Report(val text: String, val score: Int, val findings: List<Finding>, val corrected: String?)

    /** Working state shared with the language rules while one phrase is checked. */
    class Draft(val text: String, val lexicon: Lexicon) {
        val words: List<String> = Text.words(text)
        val lower: List<String> = words.map { it.lowercase() }
        val findings = mutableListOf<Finding>()
        var corrected: String = text

        fun add(severity: Severity, message: Tr, fix: String? = null) {
            findings += Finding(severity, message, fix)
        }

        fun has(phrase: String) = Text.searchable(text).contains(" ${phrase.lowercase()} ")

        fun replaceWord(word: String, replacement: String) {
            corrected = corrected.replace(Regex("(?<![\\p{L}'])${Regex.escape(word)}(?![\\p{L}'])"), replacement)
        }

        /** Replaces [from] ignoring case, keeping a capital letter where the original had one. */
        fun replacePhrase(from: String, to: String) {
            corrected = corrected.replace(Regex("(?<![\\p{L}'])${Regex.escape(from)}(?![\\p{L}'])", RegexOption.IGNORE_CASE)) { match ->
                if (match.value.first().isUpperCase()) to.replaceFirstChar(Char::uppercase) else to
            }
        }
    }

    fun check(raw: String): Report {
        val draft = Draft(raw.trim(), lexicon)
        val name = content.course.forms(Lang.UK).inLanguage to content.course.englishName
        if (Text.hasCyrillic(draft.text)) {
            draft.add(
                Severity.ISSUE,
                tr(
                    "Тут є кирилиця. Пиши ${name.first} латиницею, а думку рідною мовою переклади у вкладці «Сказати».",
                    "There's Cyrillic here. ${name.second} uses the Latin alphabet; translate your thought in the «Say it» tab.",
                ),
            )
            return Report(draft.text, 20, draft.findings, null)
        }

        borrowedWords(draft)
        rules.apply(draft)
        if (rules.checksDiacritics) diacritics(draft)
        capitals(draft)
        for (word in draft.lower.distinct()) rules.falseFriends[word]?.let { draft.add(Severity.INFO, it) }

        val linkers = content.linkers.found(draft.text)
        if (linkers.isNotEmpty()) {
            draft.add(
                Severity.GOOD,
                tr("Живі зв'язки (${linkers.joinToString()}) — звучить по-розмовному.", "Linking words (${linkers.joinToString()}) — it sounds natural."),
            )
        } else if (draft.words.size >= 4) {
            draft.add(Severity.TIP, rules.linkerTip)
        }

        if (draft.words.size > 25) {
            draft.add(Severity.TIP, tr("Довге речення. Розбий його на два — так легше сказати вголос.", "A long sentence. Split it in two — easier to say aloud."))
        }

        val unknown = draft.words
            .filter { it.length > 2 && lexicon.lookup(it) == null && rules.borrowed[it.lowercase()] == null }
            .distinct()
        if (unknown.isNotEmpty()) {
            draft.add(
                Severity.INFO,
                tr(
                    "Цих слів немає в офлайн-словнику: ${unknown.joinToString()}. Перевір написання або підключи AI в налаштуваннях.",
                    "These words aren't in the offline dictionary: ${unknown.joinToString()}. Check the spelling or connect AI in settings.",
                ),
            )
        }

        val issues = draft.findings.count { it.severity == Severity.ISSUE }
        val tips = draft.findings.count { it.severity == Severity.TIP }
        val bonus = if (linkers.isNotEmpty()) 5 else 0
        val score = (100 - issues * 22 - tips * 8 + bonus).coerceIn(15, 100)
        val findings = draft.findings.distinctBy { it.message[Lang.EN] }.sortedByDescending { it.severity }
        return Report(draft.text, score, findings, draft.corrected.takeIf { it != draft.text })
    }

    /** Words borrowed from Ukrainian, Russian or another language's spelling. */
    private fun borrowedWords(draft: Draft) {
        for (word in draft.words.distinct()) {
            val replacement = rules.borrowed[word.lowercase()] ?: continue
            draft.add(
                Severity.ISSUE,
                tr(
                    "«$word» — не ${content.course.forms(Lang.UK).name.adjectiveFeminineToNeuter()} слово. Скажи «$replacement».",
                    "«$word» isn't ${content.course.englishName}. Say «$replacement».",
                ),
                replacement,
            )
            draft.replaceWord(word, replacement.substringBefore(" /"))
        }
    }

    private fun diacritics(draft: Draft) {
        val fixes = draft.words.mapNotNull { word ->
            (lexicon.suggestDiacritics(word) ?: rules.spellingVariant(word, lexicon))?.let { word to it }
        }.distinct()
        if (fixes.isEmpty()) return
        val list = fixes.joinToString { "${it.first} → ${it.second}" }
        draft.add(
            Severity.TIP,
            tr("Не загуби діакритику: $list. Від неї може залежати значення.", "Don't drop the diacritics: $list. They can change the meaning."),
        )
        fixes.forEach { (from, to) -> draft.replaceWord(from, to.matchCase(from)) }
    }

    /** German nouns and the English "I" are only ever written with a capital letter. */
    private fun capitals(draft: Draft) {
        val message = rules.capitalMessage ?: return
        val wrong = draft.words.filter(lexicon::needsCapital).distinct()
        if (wrong.isEmpty()) return
        val fixed = wrong.map { it.replaceFirstChar(Char::uppercase) }
        draft.add(Severity.ISSUE, message(fixed.joinToString()), fixed.joinToString())
        wrong.zip(fixed).forEach { (from, to) -> draft.replaceWord(from, to) }
    }

    private fun String.matchCase(original: String) =
        if (original.firstOrNull()?.isUpperCase() == true) replaceFirstChar { it.uppercase() } else this

    /** "словацька" -> "словацьке": the language adjective agrees with «слово». */
    private fun String.adjectiveFeminineToNeuter() = if (endsWith("а")) dropLast(1) + "е" else this
}
