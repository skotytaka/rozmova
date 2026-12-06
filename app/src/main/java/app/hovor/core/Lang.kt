package app.hovor.core

/**
 * Languages the app can translate Slovak into. The UI follows the same choice,
 * so adding a language means one new entry here, a [UiStrings] instance and
 * translations in the content files (missing ones fall back to English).
 */
enum class Lang(val code: String, val flag: String, val nativeName: String, val englishName: String) {
    UK("uk", "🇺🇦", "Українська", "Ukrainian"),
    EN("en", "🇬🇧", "English", "English");

    companion object {
        fun fromCode(code: String?): Lang = entries.firstOrNull { it.code == code } ?: UK
    }
}

/** A piece of text available in several languages. */
class Tr(private val values: Map<Lang, String>) {
    operator fun get(lang: Lang): String =
        values[lang] ?: values[Lang.EN] ?: values.values.first()

    /** Joins two texts sentence-wise in every language. */
    operator fun plus(other: Tr): Tr = Tr(Lang.entries.associateWith { "${get(it)} ${other[it]}" })

    override fun toString(): String = get(Lang.EN)
}

fun tr(uk: String, en: String): Tr = Tr(mapOf(Lang.UK to uk, Lang.EN to en))
