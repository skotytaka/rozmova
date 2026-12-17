package app.rozmova.content

import app.rozmova.core.Course
import app.rozmova.core.Tr

/** The conversation partner the learner chats with in a course. */
class Partner(
    val name: String,
    val subtitle: Tr,
    /** Who the partner is, in English, for AI prompts. */
    val persona: String,
)

/**
 * Linking words a course rewards: they make speech sound natural and buy thinking time.
 * [core] are the ones that earn the bonus; [all] also shows a few softer helpers.
 */
class LinkerSet(val all: List<String>, val core: List<String>) {

    val preview: String get() = core.take(5).joinToString()

    /** The core linkers used in [text], matched without case but returned as written ("I mean", not "i mean"). */
    fun found(text: String): List<String> {
        val padded = " " + text.lowercase().replace(Regex("[^\\p{L}']+"), " ") + " "
        return core.filter { padded.contains(" ${it.lowercase()} ") }
    }
}

class StarterWord(val text: String, val meaning: Tr)

/** Example inputs shown as placeholders, so they always match the course language. */
class Examples(val check: String, val lookup: String)

/** Lines the offline partner uses to react and keep the conversation going. */
class BotScript(
    val praise: List<Line>,
    val neutral: List<Line>,
    val tired: Line,
    val question: Line,
    val short: Line,
    /** Stems that mean the learner feels tired or overwhelmed. */
    val tiredWords: List<String>,
    val followUps: List<Line>,
    val followUpTip: Tr,
    val followUpSuggestions: List<Line>,
    /** Shown when the learner wrote in their own language and a phrase matched. */
    val showPhrase: (String) -> Line,
    /** Shown when the learner wrote in their own language and nothing matched. */
    val encourage: Line,
    val encourageTip: Tr,
)

class CourseContent(
    val course: Course,
    val partner: Partner,
    val topics: List<Topic>,
    val quests: List<Quest>,
    val speedCards: List<SpeedCard>,
    val phrasebook: List<Phrase>,
    val linkers: LinkerSet,
    val starterWords: List<StarterWord>,
    val ranks: List<Rank>,
    val bot: BotScript,
    val examples: Examples,
) {
    val lexiconAsset: String get() = "lexicon_${course.code}.txt"

    fun topic(id: String): Topic = topics.firstOrNull { it.id == id } ?: topics.first()

    fun quest(id: String): Quest? = quests.firstOrNull { it.id == id }
}
