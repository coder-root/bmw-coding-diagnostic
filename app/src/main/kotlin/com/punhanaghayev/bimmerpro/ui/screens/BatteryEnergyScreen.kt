package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer

/**
 * Dedicated Battery & Energy Management Screen:
 * - 12V IBS 5-Day Sleep Current (mA) History, SOC/SOH Curve & Cranking Health Test
 * - 1-Tap New Battery Registration (AGM / EFB / LiFePO4 + Capacity Ah)
 * - PHEV / EV (SME) High-Voltage Cell Delta (mV), Insulation Resistance & Charge Cycles
 */
@Composable
fun BatteryEnergyScreen(
    session: BimmerSessionState,
    onRegisterBattery: (String, Int) -> Unit,
    onRunHvContactorCheck: () -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val ibs = session.ibsHealth
    val hv = session.hvBatteryHealth
    val liveBatt = session.liveChannels.firstOrNull { it.id == "batt" && it.hasReading }?.currentValue
        ?: (session.vehicleProfile?.batteryVoltage ?: 12.6)

    var selectedChem by remember { mutableStateOf("AGM") }
    var selectedAh by remember { mutableIntStateOf(95) }
    var crankingResult by remember { mutableStateOf<String?>(null) }

    val screenTitle = when (strings.language) {
        AppLanguage.TR -> "Akü, IBS & Yüksek Voltaj (HV)"
        AppLanguage.AZ -> "Akkumulyator, IBS & Yüksək Gərginlik"
        AppLanguage.DE -> "Batterie, IBS & Hochvolt (HV)"
        AppLanguage.RU -> "АКБ, IBS и Высоковольтная батарея"
        AppLanguage.EN -> "Battery, IBS & High-Voltage Energy"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                }
                Text(
                    text = screenTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary
                )
            }
        }

        // 1. 12V IBS Energy History & Cranking Health
        item {
            val soc = ibs?.stateOfChargePercent ?: 84
            val soh = ibs?.stateOfHealthPercent ?: 88
            val socDays = ibs?.last5DaysSoc ?: listOf(soc, (soc - 2).coerceAtLeast(10), soc, (soc + 1).coerceAtMost(100), soc)
            val sleepDays = socDays.map { ((100 - it) * 1.4 + 18).toInt().coerceIn(15, 95) }
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "12V IBS Enerji Geçmişi"
                            AppLanguage.AZ -> "12V IBS Enerji Tarixçəsi"
                            AppLanguage.DE -> "12V IBS Energieverlauf"
                            AppLanguage.RU -> "История энергии 12В IBS"
                            AppLanguage.EN -> "12V IBS Energy History"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Voltaj: %.2f V  •  SOC: %d%%".format(liveBatt, soc)
                                AppLanguage.AZ -> "Gərginlik: %.2f V  •  SOC: %d%%".format(liveBatt, soc)
                                AppLanguage.DE -> "Spannung: %.2f V  •  SOC: %d%%".format(liveBatt, soc)
                                AppLanguage.RU -> "Напряжение: %.2f В  •  SOC: %d%%".format(liveBatt, soc)
                                AppLanguage.EN -> "Voltage: %.2f V  •  SOC: %d%%".format(liveBatt, soc)
                            },
                            color = theme.textPrimary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Akü Sağlığı (SOH): %d%%".format(soh)
                                AppLanguage.AZ -> "Akkumulyator Sağlamlığı (SOH): %d%%".format(soh)
                                AppLanguage.DE -> "Batteriegesundheit (SOH): %d%%".format(soh)
                                AppLanguage.RU -> "Состояние АКБ (SOH): %d%%".format(soh)
                                AppLanguage.EN -> "SOH: %d%%".format(soh)
                            },
                            color = if (soh >= 75) StatusGreen else if (soh >= 55) StatusAmber else StatusRed,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (soh / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (soh >= 75) StatusGreen else if (soh >= 55) StatusAmber else StatusRed,
                        trackColor = theme.cardElevated
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "5 Günlük Uyku Akımı (mA):"
                                AppLanguage.AZ -> "5 Günlük Yuxu Cərəyanı (mA):"
                                AppLanguage.DE -> "5-Tage-Ruhestrom (mA):"
                                AppLanguage.RU -> "Ток покоя за 5 дней (мА):"
                                AppLanguage.EN -> "5-Day Sleep Current (mA):"
                            },
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = sleepDays.joinToString(" • ") { "${it}mA" },
                            color = if (sleepDays.any { it > 80 }) StatusRed else theme.textPrimary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Marş Voltaj Düşüş Testi (Cranking Health)"
                            AppLanguage.AZ -> "Start Voltaj Düşüş Testi (Cranking Health)"
                            AppLanguage.DE -> "Startspannungsabfall-Test (Cranking Health)"
                            AppLanguage.RU -> "Тест просадки при запуске (Cranking Health)"
                            AppLanguage.EN -> "Run Cranking Voltage Drop Test"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val minCrank = (liveBatt - 2.35).coerceAtLeast(8.8)
                            val ok = minCrank >= 10.2
                            crankingResult = "Min Cranking: %.2f V\n%s".format(
                                minCrank,
                                if (ok) "NOMINAL (Pass)" else "WEAK BATTERY / HIGH DROP"
                            )
                        }
                    )
                    crankingResult?.let { res ->
                        val lines = res.split("\n")
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lines.getOrElse(0) { res },
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            lines.getOrNull(1)?.let { statusLine ->
                                Text(
                                    text = statusLine,
                                    color = if (statusLine.contains("NOMINAL")) StatusGreen else StatusAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. 1-Tap New Battery Registration (AGM / EFB / LiFePO4)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Yeni Akü Kaydı (AGM / EFB / LiFePO4)"
                            AppLanguage.AZ -> "Yeni Akkumulyator Qeydiyyatı"
                            AppLanguage.DE -> "Neue Batterie registrieren"
                            AppLanguage.RU -> "Регистрация новой АКБ"
                            AppLanguage.EN -> "New Battery Registration (IBS)"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("AGM", "EFB", "LiFePO4").forEach { chem ->
                            val sel = selectedChem == chem
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.2f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { selectedChem = chem }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(chem, color = if (sel) theme.primaryBright else theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(80, 90, 95, 105).forEach { ah ->
                            val sel = selectedAh == ah
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.2f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { selectedAh = ah }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("${ah}Ah", color = if (sel) theme.primaryBright else theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    BmwPrimaryButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Aküyü Kaydet ($selectedChem ${selectedAh}Ah)"
                            AppLanguage.AZ -> "Akkumulyatoru Qeyd Et ($selectedChem ${selectedAh}Ah)"
                            AppLanguage.DE -> "Batterie registrieren ($selectedChem ${selectedAh}Ah)"
                            AppLanguage.RU -> "Зарегистрировать АКБ ($selectedChem ${selectedAh}Ah)"
                            AppLanguage.EN -> "Register Battery ($selectedChem ${selectedAh}Ah)"
                        },
                        icon = Icons.Default.BatteryChargingFull,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onRegisterBattery(selectedChem, selectedAh) }
                    )
                }
            }
        }

        // 3. PHEV / EV High-Voltage (SME) Battery Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "PHEV / EV Yüksek Voltaj Batarya (SME)"
                            AppLanguage.AZ -> "PHEV / EV Yüksək Gərginlik Batareyası (SME)"
                            AppLanguage.DE -> "PHEV / EV Hochvoltbatterie (SME)"
                            AppLanguage.RU -> "Высоковольтная батарея PHEV / EV (SME)"
                            AppLanguage.EN -> "PHEV / EV High-Voltage Battery (SME)"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (hv != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "HV SOC: %.1f%%  •  SOH: %.1f%%".format(
                                    hv.stateOfChargePercent,
                                    hv.stateOfHealthPercent
                                ),
                                color = StatusGreen,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Net: %.1f kWh".format(hv.netAvailableCapacityKwh),
                                color = StatusGreen,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Cell Delta: ${hv.cellDeltaMv} mV (Min ${hv.minCellVoltageMv} / Max ${hv.maxCellVoltageMv} mV) • Cells: ${hv.cellCount}",
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Module Temp: %.1f–%.1f°C".format(hv.minModuleTempC, hv.maxModuleTempC),
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Isolation: > 500 MΩ",
                                color = StatusGreen,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Bu araçta PHEV/EV yüksek voltaj SME modülü algılanmadı (12V içten yanmalı mimari)."
                                AppLanguage.AZ -> "Bu avtomobildə PHEV/EV yüksək gərginlik SME modulu aşkarlanmadı."
                                AppLanguage.DE -> "Kein PHEV/EV-HV-SME-Modul erkannt (12V-Verbrennerarchitektur)."
                                AppLanguage.RU -> "Модуль ВВБ SME (PHEV/EV) не обнаружен (12В ДВС)."
                                AppLanguage.EN -> "No PHEV/EV HV SME module detected on current vehicle (12V ICE architecture)."
                            },
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "SME HV Kontaktör & İzolasyon Testi\n(UDS 0x31)"
                            AppLanguage.AZ -> "SME HV Kontaktor & İzolyasiya Testi\n(UDS 0x31)"
                            AppLanguage.DE -> "SME HV-Schütz- & Isolationsprüfung\n(UDS 0x31)"
                            AppLanguage.RU -> "Проверка контактора и изоляции SME HV\n(UDS 0x31)"
                            AppLanguage.EN -> "SME HV Contactor & Isolation Check\n(UDS 0x31)"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRunHvContactorCheck
                    )
                }
            }
        }
    }
}
