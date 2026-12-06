package app.hovor.content

import app.hovor.core.tr

object Ranks {
    val all = listOf(
        Rank(0, tr("Обережний спостерігач", "Careful observer")),
        Rank(120, tr("Вловлюю вайб", "Catching the vibe")),
        Rank(300, tr("Свій у компанії", "One of the crew")),
        Rank(600, tr("Без гальм у голові", "No brakes in my head")),
        Rank(1000, tr("Майже місцевий", "Almost a local")),
        Rank(1600, tr("Говорю «v pohode»", "Talking «v pohode»")),
        Rank(2500, tr("Легенда Братислави", "Bratislava legend")),
    )

    data class Standing(val level: Int, val rank: Rank, val next: Rank?, val progress: Float)

    fun standing(xp: Int): Standing {
        val index = all.indexOfLast { xp >= it.minXp }.coerceAtLeast(0)
        val rank = all[index]
        val next = all.getOrNull(index + 1)
        val progress = next?.let { (xp - rank.minXp).toFloat() / (it.minXp - rank.minXp) } ?: 1f
        return Standing(index + 1, rank, next, progress.coerceIn(0f, 1f))
    }
}

/** Linking words the app rewards: they make speech sound natural and buy thinking time. */
object Linkers {
    val all = listOf("inak", "čiže", "teda", "vlastne", "proste", "nevadí", "akože", "v pohode", "jasné", "asi")
    private val core = setOf("inak", "čiže", "teda", "vlastne", "proste", "nevadí", "akože")

    fun found(text: String): List<String> {
        val lower = " " + text.lowercase().replace(Regex("[^\\p{L}]+"), " ") + " "
        return core.filter { lower.contains(" $it ") }
    }
}
