package app.hovor.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.hovor.core.LocalStrings
import app.hovor.data.AppState
import app.hovor.data.Mission
import app.hovor.ui.components.Caption
import app.hovor.ui.components.GlassCard
import app.hovor.ui.components.LocalLang
import app.hovor.ui.components.ProgressBar
import app.hovor.ui.components.SectionTitle
import app.hovor.ui.components.Tag
import app.hovor.ui.theme.Palette

@Composable
fun TodaySheetContent(
    state: AppState,
    streak: Int,
    due: Int,
    progress: (Mission) -> Int,
) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(s.todayTitle, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(Modifier.weight(1f), accent = Palette.Amber) {
                Text("🔥 ${s.streakDays(streak)}", style = MaterialTheme.typography.titleSmall, color = Palette.Amber)
                Caption(s.bestStreak(state.bestStreak))
            }
            GlassCard(Modifier.weight(1f), accent = Palette.Emerald) {
                Text(s.xpToday(state.daily.xp), style = MaterialTheme.typography.titleSmall, color = Palette.Emerald)
                Caption(s.dueToday(due))
            }
        }
        SectionTitle("🎯 ${s.missionsTitle}")
        Mission.entries.forEach { mission ->
            val value = progress(mission).coerceAtMost(mission.target)
            val done = mission.name in state.daily.claimed
            GlassCard(accent = if (done) Palette.Emerald else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (if (done) "✅ " else "") + mission.label[lang],
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Tag("+${mission.xp} XP", if (done) Palette.Emerald else Palette.Amber)
                }
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProgressBar(value / mission.target.toFloat(), Modifier.weight(1f), height = 6)
                    Caption("  $value/${mission.target}")
                }
            }
        }
    }
}
