package com.punhanaghayev.bimmerpro.core.report

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcMemoryType
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExpertiseResult(
    val displayPath: String,
    val shareUri: Uri?
)

private data class PdfLabels(
    val reportTitle: String,
    val generatedPrefix: String,
    val subTitle: String,
    val sec1: String,
    val modelLabel: String,
    val engineLabel: String,
    val vinLabel: String,
    val yearLabel: String,
    val odometerLabel: String,
    val batteryLabel: String,
    val mileageAuditLabel: String,
    val sec2: String,
    val healthScoreLabel: String,
    val discoveredEcusLabel: String,
    val totalFaultsLabel: String,
    val sec3: String,
    val noFaultsText: String,
    val sec4: String,
    val footerText: String,
    val shareSubject: String,
    val shareChooser: String
)

object PdfExpertiseGenerator {

    private const val EXPORT_FOLDER = "BMW Expert PRO"
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN_X = 32f
    private const val CONTENT_W = PAGE_W - 64f

    private fun labelsFor(lang: AppLanguage): PdfLabels = when (lang) {
        AppLanguage.TR -> PdfLabels(
            reportTitle = "BMW EXPERT PRO — ARAÇ EKSPERTİZ RAPORU",
            generatedPrefix = "Oluşturulma",
            subTitle = "ISTA+/E-Sys Teşhis & Kilometre Doğrulama Raporu",
            sec1 = "1. ARAÇ KİMLİĞİ VE DONANIM",
            modelLabel = "Model",
            engineLabel = "Motor",
            vinLabel = "Şasi (VIN)",
            yearLabel = "Yıl",
            odometerLabel = "Kilometre",
            batteryLabel = "Akü",
            mileageAuditLabel = "KM Denetimi",
            sec2 = "2. TEŞHİS ÖZETİ",
            healthScoreLabel = "Sağlık Skoru",
            discoveredEcusLabel = "Bulunan ECU",
            totalFaultsLabel = "Toplam Arıza (DTC)",
            sec3 = "3. ARIZA HAFIZASI (DTC) DETAYLARI",
            noFaultsText = "Aktif veya kayıtlı arıza kodu bulunamadı. Tüm modüller temiz.",
            sec4 = "4. KEŞFEDİLEN ECU TOPOLOJİSİ",
            footerText = "BMW Expert PRO • Otomatik Atölye Ekspertiz PDF Raporu",
            shareSubject = "BMW Expert PRO Ekspertiz Raporu",
            shareChooser = "BMW Ekspertiz PDF Paylaş"
        )
        AppLanguage.AZ -> PdfLabels(
            reportTitle = "BMW EXPERT PRO — AVTOMOBİL EKSPERTİZ HESABATI",
            generatedPrefix = "Tarix",
            subTitle = "ISTA+/E-Sys Diaqnostika və Yürüş Yoxlaması",
            sec1 = "1. AVTOMOBİL KİMLİYİ VƏ AVADANLIQ",
            modelLabel = "Model",
            engineLabel = "Mühərrik",
            vinLabel = "VIN",
            yearLabel = "İl",
            odometerLabel = "Yürüş",
            batteryLabel = "Akkumulyator",
            mileageAuditLabel = "Yürüş Yoxlaması",
            sec2 = "2. DİAQNOSTİKA XÜLASƏSİ",
            healthScoreLabel = "Sağlamlıq Balı",
            discoveredEcusLabel = "Tapılan ECU",
            totalFaultsLabel = "Ümumi Xəta (DTC)",
            sec3 = "3. XƏTA YADDAŞI (DTC) TƏFƏRRÜATLARI",
            noFaultsText = "Aktiv və ya yaddaşda xəta kodu tapılmadı. Bütün modullar təmizdir.",
            sec4 = "4. KƏŞF EDİLƏN ECU TOPOLOGİYASI",
            footerText = "BMW Expert PRO • Avtomatik Servis Ekspertiz PDF Hesabatı",
            shareSubject = "BMW Expert PRO Ekspertiz Hesabatı",
            shareChooser = "BMW Ekspertiz PDF Paylaş"
        )
        AppLanguage.DE -> PdfLabels(
            reportTitle = "BMW EXPERT PRO — FAHRZEUG-GUTACHTEN",
            generatedPrefix = "Erstellt",
            subTitle = "ISTA+/E-Sys Diagnose & Kilometerstand-Prüfung",
            sec1 = "1. FAHRZEUGIDENTIFIKATION & HARDWARE",
            modelLabel = "Modell",
            engineLabel = "Motor",
            vinLabel = "FIN (VIN)",
            yearLabel = "Baujahr",
            odometerLabel = "Kilometerstand",
            batteryLabel = "Batterie",
            mileageAuditLabel = "KM-Prüfung",
            sec2 = "2. DIAGNOSE-ZUSAMMENFASSUNG",
            healthScoreLabel = "Zustandsbewertung",
            discoveredEcusLabel = "Erkannte ECUs",
            totalFaultsLabel = "Fehlercodes (DTC)",
            sec3 = "3. FEHLERSPEICHER-DETAILS (DTC)",
            noFaultsText = "Keine aktiven oder gespeicherten Fehlercodes erkannt. Alle Module fehlerfrei.",
            sec4 = "4. ERKANNTE ECU-TOPOLOGIE",
            footerText = "BMW Expert PRO • Automatisierter Werkstatt-PDF-Bericht",
            shareSubject = "BMW Expert PRO Diagnosebericht",
            shareChooser = "BMW Diagnose-PDF teilen"
        )
        AppLanguage.RU -> PdfLabels(
            reportTitle = "BMW EXPERT PRO — ОТЧЁТ ЭКСПЕРТИЗЫ АВТО",
            generatedPrefix = "Создано",
            subTitle = "Диагностика ISTA+/E-Sys и проверка пробега",
            sec1 = "1. ИДЕНТИФИКАЦИЯ И ОБОРУДОВАНИЕ",
            modelLabel = "Модель",
            engineLabel = "Двигатель",
            vinLabel = "VIN",
            yearLabel = "Год",
            odometerLabel = "Пробег",
            batteryLabel = "АКБ",
            mileageAuditLabel = "Проверка пробега",
            sec2 = "2. СВОДКА ДИАГНОСТИКИ",
            healthScoreLabel = "Индекс здоровья",
            discoveredEcusLabel = "Найдено ЭБУ",
            totalFaultsLabel = "Всего ошибок (DTC)",
            sec3 = "3. ДЕТАЛИ ПАМЯТИ ОШИБОК (DTC)",
            noFaultsText = "Активных или сохранённых кодов ошибок не обнаружено.",
            sec4 = "4. ТОПОЛОГИЯ ОБНАРУЖЕННЫХ ЭБУ",
            footerText = "BMW Expert PRO • Автоматический PDF-отчёт экспертизы",
            shareSubject = "Отчёт экспертизы BMW Expert PRO",
            shareChooser = "Поделиться PDF-отчётом BMW"
        )
        AppLanguage.EN -> PdfLabels(
            reportTitle = "BMW EXPERT PRO — VEHICLE EXPERTISE REPORT",
            generatedPrefix = "Generated",
            subTitle = "ISTA+/E-Sys Diagnostic & Mileage Audit",
            sec1 = "1. VEHICLE IDENTIFICATION & HARDWARE",
            modelLabel = "Model",
            engineLabel = "Engine",
            vinLabel = "VIN",
            yearLabel = "Year",
            odometerLabel = "Odometer",
            batteryLabel = "Battery",
            mileageAuditLabel = "Mileage Audit",
            sec2 = "2. DIAGNOSTIC SUMMARY",
            healthScoreLabel = "Health Score",
            discoveredEcusLabel = "Discovered ECUs",
            totalFaultsLabel = "Total Faults (DTC)",
            sec3 = "3. FAULT MEMORY (DTC) DETAILS",
            noFaultsText = "No active or stored fault codes detected. All scanned modules report clean.",
            sec4 = "4. DISCOVERED ECU TOPOLOGY",
            footerText = "BMW Expert PRO • Automated Workshop Expertise PDF",
            shareSubject = "BMW Expert PRO Expertise Report",
            shareChooser = "Share BMW Expertise PDF"
        )
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (paint.measureText(text) <= maxWidth) return listOf(text)
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    fun generateAndSave(
        context: Context,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>,
        language: AppLanguage = AppLanguage.EN
    ): Result<PdfExpertiseResult> = runCatching {
        val l = labelsFor(language)
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas

        val headerBg = Paint().apply { color = Color.rgb(11, 20, 38) }
        val mLightBlue = Paint().apply { color = Color.rgb(0, 154, 218) }
        val mDarkBlue = Paint().apply { color = Color.rgb(16, 46, 122) }
        val mRed = Paint().apply { color = Color.rgb(226, 29, 43) }
        val cardBg = Paint().apply { color = Color.rgb(243, 246, 251) }
        val altRowBg = Paint().apply { color = Color.rgb(248, 250, 253) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 15.5f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.rgb(190, 215, 255)
            textSize = 9.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(0, 82, 180)
            textSize = 11.5f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(28, 34, 46)
            textSize = 10f
            isAntiAlias = true
        }
        val monoPaint = Paint().apply {
            color = Color.rgb(42, 52, 68)
            textSize = 9f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = Color.rgb(120, 130, 145)
            textSize = 8.5f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(215, 222, 232)
            strokeWidth = 1f
        }

        fun drawFooter(c: android.graphics.Canvas, num: Int) {
            c.drawLine(MARGIN_X, 808f, PAGE_W - MARGIN_X, 808f, linePaint)
            c.drawText(l.footerText, MARGIN_X, 824f, footerPaint)
            c.drawText("#$num", PAGE_W - MARGIN_X - 18f, 824f, footerPaint)
        }

        fun newPage(): Float {
            drawFooter(canvas, pageNum)
            doc.finishPage(page)
            pageNum += 1
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            // Slim continuation header bar
            canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 26f, headerBg)
            canvas.drawRect(0f, 26f, PAGE_W / 3f, 29f, mLightBlue)
            canvas.drawRect(PAGE_W / 3f, 26f, 2f * PAGE_W / 3f, 29f, mDarkBlue)
            canvas.drawRect(2f * PAGE_W / 3f, 26f, PAGE_W.toFloat(), 29f, mRed)
            return 52f
        }

        // Top Branded Banner with M-Sport Tri-Color Stripe
        canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 82f, headerBg)
        canvas.drawRect(0f, 82f, PAGE_W / 3f, 87f, mLightBlue)
        canvas.drawRect(PAGE_W / 3f, 82f, 2f * PAGE_W / 3f, 87f, mDarkBlue)
        canvas.drawRect(2f * PAGE_W / 3f, 82f, PAGE_W.toFloat(), 87f, mRed)
        canvas.drawText(l.reportTitle, MARGIN_X, 36f, titlePaint)
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("${l.generatedPrefix}: $dateStr  |  ${l.subTitle}", MARGIN_X, 58f, subHeaderPaint)

