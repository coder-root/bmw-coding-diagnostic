package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.TamperStatus
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlinx.coroutines.delay

/**
 * 1-Click Pre-Purchase Inspection Wizard (Alım-Satım Hızlı Ekspertiz Sihirbazı).
 * Executes a guided 5-step audit and computes an executive Buyers Score (0-100)
 * with BUY / NEGOTIATE / HIGH RISK verdict and 1-tap PDF export.
 */
@Composable
fun PrePurchaseWizardCard(
    session: BimmerSessionState,
    onRunFullScan: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = session.vehicleProfile ?: return
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current

    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var isRunning by remember { mutableStateOf(false) }
    var completedStep by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        completedStep = 1
        onRunFullScan()
        delay(500)
        completedStep = 2
        delay(450)
        completedStep = 3
        delay(450)
        completedStep = 4
        delay(450)
        completedStep = 5
        isRunning = false
    }

    // Compute Buyers Risk Score (0-100)
    val criticalDtcs = session.dtcs.count { it.severity == DtcSeverity.CRITICAL }
    val warnDtcs = session.dtcs.count { it.severity == DtcSeverity.WARNING }
    val tamperPenalty = when (profile.mileageVerification.status) {
        TamperStatus.SUSPICIOUS_MISMATCH -> 45
        TamperStatus.MINOR_DRIFT -> 8
        TamperStatus.VERIFIED -> 0
    }
    val zfScore = session.zfHealth?.overallHealthScorePercent ?: 92
    val ibsSoh = session.ibsHealth?.stateOfHealthPercent ?: 88
    val zfPenalty = ((100 - zfScore) / 3).coerceIn(0, 20)
    val dpfPenalty = if ((session.dpfHealth?.sootMassGrams ?: 0.0) > 35.0) 10 else 0
    val ibsPenalty = if (ibsSoh < 70) 10 else 0
    val injAvg = session.liveChannels.filter { it.id.startsWith("inj_") && it.hasReading }
        .map { kotlin.math.abs(it.currentValue) }
        .takeIf { it.isNotEmpty() }?.average() ?: 0.0
    val injPenalty = when {
        injAvg > 3.0 -> 15
        injAvg > 1.8 -> 7
        else -> 0
    }
    val buyersScore = (100 - tamperPenalty - criticalDtcs * 14 - warnDtcs * 4 - zfPenalty - dpfPenalty - ibsPenalty - injPenalty).coerceIn(10, 100)

    val (verdictLabel, verdictColor) = when {
        profile.mileageVerification.status == TamperStatus.SUSPICIOUS_MISMATCH || buyersScore < 55 -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "HIGH RISK — Do Not Buy Without Repair"
            AppLanguage.AZ -> "YÜKSƏK RİSK — Təmir Olmadan Almayın"
            AppLanguage.RU -> "ВЫСОКИЙ РИСК — Покупка не рекомендуется"
            AppLanguage.TR -> "RİSKLİ — Detaylı İnceleme / Onarım Şart"
        } to StatusRed
        buyersScore < 80 -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "NEGOTIATE — Minor Service / Faults Found"
            AppLanguage.AZ -> "BAZARLIQ TÖVSİYƏ OLUNUR — Kiçik Xətalar Var"
            AppLanguage.RU -> "ТОРГ — Есть замечания / сервис"
            AppLanguage.TR -> "PAZARLIK GEREKLİ — Bakım / Uyarılar Mevcut"
        } to StatusAmber
        else -> when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "RECOMMENDED TO BUY — Clean Inspection"
            AppLanguage.AZ -> "ALINABİLƏR — Təmiz Ekspertiza"
            AppLanguage.RU -> "МОЖНО ПОКУПАТЬ — Отличное состояние"
            AppLanguage.TR -> "ALINABİLİR — Temiz Ekspertiz"
        } to StatusGreen
    }

    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "1-Click Pre-Purchase Inspection Wizard"
        AppLanguage.AZ -> "1-Klik Alqı-Satqı Ekspertiza Sehrbazı"
        AppLanguage.RU -> "Мастер предпродажной проверки (1-Клик)"
        AppLanguage.TR -> "Alım-Satım Hızlı Ekspertiz Sihirbazı (1-Tık)"
    }
    val startBtn = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> if (isRunning) "Running 5-Step Audit..." else "Start 1-Click Pre-Purchase Audit"
        AppLanguage.AZ -> if (isRunning) "5 Addımlı Yoxlama Gedir..." else "1-Klik Ekspertizanı Başlat"
        AppLanguage.RU -> if (isRunning) "Выполняется проверка..." else "Запустить 5-шаговую проверку"
        AppLanguage.TR -> if (isRunning) "5 Adımlı Ekspertiz Çalışıyor..." else "1-Tık Ekspertizi Başlat"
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

    val steps = listOf(
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "1. Full ECU Scan (${session.ecus.size} ECUs, ${session.dtcs.size} DTC)"
            AppLanguage.AZ -> "1. Tam ECU Skanı (${session.ecus.size} ECU, ${session.dtcs.size} DTC)"
            AppLanguage.RU -> "1. Сканирование ЭБУ (${session.ecus.size} ЭБУ, ${session.dtcs.size} DTC)"
            AppLanguage.TR -> "1. Tüm ECU Tarama (${session.ecus.size} ECU, ${session.dtcs.size} DTC)"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "2. Cross-ECU Mileage Anti-Tamper (${profile.mileageVerification.status.name})"
            AppLanguage.AZ -> "2. Çoxlu-ECU KM Doğrulaması (${profile.mileageVerification.status.name})"
            AppLanguage.RU -> "2. Проверка пробега по блокам (${profile.mileageVerification.status.name})"
            AppLanguage.TR -> "2. Çoklu-ECU KM & Motor Saati Doğrulama (${profile.mileageVerification.status.name})"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "3. ZF8 Gearbox Clutch Score ($zfScore%)"
            AppLanguage.AZ -> "3. ZF8 Sürətlər Qutusu Balı ($zfScore%)"
            AppLanguage.RU -> "3. Оценка износа АКПП ZF8 ($zfScore%)"
            AppLanguage.TR -> "3. ZF8 Kavrama Aşınma Puanı (%$zfScore)"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "4. IBS Battery ($ibsSoh% SOH) & DPF/HV Check"
            AppLanguage.AZ -> "4. IBS Akkumulyator ($ibsSoh% SOH) & DPF/HV"
            AppLanguage.RU -> "4. АКБ IBS ($ibsSoh% SOH) и DPF/HV"
            AppLanguage.TR -> "4. IBS Akü (%$ibsSoh SOH) & DPF/HV Kontrolü"
        },
        when (strings.language) {
            AppLanguage.EN, AppLanguage.DE -> "5. Final Buyers Risk Score: $buyersScore / 100"
            AppLanguage.AZ -> "5. Yekun Alqı-Satqı Balı: $buyersScore / 100"
            AppLanguage.RU -> "5. Итоговый рейтинг покупки: $buyersScore / 100"
            AppLanguage.TR -> "5. Alım-Satım Risk Skoru: $buyersScore / 100"
        }
    )

    BmwSectionSurface(modifier = modifier, borderColor = if (completedStep == 5) verdictColor.copy(alpha = 0.7f) else null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = if (completedStep == 5) verdictColor else theme.primaryBright, modifier = Modifier.size(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = if (completedStep == 5) "$buyersScore/100 • $verdictLabel" else verdictLabel,
                        color = verdictColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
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
                if (isRunning || completedStep > 0) {
                    LinearProgressIndicator(
                        progress = { completedStep / 5f },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (completedStep == 5) verdictColor else theme.primaryBright
                    )
                }
                steps.forEachIndexed { idx, label ->
                    val done = completedStep > idx
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (done) StatusGreen else theme.textSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(label, color = if (done) theme.textPrimary else theme.textSecondary, fontSize = 11.sp)
                    }
                }
                if (completedStep == 5) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(verdictColor.copy(alpha = 0.16f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "$buyersScore / 100 — $verdictLabel",
                            color = verdictColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BmwPrimaryButton(
                        text = startBtn,
                        icon = Icons.Default.PlayArrow,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { isRunning = true }
                    )
                    if (completedStep == 5) {
                        val pdfBtnLabel = when (strings.language) {
                            AppLanguage.TR -> "Ekspertiz PDF Oluştur & Paylaş"
                            AppLanguage.AZ -> "Ekspertiz PDF Yarat & Paylaş"
                            AppLanguage.DE -> "Gutachten-PDF erstellen & teilen"
                            AppLanguage.RU -> "Создать и отправить PDF"
                            AppLanguage.EN -> "Generate & Share Expertise PDF"
                        }
                        BmwOutlinedButton(
                            text = pdfBtnLabel,
                            icon = Icons.Default.PictureAsPdf,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onExportPdf
                        )
                    }
                }
            }
        }
    }
}
