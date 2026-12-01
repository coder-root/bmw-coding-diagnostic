package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.ProtocolLogEntry
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@Composable
fun PacketInspectorScreen(
    protocolLogs: List<ProtocolLogEntry>,
    isConnected: Boolean = false,
    onSendManualUds: (ecuAddress: Int, hexPayload: String, onResult: (String) -> Unit) -> Unit = { _, _, _ -> },
    onExportSupportBundle: () -> Unit = {},
    onExportTrace: () -> Unit,
    onImportAndReplayTrace: () -> Unit,
    onClearLogs: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var targetEcuAddr by remember { mutableIntStateOf(0x12) }
    var hexCommand by remember { mutableStateOf("22 F1 90") }
    var lastManualResponse by remember { mutableStateOf<String?>(null) }
    var logFilter by remember { mutableStateOf("ALL") }
    var copiedNotice by remember { mutableStateOf(false) }
    val ecuTargets = remember {
        listOf(
            0x10 to "ZGW/BDC (0x10)",
            0x12 to "DME/DDE (0x12)",
            0x18 to "EGS ZF8 (0x18)",
            0x40 to "FEM/CAS (0x40)",
            0x60 to "KOMBI (0x60)",
            0x63 to "HU_NBT (0x63)"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                }
                Column(modifier = Modifier.weight(1f)) {
                    val headerMain = strings.packetInspectorTitle.substringBefore(" / ").trim()
                    val headerSub = strings.packetInspectorTitle.substringAfter(" / ", "").trim()
                    Text(
                        text = headerMain,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                    if (headerSub.isNotEmpty()) {
                        Text(
                            text = headerSub,
                            color = theme.primaryBright,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                    Text(strings.packetInspectorSub, color = theme.textSecondary, fontSize = 11.sp)
                }
            }
        }

        item {
            com.punhanaghayev.bimmerpro.ui.components.CanBusSnifferCard(
                isConnected = isConnected,
                protocolLogs = protocolLogs
            )
        }

        // Pro Terminal: Interactive Manual UDS / CAN Command Sender
        item {
            val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
            var showTerminal by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
            var showMacros by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
            val terminalTitle = when (strings.language) {
                AppLanguage.EN -> "Pro Terminal — Manual UDS Command"
                AppLanguage.DE -> "Pro Terminal — Manueller UDS-Befehl"
                AppLanguage.AZ -> "Pro Terminal — Manual UDS Əmri"
                AppLanguage.RU -> "Pro Терминал — Ручная команда UDS"
                AppLanguage.TR -> "Pro Terminal — Manuel UDS Komutu"
            }
            val sendBtnLabel = when (strings.language) {
                AppLanguage.EN -> "Send Hex"
                AppLanguage.DE -> "Hex senden"
                AppLanguage.AZ -> "Hex Göndər"
                AppLanguage.RU -> "Отправить Hex"
                AppLanguage.TR -> "Hex Gönder"
            }
            com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTerminal = !showTerminal },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(terminalTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(
                        text = if (showTerminal) strings.hideBtn else strings.showBtn,
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (showTerminal) {
                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                        label = "Target ECU",
                        selectedLabel = ecuTargets.firstOrNull { it.first == targetEcuAddr }?.second ?: "0x%02X".format(targetEcuAddr),
                        items = ecuTargets,
                        itemLabel = { it.second },
                        onSelect = { targetEcuAddr = it.first }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("22 F1 90" to "VIN", "19 02 FF" to "DTC", "3E 00" to "Ping", "22 F1 01" to "I-Lvl").forEach { (cmd, tag) ->
                            OutlinedButton(
                                onClick = { hexCommand = cmd },
                                modifier = Modifier.weight(1f).height(30.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(tag, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(
                        value = hexCommand,
                        onValueChange = { hexCommand = it.uppercase() },
                        placeholder = "22 F1 90 / 19 02 FF / 3E 00"
                    )
                    com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton(
                        text = sendBtnLabel,
                        enabled = isConnected && hexCommand.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onSendManualUds(targetEcuAddr, hexCommand) { resp ->
                                lastManualResponse = resp
                            }
                        }
                    )
                    lastManualResponse?.let { resp ->
                        val respColor = when {
                            resp.startsWith("OK") -> StatusGreen
                            resp.startsWith("NRC") -> Color(0xFFF59E0B)
                            else -> StatusRed
                        }
                        Text(
                            text = resp,
                            color = respColor,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0A0F18))
                                .padding(8.dp)
                        )
                    }
                }

                // Multi-Step UDS Diagnostic Macro Scripts
                val macroTitle = when (strings.language) {
                    AppLanguage.EN -> "UDS Macro Scripts (1-Tap Sequence)"
                    AppLanguage.DE -> "UDS-Makroskripte (1-Klick-Sequenz)"
                    AppLanguage.AZ -> "UDS Makro Skriptləri (1-Klik Ardıcıllıq)"
                    AppLanguage.RU -> "Макросы UDS (Последовательность 1-Клик)"
                    AppLanguage.TR -> "UDS Makro Scriptleri (Tek Tuş Test Dizisi)"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMacros = !showMacros },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(macroTitle, color = theme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(
                        text = if (showMacros) strings.hideBtn else strings.showBtn,
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (showMacros) {
                    val macros = listOf(
                        "ECU ID" to listOf("10 03", "22 F1 90", "22 F1 01", "22 F1 95"),
                        "DTC Audit" to listOf("10 03", "19 02 09", "19 02 FF", "3E 00"),
                        "Ping Burst" to listOf("3E 00", "22 F1 86", "22 F1 90")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        macros.forEach { (macroName, seq) ->
                            OutlinedButton(
                                onClick = {
                                    val outputs = mutableListOf<String>()
                                    seq.forEach { cmd ->
                                        onSendManualUds(targetEcuAddr, cmd) { r ->
                                            outputs.add("$cmd -> $r")
                                            lastManualResponse = outputs.joinToString("\n")
                                        }
                                    }
                                },
                                enabled = isConnected,
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(macroName, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onImportAndReplayTrace,
                    modifier = Modifier.weight(1f).height(40.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(strings.traceLoadReplayBtn, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportSupportBundle,
                    modifier = Modifier.weight(1f).height(40.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(strings.supportBundleBtn, color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

        if (protocolLogs.isNotEmpty()) {
            item {
                val copyLabel = when (strings.language) {
                    AppLanguage.EN, AppLanguage.DE -> if (copiedNotice) "Copied!" else "Copy Raw Hex Log"
                    AppLanguage.AZ -> if (copiedNotice) "Kopyalandı!" else "Ham Hex Logu Kopyala"
                    AppLanguage.RU -> if (copiedNotice) "Скопировано!" else "Копировать Hex лог"
                    AppLanguage.TR -> if (copiedNotice) "Kopyalandı!" else "Ham Hex Logu Kopyala"
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportTrace,
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(strings.traceExportBtn, color = StatusGreen, fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                val raw = protocolLogs.joinToString("\n") {
                                    "[${it.timestamp}] [${it.direction}] 0x%02X | ${it.rawHex} | ${it.summary}".format(it.ecuAddress)
                                }
                                val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                cm.setPrimaryClip(android.content.ClipData.newPlainText("BMW Hex Log", raw))
                                copiedNotice = true
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(copyLabel, color = theme.primaryBright, fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = onClearLogs,
                            modifier = Modifier.height(38.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(strings.clearBtn, color = StatusRed, fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                    }

                    // Live Direction Filter (ALL / TX / RX / ERR)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL" to "All (${protocolLogs.size})", "TX" to "TX", "RX" to "RX", "ERR" to "ERR").forEach { (key, lbl) ->
                            val active = logFilter == key
                            OutlinedButton(
                                onClick = { logFilter = key },
                                modifier = Modifier.weight(1f).height(30.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) theme.primaryBright else theme.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        val filteredLogs = when (logFilter) {
            "TX" -> protocolLogs.filter { it.direction.equals("TX", ignoreCase = true) }
            "RX" -> protocolLogs.filter { it.direction.equals("RX", ignoreCase = true) }
            "ERR" -> protocolLogs.filter { it.isError }
            else -> protocolLogs
        }

        if (filteredLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = strings.noPacketLogsHint,
                        color = theme.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredLogs) { entry ->
                val dirColor = when {
                    entry.isError -> StatusRed
                    entry.direction == "TX" -> theme.primaryBright
                    else -> StatusGreen
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.card)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "[${entry.direction}] 0x%02X".format(entry.ecuAddress),
                            color = dirColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(entry.timestamp, color = theme.textSecondary, fontSize = 10.sp)
                    }
                    Text(entry.summary, color = theme.textPrimary, fontSize = 12.sp)
                    if (entry.rawHex.isNotBlank()) {
                        Text(
                            text = entry.rawHex,
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
