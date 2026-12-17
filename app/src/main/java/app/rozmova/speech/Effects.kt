package app.rozmova.speech

import android.media.AudioManager
import android.media.ToneGenerator

/** Short feedback beeps, the native counterpart of the web app's synth tones. */
class Effects {

    private val tones: ToneGenerator? = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 35) }.getOrNull()

    var enabled = true

    fun reward() = play(ToneGenerator.TONE_PROP_ACK, 120)

    fun success() = play(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)

    fun miss() = play(ToneGenerator.TONE_PROP_NACK, 120)

    private fun play(tone: Int, durationMs: Int) {
        if (enabled) tones?.startTone(tone, durationMs)
    }
}
