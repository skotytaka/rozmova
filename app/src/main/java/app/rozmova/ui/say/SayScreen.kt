package app.rozmova.ui.say

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.content.Line
import app.rozmova.core.LocalStrings
import app.rozmova.engine.OfflineTranslator
import app.rozmova.engine.PhraseChecker
import app.rozmova.engine.Tone
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.Field
import app.rozmova.ui.components.GlassCard
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.IconBubble
import app.rozmova.ui.components.LocalActions
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.Pill
import app.rozmova.ui.components.PrimaryButton
import app.rozmova.ui.components.ProgressBar
import app.rozmova.ui.components.SectionTitle
import app.rozmova.ui.components.StudyText
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Palette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SayScreen(vm: SayViewModel) {
    val s = LocalStrings.current
    val actions = LocalActions.current
    val thought by vm.thought.collectAsStateWithLifecycle()
    val phrase by vm.phrase.collectAsStateWithLifecycle()
    val tone by vm.tone.collectAsStateWithLifecycle()
    val translation by vm.translation.collectAsStateWithLifecycle()
    val check by vm.check.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GlassCard(accent = Palette.Cyan) {
            Tag("🧠 ${s.navSay}", Palette.Cyan)
            Text(s.sayTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
            Caption(s.sayBody, Modifier.padding(top = 2.dp, bottom = 10.dp))
            Field(thought, { vm.thought.value = it }, s.sayHint, Modifier.fillMaxWidth(), minLines = 2)
            FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                s.sayPresets.forEach { preset -> Pill("«$preset»", tint = Palette.Cyan) { vm.thought.value = preset; vm.translate() } }
            }
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Caption(s.toneTitle)
                Pill(s.toneFriendly, tone == Tone.FRIENDLY, tint = Palette.Cyan) { vm.tone.value = Tone.FRIENDLY }
                Pill(s.toneNeutral, tone == Tone.NEUTRAL, tint = Palette.Cyan) { vm.tone.value = Tone.NEUTRAL }
                Pill(s.toneShort, tone == Tone.SHORT, tint = Palette.Cyan) { vm.tone.value = Tone.SHORT }
            }
            PrimaryButton("✨ ${s.sayGo} (+15 XP)", vm::translate, Modifier.fillMaxWidth().padding(top = 12.dp), enabled = thought.isNotBlank())
        }

        translation?.let { TranslationResult(it, tone) }

        GlassCard(accent = Palette.Emerald) {
            Tag("🔍 ${s.checkGo}", Palette.Emerald)
            Text(s.checkTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
            Caption(s.checkBody, Modifier.padding(top = 2.dp, bottom = 10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(phrase, { vm.phrase.value = it }, s.checkHint, Modifier.weight(1f), imeAction = ImeAction.Done, onDone = vm::runCheck)
                IconBubble("🎤", s.speakInput, { actions.listen { vm.phrase.value = it } }, size = 44)
            }
            PrimaryButton("${s.checkGo} (+10 XP)", vm::runCheck, Modifier.fillMaxWidth().padding(top = 12.dp), enabled = phrase.isNotBlank())
        }

        check?.let { CheckResultView(it) }
    }
}

@Composable
private fun TranslationResult(result: TranslateResult, tone: Tone) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    when (result) {
        TranslateResult.Loading -> Loading()
        is TranslateResult.Ai -> {
            val live = Line(result.result.live.text, app.rozmova.core.Tr(mapOf(lang to result.result.live.translation)))
            val calm = Line(result.result.calm.text, app.rozmova.core.Tr(mapOf(lang to result.result.calm.translation)))
            VariantPair(live, calm, result.result.note, s.aiBadge, tone)
        }
        is TranslateResult.Offline -> when (val r = result.result) {
            is OfflineTranslator.Result.Match -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                VariantPair(r.phrase.live, r.phrase.calm, r.phrase.note[lang], s.offlineBadge, tone)
                if (r.alternatives.isNotEmpty()) {
                    GlassCard {
                        SectionTitle(s.alsoTry)
                        r.alternatives.forEach { alt ->
                            VariantRow(alt.live, Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
            is OfflineTranslator.Result.Hints -> GlassCard(accent = Palette.Amber) {
                Caption(s.offlineHints, color = Palette.Text)
                r.words.forEach { (word, gloss) ->
                    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Caption("$word →", Modifier.padding(end = 6.dp))
                        StudyText(gloss.lemma, style = MaterialTheme.typography.titleSmall)
                        Caption("  (${gloss.meaning[lang]})")
                    }
                }
                Hint(s.offlineNoMatch, Modifier.padding(top = 10.dp))
            }
            OfflineTranslator.Result.Nothing -> GlassCard(accent = Palette.Amber) { Hint(s.offlineNoMatch) }
        }
    }
}

@Composable
private fun VariantPair(live: Line, calm: Line, note: String, badge: String, tone: Tone) {
    val s = LocalStrings.current
    val first = if (tone == Tone.NEUTRAL) calm to s.calmVersion else live to s.liveVersion
    val second = if (tone == Tone.NEUTRAL) live to s.liveVersion else calm to s.calmVersion
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(accent = Palette.Emerald) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔥 ${first.second}", style = MaterialTheme.typography.labelLarge, color = Palette.Emerald, modifier = Modifier.weight(1f))
                Tag(badge, Palette.Cyan)
            }
            VariantRow(first.first, Modifier.padding(top = 6.dp), big = true)
        }
        if (tone != Tone.SHORT) {
            GlassCard(accent = Palette.Cyan) {
                Text("🌿 ${second.second}", style = MaterialTheme.typography.labelLarge, color = Palette.Cyan)
                VariantRow(second.first, Modifier.padding(top = 6.dp))
                if (note.isNotBlank()) Hint(note, Modifier.padding(top = 8.dp))
            }
        } else if (note.isNotBlank()) {
            Hint(note)
        }
    }
}

