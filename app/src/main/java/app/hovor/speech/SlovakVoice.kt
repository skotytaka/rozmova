package app.hovor.speech

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Wraps the system text-to-speech engine with a Slovak voice. */
class SlovakVoice(private val context: Context) {

    enum class Status { STARTING, READY, NO_SLOVAK_VOICE, UNAVAILABLE }

    private val _status = MutableStateFlow(Status.STARTING)
    val status: StateFlow<Status> = _status.asStateFlow()

    private var rate = 0.9f
    private var tts: TextToSpeech? = null

    init {
        connect()
    }

    private fun connect() {
        tts = TextToSpeech(context.applicationContext) { result ->
            _status.value = if (result != TextToSpeech.SUCCESS) Status.UNAVAILABLE else applySlovak()
        }
    }

    private fun applySlovak(): Status {
        val engine = tts ?: return Status.UNAVAILABLE
        return when (engine.setLanguage(SLOVAK)) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> Status.NO_SLOVAK_VOICE
            else -> Status.READY
        }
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
        if (_status.value == Status.NO_SLOVAK_VOICE) _status.value = applySlovak()
        if (_status.value == Status.UNAVAILABLE) {
            tts?.shutdown()
            connect()
        }
    }

    fun installVoiceIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    companion object {
        val SLOVAK: Locale = Locale.forLanguageTag("sk-SK")
    }
}
