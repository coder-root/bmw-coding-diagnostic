package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.CafdParameter
import com.punhanaghayev.bimmerpro.core.bmw.EcuAddress
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.CafdBitmaskEngine
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import kotlin.math.roundToInt

/**
 * 6-Zone RGB Ambient Lighting Studio (Contour, Dashboard, Footwell, Top, Lower Part, Door + SLOT_1..6).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbientLightingStudioDialog(
    onDismiss: () -> Unit,
    onWriteRgb: (zone: String, slot: Int, r: Int, g: Int, b: Int) -> Unit
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    val zones = listOf("Contour", "Dashboard", "Footwell", "Top", "Lower Part", "Door")
    var selectedZone by remember { mutableStateOf(zones.first()) }
    var selectedSlot by remember { mutableIntStateOf(1) }
    var red by remember { mutableFloatStateOf(0f) }
    var green by remember { mutableFloatStateOf(102f) }
    var blue by remember { mutableFloatStateOf(255f) }

    val rInt = red.roundToInt().coerceIn(0, 255)
    val gInt = green.roundToInt().coerceIn(0, 255)
    val bInt = blue.roundToInt().coerceIn(0, 255)
    val hexString = "#%02X%02X%02X".format(rInt, gInt, bInt)
    val previewColor = Color(rInt, gInt, bInt)

    val presets = listOf(
        "M Blue" to Triple(0, 102, 255),
        "Cyan" to Triple(0, 229, 255),
        "Orange" to Triple(255, 69, 0),
        "Violet" to Triple(138, 43, 226),
        "Red" to Triple(255, 23, 68),
        "Emerald" to Triple(0, 200, 83),
        "Ice" to Triple(240, 248, 255)
    )

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = theme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.EN, AppLanguage.DE -> "6-Zone RGB"
                                AppLanguage.AZ -> "6-Zonalı RGB"
                                AppLanguage.RU -> "6 зон RGB"
                                AppLanguage.TR -> "6-Bölgeli RGB"
                            },
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.EN, AppLanguage.DE -> "Ambient Lighting Studio"
                                AppLanguage.AZ -> "Ambiyans İşıqlandırma Studiyası"
                                AppLanguage.RU -> "Студия подсветки салона"
                                AppLanguage.TR -> "Ambiyans Aydınlatma Stüdyosu"
                            },
                            color = theme.primaryBright,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    TextButton(onClick = onDismiss) { Text("✕", color = theme.textSecondary, fontSize = 16.sp) }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.surface)
                        .border(1.dp, previewColor, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(previewColor)
                                .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        )
                        Column {
                            Text(
                                "AMBIENTE_FARBE_SLOT_$selectedSlot ($selectedZone)",
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "HEX: $hexString  •  RGB($rInt, $gInt, $bInt)",
                                color = theme.primaryBright,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Text("Zone (Layer):", color = theme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    zones.forEach { z ->
                        FilterChip(
                            selected = selectedZone == z,
                            onClick = { selectedZone = z },
                            label = { Text(z, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Color Slot (SLOT_1..6):", color = theme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..6).forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text("S$slot", fontSize = 11.sp) }
                        )
                    }
                }

                Text("Quick BMW Palettes:", color = theme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { (name, rgb) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(rgb.first, rgb.second, rgb.third).copy(alpha = 0.25f))
                                .border(1.dp, Color(rgb.first, rgb.second, rgb.third), RoundedCornerShape(8.dp))
                                .clickable {
                                    red = rgb.first.toFloat()
                                    green = rgb.second.toFloat()
                                    blue = rgb.third.toFloat()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(name, color = theme.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text("R: $rInt (0x%02X)".format(rInt), color = Color(0xFFFF5252), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Slider(
                    value = red,
                    onValueChange = { red = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFFF5252), activeTrackColor = Color(0xFFFF5252))
                )
                Text("G: $gInt (0x%02X)".format(gInt), color = StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Slider(
                    value = green,
                    onValueChange = { green = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = StatusGreen, activeTrackColor = StatusGreen)
                )
                Text("B: $bInt (0x%02X)".format(bInt), color = theme.primaryBright, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Slider(
                    value = blue,
                    onValueChange = { blue = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = theme.primaryBright, activeTrackColor = theme.primaryBright)
                )
                }
                BmwPrimaryButton(
                    text = when (lang) {
                        AppLanguage.EN, AppLanguage.DE -> "Write RGB (UDS 0x2E)"
                        AppLanguage.AZ -> "RGB Yaz (UDS 0x2E)"
                        AppLanguage.RU -> "Записать RGB (UDS 0x2E)"
                        AppLanguage.TR -> "RGB Yaz (UDS 0x2E)"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onWriteRgb(selectedZone, selectedSlot, rInt, gInt, bInt)
                        onDismiss()
                    }
                )
            }
        }
    }
}

/**
 * Independent Angel Eyes Brightness Sliders (DRL / Low Beam / Parking Light PWM %).
 */
