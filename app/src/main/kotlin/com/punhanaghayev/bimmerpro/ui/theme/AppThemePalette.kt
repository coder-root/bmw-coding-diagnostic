package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val outline: Color,
    val primary: Color,
    val primaryBright: Color,
    val accentRed: Color,
    val textPrimary: Color,
    val textSecondary: Color
) {
    BMW_M_TRICOLOR(
        id = "bmw_m_tricolor",
        displayName = "BMW M Tricolor Pro",
        isDark = true,
        bg = Color(0xFF06080D),
        surface = Color(0xFF0B0F18),
        card = Color(0xFF101624),
        cardElevated = Color(0xFF172034),
        outline = Color(0xFF243554),
        primary = Color(0xFF1C69D4),
        primaryBright = Color(0xFF00B4FF),
        accentRed = Color(0xFFE7222E),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    ),
    BMW_COCKPIT_ORANGE(
        id = "bmw_cockpit_orange",
        displayName = "BMW Classic Orange & Black",
        isDark = true,
        bg = Color(0xFF080604),
        surface = Color(0xFF110C08),
        card = Color(0xFF19120C),
        cardElevated = Color(0xFF261A10),
        outline = Color(0xFF4A311C),
        primary = Color(0xFFFF6A00),
        primaryBright = Color(0xFFFF952B),
        accentRed = Color(0xFFE7222E),
        textPrimary = Color(0xFFFFF8F1),
        textSecondary = Color(0xFFC2AE9B)
    ),
    BMW_M_COMPETITION_RED(
        id = "bmw_m_competition_red",
        displayName = "BMW M Competition (Red & Neon)",
        isDark = true,
        bg = Color(0xFF090406),
        surface = Color(0xFF13080B),
        card = Color(0xFF1C0C11),
        cardElevated = Color(0xFF291119),
        outline = Color(0xFF52202E),
        primary = Color(0xFFE7222E),
        primaryBright = Color(0xFFFF5E3A),
        accentRed = Color(0xFF00A8E8),
        textPrimary = Color(0xFFFFF5F6),
        textSecondary = Color(0xFFD1A9B0)
    ),
    IPERFORMANCE_CYAN(
        id = "iperformance",
        displayName = "BMW iPerformance Electric Cyan",
        isDark = true,
        bg = Color(0xFF050B12),
        surface = Color(0xFF0A1422),
        card = Color(0xFF0F1D30),
        cardElevated = Color(0xFF162942),
        outline = Color(0xFF1E4068),
        primary = Color(0xFF0099FF),
        primaryBright = Color(0xFF00E5FF),
        accentRed = Color(0xFFFF3B5C),
        textPrimary = Color(0xFFF0FAFF),
        textSecondary = Color(0xFF8FB8D8)
    ),
    ALPINA_CLASSIC(
        id = "alpina",
        displayName = "Alpina Emerald & Gold",
        isDark = true,
        bg = Color(0xFF05110E),
        surface = Color(0xFF0A1D18),
        card = Color(0xFF102A23),
        cardElevated = Color(0xFF173A30),
        outline = Color(0xFF225446),
        primary = Color(0xFF10B981),
        primaryBright = Color(0xFF34D399),
        accentRed = Color(0xFFFBBF24),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFF9AC4B5)
    ),
    DAYLIGHT_SILVER(
        id = "daylight",
        displayName = "BMW Daylight Silver",
        isDark = false,
        bg = Color(0xFFF1F5F9),
        surface = Color(0xFFFFFFFF),
        card = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFE2E8F0),
        outline = Color(0xFFCBD5E1),
        primary = Color(0xFF0066B1),
        primaryBright = Color(0xFF0284C7),
        accentRed = Color(0xFFE21A22),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569)
    ),
    GLOBAL_OLED(
        id = "global_oled",
        displayName = "Global OLED",
        isDark = true,
        bg = Color(0xFF0A0A0C),
        surface = Color(0xFF0E0F13),
        card = Color(0xFF141519),
        cardElevated = Color(0xFF1C1E24),
        outline = Color(0xFF252730),
        primary = Color(0xFF3B82F6),
        primaryBright = Color(0xFF60A5FA),
        accentRed = Color(0xFFEF4444),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    );

    companion object {
        private const val PREFS_NAME = "bmw_expert_pro_prefs"
        private const val KEY_THEME = "app_theme_style"

        fun fromId(id: String?): AppThemeStyle = when (id) {
            "m_carbon", "bmw_roundel_signature", "carbon_black" -> BMW_M_TRICOLOR
            "m_amber" -> BMW_COCKPIT_ORANGE
            "motorsport_red" -> BMW_M_COMPETITION_RED
            "alpine_white" -> DAYLIGHT_SILVER
            else -> entries.firstOrNull { it.id == id } ?: BMW_M_TRICOLOR
        }

        fun loadSaved(context: Context): AppThemeStyle {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return fromId(prefs.getString(KEY_THEME, BMW_M_TRICOLOR.id))
        }

        fun save(context: Context, style: AppThemeStyle) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME, style.id)
                .apply()
        }
    }
}
