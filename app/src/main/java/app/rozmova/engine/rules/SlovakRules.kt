package app.rozmova.engine.rules

import app.rozmova.core.Tr
import app.rozmova.core.tr
import app.rozmova.engine.PhraseChecker.Draft
import app.rozmova.engine.PhraseChecker.Severity
import app.rozmova.engine.Text

/** Split negation, clitic order, double negation and the ty/vy mix. */
object SlovakRules : LanguageRules {

    override val linkerTip = tr(
        "Додай на початку «No, vlastne…» чи «Inak…» — і фраза потече плавніше.",
        "Start with «No, vlastne…» or «Inak…» to make it flow.",
    )

    override fun apply(draft: Draft) {
        val words = draft.words
        val lower = draft.lower

        // Negation is written together with the verb: "ne viem" -> "neviem".
        lower.zipWithNext().forEachIndexed { i, (a, b) ->
            if (a == "ne" && b.length > 1) {
                val joined = "ne$b"
                draft.add(
                    Severity.ISSUE,
                    tr("Заперечення пишеться разом із дієсловом: «$joined».", "Negation is joined to the verb: «$joined»."),
                    joined,
                )
                draft.replacePhrase("${words[i]} ${words[i + 1]}", "ne${words[i + 1]}")
            }
        }

        if (lower.firstOrNull() == "sa") {
            draft.add(
                Severity.ISSUE,
                tr(
                    "«sa» не ставиться на початок речення. Воно стоїть другим: «Mám sa dobre», «Ako sa máš?».",
                    "«sa» can't start a sentence. It sits in second position: «Mám sa dobre», «Ako sa máš?».",
                ),
            )
        }

        // Slovak uses double negation. Checked clause by clause, and only where the clause has a verb,
        // so "nič konkrétne" or "žiadny problém" on their own are fine.
        val negativePronoun = clauses(draft.text).firstNotNullOfOrNull { clause ->
            val pronoun = clause.firstOrNull { it in negativeWords } ?: return@firstNotNullOfOrNull null
            val negated = clause.any { it != pronoun && (it.startsWith("ne") || it == "nie") && it !in notNegation }
            pronoun.takeIf { !negated && clause.any { it != pronoun && looksLikeVerb(it) } }
        }
        if (negativePronoun != null) {
            draft.add(
                Severity.ISSUE,
                tr(
                    "Після «$negativePronoun» дієслово теж заперечне: «Nikto neprišiel», «Nič nerobím».",
                    "After «$negativePronoun» the verb is negative too: «Nikto neprišiel», «Nič nerobím».",
                ),
            )
        }

        for ((wrong, right) in agreement) {
            if (draft.has(wrong)) {
                draft.add(Severity.ISSUE, tr("Узгодження роду: «$right», бо «názor» чоловічого роду.", "Gender agreement: «$right», since «názor» is masculine."), right)
                draft.replacePhrase(wrong, right)
            }
        }

        val informal = lower.any { it in informalMarkers }
        val formal = lower.any { it in formalMarkers } || draft.has("dobrý deň")
        if (informal && formal) {
            draft.add(
                Severity.TIP,
                tr(
                    "Тут змішано «ти» і «ви». З друзями — čau, prepáč, máš; з незнайомими — dobrý deň, prepáčte, máte.",
                    "You're mixing informal and formal. Friends: čau, prepáč, máš; strangers: dobrý deň, prepáčte, máte.",
                ),
            )
        }

        if (lower.size >= 2 && lower[0] == "ja" && lower[1] == "som") {
            draft.add(
                Severity.INFO,
                tr("«Ja» можна пропустити: «Som unavený» звучить природніше.", "You can drop «ja»: «Som unavený» sounds more natural."),
            )
        }
    }

    private fun clauses(text: String): List<List<String>> =
        text.split(Regex("[,;.!?]|\\s(?:ale|a|lebo|že)\\s", RegexOption.IGNORE_CASE)).map { Text.words(it).map(String::lowercase) }

