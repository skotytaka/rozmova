package app.rozmova.content.en

import app.rozmova.content.BotScript
import app.rozmova.content.CourseContent
import app.rozmova.content.Examples
import app.rozmova.content.LinkerSet
import app.rozmova.content.Partner
import app.rozmova.content.Ranks
import app.rozmova.content.StarterWord
import app.rozmova.core.Course
import app.rozmova.core.tr

val EnglishCourse = CourseContent(
    course = Course.EN,
    partner = Partner(
        name = "Emma",
        subtitle = tr("твоя подруга з Лондона • без сорому за помилки", "your friend from London • no shame in mistakes"),
        persona = "Emma, a friendly young Londoner",
    ),
    topics = EnglishTopics.all,
    quests = EnglishQuests.all,
    speedCards = EnglishSpeedCards.all,
    phrasebook = EnglishPhrasebook.all,
    linkers = LinkerSet(
        all = listOf("actually", "anyway", "by the way", "I mean", "basically", "kind of", "to be honest", "you know", "fair enough", "so"),
        core = listOf("actually", "anyway", "by the way", "I mean", "basically", "kind of", "to be honest", "you know"),
    ),
    starterWords = listOf(
        StarterWord("actually", tr("насправді / взагалі-то", "in fact, really")),
        StarterWord("anyway", tr("хай там як / ну гаразд", "in any case; back to the point")),
        StarterWord("by the way", tr("до речі", "incidentally")),
        StarterWord("I mean", tr("тобто / я маю на увазі", "what I'm trying to say is")),
        StarterWord("basically", tr("по суті / загалом", "in short, essentially")),
        StarterWord("kind of", tr("ну типу / трохи", "somewhat, sort of")),
        StarterWord("to be honest", tr("чесно кажучи", "honestly")),
        StarterWord("fair enough", tr("справедливо / зрозуміло", "that's reasonable, OK")),
    ),
    ranks = Ranks.build(
        fluent = tr("Говорю «no worries»", "Talking «no worries»"),
        legend = tr("Легенда Лондона", "London legend"),
    ),
    bot = BotScript(
        praise = listOf(
            en("Nice, that linking word sounded totally natural!", "Супер, ця зв'язка прозвучала абсолютно природно!"),
            en("You sound like a local, seriously!", "Звучиш як місцевий, серйозно!"),
            en("Brilliant, that's exactly how we talk.", "Чудово, саме так ми й говоримо."),
        ),
        neutral = listOf(
            en("That makes sense.", "Це має сенс."),
            en("I see.", "Зрозуміло."),
            en("Oh, interesting.", "О, цікаво."),
            en("Right, I get you.", "Ясно, розумію тебе."),
        ),
        tired = en("I get it, with a low battery you don't need long sentences.", "Розумію, коли батарейка сіла, довгі речення не потрібні."),
        question = en("Good question! I'd say it depends on the situation 😄", "Гарне питання! Я б сказала, що залежить від ситуації 😄"),
        short = en("Got it.", "Зрозуміла."),
        tiredWords = listOf("tired", "knackered", "exhausted", "swamped", "no energy"),
        followUps = listOf(
            en("By the way, do you ever have a whole sentence in your head but say something shorter out loud?", "До речі, буває, що в голові ціле речення, а вголос кажеш щось коротше?"),
            en("And if you had to choose without thinking, what would you do first?", "А якби треба було обрати без роздумів, що б ти зробив першим?"),
            en("What's something that really made you happy recently?", "Що тебе нещодавно по-справжньому порадувало?"),
            en("And what are you planning for the weekend?", "А що плануєш на вихідні?"),
            en("Which English word do you like the most?", "Яке англійське слово тобі найбільше подобається?"),
        ),
        followUpTip = tr(
            "Почни відповідь із «Actually…» або «I'd probably…» — це дає секунду подумати.",
            "Start your answer with «Actually…» or «I'd probably…» — it buys you a second to think.",
        ),
        followUpSuggestions = listOf(
            en("Actually, yeah, that happens to me a lot.", "Насправді так, у мене таке часто буває."),
            en("I'd probably rest first.", "Мабуть, я б спершу відпочив."),
            en("I don't know, to be honest. We'll see.", "Чесно кажучи, не знаю. Побачимо."),
        ),
        showPhrase = { phrase ->
            en(
                "No problem, I get it! In English you can say: “$phrase” Try typing it or saying it out loud!",
                "Усе ок, розумію! Англійською це можна сказати так: «$phrase» Спробуй написати або сказати вголос!",
            )
        },
        encourage = en(
            "I can see you want to say something 🙂 Try it in simple English words. Even “I don't know how to say…” is totally fine!",
            "Бачу, що ти хочеш щось сказати 🙂 Спробуй простими англійськими словами. Навіть «I don't know how to say…» — цілком нормально!",
        ),
        encourageTip = tr("Довші думки перекладай у вкладці «Сказати».", "Use the «Say it» tab to translate longer thoughts."),
    ),
    examples = Examples(
        check = "Actually, I think it's a good idea, but I'm a bit tired.",
        lookup = "knackered, fair enough…",
    ),
)
