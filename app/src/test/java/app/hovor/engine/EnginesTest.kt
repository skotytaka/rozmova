package app.hovor.engine

import app.hovor.content.Phrasebook
import app.hovor.content.Quests
import app.hovor.content.Ranks
import app.hovor.content.SpeedCards
import app.hovor.content.Topics
import app.hovor.core.Lang
import app.hovor.core.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EnginesTest {

    private val lexicon = Lexicon.fromLines(File("src/main/assets/lexicon.txt").readLines().asSequence())
    private val checker = PhraseChecker(lexicon)
    private val translator = OfflineTranslator(lexicon)
    private val samo = SamoBot(translator)

    @Test
    fun lexiconFindsFormsAndMissingDiacritics() {
        assertEquals(Lexicon.Kind.EXACT, lexicon.lookup("nestíham")?.kind)
        val folded = lexicon.lookup("ciže")
        assertNotNull(folded)
        assertEquals("čiže", folded!!.gloss.lemma)
    }

    @Test
    fun naturalPhraseScoresWell() {
        val report = checker.check("Inak mám vlastný názor, čiže spravím to po svojom.")
        assertTrue("score was ${report.score}", report.score >= 80)
        assertTrue(report.findings.none { it.severity == PhraseChecker.Severity.ISSUE })
    }

    @Test
    fun checkerCatchesRealMistakes() {
        val noDiacritics = checker.check("Cize nestiham, prepac.")
        assertTrue(noDiacritics.findings.any { it.severity >= PhraseChecker.Severity.TIP })
        assertNotNull(noDiacritics.corrected)

        val doubleNegation = checker.check("Ja mám nikto nevie.")
        assertTrue(doubleNegation.score < 100)

        val cyrillic = checker.check("Привіт, як справи?")
        assertTrue(cyrillic.findings.any { it.severity == PhraseChecker.Severity.ISSUE })
    }

    @Test
    fun everyPresetTranslatesOffline() {
        for (lang in Lang.entries) {
            for (preset in Strings.of(lang).sayPresets) {
                val result = translator.translate(preset)
                assertTrue("$lang preset not matched: $preset -> $result", result is OfflineTranslator.Result.Match)
            }
        }
    }

    @Test
    fun translatorUnderstandsFreeThoughts() {
        val result = translator.translate("вибач, я трохи запізнююсь")
        assertTrue("got $result", result is OfflineTranslator.Result.Match)
    }

    @Test
    fun samoAlwaysAnswers() {
        for (topic in Topics.all) {
            var turn = 0
            repeat(topic.turns.size + 2) {
                val reply = samo.reply("Inak neviem, čiže asi áno.", topic, turn)
                assertTrue(reply.line.sk.isNotBlank())
                turn = reply.nextTurn
            }
        }
        val help = samo.reply("я не знаю що сказати", Topics.all.first(), 0)
        assertTrue(help.line.sk.isNotBlank())
    }

    @Test
    fun contentIsComplete() {
        assertTrue(Topics.all.size >= 8)
        assertTrue(Quests.all.all { q -> q.steps.isNotEmpty() && q.steps.all { it.choices.size >= 2 } })
        assertTrue(SpeedCards.all.size >= 30)
        assertTrue(Phrasebook.all.size >= 50)
        assertEquals(Ranks.all.map { it.minXp }, Ranks.all.map { it.minXp }.sorted())
        for (lang in Lang.entries) {
            assertTrue(Quests.all.all { it.title[lang].isNotBlank() && it.objective[lang].isNotBlank() })
        }
    }

    @Test
    fun everyContentWordIsTappable() {
        val lines = Topics.all.flatMap { t -> t.turns.flatMap { listOf(it.samo) + it.suggestions } } +
            Quests.all.flatMap { q -> q.steps.flatMap { listOf(it.npc) + it.choices } + q.outro } +
            SpeedCards.all.flatMap { listOf(it.situation, it.starter) } +
            Phrasebook.all.flatMap { listOf(it.live, it.calm) }
        val missing = lines.flatMap { Text.words(it.sk) }
            .filter { it.length > 1 && lexicon.lookup(it) == null }
            .distinct()
        assertTrue("Words missing from the dictionary: $missing", missing.isEmpty())
    }
}
