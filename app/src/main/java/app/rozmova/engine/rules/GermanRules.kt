package app.rozmova.engine.rules

import app.rozmova.core.Tr
import app.rozmova.core.tr
import app.rozmova.engine.Lexicon
import app.rozmova.engine.PhraseChecker.Draft
import app.rozmova.engine.PhraseChecker.Severity

/** Noun capitals, umlauts, the du/Sie mix and calques from Ukrainian. */
object GermanRules : LanguageRules {

    override val linkerTip = tr(
        "Почни з «Also…» або «Eigentlich…» — так звучить живіше й дає секунду подумати.",
        "Start with «Also…» or «Eigentlich…» — it sounds more natural and buys you a second.",
    )

    override val capitalMessage: (String) -> Tr = { fixed ->
        tr("Іменники в німецькій завжди з великої літери: $fixed.", "German nouns always take a capital letter: $fixed.")
    }

    /** "fuer" -> "für", "schoen" -> "schön": the usual way to type umlauts without them. */
    override fun spellingVariant(word: String, lexicon: Lexicon): String? {
        val lower = word.lowercase()
        if (lexicon.knows(lower) || listOf("ae", "oe", "ue", "ss").none { it in lower }) return null
        val candidate = lower.replace("ae", "ä").replace("oe", "ö").replace("ue", "ü")
        return listOf(candidate, candidate.replace("ss", "ß"), lower.replace("ss", "ß"))
            .firstOrNull { it != lower && lexicon.knows(it) }
    }

    override fun apply(draft: Draft) {
        val words = draft.words
        val lower = draft.lower

        // "Sie" in the middle of a sentence is the polite "you"; "sie" is she/they.
        val formal = words.drop(1).any { it == "Sie" || it == "Ihnen" } || draft.has("guten tag")
        val informal = lower.any { it in informalMarkers }
        if (formal && informal) {
            draft.add(
                Severity.TIP,
                tr(
                    "Тут змішано «du» і «Sie». З друзями — du, hast, dein; з незнайомими — Sie, haben Sie, Ihr.",
                    "You're mixing «du» and «Sie». Friends: du, hast, dein; strangers: Sie, haben Sie, Ihr.",
                ),
            )
        }

        for ((wrong, right, why) in calques) {
            if (draft.has(wrong)) {
                draft.add(Severity.ISSUE, why, right)
                draft.replacePhrase(wrong, right)
            }
        }

        // "nicht ein + noun" is "kein + noun". Only when a word follows: in "Mir fällt das Wort nicht ein" the "ein" belongs to the verb.
        Regex("(?<![\\p{L}])nicht\\s+(ein|eine|einen)\\s+\\p{L}", RegexOption.IGNORE_CASE).findAll(draft.text).forEach { match ->
            val article = match.groupValues[1].lowercase()
            val fixed = "k$article"
            draft.add(
                Severity.ISSUE,
                tr("Замість «nicht $article» кажуть «$fixed».", "Instead of «nicht $article» say «$fixed»."),
                fixed,
            )
            draft.replacePhrase("nicht $article", fixed)
        }

        if (lower.size >= 2 && lower[0] == "ich" && lower[1] == "will" && lower.size <= 8) {
            draft.add(
                Severity.INFO,
                tr("«Ich will» звучить різкувато. Ввічливіше: «Ich möchte» або «Ich hätte gern».", "«Ich will» sounds blunt. Politer: «Ich möchte» or «Ich hätte gern»."),
            )
        }
    }

    private val informalMarkers = setOf("du", "dich", "dir", "dein", "deine", "deinen", "hast", "bist", "kannst", "willst", "tschüss")

    private val calques = listOf(
        Triple("ich bin kalt", "mir ist kalt", tr("Про відчуття кажуть «mir ist kalt» (мені холодно). «Ich bin kalt» — я холодна людина.", "For feelings say «mir ist kalt». «Ich bin kalt» means you're a cold person.")),
        Triple("ich bin warm", "mir ist warm", tr("Про відчуття кажуть «mir ist warm».", "For feelings say «mir ist warm».")),
        Triple("ich bin heiß", "mir ist heiß", tr("Про відчуття кажуть «mir ist heiß».", "For feelings say «mir ist heiß».")),
        Triple("ich bin langweilig", "mir ist langweilig", tr("«Мені нудно» — «mir ist langweilig». «Ich bin langweilig» — я нудна людина.", "«I'm bored» is «mir ist langweilig»; «ich bin langweilig» means you're boring.")),
        Triple("ich habe 20 jahre", "ich bin 20", tr("Вік кажуть через «sein»: «Ich bin 20».", "Age uses «sein»: «Ich bin 20».")),
        Triple("ich bin einverstanden mit dir", "ich bin mit dir einverstanden", tr("Природніше: «Ich bin mit dir einverstanden» або просто «Stimmt!».", "More natural: «Ich bin mit dir einverstanden» or just «Stimmt!».")),
        Triple("wie heißt das auf deutsch", "wie sagt man das auf Deutsch", tr("Природніше: «Wie sagt man das auf Deutsch?».", "More natural: «Wie sagt man das auf Deutsch?».")),
    )

    override val borrowed = mapOf(
        "spasibo" to "danke", "djakuju" to "danke", "dyakuyu" to "danke", "dyakuju" to "danke",
        "privet" to "hallo / hi", "pryvit" to "hallo / hi", "poka" to "tschüss",
        "harasho" to "gut", "dobre" to "gut", "nado" to "man muss",
        "izvinite" to "Entschuldigung", "vybachte" to "Entschuldigung",
        "please" to "bitte", "thanks" to "danke", "yes" to "ja", "and" to "und", "very" to "sehr",
    )

    override val falseFriends: Map<String, Tr> = mapOf(
        "bekommen" to tr("«Bekommen» — отримувати, а не «ставати» (ставати — «werden»).", "«Bekommen» means to get, not to become."),
        "gift" to tr("«Gift» — отрута! Подарунок — «Geschenk».", "«Gift» means poison! A present is «Geschenk»."),
        "rock" to tr("«Rock» — спідниця (і рок-музика).", "«Rock» is a skirt (and rock music)."),
        "handy" to tr("«Handy» — мобільний телефон.", "«Handy» is a mobile phone."),
        "chef" to tr("«Chef» — начальник, а не кухар (кухар — «Koch»).", "«Chef» is a boss; a cook is «Koch»."),
        "termin" to tr("«Termin» — зустріч, запис (до лікаря), а не «термін».", "«Termin» is an appointment."),
        "brief" to tr("«Brief» — лист (поштовий).", "«Brief» is a letter."),
        "eventuell" to tr("«Eventuell» — можливо, а не «зрештою».", "«Eventuell» means possibly, not eventually."),
        "rat" to tr("«Rat» — порада, а не щур.", "«Rat» means advice."),
    )
}
