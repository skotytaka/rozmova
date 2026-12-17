package app.rozmova.engine

import app.rozmova.content.CourseContent
import app.rozmova.content.Line
import app.rozmova.content.Topic
import app.rozmova.content.Turn
import app.rozmova.core.Tr
import kotlin.random.Random

/**
 * The chat partner's offline brain: reacts to what the learner wrote and moves the
 * topic on with the next scripted question. Used when no AI provider is configured
 * or the network call fails.
 */
class PartnerBot(
    private val content: CourseContent,
    private val translator: OfflineTranslator,
    private val random: Random = Random.Default,
) {

    data class Reply(val line: Line, val tip: Tr?, val suggestions: List<Line>, val nextTurn: Int)

    private val script = content.bot

    fun reply(userText: String, topic: Topic, turn: Int): Reply {
        val next = turn + 1
        val upcoming: Turn? = topic.turns.getOrNull(next)

        if (Text.hasCyrillic(userText)) return helpWithOwnLanguage(userText, topic, turn)

        val reaction = react(userText)
        val question = upcoming?.prompt ?: script.followUps.random(random)
        val combined = Line("${reaction.text} ${question.text}", reaction.tr + question.tr)
        val tip = upcoming?.tip ?: script.followUpTip
        return Reply(combined, tip, upcoming?.suggestions ?: script.followUpSuggestions, if (upcoming != null) next else turn)
    }

    private fun helpWithOwnLanguage(text: String, topic: Topic, turn: Int): Reply {
        val current = topic.turns.getOrNull(turn)
        return when (val result = translator.translate(text)) {
            is OfflineTranslator.Result.Match -> Reply(
                script.showPhrase(result.phrase.live.text),
                result.phrase.live.tr,
                listOf(result.phrase.live, result.phrase.calm),
                turn,
            )
            else -> Reply(script.encourage, script.encourageTip, current?.suggestions.orEmpty(), turn)
        }
    }

    private fun react(text: String): Line {
        val lower = text.lowercase()
        return when {
            content.linkers.found(text).isNotEmpty() -> script.praise.random(random)
            script.tiredWords.any { lower.contains(it) } -> script.tired
            text.trim().endsWith("?") -> script.question
            Text.words(text).size <= 2 -> script.short
            else -> script.neutral.random(random)
        }
    }
}
