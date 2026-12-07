package com.punhanaghayev.bimmerpro.ui.theme

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

enum class DeviceLayoutClass {
    PHONE,
    TABLET,
    CAR_ULTRAWIDE
}

val LocalDeviceLayoutClass = staticCompositionLocalOf { DeviceLayoutClass.PHONE }

@Composable
fun rememberDeviceLayoutClass(): DeviceLayoutClass {
    val cfg = LocalConfiguration.current
    val w = cfg.screenWidthDp.toFloat()
    val h = cfg.screenHeightDp.toFloat().coerceAtLeast(1f)
    val ratio = w / h
    return when {
        ratio >= 1.95f || (w >= 720f && h < 520f) -> DeviceLayoutClass.CAR_ULTRAWIDE
        w >= 600f -> DeviceLayoutClass.TABLET
        else -> DeviceLayoutClass.PHONE
    }
}

val LocalIdriveControlEnabled = androidx.compose.runtime.compositionLocalOf { false }

/**
 * Adds iDrive Rotary Knob / Android DPAD focusability and a high-contrast focus ring
 * for BMW Android Control Panels and tablets when [LocalIdriveControlEnabled] is true.
 */
fun Modifier.idriveFocusable(
    focusColor: Color? = null,
    cornerRadiusDp: Int = 12
): Modifier = composed {
    val idriveEnabled = LocalIdriveControlEnabled.current
    if (!idriveEnabled) return@composed this
    val theme = LocalThemeStyle.current
    var isFocused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .then(
            if (isFocused) {
                Modifier.border(
                    width = 2.dp,
                    color = focusColor ?: theme.primaryBright,
                    shape = RoundedCornerShape(cornerRadiusDp.dp)
                )
            } else {
                Modifier
            }
        )
}

object CarHeadUnitPrefs {
    private const val PREFS = "bimmerpro_car_headunit_prefs"
    private const val KEY_AUTO_COCKPIT = "auto_cockpit_mode"
    private const val KEY_IDRIVE_CONTROL = "idrive_hardware_control"
    private const val KEY_AUTO_COOL_DOWN = "auto_cool_down_105_95"

    fun isAutoCockpitEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_COCKPIT, false)

    fun setAutoCockpitEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_COCKPIT, enabled)
            .apply()
    }

    fun isIdriveControlEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_IDRIVE_CONTROL, false)

    fun setIdriveControlEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IDRIVE_CONTROL, enabled)
            .apply()
    }

    fun isAutoCoolDownEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_COOL_DOWN, false)

    fun setAutoCoolDownEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_COOL_DOWN, enabled)
            .apply()
    }
}
