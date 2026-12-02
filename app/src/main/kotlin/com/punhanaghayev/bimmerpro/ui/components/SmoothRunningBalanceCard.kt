package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.BmwChassis
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlin.math.abs

/**
 * ISTA+ Style Live Injector Correction & Cylinder Smooth Running Balance Test.
 * Dynamically adapts to 3/4/6/8/12 cylinders and automatically hides on full EVs.
 */
@Composable
fun SmoothRunningBalanceCard(
    profile: VehicleProfile,
    channels: List<LiveSensorChannel>,
    modifier: Modifier = Modifier
) {
    val isEv = profile.chassis.family == SeriesFamily.I_SERIES ||
        profile.chassis == BmwChassis.U11 ||
        profile.engineCode.contains("eDrive", ignoreCase = true) ||
        profile.engineCode.contains("Electric", ignoreCase = true)
    if (isEv) return

    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val cylCount = remember(profile.engineCode, profile.modelDisplayName) {
        val e = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
        when {
            e.contains("N74") || e.contains("N73") || e.contains("M73") || e.contains("760") -> 12
            e.contains("N63") || e.contains("S63") || e.contains("S68") || e.contains("N62") || e.contains("S65") || e.contains("550") || e.contains("M5") || e.contains("M8") -> 8
            e.contains("N55") || e.contains("B58") || e.contains("N54") || e.contains("S55") || e.contains("S58") || e.contains("N57") || e.contains("B57") || e.contains("N52") || e.contains("N53") || e.contains("335") || e.contains("340") || e.contains("535") || e.contains("540") || e.contains("M3") || e.contains("M4") -> 6
            e.contains("B38") || e.contains("B37") || e.contains("118") || e.contains("218") -> 3
            else -> 4
        }
    }

    val byId = remember(channels) { channels.associateBy { it.id } }
    val hasLiveInj = (1..cylCount).any { byId["inj_$it"]?.history?.isNotEmpty() == true }
    val corrections = (1..cylCount).map { cyl ->
        val ch = byId["inj_$cyl"]
        val value = if (ch != null && ch.history.isNotEmpty()) ch.currentValue.coerceIn(-3.0, 3.0) else null
        cyl to value
    }

    val maxAbs = corrections.mapNotNull { it.second }.maxOfOrNull { abs(it) } ?: 0.0
    val worstCyl = corrections.filter { it.second != null }.maxByOrNull { abs(it.second!!) }?.first ?: 1
    val statusColor = when {
        !hasLiveInj -> theme.textSecondary
        maxAbs >= 2.2 -> StatusRed
        maxAbs >= 1.2 -> StatusAmber
        else -> StatusGreen
    }
    val verdict = when {
        !hasLiveInj -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "No live mg/hub data (Diesel DDE7 only — Petrol DME uses Misfire/Timing)"
            AppLanguage.AZ -> "Canlı mq/gediş məlumatı yoxdur (Yalnız Dizel DDE7 — Benzin Misfire istifadə edir)"
            AppLanguage.RU -> "Нет данных мг/ход (только для дизелей DDE7 — на бензине см. Misfire)"
            AppLanguage.TR -> "Canlı mg/hub verisi yok (Dizel DDE7 içindir — Benzinli DME'de Misfire izleyin)"
        }
        maxAbs >= 2.2 -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "Warning: Cylinder #$worstCyl high deviation — inspect injector/compression"
            AppLanguage.AZ -> "Xəbərdarlıq: Silindr #$worstCyl yüksək sapma — enjektor/kompressiya yoxlayın"
            AppLanguage.RU -> "Внимание: Цилиндр #$worstCyl сильное отклонение — проверьте форсунку"
            AppLanguage.TR -> "Uyarı: Silindir #$worstCyl yüksek sapma — enjektör/kompresyon kontrol edin"
        }
        maxAbs >= 1.2 -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "Mild variance on Cyl #$worstCyl — monitor at warm idle"
            AppLanguage.AZ -> "Silindr #$worstCyl yüngül sapma — isti rölantidə izləyin"
            AppLanguage.RU -> "Небольшое отклонение на Цил. #$worstCyl — проверьте на прогретом ХХ"
            AppLanguage.TR -> "Silindir #$worstCyl hafif sapma — sıcak rölantide takip edin"
        }
        else -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "All $cylCount cylinders balanced (±1.0 mg/hub nominal)"
            AppLanguage.AZ -> "Bütün $cylCount silindr balanslıdır (±1.0 mq/gediş normal)"
            AppLanguage.RU -> "Все $cylCount цилиндров сбалансированы (±1.0 мг/ход норма)"
            AppLanguage.TR -> "Tüm $cylCount silindir dengeli (±1.0 mg/stroke fabrika toleransında)"
        }
    }

    val titleMain = when (strings.language) {
        AppLanguage.EN -> "Smooth Running"
        AppLanguage.DE -> "Laufruhe"
        AppLanguage.AZ -> "Canlı Enjektor Düzəlişi"
        AppLanguage.RU -> "Плавность хода"
        AppLanguage.TR -> "Canlı Enjektör Düzeltme"
    }
    val titleSub = when (strings.language) {
        AppLanguage.EN -> "Injector Balance ($cylCount Cyl)"
        AppLanguage.DE -> "Injektor-Abgleich ($cylCount Zyl.)"
        AppLanguage.AZ -> "Silindr Balansı ($cylCount Sil)"
        AppLanguage.RU -> "Коррекция форсунок ($cylCount цил.)"
        AppLanguage.TR -> "Silindir Dengesi ($cylCount Sil)"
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

    BmwSectionSurface(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(start = 2.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                Text(titleSub, color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                Text(verdict, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 14.sp)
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

        BmwSmoothExpandable(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                corrections.forEach { (cyl, corrOrNull) ->
                    val hasRead = corrOrNull != null
                    val corr = corrOrNull ?: 0.0
                    val barColor = when {
                        !hasRead -> theme.textSecondary
                        abs(corr) >= 2.2 -> StatusRed
                        abs(corr) >= 1.2 -> StatusAmber
                        else -> StatusGreen
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "C$cyl",
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(24.dp)
                        )
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF0A101B))
                        ) {
                            val centerX = size.width / 2f
                            drawLine(Color(0xFF475569), Offset(centerX, 0f), Offset(centerX, size.height), strokeWidth = 1.5f)
                            val frac = (corr / 3.0).toFloat().coerceIn(-1f, 1f)
                            val barW = abs(frac) * centerX
                            val left = if (frac >= 0f) centerX else centerX - barW
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(left, 2f),
                                size = Size(barW.coerceAtLeast(2f), size.height - 4f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                        }
                        Text(
                            text = if (hasRead) "%+.2f".format(corr) else "--",
                            color = barColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(44.dp)
                        )
                    }
                }
            }
        }
    }
}
