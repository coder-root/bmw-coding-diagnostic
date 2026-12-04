package com.punhanaghayev.bimmerpro.core.ai

import android.content.Context
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiDiagnosticAssistant {

    private const val PREFS_NAME = "bimmer_pro_prefs"
    private const val KEY_API = "gemini_api_key"
    private const val KEY_AI_ENABLED = "gemini_ai_enabled"
    private const val KEY_MODEL = "gemini_model_name"
    private const val KEY_AI_CONSENT = "gemini_ai_consent"
    const val DEFAULT_MODEL = "gemini-2.0-flash"

    fun getModel(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MODEL, DEFAULT_MODEL)
            ?.trim()
            .orEmpty()
            .ifBlank { DEFAULT_MODEL }

    fun setModel(context: Context, model: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODEL, model.trim().ifBlank { DEFAULT_MODEL })
            .apply()
    }

    fun hasUserConsent(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AI_CONSENT, false)

    fun setUserConsent(context: Context, granted: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AI_CONSENT, granted)
            .apply()
    }

    fun isAiEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AI_ENABLED, true)

    fun setAiEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AI_ENABLED, enabled)
            .apply()
    }

    fun getApiKey(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_API, "")
            ?.trim()
            .orEmpty()

    fun setApiKey(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_API, key.trim())
            .apply()
    }

    suspend fun analyzeDtc(
        context: Context,
        profile: VehicleProfile,
        dtc: DtcFault,
        language: AppLanguage
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = getApiKey(context)
            require(apiKey.isNotBlank()) {
                when (language) {
                    AppLanguage.TR -> "Settings ekranından ücretsiz Gemini API Key girin."
                    AppLanguage.AZ -> "Settings bölməsindən pulsuz Gemini API Key daxil edin."
                    AppLanguage.DE -> "Bitte geben Sie in den Einstellungen einen Gemini API-Schlüssel ein."
                    AppLanguage.RU -> "Введите бесплатный Gemini API Key в настройках."
                    AppLanguage.EN -> "Please enter your free Gemini API Key in Settings."
                }
            }

            val langName = when (language) {
                AppLanguage.TR -> "Turkish"
                AppLanguage.AZ -> "Azerbaijani"
                AppLanguage.DE -> "German"
                AppLanguage.RU -> "Russian"
                AppLanguage.EN -> "English"
            }

            val ff = dtc.freezeFrame
            val ffText = "Mileage=${ff.mileageKm}km, Voltage=${ff.batteryVoltage}V, Coolant=${ff.coolantTempC}C, RPM=${ff.engineRpm}, Occurrences=${ff.occurrenceCount}"

            val prompt = """
                You are a master BMW ISTA+ diagnostic technician. Reply strictly in $langName.
                Vehicle: BMW ${profile.modelDisplayName} (${profile.chassis.code}, Engine: ${profile.engineCode}, I-Level: ${profile.iLevel}, Odometer: ${profile.odometerKm} km)
                ECU: ${dtc.ecuName}
                DTC Code: ${dtc.code}
                Description: ${dtc.title}
                Freeze Frame: $ffText
                
                Provide a concise, actionable answer with exactly 3 numbered sections:
                1. Top 3 Most Likely Root Causes
                2. Multimeter / ISTA+ Check Steps
                3. Estimated Part / Labor Risk
            """.trimIndent()

            val bodyJson = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
            }

            val modelName = getModel(context)
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
                connectTimeout = 15000
                readTimeout = 20000
                doOutput = true
            }
            conn.outputStream.use { os ->
                os.write(bodyJson.toString().toByteArray(Charsets.UTF_8))
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val respText = stream.bufferedReader(Charsets.UTF_8).readText()
            if (code !in 200..299) {
                error("Gemini API HTTP $code: ${respText.take(180)}")
            }

            val root = JSONObject(respText)
            val candidates = root.optJSONArray("candidates") ?: error("No AI candidates returned")
            val first = candidates.getJSONObject(0)
            val parts = first.getJSONObject("content").getJSONArray("parts")
            parts.getJSONObject(0).getString("text").trim()
        }
    }
}
