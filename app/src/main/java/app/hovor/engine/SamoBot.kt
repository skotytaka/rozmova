package app.hovor.engine

import app.hovor.content.Line
import app.hovor.content.Linkers
import app.hovor.content.Topic
import app.hovor.content.Turn
import app.hovor.content.line
import app.hovor.core.Tr
import app.hovor.core.tr
import kotlin.random.Random

/**
 * Samo's offline brain: reacts to what the learner wrote and moves the topic on
 * with the next scripted question. Used when no AI provider is configured or the
 * network call fails.
 */
class SamoBot(private val translator: OfflineTranslator, private val random: Random = Random.Default) {

    data class Reply(val line: Line, val tip: Tr?, val suggestions: List<Line>, val nextTurn: Int)

    fun reply(userText: String, topic: Topic, turn: Int): Reply {
        val next = turn + 1
        val upcoming: Turn? = topic.turns.getOrNull(next)

        if (Text.hasCyrillic(userText)) return helpWithUkrainian(userText, topic, turn)

        val reaction = react(userText)
        val question = upcoming?.samo ?: genericFollowUps.random(random)
        val combined = Line("${reaction.sk} ${question.sk}", reaction.tr + question.tr)
        val tip = upcoming?.tip ?: genericTip
        return Reply(combined, tip, upcoming?.suggestions ?: genericSuggestions, if (upcoming != null) next else turn)
    }

    private fun helpWithUkrainian(text: String, topic: Topic, turn: Int): Reply {
        val current = topic.turns.getOrNull(turn)
        return when (val result = translator.translate(text)) {
            is OfflineTranslator.Result.Match -> {
                val sk = result.phrase.live.sk
                Reply(
                    line(
                        "V pohode, rozumiem! Po slovensky to môžeš povedať takto: „$sk“ Skús to napísať alebo povedať nahlas!",
                        "Усе ок, розумію! Словацькою це можна сказати так: «$sk» Спробуй написати або сказати вголос!",
                        "No problem, I get it! In Slovak you can say: “$sk” Try typing it or saying it out loud!",
                    ),
                    result.phrase.live.tr,
                    listOf(result.phrase.live, result.phrase.calm),
                    turn,
                )
            }
            else -> Reply(
                line(
                    "Rozumiem, že chceš niečo povedať 🙂 Skús to aspoň jednoduchými slovami po slovensky. Aj „neviem, ako sa povie…“ je úplne v pohode!",
                    "Розумію, що ти хочеш щось сказати 🙂 Спробуй хоча б простими словами словацькою. Навіть «neviem, ako sa povie…» — цілком нормально!",
                    "I get that you want to say something 🙂 Try it in simple Slovak words. Even “neviem, ako sa povie…” is totally fine!",
                ),
                tr("Довші думки перекладай у вкладці «Сказати».", "Use the «Say it» tab to translate longer thoughts."),
                current?.suggestions.orEmpty(),
                turn,
            )
        }
    }

    private fun react(text: String): Line {
        val lower = text.lowercase()
        return when {
            Linkers.found(text).isNotEmpty() -> praise.random(random)
            tiredWords.any { lower.contains(it) } -> line(
                "Chápem, pri nízkej baterke netreba dlhé vety.",
                "Розумію, коли батарейка сіла, довгі речення не потрібні.",
                "I get it, with a low battery you don't need long sentences.",
            )
            text.trim().endsWith("?") -> line(
                "Dobrá otázka! Ja by som povedal, že záleží od situácie 😄",
                "Гарне питання! Я б сказав, що залежить від ситуації 😄",
                "Good question! I'd say it depends on the situation 😄",
            )
            Text.words(text).size <= 2 -> line("Jasné.", "Ясно.", "Got it.")
            else -> neutral.random(random)
        }
    }

    private val praise = listOf(
        line("Super, tá spojka tam sadla úplne prirodzene!", "Супер, ця зв'язка лягла абсолютно природно!", "Great, that linking word fit perfectly!"),
        line("Znieš ako domáci, fakt!", "Звучиш як місцевий, реально!", "You sound like a local, seriously!"),
        line("Výborne, presne takto hovoríme.", "Чудово, саме так ми й говоримо.", "Excellent, that's exactly how we talk."),
    )

    private val neutral = listOf(
        line("To dáva zmysel.", "Це має сенс.", "That makes sense."),
        line("Rozumiem.", "Зрозумів.", "I see."),
        line("Aha, zaujímavé.", "Ага, цікаво.", "Oh, interesting."),
        line("Jasné, chápem ťa.", "Ясно, розумію тебе.", "Sure, I get you."),
    )

    private val tiredWords = listOf("unaven", "nestíham", "zle", "vyšťaven", "nevládzem", "nemám síl")

    private val genericFollowUps = listOf(
        line("Inak, stáva sa ti, že máš v hlave celú vetu, ale nahlas povieš niečo kratšie?", "До речі, буває, що в голові ціле речення, а вголос кажеш щось коротше?", "By the way, do you ever have a whole sentence in your head but say something shorter out loud?"),
        line("A keby si si mal vybrať bez rozmýšľania, čo by si spravil ako prvé?", "А якби треба було обрати без роздумів, що б ти зробив першим?", "And if you had to choose without thinking, what would you do first?"),
        line("Čo ťa naposledy fakt potešilo?", "Що тебе востаннє по-справжньому порадувало?", "What's something that really made you happy recently?"),
        line("A čo plánuješ cez víkend?", "А що плануєш на вихідні?", "And what are you planning for the weekend?"),
        line("Ktoré slovenské slovo sa ti najviac páči?", "Яке словацьке слово тобі найбільше подобається?", "Which Slovak word do you like the most?"),
    )

    private val genericTip = tr(
        "Почни відповідь із «Vlastne…» або «Asi by som…» — це дає секунду подумати.",
        "Start your answer with «Vlastne…» or «Asi by som…» — it buys you a second to think.",
    )

    private val genericSuggestions = listOf(
        line("Vlastne hej, stáva sa mi to často.", "Насправді так, у мене таке часто буває.", "Actually yes, that happens to me a lot."),
        line("Asi by som si najprv oddýchol.", "Мабуть, я б спершу відпочив.", "I'd probably rest first."),
        line("Proste neviem, uvidíme.", "Просто не знаю, побачимо.", "I just don't know, we'll see."),
    )
}
