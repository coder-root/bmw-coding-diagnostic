package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer
import kotlin.math.abs

/**
 * ISTA+ Engine Mechanical Suite:
 * 1) Relative Compression & Cylinder Power Balance
 * 2) VANOS Phase Deviation & Timing Chain Stretch Analyzer
 */
@Composable
fun EngineHealthSuiteCard(
    profile: VehicleProfile,
    channels: List<LiveSensorChannel>
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    val defaultExpanded = LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val eng = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
    val cylCount = if (eng.contains("N55") || eng.contains("B58") || eng.contains("S55") || eng.contains("S58") || eng.contains("N57") || eng.contains("B57") || eng.contains("535") || eng.contains("540") || eng.contains("335") || eng.contains("340")) 6 else 4

    val vanosTargetCh = channels.firstOrNull { it.id == "vanos_in_target" }
    val vanosActualCh = channels.firstOrNull { it.id == "vanos_in" }
    val hasLiveVanos = vanosTargetCh?.history?.isNotEmpty() == true && vanosActualCh?.history?.isNotEmpty() == true
    val vanosTarget = if (hasLiveVanos) vanosTargetCh!!.currentValue else 0.0
    val vanosActual = if (hasLiveVanos) vanosActualCh!!.currentValue else 0.0
    val vanosDelta = if (hasLiveVanos) abs(vanosTarget - vanosActual) else 0.0
    val chainStretchPct = (vanosDelta * 4.5).coerceIn(0.0, 100.0)
    val chainColor = when {
        !hasLiveVanos -> theme.textSecondary
        vanosDelta >= 4.0 -> StatusRed
        vanosDelta >= 2.0 -> StatusAmber
        else -> StatusGreen
    }

    val injIds = listOf("inj_1", "inj_2", "inj_3", "inj_4")
    val hasLiveComp = (1..cylCount).any { idx ->
        channels.firstOrNull { it.id == injIds.getOrNull(idx - 1) }?.history?.isNotEmpty() == true
    }
    val compValues = (1..cylCount).map { idx ->
        val ch = channels.firstOrNull { it.id == injIds.getOrNull(idx - 1) }
        val pct = if (ch != null && ch.history.isNotEmpty()) {
            (100 - (abs(ch.currentValue) * 4.0).toInt()).coerceIn(72, 100)
        } else null
        idx to pct
    }

    val titleMain = when (lang) {
        AppLanguage.TR -> "Kompresyon & VANOS"
        AppLanguage.AZ -> "Kompressiya & VANOS"
        AppLanguage.DE -> "Kompression & VANOS"
        AppLanguage.RU -> "Компрессия и VANOS"
        AppLanguage.EN -> "Compression & VANOS"
    }
    val titleChain = when (lang) {
        AppLanguage.TR -> "Zincir Testi"
        AppLanguage.AZ -> "Zəncir Testi"
        AppLanguage.DE -> "Kettenprüfung"
        AppLanguage.RU -> "Тест цепи"
        AppLanguage.EN -> "Chain Test"
    }
    val titleSub = when (lang) {
        AppLanguage.TR -> "ISTA+ Mekanik Sağlık ($cylCount Sil.)"
        AppLanguage.AZ -> "ISTA+ Mexaniki Sağlamlıq ($cylCount Sil.)"
        AppLanguage.DE -> "ISTA+ Mechanik-Check ($cylCount Zyl.)"
        AppLanguage.RU -> "ISTA+ Механика ($cylCount цил.)"
        AppLanguage.EN -> "ISTA+ Mechanical Health ($cylCount-Cyl)"
    }
    val showLabel = when (lang) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (lang) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, chainColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = chainColor, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                        Text(titleChain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 14.sp)
                        Text(titleSub, color = chainColor, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 12.sp)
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
                    // Relative Compression per cylinder
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Silindir Bağıl Kompresyon Dengesi (%)"
                            AppLanguage.AZ -> "Silindr Nisbi Kompressiya Balansı (%)"
                            AppLanguage.DE -> "Relative Kompression je Zylinder (%)"
                            AppLanguage.RU -> "Относительная компрессия по цилиндрам (%)"
                            AppLanguage.EN -> "Relative Cylinder Compression (%)"
                        },
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    compValues.forEach { (cyl, pctOrNull) ->
                        val cColor = when {
                            pctOrNull == null -> theme.textSecondary
                            pctOrNull >= 90 -> StatusGreen
                            pctOrNull >= 82 -> StatusAmber
                            else -> StatusRed
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CYL $cyl", color = theme.textPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(42.dp))
                            LinearProgressIndicator(
                                progress = { (pctOrNull ?: 0) / 100f },
                                modifier = Modifier.weight(1f).height(6.dp),
                                color = cColor,
                                trackColor = theme.outline.copy(alpha = 0.3f)
                            )
                            Text(if (pctOrNull != null) "$pctOrNull%" else "--", color = cColor, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }

                    // VANOS Phase Deviation & Timing Chain Stretch
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasLiveVanos) {
                            Text(
                                text = "VANOS Target: %.1f°CA".format(vanosTarget),
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Actual: %.1f°CA (Δ %.1f°)".format(vanosActual, vanosDelta),
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "VANOS Hedef: --"
                                    AppLanguage.AZ -> "VANOS Hədəf: --"
                                    AppLanguage.DE -> "VANOS Soll: --"
                                    AppLanguage.RU -> "VANOS Цель: --"
                                    AppLanguage.EN -> "VANOS Target: --"
                                },
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "Gerçek: -- (Canlı VANOS DID veya ISTA marş testi bekleniyor)"
                                    AppLanguage.AZ -> "Faktiki: -- (Canlı VANOS DID və ya ISTA start testi gözlənilir)"
                                    AppLanguage.DE -> "Ist: -- (Live-VANOS-DID oder ISTA-Starttest erforderlich)"
                                    AppLanguage.RU -> "Факт: -- (Ожидание живых DID или теста прокрутки ISTA)"
                                    AppLanguage.EN -> "Actual: -- (Awaiting live VANOS DID or ISTA cranking test)"
                                },
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            text = if (hasLiveVanos) {
                                when (lang) {
                                    AppLanguage.TR -> "Triger Zincir Uzama / Faz Sapma Riski: %.0f%%".format(chainStretchPct)
                                    AppLanguage.AZ -> "Zəncir Uzama / Faza Sapma Riski: %.0f%%".format(chainStretchPct)
                                    AppLanguage.DE -> "Steuerketten-Längung / Phasenabweichung: %.0f%%".format(chainStretchPct)
                                    AppLanguage.RU -> "Растяжение цепи / Отклонение фаз VANOS: %.0f%%".format(chainStretchPct)
                                    AppLanguage.EN -> "Timing Chain Stretch / VANOS Deviation: %.0f%%".format(chainStretchPct)
                                }
                            } else {
                                when (lang) {
                                    AppLanguage.TR -> "Triger Zincir Uzama / Faz Sapma Riski: --"
                                    AppLanguage.AZ -> "Zəncir Uzama / Faza Sapma Riski: --"
                                    AppLanguage.DE -> "Steuerketten-Längung / Phasenabweichung: --"
                                    AppLanguage.RU -> "Растяжение цепи / Отклонение фаз VANOS: --"
                                    AppLanguage.EN -> "Timing Chain Stretch / VANOS Deviation: --"
                                }
                            },
                            color = chainColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
