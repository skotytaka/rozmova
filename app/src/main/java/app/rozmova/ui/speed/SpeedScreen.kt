package app.rozmova.ui.speed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.core.LocalStrings
import app.rozmova.data.Energy
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.Field
import app.rozmova.ui.components.GlassCard
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.IconBubble
import app.rozmova.ui.components.LocalActions
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.PrimaryButton
import app.rozmova.ui.components.ProgressBar
import app.rozmova.ui.components.StudyText
import app.rozmova.ui.components.SoftButton
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Mono
import app.rozmova.ui.theme.Palette

@Composable
fun SpeedScreen(vm: SpeedViewModel, energy: Energy) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val actions = LocalActions.current
    val state by vm.state.collectAsStateWithLifecycle()
    var answer by rememberSaveable { mutableStateOf("") }
    var showSituation by rememberSaveable { mutableStateOf(energy == Energy.LOW) }
    val submit = { if (vm.submit(answer)) answer = "" }

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Tag("⚡ ${s.navSpeed}", Palette.Amber)
            Text(s.speedTitle, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 6.dp))
            Caption(s.speedSubtitle)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(s.timer, "${state.secondsLeft}s", if (state.secondsLeft <= 10 && state.phase == Phase.RUNNING) Palette.Rose else Palette.Text, Modifier.weight(1f))
            Stat(s.combo, "×${state.combo}", Palette.Amber, Modifier.weight(1f))
            Stat(s.score, "${state.score}", Palette.Emerald, Modifier.weight(1f))
            Stat(s.best, "${maxOf(vm.best, state.score)}", Palette.Cyan, Modifier.weight(1f))
        }
        ProgressBar(state.secondsLeft / SpeedState.ROUND_SECONDS.toFloat(), Modifier.fillMaxWidth(), Palette.Warm, height = 6)

        when (state.phase) {
            Phase.IDLE -> GlassCard(accent = Palette.Amber) {
                Caption(s.speedIdle, color = Palette.Text)
                PrimaryButton("▶ ${s.speedStart}", vm::start, Modifier.fillMaxWidth().padding(top = 12.dp), brush = Palette.Warm)
            }
            Phase.OVER -> GlassCard(accent = Palette.Emerald) {
                Text("🏁 ${s.speedOver(state.score)}", style = MaterialTheme.typography.titleLarge, color = Palette.Emerald)
                if (state.newBest) Caption("🏆 ${s.speedNewBest}", Modifier.padding(top = 4.dp), Palette.Amber)
                PrimaryButton("↻ ${s.speedRestart}", vm::start, Modifier.fillMaxWidth().padding(top = 12.dp), brush = Palette.Warm)
            }
            Phase.RUNNING -> {
                val card = state.card
                GlassCard(accent = Palette.Amber) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tag(card.tag[lang], Palette.Amber)
                        Spacer(Modifier.weight(1f))
                        SpeakButton(card.situation.text, s.listen)
                    }
                    StudyText(card.situation.text, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (showSituation) card.situation.tr[lang] else "👁 ${s.showSituation}",
                        modifier = Modifier.padding(top = 6.dp).then(
                            if (showSituation) Modifier else Modifier.clickable { showSituation = true },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.CyanSoft,
                    )
                    Column(Modifier.padding(top = 12.dp)) {
                        Caption("🌉 ${s.starter}", color = Palette.Emerald)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                StudyText(card.starter.text, style = MaterialTheme.typography.bodyMedium)
                                if (energy != Energy.HIGH) Caption(card.starter.tr[lang], color = Palette.Muted)
                            }
                            SpeakButton(card.starter.text, s.listen, size = 30)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(answer, { answer = it }, s.speedHint, Modifier.weight(1f), singleLine = true, imeAction = ImeAction.Send, onDone = submit)
                    IconBubble("🎤", s.speakInput, { actions.listen { heard -> answer = heard; submit() } }, size = 44)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SoftButton("⏭ ${s.speedSkip}", vm::skip, Modifier.weight(1f), Palette.Muted)
                    PrimaryButton(s.speedHit, submit, Modifier.weight(1f), enabled = answer.isNotBlank(), brush = Palette.Warm)
                }
                when (val f = state.feedback) {
                    is SpeedFeedback.Hit -> Caption(
                        buildString {
                            append("+${f.points} ")
                            if (f.linker) append("🔗 ${s.rewardLinker} ")
                            if (f.copied) append("• ${s.speedCopied}")
                        },
                        color = if (f.copied) Palette.Amber else Palette.Emerald,
                    )
                    SpeedFeedback.WrongScript -> Hint(s.wrongScript)
                    null -> {}
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier, padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
        Caption(label, color = Palette.Faint)
        Text(value, style = MaterialTheme.typography.titleMedium.merge(Mono), color = color)
    }
}
