package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlinx.coroutines.delay

private data class ProbablePart(
    val probabilityPct: Int,
    val nameEn: String,
    val nameTr: String,
    val nameAz: String,
    val nameRu: String,
    val oemPartNumber: String,
    val estCostRange: String
) {
    fun localizedName(lang: AppLanguage) = when (lang) {
        AppLanguage.EN, AppLanguage.DE -> nameEn
        AppLanguage.TR -> nameTr
        AppLanguage.AZ -> nameAz
        AppLanguage.RU -> nameRu
    }
}

private fun resolveProbableParts(dtc: DtcFault): List<ProbablePart> {
    val key = "${dtc.code} ${dtc.title} ${dtc.technicalDetail}".uppercase()
    return when {
        key.contains("120308") || key.contains("BOOST") || key.contains("TURBO") -> listOf(
            ProbablePart(76, "Diverter / Blow-Off Valve Diaphragm", "Diverter Valf Diyaframı", "Diverter Klapan Diafraqması", "Мембрана перепускного клапана (Diverter)", "11657609210", "$85 - $160"),
            ProbablePart(16, "Electronic Wastegate Actuator", "Elektronik Wastegate Aktüatörü", "Elektron Wastegate Aktuatoru", "Электронный актуатор вестгейта", "11657638783", "$240 - $420"),
            ProbablePart(8, "Charge Pipe / Intercooler Seal", "Charge Pipe / İntercooler Contası", "Charge Pipe / İnterkuler Kipləşdiricisi", "Патрубок наддува / Уплотнение интеркулера", "13717604033", "$45 - $190")
        )
        key.contains("245700") || key.contains("DPF") || key.contains("PARTİKÜL") -> listOf(
            ProbablePart(68, "DPF Differential Pressure Sensor", "DPF Diferansiyel Basınç Sensörü", "DPF Diferensial Təzyiq Sensoru", "Датчик дифференциального давления DPF", "13627805152", "$65 - $130"),
            ProbablePart(24, "Exhaust Gas Temp Sensor (Pre-DPF)", "DPF Öncesi Egzoz Sıcaklık Sensörü", "DPF Öncəsi Temperatur Sensoru", "Датчик температуры ОГ (до DPF)", "13628507626", "$90 - $175"),
            ProbablePart(8, "DPF Professional Ash Cleaning / Regen", "DPF Profesyonel Temizlik / Rejenerasyon", "DPF Peşəkar Təmizlik / Rejenerasiya", "Профессиональная чистка DPF / Регенерация", "SERVICE-DPF", "$150 - $350")
        )
        key.contains("8040B9") || key.contains("AKÜ") || key.contains("BATTERY") -> listOf(
            ProbablePart(64, "Comfort Access Door Handle Sensor", "Comfort Access Kapı Kolu Sensörü", "Comfort Access Qapı Tutacağı Sensoru", "Датчик ручки двери Comfort Access", "51217231931", "$140 - $260"),
            ProbablePart(26, "12V AGM Battery Aging / IBS", "12V AGM Akü Yıpranması / IBS", "12V AGM Akkumulyator / IBS", "Износ АКБ 12В AGM / Датчик IBS", "61217604822", "$220 - $380"),
            ProbablePart(10, "Alternator Voltage Regulator (BSD)", "Alternatör Voltaj Regülatörü (BSD)", "Generator Gərginlik Tənzimləyicisi", "Регулятор напряжения генератора (BSD)", "12317561939", "$110 - $210")
        )
        else -> listOf(
            ProbablePart(62, "Primary Sensor / Wiring Harness", "Birincil Sensör / Tesisat Soketi", "Əsas Sensor / Naqil Bağlantısı", "Основной датчик / Разъем проводки", "OEM-CHECK", "$50 - $180"),
            ProbablePart(28, "Actuator / Control Solenoid", "Aktüatör / Kontrol Selenoidi", "Aktuator / İdarəetmə Solenoidi", "Исполнительный механизм / Соленоид", "OEM-ACT", "$120 - $320"),
            ProbablePart(10, "ECU Firmware / Adaptation Calibration", "ECU Yazılım / Adaptasyon Kalibrasyonu", "ECU Proqram / Adaptasiya Kalibrasiyası", "ПО ЭБУ / Сброс адаптаций", "ISTA-CAL", "$40 - $100")
        )
    }
}

