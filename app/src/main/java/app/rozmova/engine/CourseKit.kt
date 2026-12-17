package app.rozmova.engine

import app.rozmova.content.CourseContent
import app.rozmova.engine.rules.LanguageRules

/** The offline engines for one course, built around its dictionary. */
class CourseKit(val content: CourseContent, val lexicon: Lexicon) {
    val course get() = content.course
    val translator = OfflineTranslator(content.phrasebook, lexicon)
    val checker = PhraseChecker(content, lexicon, LanguageRules.of(content.course))
    val partner = PartnerBot(content, translator)
}
