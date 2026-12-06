package app.hovor.engine

import app.hovor.content.Linkers
import app.hovor.core.Tr
import app.hovor.core.tr

/**
 * Rule-based checker for learner Slovak. It cannot replace a real grammar engine,
 * but it catches the slips Ukrainian and English speakers make most often:
 * borrowed words, missing diacritics, split negation, clitic order and register mix.
 */
class PhraseChecker(private val lexicon: Lexicon) {

    enum class Severity { GOOD, INFO, TIP, ISSUE }

    data class Finding(val severity: Severity, val message: Tr, val fix: String? = null)

    data class Report(val text: String, val score: Int, val findings: List<Finding>, val corrected: String?)

    fun check(raw: String): Report {
        val text = raw.trim()
        val findings = mutableListOf<Finding>()
        if (Text.hasCyrillic(text)) {
            findings += Finding(
                Severity.ISSUE,
                tr(
                    "Тут є кирилиця. Словацька пишеться латиницею — спробуй вкладку «Сказати», щоб перекласти думку.",
                    "There's Cyrillic here. Slovak uses the Latin alphabet — try the «Say it» tab to translate your thought.",
                ),
            )
            return Report(text, 20, findings, null)
        }

        val words = Text.words(text)
        val lower = words.map { it.lowercase() }
        var corrected = text

        // Words borrowed from Ukrainian, Russian or English spelling.
        for (word in words) {
            val replacement = borrowed[word.lowercase()] ?: continue
            findings += Finding(
                Severity.ISSUE,
                tr("«$word» — не словацьке слово. Скажи «$replacement».", "«$word» isn't Slovak. Say «$replacement»."),
                replacement,
            )
            corrected = corrected.replaceWord(word, replacement.substringBefore(" /"))
        }

        // Negation is written together with the verb: "ne viem" -> "neviem".
        lower.zipWithNext().forEachIndexed { i, (a, b) ->
            if (a == "ne" && b.length > 1) {
                val joined = "ne$b"
                findings += Finding(
                    Severity.ISSUE,
                    tr("Заперечення пишеться разом із дієсловом: «$joined».", "Negation is joined to the verb: «$joined»."),
                    joined,
                )
                corrected = corrected.replace(Regex("\\b${words[i]}\\s+${Regex.escape(words[i + 1])}\\b"), "ne${words[i + 1]}")
            }
        }

        // Missing háčky and dĺžne.
        val diacriticFixes = words.mapNotNull { word ->
            lexicon.suggestDiacritics(word)?.let { word to it }
        }.distinct()
        if (diacriticFixes.isNotEmpty()) {
            val list = diacriticFixes.joinToString { "${it.first} → ${it.second}" }
            findings += Finding(
                Severity.TIP,
                tr("Не загуби діакритику: $list. Від неї може залежати значення.", "Don't drop the diacritics: $list. They can change the meaning."),
            )
            diacriticFixes.forEach { (from, to) -> corrected = corrected.replaceWord(from, to.matchCase(from)) }
        }

        // The reflexive "sa" can't open a sentence.
        if (lower.firstOrNull() == "sa") {
            findings += Finding(
                Severity.ISSUE,
                tr(
                    "«sa» не ставиться на початок речення. Воно стоїть другим: «Mám sa dobre», «Ako sa máš?».",
                    "«sa» can't start a sentence. It sits in second position: «Mám sa dobre», «Ako sa máš?».",
                ),
            )
        }

        // Slovak uses double negation.
        val negativePronoun = lower.firstOrNull { it in negativeWords }
        if (negativePronoun != null && lower.none { it != negativePronoun && (it.startsWith("ne") || it == "nie") && it !in notNegation }) {
            findings += Finding(
                Severity.ISSUE,
                tr(
                    "Після «$negativePronoun» дієслово теж заперечне: «Nikto neprišiel», «Nič nerobím».",
                    "After «$negativePronoun» the verb is negative too: «Nikto neprišiel», «Nič nerobím».",
                ),
            )
        }

        // Agreement mistakes learners hit constantly.
        for ((wrong, right) in agreement) {
            if (text.contains(wrong, ignoreCase = true)) {
                findings += Finding(Severity.ISSUE, tr("Узгодження роду: «$right», бо «názor» чоловічого роду.", "Gender agreement: «$right», since «názor» is masculine."), right)
                corrected = corrected.replace(wrong, right, ignoreCase = true)
            }
        }

        // Mixing "ty" and "vy" in one message sounds odd.
        val informal = lower.any { it in informalMarkers }
        val formal = lower.any { it in formalMarkers } || text.contains("dobrý deň", ignoreCase = true)
        if (informal && formal) {
            findings += Finding(
                Severity.TIP,
                tr(
                    "Тут змішано «ти» і «ви». З друзями — čau, prepáč, máš; з незнайомими — dobrý deň, prepáčte, máte.",
                    "You're mixing informal and formal. Friends: čau, prepáč, máš; strangers: dobrý deň, prepáčte, máte.",
                ),
            )
        }

        if (lower.size >= 2 && lower[0] == "ja" && lower[1] == "som") {
            findings += Finding(
                Severity.INFO,
                tr("«Ja» можна пропустити: «Som unavený» звучить природніше.", "You can drop «ja»: «Som unavený» sounds more natural."),
            )
        }

        for (word in lower) {
            falseFriends[word]?.let { findings += Finding(Severity.INFO, it) }
        }

        val linkers = Linkers.found(text)
        if (linkers.isNotEmpty()) {
            findings += Finding(
                Severity.GOOD,
                tr("Живі зв'язки (${linkers.joinToString()}) — звучить по-розмовному.", "Linking words (${linkers.joinToString()}) — it sounds natural."),
            )
        } else if (words.size >= 4) {
            findings += Finding(
                Severity.TIP,
                tr("Додай на початку «No, vlastne…» чи «Inak…» — і фраза потече плавніше.", "Start with «No, vlastne…» or «Inak…» to make it flow."),
            )
        }

        if (words.size > 25) {
            findings += Finding(Severity.TIP, tr("Довге речення. Розбий його на два — так легше сказати вголос.", "A long sentence. Split it in two — easier to say aloud."))
        }

        val unknown = words.filter { lexicon.lookup(it) == null && it.length > 2 && borrowed[it.lowercase()] == null }.distinct()
        if (unknown.isNotEmpty()) {
            findings += Finding(
                Severity.INFO,
                tr(
                    "Цих слів немає в офлайн-словнику: ${unknown.joinToString()}. Перевір написання або підключи AI в налаштуваннях.",
                    "These words aren't in the offline dictionary: ${unknown.joinToString()}. Check the spelling or connect AI in settings.",
                ),
            )
        }

        val issues = findings.count { it.severity == Severity.ISSUE }
        val tips = findings.count { it.severity == Severity.TIP }
        val bonus = if (linkers.isNotEmpty()) 5 else 0
        val score = (100 - issues * 22 - tips * 8 + bonus).coerceIn(15, 100)
        return Report(text, score, findings.sortedByDescending { it.severity }, corrected.takeIf { it != text })
    }

