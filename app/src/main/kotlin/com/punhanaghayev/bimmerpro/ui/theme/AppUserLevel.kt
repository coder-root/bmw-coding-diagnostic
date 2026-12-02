package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

/**
 * 3-Tier Information Architecture:
 * - BASIC: Core 4-5 cards (Connection, Quick Scan, Live Gauges, Service Reset).
 * - EXPERT: Full diagnostics, Coding presets, FDL, Scope & Logs.
 * - WORKSHOP: All engineering tools (E-Sys TAL/SVT, CAN Sniffer, Packet Inspector, Black-Box).
 */
enum class AppUserLevel(val id: String) {
    BASIC("basic"),
    EXPERT("expert"),
    WORKSHOP("workshop");

    fun localizedTitle(lang: AppLanguage): String = when (this) {
        BASIC -> when (lang) {
            AppLanguage.TR -> "Temel"
            AppLanguage.AZ -> "Əsas"
            AppLanguage.DE -> "Basis"
            AppLanguage.RU -> "Базовый"
            AppLanguage.EN -> "Basic"
        }
        EXPERT -> when (lang) {
            AppLanguage.TR -> "Uzman"
            AppLanguage.AZ -> "Ekspert"
            AppLanguage.DE -> "Experte"
            AppLanguage.RU -> "Эксперт"
            AppLanguage.EN -> "Expert"
        }
        WORKSHOP -> when (lang) {
            AppLanguage.TR -> "Atölye"
            AppLanguage.AZ -> "Servis"
            AppLanguage.DE -> "Werkstatt"
            AppLanguage.RU -> "Сервис"
            AppLanguage.EN -> "Workshop"
        }
    }
}

val LocalAppUserLevel = compositionLocalOf { AppUserLevel.EXPERT }

object AppUserLevelStorage {
    private const val PREFS_NAME = "bimmer_pro_settings"
    private const val KEY_LEVEL = "app_user_level"

    fun load(context: Context): AppUserLevel {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LEVEL, AppUserLevel.EXPERT.id)
        return AppUserLevel.entries.firstOrNull { it.id == raw } ?: AppUserLevel.EXPERT
    }

    fun save(context: Context, level: AppUserLevel) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LEVEL, level.id)
            .apply()
    }
}
