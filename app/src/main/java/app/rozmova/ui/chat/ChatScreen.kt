package app.rozmova.ui.chat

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.content.Line
import app.rozmova.core.LocalStrings
import app.rozmova.data.ChatEntry
import app.rozmova.data.Energy
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.Field
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.IconBubble
import app.rozmova.ui.components.LocalActions
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.Pill
import app.rozmova.ui.components.StudyText
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Palette

@Composable
fun ChatScreen(vm: ChatViewModel) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val actions = LocalActions.current
    val state by vm.state.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()
    val typing by vm.typing.collectAsStateWithLifecycle()
    val suggestions by vm.suggestions.collectAsStateWithLifecycle()
    val fallback by vm.fallbackNotice.collectAsStateWithLifecycle()
    val progress = state.progress(vm.course)
    val partner = vm.content.partner
    val showAll = state.settings.showAllTranslations || state.settings.energy == Energy.LOW
    val listState = rememberLazyListState()

    LaunchedEffect(progress.chat.size, typing) {
        if (progress.chat.isNotEmpty()) listState.animateScrollToItem(progress.chat.size)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item { Pill("🎲", onClick = vm::randomTopic, tint = Palette.Amber) }
            items(vm.content.topics, key = { it.id }) { topic ->
                Pill("${topic.emoji} ${topic.title[lang]}", selected = topic.id == progress.topicId) { vm.startTopic(topic.id) }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(partner.name, style = MaterialTheme.typography.titleMedium, color = Palette.Emerald)
                Caption(partner.subtitle[lang])
            }
            Pill(if (showAll) "🙈 ${s.hideAll}" else "👁 ${s.showAll}", tint = Palette.Cyan, selected = showAll, onClick = vm::toggleAllTranslations)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(progress.chat, key = { it.id }) { entry ->
                if (entry.fromUser) UserBubble(entry) else PartnerBubble(partner.name, entry, showAll, onToggle = { vm.toggleTranslation(entry.id) })
            }
            item {
                if (typing) Caption(s.partnerTyping, Modifier.padding(start = 8.dp), Palette.Emerald)
                if (fallback && !typing) Caption("⚠ ${s.aiErrorFallback}", Modifier.padding(start = 8.dp), Palette.Amber)
            }
        }

        if (suggestions.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(suggestions) { line -> SuggestionChip(line) { vm.setDraft(line.text) } }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(Palette.Panel)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(
                    value = draft,
                    onValueChange = vm::setDraft,
                    placeholder = s.chatHint,
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    imeAction = ImeAction.Send,
                    onDone = { vm.send(draft) },
                )
                IconBubble("🎤", s.speakInput, { actions.listen { heard -> vm.setDraft((draft.trimEnd() + " " + heard).trim()) } }, size = 44)
                IconBubble("➤", s.send, { vm.send(draft) }, size = 44, background = Palette.Emerald.copy(alpha = 0.25f))
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Caption(s.chatBonus, Modifier.weight(1f), Palette.Faint)
                if (vm.lastUserMessage() != null) {
                    Text(
                        s.checkLast + " →",
                        modifier = Modifier.clickable(onClick = vm::checkLast).padding(start = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.Amber,
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerBubble(name: String, entry: ChatEntry, forceShow: Boolean, onToggle: () -> Unit) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val shown = forceShow || entry.showTranslation
    val translation = entry.translations[lang.code] ?: entry.translations.values.firstOrNull()
    val tip = entry.tips[lang.code] ?: entry.tips.values.firstOrNull()
    Column(
        Modifier
            .widthIn(max = 340.dp)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp))
            .background(Palette.Card)
            .border(1.dp, Palette.Border, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = Palette.Emerald)
            if (entry.viaAi) {
                Spacer(Modifier.width(6.dp))
                Tag(s.viaAi, Palette.Cyan)
            }
            Spacer(Modifier.weight(1f))
            SpeakButton(entry.text, s.listen, size = 30)
        }
        StudyText(entry.text, Modifier.padding(top = 4.dp))
        if (translation != null) {
            Text(
                if (shown) "🙈 ${s.hideTranslation}" else "👁 ${s.translate}",
                modifier = Modifier.padding(top = 6.dp).clickable(onClick = onToggle),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.Cyan,
            )
            if (shown) Text(translation, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodySmall, color = Palette.CyanSoft)
        }
        if (tip != null) Hint(tip, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun UserBubble(entry: ChatEntry) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Text(
            entry.text,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp))
                .background(Palette.Accent)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Palette.Ink,
        )
    }
}

@Composable
private fun SuggestionChip(line: Line, onClick: () -> Unit) {
    val lang = LocalLang.current
    Column(
        Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.Card)
            .border(1.dp, Palette.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(line.text, style = MaterialTheme.typography.labelLarge, color = Palette.EmeraldSoft)
        Text(line.tr[lang], style = MaterialTheme.typography.bodySmall, color = Palette.Muted)
    }
}
