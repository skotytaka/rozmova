package app.rozmova.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.rozmova.core.LocalStrings
import app.rozmova.engine.Lexicon
import app.rozmova.ui.WordSheet
import app.rozmova.ui.components.Caption
import app.rozmova.ui.components.Hint
import app.rozmova.ui.components.PrimaryButton
import app.rozmova.ui.components.SoftButton
import app.rozmova.ui.components.SpeakButton
import app.rozmova.ui.components.Tag
import app.rozmova.ui.theme.Palette

@Composable
fun WordSheetContent(sheet: WordSheet, onSave: () -> Unit, onInsert: () -> Unit) {
    val s = LocalStrings.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(sheet.word, style = MaterialTheme.typography.headlineSmall, color = Palette.EmeraldSoft)
                val lemma = sheet.lemma
                if (lemma != null && sheet.formKind != null) {
                    Caption(if (sheet.formKind == Lexicon.Kind.STEM) s.guessedForm(lemma) else s.formOf(lemma))
                }
            }
            SpeakButton(sheet.word, s.listen, size = 40)
        }

        if (sheet.loading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(Modifier.padding(4.dp), color = Palette.Cyan, strokeWidth = 2.dp)
                Caption(s.askingAi)
            }
        }

        sheet.meaning?.let { meaning ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Caption(s.meaning, color = Palette.Faint)
                sheet.register?.let { Tag(s.registerNames[it].orEmpty(), Palette.Cyan) }
                if (sheet.viaAi) Tag(s.aiBadge, Palette.Amber)
            }
            Text(meaning, style = MaterialTheme.typography.titleMedium, color = Palette.Text)
        }
        sheet.usage?.let {
            Caption(s.usage, color = Palette.Faint)
            Caption(it, color = Palette.Text)
        }
        sheet.example?.let {
            Caption(s.example, color = Palette.Faint)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(it, style = MaterialTheme.typography.bodyLarge, color = Palette.EmeraldSoft, modifier = Modifier.weight(1f))
                SpeakButton(it, s.listen, size = 30)
            }
        }
        if (sheet.notFound) Hint(s.notInDictionary)

        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftButton(s.insertInChat, onInsert, Modifier.weight(1f), Palette.Cyan)
            PrimaryButton(
                if (sheet.saved) "✓ ${s.saved}" else "⭐ ${s.saveWord}",
                onSave,
                Modifier.weight(1f),
                enabled = !sheet.saved && !sheet.loading && sheet.meaning != null,
            )
        }
    }
}
