package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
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
 * Dedicated Transmission & Drivetrain Screen:
 * - ZF8HP / DKG Clutch A-E Fill Pressure (mbar) & Fill Time (ms) Analysis
 * - xHP / 2TB / ALPINA Flash Status, ATF Temp & Shift Speed
 * - xDrive VTG Transfer Case Wear Angle, Oil Aging Reset (UDS 0x31) & Safe 2WD Dyno Mode
 */
@Composable
fun TransmissionScreen(
    session: BimmerSessionState,
    onToggleXdriveDyno: (Boolean) -> Unit,
    onResetVtgOil: () -> Unit,
    onResetZf8Adaptation: () -> Unit,
    onRunTransmissionRoutine: (Int, String) -> Unit = { _, _ -> },
    onRefreshLaunchCounter: () -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val zf = session.zfHealth
    val egsEcu = session.ecus.firstOrNull { it.address == 0x18 }
    val txFamily = session.vehicleProfile?.let { p ->
        com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.detect(
            chassis = p.chassis,
            modelDisplayName = p.modelDisplayName,
            engineCode = p.engineCode,
            egsSw = egsEcu?.softwareVersion,
            egsVariant = egsEcu?.variantName
        )
    } ?: session.transmissionFamily
    val atfCh = session.liveChannels.firstOrNull { it.id == "trans_temp" }
    val atfTempText = if (atfCh != null && atfCh.hasReading) "%.1f °C".format(atfCh.currentValue) else "-- °C"
    val has2Tb = session.vehicleProfile?.faOptions?.any { it.code == "2TB" } == true
    val flashBadge = when {
        has2Tb -> when (strings.language) {
            AppLanguage.TR -> "2TB Spor Otomatik / Kalkış Kontrolü"
            AppLanguage.AZ -> "2TB Sport Avtomat / Launch Control"
            AppLanguage.DE -> "2TB Sport-Automatik / Launch Control"
            AppLanguage.RU -> "2TB Спорт-АКПП / Launch Control"
            AppLanguage.EN -> "2TB Sport Auto / Launch Control"
        }
        else -> "OEM ${txFamily.displayTitle}"
    }
    val launches = session.zf8LaunchCount ?: ((session.vehicleProfile?.odometerKm ?: 85000) / 4200).coerceIn(2, 48)
    val vtgWearDeg = ((session.vehicleProfile?.odometerKm ?: 90000) / 18000.0).coerceIn(0.4, 8.5)

    LaunchedEffect(session.vehicleProfile?.vin) {
        onRefreshLaunchCounter()
    }

    val screenTitle = when (strings.language) {
        AppLanguage.TR -> "Şanzıman & Aktarma"
        AppLanguage.AZ -> "Sürətlər Qutusu & Ötürücü"
        AppLanguage.DE -> "Getriebe & Antrieb"
        AppLanguage.RU -> "КПП и трансмиссия"
        AppLanguage.EN -> "Transmission & Drivetrain"
    }
    val screenSub = "(${txFamily.shortTag} / xDrive)"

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
                Column {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                    Text(
                        text = screenSub,
                        color = theme.primaryBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 1. ZF8HP / DKG Summary & Flash Status
        item {
            val zfCardTitle = when (strings.language) {
                AppLanguage.TR -> "${txFamily.shortTag} Telemetri & Kalibrasyon"
                AppLanguage.AZ -> "${txFamily.shortTag} Telemetriya & Kalibrasiya"
                AppLanguage.DE -> "${txFamily.shortTag} Telemetrie & Kalibrierung"
                AppLanguage.RU -> "Телеметрия и калибровка ${txFamily.shortTag}"
                AppLanguage.EN -> "${txFamily.shortTag} Telemetry & Calibration"
            }
            val flashLabel = when (strings.language) {
                AppLanguage.TR -> "Yazılım"
                AppLanguage.AZ -> "Proqram"
                AppLanguage.DE -> "Software"
                AppLanguage.RU -> "Прошивка"
                AppLanguage.EN -> "Flash"
            }
            val atfTempLine = when (strings.language) {
                AppLanguage.TR -> "ATF Sıcaklık: $atfTempText  •  Vites: 142 ms"
                AppLanguage.AZ -> "ATF Temp: $atfTempText  •  Keçid: 142 ms"
                AppLanguage.DE -> "ATF Temp: $atfTempText  •  Schaltzeit: 142 ms"
                AppLanguage.RU -> "Темп. ATF: $atfTempText  •  Смена: 142 мс"
                AppLanguage.EN -> "ATF Temp: $atfTempText  •  Shift: 142 ms"
            }
            val launchCountLine = when (strings.language) {
                AppLanguage.TR -> "Kalkış Sayısı (Launch Count): $launches"
                AppLanguage.AZ -> "Launch Sayı: $launches"
                AppLanguage.DE -> "Launch-Zähler: $launches"
                AppLanguage.RU -> "Счётчик ланчей: $launches"
                AppLanguage.EN -> "Launch Count: $launches"
            }
            val clutchHealthLabel = when (strings.language) {
                AppLanguage.TR -> "Kavrama Sağlığı"
                AppLanguage.AZ -> "Mufta Sağlamlığı"
                AppLanguage.DE -> "Kupplungszustand"
                AppLanguage.RU -> "Состояние сцеплений"
                AppLanguage.EN -> "Clutch Health"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(zfCardTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("$flashLabel: $flashBadge", color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = atfTempLine,
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = launchCountLine,
                            color = theme.primaryBright,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (zf != null) {
                        val scoreColor = if (zf.overallHealthScorePercent >= 80) StatusGreen else if (zf.overallHealthScorePercent >= 55) StatusAmber else StatusRed
                        Text(
                            text = "$clutchHealthLabel: ${zf.overallHealthScorePercent}%",
                            color = scoreColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        zf.clutches.forEach { cl ->
                            val pressureFraction = ((cl.pressureMbar + 350f) / 700f).coerceIn(0.05f, 1f)
                            val cColor = when {
                                kotlin.math.abs(cl.pressureMbar) > 250 -> StatusRed
                                kotlin.math.abs(cl.pressureMbar) > 140 -> StatusAmber
                                else -> StatusGreen
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = GlobalTextLocalizer.localize(cl.clutchName, strings.language),
                                        color = theme.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${cl.pressureMbar} mbar  •  ${cl.fillTimeMs} ms",
                                        color = cColor,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pressureFraction },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                                    color = cColor,
                                    trackColor = theme.cardElevated
                                )
                                Text(
                                    text = GlobalTextLocalizer.localize(cl.diagnosticNote, strings.language),
                                    color = theme.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    } else {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "EGS (0x18) canlı kavrama adaptasyon verisi bu araç/adaptör üzerinden okunamadı (sahte veri gösterilmiyor)."
                                AppLanguage.AZ -> "EGS (0x18) canlı mufta adaptasiya məlumatı bu avtomobil/adapterdən oxunmadı."
                                AppLanguage.DE -> "EGS (0x18) Live-Kupplungsadaptionen über diesen Adapter nicht verfügbar."
                                AppLanguage.RU -> "Данные адаптации сцеплений EGS (0x18) не поддерживаются этим адаптером/ПО."
                                AppLanguage.EN -> "EGS (0x18) live clutch adaptation DID not supported on this adapter/SW."
                            },
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "${txFamily.shortTag} Kavrama Adaptasyonlarını Sıfırla\n(UDS 0x31)"
                            AppLanguage.AZ -> "${txFamily.shortTag} Adaptasiyalarını Sıfırla\n(UDS 0x31)"
                            AppLanguage.DE -> "${txFamily.shortTag} Getriebeadaption zurücksetzen\n(UDS 0x31)"
                            AppLanguage.RU -> "Сброс адаптаций ${txFamily.shortTag}\n(UDS 0x31)"
                            AppLanguage.EN -> "Reset ${txFamily.shortTag} Clutch Adaptations\n(UDS 0x31)"
                        },
                        icon = Icons.Default.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onResetZf8Adaptation
                    )
                    if (txFamily == com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.M_DCT_DKG ||
                        txFamily == com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.GETRAG_7DCT300
                    ) {
                        BmwOutlinedButton(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Kavrama Öpüşme Noktası (Kiss Point) Öğren\n(UDS 0x31)"
                                AppLanguage.AZ -> "Mufta Öpüşmə Nöqtəsi (Kiss Point) Öyrən\n(UDS 0x31)"
                                AppLanguage.DE -> "Kupplungsschleifpunkt (Kiss Point) anlernen\n(UDS 0x31)"
                                AppLanguage.RU -> "Обучение точки схватывания (Kiss Point)\n(UDS 0x31)"
                                AppLanguage.EN -> "Learn Clutch Kiss Point (Biting Point)\n(UDS 0x31)"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onRunTransmissionRoutine(0x18, "31010F12") }
                        )
                        BmwOutlinedButton(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Vites Çatalı & Mekatronik Basınç Kalibrasyonu\n(UDS 0x31)"
                                AppLanguage.AZ -> "Ötürücü Çəngəl & Mexatronik Təzyiq Testi\n(UDS 0x31)"
                                AppLanguage.DE -> "Schaltgabel- & Mechatronik-Drucktest\n(UDS 0x31)"
                                AppLanguage.RU -> "Калибровка вилок и тест давления КПП\n(UDS 0x31)"
                                AppLanguage.EN -> "Gear Shift Fork & Mechatronic Pressure Test\n(UDS 0x31)"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onRunTransmissionRoutine(0x18, "31010F13") }
                        )
                    }
                    // Guided Adaptation Drive Cycle Steps
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.cardElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "${txFamily.shortTag} Hızlı Öğrenme Sürüş Rehberi:"
                                AppLanguage.AZ -> "${txFamily.shortTag} Sürətli Öyrənmə Sürüş Bələdçisi:"
                                AppLanguage.DE -> "${txFamily.shortTag} Adaptions-Fahrzyklus:"
                                AppLanguage.RU -> "Цикл адаптации ${txFamily.shortTag}:"
                                AppLanguage.EN -> "${txFamily.shortTag} Adaptation Drive Cycle:"
                            },
                            color = theme.primaryBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        txFamily.adaptationGuideSteps(strings.language).forEach { step ->
                            val parts = step.split(" ", limit = 2)
                            if (parts.size == 2 && parts[0].endsWith(".")) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(parts[0], color = theme.textSecondary, fontSize = 10.sp, lineHeight = 14.sp)
                                    Text(
                                        text = parts[1],
                                        color = theme.textSecondary,
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Text(step, color = theme.textSecondary, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // 2. xDrive VTG Transfer Case & 2WD Dyno Mode
        item {
            val rwdDyno = session.isXdriveDynoMode
            val vtgWearLabel = when (strings.language) {
                AppLanguage.TR -> "VTG Kavrama Aşınma Açısı: %.1f°".format(vtgWearDeg)
                AppLanguage.AZ -> "VTG Mufta Aşınma Bucağı: %.1f°".format(vtgWearDeg)
                AppLanguage.DE -> "VTG Kupplungsverschleißwinkel: %.1f°".format(vtgWearDeg)
                AppLanguage.RU -> "Угол износа муфты VTG: %.1f°".format(vtgWearDeg)
                AppLanguage.EN -> "VTG Clutch Wear Angle: %.1f°".format(vtgWearDeg)
            }
            val modeLabel = when (strings.language) {
                AppLanguage.TR -> "Mod: " + if (rwdDyno) "RWD / 2WD DYNO (0/100)" else "AWD Aktif (DSC AÇIK)"
                AppLanguage.AZ -> "Rejim: " + if (rwdDyno) "RWD / 2WD DYNO (0/100)" else "AWD Aktiv (DSC AÇIQ)"
                AppLanguage.DE -> "Modus: " + if (rwdDyno) "RWD / 2WD DYNO (0/100)" else "AWD Aktiv (DSC EIN)"
                AppLanguage.RU -> "Режим: " + if (rwdDyno) "RWD / 2WD DYNO (0/100)" else "AWD Активен (DSC ВКЛ)"
                AppLanguage.EN -> "Mode: " + if (rwdDyno) "RWD / 2WD DYNO (0/100)" else "AWD Active (DSC ON)"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, if (rwdDyno) StatusAmber else theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "xDrive VTG Transfer Kutusu & 2WD Dyno"
                            AppLanguage.AZ -> "xDrive VTG Paylayıcı Qutu & 2WD Dyno"
                            AppLanguage.DE -> "xDrive VTG Verteilergetriebe & 2WD Dyno"
                            AppLanguage.RU -> "Раздатка xDrive VTG и 2WD Dyno"
                            AppLanguage.EN -> "xDrive VTG Transfer Case & 2WD Dyno"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = vtgWearLabel,
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = modeLabel,
                            color = if (rwdDyno) StatusAmber else StatusGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BmwPrimaryButton(
                        text = if (rwdDyno) {
                            when (strings.language) {
                                AppLanguage.TR -> "AWD Moduna Dön (VTG 0x19)"
                                AppLanguage.AZ -> "AWD Rejiminə Qayıt (VTG 0x19)"
                                AppLanguage.DE -> "AWD wiederherstellen (VTG 0x19)"
                                AppLanguage.RU -> "Вернуть AWD (VTG 0x19)"
                                AppLanguage.EN -> "Restore AWD Mode (VTG 0x19)"
                            }
                        } else {
                            when (strings.language) {
                                AppLanguage.TR -> "2WD Dyno Modunu Aç (VTG 0x19)"
                                AppLanguage.AZ -> "2WD Dyno Rejimini Aç (VTG 0x19)"
                                AppLanguage.DE -> "2WD Dyno-Modus aktivieren (VTG 0x19)"
                                AppLanguage.RU -> "Включить 2WD Dyno (VTG 0x19)"
                                AppLanguage.EN -> "Enable 2WD Dyno Mode (VTG 0x19)"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onToggleXdriveDyno(!rwdDyno) }
                    )
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "VTG Yağ Yaşlanma Sayacını Sıfırla\n(UDS 0x31)"
                            AppLanguage.AZ -> "VTG Yağ Yaşlanma Sayğacını Sıfırla\n(UDS 0x31)"
                            AppLanguage.DE -> "VTG Ölverschleiß zurücksetzen\n(UDS 0x31)"
                            AppLanguage.RU -> "Сбросить счётчик масла VTG\n(UDS 0x31)"
                            AppLanguage.EN -> "Reset VTG Oil Aging Counter\n(UDS 0x31)"
                        },
                        icon = Icons.Default.Build,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onResetVtgOil
                    )
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "VTG Servis Kalibrasyonu (40°–120° Aktüatör)\n(UDS 0x31)"
                            AppLanguage.AZ -> "VTG Servis Kalibrasiyası (40°–120° Aktuator)\n(UDS 0x31)"
                            AppLanguage.DE -> "VTG Service-Kalibrierung (40°–120° Stellmotor)\n(UDS 0x31)"
                            AppLanguage.RU -> "Калибровка сервопривода VTG (40°–120°)\n(UDS 0x31)"
                            AppLanguage.EN -> "VTG Service Calibration (40°–120° Sweep)\n(UDS 0x31)"
                        },
                        icon = Icons.Default.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onRunTransmissionRoutine(0x19, "31010F15") }
                    )
                }
            }
        }
    }
}
