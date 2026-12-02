package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class AppDesignMode {
    DESIGN_BMW,
    DESIGN_GLOBAL;

    fun localizedTitle(lang: AppLanguage): String = when (this) {
        DESIGN_BMW -> "Design BMW"
        DESIGN_GLOBAL -> "Design Global"
    }

    fun localizedSubtitle(lang: AppLanguage): String = when (this) {
        DESIGN_BMW -> when (lang) {
            AppLanguage.TR -> "M-Sport / ISTA+ 5 Sekmeli Klasik Arayüz"
            AppLanguage.AZ -> "M-Sport / ISTA+ 5 Bölməli Klassik İnterfeys"
            AppLanguage.DE -> "M-Sport / ISTA+ 5-Tab Klassik-Design"
            AppLanguage.RU -> "Классический 5-вкладочный интерфейс BMW"
            AppLanguage.EN -> "M-Sport / ISTA+ 5-Tab Classic Interface"
        }
        DESIGN_GLOBAL -> when (lang) {
            AppLanguage.TR -> "Modern OLED 4 Sekmeli Akıcı Arayüz"
            AppLanguage.AZ -> "Müasir OLED 4 Bölməli Axıcı İnterfeys"
            AppLanguage.DE -> "Modernes OLED 4-Tab-Design"
            AppLanguage.RU -> "Современный плавный OLED-интерфейс (4 вкладки)"
            AppLanguage.EN -> "Modern OLED 4-Tab Sleek Interface"
        }
    }
}

val LocalAppDesignMode = androidx.compose.runtime.compositionLocalOf { AppDesignMode.DESIGN_BMW }

object AppDesignStorage {
    private const val PREFS_NAME = "bimmer_pro_settings"
    private const val KEY_DESIGN_MODE = "app_design_mode"

    fun load(context: Context): AppDesignMode {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DESIGN_MODE, AppDesignMode.DESIGN_BMW.name)
        return AppDesignMode.entries.firstOrNull { it.name == raw } ?: AppDesignMode.DESIGN_BMW
    }

    fun save(context: Context, mode: AppDesignMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DESIGN_MODE, mode.name)
            .apply()
    }
}
