package app.rozmova.content.en

import app.rozmova.content.Quest
import app.rozmova.content.QuestStep
import app.rozmova.core.tr

object EnglishQuests {

    private val fillers = listOf("actually", "basically", "anyway", "by the way", "to be honest", "i mean")

    val all: List<Quest> = listOf(
        Quest(
            id = "coffee-late", emoji = "☕", xp = 60,
            title = tr("Ранкова кава і дрібний факап", "Morning coffee, small mishap"),
            objective = tr(
                "Виправдайся за запізнення без паніки й використай хоча б одну зв'язку (actually, basically, anyway).",
                "Explain being late without panicking and use at least one linking word (actually, basically, anyway).",
            ),
            badge = tr("Майстер без паніки", "Calm under pressure"),
            goalWords = fillers,
            steps = listOf(
                QuestStep(
                    en("Hey! I've been here ten minutes, I thought you'd overslept 😄 What happened?", "Привіт! Я тут уже десять хвилин, думав, ти проспав 😄 Що сталося?"),
                    listOf(
                        en("Sorry, I basically missed the bus, so I had to wait for the next one.", "Вибач, я просто пропустив автобус, тож мусив чекати на наступний."),
                        en("Actually, I left on time, there was just a lot of traffic. Anyway, have you ordered yet?", "Насправді я вийшов вчасно, просто були затори. Хай там як, ти вже замовив?"),
                    ),
                ),
                QuestStep(
                    en("No worries at all! Do you want an espresso, or something bigger?", "Нічого страшного! Хочеш еспресо чи щось більше?"),
                    listOf(
                        en("I need something strong today, so probably a large cappuccino.", "Сьогодні мені треба щось міцне, тож, мабуть, велике капучино."),
                        en("Actually, just a normal espresso, I'm saving energy today.", "Насправді просто звичайне еспресо, сьогодні я економлю енергію."),
                    ),
                ),
                QuestStep(
                    en("So, how's your week going? Better than this morning, I hope 😄", "Ну, як минає тиждень? Сподіваюся, краще, ніж сьогоднішній ранок 😄"),
                    listOf(
                        en("Pretty good overall, I've just got a lot of work.", "Загалом досить добре, просто багато роботи."),
                        en("Basically chaos, but I'm managing.", "По суті хаос, але я справляюся."),
                    ),
                ),
            ),
            outro = en("Good to hear. Next time I'll set your alarm for you 😄", "Радий чути. Наступного разу будильник тобі поставлю я 😄"),
        ),
        Quest(
            id = "evening-debate", emoji = "🧭", xp = 75,
            title = tr("Суперечка з другом про вечір", "Arguing about tonight's plans"),
            objective = tr(
                "Спокійно вислови власну думку і переведи тему через «anyway» або «by the way».",
                "Calmly give your own view and change the subject with «anyway» or «by the way».",
            ),
            badge = tr("Дипломат компанії", "Group diplomat"),
            goalWords = listOf("anyway", "by the way", "i think", "actually", "to be honest"),
            steps = listOf(
                QuestStep(
                    en("Let's go to that new club tonight, everyone's going!", "Ходімо сьогодні в той новий клуб, усі йдуть!"),
                    listOf(
                        en("To be honest, I'm not really in the mood for a club tonight.", "Чесно кажучи, я сьогодні не в настрої для клубу."),
                        en("I think a quiet pub would be better, actually.", "Думаю, насправді тихий паб був би кращим."),
                    ),
                ),
                QuestStep(
                    en("Come on, it'll be fun! Why not?", "Та годі, буде весело! Чому ні?"),
                    listOf(
                        en("I mean, it's loud and expensive, and I've got work tomorrow.", "Тобто там гучно й дорого, а завтра мені на роботу."),
                        en("I get it, but I'd rather just chat with you guys somewhere quiet.", "Розумію, але я б краще просто поговорив з вами десь у тихому місці."),
                    ),
                ),
                QuestStep(
                    en("Fine, fine. So what do you suggest?", "Добре, добре. То що пропонуєш?"),
                    listOf(
                        en("Let's go to the pub, and next week the club. Anyway, how was your day?", "Ходімо в паб, а наступного тижня в клуб. Хай там як, як пройшов твій день?"),
                        en("Pizza at mine? By the way, did you finish that project?", "Піца в мене? До речі, ти закінчив той проєкт?"),
                    ),
                ),
            ),
            outro = en("Deal. You always find a way to keep everyone happy 😄", "Домовились. Ти завжди знаходиш спосіб, щоб усі були задоволені 😄"),
        ),
        Quest(
            id = "idea-pitch", emoji = "💡", xp = 85,
            title = tr("Захист ідеї перед викладачем", "Pitching your idea to a teacher"),
            objective = tr(
                "Перекажи думку чіткою простою англійською, ввічливо, без зайвої паніки.",
                "Put your thoughts into clear, simple English, politely and without panic.",
            ),
            badge = tr("Ясна думка", "Clear thinker"),
            goalWords = listOf("i think", "basically", "the main idea", "for example"),
            steps = listOf(
                QuestStep(
                    en("So, what's your project about? Tell me in two or three sentences.", "Отже, про що ваш проєкт? Розкажіть двома-трьома реченнями."),
                    listOf(
                        en("Basically, it's an app that helps students find cheap flats.", "По суті, це застосунок, що допомагає студентам знаходити дешеве житло."),
                        en("The main idea is to help new students feel at home faster.", "Головна ідея — допомогти новим студентам швидше почуватися як вдома."),
                    ),
                ),
                QuestStep(
                    en("Interesting. And why do you think people need it?", "Цікаво. А чому ви думаєте, що людям це потрібно?"),
                    listOf(
                        en("I think finding a flat is the hardest part when you move.", "Думаю, знайти житло — найважче, коли переїжджаєш."),
                        en("For example, I spent two months looking for my room.", "Наприклад, я два місяці шукав свою кімнату."),
                    ),
                ),
                QuestStep(
                    en("Good. What's the next step?", "Добре. Який наступний крок?"),
                    listOf(
                        en("I'd like to ask twenty students what they really need.", "Я хотів би спитати двадцять студентів, що їм справді потрібно."),
                        en("Basically, I need to build a simple first version.", "По суті, мені треба зробити просту першу версію."),
                    ),
                ),
            ),
            outro = en("Clear and simple. I like it, keep going!", "Чітко й просто. Мені подобається, продовжуйте!"),
        ),
        Quest(
            id = "awkward-pause", emoji = "🌊", xp = 70,
            title = tr("Незручна пауза в компанії", "Awkward pause with friends"),
            objective = tr(
                "Викрутися, коли забув слово: опиши його і скористайся «basically» або «I mean».",
                "Get out of it when a word slips your mind: describe it and use «basically» or «I mean».",
            ),
            badge = tr("Король містків", "Bridge builder"),
            goalWords = listOf("basically", "i mean", "actually", "kind of", "you know"),
            steps = listOf(
                QuestStep(
                    en("Wait, what's the word for the thing you use to open a bottle?", "Стривай, як називається штука, якою відкривають пляшку?"),
                    listOf(
                        en("I mean, the small metal thing… you know what I mean!", "Ну, та маленька металева штука… ти зрозумів!"),
                        en("Basically, it's a bottle opener, I think.", "По суті, це відкривачка, здається."),
                    ),
                ),
                QuestStep(
                    en("Ha, right! And what were you saying before that?", "Ха, точно! А що ти казав до цього?"),
                    listOf(
                        en("Actually, I forgot. It's kind of on the tip of my tongue.", "Насправді забув. Воно наче крутиться на язиці."),
                        en("I was talking about my trip, you know, to the mountains.", "Я розповідав про свою поїздку, ну, в гори."),
                    ),
                ),
                QuestStep(
                    en("Oh yes, the mountains! How was it?", "О так, гори! Як було?"),
                    listOf(
                        en("Amazing, basically. Cold, but really beautiful.", "По суті, неймовірно. Холодно, але дуже гарно."),
                        en("Kind of tiring, but I'd go again.", "Трохи виснажливо, але я б поїхав знову."),
                    ),
                ),
            ),
            outro = en("Sounds great. See, you didn't need that word at all 😄", "Звучить чудово. Бачиш, те слово тобі зовсім не знадобилося 😄"),
        ),
        Quest(
            id = "bakery", emoji = "🥐", xp = 60,
            title = tr("У пекарні без ступору", "At the bakery without freezing"),
            objective = tr(
                "Замов увічливо і скажи «please» або «thank you» хоча б раз.",
                "Order politely and say «please» or «thank you» at least once.",
            ),
            badge = tr("Свій у пекарні", "Bakery regular"),
            goalWords = listOf("please", "thank you", "thanks", "could i"),
            steps = listOf(
                QuestStep(
                    en("Hi there, what can I get you?", "Вітаю, що вам подати?"),
                    listOf(
                        en("Could I have two croissants, please?", "Можна мені два круасани, будь ласка?"),
                        en("Hi, a loaf of bread and a coffee, please.", "Привіт, буханку хліба і каву, будь ласка."),
                    ),
                ),
                QuestStep(
                    en("Of course. Anything else?", "Звісно. Щось іще?"),
                    listOf(
                        en("No, that's all, thanks.", "Ні, це все, дякую."),
                        en("Actually, yes, one of those cakes, please.", "Насправді так, один із тих тортиків, будь ласка."),
                    ),
                ),
                QuestStep(
                    en("That's five pounds forty. Card or cash?", "П'ять фунтів сорок. Карткою чи готівкою?"),
                    listOf(
                        en("Card, please. Thank you!", "Карткою, будь ласка. Дякую!"),
                        en("Cash is fine. Here you go.", "Готівкою. Ось, тримайте."),
                    ),
                ),
            ),
            outro = en("Thanks, have a lovely day!", "Дякую, гарного дня!"),
        ),
        Quest(
            id = "directions", emoji = "🗺️", xp = 65,
            title = tr("Загубився в місті", "Lost in town"),
            objective = tr(
                "Запитай дорогу, перепитай, якщо не зрозумів, і подякуй.",
                "Ask for directions, ask again if you didn't catch it, and say thanks.",
            ),
            badge = tr("Навігатор", "Navigator"),
            goalWords = listOf("excuse me", "sorry", "could you", "thank you", "thanks"),
            steps = listOf(
                QuestStep(
                    en("You look a bit lost. Can I help?", "Ви виглядаєте трохи розгублено. Можу допомогти?"),
                    listOf(
                        en("Yes, please! Excuse me, where's the station?", "Так, будь ласка! Перепрошую, де вокзал?"),
                        en("Thanks, I'm looking for the city centre.", "Дякую, я шукаю центр міста."),
                    ),
                ),
                QuestStep(
                    en("Go straight on, then take the second left, and it's right opposite the bank.", "Ідіть прямо, потім другий поворот ліворуч, і це навпроти банку."),
                    listOf(
                        en("Sorry, could you say that again a bit slower?", "Вибачте, могли б ви повторити трохи повільніше?"),
                        en("So straight on and the second left, right?", "Отже, прямо і другий ліворуч, так?"),
                    ),
                ),
                QuestStep(
                    en("Exactly. It's about five minutes on foot.", "Саме так. Це хвилин п'ять пішки."),
                    listOf(
                        en("Thank you so much, that's really kind.", "Дуже дякую, це дуже мило."),
                        en("Great, thanks for your help!", "Супер, дякую за допомогу!"),
                    ),
                ),
            ),
            outro = en("No problem. Good luck!", "Немає за що. Удачі!"),
        ),
        Quest(
            id = "restaurant", emoji = "🍽️", xp = 70,
            title = tr("Обід і рахунок на компанію", "Lunch and splitting the bill"),
            objective = tr(
                "Замов страву й напій та домовся, як платите — разом чи окремо.",
                "Order food and a drink and agree how you'll pay — together or separately.",
            ),
            badge = tr("Гурман", "Foodie"),
            goalWords = listOf("please", "i'll have", "split", "together", "separately"),
            steps = listOf(
                QuestStep(
                    en("Are you ready to order?", "Ви готові замовити?"),
                    listOf(
                        en("Yes, I'll have the chicken soup, please.", "Так, мені курячий суп, будь ласка."),
                        en("Could I have the fish and chips, please?", "Можна мені рибу з картоплею фрі, будь ласка?"),
                    ),
                ),
                QuestStep(
                    en("And anything to drink?", "А щось випити?"),
                    listOf(
                        en("Just water, please.", "Просто воду, будь ласка."),
                        en("A lemonade for me, thanks.", "Мені лимонад, дякую."),
                    ),
                ),
                QuestStep(
                    en("Here's the bill. Are you paying together or separately?", "Ось рахунок. Платите разом чи окремо?"),
                    listOf(
                        en("Separately, please. Let's split it.", "Окремо, будь ласка. Розділимо."),
                        en("Together, I'll get this one.", "Разом, цього разу плачу я."),
                    ),
                ),
            ),
            outro = en("Perfect. Thanks, and enjoy the rest of your day!", "Чудово. Дякую, і гарного вам решти дня!"),
        ),
        Quest(
            id = "reschedule", emoji = "📅", xp = 65,
            title = tr("Перенести зустріч", "Moving plans"),
            objective = tr(
                "Чемно перенеси зустріч і запропонуй новий час.",
                "Politely move a meetup and suggest a new time.",
            ),
            badge = tr("Майстер планів", "Plan fixer"),
            goalWords = listOf("sorry", "actually", "how about", "would", "instead"),
            steps = listOf(
                QuestStep(
                    en("Hi! Are we still on for tonight?", "Привіт! Ми ще в силі на сьогодні ввечері?"),
                    listOf(
                        en("Sorry, I actually can't make it tonight.", "Вибач, насправді сьогодні не зможу."),
                        en("About that… something came up at work, sorry.", "Щодо цього… на роботі дещо виникло, вибач."),
                    ),
                ),
                QuestStep(
                    en("Oh no, that's a shame. Is everything okay?", "Ой, шкода. Усе гаразд?"),
                    listOf(
                        en("Yeah, everything's fine, I'm just really busy.", "Так, усе добре, просто я дуже зайнятий."),
                        en("Yes, don't worry, it's nothing serious.", "Так, не хвилюйся, нічого серйозного."),
                    ),
                ),
                QuestStep(
                    en("Okay. So when would work for you?", "Гаразд. То коли тобі зручно?"),
                    listOf(
                        en("How about Saturday afternoon instead?", "Як щодо суботи вдень замість цього?"),
                        en("Would tomorrow at seven work for you?", "Тобі підійде завтра о сьомій?"),
                    ),
                ),
            ),
            outro = en("Sounds good. See you then!", "Звучить добре. Тоді до зустрічі!"),
        ),
        Quest(
            id = "shift-swap", emoji = "🧾", xp = 80,
            title = tr("Вихідний на роботі", "Asking for a day off"),
            objective = tr(
                "Поясни причину, скажи, хто тебе замінить, і домовся про компроміс.",
                "Explain why, say who will cover for you and agree on a compromise.",
            ),
            badge = tr("Переговорник", "Negotiator"),
            goalWords = listOf("actually", "i mean", "basically", "could", "cover"),
            steps = listOf(
                QuestStep(
                    en("Hi, you wanted to talk to me?", "Привіт, ти хотів зі мною поговорити?"),
                    listOf(
                        en("Yes, I'd like to ask for Friday off, if that's possible.", "Так, я хотів би попросити вихідний у п'ятницю, якщо можна."),
                        en("Actually, yes. Could I take Friday off?", "Насправді так. Можна мені вихідний у п'ятницю?"),
                    ),
                ),
                QuestStep(
                    en("Friday is busy. What's the reason?", "П'ятниця завантажена. Яка причина?"),
                    listOf(
                        en("Basically, I have an important exam at uni.", "По суті, у мене важливий іспит в університеті."),
                        en("My family is visiting, and I haven't seen them for a year.", "Приїжджає моя родина, і я не бачив їх рік."),
                    ),
                ),
                QuestStep(
                    en("Hmm. Who could cover your shift?", "Хм. Хто міг би тебе замінити на зміні?"),
                    listOf(
                        en("I asked Tom, and he can cover for me.", "Я спитав Тома, і він може мене замінити."),
                        en("I mean, I could work on Sunday instead.", "Тобто я міг би натомість працювати в неділю."),
                    ),
                ),
            ),
            outro = en("Okay, that works. Good luck!", "Гаразд, так можна. Удачі!"),
        ),
        Quest(
            id = "neighbour", emoji = "🚪", xp = 60,
            title = tr("Сусідка на сходах", "Neighbour on the stairs"),
            objective = tr(
                "Познайомся, розкажи, звідки ти, і подякуй за пропозицію допомоги.",
                "Introduce yourself, say where you're from and thank them for offering help.",
            ),
            badge = tr("Добрий сусід", "Good neighbour"),
            goalWords = listOf("nice to meet you", "thank you", "thanks", "i'm from"),
            steps = listOf(
                QuestStep(
                    en("Hello! Are you the new neighbour on the second floor?", "Привіт! Ви новий сусід з другого поверху?"),
                    listOf(
                        en("Yes, that's me. Nice to meet you!", "Так, це я. Приємно познайомитися!"),
                        en("Hi, yes, I moved in last week.", "Привіт, так, я заїхав минулого тижня."),
                    ),
                ),
                QuestStep(
                    en("Welcome! Where are you from, if you don't mind me asking?", "Ласкаво просимо! Звідки ви, якщо можна спитати?"),
                    listOf(
                        en("I'm from Ukraine, from Lviv.", "Я з України, зі Львова."),
                        en("I'm from Ukraine. I'm here for work.", "Я з України. Я тут через роботу."),
                    ),
                ),
                QuestStep(
                    en("Lovely. If you ever need anything, just knock on my door.", "Чудово. Якщо щось знадобиться, просто постукайте до мене."),
                    listOf(
                        en("Thank you, that's really kind of you.", "Дякую, це дуже мило з вашого боку."),
                        en("Thanks, and the same to you!", "Дякую, і вам так само!"),
                    ),
                ),
            ),
            outro = en("See you around, and welcome to the building!", "Ще побачимося, і ласкаво просимо до будинку!"),
        ),
    )
}
