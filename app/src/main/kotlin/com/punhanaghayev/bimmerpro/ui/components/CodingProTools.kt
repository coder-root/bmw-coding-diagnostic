package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.CodingBackupSnapshot
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

/**
 * Visual CAFD / NCD Hex Diff & Snapshot Time Machine Dialog.
 * Compares two coding backup snapshots byte-by-byte and allows 1-tap restore.
 */
@Composable
fun HexDiffTimeMachineDialog(
    backups: List<CodingBackupSnapshot>,
    onDismiss: () -> Unit,
    onRestoreSnapshot: (String) -> Unit
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    var idxA by remember { mutableIntStateOf(0) }
    var idxB by remember { mutableIntStateOf(if (backups.size > 1) 1 else 0) }

    val snapA = backups.getOrNull(idxA)
    val snapB = backups.getOrNull(idxB)
    val hexA = snapA?.cafdByteSnapshot?.values?.firstOrNull().orEmpty().chunked(2)
    val hexB = snapB?.cafdByteSnapshot?.values?.firstOrNull().orEmpty().chunked(2)
    val maxBytes = maxOf(hexA.size, hexB.size).coerceAtMost(32)

    val title = when (lang) {
        AppLanguage.EN -> "Visual CAFD / NCD Hex Diff & Time Machine"
        AppLanguage.DE -> "Visueller CAFD / NCD Hex-Diff & Zeitmaschine"
        AppLanguage.AZ -> "Vizual CAFD / NCD Hex Diff & Zaman Maşını"
        AppLanguage.RU -> "Визуальный CAFD / NCD Hex Diff и откат"
        AppLanguage.TR -> "Görsel CAFD / NCD Hex Diff & Zaman Makinesi"
    }

    val noSnapMsg = when (lang) {
        AppLanguage.EN -> "No snapshots available."
        AppLanguage.DE -> "Keine Snapshots verfügbar."
        AppLanguage.AZ -> "Heç bir ehtiyat nüsxə yoxdur."
        AppLanguage.RU -> "Снимки отсутствуют."
        AppLanguage.TR -> "Henüz yedek snapshot bulunmuyor."
    }
    val restoreBtnLbl = when (lang) {
        AppLanguage.EN -> "Restore #${idxA + 1}"
        AppLanguage.DE -> "#${idxA + 1} Wiederherstellen"
        AppLanguage.AZ -> "#${idxA + 1} Bərpa Et"
        AppLanguage.RU -> "Восстановить #${idxA + 1}"
        AppLanguage.TR -> "#${idxA + 1} Geri Yükle"
    }
    val closeBtnLbl = when (lang) {
        AppLanguage.EN -> "Close"
        AppLanguage.DE -> "Schließen"
        AppLanguage.AZ -> "Bağla"
        AppLanguage.RU -> "Закрыть"
        AppLanguage.TR -> "Kapat"
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth().padding(0.dp),
            color = theme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("✕", color = theme.textSecondary, fontSize = 16.sp) }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (snapA == null) {
                        Text(noSnapMsg, color = theme.textSecondary, fontSize = 12.sp)
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { idxA = (idxA + 1) % backups.size },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("A: #${idxA + 1} (${snapA.timestamp})", fontSize = 10.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { idxB = (idxB + 1) % backups.size },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("B: #${idxB + 1} (${snapB?.timestamp ?: "-"})", fontSize = 10.sp, maxLines = 1)
                            }
                        }

                        Text(
                            "A: ${snapA.ecuName} • ${com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(snapA.summary, lang)}",
                            color = theme.primaryBright,
                            fontSize = 11.sp
                        )
                        if (snapB != null && idxB != idxA) {
                            Text(
                                "B: ${snapB.ecuName} • ${com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(snapB.summary, lang)}",
                                color = StatusAmber,
                                fontSize = 11.sp
                            )
                        }

                        HorizontalDivider(color = theme.outline)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.card)
                                .border(1.dp, theme.outline, RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val diffs = (0 until maxBytes).mapNotNull { i ->
                                val bA = hexA.getOrNull(i) ?: "00"
                                val bB = hexB.getOrNull(i) ?: "00"
                                if (bA != bB || i < 12) Triple(i, bA, bB) else null
                            }
                            diffs.take(24).forEach { (offset, bA, bB) ->
                                val changed = bA != bB
                                val rowBg = if (changed) StatusAmber.copy(alpha = 0.16f) else Color.Transparent
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowBg, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("0x%02X".format(offset), color = theme.textSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text(bA, color = if (changed) StatusRed else theme.textPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text("->", color = theme.textSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text(bB, color = if (changed) StatusGreen else theme.textPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                if (snapA != null) {
                    BmwPrimaryButton(
                        text = restoreBtnLbl,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onRestoreSnapshot(snapA.id)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Custom Coding Bundle Save / QR Matrix / JSON Share & Import Dialog.
 */
@Composable
fun CustomBundleShareDialog(
    stagedPresets: Map<String, Int>,
    onDismiss: () -> Unit,
    onImportBundle: (Map<String, Int>) -> Unit
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    var bundleName by remember { mutableStateOf("F30_Customer_Standard") }
    val bundleString = remember(bundleName, stagedPresets) {
        "BMW-BUNDLE:${bundleName.trim().replace(" ", "_")}|" +
            stagedPresets.entries.joinToString(";") { "${it.key}=${it.value}" }
    }
    var importInput by remember { mutableStateOf("") }

    val title = when (lang) {
        AppLanguage.EN -> "Coding Bundle QR / JSON Share & Import"
        AppLanguage.DE -> "Codierpaket QR / JSON Teilen & Importieren"
        AppLanguage.AZ -> "Kodlaşdırma Paketi QR / JSON Paylaş & İdxal"
        AppLanguage.RU -> "Пакет кодировок QR / JSON: экспорт и импорт"
        AppLanguage.TR -> "Kişisel Kodlama Paketi QR / JSON Paylaş & İçe Aktar"
    }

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
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("✕", color = theme.textSecondary, fontSize = 16.sp) }
                }
                HorizontalDivider(color = theme.outline)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                OutlinedTextField(
                    value = bundleName,
                    onValueChange = { bundleName = it },
                    label = { Text("Bundle Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Deterministic 21x21 QR-style visual matrix encoding bundle hash & finder patterns
                val matrixSeed = bundleString.hashCode()
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(8.dp)
                ) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        val cells = 21
                        val cellPx = size.width / cells
                        fun drawFinder(ox: Int, oy: Int) {
                            for (y in 0 until 7) for (x in 0 until 7) {
                                val border = x == 0 || x == 6 || y == 0 || y == 6
                                val center = x in 2..4 && y in 2..4
                                if (border || center) {
                                    drawRect(
                                        color = Color.Black,
                                        topLeft = Offset((ox + x) * cellPx, (oy + y) * cellPx),
                                        size = Size(cellPx, cellPx)
                                    )
                                }
                            }
                        }
                        drawFinder(0, 0)
                        drawFinder(cells - 7, 0)
                        drawFinder(0, cells - 7)
                        for (y in 0 until cells) {
                            for (x in 0 until cells) {
                                val inFinder = (x < 8 && y < 8) || (x >= cells - 8 && y < 8) || (x < 8 && y >= cells - 8)
                                if (!inFinder) {
                                    val bit = ((matrixSeed xor (x * 31 + y * 97)) and 1) == 0
                                    if (bit) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(x * cellPx, y * cellPx),
                                            size = Size(cellPx, cellPx)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    bundleString,
                    color = StatusGreen,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.surface)
                        .padding(6.dp)
                )

                HorizontalDivider(color = theme.outline)

                OutlinedTextField(
                    value = importInput,
                    onValueChange = { importInput = it },
                    label = { Text("Paste BMW-BUNDLE:... or JSON to Import", fontSize = 10.sp) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                }
                BmwPrimaryButton(
                    text = "Import Bundle",
                    enabled = importInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val body = importInput.substringAfter("|").ifBlank { importInput }
                        val parsed = body.split(";", ",")
                            .mapNotNull { entry ->
                                val parts = entry.replace("{", "").replace("}", "").replace("\"", "").split("=", ":")
                                if (parts.size == 2) {
                                    val k = parts[0].trim()
                                    val v = parts[1].trim().toIntOrNull()
                                    if (k.isNotBlank() && v != null) k to v else null
                                } else null
                            }.toMap()
                        if (parsed.isNotEmpty()) {
                            onImportBundle(parsed)
                            onDismiss()
                        }
                    }
                )
            }
        }
    }
}