@Composable
private fun VariantRow(line: Line, modifier: Modifier = Modifier, big: Boolean = false) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    Row(modifier, verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            StudyText(line.text, style = if (big) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge)
            Caption(line.tr[lang], Modifier.padding(top = 2.dp), Palette.CyanSoft)
        }
        SpeakButton(line.text, s.listen)
    }
}

@Composable
private fun CheckResultView(result: CheckResult) {
    val s = LocalStrings.current
    when (result) {
        CheckResult.Loading -> Loading()
        is CheckResult.Ai -> {
            val r = result.result
            GlassCard(accent = scoreColor(r.score)) {
                ScoreHeader(r.score, s.aiBadge)
                StudyText(result.text, Modifier.padding(top = 8.dp))
                if (r.translation.isNotBlank()) Caption("${s.checkMeaning}: ${r.translation}", Modifier.padding(top = 4.dp), Palette.CyanSoft)
                if (r.issues.isEmpty()) Caption("✅ ${s.checkAllGood}", Modifier.padding(top = 8.dp), Palette.Emerald)
                r.issues.forEach { issue ->
                    Caption("❌ ${issue.fragment} → ${issue.fix}", Modifier.padding(top = 8.dp), Palette.Rose)
                    if (issue.why.isNotBlank()) Caption(issue.why, color = Palette.Muted)
                }
                if (r.corrected.isNotBlank() && !r.corrected.equals(result.text, ignoreCase = true)) Corrected(r.corrected)
                if (r.praise.isNotBlank()) Caption("👏 ${s.checkPraise}: ${r.praise}", Modifier.padding(top = 8.dp), Palette.EmeraldSoft)
                Hint(s.tapWordsHint, Modifier.padding(top = 10.dp))
            }
        }
        is CheckResult.Offline -> {
            val r = result.report
            val lang = LocalLang.current
            GlassCard(accent = scoreColor(r.score)) {
                ScoreHeader(r.score, s.offlineBadge)
                StudyText(r.text, Modifier.padding(top = 8.dp))
                if (r.findings.none { it.severity == PhraseChecker.Severity.ISSUE }) {
                    Caption("✅ ${s.checkAllGood}", Modifier.padding(top = 8.dp), Palette.Emerald)
                }
                r.findings.forEach { f ->
                    val (icon, color) = when (f.severity) {
                        PhraseChecker.Severity.ISSUE -> "❌" to Palette.Rose
                        PhraseChecker.Severity.TIP -> "💡" to Palette.Amber
                        PhraseChecker.Severity.INFO -> "ℹ️" to Palette.Muted
                        PhraseChecker.Severity.GOOD -> "👏" to Palette.EmeraldSoft
                    }
                    Caption("$icon ${f.message[lang]}", Modifier.padding(top = 8.dp), color)
                }
                r.corrected?.let { Corrected(it) }
                Hint(s.tapWordsHint, Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun ScoreHeader(score: Int, badge: String) {
    val s = LocalStrings.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(s.checkScore(score), style = MaterialTheme.typography.titleSmall, color = scoreColor(score), modifier = Modifier.weight(1f))
        Tag(badge, Palette.Cyan)
    }
    ProgressBar(score / 100f, Modifier.fillMaxWidth().padding(top = 6.dp))
}

@Composable
private fun Corrected(text: String) {
    val s = LocalStrings.current
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Caption("✏️ ${s.checkCorrected}", color = Palette.Emerald)
            StudyText(text, style = MaterialTheme.typography.titleSmall)
        }
        SpeakButton(text, s.listen)
    }
}

@Composable
private fun Loading() {
    Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
        CircularProgressIndicator(color = Palette.Emerald, strokeWidth = 3.dp)
    }
}

private fun scoreColor(score: Int): Color = when {
    score >= 80 -> Palette.Emerald
    score >= 55 -> Palette.Amber
    else -> Palette.Rose
}
