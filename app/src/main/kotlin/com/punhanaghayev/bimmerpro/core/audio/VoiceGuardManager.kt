package com.punhanaghayev.bimmerpro.core.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import java.util.Locale

/**
 * Hands-free Voice Guard for critical driving thresholds:
 * - Coolant > 108°C
 * - Engine Oil > 125°C
 * - Timing Knock Retard < -3.0°
 * - DPF Active Regeneration started
 */
class VoiceGuardManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val lastAlertTimes = mutableMapOf<String, Long>()
    private val cooldownMs = 20_000L

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = (status == TextToSpeech.SUCCESS)
            }
        }
    }

    fun checkAndAlert(
        coolantC: Double?,
        oilTempC: Double?,
        timingCorrDeg: Double?,
        dpfRegenActive: Boolean,
        language: AppLanguage,
        onLockBlackBox: (String) -> Unit
    ) {
        val now = System.currentTimeMillis()
        if (coolantC != null && coolantC > 108.0 && canAlert("coolant", now)) {
            val msg = when (language) {
                AppLanguage.TR -> "Dikkat! Motor suyu sıcaklığı ${coolantC.toInt()} derece."
                AppLanguage.AZ -> "Diqqət! Soyutma suyu ${coolantC.toInt()} dərəcədir."
                AppLanguage.DE -> "Achtung! Kühlmitteltemperatur ${coolantC.toInt()} Grad."
                AppLanguage.RU -> "Внимание! Температура охлаждающей жидкости ${coolantC.toInt()} градусов."
                AppLanguage.EN -> "Warning! Coolant temperature ${coolantC.toInt()} degrees."
            }
            speak(msg, language)
            onLockBlackBox("Coolant ${coolantC.toInt()}°C")
        } else if (oilTempC != null && oilTempC > 125.0 && canAlert("oil", now)) {
            val msg = when (language) {
                AppLanguage.TR -> "Dikkat! Motor yağ sıcaklığı ${oilTempC.toInt()} derece."
                AppLanguage.AZ -> "Diqqət! Yağ temperaturu ${oilTempC.toInt()} dərəcədir."
                AppLanguage.DE -> "Achtung! Motoröltemperatur ${oilTempC.toInt()} Grad."
                AppLanguage.RU -> "Внимание! Температура масла ${oilTempC.toInt()} градусов."
                AppLanguage.EN -> "Warning! Engine oil temperature ${oilTempC.toInt()} degrees."
            }
            speak(msg, language)
            onLockBlackBox("Oil Temp ${oilTempC.toInt()}°C")
        } else if (timingCorrDeg != null && timingCorrDeg < -3.0 && canAlert("knock", now)) {
            val msg = when (language) {
                AppLanguage.TR -> "Vuruntu uyarısı! Ateşleme çekilmesi algılandı."
                AppLanguage.AZ -> "Detonasiya xəbərdarlığı! Alışma korreksiyası."
                AppLanguage.DE -> "Klopferkennung! Zündwinkelrücknahme aktiv."
                AppLanguage.RU -> "Внимание! Обнаружен откат зажигания по детонации."
                AppLanguage.EN -> "Knock warning! Ignition timing pull detected."
            }
            speak(msg, language)
            onLockBlackBox("Knock Retard ${"%.1f".format(timingCorrDeg)}°")
        } else if (dpfRegenActive && canAlert("dpf", now)) {
            val msg = when (language) {
                AppLanguage.TR -> "Bilgi: DPF aktif rejenerasyonu başladı."
                AppLanguage.AZ -> "Məlumat: DPF aktiv regenerasiyası başladı."
                AppLanguage.DE -> "Hinweis: DPF-Regeneration gestartet."
                AppLanguage.RU -> "Инфо: запущена активная регенерация сажевого фильтра."
                AppLanguage.EN -> "Notice: Active DPF regeneration started."
            }
            speak(msg, language)
        }
    }

    private fun canAlert(key: String, now: Long): Boolean {
        val last = lastAlertTimes[key] ?: 0L
        if (now - last < cooldownMs) return false
        lastAlertTimes[key] = now
        return true
    }

    private fun speak(text: String, language: AppLanguage) {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
        }
        if (ttsReady) {
            runCatching {
                val loc = when (language) {
                    AppLanguage.TR, AppLanguage.AZ -> Locale("tr", "TR")
                    AppLanguage.DE -> Locale.GERMAN
                    AppLanguage.RU -> Locale("ru", "RU")
                    AppLanguage.EN -> Locale.US
                }
                tts?.language = loc
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_guard")
            }
        }
    }

    fun shutdown() {
        runCatching { tts?.stop(); tts?.shutdown() }
    }
}