        var y = 112f
        canvas.drawText(l.sec1, MARGIN_X, y, sectionPaint)
        y += 10f
        canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_W - MARGIN_X, y + 62f), 8f, 8f, cardBg)
        y += 17f
        canvas.drawText("${l.modelLabel}: ${profile.modelDisplayName} (${profile.chassis.name})  |  ${l.engineLabel}: ${profile.engineCode}", MARGIN_X + 10f, y, bodyPaint)
        y += 16f
        canvas.drawText("${l.vinLabel}: ${profile.vin}  |  ${l.yearLabel}: ${profile.productionYear}  |  I-Level: ${profile.iLevel}", MARGIN_X + 10f, y, monoPaint)
        y += 16f
        canvas.drawText("${l.odometerLabel}: %,d km  |  ${l.batteryLabel}: %.2f V  |  ${l.mileageAuditLabel}: ${profile.mileageVerification.status.name}".format(profile.odometerKm, profile.batteryVoltage), MARGIN_X + 10f, y, bodyPaint)

        y += 30f
        val critDtcs = dtcs.count { it.severity == com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.CRITICAL }
        val warnDtcs = dtcs.count { it.severity == com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.WARNING }
        val tamperPen = when (profile.mileageVerification.status) {
            com.punhanaghayev.bimmerpro.core.bmw.TamperStatus.SUSPICIOUS_MISMATCH -> 45
            com.punhanaghayev.bimmerpro.core.bmw.TamperStatus.MINOR_DRIFT -> 8
            com.punhanaghayev.bimmerpro.core.bmw.TamperStatus.VERIFIED -> 0
        }
        val healthScore = (100 - tamperPen - critDtcs * 14 - warnDtcs * 4).coerceIn(10, 100)
        canvas.drawText("${l.sec2} (${l.healthScoreLabel}: $healthScore / 100)", MARGIN_X, y, sectionPaint)
        y += 10f
        val scorePaint = Paint().apply {
            color = when {
                healthScore >= 80 -> Color.rgb(22, 163, 74)
                healthScore >= 50 -> Color.rgb(217, 119, 6)
                else -> Color.rgb(220, 38, 38)
            }
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_W - MARGIN_X, y + 34f), 8f, 8f, cardBg)
        canvas.drawRoundRect(RectF(MARGIN_X + 8f, y + 6f, MARGIN_X + 86f, y + 28f), 6f, 6f, scorePaint)
        val badgeText = Paint().apply {
            color = Color.WHITE
            textSize = 10f
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText("$healthScore / 100", MARGIN_X + 20f, y + 21f, badgeText)
        canvas.drawText("${l.discoveredEcusLabel}: ${ecus.size}   |   ${l.totalFaultsLabel}: ${dtcs.size}", MARGIN_X + 100f, y + 21f, bodyPaint)

        y += 54f
        canvas.drawText(l.sec3, MARGIN_X, y, sectionPaint)
        y += 16f
        if (dtcs.isEmpty()) {
            canvas.drawText(l.noFaultsText, MARGIN_X, y, bodyPaint)
            y += 18f
        } else {
            dtcs.forEachIndexed { idx, dtc ->
                val localizedTitle = GlobalTextLocalizer.localize(dtc.title, language)
                val fullLine = "[${dtc.code}] ${dtc.ecuName} (${dtc.status.name}) - $localizedTitle"
                val wrapped = wrapText(fullLine, monoPaint, CONTENT_W - 12f)
                val neededH = wrapped.size * 13f + 6f
                if (y + neededH > 785f) {
                    y = newPage()
                }
                if (idx % 2 == 0) {
                    canvas.drawRoundRect(RectF(MARGIN_X, y - 10f, PAGE_W - MARGIN_X, y - 10f + neededH), 4f, 4f, altRowBg)
                }
                wrapped.forEach { wLine ->
                    canvas.drawText(wLine, MARGIN_X + 6f, y, monoPaint)
                    y += 13f
                }
                y += 4f
            }
        }

        if (y + 60f > 785f) {
            y = newPage()
        } else {
            y += 8f
            canvas.drawLine(MARGIN_X, y, PAGE_W - MARGIN_X, y, linePaint)
            y += 22f
        }

        canvas.drawText(l.sec4, MARGIN_X, y, sectionPaint)
        y += 16f
        ecus.forEachIndexed { idx, ecu ->
            if (y + 16f > 785f) {
                y = newPage()
            }
            if (idx % 2 == 0) {
                canvas.drawRect(MARGIN_X, y - 10f, PAGE_W - MARGIN_X, y + 4f, altRowBg)
            }
            val rowText = "${ecu.shortName.padEnd(10)} (${ecu.addressHex})  HW:${ecu.hardwareVersion}  SW:${ecu.softwareVersion}  DTC:${ecu.activeDtcCount}"
            canvas.drawText(rowText, MARGIN_X + 6f, y, monoPaint)
            y += 14f
        }

        drawFooter(canvas, pageNum)
        doc.finishPage(page)

        val fileName = "BMW_Expertise_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.pdf"
        var savedUri: Uri? = null
        val displayPath: String

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$EXPORT_FOLDER")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("MediaStore PDF insert failed")
            resolver.openOutputStream(uri)?.use { doc.writeTo(it) } ?: error("Unable to open PDF stream")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            savedUri = uri
            displayPath = "Download/$EXPORT_FOLDER/$fileName"
        } else {
            @Suppress("DEPRECATION")
            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val dir = File(downloads, EXPORT_FOLDER).apply { mkdirs() }
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { doc.writeTo(it) }
            savedUri = runCatching {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            }.getOrNull()
            displayPath = outFile.absolutePath
        }
        doc.close()
        PdfExpertiseResult(displayPath = displayPath, shareUri = savedUri)
    }

    fun sharePdf(context: Context, uri: Uri, vin: String, language: AppLanguage = AppLanguage.EN) {
        val l = labelsFor(language)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${l.shareSubject} ($vin)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, l.shareChooser))
    }

    /**
     * Generates a concise 1-2 page DTC Error & Warning Summary PDF (with ECU count & memory/clearable status).
     */
    fun generateDtcSummaryPdf(
        context: Context,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>,
        language: AppLanguage
    ): Result<PdfExpertiseResult> = runCatching {
        val errWarnDtcs = dtcs.filter {
            it.severity == DtcSeverity.CRITICAL ||
                it.severity == DtcSeverity.WARNING ||
                it.memoryType == DtcMemoryType.ERROR_MEMORY ||
                it.memoryType == DtcMemoryType.PERMANENT_MEMORY
        }
        val l = labelsFor(language)
        val doc = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply { color = Color.WHITE; textSize = 16f; isFakeBoldText = true; isAntiAlias = true }
        val subPaint = Paint().apply { color = Color.parseColor("#CBD5E1"); textSize = 10f; isAntiAlias = true }
        val sectionPaint = Paint().apply { color = Color.parseColor("#0F172A"); textSize = 12f; isFakeBoldText = true; isAntiAlias = true }
        val bodyPaint = Paint().apply { color = Color.parseColor("#334155"); textSize = 10f; isAntiAlias = true }
        val monoPaint = Paint().apply { color = Color.parseColor("#0F172A"); textSize = 9f; typeface = Typeface.MONOSPACE; isAntiAlias = true }
        val headerBg = Paint().apply { color = Color.parseColor("#0B192C") }
        val altBg = Paint().apply { color = Color.parseColor("#F1F5F9") }

        val pdfTitle = when (language) {
            AppLanguage.TR -> "BMW Expert PRO — Arıza & Uyarı (Error/Warning) Özeti"
            AppLanguage.AZ -> "BMW Expert PRO — Xəta & Xəbərdarlıq (Error/Warning) Xülasəsi"
            AppLanguage.DE -> "BMW Expert PRO — Fehler- & Warnungsübersicht"
            AppLanguage.RU -> "BMW Expert PRO — Сводка ошибок и предупреждений"
            AppLanguage.EN -> "BMW Expert PRO — DTC Error & Warning Summary"
        }
        canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 66f, headerBg)
        canvas.drawText(pdfTitle, MARGIN_X, 28f, titlePaint)
        canvas.drawText("VIN: ${profile.vin}  •  ${profile.chassis.code}  •  ${"%,d".format(profile.odometerKm)} km  •  ECUs: ${ecus.size}", MARGIN_X, 48f, subPaint)

        var y = 92f
        val errCnt = errWarnDtcs.count { it.memoryType == DtcMemoryType.ERROR_MEMORY }
        val permCnt = errWarnDtcs.count { it.memoryType == DtcMemoryType.PERMANENT_MEMORY }
        canvas.drawText("Error/Warning DTCs: ${errWarnDtcs.size}  (Error Memory: $errCnt  |  Permanent: $permCnt)", MARGIN_X, y, sectionPaint)
        y += 18f

        if (errWarnDtcs.isEmpty()) {
            canvas.drawText(l.noFaultsText, MARGIN_X, y, bodyPaint)
        } else {
            errWarnDtcs.forEachIndexed { idx, dtc ->
                val memTag = when (dtc.memoryType) {
                    DtcMemoryType.ERROR_MEMORY -> "ERROR • Clearable"
                    DtcMemoryType.INFO_MEMORY -> "INFO • Clearable"
                    DtcMemoryType.PERMANENT_MEMORY -> "PERMANENT • Non-Clearable"
                }
                val locTitle = GlobalTextLocalizer.localize(dtc.title, language)
                val line = "[${dtc.code}] ${dtc.ecuName} ($memTag) - $locTitle"
                val wrapped = wrapText(line, monoPaint, CONTENT_W - 12f)
                val h = wrapped.size * 13f + 6f
                if (y + h > 785f) {
                    doc.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create()
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    y = 48f
                }
                if (idx % 2 == 0) {
                    canvas.drawRoundRect(RectF(MARGIN_X, y - 10f, PAGE_W - MARGIN_X, y - 10f + h), 4f, 4f, altBg)
                }
                wrapped.forEach { w ->
                    canvas.drawText(w, MARGIN_X + 6f, y, monoPaint)
                    y += 13f
                }
                y += 4f
            }
        }
        doc.finishPage(page)

        val fileName = "BMW_DTC_Summary_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.pdf"
        var savedUri: Uri? = null
        val displayPath: String
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$EXPORT_FOLDER")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: error("MediaStore insert failed")
            resolver.openOutputStream(uri)?.use { doc.writeTo(it) } ?: error("Unable to open PDF stream")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            savedUri = uri
            displayPath = "Download/$EXPORT_FOLDER/$fileName"
        } else {
            @Suppress("DEPRECATION")
            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val dir = File(downloads, EXPORT_FOLDER).apply { mkdirs() }
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { doc.writeTo(it) }
            savedUri = runCatching {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            }.getOrNull()
            displayPath = outFile.absolutePath
        }
        doc.close()
        PdfExpertiseResult(displayPath = displayPath, shareUri = savedUri)
    }
}
