package app.rozmova.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rozmova.content.Courses
import app.rozmova.content.Ranks
import app.rozmova.core.Course
import app.rozmova.core.LocalStrings
import app.rozmova.data.AppState
import app.rozmova.data.Energy
import app.rozmova.data.Reward
import app.rozmova.ui.chat.ChatScreen
import app.rozmova.ui.chat.ChatViewModel
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.LocalLang
import app.rozmova.ui.components.Pill
import app.rozmova.ui.components.ProgressBar
import app.rozmova.ui.quests.QuestsScreen
import app.rozmova.ui.quests.QuestsViewModel
import app.rozmova.ui.say.SayScreen
import app.rozmova.ui.say.SayViewModel
import app.rozmova.ui.sheets.SettingsSheetContent
import app.rozmova.ui.sheets.TodaySheetContent
import app.rozmova.ui.sheets.WordSheetContent
import app.rozmova.ui.speed.SpeedScreen
import app.rozmova.ui.speed.SpeedViewModel
import app.rozmova.ui.theme.Mono
import app.rozmova.ui.theme.Palette
import app.rozmova.ui.words.WordsScreen
import app.rozmova.ui.words.WordsViewModel
import kotlinx.coroutines.delay

class Screens(
    val course: Course,
    val chat: ChatViewModel,
    val quests: QuestsViewModel,
    val say: SayViewModel,
    val speed: SpeedViewModel,
    val words: WordsViewModel,
)

private enum class Sheet { TODAY, SETTINGS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RozmovaRoot(vm: MainViewModel, screens: Screens) {
    val state by vm.state.collectAsStateWithLifecycle()
    val tab by vm.tab.collectAsStateWithLifecycle()
    val wordSheet by vm.sheet.collectAsStateWithLifecycle()
    var sheet by rememberSaveable { mutableStateOf<Sheet?>(null) }

    Box(Modifier.fillMaxSize().background(Palette.Void)) {
        Column(Modifier.fillMaxSize()) {
            Hud(state, screens.course, vm, onToday = { sheet = Sheet.TODAY }, onSettings = { sheet = Sheet.SETTINGS })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(tab to screens, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { (current, shown) ->
                    when (current) {
                        Tab.CHAT -> ChatScreen(shown.chat)
                        Tab.QUESTS -> QuestsScreen(shown.quests)
                        Tab.SAY -> SayScreen(shown.say)
                        Tab.SPEED -> SpeedScreen(shown.speed, state.settings.energy)
                        Tab.WORDS -> WordsScreen(shown.words)
                    }
                }
            }
            BottomBar(tab, dueWords = vm.dueCount(state), onSelect = vm::select)
        }
        RewardToast(vm)
    }

    wordSheet?.let { ws ->
        ModalBottomSheet(
            onDismissRequest = vm::dismissSheet,
            sheetState = rememberExpandedSheet(),
            containerColor = Palette.Panel,
        ) {
            WordSheetContent(ws, onSave = vm::saveFromSheet, onInsert = vm::insertFromSheet)
        }
    }

    sheet?.let { current ->
        ModalBottomSheet(
            onDismissRequest = { sheet = null },
            sheetState = rememberExpandedSheet(),
            containerColor = Palette.Panel,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (current) {
                    Sheet.TODAY -> TodaySheetContent(state, vm.visibleStreak(state), vm.dueCount(state)) { vm.missionProgress(state, it) }
                    Sheet.SETTINGS -> SettingsSheetContent(vm, state)
                }
            }
        }
    }
}

