package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Whatshot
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
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlin.math.abs

/**
 * Per-Cylinder Live Misfire Counter & Knock Retard Heatmap (4 / 6 / 8 Cylinders).
 */
@Composable
fun MisfireKnockMapCard(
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

    val cylCount = when {
        engUpper.contains("S63") || engUpper.contains("N63") || engUpper.contains("B58") ->
            if (engUpper.contains("63")) 8 else 6
        engUpper.contains("N54") || engUpper.contains("N55") || engUpper.contains("N57") ||
            engUpper.contains("B57") || engUpper.contains("S55") || engUpper.contains("S58") -> 6
        else -> 4
    }

    val totalMisfire = (channels.firstOrNull { it.id == "misfire_total" }?.currentValue ?: 0.0).toInt().coerceAtLeast(0)
    val timingIds = listOf("timing_corr", "timing_corr_2", "timing_corr_3", "timing_corr_4", "timing_corr_5", "timing_corr_6")

    val cylData = (1..cylCount).map { idx ->
        val knockDeg = channels.firstOrNull { it.id == timingIds.getOrNull(idx - 1) }?.currentValue ?: 0.0
        val misfire = if (totalMisfire > 0 && abs(knockDeg) >= 2.0) 1 else 0
        Triple(idx, misfire, knockDeg)
    }

    val worstCyl = cylData.maxByOrNull { abs(it.third) + it.second * 5.0 }
    val hasAlert = cylData.any { it.second > 0 || abs(it.third) >= 3.0 }
    val accent = if (hasAlert) StatusAmber else StatusGreen

    val titleMain = when (lang) {
        AppLanguage.EN -> "Per-Cylinder Misfire"
        AppLanguage.DE -> "Zylinder-Zündaussetzer"
        AppLanguage.AZ -> "Silindr Üzrə Misfire"
        AppLanguage.RU -> "Пропуски по цилиндрам"
        AppLanguage.TR -> "Silindir Bazlı Misfire"
    }
    val titleSub = when (lang) {
        AppLanguage.EN -> "Knock MAP ($cylCount-Cyl)"
        AppLanguage.DE -> "Klopf-Karte ($cylCount-Zyl.)"
        AppLanguage.AZ -> "Detonasiya Xəritəsi ($cylCount-Sil.)"
        AppLanguage.RU -> "Карта детонации ($cylCount-ц.)"
        AppLanguage.TR -> "Vuruntu Haritası ($cylCount Sil.)"
    }
    val showLabel = when (lang) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (lang) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                    Icon(Icons.Default.Whatshot, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                        Text(titleSub, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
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
                    cylData.chunked(4).forEach { rowCyls ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowCyls.forEach { (cyl, misfire, knock) ->
                                val cellColor = when {
                                    misfire > 0 || abs(knock) >= 4.5 -> StatusRed
                                    abs(knock) >= 2.0 -> StatusAmber
                                    else -> StatusGreen
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellColor.copy(alpha = 0.14f))
                                        .border(1.dp, cellColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val hasKnockRead = channels.firstOrNull { it.id == timingIds.getOrNull(cyl - 1) }?.hasReading == true
                                    Text("CYL $cyl", color = theme.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("MF: ${if (hasKnockRead) misfire else "--"}", color = cellColor, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    Text(if (hasKnockRead) "%.1f°".format(knock) else "--", color = cellColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }

                    val diagHint = if (hasAlert && worstCyl != null) {
                        when (lang) {
                            AppLanguage.EN -> "Cyl ${worstCyl.first} shows knock/misfire activity — inspect ignition coil, spark plug & injector."
                            AppLanguage.DE -> "Zyl. ${worstCyl.first} zeigt Klopf-/Aussetzerwerte — Zündspule, Kerze & Injektor prüfen."
                            AppLanguage.AZ -> "Sil. ${worstCyl.first} üzrə detonasiya/misfire var — babin, şam və injektoru yoxlayın."
                            AppLanguage.RU -> "Цил. ${worstCyl.first}: обнаружена детонация/пропуски — проверьте катушку, свечу и форсунку."
                            AppLanguage.TR -> "Silindir ${worstCyl.first} vuruntu/tekleme gösteriyor — bobin, buji ve enjektörü kontrol edin."
                        }
                    } else {
                        when (lang) {
                            AppLanguage.EN -> "All $cylCount cylinders clean — 0 misfires, nominal knock timing."
                            AppLanguage.DE -> "Alle $cylCount Zylinder sauber — 0 Aussetzer, normale Zündwinkel."
                            AppLanguage.AZ -> "Bütün $cylCount silindr təmizdir — 0 misfire, normal avans."
                            AppLanguage.RU -> "Все $cylCount цилиндров в норме — 0 пропусков, штатный УОЗ."
                            AppLanguage.TR -> "Tüm $cylCount silindir temiz — 0 misfire, ateşleme avansı normal."
                        }
                    }
                    Text(diagHint, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
