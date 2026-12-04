package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class UiLayoutStyle(val code: String) {
    FRAMED("framed"),
    BORDERLESS("borderless");

    fun localizedTitle(language: AppLanguage): String = when (this) {
        FRAMED -> when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Classic Framed"
            AppLanguage.AZ -> "Klassik Çərçivəli"
            AppLanguage.RU -> "Классический (Карточки)"
            AppLanguage.TR -> "Klasik Çerçeveli"
        }
        BORDERLESS -> when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Modern Borderless"
            AppLanguage.AZ -> "Müasir Çərçivəsiz"
            AppLanguage.RU -> "Современный (Без рамок)"
            AppLanguage.TR -> "Modern Çerçevesiz"
        }
    }

    fun localizedSubtitle(language: AppLanguage): String = when (this) {
        FRAMED -> when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Structured cards with borders"
            AppLanguage.AZ -> "Kənarlıqlı kart görünüşü"
            AppLanguage.RU -> "Блоки с рамками и отступами"
            AppLanguage.TR -> "Kenarlıklı klasik kart görünümü"
        }
        BORDERLESS -> when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Edge-to-edge flat layout (+30% space)"
            AppLanguage.AZ -> "Geniş ekranlı düz dizayn (+30% yer)"
            AppLanguage.RU -> "Плоский интерфейс (+30% пространства)"
            AppLanguage.TR -> "Çerçevesiz geniş tasarım (+%30 alan)"
        }
    }

    companion object {
        fun fromCode(code: String?): UiLayoutStyle =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BORDERLESS
    }
}

val LocalUiLayoutStyle = compositionLocalOf { UiLayoutStyle.BORDERLESS }

object UiLayoutStorage {
    private const val PREFS_NAME = "bmw_expert_pro_prefs"
    private const val KEY_LAYOUT_STYLE = "ui_layout_style"

    fun load(context: Context): UiLayoutStyle {
        val code = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAYOUT_STYLE, UiLayoutStyle.BORDERLESS.code)
        return UiLayoutStyle.fromCode(code)
    }

    fun save(context: Context, style: UiLayoutStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAYOUT_STYLE, style.code)
            .apply()
    }
}

val LocalDefaultPanelsExpanded = androidx.compose.runtime.compositionLocalOf { false }

object PanelDefaultStorage {
    private const val PREFS_NAME = "bmw_expert_pro_prefs"
    private const val KEY_DEFAULT_EXPANDED = "default_panels_expanded"

    fun load(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DEFAULT_EXPANDED, false)

    fun save(context: Context, expanded: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DEFAULT_EXPANDED, expanded)
            .apply()
    }
}

@Composable
fun adaptiveBorder(
    color: Color = LocalThemeStyle.current.outline,
    width: Dp = 1.dp
): BorderStroke? = if (LocalUiLayoutStyle.current == UiLayoutStyle.FRAMED) BorderStroke(width, color) else null

@Composable
fun adaptiveCardContainer(
    framedColor: Color = LocalThemeStyle.current.card
): Color = if (LocalUiLayoutStyle.current == UiLayoutStyle.FRAMED) framedColor else Color.Transparent

@Composable
fun adaptiveCardShape(radius: Dp = 14.dp): Shape =
    if (LocalUiLayoutStyle.current == UiLayoutStyle.FRAMED) RoundedCornerShape(radius) else RectangleShape

@Composable
fun adaptiveListPadding(): PaddingValues =
    if (LocalUiLayoutStyle.current == UiLayoutStyle.FRAMED) {
        PaddingValues(16.dp)
    } else {
        PaddingValues(horizontal = 6.dp, vertical = 10.dp)
    }
