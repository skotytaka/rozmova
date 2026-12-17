package app.rozmova.content.de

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

val GermanCourse = CourseContent(
    course = Course.DE,
    partner = Partner(
        name = "Lukas",
        subtitle = tr("твій друг із Берліна • без сорому за помилки", "your friend from Berlin • no shame in mistakes"),
        persona = "Lukas, a friendly young German from Berlin",
    ),
    topics = GermanTopics.all,
    quests = GermanQuests.all,
    speedCards = GermanSpeedCards.all,
    phrasebook = GermanPhrasebook.all,
    linkers = LinkerSet(
        all = listOf("also", "eigentlich", "übrigens", "halt", "na ja", "sozusagen", "egal", "genau", "irgendwie", "ehrlich gesagt"),
        core = listOf("also", "eigentlich", "übrigens", "halt", "na ja", "sozusagen", "egal", "ehrlich gesagt"),
    ),
    starterWords = listOf(
        StarterWord("also", tr("отже / ну", "so, well")),
        StarterWord("eigentlich", tr("власне / насправді", "actually")),
        StarterWord("übrigens", tr("до речі", "by the way")),
        StarterWord("halt", tr("просто / ну що поробиш", "just, simply (that's how it is)")),
        StarterWord("na ja", tr("ну, як сказати", "well…")),
        StarterWord("sozusagen", tr("так би мовити", "so to speak")),
        StarterWord("egal", tr("байдуже / хай там як", "doesn't matter; anyway")),
        StarterWord("alles gut", tr("усе добре / без проблем", "all good, no problem")),
    ),
    ranks = Ranks.build(
        fluent = tr("Говорю «alles gut»", "Talking «alles gut»"),
        legend = tr("Легенда Берліна", "Berlin legend"),
    ),
    bot = BotScript(
        praise = listOf(
            line("Super, das Füllwort passt total natürlich!", "Супер, це слово-зв'язка звучить абсолютно природно!", "Great, that linking word sounds totally natural!"),
            line("Du klingst wie ein Einheimischer, echt!", "Звучиш як місцевий, серйозно!", "You sound like a local, seriously!"),
            line("Klasse, genau so reden wir.", "Чудово, саме так ми й говоримо.", "Excellent, that's exactly how we talk."),
        ),
        neutral = listOf(
            line("Das macht Sinn.", "Це має сенс.", "That makes sense."),
            line("Verstehe.", "Зрозумів.", "I see."),
            line("Ach so, interessant.", "А, ясно, цікаво.", "Oh, interesting."),
            line("Klar, verstehe ich.", "Ясно, розумію.", "Sure, I get it."),
        ),
        tired = line("Verstehe, mit leerem Akku braucht man keine langen Sätze.", "Розумію, коли батарейка сіла, довгі речення не потрібні.", "I get it, with a flat battery you don't need long sentences."),
        question = line("Gute Frage! Ich würde sagen, es kommt auf die Situation an 😄", "Гарне питання! Я б сказав, що залежить від ситуації 😄", "Good question! I'd say it depends on the situation 😄"),
        short = line("Alles klar.", "Зрозумів.", "Got it."),
        tiredWords = listOf("müde", "fertig", "kaputt", "erschöpft", "keine energie", "schaffe es nicht"),
        followUps = listOf(
            line("Übrigens, hast du manchmal einen ganzen Satz im Kopf, sagst aber laut etwas Kürzeres?", "До речі, буває, що в голові ціле речення, а вголос кажеш щось коротше?", "By the way, do you ever have a whole sentence in your head but say something shorter out loud?"),
            line("Und wenn du ohne Nachdenken wählen müsstest, was würdest du zuerst machen?", "А якби треба було обрати без роздумів, що б ти зробив першим?", "And if you had to choose without thinking, what would you do first?"),
            line("Was hat dich zuletzt richtig gefreut?", "Що тебе востаннє по-справжньому порадувало?", "What's something that really made you happy recently?"),
            line("Und was hast du am Wochenende vor?", "А що плануєш на вихідні?", "And what are you planning for the weekend?"),
            line("Welches deutsche Wort magst du am liebsten?", "Яке німецьке слово тобі найбільше подобається?", "Which German word do you like the most?"),
        ),
        followUpTip = tr(
            "Почни відповідь із «Also…» або «Eigentlich…» — це дає секунду подумати.",
            "Start your answer with «Also…» or «Eigentlich…» — it buys you a second to think.",
        ),
        followUpSuggestions = listOf(
            line("Eigentlich ja, das passiert mir oft.", "Насправді так, у мене таке часто буває.", "Actually yes, that happens to me a lot."),
            line("Ich würde mich wahrscheinlich zuerst ausruhen.", "Мабуть, я б спершу відпочив.", "I'd probably rest first."),
            line("Keine Ahnung, mal sehen.", "Гадки не маю, побачимо.", "No idea, we'll see."),
        ),
        showPhrase = { phrase ->
            line(
                "Alles gut, verstehe! Auf Deutsch kannst du sagen: „$phrase“ Schreib es oder sag es laut!",
                "Усе ок, розумію! Німецькою це можна сказати так: «$phrase» Спробуй написати або сказати вголос!",
                "No problem, I get it! In German you can say: “$phrase” Try typing it or saying it out loud!",
            )
        },
        encourage = line(
            "Ich sehe, du willst etwas sagen 🙂 Versuch es mit einfachen deutschen Wörtern. Auch „Ich weiß nicht, wie man … sagt“ ist völlig okay!",
            "Бачу, ти хочеш щось сказати 🙂 Спробуй простими німецькими словами. Навіть «Ich weiß nicht, wie man … sagt» — цілком нормально!",
            "I can see you want to say something 🙂 Try it in simple German words. Even “Ich weiß nicht, wie man … sagt” is totally fine!",
        ),
        encourageTip = tr("Довші думки перекладай у вкладці «Сказати».", "Use the «Say it» tab to translate longer thoughts."),
    ),
    examples = Examples(
        check = "Also, ich finde die Idee eigentlich gut, aber ich bin müde.",
        lookup = "übrigens, alles gut…",
    ),
)
