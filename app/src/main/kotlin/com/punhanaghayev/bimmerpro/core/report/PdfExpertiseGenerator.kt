package com.punhanaghayev.bimmerpro.core.report

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExpertiseResult(
    val displayPath: String,
    val shareUri: Uri?
)

object PdfExpertiseGenerator {

    private const val EXPORT_FOLDER = "BMW Export PRO"

    fun generateAndSave(
        context: Context,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>
    ): Result<PdfExpertiseResult> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.rgb(12, 24, 48) }
        val accentPaint = Paint().apply { color = Color.rgb(0, 122, 255) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            isFakeBoldText = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.rgb(190, 215, 255)
            textSize = 10.5f
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(0, 90, 200)
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 35, 45)
            textSize = 10.5f
        }
        val monoPaint = Paint().apply {
            color = Color.rgb(45, 55, 70)
            textSize = 9.5f
            typeface = android.graphics.Typeface.MONOSPACE
        }
        val linePaint = Paint().apply {
            color = Color.rgb(215, 222, 232)
            strokeWidth = 1f
        }

        // Top Branded Banner
        canvas.drawRect(0f, 0f, 595f, 88f, headerBg)
        canvas.drawRect(0f, 84f, 595f, 88f, accentPaint)
        canvas.drawText("BMW EXPERT PRO — VEHICLE EXPERTISE REPORT", 32f, 38f, titlePaint)
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("Generated: $dateStr  |  ISTA+/E-Sys Diagnostic & Mileage Audit", 32f, 62f, subHeaderPaint)

        var y = 118f
        canvas.drawText("1. VEHICLE IDENTIFICATION & HARDWARE", 32f, y, sectionPaint)
        y += 18f
        canvas.drawText("Model: ${profile.modelDisplayName} (${profile.chassis.name})  |  Engine: ${profile.engineCode}", 32f, y, bodyPaint)
        y += 15f
        canvas.drawText("VIN: ${profile.vin}  |  Year: ${profile.productionYear}  |  I-Level: ${profile.iLevel}", 32f, y, monoPaint)
        y += 15f
        canvas.drawText("Odometer: %,d km  |  Battery: %.2f V  |  Mileage Audit: ${profile.mileageVerification.status.name}".format(profile.odometerKm, profile.batteryVoltage), 32f, y, bodyPaint)
        y += 12f
        canvas.drawLine(32f, y, 563f, y, linePaint)

        y += 24f
        val healthScore = (100 - dtcs.size * 8).coerceIn(15, 100)
        canvas.drawText("2. DIAGNOSTIC SUMMARY (Health Score: $healthScore / 100)", 32f, y, sectionPaint)
        y += 18f
        canvas.drawText("Discovered ECUs: ${ecus.size}  |  Total Faults (DTC): ${dtcs.size}", 32f, y, bodyPaint)
        y += 12f
        canvas.drawLine(32f, y, 563f, y, linePaint)

        y += 24f
        canvas.drawText("3. FAULT MEMORY (DTC) DETAILS", 32f, y, sectionPaint)
        y += 18f
        if (dtcs.isEmpty()) {
            canvas.drawText("No active or stored fault codes detected. All scanned modules report clean.", 32f, y, bodyPaint)
            y += 18f
        } else {
            dtcs.take(18).forEach { dtc ->
                if (y > 760f) return@forEach
                canvas.drawText("[${dtc.code}] ${dtc.ecuName} (${dtc.status.name}) - ${dtc.title.take(58)}", 32f, y, monoPaint)
                y += 14f
            }
        }

        y += 10f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 22f
        canvas.drawText("4. DISCOVERED ECU TOPOLOGY (TOP MODULES)", 32f, y, sectionPaint)
        y += 16f
        ecus.take(12).forEach { ecu ->
            if (y > 805f) return@forEach
            canvas.drawText("${ecu.shortName.padEnd(10)} (${ecu.addressHex})  HW:${ecu.hardwareVersion}  SW:${ecu.softwareVersion}  DTC:${ecu.activeDtcCount}", 32f, y, monoPaint)
            y += 13f
        }

        canvas.drawText("BMW Expert PRO • Automated Workshop Expertise PDF", 32f, 825f, subHeaderPaint.apply { color = Color.GRAY })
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

    fun sharePdf(context: Context, uri: Uri, vin: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "BMW Expert PRO Expertise Report ($vin)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share BMW Expertise PDF"))
    }
}