    private fun String.replaceWord(word: String, replacement: String) =
        replace(Regex("(?<![\\p{L}])${Regex.escape(word)}(?![\\p{L}])"), replacement)

    private fun String.matchCase(original: String) =
        if (original.firstOrNull()?.isUpperCase() == true) replaceFirstChar { it.uppercase() } else this

    private companion object {
        val negativeWords = setOf("nikto", "nič", "nikdy", "nikde", "nikam", "žiadny", "žiadna", "žiadne", "nikoho")
        val notNegation = setOf("nech", "nedeľa", "nedeľu", "nevesta")

        val informalMarkers = setOf("čau", "ahoj", "prepáč", "máš", "ty", "ťa", "tebe", "tebou", "kamoš")
        val formalMarkers = setOf("prepáčte", "máte", "vy", "vás", "vám", "môžete", "dovidenia", "ste")

        val agreement = listOf(
            "vlastná názor" to "vlastný názor",
            "vlastné názor" to "vlastný názor",
            "moja názor" to "môj názor",
            "moje názor" to "môj názor",
        )

        val borrowed = mapOf(
            "kak" to "ako", "jak" to "ako", "tože" to "tiež", "toze" to "tiež", "takož" to "tiež",
            "harašo" to "dobre", "horošo" to "dobre", "chorošo" to "dobre", "khorosho" to "dobre",
            "spasibo" to "ďakujem", "djakuju" to "ďakujem", "dyakuyu" to "ďakujem", "dziakuju" to "ďakujem",
            "požalujsta" to "prosím", "pozhaluista" to "prosím", "buďlaska" to "prosím",
            "nado" to "treba", "treba" to "treba", "zavtra" to "zajtra", "sevodnja" to "dnes", "segodnja" to "dnes", "sohodni" to "dnes",
            "da" to "áno / hej", "što" to "čo", "shto" to "čo", "čto" to "čo", "ščo" to "čo", "scho" to "čo",
            "pryvit" to "ahoj / čau", "privet" to "ahoj / čau", "poka" to "čau / maj sa",
            "izvinite" to "prepáčte", "vybačte" to "prepáčte", "vybač" to "prepáč",
            "rabota" to "práca", "robota" to "práca", "ponimaju" to "rozumiem", "rozumiju" to "rozumiem",
            "kuda" to "kam", "kogda" to "kedy", "koly" to "kedy", "očeň" to "veľmi", "duže" to "veľmi", "duzhe" to "veľmi",
            "choču" to "chcem", "chochu" to "chcem", "hoču" to "chcem", "sejčas" to "teraz", "zaraz" to "teraz",
            "vsjo" to "všetko", "ničego" to "nič", "ladno" to "dobre / v pohode", "pivo" to "pivo",
            "okay" to "dobre / v pohode", "sorry" to "prepáč", "please" to "prosím", "thanks" to "vďaka",
        ).filter { (from, to) -> from != to }

        val falseFriends: Map<String, Tr> = mapOf(
            "pozor" to tr("«Pozor» — «увага!», а не «ганьба».", "«Pozor» means «watch out!»."),
            "zápach" to tr("«Zápach» — неприємний запах. Приємний — «vôňa».", "«Zápach» is a bad smell; a nice one is «vôňa»."),
            "úžasný" to tr("«Úžasný» — чудовий, неймовірний (не «жахливий»).", "«Úžasný» means amazing."),
            "čerstvý" to tr("«Čerstvý» — свіжий (не «черствий»).", "«Čerstvý» means fresh."),
            "brigáda" to tr("«Brigáda» — підробіток, а не бригада.", "«Brigáda» is a side job."),
            "pitomý" to tr("«Pitomý» — дурний, грубувато.", "«Pitomý» means stupid — a bit rude."),
            "ovocie" to tr("«Ovocie» — фрукти, а не овочі (овочі — «zelenina»).", "«Ovocie» is fruit; vegetables are «zelenina»."),
            "stôl" to tr("«Stôl» — стіл, але «stolička» — стілець.", "«Stôl» is a table, «stolička» a chair."),
            "zachod" to tr("Туалет — «WC» або «záchod».", "Toilet is «WC» or «záchod»."),
            "kreslo" to tr("«Kreslo» — крісло (не стілець).", "«Kreslo» is an armchair."),
        )
    }
}