@Composable
private fun Hud(state: AppState, course: Course, vm: MainViewModel, onToday: () -> Unit, onSettings: () -> Unit) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val xp = state.progress(course).xp
    val standing = Ranks.standing(xp, Courses.of(course).ranks)
    val streak = vm.visibleStreak(state)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Palette.Panel)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onToday)) {
                Text(
                    s.level(standing.level, standing.rank.title[lang]),
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressBar(standing.progress, Modifier.weight(1f), height = 6)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        standing.next?.let { s.xpOf(xp, it.minXp) } ?: s.xpMax(xp),
                        style = MaterialTheme.typography.labelSmall.merge(Mono),
                        color = Palette.Muted,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            CourseSwitcher(course, state.myCourses, onSelect = vm::switchCourse, onAdd = onSettings)
            Spacer(Modifier.width(6.dp))
            Chip("🔥 $streak", onToday)
            Spacer(Modifier.width(6.dp))
            Chip("⚙", onSettings)
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Caption("🔋 ${s.energyTitle}")
            Pill(s.energyLow, state.settings.energy == Energy.LOW, tint = Palette.Amber) { vm.setEnergy(Energy.LOW) }
            Pill(s.energyNormal, state.settings.energy == Energy.NORMAL, tint = Palette.Cyan) { vm.setEnergy(Energy.NORMAL) }
            Pill(s.energyHigh, state.settings.energy == Energy.HIGH, tint = Palette.Emerald) { vm.setEnergy(Energy.HIGH) }
        }
    }
}

/** The flag of the current course; tapping it lists the other courses. */
@Composable
private fun CourseSwitcher(current: Course, courses: List<Course>, onSelect: (Course) -> Unit, onAdd: () -> Unit) {
    val s = LocalStrings.current
    var open by remember { mutableStateOf(false) }
    Box {
        Chip(current.flag + if (courses.size > 1) " ▾" else "") { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Palette.Panel) {
            courses.forEach { course ->
                DropdownMenuItem(
                    text = { Text("${course.flag}  ${s.courseName(course)}", color = if (course == current) Palette.Emerald else Palette.Text) },
                    onClick = { open = false; onSelect(course) },
                )
            }
            DropdownMenuItem(
                text = { Text("➕  ${s.addCourse}", color = Palette.Amber) },
                onClick = { open = false; onAdd() },
            )
        }
    }
}

@Composable
private fun Chip(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text,
        modifier = Modifier
            .clip(shape)
            .background(Palette.Card)
            .border(1.dp, Palette.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelLarge,
        color = Palette.Text,
    )
}

@Composable
private fun BottomBar(current: Tab, dueWords: Int, onSelect: (Tab) -> Unit) {
    val s = LocalStrings.current
    NavigationBar(containerColor = Palette.Panel, tonalElevation = 0.dp) {
        Tab.entries.forEach { tab ->
            val label = when (tab) {
                Tab.CHAT -> s.navChat
                Tab.QUESTS -> s.navQuests
                Tab.SAY -> s.navSay
                Tab.SPEED -> s.navSpeed
                Tab.WORDS -> s.navWords
            }
            NavigationBarItem(
                selected = tab == current,
                onClick = { onSelect(tab) },
                icon = {
                    val badge = if (tab == Tab.WORDS && dueWords > 0) " ·$dueWords" else ""
                    Text(tab.emoji + badge, style = MaterialTheme.typography.titleMedium)
                },
                label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = Palette.Emerald,
                    unselectedTextColor = Palette.Muted,
                    indicatorColor = Palette.Emerald.copy(alpha = 0.18f),
                ),
            )
        }
    }
}

@Composable
private fun RewardToast(vm: MainViewModel) {
    val lang = LocalLang.current
    var current by remember { mutableStateOf<Reward?>(null) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        vm.rewards.collect { reward ->
            vm.playReward()
            current = reward
            visible = true
            delay(1_600)
            visible = false
        }
    }
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), contentAlignment = Alignment.TopCenter) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
        ) {
            current?.let { r ->
                Text(
                    "+${r.xp} XP • ${r.reason[lang]}",
                    modifier = Modifier
                        .padding(top = 112.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Palette.Accent)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.Ink,
                )
            }
        }
    }
}

/** Sheets open fully: they are short, and a half-open state only adds a drag. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberExpandedSheet(): SheetState =
    rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
