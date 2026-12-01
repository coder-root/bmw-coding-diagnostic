package com.punhanaghayev.bimmerpro.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

private data class ThresholdRule(
    val id: String,
    val pidId: String,
    val labelEn: String,
    val labelTr: String,
    val labelAz: String,
    val labelRu: String,
    val limit: Double,
    val unit: String,
    val triggerBelow: Boolean = false
) {
    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.EN, AppLanguage.DE -> labelEn
        AppLanguage.TR -> labelTr
        AppLanguage.AZ -> labelAz
        AppLanguage.RU -> labelRu
    }
}

/**
 * Live Telemetry Threshold Alert Engine with visual flash banner & optional audio beep.
 */
@Composable
fun LiveThresholdAlertsCard(
    channels: List<LiveSensorChannel>,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var alertsEnabled by remember { mutableStateOf(true) }
    var audioBeepEnabled by remember { mutableStateOf(true) }
    var voiceTtsEnabled by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val rules = remember {
        listOf(
            ThresholdRule("coolant_hi", "coolant", "Coolant Temp > 108°C", "Soğutma Suyu > 108°C", "Soyutma Mayesi > 108°C", "Температура ОЖ > 108°C", 108.0, "°C"),
            ThresholdRule("oil_hi", "oil_temp", "Engine Oil > 125°C", "Motor Yağı > 125°C", "Mühərrik Yağı > 125°C", "Температура масла > 125°C", 125.0, "°C"),
            ThresholdRule("batt_lo", "batt", "Battery Voltage < 11.8 V", "Akü Voltajı < 11.8 V", "Akkumulyator < 11.8 V", "Напряжение АКБ < 11.8 В", 11.8, "V", triggerBelow = true),
            ThresholdRule("boost_hi", "boost", "Turbo Boost > 1.8 bar", "Turbo Boost > 1.8 bar", "Turbo Təzyiq > 1.8 bar", "Давление наддува > 1.8 бар", 1.8, "bar")
        )
    }

    val byId = remember(channels) { channels.associateBy { it.id } }
    val breached = if (alertsEnabled) {
        rules.mapNotNull { r ->
            val v = byId[r.pidId]?.currentValue ?: return@mapNotNull null
            val hit = if (r.triggerBelow) v < r.limit else v > r.limit
            if (hit) r to v else null
        }
    } else emptyList()

    LaunchedEffect(breached.map { it.first.id }, audioBeepEnabled, voiceTtsEnabled) {
        if (breached.isNotEmpty() && audioBeepEnabled) {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
            }
        }
        if (breached.isNotEmpty() && voiceTtsEnabled) {
            val spoken = breached.joinToString(". ") { (r, v) ->
                "${r.localizedLabel(strings.language)}: %.1f ${r.unit}".format(v)
            }
            com.punhanaghayev.bimmerpro.core.tts.VoiceDiagnosticAssistant.speakAlert(context, spoken, strings.language)
        }
    }

    val titleMain = when (strings.language) {
        AppLanguage.EN -> "Live Threshold Alerts"
        AppLanguage.DE -> "Live-Schwellenwert-Alarme"
        AppLanguage.AZ -> "Canlı Sensor Həddi Alarmları"
        AppLanguage.RU -> "Пороговые оповещения"
        AppLanguage.TR -> "Canlı Sensör Alarmları"
    }
    val titleSub = when (strings.language) {
        AppLanguage.EN -> "Audio Guard"
        AppLanguage.DE -> "Audio-Wächter"
        AppLanguage.AZ -> "Səsli Xəbərdarlıq"
        AppLanguage.RU -> "Звуковой контроль"
        AppLanguage.TR -> "Sesli İkaz"
    }
    val sub = if (breached.isNotEmpty()) {
        breached.joinToString(" • ") { (r, v) -> "${r.localizedLabel(strings.language)} (%.1f %s)".format(v, r.unit) }
    } else {
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> if (alertsEnabled) "Armed • All 4 thresholds nominal" else "Alerts paused"
            AppLanguage.AZ -> if (alertsEnabled) "Aktiv • Bütün 4 hədd normadadır" else "Alarmlar dayandırılıb"
            AppLanguage.RU -> if (alertsEnabled) "Активно • Все 4 порога в норме" else "Оповещения выключены"
            AppLanguage.TR -> if (alertsEnabled) "Aktif • 4 güvenlik eşiği normal aralıkta" else "Alarmlar duraklatıldı"
        }
    }
    val showLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Show"
        AppLanguage.AZ -> "Göstər"
        AppLanguage.RU -> "Показать"
        AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Hide"
        AppLanguage.AZ -> "Gizlət"
        AppLanguage.RU -> "Скрыть"
        AppLanguage.TR -> "Gizle"
    }

    BmwSectionSurface(
        modifier = modifier,
        borderColor = if (breached.isNotEmpty()) StatusRed else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = if (breached.isNotEmpty()) StatusRed else theme.primaryBright,
                    modifier = Modifier.size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                    Text(titleSub, color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                    Text(sub, color = if (breached.isNotEmpty()) StatusRed else StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 13.sp)
                }
            }
            Spacer(Modifier.width(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.cardElevated)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(if (expanded) hideLabel else showLabel, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, softWrap = false)
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = theme.primaryBright,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (breached.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(StatusRed.copy(alpha = 0.22f))
                    .border(1.dp, StatusRed, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                breached.forEach { (r, v) ->
                    Text(
                        text = "⚠ ${r.localizedLabel(strings.language)} → %.2f %s".format(v, r.unit),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        BmwSmoothExpandable(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Enable Threshold Guard"
                            AppLanguage.AZ -> "Hədd Qorumasını Aktiv Et"
                            AppLanguage.RU -> "Включить контроль порогов"
                            AppLanguage.TR -> "Eşik Korumasını Aktif Et"
                        },
                        color = theme.textPrimary,
                        fontSize = 12.sp
                    )
                    Switch(checked = alertsEnabled, onCheckedChange = { alertsEnabled = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Audio Beep on Alert"
                            AppLanguage.AZ -> "Alarmda Səsli Siqnal"
                            AppLanguage.RU -> "Звуковой сигнал тревоги"
                            AppLanguage.TR -> "Uyarıda Sesli İkaz (Bip)"
                        },
                        color = theme.textPrimary,
                        fontSize = 12.sp
                    )
                    Switch(checked = audioBeepEnabled, onCheckedChange = { audioBeepEnabled = it }, enabled = alertsEnabled)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN -> "Hands-Free Voice Alerts (TTS)"
                            AppLanguage.DE -> "Sprachwarnungen (TTS)"
                            AppLanguage.AZ -> "Səsli Assistent Xəbərdarlığı (TTS)"
                            AppLanguage.RU -> "Голосовые оповещения (TTS)"
                            AppLanguage.TR -> "Eller Serbest Sesli Asistan (TTS)"
                        },
                        color = theme.textPrimary,
                        fontSize = 12.sp
                    )
                    Switch(checked = voiceTtsEnabled, onCheckedChange = { voiceTtsEnabled = it }, enabled = alertsEnabled)
                }
                rules.forEach { r ->
                    val cur = byId[r.pidId]?.currentValue
                    val hit = cur != null && alertsEnabled && (if (r.triggerBelow) cur < r.limit else cur > r.limit)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(r.localizedLabel(strings.language), color = theme.textPrimary, fontSize = 11.sp)
                        Text(
                            text = cur?.let { "%.1f %s".format(it, r.unit) } ?: "-",
                            color = if (hit) StatusRed else StatusGreen,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
