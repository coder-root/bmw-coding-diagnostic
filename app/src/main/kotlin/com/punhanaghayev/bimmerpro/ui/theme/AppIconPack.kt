package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class AppIconPack(val id: String) {
    CLASSIC_OUTLINED("classic_outlined"),
    MODERN_FILLED("modern_filled"),
    MINIMAL_ROUNDED("minimal_rounded");

    fun localizedTitle(lang: AppLanguage): String = when (this) {
        CLASSIC_OUTLINED -> when (lang) {
            AppLanguage.TR -> "Klasik Çizgisel"
            AppLanguage.AZ -> "Klassik Xətti"
            AppLanguage.DE -> "Klassisch Kontur"
            AppLanguage.RU -> "Классические (Контур)"
            AppLanguage.EN -> "Classic Outlined"
        }
        MODERN_FILLED -> when (lang) {
            AppLanguage.TR -> "Modern Dolgulu"
            AppLanguage.AZ -> "Müasir Dolu"
            AppLanguage.DE -> "Modern Gefüllt"
            AppLanguage.RU -> "Современные (Заливка)"
            AppLanguage.EN -> "Modern Filled"
        }
        MINIMAL_ROUNDED -> when (lang) {
            AppLanguage.TR -> "Minimal Yuvarlak"
            AppLanguage.AZ -> "Minimal Dairəvi"
            AppLanguage.DE -> "Minimal Abgerundet"
            AppLanguage.RU -> "Минимал (Округлые)"
            AppLanguage.EN -> "Minimal Rounded"
        }
    }
}

val LocalAppIconPack = compositionLocalOf { AppIconPack.CLASSIC_OUTLINED }

object AppIconPackStorage {
    private const val PREFS_NAME = "bimmer_pro_settings"
    private const val KEY_ICON_PACK = "app_icon_pack"

    fun load(context: Context): AppIconPack {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ICON_PACK, AppIconPack.CLASSIC_OUTLINED.id)
        return AppIconPack.entries.firstOrNull { it.id == raw } ?: AppIconPack.CLASSIC_OUTLINED
    }

    fun save(context: Context, pack: AppIconPack) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ICON_PACK, pack.id)
            .apply()
    }
}
