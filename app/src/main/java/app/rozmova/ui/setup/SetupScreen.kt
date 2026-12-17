package app.rozmova.ui.setup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.rozmova.core.Course
import app.rozmova.core.Lang
import app.rozmova.core.LocalStrings
import app.rozmova.core.Strings
import app.rozmova.data.Energy
import app.rozmova.data.Level
import app.rozmova.ui.MainViewModel
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.GlassCard
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.Pill
import app.rozmova.ui.components.PrimaryButton
import app.rozmova.ui.components.ProgressBar
import app.rozmova.ui.components.SoftButton
import app.rozmova.ui.sheets.DAILY_GOALS
import app.rozmova.ui.theme.Palette

private const val STEPS = 4

/** First-run setup: interface language, the language to learn, level and a daily goal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(vm: MainViewModel) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var lang by rememberSaveable { mutableStateOf(Lang.UK) }
    var course by rememberSaveable { mutableStateOf<Course?>(null) }
    var level by rememberSaveable { mutableStateOf(Level.A2) }
    var goal by rememberSaveable { mutableIntStateOf(60) }

    // The screen speaks the language being picked, so the choice is visible straight away.
    CompositionLocalProvider(LocalStrings provides Strings.of(lang, course), LocalLang provides lang) {
        val s = LocalStrings.current
        Column(
            Modifier
                .fillMaxSize()
                .background(Palette.Void)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
        ) {
            Caption(s.setupStep(step, STEPS))
            ProgressBar(step / STEPS.toFloat(), Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 18.dp), height = 6)

            AnimatedContent(step, Modifier.weight(1f), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "setup") { current ->
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (current) {
                        1 -> {
                            Text("👋 ${s.setupWelcome}", style = MaterialTheme.typography.headlineSmall)
                            Caption(s.setupBody)
                            Spacer(Modifier.height(8.dp))
                            Text(s.setupLangTitle, style = MaterialTheme.typography.titleMedium)
                            Lang.entries.forEach { option ->
                                Choice("${option.flag}  ${option.nativeName}", null, option == lang) {
                                    lang = option
                                    if (course?.canBeLearnedIn(option) == false) course = null
                                }
                            }
                        }
                        2 -> {
                            Text(s.setupCourseTitle, style = MaterialTheme.typography.headlineSmall)
                            Caption(s.setupCourseBody)
                            Course.entries.forEach { option ->
                                if (option.canBeLearnedIn(lang)) {
                                    Choice("${option.flag}  ${s.courseName(option)}", option.nativeName, option == course) { course = option }
                                }
                            }
                            if (Course.entries.any { !it.canBeLearnedIn(lang) }) Hint(s.sameLanguageNote)
                        }
                        3 -> {
                            Text(s.setupLevelTitle, style = MaterialTheme.typography.headlineSmall)
                            Level.entries.forEach { option ->
                                Choice(s.levelNames.getValue(option), s.levelHints.getValue(option), option == level) { level = option }
                            }
                        }
                        else -> {
                            Text(s.setupGoalTitle, style = MaterialTheme.typography.headlineSmall)
                            Caption(s.setupGoalBody)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DAILY_GOALS.forEach { xp -> Pill(s.dailyGoalNames(xp), xp == goal, tint = Palette.Amber) { goal = xp } }
                            }
                            Spacer(Modifier.height(8.dp))
                            Hint("🤖 ${s.setupAiNote}")
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (step > 1) SoftButton(s.back, { step-- }, Modifier.weight(1f))
                val ready = step != 2 || course != null
                PrimaryButton(
                    if (step == STEPS) "🚀 ${s.start}" else s.next,
                    {
                        val chosen = course
                        if (step < STEPS) step++
                        else if (chosen != null) vm.finishSetup(lang, chosen, level, goal, if (level == Level.A1) Energy.LOW else Energy.NORMAL)
                    },
                    Modifier.weight(1f),
                    enabled = ready,
                )
            }
        }
    }
}

@Composable
private fun Choice(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), accent = if (selected) Palette.Emerald else null, onClick = onClick) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) Palette.Emerald else Palette.Text)
        subtitle?.let { Caption(it, Modifier.padding(top = 2.dp)) }
    }
}
