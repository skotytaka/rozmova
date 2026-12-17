package app.rozmova.engine

import app.rozmova.content.CourseContent
import app.rozmova.content.Courses
import app.rozmova.content.Line
import app.rozmova.content.Ranks
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EnginesTest {

    private val kits = Course.entries.associateWith { course ->
        val content = Courses.of(course)
        CourseKit(content, Lexicon.fromLines(File("src/main/assets/${content.lexiconAsset}").readLines().asSequence()))
    }

    private fun kit(course: Course) = kits.getValue(course)

    private fun CourseContent.allLines(): List<Line> =
        topics.flatMap { t -> t.turns.flatMap { listOf(it.prompt) + it.suggestions } } +
            quests.flatMap { q -> q.steps.flatMap { listOf(it.npc) + it.choices } + q.outro } +
            speedCards.flatMap { listOf(it.situation, it.starter) } +
            phrasebook.flatMap { listOf(it.live, it.calm) } +
            bot.praise + bot.neutral + bot.followUps + bot.followUpSuggestions +
            listOf(bot.tired, bot.question, bot.short, bot.encourage, bot.showPhrase("x"))

    // Slovak

    @Test
    fun slovakLexiconFindsFormsAndMissingDiacritics() {
        val lexicon = kit(Course.SK).lexicon
        assertEquals(Lexicon.Kind.EXACT, lexicon.lookup("nestíham")?.kind)
        val folded = lexicon.lookup("ciže")
        assertNotNull(folded)
        assertEquals("čiže", folded!!.gloss.lemma)
    }

    @Test
    fun slovakCheckerCatchesRealMistakes() {
        val checker = kit(Course.SK).checker
        val noDiacritics = checker.check("Cize nestiham, prepac.")
        assertTrue(noDiacritics.findings.any { it.severity >= PhraseChecker.Severity.TIP })
        assertNotNull(noDiacritics.corrected)

        assertTrue(checker.check("Ja mám nikto nevie.").score < 100)
        assertEquals("Neviem, čo robiť.", checker.check("Ne viem, čo robiť.").corrected)
    }

    // English

    @Test
    fun englishCheckerCatchesRealMistakes() {
        val checker = kit(Course.EN).checker
        assertEquals("I think it's an apple.", checker.check("i think it's a apple.").corrected)
        assertTrue(checker.check("I don't know nothing.").findings.any { it.severity == PhraseChecker.Severity.ISSUE })
        assertEquals("She doesn't like it.", checker.check("She don't like it.").corrected)
        assertEquals("I agree with you.", checker.check("I am agree with you.").corrected)
        assertTrue(checker.check("I need an hour.").findings.none { it.severity == PhraseChecker.Severity.ISSUE })
    }

    // German

    @Test
    fun germanCheckerCatchesRealMistakes() {
        val checker = kit(Course.DE).checker
        assertEquals("Ich trinke einen Kaffee.", checker.check("Ich trinke einen kaffee.").corrected)
        assertEquals("Das ist schön.", checker.check("Das ist schoen.").corrected)
        assertEquals("Mir ist kalt.", checker.check("Ich bin kalt.").corrected)
        assertTrue(checker.check("Hast du Zeit, können Sie mir helfen?").findings.any { it.severity == PhraseChecker.Severity.TIP })
    }

    // Every course

    @Test
    fun naturalExamplePhrasesScoreWell() {
        for ((course, kit) in kits) {
            val report = kit.checker.check(kit.content.examples.check)
            assertTrue("$course score was ${report.score}: ${report.findings.map { it.message }}", report.score >= 80)
            assertTrue("$course: ${report.findings.map { it.message }}", report.findings.none { it.severity == PhraseChecker.Severity.ISSUE })
        }
    }

    @Test
    fun cyrillicIsBouncedEverywhere() {
        for (kit in kits.values) {
            assertTrue(kit.checker.check("Привіт, як справи?").findings.any { it.severity == PhraseChecker.Severity.ISSUE })
        }
    }

    @Test
    fun everyPresetTranslatesOfflineInEveryCourse() {
        for ((course, kit) in kits) {
            for (lang in Lang.entries) {
                for (preset in Strings.of(lang, course).sayPresets) {
                    val result = kit.translator.translate(preset)
                    assertTrue("$course/$lang preset not matched: $preset -> $result", result is OfflineTranslator.Result.Match)
                }
            }
            val free = kit.translator.translate("вибач, я трохи запізнююсь")
            assertTrue("$course got $free", free is OfflineTranslator.Result.Match)
        }
    }

    @Test
    fun partnerAlwaysAnswers() {
        for ((course, kit) in kits) {
            for (topic in kit.content.topics) {
                var turn = 0
                repeat(topic.turns.size + 2) {
                    val reply = kit.partner.reply(kit.content.examples.check, topic, turn)
                    assertTrue(reply.line.text.isNotBlank())
                    turn = reply.nextTurn
                }
            }
            val help = kit.partner.reply("я не знаю що сказати", kit.content.topics.first(), 0)
            assertTrue("$course", help.line.text.isNotBlank())
        }
    }

    @Test
    fun contentIsComplete() {
        for ((course, kit) in kits) {
            val c = kit.content
            assertEquals(course, c.course)
            assertTrue("$course topics", c.topics.size >= 8)
            assertTrue("$course quests", c.quests.size >= 10 && c.quests.all { q -> q.steps.size >= 3 && q.steps.all { it.choices.size >= 2 } })
            assertTrue("$course speed cards", c.speedCards.size >= 30)
            assertEquals("$course phrasebook covers every thought", 50, c.phrasebook.size)
            assertEquals(7, c.ranks.size)
            assertEquals(c.ranks.map { it.minXp }, c.ranks.map { it.minXp }.sorted())
            assertTrue(c.linkers.all.isNotEmpty() && c.starterWords.size >= 6)
            assertEquals("$course topic ids", c.topics.size, c.topics.map { it.id }.toSet().size)
            assertEquals("$course quest ids", c.quests.size, c.quests.map { it.id }.toSet().size)
            for (lang in Lang.entries) {
                assertTrue(c.quests.all { it.title[lang].isNotBlank() && it.objective[lang].isNotBlank() && it.badge[lang].isNotBlank() })
                assertTrue(c.allLines().all { it.tr[lang].isNotBlank() })
            }
            assertEquals(Ranks.standing(0, c.ranks).level, 1)
        }
    }

    @Test
    fun courseLinesAreWrittenInTheCourseLanguage() {
        for ((course, kit) in kits) {
            val cyrillic = kit.content.allLines().filter { Text.hasCyrillic(it.text) }.map { it.text }
            assertTrue("$course lines with Cyrillic: $cyrillic", cyrillic.isEmpty())
        }
    }

    @Test
    fun everyContentWordIsTappable() {
        val report = kits.mapNotNull { (course, kit) ->
            val words = kit.content.allLines().flatMap { Text.words(it.text) } +
                kit.content.linkers.all.flatMap { Text.words(it) } +
                kit.content.starterWords.flatMap { Text.words(it.text) }
            val missing = words.filter { it.length > 1 && kit.lexicon.lookup(it) == null }.distinct().sorted()
            if (missing.isEmpty()) null else "$course (${missing.size}): ${missing.joinToString(" ")}"
        }
        File("build/missing-words.txt").writeText(report.joinToString("\n"))
        assertTrue("Words missing from the dictionary:\n${report.joinToString("\n")}", report.isEmpty())
    }

    @Test
    fun courseContentPassesItsOwnChecker() {
        for ((course, kit) in kits) {
            val flagged = kit.content.allLines()
                .map { it.text to kit.checker.check(it.text) }
                .filter { (_, r) -> r.findings.any { it.severity == PhraseChecker.Severity.ISSUE } }
                .map { (text, r) -> "$text -> ${r.findings.filter { it.severity == PhraseChecker.Severity.ISSUE }.map { it.message[Lang.EN] }}" }
            assertTrue("$course content flagged by its own checker:\n${flagged.joinToString("\n")}", flagged.isEmpty())
        }
    }
}
