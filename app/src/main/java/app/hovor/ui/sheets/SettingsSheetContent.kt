package app.hovor.ui.sheets

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.hovor.ai.AiProvider
import app.hovor.core.Lang
import app.hovor.core.LocalStrings
import app.hovor.data.AppState
import app.hovor.speech.SlovakVoice
import app.hovor.ui.MainViewModel
import app.hovor.ui.components.Caption
import app.hovor.ui.components.Field
import app.hovor.ui.components.GlassCard
import app.hovor.ui.components.Hint
import app.hovor.ui.components.Pill
import app.hovor.ui.components.SectionTitle
import app.hovor.ui.components.SoftButton
import app.hovor.ui.theme.Palette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSheetContent(vm: MainViewModel, state: AppState) {
    val s = LocalStrings.current
    val settings = state.settings
    val voice by vm.voiceStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(s.settingsTitle, style = MaterialTheme.typography.headlineSmall)

        GlassCard {
            SectionTitle("🌐 ${s.languageTitle}")
            Caption(s.languageBody, Modifier.padding(top = 2.dp, bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Lang.entries.forEach { lang ->
                    Pill("${lang.flag} ${lang.nativeName}", selected = settings.lang == lang.code) { vm.setLang(lang) }
                }
            }
        }

        AiSection(vm, settings.provider)

        GlassCard {
            SectionTitle("🔊 ${s.voiceTitle}")
            val (label, color) = when (voice) {
                SlovakVoice.Status.READY -> "✅ ${s.voiceReady}" to Palette.Emerald
                SlovakVoice.Status.NO_SLOVAK_VOICE -> "⚠ ${s.voiceMissing}" to Palette.Amber
                SlovakVoice.Status.UNAVAILABLE -> "⚠ ${s.voiceUnavailable}" to Palette.Rose
                SlovakVoice.Status.STARTING -> "…" to Palette.Muted
            }
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Caption(label, Modifier.weight(1f), color)
                if (voice != SlovakVoice.Status.READY) {
                    SoftButton(s.installVoice, {
                        try {
                            context.startActivity(vm.installVoiceIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: android.content.ActivityNotFoundException) {
                        }
                    }, tint = Palette.Amber)
                }
            }
            val rate = rememberSliderState(settings.speechRate, 7, 0.5f..1.3f)
            Caption("${s.speechRate}: ${"%.1f".format(rate.value)}×", Modifier.padding(top = 10.dp))
            Slider(
                state = rate,
                onValueChange = { rate.value = it },
                onValueChangeFinished = { vm.setSpeechRate(Math.round(rate.value * 10) / 10f) },
                colors = SliderDefaults.colors(thumbColor = Palette.Emerald, activeTrackColor = Palette.Emerald),
            )
            ToggleRow(s.autoSpeak, settings.autoSpeak, vm::setAutoSpeak)
            ToggleRow(s.soundEffects, settings.sound, vm::setSound)
        }

        SoftButton("🗑 ${s.resetProgress}", { confirmReset = true }, Modifier.fillMaxWidth(), Palette.Rose)
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(s.resetConfirmTitle) },
            text = { Text(s.resetConfirmBody) },
            confirmButton = {
                TextButton(onClick = { vm.resetProgress(); confirmReset = false }) { Text(s.confirm, color = Palette.Rose) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(s.cancel) } },
            containerColor = Palette.Panel,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiSection(vm: MainViewModel, providerId: String?) {
    val s = LocalStrings.current
    val uri = LocalUriHandler.current
    val provider = AiProvider.byId(providerId)
    val ui by vm.provider.collectAsStateWithLifecycle()

    GlassCard(accent = if (provider != null) Palette.Cyan else null) {
        SectionTitle("🤖 ${s.aiTitle}")
        Caption(s.aiBody, Modifier.padding(top = 2.dp, bottom = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill(s.aiOffline, selected = provider == null, tint = Palette.Muted) { vm.selectProvider(null) }
            AiProvider.entries.forEach { p ->
                Pill(p.title, selected = p == provider, tint = Palette.Cyan) { vm.selectProvider(p) }
            }
        }
        if (provider == null) return@GlassCard

        var key by remember(provider) { mutableStateOf("") }
        var model by remember(provider) { mutableStateOf(vm.modelFor(provider)) }
        val hasKey = vm.hasKey(provider) || ui.success

        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption(if (hasKey) "🔑 ${s.apiKeySaved}" else s.apiKey, color = if (hasKey) Palette.Emerald else Palette.Muted)
            Field(
                value = key,
                onValueChange = { key = it },
                placeholder = if (hasKey) "••••••••" else provider.keyHint,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Caption(s.model)
            Field(
                value = model,
                onValueChange = { model = it; vm.setModel(provider, it) },
                placeholder = provider.defaultModel,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            if (ui.models.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ui.models.take(24).forEach { m ->
                        Pill(m, selected = m == model, tint = Palette.Cyan) { model = m; vm.setModel(provider, m) }
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftButton(
                    if (ui.testing) s.testing else "⚡ ${s.testConnection}",
                    { vm.saveKey(provider, key); vm.testProvider(provider, key, s.testFailed, s.testOk); key = "" },
                    enabled = !ui.testing && (key.isNotBlank() || hasKey),
                    tint = Palette.Emerald,
                )
                SoftButton(
                    "📋 ${s.loadModels}",
                    { vm.loadModels(provider, key, s.testFailed) },
                    enabled = !ui.testing && (key.isNotBlank() || hasKey),
                )
                SoftButton("🔗 ${s.getKey}", { uri.openUri(provider.consoleUrl) }, tint = Palette.Amber)
                if (hasKey) SoftButton(s.delete, { vm.clearKey(provider); key = "" }, tint = Palette.Rose)
            }
            ui.result?.let { Caption(it, color = if (ui.success) Palette.Emerald else Palette.Rose) }
            Hint(s.keyPrivacy)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Palette.Emerald, checkedThumbColor = Palette.Ink),
        )
    }
}
