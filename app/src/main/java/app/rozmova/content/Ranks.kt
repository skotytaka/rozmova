package app.rozmova.content

import app.rozmova.core.Tr
import app.rozmova.core.tr

object Ranks {

    private val thresholds = listOf(0, 120, 300, 600, 1000, 1600, 2500)

    /** The first five ranks are shared; the last two are flavoured by each course. */
    fun build(fluent: Tr, legend: Tr): List<Rank> {
        val titles = listOf(
            tr("Обережний спостерігач", "Careful observer"),
            tr("Вловлюю вайб", "Catching the vibe"),
            tr("Свій у компанії", "One of the crew"),
            tr("Без гальм у голові", "No brakes in my head"),
            tr("Майже місцевий", "Almost a local"),
            fluent,
            legend,
        )
        return thresholds.zip(titles, ::Rank)
    }

    data class Standing(val level: Int, val rank: Rank, val next: Rank?, val progress: Float)

    fun standing(xp: Int, ranks: List<Rank>): Standing {
        val index = ranks.indexOfLast { xp >= it.minXp }.coerceAtLeast(0)
        val rank = ranks[index]
        val next = ranks.getOrNull(index + 1)
        val progress = next?.let { (xp - rank.minXp).toFloat() / (it.minXp - rank.minXp) } ?: 1f
        return Standing(index + 1, rank, next, progress.coerceIn(0f, 1f))
    }
}
