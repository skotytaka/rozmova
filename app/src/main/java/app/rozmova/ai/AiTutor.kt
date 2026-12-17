package app.rozmova.ai

import app.rozmova.content.Courses
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.data.ChatEntry
import app.rozmova.data.Energy
import app.rozmova.data.Level
import app.rozmova.data.KeyVault
import app.rozmova.data.ProgressRepository
import app.rozmova.engine.Tone
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiGloss(
    val lemma: String = "",
    val meaning: String = "",
    val register: String = "",
    val note: String = "",
    val example: String = "",
)

@Serializable
data class AiReply(val text: String = "", val translation: String = "", val tip: String = "")

@Serializable
data class AiVariant(val text: String = "", val translation: String = "")

@Serializable
data class AiTranslation(val live: AiVariant = AiVariant(), val calm: AiVariant = AiVariant(), val note: String = "")

@Serializable
data class AiIssue(val fragment: String = "", val fix: String = "", val why: String = "")

@Serializable
data class AiCheck(
    val score: Int = 0,
    val corrected: String = "",
    val translation: String = "",
    val issues: List<AiIssue> = emptyList(),
    val praise: String = "",
)

/**
 * Turns app features into prompts for whichever provider the learner picked.
 * Every call asks for a small JSON object; callers fall back to the offline
 * engines when this throws.
 */
class AiTutor(private val repo: ProgressRepository, private val vault: KeyVault) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }

    val provider: AiProvider? get() = AiProvider.byId(repo.state.value.settings.provider)

    val isEnabled: Boolean get() = provider?.let { vault.has(it.id) } == true

    fun modelFor(provider: AiProvider): String =
        repo.state.value.settings.models[provider.id]?.takeIf { it.isNotBlank() } ?: provider.defaultModel

    private fun client(): AiClient {
        val p = provider ?: throw AiException(AiException.Kind.NO_KEY, "No provider selected")
        val key = vault.get(p.id) ?: throw AiException(AiException.Kind.NO_KEY, "No key for ${p.title}")
        return p.client(key, modelFor(p))
    }

    private fun persona(lang: Lang, course: Course, level: Level? = null): String {
        val name = course.englishName
        val who = Courses.of(course).partner.persona
        val learner = level?.let { "at level ${it.name}" } ?: "at level A2-B1"
        val pace = when (level) {
            Level.A1 -> "Use very simple words and short sentences."
            Level.B2 -> "Use rich, idiomatic language."
            else -> "Keep the language simple but natural."
        }
        return """
            You are $who, helping a learner $learner speak casual, natural $name. $pace
            The learner's own language is ${lang.englishName}; write every translation, tip and explanation in ${lang.englishName}.
            Your $name must be correct, with correct spelling and diacritics, and sound like real everyday speech, not a textbook.
            Answer with a single JSON object and nothing else.
        """.trimIndent()
    }

    suspend fun gloss(word: String, sentence: String?, lang: Lang, course: Course): AiGloss = ask(
        system = persona(lang, course),
        user = buildString {
            append("Explain the ${course.englishName} word or form \"$word\"")
            sentence?.let { append(" as used in: \"$it\"") }
            append(". Return {\"lemma\": dictionary form, \"meaning\": short translation, ")
            append("\"register\": one of neutral|colloquial|slang|filler|formal, ")
            append("\"note\": when and how natives use it (one sentence), \"example\": a short natural ${course.englishName} example}.")
        },
        serializer = AiGloss.serializer(),
    )

    suspend fun reply(history: List<ChatEntry>, userText: String, topic: String, energy: Energy, lang: Lang, course: Course, level: Level): AiReply {
        val partner = Courses.of(course).partner.name
        val transcript = history.takeLast(10).joinToString("\n") { (if (it.fromUser) "Learner: " else "$partner: ") + it.text }
        val length = when (energy) {
            Energy.LOW -> "Keep it to one short, simple sentence; the learner is tired."
            Energy.NORMAL -> "Reply in one or two sentences."
            Energy.HIGH -> "Reply in two or three sentences and ask an open question that invites a longer answer."
        }
        return ask(
            system = persona(lang, course, level),
            user = """
                Topic: $topic. $length
                If the learner wrote in their own language, show them how to say it in ${course.englishName} and encourage them to try.
                If their ${course.englishName} has a mistake, keep chatting but mention the fix in the tip.
                Conversation so far:
                $transcript
                Learner: $userText
                Return {"text": your ${course.englishName} reply, "translation": its translation, "tip": one short learning tip about their message}.
            """.trimIndent(),
            serializer = AiReply.serializer(),
        )
    }

    suspend fun translate(thought: String, tone: Tone, lang: Lang, course: Course): AiTranslation {
        val style = when (tone) {
            Tone.FRIENDLY -> "between friends"
            Tone.NEUTRAL -> "neutral, for class or work"
            Tone.SHORT -> "as short as possible, for a tired learner"
        }
        return ask(
            system = persona(lang, course),
            user = """
                The learner wants to say this (it may be in any language): "$thought".
                Give two ${course.englishName} versions, $style: a lively spoken one and a calmer, safer one.
                Return {"live": {"text": ..., "translation": literal back-translation}, "calm": {"text": ..., "translation": ...}, "note": why the live version sounds natural}.
            """.trimIndent(),
            serializer = AiTranslation.serializer(),
        )
    }

    suspend fun check(phrase: String, lang: Lang, course: Course, situation: String? = null): AiCheck = ask(
        system = persona(lang, course),
        user = buildString {
            append("Check this ${course.englishName} phrase written by the learner: \"$phrase\".")
            situation?.let { append(" It is a reply to: \"$it\".") }
            append(" Judge grammar, word choice, register and naturalness. Be kind and concrete.")
            append(" Return {\"score\": 0-100, \"corrected\": the most natural correct version, ")
            append("\"translation\": what the learner's phrase means, ")
            append("\"issues\": [{\"fragment\": the wrong part, \"fix\": correction, \"why\": short reason}], ")
            append("\"praise\": what they did well}.")
        },
        serializer = AiCheck.serializer(),
    )

    suspend fun test(provider: AiProvider, key: String, model: String): String {
        val raw = provider.client(key, model).complete(
            "Answer with a JSON object only.",
            "Return {\"text\": \"a short friendly greeting\"}.",
        )
        return decode(raw, AiReply.serializer()).text.ifBlank { raw.take(60) }
    }

    suspend fun listModels(provider: AiProvider, key: String): List<String> =
        provider.client(key, provider.defaultModel).listModels().sorted()

    private suspend fun <T> ask(system: String, user: String, serializer: KSerializer<T>): T =
        decode(client().complete(system, user), serializer)

    private fun <T> decode(raw: String, serializer: KSerializer<T>): T {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) throw AiException(AiException.Kind.BAD_RESPONSE, "No JSON in answer")
        return runCatching { json.decodeFromString(serializer, raw.substring(start, end + 1)) }
            .getOrElse { throw AiException(AiException.Kind.BAD_RESPONSE, "Malformed JSON") }
    }
}
