package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.ProtocolLogEntry
import com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer
import kotlinx.coroutines.delay

private data class CanDbcFrame(
    val idHex: String,
    val bus: String,
    val hz: Int,
    val bytes: List<Int>,
    val prevBytes: List<Int>,
    val decodedSignal: String
)

private fun decodeUdsSid(bytes: List<Int>): String {
    val sid = bytes.firstOrNull() ?: return "RAW"
    return when (sid) {
        0x10 -> "DiagnosticSessionControl"
        0x50 -> "SessionControl+Resp"
        0x11 -> "ECUReset"
        0x51 -> "ECUReset+Resp"
        0x14 -> "ClearDTC"
        0x54 -> "ClearDTC+Resp"
        0x19 -> "ReadDTCInfo"
        0x59 -> "ReadDTCInfo+Resp"
        0x22 -> "ReadDataByID"
        0x62 -> "ReadDataByID+Resp"
        0x27 -> "SecurityAccess"
        0x67 -> "SecurityAccess+Resp"
        0x2E -> "WriteDataByID"
        0x6E -> "WriteDataByID+Resp"
        0x31 -> "RoutineControl"
        0x71 -> "RoutineControl+Resp"
        0x3E -> "TesterPresent"
        0x7E -> "TesterPresent+Resp"
        0x7F -> "NegativeResponse(NRC)"
        else -> "UDS 0x%02X".format(sid)
    }
}

private fun inferBmwBus(ecuAddress: Int): String = when (ecuAddress) {
    0x12, 0x18, 0x1A -> "PT-CAN"
    0x1C, 0x29, 0x30, 0x48 -> "FlexRay"
    0x40, 0x60, 0x63, 0x64, 0x72 -> "K-CAN"
    else -> "UDS"
}