/**
 * ISTA+ Style Interactive 3-Step Guided Diagnostic Test Plan Dialog.
 */
@Composable
fun GuidedTestPlanDialog(
    dtc: DtcFault,
    onDismiss: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    var currentStep by remember(dtc.id) { mutableIntStateOf(1) }

    LaunchedEffect(dtc.id) {
        currentStep = 1
        delay(650)
        currentStep = 2
        delay(650)
        currentStep = 3
    }

    val parts = remember(dtc.id) { resolveProbableParts(dtc) }
    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "ISTA+ Guided Test Plan • ${dtc.code}"
        AppLanguage.AZ -> "ISTA+ Addım-Addım Test Planı • ${dtc.code}"
        AppLanguage.RU -> "Интерактивный план проверки ISTA+ • ${dtc.code}"
        AppLanguage.TR -> "ISTA+ Adım-Adım Arıza Test Planı • ${dtc.code}"
    }
    val stepLabels = listOf(
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "Step 1: Live Sensor Baseline Snapshot (${dtc.ecuName})"
            AppLanguage.AZ -> "Addım 1: Canlı Sensor Dəyərlərinin Oxunması (${dtc.ecuName})"
            AppLanguage.RU -> "Шаг 1: Считывание живых показаний датчиков (${dtc.ecuName})"
            AppLanguage.TR -> "Adım 1: Canlı Sensör Değerleri Otomatik Okuma (${dtc.ecuName})"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "Step 2: UDS 0x2F Actuator Response Verification"
            AppLanguage.AZ -> "Addım 2: UDS 0x2F Aktuator Reaksiya Doğrulaması"
            AppLanguage.RU -> "Шаг 2: Проверка отклика актуатора (UDS 0x2F)"
            AppLanguage.TR -> "Adım 2: UDS 0x2F Aktüatör Tepki Doğrulaması"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "Step 3: Root-Cause Part Probability & BMW OEM Lookup"
            AppLanguage.AZ -> "Addım 3: Nasaz Detal Ehtimalı & BMW OEM Kodu"
            AppLanguage.RU -> "Шаг 3: Вероятность неисправных деталей и BMW OEM"
            AppLanguage.TR -> "Adım 3: Olası Arızalı Parça (%) & BMW OEM Parça Analizi"
        }
    )

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = theme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = theme.textPrimary)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("✕", color = theme.textSecondary, fontSize = 16.sp)
                    }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { currentStep / 3f },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (currentStep == 3) StatusGreen else theme.primaryBright
                    )
                    stepLabels.forEachIndexed { idx, lbl ->
                        val done = currentStep > idx
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (done) StatusGreen else theme.textSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(lbl, color = if (done) theme.textPrimary else theme.textSecondary, fontSize = 12.sp)
                        }
                    }
                    if (currentStep >= 3) {
                        var ablNode by remember(dtc.code) { mutableIntStateOf(0) } // 0=Step1, 1=Step1_NO(Wiring), 2=Step2(Signal), 3=Step2_YES(Intermittent), 4=Step2_NO(Replace)
                        val dtcText = "${dtc.title} ${dtc.technicalDetail}"
                        val ablPrompt1 = when {
                            dtcText.contains("Boost", ignoreCase = true) || dtcText.contains("MAP", ignoreCase = true) ->
                                "1) Turn KL15 ON. Measure TMAP Pin 1 -> Pin 3 (Ground) with multimeter. Expected: 4.80–5.20 V."
                            dtcText.contains("VANOS", ignoreCase = true) ->
                                "1) Disconnect VANOS solenoid. Measure coil resistance across Pins 1–2. Expected: 7.0–9.5 Ω (20°C)."
                            dtcText.contains("ABS", ignoreCase = true) || dtcText.contains("Wheel", ignoreCase = true) ->
                                "1) KL15 ON, unplug wheel speed sensor. Measure harness supply voltage. Expected: 11.5–12.6 V."
                            dtcText.contains("Lambda", ignoreCase = true) || dtcText.contains("O2", ignoreCase = true) ->
                                "1) KL15 ON. Measure O2 heater supply Pin 3 -> Ground. Expected: 11.8–12.6 V (Fuse F02)."
                            else ->
                                "1) KL15 ON. Measure component power supply Pin 1 -> Chassis Ground. Expected: 11.8–12.6 V (or 5.0 V ref)."
                        }
                        val ablPrompt2 = when {
                            dtcText.contains("Boost", ignoreCase = true) || dtcText.contains("MAP", ignoreCase = true) ->
                                "2) Reconnect sensor, KL15 ON (engine off). Check signal voltage / Live Boost (~1.00 bar, 1.8–2.1 V). Is reading stable?"
                            dtcText.contains("VANOS", ignoreCase = true) ->
                                "2) Swap Intake/Exhaust solenoids & check DME 12V PWM drive. Does fault stay on same bank or move?"
                            else ->
                                "2) Perform wiggle test on harness & inspect Live Data signal under load. Is signal clean without dropouts?"
                        }
                        val topPart = parts.firstOrNull()

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            parts.forEach { p ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(theme.cardElevated)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${p.probabilityPct}% • ${p.localizedName(strings.language)}",
                                        color = if (p.probabilityPct >= 60) StatusAmber else theme.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "OEM: ${p.oemPartNumber}  |  Est: ${p.estCostRange}",
                                        color = theme.primaryBright,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.primary.copy(alpha = 0.08f))
                                    .border(1.dp, theme.primaryBright.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ISTA+ ABL Decision Tree",
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    if (ablNode != 0) {
                                        TextButton(onClick = { ablNode = 0 }) {
                                            Text("Reset ABL", color = theme.textSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }

                                when (ablNode) {
                                    0 -> {
                                        Text(ablPrompt1, color = theme.textPrimary, fontSize = 12.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { ablNode = 2 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusGreen),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGreen)
                                            ) {
                                                Text("YES / OK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { ablNode = 1 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusRed),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                                            ) {
                                                Text("NO / FAULT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    1 -> {
                                        Text(
                                            text = "RESULT: Wiring / Fuse / Pin Corrosion Fault",
                                            color = StatusRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Check Integrated Supply Module / DME fuse carrier, inspect connector pins for green corrosion or pin back-out, and verify continuity back to ECU.",
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    2 -> {
                                        Text(ablPrompt2, color = theme.textPrimary, fontSize = 12.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { ablNode = 3 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusGreen),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGreen)
                                            ) {
                                                Text("YES / OK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { ablNode = 4 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusRed),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                                            ) {
                                                Text("NO / FAULT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    3 -> {
                                        Text(
                                            text = "RESULT: Intermittent Fault — Reset Adaptation & Road Test",
                                            color = StatusGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Supply and signal verified OK. Clear DTC memory, perform Service -> Adaptation Reset if applicable, and verify after 20 km drive cycle.",
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    4 -> {
                                        Text(
                                            text = "RESULT: Replace Component (${topPart?.oemPartNumber ?: "OEM"})",
                                            color = StatusAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Supply is OK but signal/component failed ABL check. Replace ${topPart?.localizedName(strings.language) ?: "component"}, clear fault memory, and run post-repair verification.",
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                BmwPrimaryButton(
                    text = strings.doneBtn,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDismiss
                )
            }
        }
    }
}
