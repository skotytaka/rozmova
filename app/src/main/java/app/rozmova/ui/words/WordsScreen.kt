package app.rozmova.ui.words

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.core.LocalStrings
import app.rozmova.data.ProgressRepository
import app.rozmova.data.SavedWord
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.Field
import app.rozmova.ui.components.GlassCard
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.LocalActions
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.Pill
import app.rozmova.ui.components.PrimaryButton
import app.rozmova.ui.components.ProgressBar
import app.rozmova.ui.components.SectionTitle
import app.rozmova.ui.components.StudyText
import app.rozmova.ui.components.SoftButton
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Palette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordsScreen(vm: WordsViewModel) {
    val s = LocalStrings.current
    val actions = LocalActions.current
    val state by vm.state.collectAsStateWithLifecycle()
    val recall by vm.recall.collectAsStateWithLifecycle()
    val words = state.progress(vm.course).words
    var query by rememberSaveable { mutableStateOf("") }
    var newWord by rememberSaveable { mutableStateOf("") }
    var newMeaning by rememberSaveable { mutableStateOf("") }
    var newNote by rememberSaveable { mutableStateOf("") }
    var addError by rememberSaveable { mutableStateOf(false) }
    val today = ProgressRepository.today()
    val due = words.count { it.dueDay <= today }

    LazyColumn(
        Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            val r = recall
            if (r == null) RecallIntro(due, words.size, vm::startRecall)
            else RecallGame(r, vm)
        }

        item {
            GlassCard(accent = Palette.Cyan) {
                SectionTitle("🔎 ${s.lookupTitle}")
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(query, { query = it }, s.lookupHint, Modifier.weight(1f), singleLine = true, imeAction = ImeAction.Search, onDone = { actions.lookup(query, null) })
                    SoftButton(s.lookupGo, { actions.lookup(query, null) }, enabled = query.isNotBlank())
                }
                Caption(s.linkersTitle, Modifier.padding(top = 12.dp, bottom = 6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    vm.content.linkers.all.forEach { w -> Pill(w, tint = Palette.Emerald) { actions.lookup(w, null) } }
                }
            }
        }

        item {
            GlassCard {
                SectionTitle("➕ ${s.addTitle}")
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(newWord, { newWord = it; addError = false }, s.addWord, Modifier.fillMaxWidth(), singleLine = true)
                    Field(newMeaning, { newMeaning = it }, s.addMeaning, Modifier.fillMaxWidth(), singleLine = true)
                    Field(newNote, { newNote = it }, s.addNote, Modifier.fillMaxWidth(), singleLine = true)
                    if (addError) Hint(s.wordExists)
                    PrimaryButton(
                        s.addButton,
                        {
                            if (vm.add(newWord, newMeaning, newNote)) {
                                newWord = ""; newMeaning = ""; newNote = ""
                            } else {
                                addError = true
                            }
                        },
                        Modifier.fillMaxWidth(),
                        enabled = newWord.isNotBlank() && newMeaning.isNotBlank(),
                    )
                }
            }
        }

        item { SectionTitle(s.myWords(words.size)) }
        if (words.isEmpty()) item { Caption(s.noWords) }
        items(words, key = { it.text }) { word -> WordCard(word, vm, isDue = word.dueDay <= today) }
    }
}

@Composable
private fun RecallIntro(due: Int, total: Int, onPlay: () -> Unit) {
    val s = LocalStrings.current
    GlassCard(accent = Palette.Amber) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("🧩 ${s.recallTitle}", Modifier.weight(1f))
            if (due > 0) Tag("⏰ $due", Palette.Amber)
        }
        Caption(s.recallSubtitle, Modifier.padding(top = 4.dp))
        if (total < WordsViewModel.MIN_WORDS) Hint(s.recallNeedWords, Modifier.padding(top = 10.dp))
        PrimaryButton("▶ ${s.recallPlay}", onPlay, Modifier.fillMaxWidth().padding(top = 12.dp), enabled = total >= WordsViewModel.MIN_WORDS, brush = Palette.Warm)
    }
}

@Composable
private fun RecallGame(r: Recall, vm: WordsViewModel) {
    val s = LocalStrings.current
    GlassCard(accent = Palette.Amber) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⏱ ${r.secondsLeft}s", style = MaterialTheme.typography.titleSmall, color = if (r.secondsLeft <= 10) Palette.Rose else Palette.Amber)
            Spacer(Modifier.weight(1f))
            Text("✓ ${r.correct}", style = MaterialTheme.typography.titleSmall, color = Palette.Emerald)
        }
        ProgressBar(r.secondsLeft / Recall.RECALL_SECONDS.toFloat(), Modifier.fillMaxWidth().padding(top = 6.dp), Palette.Warm, height = 5)

        if (r.over) {
            Text("🏁 ${s.recallTimeUp(r.correct)}", style = MaterialTheme.typography.titleMedium, color = Palette.Emerald, modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftButton(s.close, vm::closeRecall, Modifier.weight(1f), Palette.Muted)
                PrimaryButton("↻ ${s.recallPlay}", vm::startRecall, Modifier.weight(1f), brush = Palette.Warm)
            }
            return@GlassCard
        }

        val q = r.question ?: return@GlassCard
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (q.fromWord) s.recallMeaningOf(q.prompt) else s.recallWordFor(q.prompt),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (q.fromWord) SpeakButton(q.prompt, s.listen)
        }
        Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.options.forEach { option ->
                val color = when {
                    r.picked == null -> Palette.Border
                    option == q.answer -> Palette.Emerald
                    option == r.picked -> Palette.Rose
                    else -> Palette.Border
                }
                Option(option, color) { vm.pick(option) }
            }
        }
        r.wrong?.let { (w, m) -> Caption(s.recallWrong(w, m), Modifier.padding(top = 8.dp), Palette.Amber) }
    }
}

@Composable
private fun Option(text: String, border: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Text(
        text,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (border == Palette.Border) Palette.Card else border.copy(alpha = 0.18f))
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = Palette.Text,
    )
}

@Composable
private fun WordCard(word: SavedWord, vm: WordsViewModel, isDue: Boolean) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val mastery = word.box.coerceIn(0, s.masteryLabels.lastIndex)
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                StudyText(word.text, style = MaterialTheme.typography.titleMedium)
                Caption(vm.meaningOf(word, lang), color = Palette.CyanSoft)
            }
            SpeakButton(word.text, s.listen)
        }
        if (word.note.isNotBlank()) Hint(word.note, Modifier.padding(top = 6.dp))
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Tag(s.masteryLabels[mastery], if (mastery >= 4) Palette.Emerald else if (mastery >= 2) Palette.Cyan else Palette.Amber)
            if (isDue) {
                Spacer(Modifier.padding(start = 6.dp))
                Tag("⏰", Palette.Amber)
            }
            Spacer(Modifier.weight(1f))
            Text(
                s.useInChat,
                modifier = Modifier.clickable { vm.useInChat(word) }.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.Emerald,
            )
            Text(
                s.delete,
                modifier = Modifier.clickable { vm.remove(word) }.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.Rose,
            )
        }
        ProgressBar((mastery + 1) / s.masteryLabels.size.toFloat(), Modifier.fillMaxWidth().padding(top = 8.dp), height = 4)
    }
}
