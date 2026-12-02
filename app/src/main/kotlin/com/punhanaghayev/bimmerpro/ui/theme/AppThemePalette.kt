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
        primaryBright = Color(0xFF00A8E8),
        accentRed = Color(0xFFE7222E),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    ),
    BMW_COCKPIT_ORANGE(
        id = "bmw_cockpit_orange",
        displayName = "BMW Classic Orange & Black",
        isDark = true,
        bg = Color(0xFF070605),
        surface = Color(0xFF0F0C09),
        card = Color(0xFF16110D),
        cardElevated = Color(0xFF211811),
        outline = Color(0xFF3F2B1C),
        primary = Color(0xFFFF6A00),
        primaryBright = Color(0xFFFF8C24),
        accentRed = Color(0xFFE7222E),
        textPrimary = Color(0xFFFFF8F1),
        textSecondary = Color(0xFFB5A495)
    ),
    BMW_M_COMPETITION_RED(
        id = "bmw_m_competition_red",
        displayName = "BMW M Competition (Red & Orange)",
        isDark = true,
        bg = Color(0xFF080506),
        surface = Color(0xFF110A0C),
        card = Color(0xFF180E11),
        cardElevated = Color(0xFF241419),
        outline = Color(0xFF472028),
        primary = Color(0xFFE7222E),
        primaryBright = Color(0xFFFF5E1A),
        accentRed = Color(0xFF009ADA),
        textPrimary = Color(0xFFFFF5F5),
        textSecondary = Color(0xFFC4A3A8)
    ),
    BMW_ROUNDEL_SIGNATURE(
        id = "bmw_roundel_signature",
        displayName = "BMW Logo Signature (Blue & Black)",
        isDark = true,
        bg = Color(0xFF04060A),
        surface = Color(0xFF0A0F1A),
        card = Color(0xFF101829),
        cardElevated = Color(0xFF16223A),
        outline = Color(0xFF1F3860),
        primary = Color(0xFF0066B1),
        primaryBright = Color(0xFF33A8FF),
        accentRed = Color(0xFFE21A22),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF93B4D8)
    ),
    M_CARBON(
        id = "m_carbon",
        displayName = "M Motorsport Carbon",
        isDark = true,
        bg = Color(0xFF0A0E15),
        surface = Color(0xFF111722),
        card = Color(0xFF17202F),
        cardElevated = Color(0xFF1E293B),
        outline = Color(0xFF2B394F),
        primary = Color(0xFF0066B1),
        primaryBright = Color(0xFF38BDF8),
        accentRed = Color(0xFFE21A22),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFF94A3B8)
    ),
    ALPINA_CLASSIC(
        id = "alpina",
        displayName = "Alpina Emerald & Gold",
        isDark = true,
        bg = Color(0xFF071311),
        surface = Color(0xFF0D1F1B),
        card = Color(0xFF132A25),
        cardElevated = Color(0xFF1A3831),
        outline = Color(0xFF264E45),
        primary = Color(0xFF059669),
        primaryBright = Color(0xFF34D399),
        accentRed = Color(0xFFFBBF24),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFF9CA3AF)
    ),
    IPERFORMANCE_CYAN(
        id = "iperformance",
        displayName = "iPerformance Electric",
        isDark = true,
        bg = Color(0xFF090D1A),
        surface = Color(0xFF10172A),
        card = Color(0xFF162038),
        cardElevated = Color(0xFF1E2B4A),
        outline = Color(0xFF2D3F6B),
        primary = Color(0xFF0284C7),
        primaryBright = Color(0xFF22D3EE),
        accentRed = Color(0xFF818CF8),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFF94A3B8)
    ),
    M_AMBER_TRACK(
        id = "m_amber",
        displayName = "M Performance Amber",
        isDark = true,
        bg = Color(0xFF120C09),
        surface = Color(0xFF1B130E),
        card = Color(0xFF261B14),
        cardElevated = Color(0xFF33241B),
        outline = Color(0xFF4A3528),
        primary = Color(0xFFEA580C),
        primaryBright = Color(0xFFFB923C),
        accentRed = Color(0xFFEF4444),
        textPrimary = Color(0xFFFFF7ED),
        textSecondary = Color(0xFFA8A29E)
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
    MOTORSPORT_RED(
        id = "motorsport_red",
        displayName = "Motorsport Red",
        isDark = true,
        bg = Color(0xFF140709),
        surface = Color(0xFF1E0B0E),
        card = Color(0xFF2B1015),
        cardElevated = Color(0xFF3B161D),
        outline = Color(0xFF5C222B),
        primary = Color(0xFFDC2626),
        primaryBright = Color(0xFFF87171),
        accentRed = Color(0xFFEF4444),
        textPrimary = Color(0xFFFFF1F2),
        textSecondary = Color(0xFFFCA5A5)
    ),
    ALPINE_WHITE(
        id = "alpine_white",
        displayName = "Alpine White",
        isDark = false,
        bg = Color(0xFFFFFFFF),
        surface = Color(0xFFF8FAFC),
        card = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFF1F5F9),
        outline = Color(0xFFE2E8F0),
        primary = Color(0xFF0066B1),
        primaryBright = Color(0xFF0284C7),
        accentRed = Color(0xFFE21A22),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF64748B)
    ),
    CARBON_BLACK(
        id = "carbon_black",
        displayName = "Carbon Black (AMOLED)",
        isDark = true,
        bg = Color(0xFF000000),
        surface = Color(0xFF09090B),
        card = Color(0xFF121215),
        cardElevated = Color(0xFF1C1C21),
        outline = Color(0xFF27272A),
        primary = Color(0xFF2563EB),
        primaryBright = Color(0xFF60A5FA),
        accentRed = Color(0xFFE21A22),
        textPrimary = Color(0xFFFAFAFA),
        textSecondary = Color(0xFFA1A1AA)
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

        fun fromId(id: String?): AppThemeStyle =
            entries.firstOrNull { it.id == id } ?: M_CARBON

        fun loadSaved(context: Context): AppThemeStyle {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return fromId(prefs.getString(KEY_THEME, M_CARBON.id))
        }

        fun save(context: Context, style: AppThemeStyle) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME, style.id)
                .apply()
        }
    }
}
