package app.rozmova.engine.rules

import app.rozmova.core.Tr
import app.rozmova.core.tr
import app.rozmova.engine.PhraseChecker.Draft
import app.rozmova.engine.PhraseChecker.Severity
import app.rozmova.engine.Text

/** Articles, the capital "I", double negatives and calques from Ukrainian. */
object EnglishRules : LanguageRules {

    override val checksDiacritics = false

    override val linkerTip = tr(
        "Почни з «Actually…» або «To be honest…» — так звучить живіше й дає секунду подумати.",
        "Start with «Actually…» or «To be honest…» — it sounds more natural and buys you a second.",
    )

    override val capitalMessage: (String) -> Tr = { fixed ->
        tr("Це слово завжди пишеться з великої літери: $fixed.", "This word always takes a capital letter: $fixed.")
    }

    override fun apply(draft: Draft) {
        val words = draft.words
        val lower = draft.lower

        // "a" before a vowel sound, "an" before a consonant sound.
        lower.zipWithNext().forEachIndexed { i, (article, next) ->
            if (article != "a" && article != "an") return@forEachIndexed
            val vowelSound = startsWithVowelSound(next)
            val right = if (vowelSound) "an" else "a"
            if (article != right) {
                val fixed = "$right ${words[i + 1]}"
                draft.add(
                    Severity.ISSUE,
                    tr("Артикль залежить від звуку: «$fixed».", "The article depends on the sound: «$fixed»."),
                    fixed,
                )
                draft.replacePhrase("${words[i]} ${words[i + 1]}", fixed)
            }
        }

        // English allows only one negative per clause.
        val negativeWord = draft.text.split(',', ';', '.', '!', '?').firstNotNullOfOrNull { part ->
            val clause = Text.words(part).map(String::lowercase)
            val negation = clause.indexOfFirst { it in negatedVerbs || it == "not" }
            if (negation < 0) null else clause.drop(negation + 1).take(4).firstOrNull { it in negativeWords }
        }
        if (negativeWord != null) {
            val positive = positiveOf[negativeWord]
            draft.add(
                Severity.ISSUE,
                tr(
                    "Подвійне заперечення: після «don't/can't» кажуть «$positive», а не «$negativeWord».",
                    "Double negative: after «don't/can't» say «$positive», not «$negativeWord».",
                ),
                positive,
            )
        }

        for ((wrong, right, why) in calques) {
            if (draft.has(wrong)) {
                draft.add(Severity.ISSUE, why, right)
                draft.replacePhrase(wrong, right)
            }
        }

        // He/she/it takes "doesn't".
        lower.zipWithNext().forEachIndexed { i, (subject, verb) ->
            if (subject in thirdPerson && verb == "don't") {
                draft.add(
                    Severity.ISSUE,
                    tr("Після «${words[i]}» — «doesn't», а не «don't».", "After «${words[i]}» use «doesn't», not «don't»."),
                    "doesn't",
                )
                draft.replacePhrase("${words[i]} ${words[i + 1]}", "${words[i]} doesn't")
            }
        }

        if (lower.size >= 2 && lower[0] == "i" && lower[1] == "am" && lower.size <= 8) {
            draft.add(
                Severity.INFO,
                tr("У розмові частіше кажуть «I'm», а не «I am».", "In speech people usually say «I'm» rather than «I am»."),
            )
        }
    }

    private fun startsWithVowelSound(word: String): Boolean {
        if (anExceptions.any { word.startsWith(it) }) return true
        if (aExceptions.any { word.startsWith(it) }) return false
        return word.first() in "aeiou"
    }

    private val anExceptions = listOf("hour", "honest", "honour", "heir")
    private val aExceptions = listOf("uni", "use", "usu", "euro", "one", "once", "user")

    private val negatedVerbs = setOf("don't", "doesn't", "didn't", "can't", "won't", "isn't", "aren't", "wasn't", "haven't", "hasn't", "couldn't", "wouldn't", "shouldn't", "never")
    private val negativeWords = setOf("nothing", "nobody", "nowhere", "none")
    private val positiveOf = mapOf("nothing" to "anything", "nobody" to "anybody", "nowhere" to "anywhere", "none" to "any")

    private val thirdPerson = setOf("he", "she", "it")

    private val calques = listOf(
        Triple("i am agree", "I agree", tr("«Agree» — уже дієслово: «I agree», без «am».", "«Agree» is already a verb: «I agree», no «am».")),
        Triple("i'm agree", "I agree", tr("«Agree» — уже дієслово: «I agree», без «am».", "«Agree» is already a verb: «I agree», no «am».")),
        Triple("more better", "better", tr("«Better» — вже порівняння, «more» зайве.", "«Better» is already comparative; drop «more».")),
        Triple("how it is called", "what it's called", tr("Природніше: «what it's called».", "More natural: «what it's called».")),
        Triple("i have 20 years", "I'm 20", tr("Вік кажуть через «to be»: «I'm 20».", "Age uses «to be»: «I'm 20».")),
        Triple("explain me", "explain to me", tr("«Explain» потребує «to»: «explain to me».", "«Explain» needs «to»: «explain to me».")),
        Triple("depends of", "depends on", tr("Правильно «depends on».", "It's «depends on».")),
        Triple("married with", "married to", tr("Правильно «married to».", "It's «married to».")),
    )

    override val borrowed = mapOf(
        "spasibo" to "thanks", "djakuju" to "thanks", "dyakuyu" to "thanks", "dyakuju" to "thanks",
        "privet" to "hi", "pryvit" to "hi", "poka" to "bye / see you",
        "da" to "yes / yeah", "nu" to "well", "harasho" to "good / fine", "dobre" to "good / fine",
        "izvinite" to "sorry / excuse me", "vybachte" to "sorry / excuse me",
        "ochen" to "very", "duzhe" to "very", "zavtra" to "tomorrow", "sjogodni" to "today",
        "bitte" to "please", "danke" to "thanks",
    )

    override val falseFriends: Map<String, Tr> = mapOf(
        "magazine" to tr("«Magazine» — журнал, а не магазин (магазин — «shop»).", "«Magazine» is a periodical, not a shop."),
        "fabric" to tr("«Fabric» — тканина, а не фабрика (фабрика — «factory»).", "«Fabric» is cloth, not a factory."),
        "accurate" to tr("«Accurate» — точний, а не акуратний (акуратний — «neat, tidy»).", "«Accurate» means precise, not tidy."),
        "sympathetic" to tr("«Sympathetic» — співчутливий, а не симпатичний (той — «nice, cute»).", "«Sympathetic» means compassionate, not cute."),
        "artist" to tr("«Artist» — художник або митець, не обов'язково артист.", "«Artist» is usually a painter or creator."),
        "decade" to tr("«Decade» — десятиліття, а не декада.", "«Decade» means ten years."),
        "actual" to tr("«Actual» — справжній, а не актуальний (актуальний — «relevant, current»).", "«Actual» means real, not current."),
        "cabinet" to tr("«Cabinet» — шафка, а не кабінет (кабінет — «office, study»).", "«Cabinet» is a cupboard, not an office."),
        "conductor" to tr("«Conductor» — диригент або контролер у транспорті.", "«Conductor» is a ticket inspector or an orchestra leader."),
    )
}
