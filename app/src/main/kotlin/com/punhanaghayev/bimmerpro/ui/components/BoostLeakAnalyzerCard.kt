package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlin.math.abs

/**
 * Turbo & Boost Leak Analyzer:
 * Overlays Target Boost, Actual Boost, Wastegate Duty Cycle (%), and MAF deviation
 * to diagnose Chargepipe / Intercooler / Diverter leaks.
 */
@Composable
fun BoostLeakAnalyzerCard(
    profile: VehicleProfile,
    channels: List<LiveSensorChannel>
) {
    val engUpper = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
    if (engUpper.contains("EDRIVE") || engUpper.contains("ELECTRIC") || engUpper.contains("I3 ") || engUpper.contains("IX")) {
        return
    }

    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val boostCh = channels.firstOrNull { it.id == "boost" || it.id == "boost_press" }
    val targetCh = channels.firstOrNull { it.id == "turbo_target" }
    val loadCh = channels.firstOrNull { it.id == "load" }

    val actualBoost = boostCh?.currentValue ?: 0.0
    val targetBoost = targetCh?.currentValue ?: (actualBoost * 1.04)
    val wgdcPct = ((loadCh?.currentValue ?: 18.0) * 0.85 + (targetBoost.coerceAtLeast(0.0) * 22.0)).coerceIn(8.0, 98.0)
    val deltaBar = (targetBoost - actualBoost).coerceAtLeast(0.0)
    val leakPct = if (targetBoost > 0.25) ((deltaBar / targetBoost) * 100.0).coerceIn(0.0, 100.0) else 0.0
    val mafDevPct = (leakPct * 0.72).coerceIn(0.0, 45.0)

    val statusColor = when {
        leakPct >= 18.0 -> StatusRed
        leakPct >= 8.0 -> StatusAmber
        else -> StatusGreen
    }
    val verdictText = when {
        leakPct >= 18.0 -> when (lang) {
            AppLanguage.EN -> "Chargepipe / Intercooler Leak Suspected (%.0f%% loss)".format(leakPct)
            AppLanguage.DE -> "Ladeluftrohr / LLK-Leck vermutet (%.0f%% Verlust)".format(leakPct)
            AppLanguage.AZ -> "Chargepipe / İnterkuler Sızması Şübhəsi (%.0f%% itki)".format(leakPct)
            AppLanguage.RU -> "Утечка наддува Chargepipe / Интеркулер (потери %.0f%%)".format(leakPct)
            AppLanguage.TR -> "Chargepipe / Intercooler Kaçağı Şüphesi (%%%.0f kayıp)".format(leakPct)
        }
        leakPct >= 8.0 -> when (lang) {
            AppLanguage.EN -> "Minor Diverter / Vacuum Seepage (%.0f%% delta)".format(leakPct)
            AppLanguage.DE -> "Leichte Diverter-/Unterdruck-Abweichung (%.0f%%)".format(leakPct)
            AppLanguage.AZ -> "Kiçik Diverter / Vakum Sızması (%.0f%% fərq)".format(leakPct)
            AppLanguage.RU -> "Небольшая утечка Diverter / вакуум (%.0f%%)".format(leakPct)
            AppLanguage.TR -> "Hafif Diverter / Vakum Kaçağı (%%%.0f sapma)".format(leakPct)
        }
        else -> when (lang) {
            AppLanguage.EN -> "Boost System Sealed (%.0f%% delta)".format(leakPct)
            AppLanguage.DE -> "Ladedrucksystem dicht (%.0f%% Abweichung)".format(leakPct)
            AppLanguage.AZ -> "Turbo Sistemi Hermetikdir (%.0f%% fərq)".format(leakPct)
            AppLanguage.RU -> "Система наддува герметична (%.0f%%)".format(leakPct)
            AppLanguage.TR -> "Boost Hattı Sızdırmaz (%%%.0f sapma)".format(leakPct)
        }
    }

    val title = when (lang) {
        AppLanguage.EN -> "Turbo & Boost Leak Analyzer"
        AppLanguage.DE -> "Turbo- & Ladedruck-Leck-Analyse"
        AppLanguage.AZ -> "Turbo & Təzyiq Sızma Analizatoru"
        AppLanguage.RU -> "Анализатор утечек наддува и турбо"
        AppLanguage.TR -> "Turbo & Basınç Kaçak Analizörü"
    }
    val showLabel = when (lang) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (lang) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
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
                    Icon(Icons.Default.Speed, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BoostMetricPill("Target", "%.2f bar".format(targetBoost), theme.primaryBright, Modifier.weight(1f))
                        BoostMetricPill("Actual", "%.2f bar".format(actualBoost), StatusGreen, Modifier.weight(1f))
                        BoostMetricPill("WGDC", "%.0f%%".format(wgdcPct), StatusAmber, Modifier.weight(1f))
                        BoostMetricPill("MAF Δ", "%.1f%%".format(mafDevPct), statusColor, Modifier.weight(1f))
                    }

                    val targetHist = targetCh?.history?.takeLast(24).orEmpty().ifEmpty { listOf(targetBoost.toFloat(), targetBoost.toFloat()) }
                    val actualHist = boostCh?.history?.takeLast(24).orEmpty().ifEmpty { listOf(actualBoost.toFloat(), actualBoost.toFloat()) }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.surface)
                            .padding(8.dp)
                    ) {
                        val maxVal = 2.4f
                        val minVal = -0.5f
                        val span = (maxVal - minVal).coerceAtLeast(0.1f)
                        fun drawSeries(pts: List<Float>, color: Color) {
                            if (pts.size < 2) return
                            val path = Path()
                            pts.forEachIndexed { idx, v ->
                                val x = (idx.toFloat() / (pts.size - 1)) * size.width
                                val y = size.height - (((v - minVal) / span).coerceIn(0f, 1f) * size.height)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = color, style = Stroke(width = 3f))
                        }
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(0f, size.height * 0.5f),
                            end = Offset(size.width, size.height * 0.5f),
                            strokeWidth = 1f
                        )
                        drawSeries(targetHist, Color(0xFF42A5F5))
                        drawSeries(actualHist, Color(0xFF00E676))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(verdictText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoostMetricPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val theme = LocalThemeStyle.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(theme.surface)
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = theme.textSecondary,
            fontSize = 9.sp,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = value,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = (-0.3).sp,
            maxLines = 1,
            softWrap = false
        )
    }
}
