# Rozmova

*Rozmova* is Ukrainian for "conversation". It's an Android app for learning to *speak* a language casually, aimed at A1–B2 learners. You can learn **Slovak, English and German**, and keep several courses going at once. The interface and translations are in Ukrainian or English.

It began as a native rewrite of the web app `hovor_v_pohode_sk.html` (the 1.x versions were called Hovor and taught Slovak only).

## What's inside

- **First-run setup.** Pick the interface language, the language to learn, your level (A1–B2) and a daily XP goal.
- **Several courses.** Add, switch or remove courses in Settings, or with the flag button at the top. Each course keeps its own XP, rank, words, chat, quests and records. The streak and the daily missions are shared.
- **Chat with a local friend.** Samo is from Bratislava, Emma from London and Lukas from Berlin. There are 8 topics. Tap any word to see its meaning and save it. Replies can be read aloud, and you can answer by voice.
- **Quests.** Each course has 10 real-life dialogues, such as the bakery, asking directions, a restaurant, moving plans or a new neighbour. Each one has a goal and a badge.
- **Say it.** Turn a thought in Ukrainian or English into a lively and a calm version in the language you're learning.
- **Phrase checker.** The basic checks work in every course: wrong alphabet, borrowed words, false friends, linking words and long sentences. Each language also has its own:
  - **Slovak:** diacritics, joined negation, double negation, and mixing ty and vy.
  - **English:** a/an, the capital I, double negatives, he don't, and calques like "I am agree".
  - **German:** noun capitals, umlauts, "nicht ein" instead of "kein", calques like "ich bin kalt", and mixing du and Sie.
- **Speed round.** 60 seconds with 30 situation cards per course.
- **Words.** Saved words use spaced repetition (Leitner boxes). A 45-second recall game shows the words that are due first.
- **Progress.** XP and ranks, a daily goal, a daily streak and daily missions.
- **Works offline.** Each course has an offline dictionary that covers every word in its built-in content.
- **Optional AI.** You can plug in Gemini, OpenAI, Anthropic, xAI Grok or DeepSeek with your own key. Keys are encrypted with the Android Keystore and kept out of backups. If AI fails, the app falls back to offline mode.

## Install

Download `Rozmova-2.0.0.apk` from the [latest release](../../releases/latest), open it on the phone and allow installs from that source. You need Android 8.0 or newer.

Rozmova has a new package id (`app.rozmova`), so it installs next to the old Hovor app instead of replacing it.

Speech needs a text-to-speech voice for the course language. Settings has a button that installs one.

## Build

You need the Android SDK with platform 37.1, with its path set in `local.properties`. Gradle runs on Temurin JDK 21 (`gradle/gradle-daemon-jvm.properties`) and downloads it on the first build if it isn't installed.

```powershell
.\gradlew.bat :app:assembleRelease      # APK in app/build/outputs/apk/release
.\gradlew.bat :app:testDebugUnitTest    # engine tests for every course + UI click-throughs
```

Release builds are signed with the key described in `keystore.properties`. That file and `signing/` are git-ignored, so **back them up**: you can't publish updates to an installed app without the same key. If `keystore.properties` is missing, release builds use the debug key instead.

## Adding a course language

1. Add an entry to `Course` in `core/Course.kt`. Give it a code, flag, speech locale and names, and add its Ukrainian and English name forms to `forms()`.
2. Create `content/<code>/`. Write its topics, quests, speed cards and a phrasebook that covers every `Thoughts` entry. Then add a `CourseContent` for it, with the partner, linking words, starter words, ranks and the bot script.
3. Register it in `content/Courses.kt`.
4. Add its grammar checks as a `LanguageRules` object in `engine/rules/`, and wire it up in `LanguageRules.of()`.
5. Add `assets/lexicon_<code>.txt`. Each line is `lemma|forms|register|uk|en|example|noteUk|noteEn`.
6. Run the tests. `everyContentWordIsTappable` lists every word that is missing from the dictionary, and `courseContentPassesItsOwnChecker` lists every line of your content that the checker flags.

## Layout

```
app/src/main/java/app/rozmova/
  core/      languages, courses and UI strings
  content/   shared course model + sk/, en/, de/ course content
  engine/    dictionary, phrase checker (+ rules/ per language), offline translator, partner bot
  data/      saved state, per-course progress, streaks/missions, spaced repetition, encrypted keys
  ai/        provider clients and the tutor prompts
  speech/    text-to-speech and sound effects
  ui/        Compose screens (setup, chat, quests, say, speed, words, sheets)
```