@Composable
fun AngelEyesBrightnessStudioDialog(
    onDismiss: () -> Unit,
    onWriteBrightness: (drlPct: Int, lowBeamPct: Int, parkingPct: Int) -> Unit
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    var drlPct by remember { mutableFloatStateOf(100f) }
    var lowBeamPct by remember { mutableFloatStateOf(50f) }
    var parkingPct by remember { mutableFloatStateOf(30f) }

    val d = drlPct.roundToInt()
    val l = lowBeamPct.roundToInt()
    val p = parkingPct.roundToInt()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = theme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.EN, AppLanguage.DE -> "Angel Eyes Brightness Studio"
                            AppLanguage.AZ -> "Angel Eyes Parlaqlıq Studiyası"
                            AppLanguage.RU -> "Яркость Angel Eyes (Штатный PWM)"
                            AppLanguage.TR -> "Angel Eyes Parlaklık Stüdyosu"
                        },
                        color = theme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss) { Text("✕", color = theme.textSecondary, fontSize = 16.sp) }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "DRL Daytime (MAPPING_TAGFAHRL_V_PWM): $d% (0x${"%02X".format(d)})",
                        color = theme.primaryBright,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(value = drlPct, onValueChange = { drlPct = it }, valueRange = 0f..100f)

                    Text(
                        "Low Beam On (MAPPING_STANDL_V_PWM): $l% (0x${"%02X".format(l)})",
                        color = StatusGreen,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(value = lowBeamPct, onValueChange = { lowBeamPct = it }, valueRange = 0f..100f)

                    Text(
                        "Parking Light (MAPPING_PARKL_V_PWM): $p% (0x${"%02X".format(p)})",
                        color = StatusAmber,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(value = parkingPct, onValueChange = { parkingPct = it }, valueRange = 0f..100f)
                }
                BmwPrimaryButton(
                    text = "Apply PWM (UDS 0x2E)",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onWriteBrightness(d, l, p)
                        onDismiss()
                    }
                )
            }
        }
    }
}

/**
 * Guided Video in Motion (VIM) Unlock Wizard (SPEEDLOCK_FREISCHALTMENU + iDrive Controller Sequence).
 */
