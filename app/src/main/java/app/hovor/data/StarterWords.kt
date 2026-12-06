package app.hovor.data

/** The linking words every new learner starts with. */
object StarterWords {

    private val seed = listOf(
        Triple("inak", "до речі / а взагалі / інакше", "by the way; otherwise"),
        Triple("čiže", "тобто / отже", "so, that is"),
        Triple("teda", "ну то / значить", "so, then"),
        Triple("vlastne", "власне / насправді", "actually"),
        Triple("proste", "просто", "simply, just"),
        Triple("nevadí", "нічого страшного", "never mind, no worries"),
        Triple("akože", "ну типу / ніби як", "like, kind of"),
        Triple("v pohode", "нормально / ок / без напруги", "fine, all good, no stress"),
    )

    fun all(today: Long): List<SavedWord> = seed.map { (sk, uk, en) ->
        SavedWord(sk, mapOf("uk" to uk, "en" to en), box = 1, dueDay = today)
    }
}
