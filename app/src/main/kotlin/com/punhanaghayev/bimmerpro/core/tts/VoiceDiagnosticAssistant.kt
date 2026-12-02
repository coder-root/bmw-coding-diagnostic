package com.punhanaghayev.bimmerpro.core.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import java.util.Locale

/**
 * Hands-Free Android TextToSpeech (TTS) diagnostic & threshold alert assistant.
 */
object VoiceDiagnosticAssistant {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var lastSpokenMs = 0L

    fun speakAlert(context: Context, message: String, language: AppLanguage) {
        val now = System.currentTimeMillis()
        if (now - lastSpokenMs < 6000L) return
        lastSpokenMs = now

        val targetLocale = when (language) {
            AppLanguage.EN -> Locale.US
            AppLanguage.DE -> Locale.GERMANY
            AppLanguage.TR -> Locale.forLanguageTag("tr-TR")
            AppLanguage.AZ -> Locale.forLanguageTag("tr-TR")
            AppLanguage.RU -> Locale.forLanguageTag("ru-RU")
        }

        val engine = tts
        if (engine == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    tts?.language = targetLocale
                    tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "bmw_alert")
                }
            }
        } else if (ready) {
            runCatching {
                engine.language = targetLocale
                engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "bmw_alert")
            }
        }
    }
}
