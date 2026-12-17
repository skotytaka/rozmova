package app.rozmova.content.sk

import app.rozmova.content.Topic
import app.rozmova.content.Turn
import app.rozmova.content.line
import app.rozmova.core.tr

object SlovakTopics {

    val all: List<Topic> = listOf(
        Topic(
            id = "daily", emoji = "☕", title = tr("Будні й кава", "Everyday & coffee"),
            turns = listOf(
                Turn(
                    line(
                        "Čau! Ako ti dnes ide deň? Vyzeráš, že máš buď veľa energie, alebo potrebuješ druhú kávu 😄",
                        "Привіт! Як у тебе сьогодні минає день? Виглядаєш так, ніби в тебе або купа енергії, або тобі потрібна друга кава 😄",
                        "Hey! How's your day going? You look like you've either got loads of energy or need a second coffee 😄",
                    ),
                    tr(
                        "«Ako ti ide…?» — «Як у тебе йде…?» Найпростіший спосіб спитати про справи.",
                        "«Ako ti ide…?» — «How is … going for you?» The easiest way to ask how things are.",
                    ),
                    listOf(
                        line("Celkom v pohode, len som trochu unavený.", "Цілком нормально, просто трохи втомлений.", "Pretty good, I'm just a bit tired."),
                        line("Inak, dnes mám fajn deň, len toho mám dosť.", "До речі, сьогодні в мене хороший день, просто справ багато.", "Actually, I'm having a nice day, I just have a lot on."),
                        line("Vlastne by som si tú kávu fakt dal.", "Насправді я б ту каву реально випив.", "Actually, I'd really have that coffee."),
                    ),
                ),
                Turn(
                    line(
                        "Jasné. A čo ťa dnes ešte čaká? Máš nejaké plány, alebo len pohoda?",
                        "Ясно. А що на тебе сьогодні ще чекає? Маєш якісь плани чи просто відпочинок?",
                        "Got it. And what's still ahead today? Any plans, or just taking it easy?",
                    ),
                    tr(
                        "Плани зручно описувати через «idem + інфінітив»: Idem nakúpiť. (Іду в магазин.)",
                        "Describe plans with «idem + infinitive»: Idem nakúpiť. (I'm going shopping.)",
                    ),
                    listOf(
                        line("Idem do práce a večer asi nakúpim.", "Іду на роботу, а ввечері, мабуть, скуплюся.", "I'm going to work and in the evening I'll probably do some shopping."),
                        line("Vlastne nič veľké, proste oddych.", "Насправді нічого особливого, просто відпочинок.", "Nothing big, actually, just resting."),
                        line("Mám toho dosť, čiže uvidíme, čo stihnem.", "Справ багато, тож побачимо, що встигну.", "I've got a lot on, so we'll see what I manage."),
                    ),
                ),
                Turn(
                    line(
                        "To poznám. Inak, piješ radšej kávu alebo čaj, keď potrebuješ nabiť baterky?",
                        "Знайоме. До речі, ти більше любиш каву чи чай, коли треба зарядити батарейки?",
                        "I know that feeling. By the way, do you prefer coffee or tea when you need to recharge?",
                    ),
                    tr(
                        "«Radšej» = «краще / охочіше» — головне слово, щоб говорити про вподобання.",
                        "«Radšej» = «rather / prefer» — the key word for talking about preferences.",
                    ),
                    listOf(
                        line("Radšej kávu, bez nej nefungujem.", "Краще каву, без неї я не функціоную.", "Coffee, I can't function without it."),
                        line("Čaj, lebo po káve som nervózny.", "Чай, бо після кави я нервовий.", "Tea, because coffee makes me jittery."),
                        line("Akože oboje, záleží od dňa.", "Ну типу і те, і те, залежить від дня.", "Kind of both, depends on the day."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "study", emoji = "🎓", title = tr("Навчання й гроші", "Study & money"),
            turns = listOf(
                Turn(
                    line(
                        "Nazdar! Riešiš teraz nejaké veci do školy, alebo skôr pozeráš na rozpočet do konca mesiaca?",
                        "Здоров! Розбираєшся зараз із якимись справами по навчанню чи більше дивишся на бюджет до кінця місяця?",
                        "Hey! Are you dealing with school stuff right now, or more looking at your budget until the end of the month?",
                    ),
                    tr(
                        "«Riešiť» словаки кажуть майже про все: справи, гроші, проблеми, плани.",
                        "Slovaks use «riešiť» for almost anything: tasks, money, problems, plans.",
                    ),
                    listOf(
                        line("Mám toho veľa, čiže si to musím nejako rozdeliť.", "Маю багато всього, тож мушу це якось розподілити.", "I have a lot, so I need to split it up somehow."),
                        line("Inak, s peniazmi je to teraz celkom v pohode.", "До речі, з грошима зараз усе цілком нормально.", "Actually, money's pretty okay right now."),
                        line("Proste nestíham všetko naraz, tak idem postupne.", "Просто не встигаю все одразу, тому йду поступово.", "I just can't do everything at once, so I take it step by step."),
                    ),
                ),
                Turn(
                    line(
                        "Chápem. A ako zvládaš skúšky? Učíš sa skôr cez deň, alebo v noci?",
                        "Розумію. А як справляєшся з іспитами? Вчишся більше вдень чи вночі?",
                        "I get it. How are you coping with exams? Do you study more in the day or at night?",
                    ),
                    tr(
                        "«Zvládať» = «справлятися». Дуже часте слово: Zvládneš to! — Ти впораєшся!",
                        "«Zvládať» = «to cope / manage». Very common: Zvládneš to! — You've got this!",
                    ),
                    listOf(
                        line("Cez deň, v noci už nič nevnímam.", "Вдень, уночі я вже нічого не сприймаю.", "During the day, at night I can't take anything in."),
                        line("Proste na poslednú chvíľu, ako vždy.", "Просто в останній момент, як завжди.", "At the last minute, as always."),
                        line("Vlastne sa mi darí, mám dobré poznámky.", "Насправді в мене виходить, маю хороші конспекти.", "It's going well actually, I have good notes."),
                    ),
                ),
                Turn(
                    line(
                        "Super. Inak, máš popri škole aj brigádu, alebo sa sústredíš len na štúdium?",
                        "Супер. До речі, маєш поряд із навчанням ще й підробіток чи зосереджуєшся лише на навчанні?",
                        "Great. By the way, do you have a side job besides school, or are you only focusing on studying?",
                    ),
                    tr(
                        "«Brigáda» — це підробіток, а не бригада! Класичний фальшивий друг.",
                        "«Brigáda» means a part-time side job — a classic false friend.",
                    ),
                    listOf(
                        line("Mám brigádu cez víkend, čiže cez týždeň sa učím.", "Маю підробіток на вихідних, тож у будні вчуся.", "I have a side job at weekends, so I study during the week."),
                        line("Zatiaľ nie, ale hľadám niečo popri škole.", "Поки ні, але шукаю щось паралельно з навчанням.", "Not yet, but I'm looking for something alongside school."),
                        line("Teda, keby som mal čas, išiel by som.", "Ну, якби я мав час, пішов би.", "Well, if I had the time, I'd go for it."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "hangout", emoji = "🍻", title = tr("Тусовка", "Going out"),
            turns = listOf(
                Turn(
                    line(
                        "Čauko! Plánuješ dnes večer niekam vybehnúť s kamošmi, alebo radšej chill doma?",
                        "Привітик! Плануєш сьогодні ввечері кудись вибратися з друзями чи краще чил удома?",
                        "Hiya! Planning to head out with friends tonight, or rather chill at home?",
                    ),
                    tr(
                        "«Vybehnúť» дослівно «вибігти», але в розмові — «вибратися кудись ненадовго».",
                        "«Vybehnúť» literally means «run out», but in chat it's «pop out somewhere».",
                    ),
                    listOf(
                        line("Rád by som išiel, len neviem, či budem mať dosť síl.", "Я б залюбки пішов, тільки не знаю, чи вистачить сил.", "I'd love to go, I just don't know if I'll have the energy."),
                        line("Nevadí, keď to nevyjde dnes, môžeme zajtra.", "Нічого страшного, якщо не вийде сьогодні, можемо завтра.", "No worries, if it doesn't work out today, we can do tomorrow."),
                        line("Akože som za, ale len na chvíľu.", "Ну типу я за, але ненадовго.", "I'm kind of up for it, but just for a bit."),
                    ),
                ),
                Turn(
                    line(
                        "Dobre. A kam by si išiel najradšej — do baru, na koncert, alebo len posedieť niekde vonku?",
                        "Добре. А куди б ти пішов найохочіше — у бар, на концерт чи просто посидіти десь надворі?",
                        "Okay. Where would you most like to go — a bar, a concert, or just sit somewhere outside?",
                    ),
                    tr(
                        "«Posedieť» — посидіти й поспілкуватися без поспіху.",
                        "«Posedieť» — to sit and hang out without rushing.",
                    ),
                    listOf(
                        line("Najradšej len posedieť, nechcem hluk.", "Найкраще просто посидіти, не хочу шуму.", "Ideally just sit somewhere, I don't want noise."),
                        line("Koncert znie super, kto hrá?", "Концерт звучить супер, хто грає?", "A concert sounds great, who's playing?"),
                        line("Je mi to jedno, hlavne nech je dobrá partia.", "Мені все одно, головне, щоб була хороша компанія.", "I don't mind, as long as the company's good."),
                    ),
                ),
                Turn(
                    line(
                        "Platí. Tak sa stretneme o siedmej pri fontáne? Napíšem aj ostatným.",
                        "Домовились. То зустрінемося о сьомій біля фонтану? Напишу й іншим.",
                        "Deal. So we meet at seven by the fountain? I'll message the others too.",
                    ),
                    tr(
                        "«Platí» = «домовились / в силі». Коротко і по-місцевому.",
                        "«Platí» = «deal / it's on». Short and very local.",
                    ),
                    listOf(
                        line("Platí, o siedmej som tam.", "Домовились, о сьомій я там.", "Deal, I'll be there at seven."),
                        line("Môže byť aj o pol ôsmej? Skôr to nestihnem.", "Можна о пів на восьму? Раніше не встигну.", "Could it be half seven? I won't make it earlier."),
                        line("Inak, zober aj Martina, dlho sme ho nevideli.", "До речі, візьми й Мартіна, ми його давно не бачили.", "By the way, bring Martin too, we haven't seen him in ages."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "sport", emoji = "⚽", title = tr("Футбол і зал", "Football & gym"),
            turns = listOf(
                Turn(
                    line(
                        "Čau! Sleduješ teraz nejaký futbal, alebo chodíš si niečo zahrať či zacvičiť?",
                        "Привіт! Стежиш зараз за якимось футболом чи ходиш пограти або потренуватися?",
                        "Hey! Are you following any football right now, or do you go play or work out?",
                    ),
                    tr(
                        "«Zacvičiť si» — потренуватися, зробити вправи.",
                        "«Zacvičiť si» — to do a workout.",
                    ),
                    listOf(
                        line("Hej, sledujem, inak včera to bol celkom napínavý zápas.", "Так, стежу, до речі, учора був досить напружений матч.", "Yeah, I watch, actually yesterday's match was pretty tense."),
                        line("Vlastne som dlho nebol cvičiť, musím sa k tomu vrátiť.", "Насправді я давно не тренувався, треба до цього повернутися.", "Actually I haven't worked out in ages, I need to get back to it."),
                        line("Podľa mňa je dôležitejší pohyb ako výsledok.", "На мою думку, рух важливіший за результат.", "I think moving matters more than the result."),
                    ),
                ),
                Turn(
                    line(
                        "A komu fandíš? Ja som za Slovan, aj keď to niekedy bolí 😅",
                        "А за кого вболіваєш? Я за «Слован», хоча часом це боляче 😅",
                        "And who do you support? I'm for Slovan, even if it hurts sometimes 😅",
                    ),
                    tr(
                        "«Fandiť (komu)» = «вболівати (за когось)». Fandím ti! — Тримаю за тебе кулаки!",
                        "«Fandiť (komu)» = «to root for someone». Fandím ti! — I'm rooting for you!",
                    ),
                    listOf(
                        line("Fandím skôr reprezentácii, kluby až tak nesledujem.", "Вболіваю більше за збірну, клуби не дуже стежу.", "I mostly support the national team, I don't follow clubs much."),
                        line("Vlastne mi je to jedno, chodím tam kvôli atmosfére.", "Насправді мені все одно, я ходжу заради атмосфери.", "Actually I don't care, I go for the atmosphere."),
                        line("Za Slovan? Tak to ťa ľutujem 😄", "За «Слован»? Тоді співчуваю 😄", "Slovan? Then you have my sympathy 😄"),
                    ),
                ),
                Turn(
                    line(
                        "Haha. Inak, nechceš ísť niekedy so mnou do posilňovne? Samému sa mi nechce.",
                        "Хаха. До речі, не хочеш колись піти зі мною в зал? Самому мені не хочеться.",
                        "Haha. By the way, want to come to the gym with me sometime? I don't feel like going alone.",
                    ),
                    tr(
                        "«Posilňovňa» — тренажерний зал; у розмові часто просто «fitko».",
                        "«Posilňovňa» is the gym; people often just say «fitko».",
                    ),
                    listOf(
                        line("Jasné, poďme v stredu po škole.", "Звісно, ходімо в середу після навчання.", "Sure, let's go on Wednesday after school."),
                        line("Rád, ale len ak začneme pomaly.", "Залюбки, але тільки якщо почнемо повільно.", "Happy to, but only if we start slowly."),
                        line("Teda, skúsim, ale nič nesľubujem.", "Ну, спробую, але нічого не обіцяю.", "Well, I'll try, but no promises."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "opinion", emoji = "🔥", title = tr("Своя думка", "Your opinion"),
            turns = listOf(
                Turn(
                    line(
                        "Počúvaj, taká ľahká otázka: myslíš si, že je lepšie mať všetko naplánované, alebo ísť podľa situácie?",
                        "Слухай, таке легке питання: як думаєш, краще мати все сплановане чи діяти за ситуацією?",
                        "Listen, an easy question: do you think it's better to have everything planned or go with the flow?",
                    ),
                    tr(
                        "«Záleží od…» — «залежить від…» — рятує, коли не хочеш обирати сторону.",
                        "«Záleží od…» — «it depends on…» — a lifesaver when you don't want to pick a side.",
                    ),
                    listOf(
                        line("Mám vlastný názor — plán je fajn, ale život to aj tak zmení.", "Маю власну думку — план це добре, але життя все одно все змінить.", "I have my own view — plans are nice, but life changes them anyway."),
                        line("Záleží od situácie, čiže niečo medzi tým.", "Залежить від ситуації, тобто щось посередині.", "Depends on the situation, so something in between."),
                        line("Akože chápem obe strany, ale radšej improvizujem.", "Ну типу розумію обидві сторони, але краще імпровізую.", "I kind of get both sides, but I'd rather improvise."),
                    ),
                ),
                Turn(
                    line(
                        "Zaujímavé. A čo mobily — myslíš, že na nich trávime príliš veľa času?",
                        "Цікаво. А що з телефонами — думаєш, ми проводимо в них забагато часу?",
                        "Interesting. What about phones — do you think we spend too much time on them?",
                    ),
                    tr(
                        "Думку починай з «Podľa mňa…» або «Myslím si, že…».",
                        "Start an opinion with «Podľa mňa…» or «Myslím si, že…».",
                    ),
                    listOf(
                        line("Podľa mňa áno, sám to neviem obmedziť.", "На мою думку, так, я сам не можу це обмежити.", "I think so, I can't limit it myself."),
                        line("Záleží od toho, na čo ho používaš.", "Залежить від того, для чого ти його використовуєш.", "Depends on what you use it for."),
                        line("Vlastne nie, mobil mi pomáha aj pri učení.", "Насправді ні, телефон допомагає мені й у навчанні.", "Actually no, my phone helps me study too."),
                    ),
                ),
                Turn(
                    line(
                        "Hm, to je dobrý bod. Keby si mohol zmeniť jednu vec vo svojom meste, čo by to bolo?",
                        "Хм, слушна думка. Якби ти міг змінити одну річ у своєму місті, що б це було?",
                        "Hm, good point. If you could change one thing in your city, what would it be?",
                    ),
                    tr(
                        "Умовний спосіб: «by som + минулий час» — Zmenil by som… (Я б змінив…)",
                        "Conditional: «by som + past tense» — Zmenil by som… (I would change…)",
                    ),
                    listOf(
                        line("Zmenil by som dopravu, autobusy stále meškajú.", "Я б змінив транспорт, автобуси постійно запізнюються.", "I'd change public transport, the buses are always late."),
                        line("Viac zelene a menej áut, čiže viac parkov.", "Більше зелені й менше машин, тобто більше парків.", "More greenery and fewer cars, so more parks."),
                        line("Proste lacnejšie bývanie pre mladých.", "Просто дешевше житло для молоді.", "Simply cheaper housing for young people."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "food", emoji = "🥟", title = tr("Їжа й магазин", "Food & shopping"),
            turns = listOf(
                Turn(
                    line(
                        "Ahoj! Som hladný ako vlk. Varíš si doma, alebo skôr chodíš niekam na obed?",
                        "Привіт! Я голодний як вовк. Ти готуєш удома чи більше ходиш кудись на обід?",
                        "Hi! I'm starving. Do you cook at home, or do you usually go out for lunch?",
                    ),
                    tr(
                        "«Obed» — обід, «večera» — вечеря, «raňajky» — сніданок.",
                        "«Obed» is lunch, «večera» dinner, «raňajky» breakfast.",
                    ),
                    listOf(
                        line("Varím si doma, je to lacnejšie.", "Готую вдома, так дешевше.", "I cook at home, it's cheaper."),
                        line("Väčšinou si dám obedové menu niekde v meste.", "Зазвичай беру обіднє меню десь у місті.", "Usually I get a lunch menu somewhere in town."),
                        line("Proste jem, čo je po ruke.", "Просто їм, що є під рукою.", "I just eat whatever's at hand."),
                    ),
                ),
                Turn(
                    line(
                        "A aké slovenské jedlo si už ochutnal? Bryndzové halušky sú povinné 😄",
                        "А яку словацьку страву ти вже скуштував? Галушки з бринзою — обов'язкова програма 😄",
                        "And which Slovak dishes have you tried? Bryndzové halušky are a must 😄",
                    ),
                    tr(
                        "«Ochutnať» — скуштувати. «Dobrú chuť!» — «Смачного!»",
                        "«Ochutnať» — to taste. «Dobrú chuť!» — «Enjoy your meal!»",
                    ),
                    listOf(
                        line("Halušky som už jedol, boli fakt dobré.", "Галушки я вже їв, були реально смачні.", "I've had halušky, they were really good."),
                        line("Ešte nie, kde ich robia najlepšie?", "Ще ні, де їх готують найкраще?", "Not yet, where do they make the best ones?"),
                        line("Vlastne mám rád kapustnicu, najmä v zime.", "Насправді я люблю капустняк, особливо взимку.", "Actually I like cabbage soup, especially in winter."),
                    ),
                ),
                Turn(
                    line(
                        "Idem potom do obchodu. Nepotrebuješ niečo? Môžem ti kúpiť.",
                        "Я потім іду в магазин. Тобі нічого не треба? Можу купити.",
                        "I'm going to the shop later. Need anything? I can get it for you.",
                    ),
                    tr(
                        "Ввічливо: «Ak ti to nevadí…» — «Якщо тобі не важко…».",
                        "Politely: «Ak ti to nevadí…» — «If you don't mind…».",
                    ),
                    listOf(
                        line("Ak ti to nevadí, kúp mi chlieb a mlieko.", "Якщо тобі не важко, купи мені хліб і молоко.", "If you don't mind, get me bread and milk."),
                        line("Nie, ďakujem, všetko mám.", "Ні, дякую, все маю.", "No thanks, I've got everything."),
                        line("Inak, idem s tebou, aj tak potrebujem ovocie.", "До речі, піду з тобою, мені все одно треба фрукти.", "Actually, I'll come with you, I need fruit anyway."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "travel", emoji = "🚋", title = tr("Транспорт і поїздки", "Getting around"),
            turns = listOf(
                Turn(
                    line(
                        "Čau! Ako sa dostávaš do mesta — autobusom, električkou, alebo na bicykli?",
                        "Привіт! Як ти добираєшся в місто — автобусом, трамваєм чи на велосипеді?",
                        "Hey! How do you get into town — by bus, tram, or bike?",
                    ),
                    tr(
                        "Транспорт — в орудному відмінку: autobusom, vlakom, električkou.",
                        "Means of transport take the instrumental: autobusom, vlakom, električkou.",
                    ),
                    listOf(
                        line("Väčšinou električkou, je to najrýchlejšie.", "Зазвичай трамваєм, так найшвидше.", "Usually by tram, it's the fastest."),
                        line("Chodím pešo, mám to blízko.", "Ходжу пішки, мені близько.", "I walk, it's close."),
                        line("Autobusom, ale stále mešká.", "Автобусом, але він постійно запізнюється.", "By bus, but it's always late."),
                    ),
                ),
                Turn(
                    line(
                        "Aj ja to poznám. A cestuješ niekedy cez víkend? Napríklad do Tatier alebo do Viedne?",
                        "Мені теж знайомо. А ти іноді подорожуєш на вихідних? Наприклад, у Татри чи до Відня?",
                        "I know the feeling. Do you ever travel at weekends? Like to the Tatras or Vienna?",
                    ),
                    tr(
                        "Після «do» — родовий відмінок: do Tatier, do Viedne, do Košíc.",
                        "«Do» takes the genitive: do Tatier, do Viedne, do Košíc.",
                    ),
                    listOf(
                        line("V Tatrách som už bol, bolo to nádherné.", "У Татрах я вже був, було чудово.", "I've been to the Tatras, it was beautiful."),
                        line("Chcel by som, ale nemám na to čas.", "Хотів би, але не маю на це часу.", "I'd like to, but I don't have the time."),
                        line("Inak, plánujem ísť do Viedne na Vianoce.", "До речі, планую поїхати до Відня на Різдво.", "Actually, I'm planning to go to Vienna for Christmas."),
                    ),
                ),
                Turn(
                    line(
                        "Keď pôjdeš, kúp si lístok cez aplikáciu, je to jednoduchšie. Už si to skúšal?",
                        "Коли поїдеш, купи квиток через застосунок, так простіше. Ти вже пробував?",
                        "When you go, buy the ticket in the app, it's easier. Have you tried it?",
                    ),
                    tr(
                        "«Lístok» — квиток; «cestovný lístok» — проїзний квиток.",
                        "«Lístok» is a ticket; «cestovný lístok» is a travel ticket.",
                    ),
                    listOf(
                        line("Hej, kupujem si lístky cez mobil.", "Так, купую квитки через телефон.", "Yeah, I buy tickets on my phone."),
                        line("Nie, vždy stojím v rade na stanici.", "Ні, завжди стою в черзі на вокзалі.", "No, I always queue at the station."),
                        line("Tak mi pošli, akú aplikáciu používaš.", "То надішли мені, яким застосунком ти користуєшся.", "Then send me which app you use."),
                    ),
                ),
            ),
        ),
        Topic(
            id = "home", emoji = "🏠", title = tr("Житло й сусіди", "Home & flatmates"),
            turns = listOf(
                Turn(
                    line(
                        "Ahoj! Ako sa ti býva v novom byte? Si spokojný so spolubývajúcimi?",
                        "Привіт! Як тобі живеться в новій квартирі? Задоволений сусідами?",
                        "Hi! How's life in the new flat? Happy with your flatmates?",
                    ),
                    tr(
                        "«Ako sa ti býva?» — «Як тобі живеться?» Безособова конструкція, дуже словацька.",
                        "«Ako sa ti býva?» — «How do you like living there?» A very Slovak impersonal phrase.",
                    ),
                    listOf(
                        line("Celkom v pohode, len je tam trochu hluk.", "Цілком нормально, тільки там трохи шумно.", "Pretty good, it's just a bit noisy."),
                        line("Spolubývajúci sú fajn, ale nikto neupratuje.", "Сусіди класні, але ніхто не прибирає.", "The flatmates are nice, but nobody cleans."),
                        line("Vlastne som spokojný, byt je blízko školy.", "Насправді я задоволений, квартира близько до навчання.", "Actually I'm happy, the flat is close to school."),
                    ),
                ),
                Turn(
                    line(
                        "Haha, upratovanie je večná téma. Máte nejaký rozpis, kto čo robí?",
                        "Хаха, прибирання — вічна тема. У вас є якийсь графік, хто що робить?",
                        "Haha, cleaning is an eternal topic. Do you have a rota for who does what?",
                    ),
                    tr(
                        "«Mať na starosti» — «відповідати за щось».",
                        "«Mať na starosti» — «to be in charge of something».",
                    ),
                    listOf(
                        line("Nemáme, ale asi by sme mali.", "Не маємо, але, мабуть, варто було б.", "We don't, but we probably should."),
                        line("Hej, ja mám na starosti kuchyňu.", "Так, на мені кухня.", "Yeah, I'm in charge of the kitchen."),
                        line("Proste každý upratuje po sebe.", "Просто кожен прибирає за собою.", "Everyone just cleans up after themselves."),
                    ),
                ),
                Turn(
                    line(
                        "A čo nájom? V Bratislave je to dosť drahé, nie?",
                        "А що з орендою? У Братиславі це досить дорого, так?",
                        "And the rent? It's pretty expensive in Bratislava, isn't it?",
                    ),
                    tr(
                        "«…, nie?» у кінці — як українське «…, так?» Запрошує погодитися.",
                        "«…, nie?» at the end works like «…, right?» and invites agreement.",
                    ),
                    listOf(
                        line("Hej, polovica výplaty mi ide na nájom.", "Так, половина зарплати йде на оренду.", "Yeah, half my pay goes on rent."),
                        line("Delíme sa, čiže sa to dá.", "Ділимо на всіх, тож можна жити.", "We split it, so it's doable."),
                        line("Akože drahé, ale čo už.", "Ну типу дорого, але що поробиш.", "Kind of expensive, but what can you do."),
                    ),
                ),
            ),
        ),
    )

    fun byId(id: String): Topic = all.firstOrNull { it.id == id } ?: all.first()
}
