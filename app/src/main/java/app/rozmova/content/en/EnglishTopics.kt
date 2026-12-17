package app.rozmova.content.en

import app.rozmova.content.Line
import app.rozmova.content.Topic
import app.rozmova.content.Turn
import app.rozmova.core.tr

/** An English line with its Ukrainian translation; English learners see the original. */
internal fun en(text: String, uk: String) = Line(text, tr(uk, text))

object EnglishTopics {

    val all: List<Topic> = listOf(
        Topic(
            id = "daily", emoji = "☕", title = tr("Будні й кава", "Everyday & coffee"),
            turns = listOf(
                Turn(
                    en("Hey! How's your day going? You look like you've either got loads of energy or need a second coffee 😄", "Привіт! Як минає день? Виглядаєш так, ніби в тебе або купа енергії, або тобі треба друга кава 😄"),
                    tr(
                        "«How's … going?» — найпростіший спосіб спитати про справи. Відповідь не мусить бути довгою.",
                        "«How's … going?» is the easiest way to ask how things are. The answer can be short.",
                    ),
                    listOf(
                        en("Pretty good, I'm just a bit tired.", "Досить добре, просто трохи втомлений."),
                        en("Actually, I'm having a nice day, I've just got a lot on.", "Насправді в мене гарний день, просто багато справ."),
                        en("To be honest, I'd really love that coffee.", "Чесно кажучи, я б із задоволенням випив ту каву."),
                    ),
                ),
                Turn(
                    en("Fair enough. So what's next for you today? Any plans, or just taking it easy?", "Зрозуміло. А що в тебе сьогодні далі? Є плани чи просто відпочиваєш?"),
                    tr(
                        "Плани зручно описувати через «I'm going to…»: I'm going to do some shopping.",
                        "Describe plans with «I'm going to…»: I'm going to do some shopping.",
                    ),
                    listOf(
                        en("I'm going to work, and later I'll probably do some shopping.", "Іду на роботу, а потім, мабуть, скуплюся."),
                        en("Nothing big, actually, just resting.", "Насправді нічого особливого, просто відпочиваю."),
                        en("I've got a lot on, so we'll see what I manage.", "Справ багато, тож побачимо, що встигну."),
                    ),
                ),
                Turn(
                    en("I know the feeling. By the way, do you prefer coffee or tea when you need to recharge?", "Знайоме відчуття. До речі, ти більше любиш каву чи чай, коли треба зарядитися?"),
                    tr(
                        "«I'd rather…» = «я б краще…» — головна фраза, щоб говорити про вподобання.",
                        "«I'd rather…» is the key phrase for talking about what you prefer.",
                    ),
                    listOf(
                        en("Coffee, definitely. Tea is more for the evening.", "Кава, однозначно. Чай — це більше на вечір."),
                        en("I'd rather have tea, coffee makes me nervous.", "Я б краще чай, від кави я нервую."),
                        en("Basically anything, as long as it's hot.", "Взагалі будь-що, аби гаряче."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "study", emoji = "🎓", title = tr("Навчання й гроші", "Study & money"),
            turns = listOf(
                Turn(
                    en("So, how's uni going? Are you surviving, or is it already too much?", "Ну, як навчання? Виживаєш чи вже забагато?"),
                    tr(
                        "«Uni» — розмовне слово для університету. «Too much» — коли всього забагато.",
                        "«Uni» is the casual word for university. «Too much» is when it's all a bit much.",
                    ),
                    listOf(
                        en("I'm surviving, but there's a lot to read.", "Виживаю, але читати треба багато."),
                        en("Actually, it's fine, I just need more sleep.", "Насправді нормально, просто треба більше спати."),
                        en("Kind of too much, to be honest.", "Чесно кажучи, трохи забагато."),
                    ),
                ),
                Turn(
                    en("And do you have a part-time job, or does that not work with uni?", "А в тебе є підробіток, чи він не поєднується з навчанням?"),
                    tr(
                        "«Part-time job» — робота на неповний день, типовий підробіток студента.",
                        "«Part-time job» is the typical student side job.",
                    ),
                    listOf(
                        en("Yeah, I work in a café at the weekend.", "Так, я працюю в кафе на вихідних."),
                        en("Not yet, but I'm looking for something.", "Ще ні, але щось шукаю."),
                        en("I do, so I don't have much free time.", "Є, тож вільного часу небагато."),
                    ),
                ),
                Turn(
                    en("Fair enough. And rent? It's pretty expensive here, isn't it?", "Зрозуміло. А оренда? Тут вона досить дорога, так?"),
                    tr(
                        "«…, isn't it?» у кінці — як українське «…, так?» Запрошує погодитися.",
                        "«…, isn't it?» at the end invites the other person to agree.",
                    ),
                    listOf(
                        en("Yeah, half my pay goes on rent.", "Так, половина зарплати йде на оренду."),
                        en("We share a flat, so it's doable.", "Ми ділимо квартиру, тож можна жити."),
                        en("Kind of expensive, but what can you do.", "Ну типу дорого, але що поробиш."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "hangout", emoji = "🍻", title = tr("Тусовка", "Going out"),
            turns = listOf(
                Turn(
                    en("Are you up for something tonight? A few of us are going to the pub.", "Як ти щодо того, щоб кудись піти ввечері? Ми з кількома друзями йдемо в паб."),
                    tr(
                        "«Are you up for…?» — «чи хочеш, чи готовий ти…?» Дуже розмовно й дружньо.",
                        "«Are you up for…?» is a casual, friendly way to invite someone.",
                    ),
                    listOf(
                        en("Sure, why not! What time?", "Звісно, чому б ні! О котрій?"),
                        en("I'd love to, but I'm a bit tired today.", "Я б залюбки, але сьогодні трохи втомлений."),
                        en("Maybe, I'll let you know later.", "Можливо, я тобі пізніше скажу."),
                    ),
                ),
                Turn(
                    en("We're meeting at eight in the centre. Who else do you want to invite?", "Зустрічаємося о восьмій у центрі. Кого ще хочеш покликати?"),
                    tr(
                        "«We're meeting at eight» — теперішній тривалий час для домовленостей на майбутнє.",
                        "«We're meeting at eight»: the present continuous works for fixed plans.",
                    ),
                    listOf(
                        en("I'll ask my flatmate, she's always up for it.", "Я спитаю сусідку по квартирі, вона завжди за."),
                        en("Nobody else, actually, I'll just come by myself.", "Насправді нікого, я просто прийду сам."),
                        en("Eight is perfect, see you there.", "Восьма — ідеально, побачимося там."),
                    ),
                ),
                Turn(
                    en("Great! And what do you usually drink when you go out?", "Супер! А що ти зазвичай п'єш, коли кудись ідеш?"),
                    tr(
                        "«Usually» ставиться перед дієсловом: I usually have a beer.",
                        "«Usually» goes before the verb: I usually have a beer.",
                    ),
                    listOf(
                        en("I usually have a beer, nothing special.", "Зазвичай беру пиво, нічого особливого."),
                        en("Just juice, I'm driving.", "Просто сік, я за кермом."),
                        en("It depends on the mood, to be honest.", "Чесно кажучи, залежить від настрою."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "sport", emoji = "⚽", title = tr("Футбол і зал", "Football & gym"),
            turns = listOf(
                Turn(
                    en("Did you watch the match last night? What a game!", "Ти дивився матч учора ввечері? Оце гра!"),
                    tr(
                        "«What a game!» — «Оце гра!» Так само: What a day! What a mess!",
                        "«What a …!» works for any strong reaction: What a day! What a mess!",
                    ),
                    listOf(
                        en("Yeah, I watched it! The second half was amazing.", "Так, дивився! Другий тайм був неймовірний."),
                        en("No, I missed it. Who won?", "Ні, я пропустив. Хто виграв?"),
                        en("To be honest, I'm not really into football.", "Чесно кажучи, я не дуже захоплююся футболом."),
                    ),
                ),
                Turn(
                    en("And do you do any sport yourself, or are you more of a fan?", "А ти сам займаєшся спортом чи більше вболівальник?"),
                    tr(
                        "«I'm more of a…» — зручна конструкція: I'm more of a fan / a morning person.",
                        "«I'm more of a…» is handy: I'm more of a fan / a morning person.",
                    ),
                    listOf(
                        en("I go to the gym twice a week.", "Я ходжу в зал двічі на тиждень."),
                        en("I'm more of a fan, actually.", "Насправді я більше вболівальник."),
                        en("I run in the park when I have time.", "Бігаю в парку, коли маю час."),
                    ),
                ),
                Turn(
                    en("Nice. What keeps you motivated when you don't feel like it?", "Клас. Що тебе мотивує, коли не хочеться?"),
                    tr(
                        "«I don't feel like it» — «мені не хочеться». Дуже часта фраза.",
                        "«I don't feel like it» means you don't want to. A very common phrase.",
                    ),
                    listOf(
                        en("Music, basically. Good music and I'm ready.", "Музика, по суті. Гарна музика — і я готовий."),
                        en("Honestly, nothing. Sometimes I just stay at home.", "Чесно, нічого. Іноді просто лишаюся вдома."),
                        en("My friend, we train together.", "Мій друг, ми тренуємося разом."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "opinion", emoji = "🔥", title = tr("Своя думка", "Your opinion"),
            turns = listOf(
                Turn(
                    en("Quick question: is it better to live in a big city or a small town?", "Швидке питання: краще жити у великому місті чи в маленькому?"),
                    tr(
                        "Почни з «I think…» або «In my opinion…» — і в тебе є секунда подумати.",
                        "Start with «I think…» or «In my opinion…» to buy yourself a second.",
                    ),
                    listOf(
                        en("I think a big city, there's more to do.", "Думаю, велике місто, там більше можливостей."),
                        en("In my opinion, a small town is calmer.", "На мою думку, маленьке місто спокійніше."),
                        en("It depends, but I'd rather live in a city.", "Залежить, але я б краще жив у місті."),
                    ),
                ),
                Turn(
                    en("Really? Why do you think so?", "Справді? Чому ти так думаєш?"),
                    tr(
                        "Поясни через «because» або «the thing is…» — «справа в тому, що…».",
                        "Explain with «because» or «the thing is…».",
                    ),
                    listOf(
                        en("Because there's more work and more people.", "Бо там більше роботи і більше людей."),
                        en("The thing is, I like quiet places.", "Справа в тому, що я люблю тихі місця."),
                        en("I mean, everything is closer in a city.", "Тобто в місті все ближче."),
                    ),
                ),
                Turn(
                    en("Fair point. And would you change anything about the place where you live now?", "Слушно. А ти б щось змінив у місці, де живеш зараз?"),
                    tr(
                        "«Fair point» — «слушно». Так можна погодитися, не погоджуючись повністю.",
                        "«Fair point» lets you agree without agreeing completely.",
                    ),
                    listOf(
                        en("More parks, definitely.", "Більше парків, однозначно."),
                        en("Cheaper rent, to be honest.", "Дешевшу оренду, чесно кажучи."),
                        en("Nothing, actually. I like it here.", "Насправді нічого. Мені тут подобається."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "food", emoji = "🥟", title = tr("Їжа й магазин", "Food & shopping"),
            turns = listOf(
                Turn(
                    en("I'm starving! What do you usually cook when you're in a hurry?", "Я страшенно голодний! Що ти зазвичай готуєш, коли поспішаєш?"),
                    tr(
                        "«I'm starving» — розмовне «я помираю з голоду».",
                        "«I'm starving» is the casual way to say you're very hungry.",
                    ),
                    listOf(
                        en("Pasta, it's quick and easy.", "Пасту, це швидко й просто."),
                        en("To be honest, I usually just order something.", "Чесно кажучи, я зазвичай просто щось замовляю."),
                        en("Eggs and toast, basically.", "По суті, яйця й тости."),
                    ),
                ),
                Turn(
                    en("Do you go shopping every day, or once a week?", "Ти ходиш у магазин щодня чи раз на тиждень?"),
                    tr(
                        "«Once a week, twice a week» — так кажуть про частоту.",
                        "«Once a week, twice a week» is how you talk about frequency.",
                    ),
                    listOf(
                        en("Once a week, at the supermarket.", "Раз на тиждень, у супермаркеті."),
                        en("Almost every day, I buy fresh bread.", "Майже щодня, купую свіжий хліб."),
                        en("It depends, when the fridge is empty.", "Залежить, коли холодильник порожній."),
                    ),
                ),
                Turn(
                    en("And is there anything from home that you really miss here?", "А є щось із дому, за чим ти тут дуже сумуєш?"),
                    tr(
                        "«I miss…» — «я сумую за…»: I miss my mum's cooking.",
                        "«I miss…» is how you say you long for something.",
                    ),
                    listOf(
                        en("Yeah, I miss proper borscht.", "Так, мені бракує справжнього борщу."),
                        en("Fresh bread, the bread here is different.", "Свіжого хліба, тут хліб інший."),
                        en("Not really, I can find most things here.", "Не дуже, більшість речей можна знайти тут."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "travel", emoji = "🚋", title = tr("Транспорт і поїздки", "Getting around"),
            turns = listOf(
                Turn(
                    en("How do you get to work or uni? Bus, bike, or on foot?", "Як ти добираєшся на роботу чи навчання? Автобусом, велосипедом чи пішки?"),
                    tr(
                        "«By bus, by bike», але «on foot». Маленька, але важлива різниця.",
                        "«By bus, by bike», but «on foot». A small but important difference.",
                    ),
                    listOf(
                        en("By bus, it takes about twenty minutes.", "Автобусом, це займає хвилин двадцять."),
                        en("On foot, I live really close.", "Пішки, я живу дуже близько."),
                        en("By bike when the weather is good.", "Велосипедом, коли гарна погода."),
                    ),
                ),
                Turn(
                    en("And are the buses usually on time, or are they always late?", "А автобуси зазвичай вчасно чи завжди запізнюються?"),
                    tr(
                        "«On time» — вчасно, «late» — із запізненням. «Always late» — вічно запізнюються.",
                        "«On time» vs «late». «Always late» means they never arrive on time.",
                    ),
                    listOf(
                        en("Usually on time, to be honest.", "Чесно кажучи, зазвичай вчасно."),
                        en("They're always late when I'm in a hurry.", "Вони завжди запізнюються, коли я поспішаю."),
                        en("It depends on the traffic.", "Залежить від заторів."),
                    ),
                ),
                Turn(
                    en("Where would you like to travel this year if you had the time?", "Куди б ти хотів поїхати цього року, якби мав час?"),
                    tr(
                        "«If I had the time, I'd…» — «якби я мав час, я б…». Корисна умовна конструкція.",
                        "«If I had the time, I'd…» is a useful conditional pattern.",
                    ),
                    listOf(
                        en("I'd go to the sea, I really need a break.", "Я б поїхав на море, мені дуже треба відпочити."),
                        en("Somewhere with mountains, I love walking.", "Кудись у гори, я люблю ходити пішки."),
                        en("Home, actually. I miss my family.", "Насправді додому. Я сумую за родиною."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "home", emoji = "🏠", title = tr("Житло й сусіди", "Home & flatmates"),
            turns = listOf(
                Turn(
                    en("Do you live alone, or do you share a flat?", "Ти живеш сам чи ділиш квартиру?"),
                    tr(
                        "«Flatmate» — той, з ким ділиш квартиру. Американці кажуть «roommate».",
                        "A «flatmate» shares your flat; Americans say «roommate».",
                    ),
                    listOf(
                        en("I share a flat with two friends.", "Я ділю квартиру з двома друзями."),
                        en("I live alone, it's quiet.", "Я живу сам, тут тихо."),
                        en("With my family, actually.", "Насправді з родиною."),
                    ),
                ),
                Turn(
                    en("And how do you get on with your neighbours?", "А як ти ладнаєш із сусідами?"),
                    tr(
                        "«Get on with someone» — ладнати з кимось. Дуже британська фраза.",
                        "«Get on with someone» means to have a good relationship. Very British.",
                    ),
                    listOf(
                        en("Pretty well, they're really nice.", "Досить добре, вони дуже милі."),
                        en("I don't really know them, to be honest.", "Чесно кажучи, я їх майже не знаю."),
                        en("Fine, but they're a bit loud at night.", "Нормально, але вночі вони трохи гучні."),
                    ),
                ),
                Turn(
                    en("Who does the cleaning at yours? Is there a plan, or is it chaos?", "Хто у вас прибирає? Є план чи хаос?"),
                    tr(
                        "«At yours» — «у тебе вдома». Так само «at mine» — у мене.",
                        "«At yours» means at your place; «at mine» — at my place.",
                    ),
                    listOf(
                        en("We have a plan, but nobody follows it.", "У нас є план, але ніхто його не дотримується."),
                        en("I do most of it, basically.", "По суті, більшість роблю я."),
                        en("Total chaos, to be honest 😄", "Чесно кажучи, повний хаос 😄"),
                    ),
                ),
            ),
        ),
    )
}
