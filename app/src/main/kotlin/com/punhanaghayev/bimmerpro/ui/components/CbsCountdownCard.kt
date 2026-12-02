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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.PaddingValues
import com.punhanaghayev.bimmerpro.data.CbsServiceItem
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
    cbsItems: List<CbsServiceItem> = emptyList(),
    onReadCbsData: () -> Unit = {},
    onResetCbsItem: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var pendingResetId by remember { mutableStateOf<String?>(null) }

    val isEv = profile.chassis.family == SeriesFamily.I_SERIES ||
        profile.chassis == BmwChassis.U11 ||
        profile.engineCode.contains("eDrive", ignoreCase = true) ||
        profile.engineCode.contains("Electric", ignoreCase = true)

    val lastOilKm = serviceHistory.firstOrNull()?.mileageKm ?: (profile.odometerKm - 7_200).coerceAtLeast(0)
    val oilDriven = (profile.odometerKm - lastOilKm).coerceIn(0, 15_000)
    val oilRemain = (15_000 - oilDriven).coerceAtLeast(500)

    val allItems = remember(profile.odometerKm, lastOilKm, isEv, cbsItems) {
        if (cbsItems.isNotEmpty()) {
            cbsItems
        } else {
            listOf(
                CbsServiceItem("oil", "Engine Oil & Filter", "Motoröl & Filter", "Motor Yağı & Filtre", "Mühərrik Yağı & Filtr", "Моторное масло и фильтр", oilRemain, 15_000, "08/2027", 0x1700, 0x0F01, iceOnly = true),
                CbsServiceItem("front_brakes", "Front Brake Pads", "Bremsbeläge vorn", "Ön Fren Balataları", "Ön Əyləc Bəndləri", "Передние тормозные колодки", 18_400, 40_000, "11/2027", 0x1701, 0x0F02),
                CbsServiceItem("rear_brakes", "Rear Brake Pads", "Bremsbeläge hinten", "Arka Fren Balataları", "Arxa Əyləc Bəndləri", "Задние тормозные колодки", 6_200, 40_000, "04/2027", 0x1702, 0x0F03),
                CbsServiceItem("brake_fluid", "Brake Fluid", "Bremsflüssigkeit", "Fren Hidroliği", "Əyləc Mayesi", "Тормозная жидкость", 14_000, 30_000, "09/2027", 0x1703, 0x0F04),
                CbsServiceItem("vehicle_check", "Vehicle Check (CBS)", "Fahrzeug-Check (CBS)", "Araç Genel Kontrolü (CBS)", "Avtomobil Ümumi Yoxlanışı (CBS)", "Осмотр автомобиля (CBS)", 24_500, 50_000, "03/2028", 0x1704, 0x0F05)
            ).filter { !isEv || !it.iceOnly }
        }
    }

    pendingResetId?.let { resetId ->
        val item = allItems.firstOrNull { it.id == resetId }
        val itemTitle = when (strings.language) {
            AppLanguage.EN -> item?.labelEn ?: "CBS Item"
            AppLanguage.DE -> item?.labelDe ?: "CBS-Eintrag"
            AppLanguage.TR -> item?.labelTr ?: "CBS Kalemi"
            AppLanguage.AZ -> item?.labelAz ?: "CBS Bəndi"
            AppLanguage.RU -> item?.labelRu ?: "Пункт CBS"
        }
        val confirmTitle = when (strings.language) {
            AppLanguage.EN -> "Reset CBS Interval"
            AppLanguage.DE -> "CBS-Intervall zurücksetzen"
            AppLanguage.AZ -> "CBS İntervalını Sıfırla"
            AppLanguage.RU -> "Сбросить интервал CBS"
            AppLanguage.TR -> "CBS Bakımını Sıfırla"
        }
        val confirmBody = when (strings.language) {
            AppLanguage.EN -> "Reset '$itemTitle' maintenance counter in KOMBI (0x60)?"
            AppLanguage.DE -> "Wartungszähler '$itemTitle' im KOMBI (0x60) zurücksetzen?"
            AppLanguage.AZ -> "'$itemTitle' servis sayğacını KOMBI (0x60) daxilində sıfırlamaq istəyirsiniz?"
            AppLanguage.RU -> "Сбросить счётчик '$itemTitle' в KOMBI (0x60)?"
            AppLanguage.TR -> "'$itemTitle' bakım sayacını KOMBI (0x60) üzerinden sıfırlamak istiyor musunuz?"
        }
        val resetAction = when (strings.language) {
            AppLanguage.EN -> "Reset"
            AppLanguage.DE -> "Zurücksetzen"
            AppLanguage.AZ -> "Sıfırla"
            AppLanguage.RU -> "Сбросить"
            AppLanguage.TR -> "Sıfırla"
        }
        AlertDialog(
            onDismissRequest = { pendingResetId = null },
            title = { Text(confirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(confirmBody) },
            confirmButton = {
                TextButton(onClick = {
                    val id = resetId
                    pendingResetId = null
                    onResetCbsItem(id)
                }) {
                    Text(resetAction, color = theme.primaryBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingResetId = null }) { Text(strings.cancelBtn) }
            }
        )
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
                val readBtnLabel = when (strings.language) {
                    AppLanguage.EN -> "Read CBS Data (KOMBI 0x60)"
                    AppLanguage.DE -> "CBS-Daten lesen (KOMBI 0x60)"
                    AppLanguage.AZ -> "CBS Məlumatlarını Oxu (KOMBI 0x60)"
                    AppLanguage.RU -> "Считать данные CBS (KOMBI 0x60)"
                    AppLanguage.TR -> "CBS Verilerini Oku (KOMBI 0x60)"
                }
                val resetBtnLabel = when (strings.language) {
                    AppLanguage.EN -> "Reset"
                    AppLanguage.DE -> "Reset"
                    AppLanguage.AZ -> "Sıfırla"
                    AppLanguage.RU -> "Сброс"
                    AppLanguage.TR -> "Sıfırla"
                }
                OutlinedButton(
                    onClick = onReadCbsData,
                    modifier = Modifier.fillMaxWidth().height(34.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(readBtnLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                allItems.forEach { item ->
                    val ratio = (item.remainingKm.toFloat() / item.intervalKm.toFloat()).coerceIn(0.05f, 1f)
                    val color = when {
                        ratio < 0.20f -> StatusRed
                        ratio < 0.40f -> StatusAmber
                        else -> StatusGreen
                    }
                    val itemLabel = when (strings.language) {
                        AppLanguage.EN -> item.labelEn
                        AppLanguage.DE -> item.labelDe
                        AppLanguage.TR -> item.labelTr
                        AppLanguage.AZ -> item.labelAz
                        AppLanguage.RU -> item.labelRu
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
                            Text(
                                text = itemLabel,
                                color = theme.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "%,d km • %s".format(item.remainingKm, item.dueDateLabel),
                                color = color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = { pendingResetId = item.id },
                                modifier = Modifier.height(26.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(resetBtnLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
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
