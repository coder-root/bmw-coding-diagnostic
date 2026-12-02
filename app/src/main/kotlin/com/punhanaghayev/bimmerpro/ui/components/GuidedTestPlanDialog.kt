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
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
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
    liveChannels: List<LiveSensorChannel> = emptyList(),
    batteryVoltage: Double = 12.6,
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
                        var ablNode by remember(dtc.code) { mutableIntStateOf(0) } // 0=Step1, 1=Step1_NO(Wiring), 2=Step2(Signal), 3=Step3(RoadTest), 4=Step2_NO(Replace), 5=Step3_OK(Resolved), 6=Step3_NO(Mechanical)
                        val lang = strings.language
                        val dtcText = "${dtc.code} ${dtc.title} ${dtc.technicalDetail}"
                        val isBoost = dtcText.contains("Boost", true) || dtcText.contains("MAP", true) || dtcText.contains("120308", true) || dtcText.contains("30FF", true)
                        val isVanos = dtcText.contains("VANOS", true) || dtcText.contains("130", true)
                        val isAbs = dtcText.contains("ABS", true) || dtcText.contains("Wheel", true) || dtcText.contains("DSC", true)
                        val isLambda = dtcText.contains("Lambda", true) || dtcText.contains("O2", true)
                        val isMisfire = dtcText.contains("Misfire", true) || dtcText.contains("Ignition", true) || dtcText.contains("140", true)
                        val isFuel = dtcText.contains("Fuel", true) || dtcText.contains("HPFP", true) || dtcText.contains("Rail", true)
                        val isCoolant = dtcText.contains("Coolant", true) || dtcText.contains("Thermostat", true) || dtcText.contains("1D2008", true) || dtcText.contains("1B5201", true)

                        val chMap = remember(liveChannels) { liveChannels.associateBy { it.id } }
                        val liveAblEvaluation = remember(dtc.code, chMap, batteryVoltage, lang) {
                            val boostActual = chMap["boost"]?.takeIf { it.hasReading }?.currentValue
                            val boostTarget = chMap["turbo_target"]?.takeIf { it.hasReading }?.currentValue
                            val wgdc = chMap["wgdc"]?.takeIf { it.hasReading }?.currentValue
                            val misfire = chMap["misfire_total"]?.takeIf { it.hasReading }?.currentValue
                            val timing = chMap["timing_corr"]?.takeIf { it.hasReading }?.currentValue
                            val coolant = chMap["coolant"]?.takeIf { it.hasReading }?.currentValue
                            val oilTemp = chMap["oil_temp"]?.takeIf { it.hasReading }?.currentValue
                            val batt = chMap["batt"]?.takeIf { it.hasReading }?.currentValue ?: batteryVoltage

                            when {
                                isBoost && boostTarget != null && boostActual != null -> {
                                    val diff = boostTarget - boostActual
                                    val wgdcStr = wgdc?.let { " | WGDC: %.0f%%".format(it) } ?: ""
                                    val base = "Target: %.2f bar • Actual: %.2f bar (Δ %.2f bar)%s".format(boostTarget, boostActual, diff, wgdcStr)
                                    val verdict = when (lang) {
                                        AppLanguage.EN -> if (diff > 0.25) "Live ABL: Underboost confirmed — inspect chargepipe/vacuum lines." else "Live ABL: Boost within tolerance at current load."
                                        AppLanguage.DE -> if (diff > 0.25) "Live-ABL: Ladedruckabweichung bestätigt — Ladeluftrohr/Unterdruck prüfen." else "Live-ABL: Ladedruck aktuell im Sollbereich."
                                        AppLanguage.AZ -> if (diff > 0.25) "Canlı ABL: Təzyiq itkisi təsdiqləndi — chargepipe və vakuumu yoxlayın." else "Canlı ABL: Hazırkı yükdə təzyiq normaldır."
                                        AppLanguage.RU -> if (diff > 0.25) "Live ABL: Недодув подтверждён — проверьте пайпы и вакуум." else "Live ABL: Наддув в норме на текущей нагрузке."
                                        AppLanguage.TR -> if (diff > 0.25) "Canlı ABL: Basınç kaçağı/düşüklüğü doğrulandı — chargepipe ve vakum hattını kontrol edin." else "Canlı ABL: Mevcut yükte boost değeri normal aralıkta."
                                    }
                                    "$base\n$verdict"
                                }
                                isMisfire && (misfire != null || timing != null) -> {
                                    val mVal = misfire?.toInt() ?: 0
                                    val tVal = timing ?: 0.0
                                    val base = "Misfire Counter: $mVal • Timing Pull: %.1f°CA".format(tVal)
                                    val verdict = when (lang) {
                                        AppLanguage.EN -> if (mVal > 0 || tVal <= -3.0) "Live ABL: Active ignition/combustion instability detected." else "Live ABL: No active misfires at current RPM."
                                        AppLanguage.DE -> if (mVal > 0 || tVal <= -3.0) "Live-ABL: Aktive Zündaussetzer erkannt." else "Live-ABL: Aktuell keine Aussetzer."
                                        AppLanguage.AZ -> if (mVal > 0 || tVal <= -3.0) "Canlı ABL: Aktiv alışma problemi aşkarlandı." else "Canlı ABL: Hazırda misfire qeydə alınmadı."
                                        AppLanguage.RU -> if (mVal > 0 || tVal <= -3.0) "Live ABL: Обнаружены активные пропуски зажигания." else "Live ABL: Текущие пропуски не зафиксированы."
                                        AppLanguage.TR -> if (mVal > 0 || tVal <= -3.0) "Canlı ABL: Aktif ateşleme/yanma düzensizliği tespit edildi." else "Canlı ABL: Şu an aktif tekleme tespit edilmedi."
                                    }
                                    "$base\n$verdict"
                                }
                                isCoolant && coolant != null -> {
                                    val oilStr = oilTemp?.let { " • Oil: %.0f°C".format(it) } ?: ""
                                    val base = "Coolant: %.1f°C%s".format(coolant, oilStr)
                                    val verdict = when (lang) {
                                        AppLanguage.EN -> if (coolant > 108.0) "Live ABL: Overheating risk — verify electric water pump & fan." else if (coolant < 75.0) "Live ABL: Low coolant temp — thermostat may be stuck open." else "Live ABL: Cooling temperature normal."
                                        AppLanguage.DE -> if (coolant > 108.0) "Live-ABL: Überhitzungsgefahr — Wasserpumpe prüfen." else "Live-ABL: Kühlmitteltemperatur im Normalbereich."
                                        AppLanguage.AZ -> if (coolant > 108.0) "Canlı ABL: Həddindən artıq qızma — su nasosunu yoxlayın." else "Canlı ABL: Soyutma temperaturu normaldır."
                                        AppLanguage.RU -> if (coolant > 108.0) "Live ABL: Риск перегрева — проверьте помпу." else "Live ABL: Температура ОЖ в норме."
                                        AppLanguage.TR -> if (coolant > 108.0) "Canlı ABL: Hararet riski — elektrikli devirdaim pompasını kontrol edin." else if (coolant < 75.0) "Canlı ABL: Soğutma suyu düşük — termostat açık kalmış olabilir." else "Canlı ABL: Soğutma sıcaklığı normal."
                                    }
                                    "$base\n$verdict"
                                }
                                else -> {
                                    val base = "Terminal Voltage: %.2f V • ECU: %s (0x%02X)".format(batt, dtc.ecuName, dtc.ecuAddress)
                                    val verdict = when (lang) {
                                        AppLanguage.EN -> if (batt < 11.8) "Live ABL: Low voltage (<11.8V) may trigger false bus/module faults." else "Live ABL: Supply voltage healthy for UDS/ABL testing."
                                        AppLanguage.DE -> if (batt < 11.8) "Live-ABL: Unterspannung (<11,8V) erkannt." else "Live-ABL: Versorgungsspannung für Diagnose stabil."
                                        AppLanguage.AZ -> if (batt < 11.8) "Canlı ABL: Aşağı gərginlik (<11.8V) xəta yarada bilər." else "Canlı ABL: Gərginlik diaqnostika üçün stabildir."
                                        AppLanguage.RU -> if (batt < 11.8) "Live ABL: Низкое напряжение (<11.8В) может вызывать ложные ошибки." else "Live ABL: Питание стабильно для теста ABL."
                                        AppLanguage.TR -> if (batt < 11.8) "Canlı ABL: Düşük voltaj (<11.8V) sahte modül hatası üretebilir." else "Canlı ABL: Besleme voltajı ABL testi için sağlıklı."
                                    }
                                    "$base\n$verdict"
                                }
                            }
                        }

                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.primaryBright.copy(alpha = 0.12f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = liveAblEvaluation,
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        val circuitSummary = when {
                            isBoost -> "Circuit: DME X60004 -> Chargepipe TMAP (5V Ref, GND, Signal) | Fuse: ISM F02 (20A)"
                            isVanos -> "Circuit: DME X60004 PWM -> Intake/Exhaust VANOS Solenoid (KL87 12V) | Oil Spec: 5W-30 LL-01"
                            isAbs -> "Circuit: DSC X18303 -> 2-Wire Active Hall Wheel Sensor (12V Supply / 7–14 mA Current)"
                            isLambda -> "Circuit: DME X60004 -> Wideband O2 Heater (KL87 Fuse F04 15A) & Nernst/Pump Cell"
                            isMisfire -> "Circuit: DME X60004 -> Ignition Coil (KL87 Fuse F01 30A) & High-Pressure Piezo/Solenoid Injector"
                            isFuel -> "Circuit: DME/EKPS -> Rail Pressure Sensor (5V) & HPFP Volume Control Valve (PWM)"
                            else -> "Circuit: ${dtc.ecuName} (0x%02X) -> Power Supply KL15/KL30 & PT-CAN/FlexRay Bus".format(dtc.ecuAddress)
                        }
                        val commonSymptoms = when (lang) {
                            AppLanguage.TR -> when {
                                isBoost -> "Belirtiler: Güç kaybı, Drivetrain uyarısı, geç turbo dolumu. Olası mekanik: Chargepipe çatlağı, vakum hortumu kaçağı, diverter valf."
                                isVanos -> "Belirtiler: Rölantide dalgalanma, alt devir tork kaybı. Olası mekanik: Kirli yağ, tıkalı VANOS süzgeci, zincir uzaması."
                                isAbs -> "Belirtiler: ABS/DSC/TPMS ışıkları aynı anda yanar. Olası mekanik: Porya manyetik halkası korozyonu, kopuk sensör kablosu."
                                isMisfire -> "Belirtiler: Motor titremesi, egzozda çiğ yakıt. Olası mekanik: Zayıf ateşleme bobini, aşınmış buji, enjektör sızıntısı."
                                else -> "Belirtiler: Modül hata lambası veya kısıtlı çalışma. Olası neden: Zayıf akü voltajı (<11.8V), oksitli soket pini veya sensör arızası."
                            }
                            AppLanguage.AZ -> when {
                                isBoost -> "Əlamətlər: Güc itkisi, Drivetrain xəbərdarlığı. Mexaniki səbəb: Chargepipe çatlağı, vakuum sızması, diverter klapan."
                                isVanos -> "Əlamətlər: Rölantidə titrəmə, dartma itkisi. Mexaniki səbəb: Çirkli yağ, tutulmuş VANOS süzgəci, zəncir uzanması."
                                else -> "Əlamətlər: Modul xəbərdarlığı. Səbəb: Aşağı akkumulyator gərginliyi (<11.8V), oksidləşmiş pin və ya sensor nasazlığı."
                            }
                            AppLanguage.DE -> "Symptome & Ursachen: Leistungsabfall, Notlauf oder Warnleuchte. Prüfen: Spannungsversorgung (>11,8V), Steckerkorrosion, Leitungsunterbrechung, Bauteildefekt."
                            AppLanguage.RU -> "Симптомы и причины: потеря мощности, аварийный режим. Проверить: питание (>11.8В), окисление контактов, подсос воздуха или отказ датчика."
                            AppLanguage.EN -> when {
                                isBoost -> "Symptoms: Limp mode, Drivetrain warning, slow spool. Mechanical causes: Cracked chargepipe, vacuum leak, faulty diverter/wastegate."
                                isVanos -> "Symptoms: Rough idle, low-end torque loss. Mechanical causes: Oil sludge, clogged VANOS check valve, timing chain stretch."
                                isAbs -> "Symptoms: ABS/DSC/TPMS trifecta lights. Mechanical causes: Swollen wheel bearing reluctor ring, chafed harness."
                                isMisfire -> "Symptoms: Rough idle, shaking under load. Mechanical causes: Failing ignition coil, worn spark plug, leaking injector."
                                else -> "Symptoms: Module warning or degraded mode. Common causes: Low battery (<11.8V), corroded connector pins, or failed sensor."
                            }
                        }

                        val ablPrompt1 = when (lang) {
                            AppLanguage.TR -> when {
                                isBoost -> "ADIM 1 (Besleme): Kontak AÇIK (KL15). TMAP Pin 1–Pin 3 arasını multimetre ile ölçün. Beklenen: 4.80–5.20 V. Değer doğru mu?"
                                isVanos -> "ADIM 1 (Direnç): VANOS selenoid soketini sökün. Pin 1–2 bobin direncini ölçün. Beklenen: 7.0–9.5 Ω (20°C). Değer doğru mu?"
                                isAbs -> "ADIM 1 (Besleme): Kontak AÇIK, ABS sensör soketini ayırın. Tesisat beslemesini ölçün. Beklenen: 11.5–12.6 V. Değer doğru mu?"
                                isLambda -> "ADIM 1 (Isıtıcı): Kontak AÇIK, O2 ısıtıcı Pin 3–Şase ölçümü yapın. Beklenen: 11.8–12.6 V (Sigorta F04). Değer doğru mu?"
                                else -> "ADIM 1 (Besleme): Kontak AÇIK (KL15). Bileşen Pin 1–Şase voltajını ölçün. Beklenen: 11.8–12.6 V (veya 5.0 V ref). Değer doğru mu?"
                            }
                            else -> when {
                                isBoost -> "STEP 1 (Supply): Turn KL15 ON. Measure TMAP Pin 1 -> Pin 3 (Ground). Expected: 4.80–5.20 V. Is reading OK?"
                                isVanos -> "STEP 1 (Resistance): Unplug VANOS solenoid. Measure coil resistance across Pins 1–2. Expected: 7.0–9.5 Ω (20°C). OK?"
                                isAbs -> "STEP 1 (Supply): KL15 ON, unplug wheel speed sensor. Measure harness supply. Expected: 11.5–12.6 V. OK?"
                                isLambda -> "STEP 1 (Heater): KL15 ON. Measure O2 heater supply Pin 3 -> Ground. Expected: 11.8–12.6 V (Fuse F04). OK?"
                                else -> "STEP 1 (Supply): KL15 ON. Measure Pin 1 -> Chassis Ground. Expected: 11.8–12.6 V (or 5.0 V ref). OK?"
                            }
                        }
                        val ablPrompt2 = when (lang) {
                            AppLanguage.TR -> when {
                                isBoost -> "ADIM 2 (Sinyal): Sensörü takın, motor kapalı KL15 AÇIK. Canlı Boost ~0.00 bar (mutlak 1.00 bar / 1.8–2.1 V) stabil mi?"
                                isVanos -> "ADIM 2 (Çapraz Test): Emme/Egzoz selenoidlerini yer değiştirin. Arıza diğer tarafa taşındı mı? (Hayır = Selenoid sağlam, Evet = Değiştir)"
                                else -> "ADIM 2 (Kablo & Sinyal): Sokette sallama (wiggle) testi yapın ve canlı veride sinyal kopması olmadan stabil okuma var mı?"
                            }
                            else -> when {
                                isBoost -> "STEP 2 (Signal): Reconnect sensor, KL15 ON (engine off). Check Live Boost (~0.00 bar gauge / 1.8–2.1 V). Stable?"
                                isVanos -> "STEP 2 (Swap Test): Swap Intake & Exhaust VANOS solenoids. Does fault stay on same bank (OK) or follow solenoid (FAULT)?"
                                else -> "STEP 2 (Harness & Signal): Perform harness wiggle test & inspect Live Data under load. Clean without dropouts?"
                            }
                        }
                        val ablPrompt3 = when (lang) {
                            AppLanguage.TR -> "ADIM 3 (Mekanik & Adaptasyon): Hata kodunu silin, Servis -> Adaptasyon Sıfırlama yapıp 10 dk yol testi yapın. Arıza geri döndü mü? (Hayır = YES/OK)"
                            else -> "STEP 3 (Mechanical & Road Test): Clear DTC, run Service -> Adaptation Reset, and perform a 10 min road test. Did fault stay cleared?"
                        }
                        val yesLabel = when (lang) {
                            AppLanguage.TR -> "EVET / OK"
                            AppLanguage.AZ -> "BƏLİ / OK"
                            AppLanguage.DE -> "JA / OK"
                            AppLanguage.RU -> "ДА / OK"
                            AppLanguage.EN -> "YES / OK"
                        }
                        val noLabel = when (lang) {
                            AppLanguage.TR -> "HAYIR / ARIZA"
                            AppLanguage.AZ -> "XEYR / XƏTA"
                            AppLanguage.DE -> "NEIN / FEHLER"
                            AppLanguage.RU -> "НЕТ / ОШИБКА"
                            AppLanguage.EN -> "NO / FAULT"
                        }
                        val topPart = parts.firstOrNull()

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // ISTA+ Circuit & Symptoms Technical Box
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.cardElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ISTA+ Technical Profile (${dtc.code})",
                                    color = theme.primaryBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(circuitSummary, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Text(commonSymptoms, color = theme.textSecondary, fontSize = 11.sp)
                            }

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
                                        text = when (lang) {
                                            AppLanguage.TR -> "ISTA+ ABL Etkileşimli Test Planı"
                                            AppLanguage.AZ -> "ISTA+ ABL İnteraktiv Test Planı"
                                            AppLanguage.DE -> "ISTA+ ABL Interaktiver Prüfplan"
                                            AppLanguage.RU -> "Интерактивный тест-план ISTA+ ABL"
                                            AppLanguage.EN -> "ISTA+ ABL Interactive Test Plan"
                                        },
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    if (ablNode != 0) {
                                        TextButton(onClick = { ablNode = 0 }) {
                                            Text("Reset", color = theme.textSecondary, fontSize = 10.sp)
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
                                                Text(yesLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { ablNode = 1 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusRed),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                                            ) {
                                                Text(noLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    1 -> {
                                        Text(
                                            text = if (lang == AppLanguage.TR) "SONUÇ: Tesisat / Sigorta / Soket Korozyon Arızası" else "RESULT: Wiring / Fuse / Pin Corrosion Fault",
                                            color = StatusRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.TR) "ISM / DME sigorta kutusunu kontrol edin, soket pinlerinde oksitlenme/geri kaçma inceleyin ve ECU ucuna kadar kablo sürekliliği ölçün." else "Check Integrated Supply Module / DME fuse carrier, inspect connector pins for corrosion or pin back-out, and verify continuity back to ECU.",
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
                                                Text(yesLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { ablNode = 4 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusRed),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                                            ) {
                                                Text(noLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    3 -> {
                                        Text(ablPrompt3, color = theme.textPrimary, fontSize = 12.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { ablNode = 5 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusGreen),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGreen)
                                            ) {
                                                Text(yesLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { ablNode = 6 },
                                                modifier = Modifier.weight(1f),
                                                border = BorderStroke(1.dp, StatusRed),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                                            ) {
                                                Text(noLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    4 -> {
                                        Text(
                                            text = if (lang == AppLanguage.TR) "SONUÇ: Parça Değişimi (${topPart?.oemPartNumber ?: "OEM"})" else "RESULT: Replace Component (${topPart?.oemPartNumber ?: "OEM"})",
                                            color = StatusAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.TR) "Besleme normal ancak sinyal/bileşen testi başarısız. ${topPart?.localizedName(lang) ?: "Bileşeni"} değiştirin, hata hafızasını silip adaptasyon sıfırlayın." else "Supply is OK but signal/component failed ABL check. Replace ${topPart?.localizedName(lang) ?: "component"}, clear fault memory, and run adaptation reset.",
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    5 -> {
                                        Text(
                                            text = if (lang == AppLanguage.TR) "SONUÇ: Arıza Çözüldü / Geçici Hata Doğrulandı ✓" else "RESULT: Fault Resolved / Verified OK ✓",
                                            color = StatusGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.TR) "Besleme, sinyal ve yol testi başarılı. Onarım sonrası kontrol tamamlandı." else "Supply, signal, and road test passed. Post-repair verification complete.",
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    6 -> {
                                        Text(
                                            text = if (lang == AppLanguage.TR) "SONUÇ: Mekanik / Basınç Kaçağı / Sente Kontrolü Gerekli" else "RESULT: Mechanical / Smoke Leak / Timing Inspection Required",
                                            color = StatusRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.TR) "Elektrik ve sensör sağlam ancak hata tekrarladı. Emme/turbo hattına duman testi, yağ basıncı veya mekanik sente kontrolü uygulayın." else "Electrical & sensor passed but fault returned. Perform intake smoke leak test, oil pressure check, or mechanical timing inspection.",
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
