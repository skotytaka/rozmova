# Hovor

A casual spoken-Slovak trainer for A2–B1 learners. It's a native Android rewrite of `hovor_v_pohode_sk.html`. The interface comes in Ukrainian and English.

## What's inside

- **Chat with Samo.** Covers 8 topics. Tap any Slovak word to see its meaning and save it. Replies can be read aloud, and you can answer by voice.
- **Quests.** 10 real-life dialogues (bakery, directions, restaurant, shift swap, neighbour…), each with a goal and a badge. You can reply in your own words and get feedback.
- **Say it.** Turn a thought in Ukrainian or English into a lively and a calm Slovak version. It also includes a phrase checker that looks at diacritics, borrowed words, double negation, ty/vy mix-ups, false friends, word agreement and linking words.
- **Speed round.** 60 seconds and 30 situation cards, with combos for quick answers.
- **Words.** Your saved words use spaced repetition (Leitner boxes) and have a 45-second recall game that shows due words first.
- **Progress.** XP and ranks, a daily streak, and daily missions that reset each day.
- **Battery setting.** Controls how much help is shown.
- **Works offline.** An offline dictionary of about 520 entries covers every word in the built-in content.
- **Optional AI.** Gemini, OpenAI, Anthropic, xAI Grok or DeepSeek, with your own key. Keys are encrypted with the Android Keystore and kept out of backups. If AI fails, the app quietly falls back to offline mode.

## Install

The signed APK is at `dist/Hovor-1.0.0.apk`. Copy it to the phone and open it. Android will ask you to allow installs from that source. You need Android 8.0 or newer.

For Slovak speech, the phone needs a Slovak text-to-speech voice. The app shows a button in Settings that installs one.

## Build

You need the Android SDK with platform 37.1; set its path in `local.properties`. Gradle runs on Temurin JDK 21 (`gradle/gradle-daemon-jvm.properties`) and downloads it on first build if it isn't installed, so IDE runtimes without `jlink` don't matter.

```powershell
.\gradlew.bat :app:assembleRelease      # dist-ready APK in app/build/outputs/apk/release
.\gradlew.bat :app:testDebugUnitTest    # engine tests + a click-through of every screen
```

Release builds are signed with the key described in `keystore.properties`. That file and `signing/` are git-ignored, so **back them up**: you can't publish updates to an installed app without the same key. If `keystore.properties` is missing, release builds fall back to the debug key.

## Customising

| What | Where |
|---|---|
| App name | `app/src/main/res/values/strings.xml` (`app_name`) |
| Icon (placeholder) | `res/drawable/ic_launcher_foreground.xml`, `res/values/colors.xml` |
| Package id | `applicationId` in `app/build.gradle.kts` |
| Dictionary | `app/src/main/assets/lexicon.txt` (`lemma\|forms\|register\|uk\|en\|example\|noteUk\|noteEn`) |
| Topics, quests, cards, phrases | `app/src/main/java/app/hovor/content/` |
| Default AI models | `ai/AiProvider.kt`. You can also edit them in the app, or use "Load models" |

### Adding a translation language

1. Add an entry to `Lang` in `core/Lang.kt`.
2. Add a `UiStrings` instance in `core/UiStrings.kt`.
3. Give content texts that language. `tr(...)` and `line(...)` take one argument per language, and missing ones fall back to English.
4. Add a column to `lexicon.txt`.

AI answers already follow whatever language is selected.

## Layout

```
app/src/main/java/app/hovor/
  core/      languages and UI strings
  content/   topics, quests, speed cards, phrasebook, ranks
  engine/    dictionary, phrase checker, offline translator, Samo bot
  data/      saved state, streaks/missions, spaced repetition, encrypted keys
  ai/        provider clients and the tutor prompts
  speech/    Slovak TTS and sound effects
  ui/        Compose screens (chat, quests, say, speed, words, sheets)
```
