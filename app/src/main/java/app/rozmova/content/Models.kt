package app.rozmova.content

import app.rozmova.core.Tr
import app.rozmova.core.tr

/** A sentence in the course language paired with its translation. */
class Line(val text: String, val tr: Tr)

fun line(text: String, uk: String, en: String) = Line(text, tr(uk, en))

enum class Register { NEUTRAL, COLLOQUIAL, SLANG, FILLER, FORMAL }

/** One dictionary entry. [forms] lists inflected forms that should resolve to this entry. */
class Gloss(
    val lemma: String,
    val meaning: Tr,
    val register: Register = Register.NEUTRAL,
    val example: String = "",
    val note: Tr? = null,
    val forms: List<String> = emptyList(),
)

/** A step in a chat topic: what the partner says, a small tip and suggested answers. */
class Turn(val prompt: Line, val tip: Tr, val suggestions: List<Line>)

class Topic(val id: String, val emoji: String, val title: Tr, val turns: List<Turn>)

class QuestStep(val npc: Line, val choices: List<Line>)

class Quest(
    val id: String,
    val emoji: String,
    val title: Tr,
    val objective: Tr,
    val badge: Tr,
    val xp: Int,
    /** Words that satisfy the quest objective when used in the player's replies. */
    val goalWords: List<String>,
    val steps: List<QuestStep>,
    val outro: Line,
)

class SpeedCard(val tag: Tr, val situation: Line, val starter: Line)

/**
 * Offline translator entry: when the user's thought contains enough [triggers]
 * (lower-case stems in any supported language) this phrase is offered.
 */
class Phrase(val triggers: List<String>, val live: Line, val calm: Line, val note: Tr)

class Rank(val minXp: Int, val title: Tr)
