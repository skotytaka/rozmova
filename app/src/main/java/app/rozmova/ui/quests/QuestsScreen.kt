package app.rozmova.ui.quests

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.content.Line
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
import app.rozmova.ui.components.StudyText
import app.rozmova.ui.components.SoftButton
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Palette

@Composable
fun QuestsScreen(vm: QuestsViewModel) {
    val arena by vm.arena.collectAsStateWithLifecycle()
    val current = arena
    if (current == null) QuestList(vm) else QuestArena(vm, current)
}

@Composable
private fun QuestList(vm: QuestsViewModel) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val state by vm.state.collectAsStateWithLifecycle()
    val progress = state.progress(vm.course)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag("🎯 ${s.questCompleted(progress.completedQuests.count { id -> vm.content.quest(id) != null }, vm.content.quests.size)}", Palette.Amber)
                Text(s.questsTitle, style = MaterialTheme.typography.headlineSmall)
                Caption(s.questsSubtitle)
                if (state.settings.energy == Energy.LOW) Hint(s.lowEnergyQuests)
            }
        }
        items(vm.content.quests, key = { it.id }) { quest ->
            val done = quest.id in progress.completedQuests
            GlassCard(accent = if (done) Palette.Emerald else Palette.Amber) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${quest.emoji}  ${quest.badge[lang]}", style = MaterialTheme.typography.labelLarge, color = Palette.Amber, modifier = Modifier.weight(1f))
                    Tag(if (done) "✓ ${s.questDone}" else "+${quest.xp} XP", if (done) Palette.Emerald else Palette.Amber)
                }
                Text(quest.title[lang], style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
                Caption(quest.objective[lang], Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(10.dp))
                if (done) SoftButton(s.questReplay, { vm.start(quest.id) }, Modifier.fillMaxWidth(), Palette.Emerald)
                else PrimaryButton("▶ ${s.questStart}", { vm.start(quest.id) }, Modifier.fillMaxWidth(), brush = Palette.Warm)
            }
        }
    }
}

@Composable
private fun QuestArena(vm: QuestsViewModel, arena: Arena) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val actions = LocalActions.current
    val state by vm.state.collectAsStateWithLifecycle()
    val alwaysShowTranslation = state.settings.energy != Energy.HIGH
    val listState = rememberLazyListState()
    var free by rememberSaveable(arena.quest.id) { mutableStateOf("") }

    LaunchedEffect(arena.log.size) { listState.animateScrollToItem(arena.log.size) }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().background(Palette.Panel).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "← ${s.questBack}",
                    modifier = Modifier.clickable(onClick = vm::close).padding(end = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.Muted,
                )
                Spacer(Modifier.weight(1f))
                Tag("${arena.quest.emoji} ${arena.step + 1}/${arena.quest.steps.size}", Palette.Emerald)
            }
            Text(arena.quest.title[lang], style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
            Caption("${s.questGoal}: ${arena.quest.objective[lang]}", color = Palette.Amber)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(arena.log) { item ->
                when (item) {
                    is LogItem.Npc -> NpcBubble(item.line, alwaysShowTranslation)
                    is LogItem.Player -> PlayerBubble(item)
                    is LogItem.Finished -> FinishedCard(item, arena)
                }
            }
        }

        if (!arena.finished) {
            val step = arena.quest.steps[arena.step]
            Column(
                Modifier.fillMaxWidth().background(Palette.Panel).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Caption(s.questChoose)
                step.choices.forEach { choice -> ChoiceCard(choice, enabled = !arena.busy) { vm.choose(choice) } }
                arena.notice?.let { Hint(it) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(
                        value = free,
                        onValueChange = { free = it },
                        placeholder = s.questFreeHint,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        imeAction = ImeAction.Send,
                        onDone = { vm.answer(free, s.wrongScript); free = "" },
                    )
                    IconBubble("🎤", s.speakInput, { actions.listen { free = it } }, size = 44)
                    IconBubble(if (arena.busy) "…" else "➤", s.questAnswer, { vm.answer(free, s.wrongScript); free = "" }, size = 44, background = Palette.Emerald.copy(alpha = 0.25f))
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().background(Palette.Panel).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftButton(s.questReplay, { vm.start(arena.quest.id) }, Modifier.weight(1f), Palette.Emerald)
                PrimaryButton(s.questBack, vm::close, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NpcBubble(line: Line, showTranslation: Boolean) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    var shown by remember { mutableStateOf(showTranslation) }
    Column(
        Modifier
            .widthIn(max = 340.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.Card)
            .border(1.dp, Palette.Border, RoundedCornerShape(18.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.npc, style = MaterialTheme.typography.labelMedium, color = Palette.Amber, modifier = Modifier.weight(1f))
            SpeakButton(line.text, s.listen, size = 30)
        }
        StudyText(line.text, Modifier.padding(top = 4.dp))
        if (shown) {
            Text(line.tr[lang], Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodySmall, color = Palette.CyanSoft)
        } else {
            Text(
                "👁 ${s.translate}",
                modifier = Modifier.padding(top = 6.dp).clickable { shown = true },
                style = MaterialTheme.typography.labelMedium,
                color = Palette.Cyan,
            )
        }
    }
}

@Composable
private fun PlayerBubble(item: LogItem.Player) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        Text(
            item.text,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Palette.Emerald)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Palette.Ink,
        )
        item.better?.let { Caption("✏️ ${s.checkCorrected}: $it", Modifier.padding(top = 4.dp).widthIn(max = 320.dp), Palette.EmeraldSoft) }
        item.feedback?.let { Caption(it, Modifier.padding(top = 2.dp).widthIn(max = 320.dp), Palette.Amber) }
    }
}

@Composable
private fun FinishedCard(item: LogItem.Finished, arena: Arena) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NpcBubble(item.outro, true)
        GlassCard(accent = Palette.Emerald) {
            Text("🎉 ${s.questComplete}", style = MaterialTheme.typography.titleSmall, color = Palette.Emerald)
            Caption(s.questBadge(arena.quest.badge[lang]), Modifier.padding(top = 4.dp), Palette.Text)
            Caption(
                if (item.goalMet) "✅ ${s.questGoalMet}" else s.questGoalMissed(arena.quest.goalWords.joinToString()),
                Modifier.padding(top = 4.dp),
                if (item.goalMet) Palette.EmeraldSoft else Palette.Amber,
            )
            Text("+${item.xp} XP", style = MaterialTheme.typography.titleLarge, color = Palette.Amber, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun ChoiceCard(line: Line, enabled: Boolean, onClick: () -> Unit) {
    val lang = LocalLang.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.Card)
            .border(1.dp, Palette.Border, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
    ) {
        Text(line.text, style = MaterialTheme.typography.labelLarge, color = Palette.EmeraldSoft)
        Text(line.tr[lang], style = MaterialTheme.typography.bodySmall, color = Palette.Muted)
    }
}
