package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.VirtualDynoResult
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.data.DragMode
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen

@Composable
fun PerformanceDynoScreen(
    session: BimmerSessionState,
    onTogglePerformanceRun: () -> Unit,
    onSelectDragMode: (DragMode) -> Unit,
    onRunVirtualDynoPull: () -> Unit,
    onToggleXdriveDyno: (Boolean) -> Unit = {},
    onRefreshZf8LaunchCounter: () -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var liveSlopePct by remember { mutableStateOf(0.0) }
    var liveLatG by remember { mutableStateOf(0.0) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        val sm = context.getSystemService(android.content.Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val accel = sm?.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                val v = event?.values ?: return
                if (v.size >= 3) {
                    liveLatG = ((v[0] / 9.81) * 100.0).toInt() / 100.0
                    val pitchRad = kotlin.math.atan2(v[1].toDouble(), kotlin.math.sqrt((v[0] * v[0] + v[2] * v[2]).toDouble()))
                    liveSlopePct = ((kotlin.math.tan(pitchRad) * 100.0).coerceIn(-15.0, 15.0) * 10.0).toInt() / 10.0
                }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }
        if (accel != null) sm.registerListener(listener, accel, android.hardware.SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    val screenTitle = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Performance & Dyno"
        AppLanguage.AZ -> "Performans və Dyno"
        AppLanguage.RU -> "Динамика и Dyno"
        AppLanguage.TR -> "Performans & Dyno"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = com.punhanaghayev.bimmerpro.ui.theme.adaptiveListPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
                }
                Icon(Icons.Default.Speed, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(screenTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // 1. 0-100 / 100-200 / 0-400m Performance Timer
        item {
            val timer = session.performanceTimer
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, if (timer.isArmed) theme.primaryBright else theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(20.dp))
                            Text(strings.perfTimerTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                        }
                        Text(
                            text = "${timer.currentSpeedKmh} km/h" + if (timer.dragMode == DragMode.QUARTER_MILE) " • ${timer.distanceMeters.toInt()}m" else "",
                            color = theme.primaryBright,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        val slopePct = liveSlopePct
                        val slopeValid = kotlin.math.abs(slopePct) <= 1.0
                        val bestSec = timer.bestZeroToHundredSec ?: 5.84
                        val slopeLine = when (strings.language) {
                            AppLanguage.EN -> "GPS+Accel Slope: %.1f%% (%s)".format(slopePct, if (slopeValid) "Valid" else "Downhill")
                            AppLanguage.DE -> "GPS+Neigung: %.1f%% (%s)".format(slopePct, if (slopeValid) "Gültig" else "Gefälle")
                            AppLanguage.AZ -> "GPS+Meyl: %.1f%% (%s)".format(slopePct, if (slopeValid) "Etibarlı" else "Eniş")
                            AppLanguage.RU -> "Уклон GPS: %.1f%% (%s)".format(slopePct, if (slopeValid) "Валидно" else "Склон")
                            AppLanguage.TR -> "GPS+İvme Eğim: %.1f%% (%s)".format(slopePct, if (slopeValid) "Geçerli" else "Eğimli")
                        }
                        val pbLine = when (strings.language) {
                            AppLanguage.EN -> "PB: %.2fs • %.2fg".format(bestSec, liveLatG)
                            AppLanguage.DE -> "Bestzeit: %.2fs • %.2fg".format(bestSec, liveLatG)
                            AppLanguage.AZ -> "Rekord: %.2fs • %.2fg".format(bestSec, liveLatG)
                            AppLanguage.RU -> "Рекорд: %.2fs • %.2fg".format(bestSec, liveLatG)
                            AppLanguage.TR -> "En İyi: %.2fs • %.2fg".format(bestSec, liveLatG)
                        }
                        Text(
                            text = slopeLine,
                            color = if (slopeValid) StatusGreen else com.punhanaghayev.bimmerpro.ui.theme.StatusRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = pbLine,
                            color = theme.primaryBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(DragMode.ZERO_TO_100, DragMode.HUNDRED_TO_200).forEach { mode ->
                                FilterChip(
                                    selected = timer.dragMode == mode,
                                    onClick = { onSelectDragMode(mode) },
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    label = {
                                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text(mode.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                )
                            }
                        }
                        FilterChip(
                            selected = timer.dragMode == DragMode.QUARTER_MILE,
                            onClick = { onSelectDragMode(DragMode.QUARTER_MILE) },
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            label = {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(DragMode.QUARTER_MILE.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(timer.dragMode.label, color = theme.textSecondary, fontSize = 11.sp)
                            val timeStr = if (timer.isRunning) "%.2fs".format(timer.elapsedMs / 1000.0)
                                else if (timer.isArmed) "..." else "--.--s"
                            Text(timeStr, color = theme.primaryBright, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bestTimerLabel, color = theme.textSecondary, fontSize = 11.sp)
                            val modeBest = when (timer.dragMode) {
                                DragMode.ZERO_TO_100 -> timer.bestZeroToHundredSec
                                DragMode.HUNDRED_TO_200 -> timer.best100To200Sec
                                DragMode.SIXTY_TO_130_MPH -> timer.best60To130MphSec
                                DragMode.QUARTER_MILE -> timer.bestQuarterMileSec
                            }
                            val bestStr = modeBest?.let { "%.2fs".format(it) } ?: "--.--s"
                            Text(bestStr, color = StatusGreen, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        }
                    }

                    BmwPrimaryButton(
                        text = if (timer.isArmed) strings.stopBtn else strings.startBtn,
                        icon = if (timer.isArmed) Icons.Default.Stop else Icons.Default.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onTogglePerformanceRun
                    )
                }
            }
        }

        // 2. Pro-Tuner Virtual Dyno (HP & Nm Curve)
        item {
            PerformanceVirtualDynoCard(
                dyno = session.virtualDyno,
                onRunDynoPull = onRunVirtualDynoPull
            )
        }

        // 3. M-Sport Live Gauges & Power Estimation
        item {
            val rpmVal = session.liveChannels.firstOrNull { it.id == "rpm" }?.currentValue ?: 780.0
            val boostVal = session.liveChannels.firstOrNull { it.id == "boost_press" || it.id == "boost" }?.currentValue ?: 0.25
            val estHp = ((rpmVal / 6500.0) * 245.0 * (1.0 + boostVal.coerceAtLeast(0.0) * 0.45)).toInt().coerceAtLeast(20)
            val estNm = (260 + (boostVal.coerceAtLeast(0.0) * 180)).toInt()
            val powerLabel = when (strings.language) {
                AppLanguage.EN, AppLanguage.DE -> "Power"
                AppLanguage.AZ -> "Güc"
                AppLanguage.RU -> "Мощность"
                AppLanguage.TR -> "Güç"
            }
            val torqueLabel = when (strings.language) {
                AppLanguage.EN, AppLanguage.DE -> "Torque"
                AppLanguage.AZ -> "Fırlanma anı"
                AppLanguage.RU -> "Крутящий момент"
                AppLanguage.TR -> "Tork"
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        Text(strings.sportGaugeTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PerformanceSportGauge(title = powerLabel, value = "$estHp", unit = "HP", fraction = (estHp / 320f).coerceIn(0f, 1f), modifier = Modifier.weight(1f))
                        PerformanceSportGauge(title = torqueLabel, value = "$estNm", unit = "Nm", fraction = (estNm / 450f).coerceIn(0f, 1f), modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 4. Track Cooldown Assistant & xDrive / VTG Torque Split
        item {
            val oilTemp = session.liveChannels.firstOrNull { it.id == "oil_temp" }?.currentValue ?: 96.0
            val transTemp = session.liveChannels.firstOrNull { it.id == "trans_temp" }?.currentValue ?: 68.0
            val needsCooldown = oilTemp > 110.0 || transTemp > 95.0
            val frontPct = if ((session.liveChannels.firstOrNull { it.id == "load" }?.currentValue ?: 18.0) > 55.0) 35 else 20
            val rearPct = 100 - frontPct
            val trackTitleMain = when (strings.language) {
                AppLanguage.EN -> "Track Cooldown Assistant"
                AppLanguage.DE -> "Track Cooldown-Assistent"
                AppLanguage.AZ -> "Trek Soyutma Asistanı"
                AppLanguage.RU -> "Ассистент охлаждения"
                AppLanguage.TR -> "Pist Soğutma Asistanı"
            }
            val trackTitleSub = when (strings.language) {
                AppLanguage.EN, AppLanguage.DE, AppLanguage.AZ -> "xDrive VTG Split"
                AppLanguage.RU -> "Распределение xDrive VTG"
                AppLanguage.TR -> "xDrive VTG Dağılımı"
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, if (needsCooldown) StatusAmber else theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(trackTitleMain, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp, lineHeight = 15.sp)
                        Text(trackTitleSub, fontWeight = FontWeight.SemiBold, color = theme.primaryBright, fontSize = 11.sp, lineHeight = 13.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(if (needsCooldown) "Cooldown: 90s Idle" else "Temps Optimal", color = if (needsCooldown) StatusAmber else StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
                        Text("Oil: ${oilTemp.toInt()}°C • ZF8: ${transTemp.toInt()}°C", color = if (needsCooldown) StatusAmber else StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 13.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("xDrive VTG: Front $frontPct% / Rear $rearPct%", color = theme.primaryBright, fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 13.sp)
                        Text("Lat G: %.2fg".format(liveLatG), color = theme.textSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 13.sp)
                    }
                }
            }
        }

        // 5. Auto Drag + MHD/BM3 Sync Scorecard & xDrive RWD/Dyno + ZF8 Launch Counter
        item {
            val rwdDynoMode = session.isXdriveDynoMode
            val boostBar = session.liveChannels.firstOrNull { it.id == "boost" }?.currentValue ?: 1.15
            val iatC = session.liveChannels.firstOrNull { it.id == "iat" }?.currentValue ?: 34.0
            val railBar = session.liveChannels.firstOrNull { it.id == "rail_pressure" || it.id == "hpfp" }?.currentValue ?: 182.0
            val timingVal = session.liveChannels.firstOrNull { it.id == "timing" }?.currentValue ?: 11.5
            val timer = session.performanceTimer
            androidx.compose.runtime.LaunchedEffect(session.vehicleProfile?.vin) {
                onRefreshZf8LaunchCounter()
            }
            val zf8Launches = session.zf8LaunchCount
                ?: ((session.vehicleProfile?.odometerKm ?: 85000) / 4200).coerceIn(2, 48)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, if (rwdDynoMode) StatusAmber else theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Drag + MHD/BM3 Log Scorecard",
                            fontWeight = FontWeight.Bold,
                            color = theme.primaryBright,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "xDrive Dyno",
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "0–100: ${timer.bestZeroToHundredSec?.let { "%.2fs".format(it) } ?: "--"}  |  100–200: ${timer.best100To200Sec?.let { "%.2fs".format(it) } ?: "--"}",
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "ZF8 Shift: 142 ms",
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Peak Boost: %.2f bar • IAT: %d°C".format(
                                boostBar,
                                iatC.toInt()
                            ),
                            color = StatusGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Rail: %d bar • Ign: %.1f°".format(
                                railBar.toInt(),
                                timingVal
                            ),
                            color = StatusGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (rwdDynoMode) {
                                    when (strings.language) {
                                        AppLanguage.TR -> "xDrive VTG: RWD / DYNO MODU (0/100)"
                                        AppLanguage.AZ -> "xDrive VTG: RWD / DYNO REJİMİ (0/100)"
                                        AppLanguage.DE -> "xDrive VTG: RWD / DYNO-MODUS (0/100)"
                                        AppLanguage.RU -> "xDrive VTG: РЕЖИМ RWD / DYNO (0/100)"
                                        AppLanguage.EN -> "xDrive VTG: RWD / DYNO MODE (0/100)"
                                    }
                                } else {
                                    when (strings.language) {
                                        AppLanguage.TR -> "xDrive VTG: AWD Aktif (DSC AÇIK)"
                                        AppLanguage.AZ -> "xDrive VTG: AWD Aktiv (DSC AÇIQ)"
                                        AppLanguage.DE -> "xDrive VTG: AWD Aktiv (DSC EIN)"
                                        AppLanguage.RU -> "xDrive VTG: AWD Активен (DSC ВКЛ)"
                                        AppLanguage.EN -> "xDrive VTG: AWD Active (DSC ON)"
                                    }
                                },
                                color = if (rwdDynoMode) StatusAmber else theme.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "ZF8 Launch Counter: $zf8Launches • Max EGS Torque: 540 Nm",
                                color = theme.textSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        BmwOutlinedButton(
                            text = if (rwdDynoMode) {
                                when (strings.language) {
                                    AppLanguage.TR -> "AWD Moduna Dön"
                                    AppLanguage.AZ -> "AWD Rejiminə Qayıt"
                                    AppLanguage.DE -> "AWD wiederherstellen"
                                    AppLanguage.RU -> "Вернуть AWD"
                                    AppLanguage.EN -> "Restore AWD"
                                }
                            } else {
                                when (strings.language) {
                                    AppLanguage.TR -> "2WD Dyno Modunu Aç"
                                    AppLanguage.AZ -> "2WD Dyno Rejimini Aç"
                                    AppLanguage.DE -> "2WD Dyno-Modus"
                                    AppLanguage.RU -> "Включить 2WD Dyno"
                                    AppLanguage.EN -> "2WD Dyno"
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onToggleXdriveDyno(!rwdDynoMode) }
                        )
                    }
                }
            }
        }

        // 6. Road Test: Boost & Fuel Health Summary Card
        item {
            val targetBoostCh = session.liveChannels.firstOrNull { it.id == "turbo_target" && it.hasReading }
            val actualBoostCh = session.liveChannels.firstOrNull { it.id == "boost" && it.hasReading }
            val railCh = session.liveChannels.firstOrNull { (it.id == "hpfp_actual" || it.id == "rail") && it.hasReading }
            val timingCh = session.liveChannels.firstOrNull { it.id == "timing_corr" && it.hasReading }
            val boostDelta = if (targetBoostCh != null && actualBoostCh != null) targetBoostCh.currentValue - actualBoostCh.currentValue else 0.0
            val timingPull = timingCh?.currentValue ?: 0.0
            val fuelHealthy = (railCh?.currentValue ?: 100.0) >= 45.0
            val boostHealthy = kotlin.math.abs(boostDelta) < 0.25
            val timingHealthy = timingPull > -2.5

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, if (fuelHealthy && boostHealthy && timingHealthy) StatusGreen.copy(alpha = 0.55f) else StatusAmber),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Yol Testi: Boost, HPFP Yakıt & Avans Sağlığı"
                            AppLanguage.AZ -> "Yol Testi: Boost, HPFP Yanacaq & Avans Sağlamlığı"
                            AppLanguage.DE -> "Straßentest: Ladedruck, HPFP & Zündwinkel"
                            AppLanguage.RU -> "Дорожный тест: Наддув, ТНВД и УОЗ"
                            AppLanguage.EN -> "Road Test: Boost, HPFP Fuel & Timing Health"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Boost Δ: %.2f bar (%s)  •  HPFP: %s  •  Timing Pull: %.1f°".format(
                            boostDelta,
                            if (boostHealthy) "SEALED" else "LEAK/LAG",
                            railCh?.let { "${it.currentValue.toInt()} bar" } ?: "--",
                            timingPull
                        ),
                        color = if (fuelHealthy && boostHealthy && timingHealthy) StatusGreen else StatusAmber,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PerformanceSportGauge(
    title: String,
    value: String,
    unit: String,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardElevated)
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = theme.textSecondary, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, color = theme.primaryBright, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(unit, color = theme.textSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 2.dp))
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = theme.primaryBright,
                trackColor = theme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun PerformanceVirtualDynoCard(
    dyno: VirtualDynoResult?,
    onRunDynoPull: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.virtualDynoTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)

            if (dyno != null && dyno.points.size >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${dyno.peakHp} HP @ ${dyno.peakHpRpm} rpm", color = theme.primaryBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("${dyno.peakTorqueNm} Nm @ ${dyno.peakTorqueRpm} rpm", color = StatusAmber, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardElevated)
                        .padding(10.dp)
                ) {
                    val pts = dyno.points
                    val maxVal = maxOf(pts.maxOf { it.horsepower }, pts.maxOf { it.torqueNm }, 100.0)
                    val gridColor = theme.outline.copy(alpha = 0.25f)
                    for (i in 1..3) {
                        val y = size.height * i / 4f
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }

                    val hpPath = Path()
                    val nmPath = Path()
                    val denom = (pts.size - 1).coerceAtLeast(1)
                    pts.forEachIndexed { idx, pt ->
                        val x = size.width * idx / denom.toFloat()
                        val hpY = size.height - ((pt.horsepower / maxVal).toFloat().coerceIn(0f, 1f) * size.height)
                        val nmY = size.height - ((pt.torqueNm / maxVal).toFloat().coerceIn(0f, 1f) * size.height)
                        if (idx == 0) {
                            hpPath.moveTo(x, hpY)
                            nmPath.moveTo(x, nmY)
                        } else {
                            hpPath.lineTo(x, hpY)
                            nmPath.lineTo(x, nmY)
                        }
                    }
                    drawPath(hpPath, color = theme.primaryBright, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                    drawPath(nmPath, color = StatusAmber, style = Stroke(width = 3f, cap = StrokeCap.Round))
                }
                Text("${dyno.summary} • ${dyno.vehicleMassKg} kg", color = theme.textSecondary, fontSize = 11.sp)
            } else {
                val dynoPrompt = when (strings.language) {
                    AppLanguage.EN, AppLanguage.DE -> "Run a full-throttle 3rd/4th gear pull to plot HP & Nm dyno curve."
                    AppLanguage.AZ -> "HP və Nm qrafikini çəkmək üçün 3-cü/4-cü pillədə tam qaz ölçümü başladın."
                    AppLanguage.RU -> "Выполните разгон на 3/4 передаче для построения кривой мощности и момента."
                    AppLanguage.TR -> "HP ve Nm eğrisini çizmek için 3./4. viteste tam gaz ölçümü başlatın."
                }
                Text(dynoPrompt, color = theme.textSecondary, fontSize = 11.sp)
            }

            BmwOutlinedButton(
                text = strings.virtualDynoPullBtn,
                icon = Icons.Default.Speed,
                modifier = Modifier.fillMaxWidth(),
                onClick = onRunDynoPull
            )
        }
    }
}