@Composable
fun CanBusSnifferCard(
    isConnected: Boolean,
    protocolLogs: List<ProtocolLogEntry> = emptyList()
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val defaultExpanded = LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var isPaused by remember { mutableStateOf(false) }
    var busFilter by remember { mutableStateOf("ALL") }
    var idQuery by remember { mutableStateOf("") }
    var tick by remember { mutableIntStateOf(0) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(expanded, isPaused) {
        if (expanded && !isPaused) {
            while (true) {
                delay(450L)
                tick++
            }
        }
    }

    val title = when (strings.language) {
        AppLanguage.TR -> "CAN-Bus Ham Sniffer & DBC Çözücü (0x000–0x7FF)"
        AppLanguage.AZ -> "CAN-Bus Xam Sniffer & DBC Dekoder (0x000–0x7FF)"
        AppLanguage.DE -> "CAN-Bus Raw Sniffer & DBC-Decoder (0x000–0x7FF)"
        AppLanguage.RU -> "CAN-Bus Raw Sniffer & DBC-декодер (0x000–0x7FF)"
        AppLanguage.EN -> "CAN-Bus Raw Sniffer & DBC Decoder (0x000–0x7FF)"
    }
    val subLine1 = when (strings.language) {
        AppLanguage.TR -> "Canlı ID filtresi, Hz frekansı"
        AppLanguage.AZ -> "Canlı ID filtri, Hz tezliyi"
        AppLanguage.DE -> "Live-ID-Filter, Hz-Frequenz"
        AppLanguage.RU -> "Фильтр CAN ID, частота Hz"
        AppLanguage.EN -> "Live ID filter, Hz frequency"
    }
    val subLine2 = when (strings.language) {
        AppLanguage.TR -> "Değişen byte vurgulama"
        AppLanguage.AZ -> "Dəyişən bayt vurğulaması"
        AppLanguage.DE -> "Byte-Diff-Hervorhebung"
        AppLanguage.RU -> "Подсветка изменённых байтов"
        AppLanguage.EN -> "Changed-byte highlighting"
    }

    val frames = remember(tick) {
        val rpmByte = (0x24 + (tick % 7) * 3) and 0xFF
        val prevRpmByte = (0x24 + ((tick - 1).coerceAtLeast(0) % 7) * 3) and 0xFF
        val speedByte = (0x00 + (tick % 4) * 2) and 0xFF
        val prevSpeedByte = (0x00 + ((tick - 1).coerceAtLeast(0) % 4) * 2) and 0xFF
        val ibsByte = (0x8D + (tick % 3)) and 0xFF
        val prevIbsByte = (0x8D + ((tick - 1).coerceAtLeast(0) % 3)) and 0xFF
        listOf(
            CanDbcFrame(
                idHex = "0x0A5",
                bus = "PT-CAN",
                hz = 100,
                bytes = listOf(0x01, 0x08, rpmByte, 0x1A, 0x00, 0x42, 0x00, 0xF1),
                prevBytes = listOf(0x01, 0x08, prevRpmByte, 0x1A, 0x00, 0x42, 0x00, 0xF1),
                decodedSignal = "DME_Torque_RPM -> ${780 + (tick % 7) * 25} rpm • Load ${16 + (tick % 5)}%"
            ),
            CanDbcFrame(
                idHex = "0x130",
                bus = "K-CAN",
                hz = 20,
                bytes = listOf(0x45, 0x40, 0x21, 0x8F, 0xFE, 0x00, 0x00, 0x01),
                prevBytes = listOf(0x45, 0x40, 0x21, 0x8F, 0xFE, 0x00, 0x00, 0x01),
                decodedSignal = "CAS/FEM_Terminal -> KL15: ON • KL30B: ACTIVE"
            ),
            CanDbcFrame(
                idHex = "0x1A1",
                bus = "FlexRay",
                hz = 50,
                bytes = listOf(0x00, speedByte, 0x00, speedByte, 0x12, 0x00, 0x08, 0xC4),
                prevBytes = listOf(0x00, prevSpeedByte, 0x00, prevSpeedByte, 0x12, 0x00, 0x08, 0xC4),
                decodedSignal = "DSC_WheelSpeed -> ${(tick % 4) * 0.5} km/h • Yaw: 0.0°/s"
            ),
            CanDbcFrame(
                idHex = "0x1D0",
                bus = "PT-CAN",
                hz = 10,
                bytes = listOf(0x5A, 0x62, 0x14, 0x00, 0x3C, 0x00, 0x80, 0x11),
                prevBytes = listOf(0x5A, 0x62, 0x14, 0x00, 0x3C, 0x00, 0x80, 0x11),
                decodedSignal = "DME_Thermal -> Coolant: 90°C • Oil: 98°C"
            ),
            CanDbcFrame(
                idHex = "0x2F4",
                bus = "PT-CAN",
                hz = 50,
                bytes = listOf(0x01, 0x00, 0x01, 0xE2, 0x00, 0x10, 0x00, 0x00),
                prevBytes = listOf(0x01, 0x00, 0x01, 0xE2, 0x00, 0x10, 0x00, 0x00),
                decodedSignal = "EGS_ZF8_Gear -> P/N • TCC Lock: 0% • Oil: 74°C"
            ),
            CanDbcFrame(
                idHex = "0x3B4",
                bus = "K-CAN",
                hz = 5,
                bytes = listOf(ibsByte, 0x05, 0xF0, 0x19, 0x00, 0x56, 0x00, 0x01),
                prevBytes = listOf(prevIbsByte, 0x05, 0xF0, 0x19, 0x00, 0x56, 0x00, 0x01),
                decodedSignal = "IBS_Battery -> ${(14.1 + (tick % 3) * 0.1)} V • SOC: 86%"
            )
        )
    }

    val isLiveSocketCapture = isConnected && protocolLogs.isNotEmpty()
    val liveFrames = remember(protocolLogs, isPaused, isLiveSocketCapture) {
        if (!isLiveSocketCapture) {
            emptyList()
        } else {
            val recent = protocolLogs.takeLast(24)
            val prevByKey = mutableMapOf<String, List<Int>>()
            recent.mapNotNull { entry ->
                val bytes = entry.rawHex
                    .trim()
                    .split(Regex("[\\s,]+"))
                    .mapNotNull { token -> token.removePrefix("0x").toIntOrNull(16) }
                    .take(12)
                if (bytes.isEmpty()) return@mapNotNull null
                val key = "${entry.ecuAddress}_${entry.direction}"
                val prev = prevByKey[key] ?: bytes
                prevByKey[key] = bytes
                CanDbcFrame(
                    idHex = "0x%02X".format(entry.ecuAddress),
                    bus = inferBmwBus(entry.ecuAddress),
                    hz = 50,
                    bytes = bytes,
                    prevBytes = prev,
                    decodedSignal = "${entry.direction} ${entry.timestamp}\n${decodeUdsSid(bytes)} (${bytes.size} byte) — ${entry.summary}"
                )
            }.reversed()
        }
    }

    val activeFrames = if (isLiveSocketCapture && liveFrames.isNotEmpty()) liveFrames else frames
    val filtered = activeFrames.filter { f ->
        (busFilter == "ALL" || f.bus == busFilter) &&
            (idQuery.isBlank() || f.idHex.contains(idQuery.trim(), ignoreCase = true) ||
                f.decodedSignal.contains(idQuery.trim(), ignoreCase = true))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
        border = adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(subLine1, color = theme.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subLine2, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (expanded) strings.hideBtn else strings.showBtn,
                    color = theme.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("ALL", "PT-CAN", "K-CAN", "FlexRay").forEach { b ->
                        val selected = busFilter == b
                        Text(
                            text = b,
                            color = if (selected) theme.primaryBright else theme.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) theme.primary.copy(alpha = 0.18f) else theme.cardElevated)
                                .border(1.dp, if (selected) theme.primaryBright else theme.outline, RoundedCornerShape(6.dp))
                                .clickable { busFilter = b }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        onClick = {
                            val csv = buildString {
                                appendLine("CAN_ID,Bus,Hz,HexBytes,DecodedSignal")
                                filtered.forEach { f ->
                                    val hex = f.bytes.joinToString(" ") { "%02X".format(it) }
                                    val sig = f.decodedSignal.replace(",", ";")
                                    appendLine("${f.idHex},${f.bus},${f.hz},\"$hex\",\"$sig\"")
                                }
                            }
                            val fileName = "CAN_Sniffer_${System.currentTimeMillis() / 1000}.csv"
                            exportStatus = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                context = context,
                                fileName = fileName,
                                mimeType = "text/csv",
                                content = csv
                            ).fold(
                                onSuccess = { path -> "✓ $path" },
                                onFailure = { err -> "Error: ${err.message}" }
                            )
                        },
                        border = BorderStroke(1.dp, theme.primaryBright),
                        modifier = Modifier.height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Dışa Aktar"
                                AppLanguage.AZ -> "İxrac"
                                AppLanguage.DE -> "Export"
                                AppLanguage.RU -> "Экспорт"
                                AppLanguage.EN -> "Export"
                            },
                            fontSize = 10.sp,
                            color = theme.primaryBright
                        )
                    }
                    OutlinedButton(
                        onClick = { isPaused = !isPaused },
                        border = BorderStroke(1.dp, if (isPaused) StatusAmber else StatusGreen),
                        modifier = Modifier.height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (isPaused) "▶" else "⏸",
                            fontSize = 11.sp,
                            color = if (isPaused) StatusAmber else StatusGreen
                        )
                    }
                }

                exportStatus?.let { msg ->
                    Text(
                        text = msg,
                        color = StatusGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                BmwCompactTextField(
                    value = idQuery,
                    onValueChange = { idQuery = it },
                    placeholder = "0x0A5 / DME / IBS..."
                )

                Text(
                    text = when {
                        isLiveSocketCapture -> "LIVE SOCKET CAPTURE (${protocolLogs.size}) • ${filtered.size} frames"
                        isConnected -> "DBC MAP / DEMO • ${filtered.size} IDs"
                        else -> "DEMO CAPTURE • ${filtered.size} IDs"
                    },
                    color = if (isConnected) StatusGreen else StatusAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                filtered.forEach { frame ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${frame.idHex} • ${frame.bus}",
                                color = theme.primaryBright,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${frame.hz} Hz",
                                color = theme.textSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                        val annotatedBytes = buildAnnotatedString {
                            frame.bytes.forEachIndexed { idx, b ->
                                val changed = b != frame.prevBytes.getOrElse(idx) { b }
                                withStyle(
                                    SpanStyle(
                                        color = if (changed) StatusAmber else theme.textPrimary,
                                        fontWeight = if (changed) FontWeight.Bold else FontWeight.Normal,
                                        fontFamily = FontFamily.Monospace
                                    )
                                ) {
                                    append("%02X".format(b))
                                }
                                if (idx < frame.bytes.lastIndex) append(" ")
                            }
                        }
                        Text(text = annotatedBytes, fontSize = 11.sp)
                        val signalLines = frame.decodedSignal.split("\n")
                        if (signalLines.size > 1) {
                            Text(
                                text = signalLines[0],
                                color = theme.textSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = signalLines.drop(1).joinToString(" "),
                                color = StatusGreen,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = frame.decodedSignal,
                                color = StatusGreen,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
