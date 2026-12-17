package app.rozmova.core

import java.util.Locale

/**
 * Languages the app can teach. Everything language-specific (content, dictionary,
 * grammar rules, voice) hangs off this enum, so a new course is one entry here plus
 * its content package.
 */
enum class Course(
    val code: String,
    val flag: String,
    val localeTag: String,
    val englishName: String,
    val nativeName: String,
) {
    SK("sk", "🇸🇰", "sk-SK", "Slovak", "Slovenčina"),
    EN("en", "🇬🇧", "en-GB", "English", "English"),
    DE("de", "🇩🇪", "de-DE", "German", "Deutsch");

    val locale: Locale get() = Locale.forLanguageTag(localeTag)

    /** Learning the language you already use for the interface makes no sense. */
    fun canBeLearnedIn(lang: Lang): Boolean = code != lang.code

    companion object {
        fun fromCode(code: String?): Course? = entries.firstOrNull { it.code == code }
    }
}

/** How a course's language is named inside interface sentences. */
class LanguageForms(
    /** "словацька", "Slovak" */
    val name: String,
    /** "словацькою", "in Slovak" */
    val inLanguage: String,
    /** "у Словаччині", "in Slovakia" */
    val inCountry: String,
)

fun Course.forms(lang: Lang): LanguageForms = when (lang) {
    Lang.UK -> when (this) {
        Course.SK -> LanguageForms("словацька", "словацькою", "у Словаччині")
        Course.EN -> LanguageForms("англійська", "англійською", "у Британії")
        Course.DE -> LanguageForms("німецька", "німецькою", "у Німеччині")
    }
    Lang.EN -> when (this) {
        Course.SK -> LanguageForms("Slovak", "in Slovak", "in Slovakia")
        Course.EN -> LanguageForms("English", "in English", "in Britain")
        Course.DE -> LanguageForms("German", "in German", "in Germany")
    }
}