    private val verbEndings = listOf("ám", "ím", "em", "áš", "íš", "eš", "me", "te", "l", "la", "lo", "li")
    private val commonVerbs = setOf("je", "sú", "vie", "má", "ide", "robí", "chce", "môže", "príde", "treba", "bude", "funguje")

    private fun looksLikeVerb(word: String) = word in commonVerbs || (word.length > 2 && verbEndings.any(word::endsWith))

    private val negativeWords = setOf("nikto", "nič", "nikdy", "nikde", "nikam", "žiadny", "žiadna", "žiadne", "nikoho")
    private val notNegation = setOf("nech", "nedeľa", "nedeľu", "nevesta")

    private val informalMarkers = setOf("čau", "ahoj", "prepáč", "máš", "ty", "ťa", "tebe", "tebou", "kamoš")
    private val formalMarkers = setOf("prepáčte", "máte", "vy", "vás", "vám", "môžete", "dovidenia", "ste")

    private val agreement = listOf(
        "vlastná názor" to "vlastný názor",
        "vlastné názor" to "vlastný názor",
        "moja názor" to "môj názor",
        "moje názor" to "môj názor",
    )

    override val borrowed = mapOf(
        "kak" to "ako", "jak" to "ako", "tože" to "tiež", "toze" to "tiež", "takož" to "tiež",
        "harašo" to "dobre", "horošo" to "dobre", "chorošo" to "dobre", "khorosho" to "dobre",
        "spasibo" to "ďakujem", "djakuju" to "ďakujem", "dyakuyu" to "ďakujem", "dziakuju" to "ďakujem",
        "požalujsta" to "prosím", "pozhaluista" to "prosím", "buďlaska" to "prosím",
        "nado" to "treba", "zavtra" to "zajtra", "sevodnja" to "dnes", "segodnja" to "dnes", "sohodni" to "dnes",
        "da" to "áno / hej", "što" to "čo", "shto" to "čo", "čto" to "čo", "ščo" to "čo", "scho" to "čo",
        "pryvit" to "ahoj / čau", "privet" to "ahoj / čau", "poka" to "čau / maj sa",
        "izvinite" to "prepáčte", "vybačte" to "prepáčte", "vybač" to "prepáč",
        "rabota" to "práca", "robota" to "práca", "ponimaju" to "rozumiem", "rozumiju" to "rozumiem",
        "kuda" to "kam", "kogda" to "kedy", "koly" to "kedy", "očeň" to "veľmi", "duže" to "veľmi", "duzhe" to "veľmi",
        "choču" to "chcem", "chochu" to "chcem", "hoču" to "chcem", "sejčas" to "teraz", "zaraz" to "teraz",
        "vsjo" to "všetko", "ničego" to "nič", "ladno" to "dobre / v pohode",
        "okay" to "dobre / v pohode", "sorry" to "prepáč", "please" to "prosím", "thanks" to "vďaka",
    )

    override val falseFriends: Map<String, Tr> = mapOf(
        "pozor" to tr("«Pozor» — «увага!», а не «ганьба».", "«Pozor» means «watch out!»."),
        "zápach" to tr("«Zápach» — неприємний запах. Приємний — «vôňa».", "«Zápach» is a bad smell; a nice one is «vôňa»."),
        "úžasný" to tr("«Úžasný» — чудовий, неймовірний (не «жахливий»).", "«Úžasný» means amazing."),
        "čerstvý" to tr("«Čerstvý» — свіжий (не «черствий»).", "«Čerstvý» means fresh."),
        "brigáda" to tr("«Brigáda» — підробіток, а не бригада.", "«Brigáda» is a side job."),
        "pitomý" to tr("«Pitomý» — дурний, грубувато.", "«Pitomý» means stupid — a bit rude."),
        "ovocie" to tr("«Ovocie» — фрукти, а не овочі (овочі — «zelenina»).", "«Ovocie» is fruit; vegetables are «zelenina»."),
        "stôl" to tr("«Stôl» — стіл, але «stolička» — стілець.", "«Stôl» is a table, «stolička» a chair."),
        "kreslo" to tr("«Kreslo» — крісло (не стілець).", "«Kreslo» is an armchair."),
    )
}
