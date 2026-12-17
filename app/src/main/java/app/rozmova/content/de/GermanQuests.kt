package app.rozmova.content.de

import app.rozmova.content.Quest
import app.rozmova.content.QuestStep
import app.rozmova.content.line
import app.rozmova.core.tr

object GermanQuests {

    private val fillers = listOf("also", "eigentlich", "übrigens", "halt", "na ja", "egal")

    val all: List<Quest> = listOf(
        Quest(
            id = "coffee-late", emoji = "☕", xp = 60,
            title = tr("Ранкова кава і дрібний факап", "Morning coffee, small mishap"),
            objective = tr(
                "Виправдайся за запізнення без паніки й використай хоча б одну зв'язку (also, eigentlich, übrigens, halt).",
                "Explain being late without panicking and use at least one linking word (also, eigentlich, übrigens, halt).",
            ),
            badge = tr("Майстер без паніки", "Calm under pressure"),
            goalWords = fillers,
            steps = listOf(
                QuestStep(
                    line("Hey! Ich bin schon seit zehn Minuten hier, ich dachte, du hast verschlafen 😄 Was ist passiert?", "Привіт! Я тут уже десять хвилин, думав, ти проспав 😄 Що сталося?", "Hey! I've been here ten minutes, I thought you overslept 😄 What happened?"),
                    listOf(
                        line("Sorry, der Bus ist mir halt weggefahren, also musste ich auf den nächsten warten.", "Вибач, автобус просто поїхав без мене, тож довелося чекати наступного.", "Sorry, I just missed the bus, so I had to wait for the next one."),
                        line("Eigentlich bin ich pünktlich los, es gab nur einen Stau. Übrigens, hast du schon bestellt?", "Насправді я вийшов вчасно, просто був затор. До речі, ти вже замовив?", "Actually I left on time, there was just a traffic jam. By the way, have you ordered yet?"),
                    ),
                ),
                QuestStep(
                    line("Kein Problem, alles gut! Nimmst du einen Espresso oder etwas Größeres?", "Нічого страшного, усе добре! Візьмеш еспресо чи щось більше?", "No worries, all good! Will you have an espresso or something bigger?"),
                    listOf(
                        line("Heute brauche ich etwas Starkes, also wahrscheinlich einen großen Cappuccino.", "Сьогодні мені треба щось міцне, тож, мабуть, велике капучино.", "I need something strong today, so probably a large cappuccino."),
                        line("Eigentlich reicht mir ein normaler Espresso, heute bin ich im Sparmodus.", "Насправді мені вистачить звичайного еспресо, сьогодні я в режимі економії.", "Actually a plain espresso is enough, I'm in power-saving mode today."),
                    ),
                ),
                QuestStep(
                    line("Na, wie läuft deine Woche? Hoffentlich besser als heute Morgen 😄", "Ну, як минає тиждень? Сподіваюся, краще, ніж сьогоднішній ранок 😄", "So, how's your week going? Better than this morning, I hope 😄"),
                    listOf(
                        line("Eigentlich ganz gut, ich habe nur viel Arbeit.", "Загалом цілком добре, просто багато роботи.", "Pretty good overall, I just have a lot of work."),
                        line("Halt Chaos, aber ich schaffe das.", "Просто хаос, але я справляюся.", "Just chaos, but I'm managing."),
                    ),
                ),
            ),
            outro = line("Gut zu hören. Nächstes Mal stelle ich dir den Wecker 😄", "Радий чути. Наступного разу будильник тобі поставлю я 😄", "Good to hear. Next time I'll set your alarm for you 😄"),
        ),
        Quest(
            id = "evening-debate", emoji = "🧭", xp = 75,
            title = tr("Суперечка з другом про вечір", "Arguing about tonight's plans"),
            objective = tr(
                "Спокійно вислови власну думку і переведи тему через «übrigens» або «also».",
                "Calmly give your own view and change the subject with «übrigens» or «also».",
            ),
            badge = tr("Дипломат компанії", "Group diplomat"),
            goalWords = listOf("übrigens", "also", "ich finde", "eigentlich", "ehrlich gesagt"),
            steps = listOf(
                QuestStep(
                    line("Lass uns heute Abend in den neuen Club gehen, alle gehen hin!", "Ходімо сьогодні ввечері в новий клуб, усі йдуть!", "Let's go to the new club tonight, everyone's going!"),
                    listOf(
                        line("Ehrlich gesagt habe ich heute keine Lust auf Club.", "Чесно кажучи, сьогодні мені не хочеться в клуб.", "To be honest, I don't feel like a club tonight."),
                        line("Ich finde, eine ruhige Bar wäre eigentlich besser.", "Як на мене, тихий бар був би насправді кращим.", "I think a quiet bar would actually be better."),
                    ),
                ),
                QuestStep(
                    line("Ach komm, das wird lustig! Warum nicht?", "Та годі, буде весело! Чому ні?", "Oh come on, it'll be fun! Why not?"),
                    listOf(
                        line("Also, es ist laut und teuer, und ich muss morgen arbeiten.", "Ну, там гучно й дорого, а завтра мені на роботу.", "Well, it's loud and expensive, and I have to work tomorrow."),
                        line("Verstehe ich, aber ich würde lieber irgendwo in Ruhe mit euch quatschen.", "Розумію, але я б краще спокійно потеревенив з вами десь.", "I get it, but I'd rather just chat with you guys somewhere quiet."),
                    ),
                ),
                QuestStep(
                    line("Na gut. Was schlägst du vor?", "Ну добре. Що пропонуєш?", "Fine. What do you suggest?"),
                    listOf(
                        line("Heute die Bar und nächste Woche der Club. Übrigens, wie war dein Tag?", "Сьогодні бар, а наступного тижня клуб. До речі, як пройшов твій день?", "The bar today and the club next week. By the way, how was your day?"),
                        line("Pizza bei mir? Also, hast du das Projekt fertig?", "Піца в мене? До речі, ти закінчив той проєкт?", "Pizza at my place? So, did you finish the project?"),
                    ),
                ),
            ),
            outro = line("Abgemacht. Du findest immer einen Weg, dass alle zufrieden sind 😄", "Домовились. Ти завжди знаходиш спосіб, щоб усі були задоволені 😄", "Deal. You always find a way to keep everyone happy 😄"),
        ),
        Quest(
            id = "idea-pitch", emoji = "💡", xp = 85,
            title = tr("Захист ідеї перед викладачем", "Pitching your idea to a teacher"),
            objective = tr(
                "Перекажи думку чіткою простою німецькою, на «Sie», без зайвої паніки.",
                "Put your thoughts into clear, simple German, using the formal «Sie», without panic.",
            ),
            badge = tr("Ясна думка", "Clear thinker"),
            goalWords = listOf("ich finde", "also", "zum beispiel", "die idee"),
            steps = listOf(
                QuestStep(
                    line("Also, worum geht es in Ihrem Projekt? Sagen Sie es mir in zwei, drei Sätzen.", "Отже, про що ваш проєкт? Розкажіть мені двома-трьома реченнями.", "So, what's your project about? Tell me in two or three sentences."),
                    listOf(
                        line("Also, es ist eine App, die Studenten hilft, günstige Wohnungen zu finden.", "Отже, це застосунок, що допомагає студентам знаходити дешеве житло.", "So, it's an app that helps students find cheap flats."),
                        line("Die Idee ist, neuen Studenten zu helfen, sich schneller zu Hause zu fühlen.", "Ідея в тому, щоб допомогти новим студентам швидше почуватися як вдома.", "The idea is to help new students feel at home faster."),
                    ),
                ),
                QuestStep(
                    line("Interessant. Und warum brauchen die Leute das?", "Цікаво. А навіщо це людям?", "Interesting. And why do people need it?"),
                    listOf(
                        line("Ich finde, eine Wohnung zu finden ist das Schwierigste, wenn man umzieht.", "Як на мене, знайти житло — найважче, коли переїжджаєш.", "I think finding a flat is the hardest part when you move."),
                        line("Zum Beispiel habe ich zwei Monate nach meinem Zimmer gesucht.", "Наприклад, я два місяці шукав свою кімнату.", "For example, I spent two months looking for my room."),
                    ),
                ),
                QuestStep(
                    line("Gut. Was ist der nächste Schritt?", "Добре. Який наступний крок?", "Good. What's the next step?"),
                    listOf(
                        line("Ich möchte zwanzig Studenten fragen, was sie wirklich brauchen.", "Я хочу спитати двадцять студентів, що їм справді потрібно.", "I'd like to ask twenty students what they really need."),
                        line("Also, ich muss eine einfache erste Version bauen.", "Отже, мені треба зробити просту першу версію.", "So, I need to build a simple first version."),
                    ),
                ),
            ),
            outro = line("Klar und einfach. Gefällt mir, machen Sie weiter!", "Чітко й просто. Мені подобається, продовжуйте!", "Clear and simple. I like it, keep going!"),
        ),
        Quest(
            id = "awkward-pause", emoji = "🌊", xp = 70,
            title = tr("Незручна пауза в компанії", "Awkward pause with friends"),
            objective = tr(
                "Викрутися, коли забув слово: опиши його і скористайся «halt» або «also».",
                "Get out of it when a word slips your mind: describe it and use «halt» or «also».",
            ),
            badge = tr("Король містків", "Bridge builder"),
            goalWords = listOf("halt", "also", "eigentlich", "sozusagen", "na ja"),
            steps = listOf(
                QuestStep(
                    line("Moment, wie heißt das Ding, mit dem man eine Flasche aufmacht?", "Стривай, як називається штука, якою відкривають пляшку?", "Wait, what's the thing you open a bottle with called?"),
                    listOf(
                        line("Also, das kleine Ding aus Metall… du weißt schon!", "Ну, та маленька металева штука… ти зрозумів!", "Well, the small metal thing… you know!"),
                        line("Das ist halt ein Flaschenöffner, glaube ich.", "Це ж відкривачка, здається.", "It's just a bottle opener, I think."),
                    ),
                ),
                QuestStep(
                    line("Ha, genau! Und was hast du vorher erzählt?", "Ха, точно! А що ти розповідав до цього?", "Ha, right! And what were you saying before?"),
                    listOf(
                        line("Eigentlich habe ich es vergessen. Es liegt mir auf der Zunge.", "Насправді я забув. Воно крутиться на язиці.", "Actually, I forgot. It's on the tip of my tongue."),
                        line("Na ja, ich habe von meiner Reise in die Berge erzählt.", "Ну, я розповідав про свою поїздку в гори.", "Well, I was talking about my trip to the mountains."),
                    ),
                ),
                QuestStep(
                    line("Ach ja, die Berge! Wie war es?", "А, так, гори! Як було?", "Oh yes, the mountains! How was it?"),
                    listOf(
                        line("Eigentlich super. Kalt, aber wirklich schön.", "Насправді супер. Холодно, але дуже гарно.", "Great, actually. Cold, but really beautiful."),
                        line("Sozusagen anstrengend, aber ich würde wieder hinfahren.", "Так би мовити, виснажливо, але я б поїхав знову.", "Tiring, so to speak, but I'd go again."),
                    ),
                ),
            ),
            outro = line("Klingt toll. Siehst du, das Wort hast du gar nicht gebraucht 😄", "Звучить чудово. Бачиш, те слово тобі зовсім не знадобилося 😄", "Sounds great. See, you didn't need that word at all 😄"),
        ),
        Quest(
            id = "bakery", emoji = "🥐", xp = 60,
            title = tr("У пекарні без ступору", "At the bakery without freezing"),
            objective = tr(
                "Замов увічливо, на «Sie», і скажи «bitte» хоча б раз.",
                "Order politely using «Sie» and say «bitte» at least once.",
            ),
            badge = tr("Свій у пекарні", "Bakery regular"),
            goalWords = listOf("bitte", "danke", "ich hätte gern"),
            steps = listOf(
                QuestStep(
                    line("Guten Morgen! Was darf es sein?", "Доброго ранку! Що бажаєте?", "Good morning! What can I get you?"),
                    listOf(
                        line("Ich hätte gern zwei Brötchen, bitte.", "Мені дві булочки, будь ласка.", "I'd like two bread rolls, please."),
                        line("Guten Morgen, ein Brot und einen Kaffee, bitte.", "Доброго ранку, хліб і каву, будь ласка.", "Good morning, a loaf of bread and a coffee, please."),
                    ),
                ),
                QuestStep(
                    line("Gern. Sonst noch etwas?", "Із задоволенням. Щось іще?", "Sure. Anything else?"),
                    listOf(
                        line("Nein, das ist alles, danke.", "Ні, це все, дякую.", "No, that's all, thanks."),
                        line("Ja, noch ein Stück Kuchen, bitte.", "Так, ще шматок пирога, будь ласка.", "Yes, a piece of cake too, please."),
                    ),
                ),
                QuestStep(
                    line("Das macht fünf Euro vierzig. Mit Karte oder bar?", "З вас п'ять євро сорок. Карткою чи готівкою?", "That's five euros forty. Card or cash?"),
                    listOf(
                        line("Mit Karte, bitte. Danke schön!", "Карткою, будь ласка. Щиро дякую!", "By card, please. Thank you!"),
                        line("Bar, bitte. Stimmt so.", "Готівкою, будь ласка. Решти не треба.", "Cash, please. Keep the change."),
                    ),
                ),
            ),
            outro = line("Danke, schönen Tag noch!", "Дякую, гарного дня!", "Thanks, have a nice day!"),
        ),
        Quest(
            id = "directions", emoji = "🗺️", xp = 65,
            title = tr("Загубився в місті", "Lost in town"),
            objective = tr(
                "Запитай дорогу, перепитай, якщо не зрозумів, і подякуй.",
                "Ask for directions, ask again if you didn't catch it, and say thanks.",
            ),
            badge = tr("Навігатор", "Navigator"),
            goalWords = listOf("entschuldigung", "bitte", "danke", "noch einmal"),
            steps = listOf(
                QuestStep(
                    line("Sie sehen ein bisschen verloren aus. Kann ich helfen?", "Ви виглядаєте трохи розгублено. Можу допомогти?", "You look a bit lost. Can I help?"),
                    listOf(
                        line("Ja, bitte! Entschuldigung, wo ist der Bahnhof?", "Так, будь ласка! Перепрошую, де вокзал?", "Yes, please! Excuse me, where's the station?"),
                        line("Danke, ich suche das Stadtzentrum.", "Дякую, я шукаю центр міста.", "Thanks, I'm looking for the city centre."),
                    ),
                ),
                QuestStep(
                    line("Gehen Sie geradeaus, dann die zweite Straße links, und er ist gegenüber der Bank.", "Ідіть прямо, потім друга вулиця ліворуч, і він навпроти банку.", "Go straight on, then the second street on the left, and it's opposite the bank."),
                    listOf(
                        line("Entschuldigung, können Sie das noch einmal langsamer sagen?", "Перепрошую, можете повторити повільніше?", "Sorry, could you say that again more slowly?"),
                        line("Also geradeaus und die zweite links, richtig?", "Отже, прямо і друга ліворуч, так?", "So straight on and the second on the left, right?"),
                    ),
                ),
                QuestStep(
                    line("Genau. Das sind etwa fünf Minuten zu Fuß.", "Саме так. Це хвилин п'ять пішки.", "Exactly. It's about five minutes on foot."),
                    listOf(
                        line("Vielen Dank, das ist sehr nett.", "Щиро дякую, це дуже мило.", "Thank you so much, that's very kind."),
                        line("Super, danke für Ihre Hilfe!", "Супер, дякую за вашу допомогу!", "Great, thanks for your help!"),
                    ),
                ),
            ),
            outro = line("Gern geschehen. Viel Glück!", "Нема за що. Удачі!", "You're welcome. Good luck!"),
        ),
        Quest(
            id = "restaurant", emoji = "🍽️", xp = 70,
            title = tr("Обід і рахунок на компанію", "Lunch and splitting the bill"),
            objective = tr(
                "Замов страву й напій та домовся, як платите — разом чи окремо.",
                "Order food and a drink and agree how you'll pay — together or separately.",
            ),
            badge = tr("Гурман", "Foodie"),
            goalWords = listOf("bitte", "ich nehme", "zusammen", "getrennt"),
            steps = listOf(
                QuestStep(
                    line("Haben Sie schon gewählt?", "Ви вже обрали?", "Have you decided?"),
                    listOf(
                        line("Ja, ich nehme die Hühnersuppe, bitte.", "Так, мені курячий суп, будь ласка.", "Yes, I'll have the chicken soup, please."),
                        line("Ich hätte gern das Schnitzel mit Pommes, bitte.", "Мені шніцель з картоплею фрі, будь ласка.", "I'd like the schnitzel with chips, please."),
                    ),
                ),
                QuestStep(
                    line("Und was möchten Sie trinken?", "А що бажаєте випити?", "And what would you like to drink?"),
                    listOf(
                        line("Nur Wasser, bitte.", "Тільки воду, будь ласка.", "Just water, please."),
                        line("Eine Apfelschorle für mich, danke.", "Мені яблучний шорле, дякую.", "An apple spritzer for me, thanks."),
                    ),
                ),
                QuestStep(
                    line("Hier ist die Rechnung. Zahlen Sie zusammen oder getrennt?", "Ось рахунок. Платите разом чи окремо?", "Here's the bill. Are you paying together or separately?"),
                    listOf(
                        line("Getrennt, bitte.", "Окремо, будь ласка.", "Separately, please."),
                        line("Zusammen, ich lade dich ein.", "Разом, я тебе пригощаю.", "Together, it's on me."),
                    ),
                ),
            ),
            outro = line("Perfekt. Danke und noch einen schönen Tag!", "Чудово. Дякую і гарного дня!", "Perfect. Thanks, and have a nice day!"),
        ),
        Quest(
            id = "reschedule", emoji = "📅", xp = 65,
            title = tr("Перенести зустріч", "Moving plans"),
            objective = tr(
                "Чемно перенеси зустріч і запропонуй новий час.",
                "Politely move a meetup and suggest a new time.",
            ),
            badge = tr("Майстер планів", "Plan fixer"),
            goalWords = listOf("sorry", "leider", "eigentlich", "wie wäre es", "stattdessen"),
            steps = listOf(
                QuestStep(
                    line("Hi! Bleibt es bei heute Abend?", "Привіт! Сьогодні ввечері все в силі?", "Hi! Are we still on for tonight?"),
                    listOf(
                        line("Sorry, ich kann heute leider doch nicht.", "Вибач, сьогодні я, на жаль, таки не можу.", "Sorry, I can't make it tonight after all."),
                        line("Eigentlich… bei der Arbeit ist etwas dazwischengekommen, sorry.", "Власне… на роботі дещо виникло, вибач.", "Actually… something came up at work, sorry."),
                    ),
                ),
                QuestStep(
                    line("Oh, schade. Ist alles okay?", "Ой, шкода. Усе гаразд?", "Oh, what a shame. Is everything okay?"),
                    listOf(
                        line("Ja, alles gut, ich habe nur sehr viel zu tun.", "Так, усе добре, просто дуже багато справ.", "Yes, all good, I just have a lot to do."),
                        line("Ja, keine Sorge, nichts Schlimmes.", "Так, не хвилюйся, нічого страшного.", "Yes, don't worry, nothing serious."),
                    ),
                ),
                QuestStep(
                    line("Okay. Wann passt es dir dann?", "Гаразд. Тоді коли тобі зручно?", "Okay. So when suits you?"),
                    listOf(
                        line("Wie wäre es stattdessen mit Samstagnachmittag?", "Як щодо суботи вдень натомість?", "How about Saturday afternoon instead?"),
                        line("Passt dir morgen um sieben?", "Тобі підходить завтра о сьомій?", "Does tomorrow at seven work for you?"),
                    ),
                ),
            ),
            outro = line("Klingt gut. Bis dann!", "Звучить добре. До зустрічі!", "Sounds good. See you then!"),
        ),
        Quest(
            id = "shift-swap", emoji = "🧾", xp = 80,
            title = tr("Вихідний на роботі", "Asking for a day off"),
            objective = tr(
                "Поясни причину, скажи, хто тебе замінить, і домовся про компроміс.",
                "Explain why, say who will cover for you and agree on a compromise.",
            ),
            badge = tr("Переговорник", "Negotiator"),
            goalWords = listOf("eigentlich", "also", "könnte", "vertreten"),
            steps = listOf(
                QuestStep(
                    line("Hallo, Sie wollten mit mir sprechen?", "Добрий день, ви хотіли зі мною поговорити?", "Hello, you wanted to talk to me?"),
                    listOf(
                        line("Ja, ich möchte am Freitag freinehmen, wenn das möglich ist.", "Так, я хотів би взяти вихідний у п'ятницю, якщо можна.", "Yes, I'd like to take Friday off, if that's possible."),
                        line("Eigentlich ja. Könnte ich am Freitag frei haben?", "Власне, так. Можна мені вихідний у п'ятницю?", "Actually, yes. Could I have Friday off?"),
                    ),
                ),
                QuestStep(
                    line("Freitag ist viel los. Was ist der Grund?", "У п'ятницю багато роботи. Яка причина?", "Friday is busy. What's the reason?"),
                    listOf(
                        line("Also, ich habe eine wichtige Prüfung an der Uni.", "Отже, у мене важливий іспит в університеті.", "Well, I have an important exam at uni."),
                        line("Meine Familie kommt zu Besuch, und ich habe sie ein Jahr nicht gesehen.", "До мене приїжджає родина, а я не бачив їх рік.", "My family is visiting, and I haven't seen them for a year."),
                    ),
                ),
                QuestStep(
                    line("Hm. Wer könnte Sie vertreten?", "Хм. Хто міг би вас замінити?", "Hmm. Who could cover for you?"),
                    listOf(
                        line("Ich habe Tom gefragt, er kann mich vertreten.", "Я спитав Тома, він може мене замінити.", "I asked Tom, he can cover for me."),
                        line("Also, ich könnte stattdessen am Sonntag arbeiten.", "Ну, я міг би натомість попрацювати в неділю.", "Well, I could work on Sunday instead."),
                    ),
                ),
            ),
            outro = line("Gut, so machen wir das. Viel Erfolg!", "Добре, так і зробимо. Успіху!", "Good, let's do that. Good luck!"),
        ),
        Quest(
            id = "neighbour", emoji = "🚪", xp = 60,
            title = tr("Сусідка на сходах", "Neighbour on the stairs"),
            objective = tr(
                "Познайомся на «Sie», розкажи, звідки ти, і подякуй за пропозицію допомоги.",
                "Introduce yourself formally, say where you're from and thank them for offering help.",
            ),
            badge = tr("Добрий сусід", "Good neighbour"),
            goalWords = listOf("freut mich", "danke", "ich komme aus", "vielen dank"),
            steps = listOf(
                QuestStep(
                    line("Guten Tag! Sind Sie der neue Nachbar aus dem zweiten Stock?", "Добрий день! Ви новий сусід із третього поверху?", "Hello! Are you the new neighbour from the second floor?"),
                    listOf(
                        line("Ja, das bin ich. Freut mich!", "Так, це я. Приємно познайомитися!", "Yes, that's me. Nice to meet you!"),
                        line("Guten Tag, ja, ich bin letzte Woche eingezogen.", "Добрий день, так, я заїхав минулого тижня.", "Hello, yes, I moved in last week."),
                    ),
                ),
                QuestStep(
                    line("Herzlich willkommen! Woher kommen Sie, wenn ich fragen darf?", "Ласкаво просимо! Звідки ви, якщо можна спитати?", "Welcome! Where are you from, if I may ask?"),
                    listOf(
                        line("Ich komme aus der Ukraine, aus Lwiw.", "Я з України, зі Львова.", "I'm from Ukraine, from Lviv."),
                        line("Ich komme aus der Ukraine. Ich bin wegen der Arbeit hier.", "Я з України. Я тут через роботу.", "I'm from Ukraine. I'm here for work."),
                    ),
                ),
                QuestStep(
                    line("Schön. Wenn Sie mal etwas brauchen, klopfen Sie einfach bei mir.", "Чудово. Якщо вам щось знадобиться, просто постукайте до мене.", "Lovely. If you ever need anything, just knock on my door."),
                    listOf(
                        line("Vielen Dank, das ist sehr nett von Ihnen.", "Щиро дякую, це дуже мило з вашого боку.", "Thank you very much, that's very kind of you."),
                        line("Danke, Sie auch, wenn etwas ist.", "Дякую, і ви теж, якщо що.", "Thanks, and the same to you, if anything comes up."),
                    ),
                ),
            ),
            outro = line("Also dann, auf Wiedersehen und willkommen im Haus!", "Тож до побачення і ласкаво просимо до будинку!", "Goodbye then, and welcome to the building!"),
        ),
    )
}
