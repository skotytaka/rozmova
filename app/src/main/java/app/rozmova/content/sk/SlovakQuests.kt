package app.rozmova.content.sk

import app.rozmova.content.Quest
import app.rozmova.content.QuestStep
import app.rozmova.content.line
import app.rozmova.core.tr

object SlovakQuests {

    private val fillers = listOf("inak", "proste", "vlastne", "čiže", "teda", "nevadí", "akože")

    val all: List<Quest> = listOf(
        Quest(
            id = "coffee-late", emoji = "☕", xp = 60,
            title = tr("Ранкова кава і дрібний факап", "Morning coffee, small mishap"),
            objective = tr(
                "Виправдайся за запізнення без паніки й використай хоча б одну зв'язку (inak, proste, vlastne, čiže).",
                "Explain being late without panicking and use at least one linking word (inak, proste, vlastne, čiže).",
            ),
            badge = tr("Майстер без паніки", "Calm under pressure"),
            goalWords = fillers,
            steps = listOf(
                QuestStep(
                    line("Čau! Už som tu desať minút, myslel som, že si zaspal 😄 Čo sa stalo?", "Привіт! Я тут уже десять хвилин, думав, ти проспав 😄 Що сталося?", "Hey! I've been here ten minutes, I thought you overslept 😄 What happened?"),
                    listOf(
                        line("Prepáč, proste mi ušiel autobus, čiže som musel čakať na ďalší.", "Вибач, просто пішов мій автобус, тож мусив чекати на наступний.", "Sorry, I just missed the bus, so I had to wait for the next one."),
                        line("Vlastne som vyrazil včas, len bola zápcha. Inak, už si si objednal?", "Насправді я вийшов вчасно, просто був затор. До речі, ти вже замовив?", "Actually I left on time, there was just a traffic jam. By the way, have you ordered yet?"),
                    ),
                ),
                QuestStep(
                    line("Nevadí, úplne v pohode! Dáš si espresso, alebo niečo väčšie?", "Нічого страшного, все ок! Візьмеш еспресо чи щось більше?", "No worries, totally fine! Will you have an espresso or something bigger?"),
                    listOf(
                        line("Dnes potrebujem niečo silné, čiže asi veľké cappuccino.", "Сьогодні мені треба щось міцне, тож, мабуть, велике капучино.", "I need something strong today, so probably a large cappuccino."),
                        line("Inak, stačí mi obyčajné espresso, dnes idem v úspornom režime.", "До речі, мені вистачить звичайного еспресо, сьогодні я в режимі економії.", "Actually a plain espresso is enough, I'm in power-saving mode today."),
                    ),
                ),
                QuestStep(
                    line("Tak čo, ako ti ide týždeň? Dúfam, že lepšie ako dnešné ráno 😄", "Ну що, як у тебе минає тиждень? Сподіваюся, краще, ніж сьогоднішній ранок 😄", "So, how's your week going? Better than this morning, I hope 😄"),
                    listOf(
                        line("Inak celkom dobre, len mám veľa práce.", "Загалом цілком добре, просто маю багато роботи.", "Pretty good overall, I just have a lot of work."),
                        line("Proste chaos, ale zvládam to.", "Просто хаос, але я справляюся.", "Just chaos, but I'm managing."),
                    ),
                ),
            ),
            outro = line("Tak to je dobré. Nabudúce ti budík nastavím ja 😄", "Ну це добре. Наступного разу будильник тобі поставлю я 😄", "Good to hear. Next time I'll set your alarm for you 😄"),
        ),
        Quest(
            id = "evening-debate", emoji = "🧭", xp = 75,
            title = tr("Суперечка з другом про вечір", "Arguing about tonight's plans"),
            objective = tr(
                "Спокійно вислови власну думку і переведи тему через «inak» або «čiže».",
                "Calmly give your own view and change the subject with «inak» or «čiže».",
            ),
            badge = tr("Дипломат компанії", "Group diplomat"),
            goalWords = listOf("inak", "čiže", "vlastne", "názor", "teda"),
            steps = listOf(
                QuestStep(
                    line("Počúvaj, všetci chcú ísť dnes do klubu až do rána, ale mne sa fakt nechce. Čo ty na to?", "Слухай, усі хочуть сьогодні в клуб до ранку, а мені реально не хочеться. Що скажеш?", "Listen, everyone wants to go clubbing until morning tonight, but I really don't feel like it. What do you think?"),
                    listOf(
                        line("Mám vlastný názor — môžeme ísť len na hodinku a potom domov.", "Маю власну думку — можемо піти лише на годинку, а потім додому.", "I've got my own idea — we can go for just an hour and then head home."),
                        line("Akože chápem ich, ale som dnes unavený, čiže skôr nie.", "Ну типу я їх розумію, але я сьогодні втомлений, тож скоріше ні.", "I kind of get them, but I'm tired today, so probably not."),
                    ),
                ),
                QuestStep(
                    line("Hej, to znie rozumne. Tak ako im to povieme, aby sa neurazili?", "Так, звучить розумно. То як їм це скажемо, щоб не образилися?", "Yeah, that sounds reasonable. So how do we tell them without offending them?"),
                    listOf(
                        line("Povieme im narovinu, že dnes nevládzeme, inak nabudúce ideme určite.", "Скажемо їм прямо, що сьогодні не маємо сил, а взагалі наступного разу підемо точно.", "We'll tell them straight that we're beat today, but next time we're definitely in."),
                        line("Teda povieme, že sa pridáme len na začiatok, a uvidíme.", "Значить, скажемо, що приєднаємося лише на початку, а там побачимо.", "So we'll say we'll join just for the start and see."),
                    ),
                ),
                QuestStep(
                    line("Dobre. A čo budeme robiť namiesto toho? Film u mňa?", "Добре. А що робитимемо натомість? Фільм у мене?", "Okay. So what do we do instead? A film at mine?"),
                    listOf(
                        line("Teda film, ale vyberám ja 😄", "Тоді фільм, але обираю я 😄", "A film then, but I'm choosing 😄"),
                        line("Vlastne by som radšej išiel spať skôr.", "Насправді я б краще ліг спати раніше.", "Actually I'd rather go to bed early."),
                    ),
                ),
            ),
            outro = line("Dohodnuté. Napíšem im a uvidíme sa o ôsmej.", "Домовились. Напишу їм, побачимося о восьмій.", "Agreed. I'll message them and see you at eight."),
        ),
        Quest(
            id = "idea-pitch", emoji = "💡", xp = 85,
            title = tr("Захист ідеї перед викладачем", "Pitching your idea to a teacher"),
            objective = tr(
                "Перекажи думку чіткою простою словацькою, на «vy», без зайвої паніки.",
                "Put your thoughts into clear, simple Slovak, using the formal «vy», without panic.",
            ),
            badge = tr("Ясна думка", "Clear thinker"),
            goalWords = listOf("čiže", "vlastne", "teda", "podľa"),
            steps = listOf(
                QuestStep(
                    line("Dobrý deň, skúste mi v krátkosti povedať, prečo ste si vybrali práve túto tému projektu.", "Добрий день, спробуйте коротко пояснити, чому ви обрали саме цю тему проєкту.", "Good afternoon, try to tell me briefly why you chose this particular project topic."),
                    listOf(
                        line("Vlastne ma to zaujíma v praxi, čiže chcem ukázať reálne príklady.", "Насправді мене це цікавить на практиці, тож хочу показати реальні приклади.", "I'm actually interested in it in practice, so I want to show real examples."),
                        line("Podľa môjho názoru je táto téma aktuálna a dá sa dobre spracovať.", "На мою думку, ця тема актуальна і її можна добре опрацювати.", "In my opinion this topic is current and can be worked through well."),
                    ),
                ),
                QuestStep(
                    line("Výborne. A stihnete to odovzdať do budúceho týždňa?", "Чудово. А встигнете здати до наступного тижня?", "Excellent. And can you hand it in by next week?"),
                    listOf(
                        line("Áno, základ už mám hotový, teda potrebujem len doladiť detaily.", "Так, основа вже готова, тож мені треба лише допрацювати деталі.", "Yes, the basics are done, so I just need to polish the details."),
                        line("Čiže ak začnem dnes večer, do termínu to určite stihnem.", "Тобто якщо почну сьогодні ввечері, до терміну точно встигну.", "So if I start tonight, I'll definitely make the deadline."),
                    ),
                ),
                QuestStep(
                    line("A s akými problémami počítate?", "А на які проблеми ви розраховуєте?", "And what problems do you expect?"),
                    listOf(
                        line("Najväčší problém bude čas, čiže si to rozdelím na menšie časti.", "Найбільшою проблемою буде час, тож розділю роботу на менші частини.", "The biggest problem will be time, so I'll split it into smaller parts."),
                        line("Podľa mňa budú chýbať dáta, ale mám plán B.", "На мою думку, бракуватиме даних, але маю план Б.", "I think data will be missing, but I have a plan B."),
                    ),
                ),
            ),
            outro = line("Výborne, vidím, že ste o tom premýšľali. Teším sa na výsledok.", "Чудово, бачу, що ви над цим думали. Чекаю на результат.", "Excellent, I can see you've thought about it. I look forward to the result."),
        ),
        Quest(
            id = "awkward-pause", emoji = "🌊", xp = 70,
            title = tr("Незручна пауза в компанії", "Awkward pause with friends"),
            objective = tr(
                "Викрутися, коли забув слово: опиши його і скористайся «proste» або «vlastne».",
                "Get out of it when a word slips your mind: describe it and use «proste» or «vlastne».",
            ),
            badge = tr("Король містків", "Bridge builder"),
            goalWords = listOf("proste", "vlastne", "inak", "akože"),
            steps = listOf(
                QuestStep(
                    line("A ten film, čo si spomínal… ako sa volal ten hlavný hrdina, alebo o čom to bolo?", "А той фільм, що ти згадував… як звали головного героя чи про що він був?", "And that film you mentioned… what was the main character called, or what was it about?"),
                    listOf(
                        line("Teraz mi vypadlo to slovo, ale proste je to o chalanovi, čo zmení prácu.", "Зараз вилетіло слово, але, коротше, це про хлопця, який міняє роботу.", "The word's slipped my mind, but basically it's about a guy who changes jobs."),
                        line("Vlastne si nespomeniem na meno, ale dej bol fakt napínavý.", "Насправді не згадаю ім'я, але сюжет був реально напружений.", "I actually can't remember the name, but the plot was really gripping."),
                    ),
                ),
                QuestStep(
                    line("Aha, už viem, ktorý myslíš! Ten bol super. Pozeráš teraz ešte niečo podobné?", "Ага, вже знаю, який ти маєш на увазі! Він був супер. Дивишся зараз ще щось подібне?", "Ah, I know which one you mean! That was great. Are you watching anything similar now?"),
                    listOf(
                        line("Inak, teraz skôr počúvam hudbu, lebo večer nemám energiu na filmy.", "До речі, зараз більше слухаю музику, бо ввечері немає сил на фільми.", "Actually I listen to music more now, I don't have the energy for films in the evening."),
                        line("Proste občas si niečo pustím pred spaním, ale nič konkrétne.", "Просто іноді вмикаю щось перед сном, але нічого конкретного.", "I just sometimes put something on before bed, nothing specific."),
                    ),
                ),
                QuestStep(
                    line("Tak mi niečo odporuč, na čo sa pozrieť cez víkend.", "Тоді порадь мені щось подивитися на вихідних.", "Then recommend me something to watch at the weekend."),
                    listOf(
                        line("Inak, pozri si nejaký slovenský seriál, ja sa pri tom učím.", "До речі, подивися якийсь словацький серіал, я на них вчуся.", "Actually, watch a Slovak series, I learn from them."),
                        line("Proste si daj niečo krátke, aby si nezaspal 😄", "Просто увімкни щось коротке, щоб не заснути 😄", "Just put on something short so you don't fall asleep 😄"),
                    ),
                ),
            ),
            outro = line("Dobrý tip, vyskúšam. Vďaka!", "Гарна порада, спробую. Дякую!", "Good tip, I'll try it. Thanks!"),
        ),
        Quest(
            id = "bakery", emoji = "🥐", xp = 60,
            title = tr("У пекарні без ступору", "At the bakery without freezing"),
            objective = tr(
                "Замов увічливо, на «vy», і скажи «prosím» хоча б раз.",
                "Order politely using «vy» and say «prosím» at least once.",
            ),
            badge = tr("Свій у пекарні", "Bakery regular"),
            goalWords = listOf("prosím", "ďakujem", "nech sa páči"),
            steps = listOf(
                QuestStep(
                    line("Dobrý deň, čo si želáte?", "Добрий день, що бажаєте?", "Good morning, what would you like?"),
                    listOf(
                        line("Dobrý deň, prosím si dva rožky a jeden chlieb.", "Добрий день, два рогалики й один хліб, будь ласка.", "Hello, two rolls and a loaf of bread, please."),
                        line("Dobrý deň, vlastne neviem… Čo je dnes čerstvé?", "Добрий день, власне не знаю… Що сьогодні свіже?", "Hello, I'm not sure actually… What's fresh today?"),
                    ),
                ),
                QuestStep(
                    line("Chlieb krájaný, alebo celý? A ešte niečo?", "Хліб нарізаний чи цілий? І ще щось?", "Sliced or whole bread? Anything else?"),
                    listOf(
                        line("Krájaný, prosím. A ešte jeden makový koláč.", "Нарізаний, будь ласка. І ще один маковий пиріг.", "Sliced, please. And one poppy-seed cake."),
                        line("Celý stačí, ďakujem, to je všetko.", "Цілий підійде, дякую, це все.", "Whole is fine, thanks, that's all."),
                    ),
                ),
                QuestStep(
                    line("Bude to štyri eurá dvadsať. Platíte kartou, alebo v hotovosti?", "З вас чотири євро двадцять. Платите карткою чи готівкою?", "That'll be four euros twenty. Card or cash?"),
                    listOf(
                        line("Kartou, prosím.", "Карткою, будь ласка.", "By card, please."),
                        line("V hotovosti, nech sa páči.", "Готівкою, ось, будь ласка.", "Cash, here you are."),
                    ),
                ),
            ),
            outro = line("Ďakujem, prajem pekný deň!", "Дякую, гарного дня!", "Thank you, have a nice day!"),
        ),
        Quest(
            id = "directions", emoji = "🗺️", xp = 65,
            title = tr("Загубився в місті", "Lost in town"),
            objective = tr(
                "Запитай дорогу, перепитай, якщо не зрозумів, і подякуй.",
                "Ask for directions, ask again if you didn't catch it, and say thanks.",
            ),
            badge = tr("Навігатор", "Navigator"),
            goalWords = listOf("prosím", "prepáčte", "čiže", "ďakujem"),
            steps = listOf(
                QuestStep(
                    line("Vyzeráte stratene. Môžem vám nejako pomôcť?", "Ви виглядаєте розгублено. Можу вам якось допомогти?", "You look lost. Can I help you somehow?"),
                    listOf(
                        line("Áno, prosím, hľadám hlavnú stanicu.", "Так, будь ласка, шукаю головний вокзал.", "Yes, please, I'm looking for the main station."),
                        line("Vlastne áno. Ako sa dostanem na Hlavné námestie?", "Власне, так. Як мені дістатися до Головної площі?", "Actually yes. How do I get to the Main Square?"),
                    ),
                ),
                QuestStep(
                    line("Choďte rovno a pri semafore doľava. Potom je to asi päť minút pešo.", "Ідіть прямо, а біля світлофора — ліворуч. Далі десь п'ять хвилин пішки.", "Go straight and turn left at the lights. Then it's about five minutes on foot."),
                    listOf(
                        line("Čiže rovno a potom doľava, rozumiem.", "Тобто прямо, а потім ліворуч, зрозуміло.", "So straight and then left, got it."),
                        line("Prepáčte, môžete to zopakovať pomalšie?", "Перепрошую, можете повторити повільніше?", "Sorry, could you repeat that more slowly?"),
                    ),
                ),
                QuestStep(
                    line("Jasné. Ak sa stratíte, spýtajte sa ešte niekoho pri obchodnom centre.", "Звісно. Якщо загубитеся, спитайте ще когось біля торгового центру.", "Sure. If you get lost, ask someone else near the shopping centre."),
                    listOf(
                        line("Ďakujem pekne, veľmi ste mi pomohli.", "Щиро дякую, ви мені дуже допомогли.", "Thank you so much, you've really helped."),
                        line("Super, ďakujem a pekný deň!", "Супер, дякую, і гарного дня!", "Great, thanks, and have a nice day!"),
                    ),
                ),
            ),
            outro = line("Niet za čo. Šťastnú cestu!", "Нема за що. Щасливої дороги!", "You're welcome. Safe travels!"),
        ),
        Quest(
            id = "restaurant", emoji = "🍽️", xp = 70,
            title = tr("Обід і рахунок на компанію", "Lunch and splitting the bill"),
            objective = tr(
                "Замов страву й напій та домовся, як платите — разом чи окремо.",
                "Order food and a drink and agree how you'll pay — together or separately.",
            ),
            badge = tr("Гурман", "Foodie"),
            goalWords = listOf("prosím", "teda", "dám si", "zvlášť", "spolu"),
            steps = listOf(
                QuestStep(
                    line("Dobrý deň, máte už vybrané?", "Добрий день, ви вже обрали?", "Hello, have you decided?"),
                    listOf(
                        line("Áno, ja si dám denné menu a veľkú vodu.", "Так, я візьму денне меню і велику воду.", "Yes, I'll have the daily menu and a large water."),
                        line("Ešte chvíľku, prosím, vlastne nevieme, čo je tu dobré.", "Ще хвилинку, будь ласка, ми, власне, не знаємо, що тут смачне.", "One more moment, please, we don't really know what's good here."),
                    ),
                ),
                QuestStep(
                    line("Odporúčam vyprážaný syr alebo gulášovú polievku. A na pitie?", "Раджу смажений сир або гуляшевий суп. А з напоїв?", "I recommend the fried cheese or the goulash soup. And to drink?"),
                    listOf(
                        line("Tak teda vyprážaný syr a jednu kofolu.", "Тоді смажений сир і одну кофолу.", "The fried cheese then, and a Kofola."),
                        line("Gulášovú polievku, prosím, a čaj.", "Гуляшевий суп, будь ласка, і чай.", "The goulash soup, please, and a tea."),
                    ),
                ),
                QuestStep(
                    line("Platíte spolu, alebo zvlášť?", "Платите разом чи окремо?", "Paying together or separately?"),
                    listOf(
                        line("Zvlášť, prosím, každý za seba.", "Окремо, будь ласка, кожен за себе.", "Separately, please, each for themselves."),
                        line("Spolu, dnes pozývam ja.", "Разом, сьогодні пригощаю я.", "Together, it's on me today."),
                    ),
                ),
            ),
            outro = line("Výborne, hneď to prinesiem. Dobrú chuť!", "Чудово, зараз принесу. Смачного!", "Great, I'll bring it right away. Enjoy!"),
        ),
        Quest(
            id = "reschedule", emoji = "📅", xp = 65,
            title = tr("Перенести зустріч", "Moving plans"),
            objective = tr(
                "Чемно перенеси зустріч і запропонуй новий час.",
                "Politely move a meetup and suggest a new time.",
            ),
            badge = tr("Майстер планів", "Plan fixer"),
            goalWords = listOf("prepáč", "nevadí", "vlastne", "teda", "čo tak"),
            steps = listOf(
                QuestStep(
                    line("Ahoj, tak platí zajtra o šiestej kino?", "Привіт, то завтра о шостій кіно в силі?", "Hi, so are we still on for the cinema tomorrow at six?"),
                    listOf(
                        line("Prepáč, zajtra to nestihnem. Môžeme to posunúť?", "Вибач, завтра не встигну. Можемо перенести?", "Sorry, I won't make it tomorrow. Can we move it?"),
                        line("Vlastne mi do toho niečo vbehlo. Nevadí, ak to presunieme?", "Насправді в мене дещо з'явилося. Нічого, якщо перенесемо?", "Actually something came up. Is it okay if we move it?"),
                    ),
                ),
                QuestStep(
                    line("Nevadí. A kedy by ti to vyhovovalo?", "Нічого страшного. А коли тобі було б зручно?", "No problem. When would suit you?"),
                    listOf(
                        line("Čo tak v sobotu poobede?", "Як щодо суботи після обіду?", "How about Saturday afternoon?"),
                        line("Najlepšie v piatok večer, ak môžeš.", "Найкраще в п'ятницю ввечері, якщо можеш.", "Friday evening would be best, if you can."),
                    ),
                ),
                QuestStep(
                    line("Dobre, to mi sedí. Mám kúpiť lístky znova?", "Добре, мені підходить. Купити квитки знову?", "Okay, that works for me. Shall I buy tickets again?"),
                    listOf(
                        line("Netreba, tentoraz ich kúpim ja.", "Не треба, цього разу куплю я.", "No need, I'll buy them this time."),
                        line("Hej, prosím, a ja ti potom pošlem peniaze.", "Так, будь ласка, а я тобі потім перекажу гроші.", "Yes please, and I'll send you the money afterwards."),
                    ),
                ),
            ),
            outro = line("Super, tak sme dohodnutí. Teším sa!", "Супер, тоді домовились. Чекаю!", "Great, it's settled then. Looking forward to it!"),
        ),
        Quest(
            id = "shift-swap", emoji = "🧾", xp = 80,
            title = tr("Вихідний на роботі", "Asking for a day off"),
            objective = tr(
                "Поясни причину, скажи, хто тебе замінить, і домовся про компроміс.",
                "Explain why, say who will cover for you and agree on a compromise.",
            ),
            badge = tr("Переговорник", "Negotiator"),
            goalWords = listOf("čiže", "vlastne", "teda", "jasné"),
            steps = listOf(
                QuestStep(
                    line("Ahoj, videla som, že chceš v piatok voľno. O čo ide?", "Привіт, я бачила, що ти хочеш вихідний у п'ятницю. У чому справа?", "Hi, I saw you want Friday off. What's it about?"),
                    listOf(
                        line("Mám v piatok skúšku, čiže by som potreboval voľno.", "У п'ятницю в мене іспит, тож мені потрібен вихідний.", "I have an exam on Friday, so I'd need the day off."),
                        line("Vlastne ku mne prídu rodičia a chcel by som byť s nimi.", "Власне до мене приїдуть батьки, і я хотів би побути з ними.", "Actually my parents are visiting and I'd like to be with them."),
                    ),
                ),
                QuestStep(
                    line("Rozumiem. Našiel si niekoho, kto ťa zastúpi?", "Розумію. Ти знайшов когось, хто тебе замінить?", "I see. Have you found someone to cover for you?"),
                    listOf(
                        line("Áno, Peter povedal, že to zoberie.", "Так, Петер сказав, що візьме.", "Yes, Peter said he'd take it."),
                        line("Ešte nie, ale ešte dnes sa opýtam kolegov.", "Ще ні, але сьогодні ж спитаю колег.", "Not yet, but I'll ask my colleagues today."),
                    ),
                ),
                QuestStep(
                    line("Dobre. A môžeš potom prísť v nedeľu ráno?", "Добре. А зможеш тоді прийти в неділю зранку?", "Okay. And can you come in on Sunday morning then?"),
                    listOf(
                        line("Jasné, v nedeľu môžem, žiadny problém.", "Звісно, в неділю можу, без проблем.", "Sure, I can do Sunday, no problem."),
                        line("V nedeľu ráno nie, ale poobede áno.", "У неділю зранку ні, а після обіду — так.", "Not Sunday morning, but the afternoon works."),
                    ),
                ),
            ),
            outro = line("Dobre, zapíšem si to. Vďaka, že si sa ozval včas.", "Добре, запишу. Дякую, що сказав вчасно.", "Okay, I'll note it. Thanks for letting me know in time."),
        ),
        Quest(
            id = "neighbour", emoji = "🚪", xp = 60,
            title = tr("Сусідка на сходах", "Neighbour on the stairs"),
            objective = tr(
                "Познайомся на «vy», розкажи, звідки ти, і подякуй за пропозицію допомоги.",
                "Introduce yourself formally, say where you're from and thank them for offering help.",
            ),
            badge = tr("Добрий сусід", "Good neighbour"),
            goalWords = listOf("teší ma", "ďakujem", "inak", "vďaka"),
            steps = listOf(
                QuestStep(
                    line("Dobrý deň! Vy ste tu nový, však? Bývate na treťom poschodí?", "Добрий день! Ви тут новенький, так? Живете на третьому поверсі?", "Hello! You're new here, aren't you? Do you live on the third floor?"),
                    listOf(
                        line("Dobrý deň, áno, presťahoval som sa minulý týždeň.", "Добрий день, так, я переїхав минулого тижня.", "Hello, yes, I moved in last week."),
                        line("Áno, bývam tam so spolubývajúcim. Teší ma.", "Так, живу там із сусідом. Приємно познайомитися.", "Yes, I live there with a flatmate. Nice to meet you."),
                    ),
                ),
                QuestStep(
                    line("Aj mňa teší. A odkiaľ ste, ak sa môžem opýtať?", "Мені теж приємно. А звідки ви, якщо можна спитати?", "Nice to meet you too. Where are you from, if I may ask?"),
                    listOf(
                        line("Som z Ukrajiny, zo Lvova.", "Я з України, зі Львова.", "I'm from Ukraine, from Lviv."),
                        line("Z Ukrajiny. Inak, po slovensky sa ešte len učím.", "З України. До речі, словацьку я ще тільки вчу.", "From Ukraine. By the way, I'm still learning Slovak."),
                    ),
                ),
                QuestStep(
                    line("Hovoríte veľmi pekne! Keby ste niečo potrebovali, pokojne zazvoňte.", "Ви дуже гарно говорите! Якщо вам щось знадобиться, сміливо дзвоніть.", "You speak very well! If you need anything, feel free to ring my bell."),
                    listOf(
                        line("Ďakujem, to je od vás veľmi milé.", "Дякую, це дуже мило з вашого боку.", "Thank you, that's very kind of you."),
                        line("Vďaka, a vy tiež, keby niečo.", "Дякую, і ви теж, якщо що.", "Thanks, and the same to you, if anything comes up."),
                    ),
                ),
            ),
            outro = line("Tak dovidenia a vitajte v dome!", "Тож до побачення і ласкаво просимо до нашого будинку!", "Goodbye then, and welcome to the building!"),
        ),
    )

    fun byId(id: String): Quest? = all.firstOrNull { it.id == id }
}
