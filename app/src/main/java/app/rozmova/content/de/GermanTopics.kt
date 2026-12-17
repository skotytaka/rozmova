package app.rozmova.content.de

import app.rozmova.content.Topic
import app.rozmova.content.Turn
import app.rozmova.content.line
import app.rozmova.core.tr

object GermanTopics {

    val all: List<Topic> = listOf(
        Topic(
            id = "daily", emoji = "☕", title = tr("Будні й кава", "Everyday & coffee"),
            turns = listOf(
                Turn(
                    line(
                        "Hey! Wie läuft dein Tag? Du siehst aus, als hättest du entweder viel Energie oder als bräuchtest du einen zweiten Kaffee 😄",
                        "Привіт! Як минає твій день? Виглядаєш так, ніби в тебе або купа енергії, або тобі потрібна друга кава 😄",
                        "Hey! How's your day going? You look like you've either got loads of energy or need a second coffee 😄",
                    ),
                    tr(
                        "«Wie läuft…?» — «Як іде…?» Найпростіший спосіб спитати про справи.",
                        "«Wie läuft…?» — «How is … going?» The easiest way to ask how things are.",
                    ),
                    listOf(
                        line("Ganz gut, ich bin nur ein bisschen müde.", "Цілком добре, просто трохи втомлений.", "Pretty good, I'm just a bit tired."),
                        line("Eigentlich habe ich einen schönen Tag, nur viel zu tun.", "Насправді в мене гарний день, просто багато справ.", "Actually, I'm having a nice day, I just have a lot to do."),
                        line("Also, einen Kaffee würde ich echt gern trinken.", "Ну, каву я б реально випив.", "Well, I'd really like a coffee."),
                    ),
                ),
                Turn(
                    line(
                        "Verstehe. Und was steht heute noch an? Hast du Pläne, oder chillst du einfach?",
                        "Зрозуміло. А що в тебе сьогодні ще? Маєш плани чи просто відпочиваєш?",
                        "Got it. And what's still ahead today? Any plans, or are you just chilling?",
                    ),
                    tr(
                        "Плани зручно описувати через «ich gehe + інфінітив»: Ich gehe einkaufen. (Іду в магазин.)",
                        "Describe plans with «ich gehe + infinitive»: Ich gehe einkaufen. (I'm going shopping.)",
                    ),
                    listOf(
                        line("Ich gehe zur Arbeit und abends gehe ich wahrscheinlich einkaufen.", "Іду на роботу, а ввечері, мабуть, піду в магазин.", "I'm going to work and in the evening I'll probably go shopping."),
                        line("Eigentlich nichts Großes, einfach ausruhen.", "Насправді нічого особливого, просто відпочинок.", "Nothing big, actually, just resting."),
                        line("Ich habe viel zu tun, also mal sehen, was ich schaffe.", "Справ багато, тож побачимо, що встигну.", "I've got a lot to do, so we'll see what I manage."),
                    ),
                ),
                Turn(
                    line(
                        "Kenne ich. Übrigens, trinkst du lieber Kaffee oder Tee, wenn du Energie brauchst?",
                        "Знайоме. До речі, ти більше любиш каву чи чай, коли потрібна енергія?",
                        "I know that feeling. By the way, do you prefer coffee or tea when you need energy?",
                    ),
                    tr(
                        "«Lieber» = «краще / охочіше» — головне слово, щоб говорити про вподобання.",
                        "«Lieber» means «rather» — the key word for talking about preferences.",
                    ),
                    listOf(
                        line("Kaffee, auf jeden Fall. Tee eher am Abend.", "Каву, однозначно. Чай — радше ввечері.", "Coffee, definitely. Tea is more for the evening."),
                        line("Lieber Tee, von Kaffee werde ich nervös.", "Краще чай, від кави я нервую.", "I'd rather have tea, coffee makes me nervous."),
                        line("Egal, Hauptsache heiß.", "Байдуже, головне — гаряче.", "Doesn't matter, as long as it's hot."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "study", emoji = "🎓", title = tr("Навчання й гроші", "Study & money"),
            turns = listOf(
                Turn(
                    line(
                        "Na, wie läuft das Studium? Überlebst du, oder ist es schon zu viel?",
                        "Ну, як навчання? Виживаєш чи вже забагато?",
                        "So, how's uni going? Are you surviving, or is it already too much?",
                    ),
                    tr(
                        "«Na?» — розмовне «ну?», з якого німці починають купу питань.",
                        "«Na?» is the casual «so?» that starts lots of German questions.",
                    ),
                    listOf(
                        line("Ich überlebe, aber ich muss viel lesen.", "Виживаю, але треба багато читати.", "I'm surviving, but I have to read a lot."),
                        line("Eigentlich geht's, ich brauche nur mehr Schlaf.", "Насправді нормально, просто треба більше спати.", "Actually it's fine, I just need more sleep."),
                        line("Ehrlich gesagt, ein bisschen zu viel.", "Чесно кажучи, трохи забагато.", "To be honest, a bit too much."),
                    ),
                ),
                Turn(
                    line(
                        "Und hast du einen Nebenjob, oder passt das nicht zum Studium?",
                        "А в тебе є підробіток, чи він не поєднується з навчанням?",
                        "And do you have a side job, or does that not work with uni?",
                    ),
                    tr(
                        "«Nebenjob» — підробіток. Студенти часто працюють у кафе чи магазинах.",
                        "«Nebenjob» is a side job. Students often work in cafés or shops.",
                    ),
                    listOf(
                        line("Ja, ich arbeite am Wochenende in einem Café.", "Так, я працюю на вихідних у кафе.", "Yes, I work in a café at the weekend."),
                        line("Noch nicht, aber ich suche etwas.", "Ще ні, але шукаю щось.", "Not yet, but I'm looking for something."),
                        line("Ja, deshalb habe ich wenig Freizeit.", "Так, тому вільного часу мало.", "Yes, so I don't have much free time."),
                    ),
                ),
                Turn(
                    line(
                        "Und die Miete? Hier ist es ziemlich teuer, oder?",
                        "А оренда? Тут досить дорого, так?",
                        "And the rent? It's pretty expensive here, isn't it?",
                    ),
                    tr(
                        "«…, oder?» у кінці — як українське «…, так?» Запрошує погодитися.",
                        "«…, oder?» at the end works like «…, right?» and invites agreement.",
                    ),
                    listOf(
                        line("Ja, die Hälfte meines Gehalts geht für die Miete drauf.", "Так, половина зарплати йде на оренду.", "Yeah, half my pay goes on rent."),
                        line("Ich wohne in einer WG, also geht es.", "Я живу у спільній квартирі, тож нормально.", "I live in a flatshare, so it's doable."),
                        line("Schon teuer, aber was soll man machen.", "Таки дорого, але що поробиш.", "It's expensive, but what can you do."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "hangout", emoji = "🍻", title = tr("Тусовка", "Going out"),
            turns = listOf(
                Turn(
                    line(
                        "Hast du heute Abend Lust auf was? Ein paar von uns gehen in eine Bar.",
                        "Хочеш сьогодні ввечері кудись? Дехто з нас іде в бар.",
                        "Are you up for something tonight? A few of us are going to a bar.",
                    ),
                    tr(
                        "«Lust haben auf…» — «мати бажання на…». Дуже розмовно й дружньо.",
                        "«Lust haben auf…» means to feel like something. Casual and friendly.",
                    ),
                    listOf(
                        line("Klar, warum nicht! Um wie viel Uhr?", "Звісно, чому б ні! О котрій?", "Sure, why not! What time?"),
                        line("Gern, aber ich bin heute ein bisschen müde.", "Залюбки, але сьогодні я трохи втомлений.", "I'd like to, but I'm a bit tired today."),
                        line("Vielleicht, ich sage dir später Bescheid.", "Можливо, я тобі пізніше скажу.", "Maybe, I'll let you know later."),
                    ),
                ),
                Turn(
                    line(
                        "Wir treffen uns um acht in der Stadt. Wen willst du noch einladen?",
                        "Зустрічаємося о восьмій у місті. Кого ще хочеш запросити?",
                        "We're meeting at eight in town. Who else do you want to invite?",
                    ),
                    tr(
                        "«Sich treffen» — зустрічатися. Wir treffen uns um acht.",
                        "«Sich treffen» means to meet up. Wir treffen uns um acht.",
                    ),
                    listOf(
                        line("Ich frage meine Mitbewohnerin, sie ist immer dabei.", "Я спитаю сусідку по квартирі, вона завжди за.", "I'll ask my flatmate, she's always up for it."),
                        line("Eigentlich niemanden, ich komme einfach allein.", "Насправді нікого, я просто прийду сам.", "Nobody, actually, I'll just come alone."),
                        line("Acht passt perfekt, bis dann.", "Восьма — ідеально, до зустрічі.", "Eight is perfect, see you then."),
                    ),
                ),
                Turn(
                    line(
                        "Super! Und was trinkst du normalerweise, wenn du ausgehst?",
                        "Супер! А що ти зазвичай п'єш, коли кудись ідеш?",
                        "Great! And what do you usually drink when you go out?",
                    ),
                    tr(
                        "«Normalerweise» — зазвичай. Після нього дієслово стоїть другим: Normalerweise trinke ich Bier.",
                        "After «normalerweise» the verb comes second: Normalerweise trinke ich Bier.",
                    ),
                    listOf(
                        line("Normalerweise trinke ich ein Bier, nichts Besonderes.", "Зазвичай п'ю пиво, нічого особливого.", "I usually have a beer, nothing special."),
                        line("Nur Saft, ich fahre heute.", "Тільки сік, я сьогодні за кермом.", "Just juice, I'm driving today."),
                        line("Ehrlich gesagt kommt es auf die Laune an.", "Чесно кажучи, залежить від настрою.", "To be honest, it depends on the mood."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "sport", emoji = "⚽", title = tr("Футбол і зал", "Football & gym"),
            turns = listOf(
                Turn(
                    line(
                        "Hast du gestern das Spiel gesehen? Was für ein Spiel!",
                        "Ти вчора бачив матч? Оце гра!",
                        "Did you see the match yesterday? What a game!",
                    ),
                    tr(
                        "«Was für ein…!» — «Оце…!» Так само: Was für ein Tag!",
                        "«Was für ein…!» works for any strong reaction: Was für ein Tag!",
                    ),
                    listOf(
                        line("Ja, habe ich! Die zweite Halbzeit war krass.", "Так, бачив! Другий тайм був шалений.", "Yes, I did! The second half was wild."),
                        line("Nein, verpasst. Wer hat gewonnen?", "Ні, пропустив. Хто виграв?", "No, I missed it. Who won?"),
                        line("Ehrlich gesagt ist Fußball nicht so mein Ding.", "Чесно кажучи, футбол — не зовсім моє.", "To be honest, football isn't really my thing."),
                    ),
                ),
                Turn(
                    line(
                        "Und machst du selbst Sport, oder bist du eher Fan?",
                        "А ти сам займаєшся спортом чи радше вболівальник?",
                        "And do you do any sport yourself, or are you more of a fan?",
                    ),
                    tr(
                        "«Eher» — радше. Bist du eher Fan? — Ти радше вболівальник?",
                        "«Eher» means rather: Bist du eher Fan?",
                    ),
                    listOf(
                        line("Ich gehe zweimal pro Woche ins Fitnessstudio.", "Я ходжу в зал двічі на тиждень.", "I go to the gym twice a week."),
                        line("Eigentlich bin ich eher Fan.", "Насправді я радше вболівальник.", "Actually, I'm more of a fan."),
                        line("Ich laufe im Park, wenn ich Zeit habe.", "Бігаю в парку, коли маю час.", "I run in the park when I have time."),
                    ),
                ),
                Turn(
                    line(
                        "Cool. Was motiviert dich, wenn du keine Lust hast?",
                        "Клас. Що тебе мотивує, коли не хочеться?",
                        "Cool. What motivates you when you don't feel like it?",
                    ),
                    tr(
                        "«Keine Lust haben» — «не мати бажання». Дуже часта фраза.",
                        "«Keine Lust haben» means not feeling like it. Very common.",
                    ),
                    listOf(
                        line("Musik, eigentlich. Gute Musik und los geht's.", "Музика, власне. Гарна музика — і вперед.", "Music, actually. Good music and off I go."),
                        line("Ehrlich gesagt nichts. Manchmal bleibe ich einfach zu Hause.", "Чесно кажучи, нічого. Іноді просто лишаюся вдома.", "Honestly, nothing. Sometimes I just stay at home."),
                        line("Mein Freund, wir trainieren zusammen.", "Мій друг, ми тренуємося разом.", "My friend, we train together."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "opinion", emoji = "🔥", title = tr("Своя думка", "Your opinion"),
            turns = listOf(
                Turn(
                    line(
                        "Kurze Frage: Lebt man besser in einer großen Stadt oder in einer kleinen?",
                        "Швидке питання: краще жити у великому місті чи в маленькому?",
                        "Quick question: is it better to live in a big city or a small one?",
                    ),
                    tr(
                        "Почни з «Ich finde…» або «Meiner Meinung nach…» — і в тебе є секунда подумати.",
                        "Start with «Ich finde…» or «Meiner Meinung nach…» to buy yourself a second.",
                    ),
                    listOf(
                        line("Ich finde, in einer großen Stadt, da ist mehr los.", "Як на мене, у великому, там більше всього відбувається.", "I think a big city, there's more going on."),
                        line("Meiner Meinung nach ist eine kleine Stadt ruhiger.", "На мою думку, маленьке місто спокійніше.", "In my opinion, a small town is calmer."),
                        line("Kommt darauf an, aber ich wohne lieber in der Stadt.", "Залежить, але мені більше подобається жити в місті.", "It depends, but I prefer living in the city."),
                    ),
                ),
                Turn(
                    line(
                        "Echt? Warum denkst du das?",
                        "Справді? Чому ти так думаєш?",
                        "Really? Why do you think so?",
                    ),
                    tr(
                        "Поясни через «weil…» — але пам'ятай: після «weil» дієслово йде в кінець.",
                        "Explain with «weil…», but remember: after «weil» the verb goes to the end.",
                    ),
                    listOf(
                        line("Weil es dort mehr Arbeit und mehr Leute gibt.", "Бо там більше роботи і більше людей.", "Because there's more work and more people there."),
                        line("Also, ich mag ruhige Orte.", "Ну, я люблю тихі місця.", "Well, I like quiet places."),
                        line("In der Stadt ist halt alles näher.", "У місті просто все ближче.", "In the city everything is just closer."),
                    ),
                ),
                Turn(
                    line(
                        "Stimmt. Und würdest du an deinem Wohnort etwas ändern?",
                        "Слушно. А ти б щось змінив там, де живеш?",
                        "Fair enough. And would you change anything about where you live?",
                    ),
                    tr(
                        "«Stimmt» — «правда, слушно». Так можна погодитися, не погоджуючись повністю.",
                        "«Stimmt» means «that's true». It lets you agree without agreeing completely.",
                    ),
                    listOf(
                        line("Mehr Parks, auf jeden Fall.", "Більше парків, однозначно.", "More parks, definitely."),
                        line("Ehrlich gesagt, günstigere Mieten.", "Чесно кажучи, дешевшу оренду.", "To be honest, cheaper rent."),
                        line("Eigentlich nichts. Mir gefällt es hier.", "Насправді нічого. Мені тут подобається.", "Nothing, actually. I like it here."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "food", emoji = "🥟", title = tr("Їжа й магазин", "Food & shopping"),
            turns = listOf(
                Turn(
                    line(
                        "Ich habe so einen Hunger! Was kochst du normalerweise, wenn es schnell gehen muss?",
                        "Я такий голодний! Що ти зазвичай готуєш, коли треба швидко?",
                        "I'm so hungry! What do you usually cook when it has to be quick?",
                    ),
                    tr(
                        "«Ich habe Hunger» — буквально «я маю голод». Так німці кажуть «я голодний».",
                        "«Ich habe Hunger» literally means «I have hunger». That's how Germans say they're hungry.",
                    ),
                    listOf(
                        line("Nudeln, das geht schnell und einfach.", "Макарони, це швидко й просто.", "Pasta, it's quick and easy."),
                        line("Ehrlich gesagt bestelle ich meistens etwas.", "Чесно кажучи, я зазвичай щось замовляю.", "To be honest, I usually order something."),
                        line("Eier und Brot, eigentlich.", "Власне, яйця й хліб.", "Eggs and bread, actually."),
                    ),
                ),
                Turn(
                    line(
                        "Gehst du jeden Tag einkaufen oder einmal pro Woche?",
                        "Ти ходиш у магазин щодня чи раз на тиждень?",
                        "Do you go shopping every day or once a week?",
                    ),
                    tr(
                        "«Einmal, zweimal pro Woche» — так кажуть про частоту.",
                        "«Einmal, zweimal pro Woche» is how you talk about frequency.",
                    ),
                    listOf(
                        line("Einmal pro Woche, im Supermarkt.", "Раз на тиждень, у супермаркеті.", "Once a week, at the supermarket."),
                        line("Fast jeden Tag, ich kaufe frisches Brot.", "Майже щодня, купую свіжий хліб.", "Almost every day, I buy fresh bread."),
                        line("Kommt darauf an, wenn der Kühlschrank leer ist.", "Залежить, коли холодильник порожній.", "It depends, when the fridge is empty."),
                    ),
                ),
                Turn(
                    line(
                        "Und gibt es etwas von zu Hause, das du hier vermisst?",
                        "А є щось із дому, за чим ти тут сумуєш?",
                        "And is there anything from home that you miss here?",
                    ),
                    tr(
                        "«Vermissen» — сумувати за: Ich vermisse meine Familie.",
                        "«Vermissen» means to miss: Ich vermisse meine Familie.",
                    ),
                    listOf(
                        line("Ja, ich vermisse richtigen Borschtsch.", "Так, мені бракує справжнього борщу.", "Yes, I miss proper borscht."),
                        line("Frisches Brot von zu Hause, das Brot hier ist anders.", "Свіжого домашнього хліба, тут хліб інший.", "Fresh bread from home, the bread here is different."),
                        line("Nicht wirklich, ich finde hier fast alles.", "Не дуже, тут я знаходжу майже все.", "Not really, I can find almost everything here."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "travel", emoji = "🚋", title = tr("Транспорт і поїздки", "Getting around"),
            turns = listOf(
                Turn(
                    line(
                        "Wie kommst du zur Arbeit oder zur Uni? Mit dem Bus, mit dem Rad oder zu Fuß?",
                        "Як ти добираєшся на роботу чи навчання? Автобусом, велосипедом чи пішки?",
                        "How do you get to work or uni? By bus, by bike or on foot?",
                    ),
                    tr(
                        "«Mit dem Bus, mit dem Rad», але «zu Fuß». Маленька, але важлива різниця.",
                        "«Mit dem Bus, mit dem Rad», but «zu Fuß». A small but important difference.",
                    ),
                    listOf(
                        line("Mit dem Bus, das dauert ungefähr zwanzig Minuten.", "Автобусом, це займає хвилин двадцять.", "By bus, it takes about twenty minutes."),
                        line("Zu Fuß, ich wohne ganz in der Nähe.", "Пішки, я живу зовсім поруч.", "On foot, I live really close."),
                        line("Mit dem Rad, wenn das Wetter gut ist.", "Велосипедом, коли гарна погода.", "By bike when the weather is good."),
                    ),
                ),
                Turn(
                    line(
                        "Und sind die Busse meistens pünktlich, oder haben sie immer Verspätung?",
                        "А автобуси зазвичай вчасно чи завжди запізнюються?",
                        "And are the buses usually on time, or are they always late?",
                    ),
                    tr(
                        "«Pünktlich» — вчасно. «Verspätung haben» — запізнюватися (про транспорт).",
                        "«Pünktlich» means on time; «Verspätung haben» is used for late transport.",
                    ),
                    listOf(
                        line("Ehrlich gesagt meistens pünktlich.", "Чесно кажучи, зазвичай вчасно.", "To be honest, usually on time."),
                        line("Immer, wenn ich es eilig habe, haben sie Verspätung.", "Щоразу, коли я поспішаю, вони запізнюються.", "Whenever I'm in a hurry, they're late."),
                        line("Kommt auf den Verkehr an.", "Залежить від заторів.", "It depends on the traffic."),
                    ),
                ),
                Turn(
                    line(
                        "Wohin würdest du dieses Jahr reisen, wenn du Zeit hättest?",
                        "Куди б ти цього року поїхав, якби мав час?",
                        "Where would you travel this year if you had the time?",
                    ),
                    tr(
                        "«Wenn ich Zeit hätte, würde ich…» — «якби я мав час, я б…». Корисна умовна конструкція.",
                        "«Wenn ich Zeit hätte, würde ich…» is a useful conditional pattern.",
                    ),
                    listOf(
                        line("Ich würde ans Meer fahren, ich brauche wirklich eine Pause.", "Я б поїхав на море, мені дуже треба перерва.", "I'd go to the sea, I really need a break."),
                        line("Irgendwo in die Berge, ich wandere gern.", "Кудись у гори, я люблю ходити в походи.", "Somewhere in the mountains, I love hiking."),
                        line("Eigentlich nach Hause. Ich vermisse meine Familie.", "Насправді додому. Я сумую за родиною.", "Home, actually. I miss my family."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "home", emoji = "🏠", title = tr("Житло й сусіди", "Home & flatmates"),
            turns = listOf(
                Turn(
                    line(
                        "Wohnst du allein oder in einer WG?",
                        "Ти живеш сам чи у спільній квартирі?",
                        "Do you live alone or in a flatshare?",
                    ),
                    tr(
                        "«WG» (Wohngemeinschaft) — спільна квартира, дуже типово для студентів.",
                        "«WG» (Wohngemeinschaft) is a flatshare, very typical for students.",
                    ),
                    listOf(
                        line("Ich wohne mit zwei Freunden in einer WG.", "Я живу з двома друзями у спільній квартирі.", "I live in a flatshare with two friends."),
                        line("Ich wohne allein, es ist ruhig.", "Я живу сам, тут тихо.", "I live alone, it's quiet."),
                        line("Eigentlich bei meiner Familie.", "Насправді з родиною.", "With my family, actually."),
                    ),
                ),
                Turn(
                    line(
                        "Und wie verstehst du dich mit deinen Nachbarn?",
                        "А як ти ладнаєш із сусідами?",
                        "And how do you get on with your neighbours?",
                    ),
                    tr(
                        "«Sich verstehen mit…» — ладнати з кимось.",
                        "«Sich verstehen mit…» means to get on with someone.",
                    ),
                    listOf(
                        line("Ziemlich gut, sie sind echt nett.", "Досить добре, вони дуже милі.", "Pretty well, they're really nice."),
                        line("Ehrlich gesagt kenne ich sie kaum.", "Чесно кажучи, я їх майже не знаю.", "To be honest, I hardly know them."),
                        line("Gut, aber nachts sind sie ein bisschen laut.", "Добре, але вночі вони трохи гучні.", "Fine, but they're a bit loud at night."),
                    ),
                ),
                Turn(
                    line(
                        "Wer putzt bei euch? Gibt es einen Plan, oder ist es Chaos?",
                        "Хто у вас прибирає? Є план чи хаос?",
                        "Who does the cleaning at your place? Is there a plan, or is it chaos?",
                    ),
                    tr(
                        "«Putzplan» — графік прибирання, священна річ у кожній німецькій WG 😄",
                        "A «Putzplan» is a cleaning rota, sacred in every German flatshare 😄",
                    ),
                    listOf(
                        line("Wir haben einen Putzplan, aber keiner hält sich daran.", "У нас є графік прибирання, але ніхто його не дотримується.", "We have a cleaning rota, but nobody sticks to it."),
                        line("Eigentlich mache ich das meiste.", "Насправді більшість роблю я.", "Actually, I do most of it."),
                        line("Totales Chaos, ehrlich gesagt 😄", "Чесно кажучи, повний хаос 😄", "Total chaos, to be honest 😄"),
                    ),
                ),
            ),
        ),
    )
}