@Composable
fun VimUnlockWizardDialog(
    onDismiss: () -> Unit,
    onExecuteVimCoding: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    var step by remember { mutableIntStateOf(1) }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = theme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.EN, AppLanguage.DE -> "Video in Motion (VIM) Unlock Wizard"
                            AppLanguage.AZ -> "Hərəkətdə Video (VIM) Sihirbazı"
                            AppLanguage.RU -> "Мастер разблокировки Video in Motion"
                            AppLanguage.TR -> "Video in Motion (VIM) Açma Sihirbazı"
                        },
                        color = theme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss) { Text("✕", color = theme.textSecondary, fontSize = 16.sp) }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Step $step / 3",
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    when (step) {
                        1 -> {
                            Text(
                                text = when (lang) {
                                    AppLanguage.EN, AppLanguage.DE -> "Step 1: Code HU_NBT / HU_MGU (0x63) with SPEEDLOCK_FREISCHALTMENU = aktiv (0x01) and SPEEDLOCK_X_KMH_MAX = 0xFF."
                                    AppLanguage.AZ -> "Addım 1: HU_NBT / HU_MGU (0x63) moduluna SPEEDLOCK_FREISCHALTMENU = aktiv (0x01) və SPEEDLOCK_X_KMH_MAX = 0xFF yazılır."
                                    AppLanguage.RU -> "Шаг 1: Запись SPEEDLOCK_FREISCHALTMENU = aktiv (0x01) и SPEEDLOCK_X_KMH_MAX = 0xFF в HU_NBT / HU_MGU (0x63)."
                                    AppLanguage.TR -> "Adım 1: HU_NBT / HU_MGU (0x63) ünitesine SPEEDLOCK_FREISCHALTMENU = aktiv (0x01) ve SPEEDLOCK_X_KMH_MAX = 0xFF yazılır."
                                },
                                color = theme.textPrimary,
                                fontSize = 13.sp
                            )
                            BmwPrimaryButton(
                                text = "1. Write VIM Parameters (UDS 0x2E)",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onExecuteVimCoding()
                                    step = 2
                                }
                            )
                        }
                        2 -> {
                            Text(
                                text = when (lang) {
                                    AppLanguage.EN, AppLanguage.DE -> "Step 2 (Inside Car): Wait for iDrive reboot. Hold the iDrive controller UP (forward) and press: MEDIA -> MENU -> MEDIA."
                                    AppLanguage.AZ -> "Addım 2 (Avtomobildə): iDrive yenidən başladıqdan sonra iDrive düyməsini YUXARI (irəli) saxlayıb ardıcıl basın: MEDIA -> MENU -> MEDIA."
                                    AppLanguage.RU -> "Шаг 2 (В авто): Дождитесь перезагрузки iDrive. Удерживая шайбу iDrive ВВЕРХ, нажмите: MEDIA -> MENU -> MEDIA."
                                    AppLanguage.TR -> "Adım 2 (Araç İçinde): iDrive yeniden başladıktan sonra iDrive kolunu YUKARI (ileri) tutarak sırayla basın: MEDIA -> MENU -> MEDIA."
                                },
                                color = theme.textPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                "SPEEDLOCK_FREISCHALTMENU -> Hidden Menu Unlocked",
                                color = StatusGreen,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            BmwPrimaryButton(
                                text = "Next: Confirm Speedlock Menu ->",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { step = 3 }
                            )
                        }
                        else -> {
                            Text(
                                text = when (lang) {
                                    AppLanguage.EN, AppLanguage.DE -> "Step 3: On the hidden iDrive Speedlock screen, select 'Deactivate Speedlock' and press OK. Video in Motion is now active!"
                                    AppLanguage.AZ -> "Addım 3: Açılan gizli iDrive Speedlock ekranında 'Deactivate Speedlock' seçin və OK basın. Hərəkətdə Video artıq aktivdir!"
                                    AppLanguage.RU -> "Шаг 3: В скрытом меню Speedlock выберите 'Deactivate Speedlock' и нажмите OK. Видео в движении активировано!"
                                    AppLanguage.TR -> "Adım 3: Açılan gizli iDrive Speedlock ekranında 'Deactivate Speedlock' seçeneğini onaylayın. Hareket Halinde Video artık aktif!"
                                },
                                color = StatusGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (step == 3) {
                    BmwPrimaryButton(
                        text = "Done",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

/**
 * Expert Mode Custom Raw Hex Byte Entry Dialog with live binary bitmask preview.
 */
@Composable
fun CustomHexByteDialog(
    param: CafdParameter,
    onDismiss: () -> Unit,
    onApplyCustomHex: (String) -> Unit
) {
    val theme = LocalThemeStyle.current
    val initialClean = param.currentHex.removePrefix("0x").removePrefix("0X").uppercase()
    var hexInput by remember { mutableStateOf(initialClean) }

    val parsedByte = hexInput.trim().removePrefix("0x").removePrefix("0X").toIntOrNull(16)
    val isValid = parsedByte != null && parsedByte in 0..0xFF
    val currentByteInt = param.currentHex.removePrefix("0x").removePrefix("0X").toIntOrNull(16) ?: 0
    val previewBuffer = remember(currentByteInt, parsedByte) {
        val buf = ByteArray(param.byteOffset + 1)
        buf[param.byteOffset] = currentByteInt.toByte()
        if (parsedByte != null && parsedByte in 0..0xFF) {
            CafdBitmaskEngine.writeMaskedValue(buf, param.byteOffset, param.bitMask, parsedByte)[param.byteOffset].toInt() and 0xFF
        } else currentByteInt
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.card,
        title = {
            Text("Custom Hex Value • ${param.functionName}", color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${param.ecuName} | Offset 0x%02X | Mask 0x%02X".format(param.byteOffset, param.bitMask),
                    color = theme.textSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { if (it.length <= 4) hexInput = it.uppercase() },
                    label = { Text("Hex Byte (00..FF)", fontSize = 11.sp) },
                    prefix = { Text("0x", fontFamily = FontFamily.Monospace) },
                    singleLine = true,
                    isError = !isValid,
                    modifier = Modifier.fillMaxWidth()
                )
                val oldBin = currentByteInt.toString(2).padStart(8, '0')
                val maskBin = (param.bitMask and 0xFF).toString(2).padStart(8, '0')
                val newBin = previewBuffer.toString(2).padStart(8, '0')
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.surface)
                        .border(1.dp, theme.outline, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text("Current : 0x%02X  ($oldBin)".format(currentByteInt), color = theme.textSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Bitmask : 0x%02X  ($maskBin)".format(param.bitMask and 0xFF), color = StatusAmber, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Patched : 0x%02X  ($newBin)".format(previewBuffer), color = StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val formatted = "0x%02X".format(parsedByte ?: 0)
                    onApplyCustomHex("Custom ($formatted)")
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryBright)
            ) {
                Text("Stage Custom Hex", fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = theme.textSecondary) }
        }
    )
}
