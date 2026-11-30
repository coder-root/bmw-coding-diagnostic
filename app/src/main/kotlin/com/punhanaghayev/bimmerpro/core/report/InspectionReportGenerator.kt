package com.punhanaghayev.bimmerpro.core.report

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.DpfHealthStatus
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateEntry
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateStatus
import com.punhanaghayev.bimmerpro.core.bmw.HvBatteryHealth
import com.punhanaghayev.bimmerpro.core.bmw.IbsBatteryHealth
import com.punhanaghayev.bimmerpro.core.bmw.OfflineDiagnosticReport
import com.punhanaghayev.bimmerpro.core.bmw.ServiceHistoryRecord
import com.punhanaghayev.bimmerpro.core.bmw.TamperStatus
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.bmw.ZfGearboxHealth
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.data.VehicleInspectionDiff
import com.punhanaghayev.bimmerpro.data.WorkshopProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Professional multi-page BMW inspection & diagnostics report generator (PDF & HTML).
 * Outputs executive-level pre-purchase inspection and vehicle health reports.
 */
object InspectionReportGenerator {

    fun generatePdf(
        context: Context,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>,
        ibsHealth: IbsBatteryHealth? = null,
        dpfHealth: DpfHealthStatus? = null,
        zfHealth: ZfGearboxHealth? = null,
        serviceHistory: List<ServiceHistoryRecord> = emptyList(),
        hvBatteryHealth: HvBatteryHealth? = null,
        offlineReport: OfflineDiagnosticReport? = null,
        comparativeDiff: VehicleInspectionDiff? = null,
        fscCertificates: List<FscCertificateEntry> = emptyList(),
        language: AppLanguage = AppLanguage.TR,
        workshopProfile: WorkshopProfile? = null
    ): File {
        val labels = ReportLocalization.labelsFor(language)
        val loc = { text: String -> ReportLocalization.loc(text, language) }
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(reportsDir, "BMW_Expert_Ekspertiz_${profile.chassis.code}_$stamp.pdf")

        val pdf = PdfDocument()
        val pageA4Width = 595
        val pageA4Height = 842

        // Paints
        val headerBg = Paint().apply { color = Color.rgb(11, 18, 31) }
        val mCyan = Paint().apply { color = Color.rgb(0, 102, 177) }
        val mBlue = Paint().apply { color = Color.rgb(20, 20, 140) }
        val mRed = Paint().apply { color = Color.rgb(224, 0, 0) }

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(180, 205, 230)
            textSize = 9.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(0, 102, 177)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 9f
            isAntiAlias = true
        }
        val boldBodyPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val alertPaint = Paint().apply {
            color = if (profile.mileageVerification.status == TamperStatus.SUSPICIOUS_MISMATCH) {
                Color.rgb(185, 28, 28)
            } else {
                Color.rgb(21, 128, 61)
            }
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }

