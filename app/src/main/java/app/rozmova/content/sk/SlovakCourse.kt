package app.rozmova.content.sk

import app.rozmova.content.BotScript
import app.rozmova.content.CourseContent
import app.rozmova.content.Examples
import app.rozmova.content.LinkerSet
import app.rozmova.content.Partner
import app.rozmova.content.Ranks
import app.rozmova.content.StarterWord
import app.rozmova.content.line
import app.rozmova.core.Course
import app.rozmova.core.tr

val SlovakCourse = CourseContent(
    course = Course.SK,
    partner = Partner(
        name = "Samo",
        subtitle = tr("твій словацький друг • без сорому за помилки", "your Slovak friend • no shame in mistakes"),
        persona = "Samo, a friendly young Slovak from Bratislava",
    ),
    topics = SlovakTopics.all,
    quests = SlovakQuests.all,
    speedCards = SlovakSpeedCards.all,
    phrasebook = SlovakPhrasebook.all,
    linkers = LinkerSet(
        all = listOf("inak", "čiže", "teda", "vlastne", "proste", "nevadí", "akože", "v pohode", "jasné", "asi"),
        core = listOf("inak", "čiže", "teda", "vlastne", "proste", "nevadí", "akože"),
    ),
    starterWords = listOf(
        StarterWord("inak", tr("до речі / а взагалі / інакше", "by the way; otherwise")),
        StarterWord("čiže", tr("тобто / отже", "so, that is")),
        StarterWord("teda", tr("ну то / значить", "so, then")),
        StarterWord("vlastne", tr("власне / насправді", "actually")),
        StarterWord("proste", tr("просто", "simply, just")),
        StarterWord("nevadí", tr("нічого страшного", "never mind, no worries")),
        StarterWord("akože", tr("ну типу / ніби як", "like, kind of")),
        StarterWord("v pohode", tr("нормально / ок / без напруги", "fine, all good, no stress")),
    ),
    ranks = Ranks.build(
        fluent = tr("Говорю «v pohode»", "Talking «v pohode»"),
        legend = tr("Легенда Братислави", "Bratislava legend"),
    ),
    bot = BotScript(
        praise = listOf(
            line("Super, tá spojka tam sadla úplne prirodzene!", "Супер, ця зв'язка лягла абсолютно природно!", "Great, that linking word fit perfectly!"),
            line("Znieš ako domáci, fakt!", "Звучиш як місцевий, реально!", "You sound like a local, seriously!"),
            line("Výborne, presne takto hovoríme.", "Чудово, саме так ми й говоримо.", "Excellent, that's exactly how we talk."),
        ),
        neutral = listOf(
            line("To dáva zmysel.", "Це має сенс.", "That makes sense."),
            line("Rozumiem.", "Зрозумів.", "I see."),
            line("Aha, zaujímavé.", "Ага, цікаво.", "Oh, interesting."),
            line("Jasné, chápem ťa.", "Ясно, розумію тебе.", "Sure, I get you."),
        ),
        tired = line("Chápem, pri nízkej baterke netreba dlhé vety.", "Розумію, коли батарейка сіла, довгі речення не потрібні.", "I get it, with a low battery you don't need long sentences."),
        question = line("Dobrá otázka! Ja by som povedal, že záleží od situácie 😄", "Гарне питання! Я б сказав, що залежить від ситуації 😄", "Good question! I'd say it depends on the situation 😄"),
        short = line("Jasné.", "Ясно.", "Got it."),
        tiredWords = listOf("unaven", "nestíham", "zle", "vyšťaven", "nevládzem", "nemám síl"),
        followUps = listOf(
            line("Inak, stáva sa ti, že máš v hlave celú vetu, ale nahlas povieš niečo kratšie?", "До речі, буває, що в голові ціле речення, а вголос кажеш щось коротше?", "By the way, do you ever have a whole sentence in your head but say something shorter out loud?"),
            line("A keby si si mal vybrať bez rozmýšľania, čo by si spravil ako prvé?", "А якби треба було обрати без роздумів, що б ти зробив першим?", "And if you had to choose without thinking, what would you do first?"),
            line("Čo ťa naposledy fakt potešilo?", "Що тебе востаннє по-справжньому порадувало?", "What's something that really made you happy recently?"),
            line("A čo plánuješ cez víkend?", "А що плануєш на вихідні?", "And what are you planning for the weekend?"),
            line("Ktoré slovenské slovo sa ti najviac páči?", "Яке словацьке слово тобі найбільше подобається?", "Which Slovak word do you like the most?"),
        ),
        followUpTip = tr(
            "Почни відповідь із «Vlastne…» або «Asi by som…» — це дає секунду подумати.",
            "Start your answer with «Vlastne…» or «Asi by som…» — it buys you a second to think.",
        ),
        followUpSuggestions = listOf(
            line("Vlastne hej, stáva sa mi to často.", "Насправді так, у мене таке часто буває.", "Actually yes, that happens to me a lot."),
            line("Asi by som si najprv oddýchol.", "Мабуть, я б спершу відпочив.", "I'd probably rest first."),
            line("Proste neviem, uvidíme.", "Просто не знаю, побачимо.", "I just don't know, we'll see."),
        ),
        showPhrase = { phrase ->
            line(
                "V pohode, rozumiem! Po slovensky to môžeš povedať takto: „$phrase“ Skús to napísať alebo povedať nahlas!",
                "Усе ок, розумію! Словацькою це можна сказати так: «$phrase» Спробуй написати або сказати вголос!",
                "No problem, I get it! In Slovak you can say: “$phrase” Try typing it or saying it out loud!",
            )
        },
        encourage = line(
            "Rozumiem, že chceš niečo povedať 🙂 Skús to aspoň jednoduchými slovami po slovensky. Aj „neviem, ako sa povie…“ je úplne v pohode!",
            "Розумію, що ти хочеш щось сказати 🙂 Спробуй хоча б простими словами словацькою. Навіть «neviem, ako sa povie…» — цілком нормально!",
            "I get that you want to say something 🙂 Try it in simple Slovak words. Even “neviem, ako sa povie…” is totally fine!",
        ),
        encourageTip = tr("Довші думки перекладай у вкладці «Сказати».", "Use the «Say it» tab to translate longer thoughts."),
    ),
    examples = Examples(
        check = "Inak mám vlastný názor, čiže spravím to po svojom.",
        lookup = "nestíham, v pohode…",
    ),
)
