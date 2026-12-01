package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlin.math.abs

/**
 * MHD / bootmod3 Compatible Datalog & Timing/AFR Analyzer:
 * Evaluates 6-cylinder Timing Pull, HPFP Rail Pressure, Lambda/AFR, and IAT Heat-Soak.
 */
@Composable
fun MhdLogAnalyzerCard(
    profile: VehicleProfile,
    channels: List<LiveSensorChannel>
) {
    val eng = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
    if (eng.contains("EDRIVE") || eng.contains("ELECTRIC")) return

    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    val defaultExpanded = LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val timingPulls = listOf("timing_corr", "timing_corr_2", "timing_corr_3", "timing_corr_4", "timing_corr_5", "timing_corr_6")
        .mapNotNull { id -> channels.firstOrNull { it.id == id }?.currentValue }
    val worstPull = timingPulls.minByOrNull { it } ?: 0.0
    val railBar = channels.firstOrNull { it.id == "rail" }?.currentValue ?: 345.0
    val iatC = channels.firstOrNull { it.id == "iat" }?.currentValue ?: 34.0
    val lambda = channels.firstOrNull { it.id == "lambda_afr" || it.id == "lambda" }?.currentValue ?: 1.00

    val octanePenalty = if (abs(worstPull) >= 3.5) 25 else if (abs(worstPull) >= 1.5) 10 else 0
    val hpfpPenalty = if (railBar < 180.0) 30 else 0
    val iatPenalty = if (iatC > 55.0) 15 else 0
    val tuneScore = (100 - octanePenalty - hpfpPenalty - iatPenalty).coerceIn(0, 100)
    val scoreColor = when {
        tuneScore >= 85 -> StatusGreen
        tuneScore >= 65 -> StatusAmber
        else -> StatusRed
    }

    val verdict = when {
        hpfpPenalty > 0 -> when (lang) {
            AppLanguage.EN -> "HPFP Rail Pressure Dropping — Inspect Fuel Pump"
            AppLanguage.DE -> "HPFP Raildruck fällt — Hochdruckpumpe prüfen"
            AppLanguage.AZ -> "HPFP Rail Təzyiqi Düşür — Yanacaq Nasosunu Yoxlayın"
            AppLanguage.RU -> "Падение давления ТНВД (HPFP) — проверьте насос"
            AppLanguage.TR -> "HPFP Rail Basıncı Düşüyor — Yüksek Basınç Pompasını Kontrol Edin"
        }
        octanePenalty >= 25 -> when (lang) {
            AppLanguage.EN -> "Insufficient Fuel Octane — Timing Pull Detected (%.1f°)".format(worstPull)
            AppLanguage.DE -> "Unzureichende Oktanzahl — Zündwinkelrücknahme (%.1f°)".format(worstPull)
            AppLanguage.AZ -> "Yanacaq Oktanı Zəifdir — Avans Çəkmə (%.1f°)".format(worstPull)
            AppLanguage.RU -> "Низкое октановое число — откат УОЗ (%.1f°)".format(worstPull)
            AppLanguage.TR -> "Yakıt Oktanı Yetersiz — Avans Çekme Tespit Edildi (%.1f°)".format(worstPull)
        }
        iatPenalty > 0 -> when (lang) {
            AppLanguage.EN -> "Intercooler Heat-Soak (IAT %.0f°C)".format(iatC)
            AppLanguage.DE -> "Ladeluftkühler-Hitzestau (IAT %.0f°C)".format(iatC)
            AppLanguage.AZ -> "İnterkuler İsti Doyması (IAT %.0f°C)".format(iatC)
            AppLanguage.RU -> "Перегрев интеркулера (IAT %.0f°C)".format(iatC)
            AppLanguage.TR -> "Intercooler Isı Doygunluğu (IAT %.0f°C)".format(iatC)
        }
        else -> when (lang) {
            AppLanguage.EN -> "MHD/BM3 Log Clean — Octane, HPFP & IAT Optimal ($tuneScore/100)"
            AppLanguage.DE -> "MHD/BM3 Log Sauber — Oktan, HPFP & IAT Optimal ($tuneScore/100)"
            AppLanguage.AZ -> "MHD/BM3 Loq Təmizdir — Oktan, HPFP & IAT Əla ($tuneScore/100)"
            AppLanguage.RU -> "Лог MHD/BM3 чист — октан, ТНВД и IAT в норме ($tuneScore/100)"
            AppLanguage.TR -> "MHD/BM3 Log Temiz — Oktan, HPFP & IAT Optimal ($tuneScore/100)"
        }
    }

    val titleMain = when (lang) {
        AppLanguage.EN -> "MHD / BM3 Timing"
        AppLanguage.DE -> "MHD / BM3 Zündung"
        AppLanguage.AZ -> "MHD / BM3 Avans"
        AppLanguage.RU -> "Логи MHD / BM3"
        AppLanguage.TR -> "MHD / BM3 Timing"
    }
    val titleSub = when (lang) {
        AppLanguage.EN -> "HPFP & AFR Analyzer"
        AppLanguage.DE -> "HPFP & AFR-Analyse"
        AppLanguage.AZ -> "HPFP & AFR Analizatoru"
        AppLanguage.RU -> "Анализатор УОЗ, ТНВД и AFR"
        AppLanguage.TR -> "HPFP & AFR Analizörü"
    }
    val showLabel = when (lang) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (lang) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = scoreColor, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                        Text(titleSub, color = scoreColor, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(if (expanded) hideLabel else showLabel, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = theme.primaryBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            BmwSmoothExpandable(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Timing Pull: %.1f°".format(worstPull), color = if (octanePenalty > 0) StatusAmber else StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("HPFP: ${railBar.toInt()} bar", color = theme.primaryBright, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lambda/AFR: %.2f (%.1f:1)".format(lambda, lambda * 14.7), color = theme.textPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("IAT: ${iatC.toInt()}°C", color = if (iatPenalty > 0) StatusRed else StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(scoreColor.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(verdict, color = scoreColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
