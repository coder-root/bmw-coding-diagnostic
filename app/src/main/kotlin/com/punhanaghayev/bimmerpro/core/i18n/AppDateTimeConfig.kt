package com.punhanaghayev.bimmerpro.core.i18n

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DateFormatPattern(val label: String, val pattern: String) {
    DD_MM_YYYY("DD.MM.YYYY", "dd.MM.yyyy"),
    MM_DD_YYYY("MM/DD/YYYY", "MM/dd/yyyy"),
    YYYY_MM_DD("YYYY-MM-DD", "yyyy-MM-dd")
}

enum class TimeFormatPattern(val labelEn: String, val pattern: String) {
    HOUR_24("24-Hour (14:30)", "HH:mm"),
    HOUR_12("12-Hour AM/PM (02:30 PM)", "hh:mm a");

    fun localizedLabel(language: AppLanguage): String = when (this) {
        HOUR_24 -> when (language) {
            AppLanguage.EN -> "24-Hour (14:30)"
            AppLanguage.DE -> "24-Stunden (14:30)"
            AppLanguage.AZ -> "24 Saat (14:30)"
            AppLanguage.RU -> "24 часа (14:30)"
            AppLanguage.TR -> "24 Saat (14:30)"
        }
        HOUR_12 -> when (language) {
            AppLanguage.EN -> "12-Hour AM/PM (02:30 PM)"
            AppLanguage.DE -> "12-Stunden AM/PM"
            AppLanguage.AZ -> "12 Saat AM/PM"
            AppLanguage.RU -> "12 часов AM/PM"
            AppLanguage.TR -> "12 Saat AM/PM"
        }
    }
}

data class AppDateTimeSettings(
    val datePattern: DateFormatPattern = DateFormatPattern.DD_MM_YYYY,
    val timePattern: TimeFormatPattern = TimeFormatPattern.HOUR_24
) {
    fun formatDate(date: Date = Date()): String =
        SimpleDateFormat(datePattern.pattern, Locale.US).format(date)

    fun formatTime(date: Date = Date(), withSeconds: Boolean = false): String {
        val pat = if (withSeconds) {
            if (timePattern == TimeFormatPattern.HOUR_24) "HH:mm:ss" else "hh:mm:ss a"
        } else {
            timePattern.pattern
        }
        return SimpleDateFormat(pat, Locale.US).format(date)
    }

    fun formatDateTime(date: Date = Date()): String =
        "${formatDate(date)} ${formatTime(date)}"

    fun formatDateString(raw: String): String {
        val trimmed = raw.trim()
        val parsers = listOf("yyyy-MM-dd", "dd.MM.yyyy", "MM/dd/yyyy", "dd/MM/yyyy")
        for (p in parsers) {
            val parsed = runCatching {
                SimpleDateFormat(p, Locale.US).apply { isLenient = false }.parse(trimmed)
            }.getOrNull()
            if (parsed != null) return formatDate(parsed)
        }
        return trimmed
    }
}

val LocalDateTimeSettings = compositionLocalOf { AppDateTimeSettings() }
val LocalDateTimeSettingsUpdater = compositionLocalOf<(AppDateTimeSettings) -> Unit> { {} }

object DateTimeSettingsStorage {
    private const val PREFS = "bimmer_pro_settings"
    private const val KEY_DATE = "date_format_pattern"
    private const val KEY_TIME = "time_format_pattern"

    fun load(context: Context): AppDateTimeSettings {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dName = sp.getString(KEY_DATE, DateFormatPattern.DD_MM_YYYY.name)
        val tName = sp.getString(KEY_TIME, TimeFormatPattern.HOUR_24.name)
        val d = runCatching { DateFormatPattern.valueOf(dName ?: "") }.getOrDefault(DateFormatPattern.DD_MM_YYYY)
        val t = runCatching { TimeFormatPattern.valueOf(tName ?: "") }.getOrDefault(TimeFormatPattern.HOUR_24)
        return AppDateTimeSettings(d, t)
    }

    fun save(context: Context, settings: AppDateTimeSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DATE, settings.datePattern.name)
            .putString(KEY_TIME, settings.timePattern.name)
            .apply()
    }
}
