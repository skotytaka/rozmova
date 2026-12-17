package app.rozmova.speech

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Wraps the system text-to-speech engine, speaking the language of the active course. */
class Voice(private val context: Context) {

    enum class Status { STARTING, READY, NO_VOICE, UNAVAILABLE }

    private val _status = MutableStateFlow(Status.STARTING)
    val status: StateFlow<Status> = _status.asStateFlow()

    private var rate = 0.9f
    private var locale: Locale = Locale.forLanguageTag("sk-SK")
    private var connected = false
    private var tts: TextToSpeech? = null

    init {
        connect()
    }

    private fun connect() {
        connected = false
        tts = TextToSpeech(context.applicationContext) { result ->
            connected = result == TextToSpeech.SUCCESS
            _status.value = if (connected) applyLocale() else Status.UNAVAILABLE
        }
    }

    private fun applyLocale(): Status {
        val engine = tts ?: return Status.UNAVAILABLE
        return when (engine.setLanguage(locale)) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> Status.NO_VOICE
            else -> Status.READY
        }
    }

    fun setLocale(value: Locale) {
        if (value == locale) return
        locale = value
        if (connected) _status.value = applyLocale()
    }

    fun setRate(value: Float) {
        rate = value.coerceIn(0.5f, 1.5f)
    }

    fun speak(text: String) {
        val engine = tts ?: return
        if (_status.value != Status.READY) return
        engine.setSpeechRate(rate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun stop() {
        tts?.stop()
    }

    /** Re-checks after the user installs voice data and returns to the app. */
    fun recheck() {
        if (_status.value == Status.NO_VOICE) _status.value = applyLocale()
        if (_status.value == Status.UNAVAILABLE) {
            tts?.shutdown()
            connect()
        }
    }

    fun installVoiceIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