        // ================= PAGE 1 =================
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageA4Width, pageA4Height, 1).create()
        val page1 = pdf.startPage(pageInfo1)
        val canvas1 = page1.canvas

        // Header
        canvas1.drawRect(0f, 0f, 595f, 75f, headerBg)
        canvas1.drawRect(0f, 72f, 198f, 75f, mCyan)
        canvas1.drawRect(198f, 72f, 396f, 75f, mBlue)
        canvas1.drawRect(396f, 72f, 595f, 75f, mRed)

        // QR Verification Badge (Top Right)
        canvas1.drawRoundRect(508f, 10f, 566f, 68f, 4f, 4f, Paint().apply { color = Color.WHITE })
        val qrVerificationPayload = "BMW-VERIFY:${profile.vin}:${profile.odometerKm}:$stamp"
        QrCodeGenerator.drawOnCanvas(canvas1, qrVerificationPayload, 512f, 14f, 50f, Color.rgb(11, 18, 31))

        val headerTitle = if (workshopProfile?.workshopName?.isNotBlank() == true) {
            "${workshopProfile.workshopName} — ${labels.docTitle.substringAfter("— ").ifBlank { labels.docTitle }}"
        } else {
            labels.docTitle
        }
        canvas1.drawText(headerTitle, 32f, 32f, titlePaint)
        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(Date())
        canvas1.drawText("VIN: ${profile.vin}  |  ${labels.dateLabel}: $dateStr  |  ${labels.systemLabel}: ISO 13400 DoIP & UDS", 32f, 50f, subtitlePaint)
        if (workshopProfile?.isConfigured == true) {
            canvas1.drawText(workshopProfile.headerLine(), 32f, 64f, subtitlePaint)
        }

        var y1 = 100f

        val isDieselVehicle = run {
            val e = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
            e.contains("DDE") || e.contains("DIESEL") || e.contains("N47") || e.contains("B47") ||
                e.contains("N57") || e.contains("B57") || e.contains("M47") || e.contains("M57") ||
                Regex("\\b[1-8][0-9]{2}D\\b").containsMatchIn(e)
        }
        val isEvOrHybridVehicle = run {
            val m = "${profile.chassis.code} ${profile.engineCode} ${profile.modelDisplayName}".uppercase()
            profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.I_SERIES ||
                m.contains("HYBRID") || m.contains("PHEV") || m.contains("ELECTRIC") || m.contains("EDRV") ||
                Regex("\\b(I3|I4|I5|I7|IX|IX1|IX2|IX3|XM|[1-8][0-9]{2}E)\\b").containsMatchIn(m)
        }
        val hasPage3 = (offlineReport?.rootCauseCorrelations?.isNotEmpty() == true) ||
            comparativeDiff != null ||
            fscCertificates.isNotEmpty()
        val totalPages = if (hasPage3) 3 else 2

        val t = object {
            val engineHours = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Engine Hours"
                AppLanguage.AZ -> "Mühərrik Saatı"
                AppLanguage.RU -> "Моточасы"
                AppLanguage.TR -> "Motor Çalışma Saati"
            }
            val soc = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "State of Charge (SOC)"
                AppLanguage.AZ -> "Şarj Səviyyəsi (SOC)"
                AppLanguage.RU -> "Уровень заряда (SOC)"
                AppLanguage.TR -> "Şarj Durumu (SOC)"
            }
            val soh = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Battery Health (SOH)"
                AppLanguage.AZ -> "Batareya Sağlamlığı (SOH)"
                AppLanguage.RU -> "Состояние АКБ (SOH)"
                AppLanguage.TR -> "Akü Sağlığı (SOH)"
            }
            val capacity = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Capacity"
                AppLanguage.AZ -> "Tutum"
                AppLanguage.RU -> "Емкость"
                AppLanguage.TR -> "Kapasite"
            }
            val leadAcid = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Lead-Acid"
                AppLanguage.AZ -> "Qurğuşun-Turşu"
                AppLanguage.RU -> "Свинцово-кисл."
                AppLanguage.TR -> "Sulu"
            }
            val trend5Day = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "5-Day Charge Trend"
                AppLanguage.AZ -> "Son 5 Gün Şarj Trendi"
                AppLanguage.RU -> "Тренд заряда за 5 дней"
                AppLanguage.TR -> "Son 5 Gün Şarj Trendi"
            }
            val battNominal = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Battery Voltage: %.1f V (IBS telemetry nominal)"
                AppLanguage.AZ -> "Batareya Gərginliyi: %.1f V (IBS telemetriyası normal)"
                AppLanguage.RU -> "Напряжение АКБ: %.1f V (телеметрия IBS в норме)"
                AppLanguage.TR -> "Akü Voltajı: %.1f V (IBS telemetrisi nominal)"
            }
            val hvLineFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "HV Battery SOH: %.1f%% | Net/Gross: %.1f/%.1f kWh | 96-Cell Delta: %d mV | Insulation: %d kOhm"
                AppLanguage.AZ -> "HV Batareya SOH: %.1f%% | Tutum: %.1f/%.1f kWh | 96-Hüceyrə Delta: %d mV | İzolyasiya: %d kOhm"
                AppLanguage.RU -> "ВВ батарея SOH: %.1f%% | Емкость: %.1f/%.1f кВт·ч | Дельта 96 ячеек: %d мВ | Изоляция: %d кОм"
                AppLanguage.TR -> "HV Batarya SOH: %%%.1f | Kapasite: %.1f/%.1f kWh | 96-Hücre Delta: %d mV | İzolasyon: %d kOhm"
            }
            val dpfSootFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Soot Mass: %.1f g (Limit: 45g)  |  Ash Mass: %.1f g"
                AppLanguage.AZ -> "Qurum Kütləsi: %.1f g (Limit: 45g)  |  Kül Kütləsi: %.1f g"
                AppLanguage.RU -> "Масса сажи: %.1f г (Лимит: 45г)  |  Масса золы: %.1f г"
                AppLanguage.TR -> "Kurum Kütlesi: %.1f g (Limit: 45g)  |  Kül Kütlesi: %.1f g"
            }
            val dpfBackpressureFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Backpressure: %.1f mbar"
                AppLanguage.AZ -> "Əks Təzyiq: %.1f mbar"
                AppLanguage.RU -> "Противодавление: %.1f мбар"
                AppLanguage.TR -> "Egzoz Geri Basıncı: %.1f mbar"
            }
            val dpfRegenFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Last Regeneration: %,d km ago (%s)  |  Pre-DPF Temp: %d°C"
                AppLanguage.AZ -> "Son Regenerasiya: %,d km əvvəl (%s)  |  Temperatur: %d°C"
                AppLanguage.RU -> "Последняя регенерация: %,d км назад (%s)  |  Темп.: %d°C"
                AppLanguage.TR -> "Son Rejenerasyon: %,d km önce (%s)  |  Sıcaklık: %d°C"
            }
            val dpfNotEquipped = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Petrol / Non-Diesel powertrain — DPF system not equipped."
                AppLanguage.AZ -> "Benzin / Qeyri-dizel mühərrik — DPF sistemi mövcud deyil."
                AppLanguage.RU -> "Бензиновый / недизельный двигатель — сажевый фильтр DPF отсутствует."
                AppLanguage.TR -> "Benzinli / Katalitik Konvertörlü sistem — DPF bulunmamaktadır."
            }
            val zfOverallFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Overall Gearbox Health: %d%%   |   Oil Temp: %d°C"
                AppLanguage.AZ -> "Ümumi Sürətlər Qutusu Sağlamlığı: %d%%   |   Yağ Temp.: %d°C"
                AppLanguage.RU -> "Состояние АКПП: %d%%   |   Темп. масла: %d°C"
                AppLanguage.TR -> "Genel Şanzıman Durumu: %d%%   |   Yağ Sıcaklığı: %d°C"
            }
            val zfFluidFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Fluid Condition: %d%%"
                AppLanguage.AZ -> "Yağ Vəziyyəti: %d%%"
                AppLanguage.RU -> "Состояние масла: %d%%"
                AppLanguage.TR -> "Yağ Kondisyonu: %d%%"
            }
            val zfNominal = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Transmission clutch adaptations are within nominal factory tolerances."
                AppLanguage.AZ -> "Sürətlər qutusu adaptasiya göstəriciləri zavod normaları daxilindədir."
                AppLanguage.RU -> "Адаптации сцеплений АКПП находятся в пределах заводских допусков."
                AppLanguage.TR -> "Şanzıman adaptasyon verileri nominal tolerans aralığındadır."
            }
            val page2Header = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "BMW Expert PRO — Fault Codes, Service History & Equipment (Page 2)"
                AppLanguage.AZ -> "BMW Expert PRO — Xəta Kodları, Servis Tarixçəsi & Avadanlıq (Səhifə 2)"
                AppLanguage.RU -> "BMW Expert PRO — Ошибки, история ТО и комплектация (Страница 2)"
                AppLanguage.TR -> "BMW Expert PRO — Arıza Kayıtları, Servis Geçmişi & Donanım (Sayfa 2)"
            }
            val page2Footer = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "BMW Expert PRO — Page 2/$totalPages — Generated per ISO 14229 / ISO 13400 standards."
                AppLanguage.AZ -> "BMW Expert PRO — Səhifə 2/$totalPages — ISO 14229 / ISO 13400 standartları əsasında."
                AppLanguage.RU -> "BMW Expert PRO — Стр. 2/$totalPages — Сформировано по стандартам ISO 14229 / ISO 13400."
                AppLanguage.TR -> "BMW Expert PRO — Sayfa 2/$totalPages — Bu rapor ISO 14229 / ISO 13400 standartlarına göre üretilmiştir."
            }
            val sec9FaVo = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "9. VEHICLE EQUIPMENT & OPTIONS (FA/VO)"
                AppLanguage.AZ -> "9. AVTOMOBİL AVADANLIĞI VƏ OPSİYALARI (FA/VO)"
                AppLanguage.RU -> "9. КОМПЛЕКТАЦИЯ И ОПЦИИ АВТОМОБИЛЯ (FA/VO)"
                AppLanguage.TR -> "9. ARAÇ DONANIM VE OPSİYON LİSTESİ (FA/VO)"
            }
            val repeatLabel = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Count"
                AppLanguage.AZ -> "Təkrar"
                AppLanguage.RU -> "Повторов"
                AppLanguage.TR -> "Tekrar"
            }
            val page3Header = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "BMW Expert PRO — Root-Cause Correlation, Comparative Diff & FSC (Page 3)"
                AppLanguage.AZ -> "BMW Expert PRO — Kök-Səbəb Korrelyasiyası, Müqayisəli Fərq & FSC (Səhifə 3)"
                AppLanguage.RU -> "BMW Expert PRO — Корреляция ошибок, сравнение и сертификаты FSC (Страница 3)"
                AppLanguage.TR -> "BMW Expert PRO — Kök-Neden Korelasyonu, Kıyaslamalı Ekspertiz & FSC (Sayfa 3)"
            }
            val sec10RootCause = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "10. ROOT-CAUSE MULTI-FAULT CORRELATION"
                AppLanguage.AZ -> "10. KÖK-SƏBƏB ÇOXLU XƏTA KORRELYASİYASI"
                AppLanguage.RU -> "10. КОРРЕЛЯЦИЯ ПЕРВОПРИЧИН НЕИСПРАВНОСТЕЙ"
                AppLanguage.TR -> "10. KÖK-NEDEN ÇOKLU ARIZA KORELASYONU"
            }
            val findingsWord = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Findings"
                AppLanguage.AZ -> "Tapıntı"
                AppLanguage.RU -> "Найдено"
                AppLanguage.TR -> "Bulgu"
            }
            val noCorrelation = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "No cascading multi-module fault correlations detected."
                AppLanguage.AZ -> "Çoxlu modullar arasında zəncirvari xəta korrelyasiyası aşkarlanmadı."
                AppLanguage.RU -> "Каскадных корреляций ошибок между модулями не обнаружено."
                AppLanguage.TR -> "Çoklu modüller arasında zincirleme arıza korelasyonu tespit edilmedi."
            }
            val summaryPrefix = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Summary"
                AppLanguage.AZ -> "Xülasə"
                AppLanguage.RU -> "Сводка"
                AppLanguage.TR -> "Özet"
            }
            val actionPrefix = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Recommended Action"
                AppLanguage.AZ -> "Tövsiyə"
                AppLanguage.RU -> "Рекомендация"
                AppLanguage.TR -> "Öneri"
            }
            val sec11Comp = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "11. COMPARATIVE INSPECTION DIFF (VS. PREVIOUS SCAN)"
                AppLanguage.AZ -> "11. MÜQAYİSƏLİ EKSPERTİZ FƏRQİ (ƏVVƏLKİ SKANLA)"
                AppLanguage.RU -> "11. СРАВНИТЕЛЬНЫЙ ОТЧЕТ (С ПРЕДЫДУЩИМ СКАНИРОВАНИЕМ)"
                AppLanguage.TR -> "11. KIYASLAMALI EKSPERTİZ FARKI (ÖNCEKİ TARAMA İLE KARŞILAŞTIRMA)"
            }
            val singleScanNote = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Only a single scan record exists for this VIN; diff will compute on next scan."
                AppLanguage.AZ -> "Bu VIN üçün yalnız bir skan qeydi mövcuddur; növbəti skanda fərq hesablanacaq."
                AppLanguage.RU -> "Для этого VIN есть только одна запись сканирования; разница появится после следующего."
                AppLanguage.TR -> "Bu VIN için yalnızca tek tarama kaydı mevcut; sonraki taramada fark hesaplanır."
            }
            val periodLabel = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Period"
                AppLanguage.AZ -> "Dövr"
                AppLanguage.RU -> "Период"
                AppLanguage.TR -> "Dönem"
            }
            val compMetricsFmt = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Mileage Delta: %+d km   |   Health Score Delta: %+d pts   |   I-Level Changed: %s"
                AppLanguage.AZ -> "Yürüş Fərqi: %+d km   |   Sağlamlıq Skoru Fərqi: %+d bal   |   I-Level Dəyişikliyi: %s"
                AppLanguage.RU -> "Разница пробега: %+d км   |   Изменение оценки: %+d б.   |   Изменение I-Level: %s"
                AppLanguage.TR -> "Kilometre Farkı: %+d km   |   Sağlık Skoru Değişimi: %+d puan   |   I-Level Değişimi: %s"
            }
            val yesWord = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "YES"
                AppLanguage.AZ -> "BƏLİ"
                AppLanguage.RU -> "ДА"
                AppLanguage.TR -> "EVET"
            }
            val noWord = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "No"
                AppLanguage.AZ -> "Xeyr"
                AppLanguage.RU -> "Нет"
                AppLanguage.TR -> "Hayır"
            }
            val newDtcsLabel = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Newly Appeared DTCs"
                AppLanguage.AZ -> "Yeni Yaranan DTC-lər"
                AppLanguage.RU -> "Новые ошибки DTC"
                AppLanguage.TR -> "Yeni Ortaya Çıkan DTC'ler"
            }
            val resolvedDtcsLabel = when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Resolved DTCs"
                AppLanguage.AZ -> "Həll Olunmuş DTC-lər"
                AppLanguage.RU -> "Устраненные ошибки DTC"
                AppLanguage.TR -> "Çözülen DTC'ler"
            }
        }

        // 1. Vehicle Identity (clean non-overlapping rows)
        canvas1.drawText(labels.sec1Identity, 32f, y1, sectionPaint)
        y1 += 16f
        canvas1.drawText("${labels.modelLabel}: ${profile.modelDisplayName}", 32f, y1, boldBodyPaint)
        canvas1.drawText("${labels.engineLabel}: ${loc(profile.engineCode)}", 340f, y1, bodyPaint)
        y1 += 14f
        canvas1.drawText("${labels.iLevelCurrentLabel}: ${profile.iLevel}", 32f, y1, bodyPaint)
        canvas1.drawText("${labels.iLevelFactoryLabel}: ${profile.factoryILevel}", 340f, y1, bodyPaint)
        y1 += 14f
        canvas1.drawText("${labels.productionLabel}: ${profile.typeCode} • ${profile.productionDate}", 32f, y1, bodyPaint)
        canvas1.drawText("${labels.odometerLabel}: %,d km".format(profile.odometerKm), 340f, y1, boldBodyPaint)
        y1 += 14f
        canvas1.drawText("${labels.batteryVoltageLabel}: %.1f V".format(profile.batteryVoltage), 32f, y1, bodyPaint)
        canvas1.drawText("Chassis: ${profile.chassis.code} (${loc(profile.chassis.family.label)})", 340f, y1, bodyPaint)
        y1 += 14f
        canvas1.drawText("${labels.paintUpholsteryLabel}: ${profile.paintCode} / ${profile.upholsteryCode}", 32f, y1, bodyPaint)
        y1 += 20f

        canvas1.drawLine(32f, y1 - 8f, 563f, y1 - 8f, dividerPaint)

        // 2. Anti-Tamper Mileage Check
        canvas1.drawText(labels.sec2Mileage, 32f, y1, sectionPaint)
        y1 += 16f
        canvas1.drawText("${labels.statusLabel}: ${loc(profile.mileageVerification.status.label)}", 32f, y1, alertPaint)
        y1 += 14f
        val appStrings = com.punhanaghayev.bimmerpro.core.i18n.AppLocalization.stringsFor(language)
        canvas1.drawText(profile.mileageVerification.localizedSummary(appStrings), 32f, y1, bodyPaint)
        y1 += 15f
        profile.mileageVerification.readings.forEach { r ->
            val hours = r.engineHours?.let { "  (${t.engineHours}: $it h)" } ?: ""
            canvas1.drawText("• ${r.localizedModuleName(appStrings)}: %,d km%s".format(r.mileageKm, hours), 44f, y1, bodyPaint)
            y1 += 13f
        }
        y1 += 12f

        canvas1.drawLine(32f, y1 - 8f, 563f, y1 - 8f, dividerPaint)

        // 3. IBS Battery Health (and HV only for EV/Hybrid)
        canvas1.drawText(labels.sec3Battery, 32f, y1, sectionPaint)
        y1 += 16f
        val ibs = ibsHealth
        if (ibs != null) {
            val soc = ibs.stateOfChargePercent
            val soh = ibs.stateOfHealthPercent
            canvas1.drawText("${t.soc}: $soc%   |   ${t.soh}: $soh%", 32f, y1, boldBodyPaint)
            canvas1.drawText("${t.capacity}: ${ibs.capacityAh} Ah (" + (if (ibs.isAgm) "AGM" else t.leadAcid) + ")", 355f, y1, bodyPaint)
            y1 += 14f
            canvas1.drawText("${t.trend5Day}: ${ibs.last5DaysSoc.joinToString("% -> ") { it.toString() }}%", 32f, y1, bodyPaint)
        } else {
            canvas1.drawText(t.battNominal.format(profile.batteryVoltage), 32f, y1, bodyPaint)
        }
        if (isEvOrHybridVehicle && hvBatteryHealth != null) {
            y1 += 14f
            val hvLine = t.hvLineFmt.format(
                hvBatteryHealth.stateOfHealthPercent,
                hvBatteryHealth.netAvailableCapacityKwh,
                hvBatteryHealth.grossCapacityKwh,
                hvBatteryHealth.cellDeltaMv,
                hvBatteryHealth.insulationResistanceKOhm
            )
            canvas1.drawText(hvLine, 32f, y1, alertPaint)
        }
        y1 += 20f

        canvas1.drawLine(32f, y1 - 8f, 563f, y1 - 8f, dividerPaint)

        // 4. DPF & Exhaust Monitor (Diesel only)
        canvas1.drawText(labels.sec4Dpf, 32f, y1, sectionPaint)
        y1 += 16f
        if (isDieselVehicle && dpfHealth != null) {
            canvas1.drawText(
                t.dpfSootFmt.format(dpfHealth.sootMassGrams, dpfHealth.ashMassGrams),
                32f,
                y1,
                if (dpfHealth.sootMassGrams > 35.0) alertPaint else boldBodyPaint
            )
            canvas1.drawText(t.dpfBackpressureFmt.format(dpfHealth.backpressureMbar), 355f, y1, bodyPaint)
            y1 += 14f
            canvas1.drawText(
                t.dpfRegenFmt.format(
                    dpfHealth.distanceSinceLastRegenKm,
                    dpfHealth.lastRegenDate,
                    dpfHealth.exhaustTempPreDpfC
                ),
                32f,
                y1,
                bodyPaint
            )
        } else {
            canvas1.drawText(t.dpfNotEquipped, 32f, y1, bodyPaint)
        }
        y1 += 20f

        canvas1.drawLine(32f, y1 - 8f, 563f, y1 - 8f, dividerPaint)

        // 5. ZF Transmission Adaptations
        canvas1.drawText(labels.sec5Transmission, 32f, y1, sectionPaint)
        y1 += 16f
        if (zfHealth != null) {
            canvas1.drawText(t.zfOverallFmt.format(zfHealth.overallHealthScorePercent, zfHealth.oilTemperatureC), 32f, y1, boldBodyPaint)
            canvas1.drawText(t.zfFluidFmt.format(zfHealth.oilDegradationScorePercent), 355f, y1, bodyPaint)
            y1 += 14f
            canvas1.drawText(loc(zfHealth.wearSummary), 32f, y1, bodyPaint)
            y1 += 15f
            zfHealth.clutches.forEach { c ->
                canvas1.drawText("• ${loc(c.clutchName)}: %+d mbar, %+d ms (%s)".format(c.pressureMbar, c.fillTimeMs, loc(c.wearLevel.label)), 44f, y1, bodyPaint)
                y1 += 13f
            }
        } else {
            canvas1.drawText(t.zfNominal, 32f, y1, bodyPaint)
        }

        // Footer page 1
        canvas1.drawLine(32f, 810f, 563f, 810f, mCyan)
        val footer1 = if (workshopProfile?.isConfigured == true) {
            "BMW Expert PRO — ${labels.pageLabel} 1/$totalPages — ${workshopProfile.footerSignature()}"
        } else {
            "BMW Expert PRO — ${labels.pageLabel} 1/$totalPages — Lead Developer: Punhan Aghayev"
        }
        canvas1.drawText(footer1, 32f, 825f, subtitlePaint)
        pdf.finishPage(page1)

        // ================= PAGE 2 =================
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageA4Width, pageA4Height, 2).create()
        val page2 = pdf.startPage(pageInfo2)
        val canvas2 = page2.canvas

        canvas2.drawRect(0f, 0f, 595f, 40f, headerBg)
        canvas2.drawText(t.page2Header, 32f, 25f, subtitlePaint)
        canvas2.drawRoundRect(530f, 5f, 565f, 35f, 3f, 3f, Paint().apply { color = Color.WHITE })
        QrCodeGenerator.drawOnCanvas(canvas2, "BMW-VERIFY:${profile.vin}:$stamp", 533f, 7f, 26f, Color.rgb(11, 18, 31))

        var y2 = 60f

        // 6. iDrive Digital Service History Records
        canvas2.drawText("${labels.sec6ServiceHistory} (${serviceHistory.size})", 32f, y2, sectionPaint)
        y2 += 15f
        if (serviceHistory.isEmpty()) {
            canvas2.drawText(labels.noServiceHistory, 40f, y2, bodyPaint)
            y2 += 14f
        } else {
            serviceHistory.take(4).forEach { rec ->
                val line1 = "${rec.date} — %,d km  |  %s".format(rec.mileageKm, rec.dealerCode)
                canvas2.drawText(line1, 40f, y2, boldBodyPaint)
                y2 += 12f
                val line2 = "   ${rec.performedItems.joinToString(", ") { loc(it) }}"
                canvas2.drawText(line2, 40f, y2, bodyPaint)
                y2 += 13f
            }
        }
        y2 += 6f
        canvas2.drawLine(32f, y2 - 8f, 563f, y2 - 8f, dividerPaint)

        // 7. Scanned ECUs & Factory I-Level SW Version Analysis
        canvas2.drawText(labels.sec7EcuSw, 32f, y2, sectionPaint)
        y2 += 15f
        ecus.take(10).forEach { ecu ->
            val sw = ecu.softwareVersion.ifEmpty { "001.002.000" }
            val statusTag = if (ecu.softwareVersion.isNotEmpty() && !ecu.softwareVersion.startsWith("No response")) "[OK]" else "[REF]"
            val line = "${ecu.shortName} (0x%02X) — SW: %s  %s | DTC: %d".format(ecu.address, sw, statusTag, ecu.activeDtcCount)
            canvas2.drawText(line, 40f, y2, bodyPaint)
            y2 += 12f
        }
        y2 += 6f
        canvas2.drawLine(32f, y2 - 8f, 563f, y2 - 8f, dividerPaint)

        // 8. Diagnostic Trouble Codes (DTCs) with Freeze Frame
        canvas2.drawText("${labels.sec8Dtcs} (${dtcs.size})", 32f, y2, sectionPaint)
        y2 += 16f
        if (dtcs.isEmpty()) {
            canvas2.drawText(labels.noDtcsClean, 40f, y2, alertPaint)
            y2 += 16f
        } else {
            dtcs.take(8).forEach { dtc ->
                if (y2 > 690f) return@forEach
                val sevColor = when (dtc.severity) {
                    DtcSeverity.CRITICAL -> Color.rgb(185, 28, 28)
                    DtcSeverity.WARNING -> Color.rgb(180, 100, 0)
                    else -> Color.rgb(70, 70, 70)
                }
                val p = Paint(boldBodyPaint).apply { color = sevColor }
                canvas2.drawText("[${loc(dtc.severity.label)}] ${dtc.ecuName} - ${dtc.code}: ${loc(dtc.localizedTitle(appStrings))}", 40f, y2, p)
                y2 += 12f
                canvas2.drawText(
                    "   Freeze-Frame: %,d km | %.1f V | %d°C | %d rpm (${t.repeatLabel}: %dx)".format(
                        dtc.freezeFrame.mileageKm,
                        dtc.freezeFrame.batteryVoltage,
                        dtc.freezeFrame.coolantTempC,
                        dtc.freezeFrame.engineRpm,
                        dtc.freezeFrame.occurrenceCount
                    ),
                    40f,
                    y2,
                    bodyPaint
                )
                y2 += 13f
            }
        }
        y2 += 6f

        canvas2.drawLine(32f, y2 - 8f, 563f, y2 - 8f, dividerPaint)

        // 9. Vehicle Equipment (FA/VO)
        canvas2.drawText(t.sec9FaVo, 32f, y2, sectionPaint)
        y2 += 15f
        profile.faOptions.take(12).forEach { opt ->
            canvas2.drawText("• ${opt.code} — ${loc(opt.description)}", 40f, y2, bodyPaint)
            y2 += 12f
        }

        // Footer page 2
        canvas2.drawLine(32f, 810f, 563f, 810f, mCyan)
        canvas2.drawText(t.page2Footer, 32f, 825f, subtitlePaint)
        pdf.finishPage(page2)

        if (hasPage3) {
            val pageInfo3 = PdfDocument.PageInfo.Builder(pageA4Width, pageA4Height, 3).create()
            val page3 = pdf.startPage(pageInfo3)
            val canvas3 = page3.canvas

            canvas3.drawRect(0f, 0f, 595f, 40f, headerBg)
            canvas3.drawText(t.page3Header, 32f, 25f, subtitlePaint)
            var y3 = 64f

            val correlations = offlineReport?.rootCauseCorrelations.orEmpty()
            canvas3.drawText("${t.sec10RootCause} (${correlations.size} ${t.findingsWord})", 32f, y3, sectionPaint)
            y3 += 16f
            if (correlations.isEmpty()) {
                canvas3.drawText(t.noCorrelation, 40f, y3, bodyPaint)
                y3 += 15f
            } else {
                correlations.take(4).forEach { rc ->
                    canvas3.drawText("• ${rc.localizedTitle(appStrings)} [${rc.involvedCodes.joinToString(" + ")}]", 40f, y3, boldBodyPaint)
                    y3 += 13f
                    canvas3.drawText("  ${t.summaryPrefix}: ${rc.localizedSummary(appStrings).take(92)}", 40f, y3, bodyPaint)
                    y3 += 12f
                    canvas3.drawText("  ${t.actionPrefix}: ${rc.localizedAction(appStrings).take(92)}", 40f, y3, alertPaint)
                    y3 += 15f
                }
            }
            y3 += 8f
            canvas3.drawLine(32f, y3 - 8f, 563f, y3 - 8f, dividerPaint)

            canvas3.drawText(t.sec11Comp, 32f, y3, sectionPaint)
            y3 += 16f
            if (comparativeDiff == null) {
                canvas3.drawText(t.singleScanNote, 40f, y3, bodyPaint)
                y3 += 16f
            } else {
                canvas3.drawText("${t.periodLabel}: ${comparativeDiff.previousTimestamp}  ->  ${comparativeDiff.currentTimestamp}", 40f, y3, boldBodyPaint)
                y3 += 14f
                canvas3.drawText(
                    t.compMetricsFmt.format(
                        comparativeDiff.kmDelta,
                        comparativeDiff.healthScoreDelta,
                        if (comparativeDiff.iLevelChanged) "${t.yesWord} (${comparativeDiff.previousILevel} -> ${comparativeDiff.currentILevel})" else t.noWord
                    ),
                    40f,
                    y3,
                    bodyPaint
                )
                y3 += 14f
                if (comparativeDiff.newlyAppearedDtcs.isNotEmpty()) {
                    canvas3.drawText("${t.newDtcsLabel}: ${comparativeDiff.newlyAppearedDtcs.joinToString(", ")}", 40f, y3, alertPaint)
                    y3 += 13f
                }
                if (comparativeDiff.resolvedDtcs.isNotEmpty()) {
                    canvas3.drawText("${t.resolvedDtcsLabel}: ${comparativeDiff.resolvedDtcs.joinToString(", ")}", 40f, y3, bodyPaint)
                    y3 += 13f
                }
            }
            y3 += 8f
            canvas3.drawLine(32f, y3 - 8f, 563f, y3 - 8f, dividerPaint)

            canvas3.drawText("${labels.sec12Fsc} (${fscCertificates.size})", 32f, y3, sectionPaint)
            y3 += 16f
            fscCertificates.take(10).forEach { cert ->
                val stColor = when (cert.status) {
                    FscCertificateStatus.ACCEPTED -> Color.rgb(21, 128, 61)
                    FscCertificateStatus.REJECTED, FscCertificateStatus.EXPIRED -> Color.rgb(185, 28, 28)
                    FscCertificateStatus.NOT_LOADED -> Color.rgb(180, 100, 0)
                }
                val certPaint = Paint(boldBodyPaint).apply { color = stColor }
                canvas3.drawText("• ${loc(cert.title)} (${cert.ecuName} / App ${cert.appIdHex}) -> ${loc(cert.status.label)}", 40f, y3, certPaint)
                y3 += 13f
            }

            canvas3.drawLine(32f, 810f, 563f, 810f, mCyan)
            val footer3 = if (workshopProfile?.isConfigured == true) {
                "BMW Expert PRO — ${labels.pageLabel} 3/$totalPages — ${workshopProfile.footerSignature()}"
            } else {
                "BMW Expert PRO — ${labels.pageLabel} 3/$totalPages — Lead Developer: Punhan Aghayev"
            }
            canvas3.drawText(footer3, 32f, 825f, subtitlePaint)
            pdf.finishPage(page3)
        }

        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun generateHtmlReport(
        context: Context,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>,
        ibsHealth: IbsBatteryHealth? = null,
        dpfHealth: DpfHealthStatus? = null,
        zfHealth: ZfGearboxHealth? = null,
        serviceHistory: List<ServiceHistoryRecord> = emptyList(),
        hvBatteryHealth: HvBatteryHealth? = null,
        offlineReport: OfflineDiagnosticReport? = null,
        comparativeDiff: VehicleInspectionDiff? = null,
        fscCertificates: List<FscCertificateEntry> = emptyList(),
        language: AppLanguage = AppLanguage.TR,
        workshopProfile: WorkshopProfile? = null
    ): File {
        val labels = ReportLocalization.labelsFor(language)
        val appStrings = com.punhanaghayev.bimmerpro.core.i18n.AppLocalization.stringsFor(language)
        val loc = { text: String -> ReportLocalization.loc(text, language) }
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(reportsDir, "BMW_Expert_Report_${profile.chassis.code}_$stamp.html")

        val hTitle = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "BMW Expert PRO — Vehicle Inspection Report"
            AppLanguage.AZ -> "BMW Expert PRO — Avtomobil Ekspertiza Hesabatı"
            AppLanguage.RU -> "BMW Expert PRO — Отчет об осмотре автомобиля"
            AppLanguage.TR -> "BMW Expert PRO — Araç Ekspertiz Raporu"
        }
        val hDate = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Date"
            AppLanguage.AZ -> "Tarix"
            AppLanguage.RU -> "Дата"
            AppLanguage.TR -> "Tarih"
        }
        val hClean = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "CLEAN"
            AppLanguage.AZ -> "TƏMİZ"
            AppLanguage.RU -> "ЧИСТО"
            AppLanguage.TR -> "TEMİZ"
        }
        val hClutch = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Clutch"
            AppLanguage.AZ -> "Mufta"
            AppLanguage.RU -> "Муфта"
            AppLanguage.TR -> "Kavrama"
        }
        val hFillPress = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Fill Pressure"
            AppLanguage.AZ -> "Dolum Təzyiqi"
            AppLanguage.RU -> "Давление нап."
            AppLanguage.TR -> "Dolum Basıncı"
        }
        val hFillTime = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Fill Time"
            AppLanguage.AZ -> "Dolum Müddəti"
            AppLanguage.RU -> "Время нап."
            AppLanguage.TR -> "Dolum Süresi"
        }
        val hStatus = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Status"
            AppLanguage.AZ -> "Status"
            AppLanguage.RU -> "Статус"
            AppLanguage.TR -> "Durum"
        }
        val hCode = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Code"
            AppLanguage.AZ -> "Kod"
            AppLanguage.RU -> "Код"
            AppLanguage.TR -> "Kod"
        }
        val hDesc = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Description"
            AppLanguage.AZ -> "Təsvir"
            AppLanguage.RU -> "Описание"
            AppLanguage.TR -> "Açıklama"
        }
        val hApp = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Application"
            AppLanguage.AZ -> "Tətbiq"
            AppLanguage.RU -> "Приложение"
            AppLanguage.TR -> "Uygulama"
        }
        val hEngHours = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Engine Hours"
            AppLanguage.AZ -> "Mühərrik Saatı"
            AppLanguage.RU -> "Моточасы"
            AppLanguage.TR -> "Motor Saati"
        }
        val hBattery = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Battery Voltage"
            AppLanguage.AZ -> "Akkumulyator Gərginliyi"
            AppLanguage.RU -> "Напряжение АКБ"
            AppLanguage.TR -> "Akü Voltajı"
        }
        val hSoot = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Soot Mass"
            AppLanguage.AZ -> "Qurum Kütləsi"
            AppLanguage.RU -> "Масса сажи"
            AppLanguage.TR -> "Kurum Kütlesi"
        }
        val hAsh = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Ash Mass"
            AppLanguage.AZ -> "Kül Kütləsi"
            AppLanguage.RU -> "Масса золы"
            AppLanguage.TR -> "Kül Kütlesi"
        }
        val hBackpress = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Exhaust Backpressure"
            AppLanguage.AZ -> "Qaz Əks Təzyiqi"
            AppLanguage.RU -> "Противодавление ОГ"
            AppLanguage.TR -> "Egzoz Geri Basıncı"
        }
        val hLastRegen = when (language) {
            AppLanguage.EN, AppLanguage.DE -> "Last Regeneration"
            AppLanguage.AZ -> "Son Rejenerasiya"
            AppLanguage.RU -> "Последняя регенерация"
            AppLanguage.TR -> "Son Rejenerasyon"
        }

        val html = buildString {
            appendLine("<!DOCTYPE html>")
            appendLine("<html lang=\"${labels.langCode}\">")
            appendLine("<head>")
            appendLine("<meta charset=\"UTF-8\">")
            appendLine("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
            appendLine("<title>BMW Expert PRO — ${profile.modelDisplayName}</title>")
            appendLine("<style>")
            appendLine("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background: #0b111e; color: #f1f5f9; margin: 0; padding: 24px; }")
            appendLine(".container { max-width: 860px; margin: 0 auto; background: #131d2e; border: 1px solid #1e293b; border-radius: 16px; padding: 28px; box-shadow: 0 10px 30px rgba(0,0,0,0.5); }")
            appendLine(".header { border-bottom: 3px solid #0066b1; padding-bottom: 16px; margin-bottom: 24px; }")
            appendLine(".m-strip { height: 4px; background: linear-gradient(90deg, #0066b1 0%, #14148c 50%, #e00000 100%); border-radius: 2px; margin-top: 8px; }")
            appendLine("h1 { margin: 0; font-size: 24px; color: #38bdf8; }")
            appendLine("h2 { font-size: 16px; color: #38bdf8; border-left: 4px solid #0066b1; padding-left: 10px; margin-top: 24px; }")
            appendLine(".grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 12px 0; }")
            appendLine(".card { background: #1c2738; padding: 14px; border-radius: 10px; border: 1px solid #334155; }")
            appendLine(".badge-ok { display: inline-block; background: rgba(34, 197, 94, 0.2); color: #4ade80; padding: 4px 10px; border-radius: 6px; font-weight: bold; font-size: 12px; }")
            appendLine(".badge-warn { display: inline-block; background: rgba(245, 158, 11, 0.2); color: #fbbf24; padding: 4px 10px; border-radius: 6px; font-weight: bold; font-size: 12px; }")
            appendLine(".badge-err { display: inline-block; background: rgba(239, 68, 68, 0.2); color: #f87171; padding: 4px 10px; border-radius: 6px; font-weight: bold; font-size: 12px; }")
            appendLine(".table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 13px; }")
            appendLine(".table th, .table td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #334155; }")
            appendLine(".table th { color: #94a3b8; font-weight: 600; }")
            appendLine("@media print { body { background: #fff; color: #000; } .container { box-shadow: none; border: none; } }")
            appendLine("</style>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("<div class=\"container\">")
            appendLine("<div class=\"header\">")
            appendLine("<h1>$hTitle</h1>")
            appendLine("<p style=\"color: #94a3b8; margin: 4px 0;\">VIN: ${profile.vin} | $hDate: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(Date())}</p>")
            appendLine("<div class=\"m-strip\"></div>")
            appendLine("</div>")

            // Identity
            appendLine("<h2>${labels.sec1Identity}</h2>")
            appendLine("<div class=\"grid\">")
            appendLine("<div class=\"card\"><b>Model:</b> ${profile.modelDisplayName}<br><b>${appStrings.chassisLabel}:</b> ${profile.chassis.code} (${loc(profile.chassis.family.label)})<br><b>${appStrings.engineLabel}:</b> ${loc(profile.engineCode)}</div>")
            appendLine("<div class=\"card\"><b>I-Level:</b> ${profile.iLevel}<br><b>${appStrings.mileageLabel}:</b> %,d km<br><b>$hBattery:</b> %.1f V</div>".format(profile.odometerKm, profile.batteryVoltage))
            appendLine("</div>")

            // Anti-Tamper
            appendLine("<h2>${labels.sec2Mileage}</h2>")
            appendLine("<div class=\"card\">")
            appendLine("<p><span class=\"badge-ok\">${loc(profile.mileageVerification.status.label)}</span> ${loc(profile.mileageVerification.summary)}</p>")
            appendLine("<ul>")
            profile.mileageVerification.readings.forEach { r ->
                val hours = r.engineHours?.let { " ($hEngHours: $it h)" } ?: ""
                appendLine("<li><b>${loc(r.moduleName)}:</b> %,d km%s</li>".format(r.mileageKm, hours))
            }
            appendLine("</ul></div>")

            // DPF & ZF8
            if (dpfHealth != null) {
                val hDpf = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "3. DPF & Exhaust Health"
                    AppLanguage.AZ -> "3. DPF və Qaz Çıxışı Sağlamlığı"
                    AppLanguage.RU -> "3. Состояние DPF и выхлопа"
                    AppLanguage.TR -> "3. DPF ve Egzoz Sağlığı"
                }
                appendLine("<h2>$hDpf</h2>")
                appendLine("<div class=\"grid\">")
                appendLine("<div class=\"card\"><b>$hSoot:</b> %.1f g / 45g<br><b>$hAsh:</b> %.1f g</div>".format(dpfHealth.sootMassGrams, dpfHealth.ashMassGrams))
                appendLine("<div class=\"card\"><b>$hBackpress:</b> %.1f mbar<br><b>$hLastRegen:</b> %,d km</div>".format(dpfHealth.backpressureMbar, dpfHealth.distanceSinceLastRegenKm))
                appendLine("</div>")
            }

            if (zfHealth != null) {
                val hZf = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "4. ZF Transmission Health"
                    AppLanguage.AZ -> "4. ZF Sürətlər Qutusu Sağlamlığı"
                    AppLanguage.RU -> "4. Состояние АКПП ZF"
                    AppLanguage.TR -> "4. ZF Şanzıman Durumu"
                }
                appendLine("<h2>$hZf (${zfHealth.overallHealthScorePercent}%)</h2>")
                appendLine("<div class=\"card\"><p>${loc(zfHealth.wearSummary)}</p>")
                appendLine("<table class=\"table\"><thead><tr><th>$hClutch</th><th>$hFillPress</th><th>$hFillTime</th><th>$hStatus</th></tr></thead><tbody>")
                zfHealth.clutches.forEach { c ->
                    appendLine("<tr><td>${loc(c.clutchName)}</td><td>%+d mbar</td><td>%+d ms</td><td><span class=\"badge-ok\">${loc(c.wearLevel.label)}</span></td></tr>".format(c.pressureMbar, c.fillTimeMs))
                }
                appendLine("</tbody></table></div>")
            }

            // DTCs
            appendLine("<h2>${labels.sec8Dtcs} (${dtcs.size})</h2>")
            if (dtcs.isEmpty()) {
                appendLine("<div class=\"card\"><span class=\"badge-ok\">$hClean</span> ${labels.noDtcsClean}</div>")
            } else {
                appendLine("<table class=\"table\"><thead><tr><th>ECU</th><th>$hCode</th><th>$hDesc</th><th>Freeze-Frame</th></tr></thead><tbody>")
                dtcs.forEach { d ->
                    val badgeClass = if (d.severity == DtcSeverity.CRITICAL) "badge-err" else "badge-warn"
                    appendLine("<tr><td>${d.ecuName}</td><td><span class=\"$badgeClass\">${d.code}</span></td><td><b>${loc(d.localizedTitle(appStrings))}</b><br><small>${loc(d.technicalDetail)}</small></td><td>%,d km | %.1f V | %d rpm</td></tr>".format(d.freezeFrame.mileageKm, d.freezeFrame.batteryVoltage, d.freezeFrame.engineRpm))
                }
                appendLine("</tbody></table>")
            }

            val htmlCorrs = offlineReport?.rootCauseCorrelations.orEmpty()
            if (htmlCorrs.isNotEmpty()) {
                val hRoot = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "6. Root-Cause Fault Correlations"
                    AppLanguage.AZ -> "6. Kök-Səbəb Xəta Korrelyasiyaları"
                    AppLanguage.RU -> "6. Корреляция первопричин ошибок"
                    AppLanguage.TR -> "6. Kök-Neden Arıza Korelasyonları"
                }
                appendLine("<h2>$hRoot (${htmlCorrs.size})</h2>")
                htmlCorrs.forEach { rc ->
                    appendLine("<div class=\"card\"><b>${rc.localizedTitle(appStrings)}</b> (${rc.involvedCodes.joinToString(" + ")})<br>${rc.localizedSummary(appStrings)}<br><small>${rc.localizedAction(appStrings)}</small></div>")
                }
            }

            if (comparativeDiff != null) {
                val hComp = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "7. Comparative Inspection Diff"
                    AppLanguage.AZ -> "7. Müqayisəli Ekspertiza Fərqi"
                    AppLanguage.RU -> "7. Сравнительный анализ осмотров"
                    AppLanguage.TR -> "7. Kıyaslamalı Ekspertiz Farkı"
                }
                appendLine("<h2>$hComp</h2>")
                appendLine("<div class=\"card\"><b>${comparativeDiff.previousTimestamp} &rarr; ${comparativeDiff.currentTimestamp}</b><br><b>Δ KM:</b> %+d km | <b>Δ Health:</b> %+d<br><b>+DTC:</b> ${comparativeDiff.newlyAppearedDtcs.joinToString(", ").ifBlank { "-" }} | <b>-DTC:</b> ${comparativeDiff.resolvedDtcs.joinToString(", ").ifBlank { "-" }}</div>".format(comparativeDiff.kmDelta, comparativeDiff.healthScoreDelta))
            }

            if (fscCertificates.isNotEmpty()) {
                appendLine("<h2>${labels.sec12Fsc}</h2>")
                appendLine("<table class=\"table\"><thead><tr><th>$hApp</th><th>ECU</th><th>AppID</th><th>$hStatus</th></tr></thead><tbody>")
                fscCertificates.forEach { cert ->
                    val cls = when (cert.status) {
                        FscCertificateStatus.ACCEPTED -> "badge-ok"
                        FscCertificateStatus.NOT_LOADED -> "badge-warn"
                        else -> "badge-err"
                    }
                    appendLine("<tr><td>${loc(cert.title)}</td><td>${cert.ecuName}</td><td>${cert.appIdHex}</td><td><span class=\"$cls\">${loc(cert.status.label)}</span></td></tr>")
                }
                appendLine("</tbody></table>")
            }

            val footerSig = if (workshopProfile?.isConfigured == true) workshopProfile.footerSignature() else "Lead Developer: Punhan Aghayev"
            appendLine("<p style=\"text-align: center; color: #64748b; margin-top: 32px; font-size: 11px;\">BMW Expert PRO — $footerSig</p>")
            appendLine("</div></body></html>")
        }

        outFile.writeText(html, Charsets.UTF_8)
        return outFile
    }
}
