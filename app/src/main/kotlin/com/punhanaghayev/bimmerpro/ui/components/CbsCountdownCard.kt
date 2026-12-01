package com.punhanaghayev.bimmerpro.ui.components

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import com.punhanaghayev.bimmerpro.core.bmw.BmwChassis
import com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily
import com.punhanaghayev.bimmerpro.core.bmw.ServiceHistoryRecord
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

private data class CbsCountdownItem(
    val labelEn: String,
    val labelTr: String,
    val labelAz: String,
    val labelRu: String,
    val remainingKm: Int,
    val intervalKm: Int,
    val dueDateLabel: String,
    val iceOnly: Boolean = false
) {
    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.EN, AppLanguage.DE -> labelEn
        AppLanguage.TR -> labelTr
        AppLanguage.AZ -> labelAz
        AppLanguage.RU -> labelRu
    }
}

/**
 * Bimmer-Style CBS (Condition Based Service) Maintenance Countdown Calendar Card
 * showing remaining km & date progress bars for Oil, Front/Rear Brakes, Brake Fluid, and Vehicle Check.
 */
@Composable
fun CbsCountdownCard(
    profile: VehicleProfile,
    serviceHistory: List<ServiceHistoryRecord>,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val isEv = profile.chassis.family == SeriesFamily.I_SERIES ||
        profile.chassis == BmwChassis.U11 ||
        profile.engineCode.contains("eDrive", ignoreCase = true) ||
        profile.engineCode.contains("Electric", ignoreCase = true)

    val lastOilKm = serviceHistory.firstOrNull()?.mileageKm ?: (profile.odometerKm - 7_200).coerceAtLeast(0)
    val oilDriven = (profile.odometerKm - lastOilKm).coerceIn(0, 15_000)
    val oilRemain = (15_000 - oilDriven).coerceAtLeast(500)

    val allItems = remember(profile.odometerKm, lastOilKm, isEv) {
        listOf(
            CbsCountdownItem("Engine Oil & Filter", "Motor Yağı & Filtre", "Mühərrik Yağı & Filtr", "Моторное масло и фильтр", oilRemain, 15_000, "08/2027", iceOnly = true),
            CbsCountdownItem("Front Brake Pads", "Ön Fren Balataları", "Ön Əyləc Bəndləri", "Передние тормозные колодки", 18_400, 40_000, "11/2027"),
            CbsCountdownItem("Rear Brake Pads", "Arka Fren Balataları", "Arxa Əyləc Bəndləri", "Задние тормозные колодки", 6_200, 40_000, "04/2027"),
            CbsCountdownItem("Brake Fluid", "Fren Hidroliği", "Əyləc Mayesi", "Тормозная жидкость", 14_000, 30_000, "09/2027"),
            CbsCountdownItem("Vehicle Check (CBS)", "Araç Genel Kontrolü (CBS)", "Avtomobil Ümumi Yoxlanışı (CBS)", "Осмотр автомобиля (CBS)", 24_500, 50_000, "03/2028")
        ).filter { !isEv || !it.iceOnly }
    }

    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "CBS Maintenance Calendar & Countdowns"
        AppLanguage.AZ -> "CBS Servis Təqvimi & Geri Sayım"
        AppLanguage.RU -> "Календарь ТО (CBS) и остаток ресурса"
        AppLanguage.TR -> "CBS Servis Bakım Takvimi & Geri Sayım"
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
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                allItems.forEach { item ->
                    val ratio = (item.remainingKm.toFloat() / item.intervalKm.toFloat()).coerceIn(0.05f, 1f)
                    val color = when {
                        ratio < 0.20f -> StatusRed
                        ratio < 0.40f -> StatusAmber
                        else -> StatusGreen
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.localizedLabel(strings.language), color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "%,d km • %s".format(item.remainingKm, item.dueDateLabel),
                                color = color,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = color,
                            trackColor = theme.card
                        )
                    }
                }
            }
        }
    }
}
