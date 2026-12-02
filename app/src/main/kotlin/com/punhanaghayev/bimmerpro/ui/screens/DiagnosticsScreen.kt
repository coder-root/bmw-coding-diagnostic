package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import com.punhanaghayev.bimmerpro.ui.components.BmwDangerButton
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwSecondaryButton
import com.punhanaghayev.bimmerpro.ui.components.BmwStatusBadge
import com.punhanaghayev.bimmerpro.ui.components.BadgeStatusType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.BmwDtcDictionary
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcMemoryType
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.TamperStatus
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticsScreen(
    session: BimmerSessionState,
    onRunScan: (Set<Int>?) -> Unit,
    onClearAllDtcs: () -> Unit,
    onClearDtcsByScope: (DtcMemoryType?, Set<Int>?) -> Unit = { _, _ -> onClearAllDtcs() },
    onRunQuickHealthCheck: () -> Unit = {},
    onClearEcuDtcs: (Int, String) -> Unit,
    onSendEcuReset: (Int, String, Int) -> Unit,
    onFetchFreezeFrame: (DtcFault) -> Unit,
    onExportPdf: () -> Unit,
    onJumpToLiveSensors: (List<String>) -> Unit = {},
    onDismissClearSummary: () -> Unit = {},
    onGoToGarage: () -> Unit
) {
    val profile = session.vehicleProfile
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    if (profile == null) {
        DisconnectedPlaceholder(
            title = strings.disconnectedDiagTitle,
            subtitle = strings.disconnectedDiagSub,
            onGoToGarage = onGoToGarage
        )
        return
    }

    var filterMode by remember { mutableStateOf(DtcFilterMode.ALL) }
    var selectedMemoryTab by remember { mutableStateOf<DtcMemoryType?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }
    var pendingClearScope by remember { mutableStateOf<Pair<DtcMemoryType?, Set<Int>?>?>(null) }
    var showOnlyErrorEcus by remember { mutableStateOf(false) }
    var activeTestPlanDtc by remember { mutableStateOf<DtcFault?>(null) }
    var focusedSensorId by remember { mutableStateOf<String?>(null) }
    var selectedDiagTab by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    activeTestPlanDtc?.let { dtcForPlan ->
        com.punhanaghayev.bimmerpro.ui.components.GuidedTestPlanDialog(
            dtc = dtcForPlan,
            liveChannels = session.liveChannels,
            batteryVoltage = profile.batteryVoltage,
            onDismiss = { activeTestPlanDtc = null }
        )
    }

    session.lastDtcClearSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = onDismissClearSummary,
            title = {
                Text(
                    text = when (strings.language) {
                        AppLanguage.TR -> "DTC Silme Sonucu (${summary.scopeLabel})"
                        AppLanguage.AZ -> "DTC Təmizləmə Nəticəsi (${summary.scopeLabel})"
                        AppLanguage.DE -> "Fehler-Löschbericht (${summary.scopeLabel})"
                        AppLanguage.RU -> "Результат очистки DTC (${summary.scopeLabel})"
                        AppLanguage.EN -> "DTC Clear Result (${summary.scopeLabel})"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "✓ Temizlenen: ${summary.clearedErrorCount} Error + ${summary.clearedInfoCount} Info/Shadow"
                            AppLanguage.AZ -> "✓ Təmizlənən: ${summary.clearedErrorCount} Error + ${summary.clearedInfoCount} Info/Shadow"
                            AppLanguage.DE -> "✓ Gelöscht: ${summary.clearedErrorCount} Error + ${summary.clearedInfoCount} Info/Shadow"
                            AppLanguage.RU -> "✓ Очищено: ${summary.clearedErrorCount} Error + ${summary.clearedInfoCount} Info/Shadow"
                            AppLanguage.EN -> "✓ Cleared: ${summary.clearedErrorCount} Error + ${summary.clearedInfoCount} Info/Shadow"
                        },
                        color = StatusGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    if (summary.remainingDtcs.isEmpty()) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Kalan aktif veya permanent arıza yok."
                                AppLanguage.AZ -> "Qalan aktiv və ya permanent xəta yoxdur."
                                AppLanguage.DE -> "Keine verbleibenden aktiven oder permanenten Fehler."
                                AppLanguage.RU -> "Оставшихся активных или постоянных ошибок нет."
                                AppLanguage.EN -> "No remaining active or permanent faults."
                            },
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "⚠ Silinemeyen / Kalan (${summary.remainingDtcs.size}):"
                                AppLanguage.AZ -> "⚠ Silinməyən / Qalan (${summary.remainingDtcs.size}):"
                                AppLanguage.DE -> "⚠ Verbleibend (${summary.remainingDtcs.size}):"
                                AppLanguage.RU -> "⚠ Неудалённые / Остались (${summary.remainingDtcs.size}):"
                                AppLanguage.EN -> "⚠ Remaining / Non-Clearable (${summary.remainingDtcs.size}):"
                            },
                            color = StatusAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        summary.remainingDtcs.take(6).forEach { rem ->
                            Text("• [${rem.code}] ${rem.ecuName} (${rem.memoryType.label})", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissClearSummary) {
                    Text("OK")
                }
            }
        )
    }
    var dtcLookupQuery by remember { mutableStateOf("") }
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var showOfflineHealth by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showRootCause by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showMileageCheck by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showEcuSelector by remember { mutableStateOf(false) }
    val allCatalogEcus = remember { com.punhanaghayev.bimmerpro.core.bmw.BmwEcuAndPidCatalog.allBmwEcus }
    var selectedScanEcuAddresses by remember { mutableStateOf(allCatalogEcus.map { it.address }.toSet()) }
    val showLabel = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Show"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Göstər"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Показать"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Hide"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Gizlət"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Скрыть"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Gizle"
    }
    val lookupResults = remember(dtcLookupQuery, strings.language) { BmwDtcDictionary.search(dtcLookupQuery, strings.language) }

    val filteredDtcs = remember(session.dtcs, filterMode, selectedMemoryTab, dtcLookupQuery) {
        val query = dtcLookupQuery.trim()
        session.dtcs.filter { dtc ->
            val memOk = selectedMemoryTab == null || dtc.memoryType == selectedMemoryTab
            val sevOk = when (filterMode) {
                DtcFilterMode.ALL -> true
                DtcFilterMode.ACTIVE_AND_WARN -> dtc.severity != DtcSeverity.SHADOW
                DtcFilterMode.SHADOW_ONLY -> dtc.severity == DtcSeverity.SHADOW
            }
            val queryOk = query.isEmpty() ||
                dtc.code.contains(query, ignoreCase = true) ||
                dtc.title.contains(query, ignoreCase = true) ||
                dtc.ecuName.contains(query, ignoreCase = true) ||
                dtc.technicalDetail.contains(query, ignoreCase = true)
            memOk && sevOk && queryOk
        }
    }

    if (showClearDialog) {
        val targetScope = pendingClearScope
        val scopeDesc = when (targetScope?.first) {
            DtcMemoryType.INFO_MEMORY -> when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Yalnızca Info Memory (gölge/bilgi) arıza kayıtları temizlenecektir."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yalnız Info Memory (kölgə/məlumat) xəta qeydləri təmizlənəcək."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Es wird nur der Info-Speicher gelöscht."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Будет очищена только Info Memory (теневая память)."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Only Info Memory (shadow/info) entries will be cleared."
            }
            DtcMemoryType.ERROR_MEMORY -> when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Yalnızca Error Memory arıza kodları temizlenecektir."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yalnız Error Memory xəta kodları təmizlənəcək."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Es wird nur der Fehlerspeicher (Error Memory) gelöscht."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Будет очищена только Error Memory."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Only Error Memory fault codes will be cleared."
            }
            else -> strings.clearConfirmBody
        }
        AlertDialog(
            onDismissRequest = {
                showClearDialog = false
                pendingClearScope = null
            },
            title = { Text(strings.clearConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(scopeDesc) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    val scope = pendingClearScope
                    pendingClearScope = null
                    if (scope != null) {
                        onClearDtcsByScope(scope.first, scope.second)
                    } else {
                        onClearDtcsByScope(null, null)
                    }
                }) {
                    Text(strings.clearConfirmAction, color = StatusRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    pendingClearScope = null
                }) { Text(strings.cancelBtn) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val diagTabs = when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> listOf("Tarama & DTC", "2D/3D Harita & Sensör", "Raporlar & Ekspertiz")
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> listOf("Skan & DTC", "2D/3D Xəritə & Sensor", "Hesabat & Ekspertiza")
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> listOf("Scan & DTC", "2D/3D Karte & Sensor", "Berichte & Audit")
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> listOf("Скан и DTC", "2D/3D Карта и Датчики", "Отчёты и Аудит")
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> listOf("Scan & DTC", "Map & Sensors", "Reports & Audit")
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1).forEach { idx ->
                    FilterChip(
                        selected = selectedDiagTab == idx,
                        onClick = { selectedDiagTab = idx },
                        label = {
                            Text(
                                text = diagTabs[idx],
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            FilterChip(
                selected = selectedDiagTab == 2,
                onClick = { selectedDiagTab = 2 },
                label = {
                    Text(
                        text = diagTabs[2],
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = com.punhanaghayev.bimmerpro.ui.theme.adaptiveListPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        if (selectedDiagTab == 0) item {
        // Trouble Code Dictionary Search + Scan All ECUs Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.card)
                    .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(16.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (dtcLookupQuery.isEmpty()) {
                        Text(
                            text = "${strings.dtcDictionaryTitle} • ${strings.dtcDictionaryHint}",
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = dtcLookupQuery,
                        onValueChange = { dtcLookupQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.textPrimary, fontSize = 12.sp),
                        cursorBrush = SolidColor(theme.primaryBright),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (dtcLookupQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = theme.textSecondary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { dtcLookupQuery = "" }
                    )
                }
            }

            if (dtcLookupQuery.isNotBlank() && lookupResults.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lookupResults.take(5).forEach { (code, entry) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$code • ${GlobalTextLocalizer.localize(entry.title, strings.language)}",
                                color = theme.primaryBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = GlobalTextLocalizer.localize(entry.detail, strings.language),
                                color = theme.textSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = GlobalTextLocalizer.localize(entry.guidance, strings.language),
                                color = theme.textPrimary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            } else if (dtcLookupQuery.isNotBlank() && lookupResults.isEmpty()) {
                Text(
                    text = when (strings.language) {
                        AppLanguage.TR -> "Sözlükte tam eşleşme yok — taranan arızalar filtreleniyor (${filteredDtcs.size})"
                        AppLanguage.AZ -> "Lüğətdə tam uyğunluq yoxdur — skan edilmiş xətalar filtrlənir (${filteredDtcs.size})"
                        AppLanguage.RU -> "Нет точного совпадения в словаре — фильтр по сканированным (${filteredDtcs.size})"
                        AppLanguage.DE -> "Kein Wörterbuch-Treffer — gescannte Fehler werden gefiltert (${filteredDtcs.size})"
                        AppLanguage.EN -> "No dictionary match — filtering scanned DTCs (${filteredDtcs.size})"
                    },
                    color = theme.textSecondary,
                    fontSize = 11.sp
                )
            }

            val isAllSelected = selectedScanEcuAddresses.size == allCatalogEcus.size
            val scanBtnText = if (isAllSelected) {
                strings.scanAllEcusBtn
            } else {
                when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Scan Selected ECUs (${selectedScanEcuAddresses.size})"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Seçilmiş ECU-ları Skan Et (${selectedScanEcuAddresses.size})"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Сканировать выбранные ЭБУ (${selectedScanEcuAddresses.size})"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Seçili ECU'ları Tara (${selectedScanEcuAddresses.size})"
                }
            }
            val selectModulesLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Select ECUs to Scan (${selectedScanEcuAddresses.size}/${allCatalogEcus.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Skan ediləcək ECU seçimi (${selectedScanEcuAddresses.size}/${allCatalogEcus.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Выбор ЭБУ для сканирования (${selectedScanEcuAddresses.size}/${allCatalogEcus.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Taranacak ECU Seçimi (${selectedScanEcuAddresses.size}/${allCatalogEcus.size})"
            }
            val selectAllLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Select All"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Hamısını Seç"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Выбрать все"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tümünü Seç"
            }
            val engineOnlyLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Engine Only"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yalnız Mühərrik"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Только двигатель"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Sadece Motor"
            }

            val moduleBtnLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Select Modules (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Modul Seç (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Выбор ЭБУ (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Modül Seç (${selectedScanEcuAddresses.size})"
            }
            val core4Label = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Core 4 (DME+EGS+CAS+DSC)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Əsas 4 (DME+EGS+CAS+DSC)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "База 4 (DME+EGS+CAS+DSC)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Temel 4 (DME+EGS+CAS+DSC)"
            }
            val clearSelectedLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Clear Selected (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Seçilənləri Təmizlə (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Очистить выбранные (${selectedScanEcuAddresses.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Seçili Modülleri Temizle (${selectedScanEcuAddresses.size})"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BmwOutlinedButton(
                    text = scanBtnText,
                    icon = Icons.Default.Refresh,
                    modifier = Modifier.weight(1.25f),
                    onClick = { onRunScan(if (isAllSelected) null else selectedScanEcuAddresses) }
                )
                OutlinedButton(
                    onClick = { showEcuSelector = !showEcuSelector },
                    modifier = Modifier.weight(0.95f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = moduleBtnLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = if (showEcuSelector) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // BimmerLink-style collapsible ECU Checklist (Select All / Core 4 / Engine Only / Individual Modules)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.card)
                    .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEcuSelector = !showEcuSelector },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectModulesLabel,
                        color = theme.primaryBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showEcuSelector) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = theme.primaryBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
                com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showEcuSelector) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedScanEcuAddresses = allCatalogEcus.map { it.address }.toSet() },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(selectAllLabel, fontSize = 10.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { selectedScanEcuAddresses = setOf(com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DME_DDE) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(engineOnlyLabel, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedScanEcuAddresses = setOf(
                                        com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DME_DDE,
                                        com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.EGS,
                                        com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FEM_CAS,
                                        com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DSC
                                    )
                                },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(core4Label, fontSize = 10.sp, maxLines = 1)
                            }
                            if (!isAllSelected && selectedScanEcuAddresses.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        pendingClearScope = selectedMemoryTab to selectedScanEcuAddresses
                                        showClearDialog = true
                                    },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(clearSelectedLabel, fontSize = 10.sp, color = StatusRed, maxLines = 1)
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            allCatalogEcus.forEach { ecuDef ->
                                val isChecked = ecuDef.address in selectedScanEcuAddresses
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedScanEcuAddresses = if (isChecked && selectedScanEcuAddresses.size > 1) {
                                                selectedScanEcuAddresses - ecuDef.address
                                            } else {
                                                selectedScanEcuAddresses + ecuDef.address
                                            }
                                        }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            selectedScanEcuAddresses = if (!checked && selectedScanEcuAddresses.size > 1) {
                                                selectedScanEcuAddresses - ecuDef.address
                                            } else if (checked) {
                                                selectedScanEcuAddresses + ecuDef.address
                                            } else selectedScanEcuAddresses
                                        },
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = ecuDef.shortName,
                                        color = theme.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.width(84.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = GlobalTextLocalizer.localize(ecuDef.fullName, strings.language),
                                        color = theme.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        if (selectedDiagTab == 0) {
            item {
                val quickTitle = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Hızlı Sağlık Kontrolü (Sürüş Sonrası)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Sürətli Sağlamlıq Yoxlaması"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Schnell-Gesundheitscheck"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Быстрая проверка здоровья"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Quick Health Check (Post-Drive)"
                }
                val quickBtnLabel = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "1-Tık Kontrol"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "1-Klik Yoxla"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "1-Klick Check"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "1-Клик"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "1-Tap Check"
                }
                val errCnt = session.dtcs.count { it.memoryType == DtcMemoryType.ERROR_MEMORY }
                val infoCnt = session.dtcs.count { it.memoryType == DtcMemoryType.INFO_MEMORY }
                val battSohText = session.ibsHealth?.let { "${it.stateOfHealthPercent}% SOH" }
                    ?: "%.1fV".format(profile.batteryVoltage)
                val battColor = when {
                    (session.ibsHealth?.stateOfHealthPercent ?: 90) >= 75 -> StatusGreen
                    (session.ibsHealth?.stateOfHealthPercent ?: 90) >= 55 -> StatusAmber
                    else -> StatusRed
                }
                val dtcColor = if (errCnt == 0) StatusGreen else StatusRed
                val cbsNextKm = session.serviceRoutines.firstOrNull()?.description
                com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface(borderColor = theme.outline) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = quickTitle,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onRunQuickHealthCheck,
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(quickBtnLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surface)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("IBS / Battery", color = theme.textSecondary, fontSize = 9.sp, maxLines = 1)
                            Text(battSohText, color = battColor, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surface)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Error / Info", color = theme.textSecondary, fontSize = 9.sp, maxLines = 1)
                            Text("$errCnt Err • $infoCnt Info", color = dtcColor, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surface)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ODO / Service", color = theme.textSecondary, fontSize = 9.sp, maxLines = 1)
                            Text(
                                text = if (profile.odometerKm > 0) "%,d km".format(profile.odometerKm) else (cbsNextKm?.take(12) ?: "OK"),
                                color = theme.primaryBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (session.isScanning || session.scanStatusText.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(GlobalTextLocalizer.localize(session.scanStatusText, strings.language), color = theme.textPrimary, fontSize = 12.sp)
                        LinearProgressIndicator(
                            progress = { session.scanProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = theme.primaryBright
                        )
                    }
                }
            }
        }

        if (!session.hasCompletedScan && !session.isScanning) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = theme.primaryBright,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Teşhis İçin Önce Tarama Yapın"
                                AppLanguage.AZ -> "Diaqnostika Üçün Əvvəl Skan Edin"
                                AppLanguage.DE -> "Für Diagnose zuerst Scan starten"
                                AppLanguage.RU -> "Сначала выполните сканирование ЭБУ"
                                AppLanguage.EN -> "Run ECU Scan First"
                            },
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Arıza kodları, ECU topolojisi, ISTA+ test planları ve ekspertiz araçları yalnızca tarama tamamlandıktan sonra gösterilir."
                                AppLanguage.AZ -> "Xəta kodları, ECU topologiyası, ISTA+ test planları və ekspertiza alətləri yalnız skan bitdikdən sonra göstərilir."
                                AppLanguage.DE -> "Fehlercodes, ECU-Topologie, ISTA+ Prüfpläne und Gutachten-Tools werden erst nach dem Scan angezeigt."
                                AppLanguage.RU -> "Коды ошибок, топология ЭБУ, планы ISTA+ и экспертиза отображаются только после завершения сканирования."
                                AppLanguage.EN -> "Fault codes, ECU topology, ISTA+ test plans, and inspection tools appear only after scanning."
                            },
                            color = theme.textSecondary,
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
            return@LazyColumn
        }

        if (session.isPhysicalSafeMode) {
            item {
                val safeColor = if (session.isPhysicalWriteUnlocked) StatusRed else StatusAmber
                Card(
                    colors = CardDefaults.cardColors(containerColor = safeColor.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, safeColor.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (session.isPhysicalWriteUnlocked) Icons.Default.Warning else Icons.Default.Shield,
                            contentDescription = null,
                            tint = safeColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (session.isPhysicalWriteUnlocked) {
                                strings.safeModeBannerUnlocked
                            } else {
                                strings.safeModeBannerLocked
                            },
                            color = safeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        val healthReport = session.offlineReport
        if (selectedDiagTab == 2 && healthReport != null) {
            item {
                val overallColor = when {
                    healthReport.overallScore >= 85 -> StatusGreen
                    healthReport.overallScore >= 65 -> StatusAmber
                    else -> StatusRed
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, overallColor.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showOfflineHealth = !showOfflineHealth },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.offlineHealthTitle,
                                fontWeight = FontWeight.Bold,
                                color = theme.textPrimary,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (showOfflineHealth) hideLabel else showLabel,
                                    color = theme.primaryBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = if (showOfflineHealth) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = theme.primaryBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showOfflineHealth) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(overallColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${healthReport.overallScore} / 100",
                                            color = overallColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                healthReport.subsystemScores.forEach { sub ->
                                    val subColor = when {
                                        sub.scorePercent >= 85 -> StatusGreen
                                        sub.scorePercent >= 65 -> StatusAmber
                                        else -> StatusRed
                                    }
                                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = sub.localizedName(strings),
                                            color = theme.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${sub.scorePercent}% • ${sub.localizedNote(strings)}",
                                            color = subColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        LinearProgressIndicator(
                                            progress = { (sub.scorePercent / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp),
                                            color = subColor,
                                            trackColor = theme.outline.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                                if (healthReport.recommendationItems.isNotEmpty()) {
                                    healthReport.recommendationItems.forEach { recItem ->
                                        Text("• ${recItem.localized(strings)}", color = theme.textSecondary, fontSize = 11.sp)
                                    }
                                } else {
                                    healthReport.recommendations.forEach { rec ->
                                        Text("• $rec", color = theme.textSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (healthReport.rootCauseCorrelations.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusAmber.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRootCause = !showRootCause },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(18.dp))
                                    Text(strings.rootCauseTitle, color = StatusAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Spacer(Modifier.width(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(theme.card)
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (showRootCause) hideLabel else showLabel,
                                        color = StatusAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = if (showRootCause) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = StatusAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showRootCause) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    healthReport.rootCauseCorrelations.forEach { rc ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(theme.card)
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(rc.localizedTitle(strings), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text(
                                                text = rc.involvedCodes.joinToString(" + "),
                                                color = theme.primaryBright,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(rc.localizedSummary(strings), color = theme.textSecondary, fontSize = 11.sp)
                                            Text("${strings.rootCauseActionPrefix}: ${rc.localizedAction(strings)}", color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val compDiff = session.comparativeDiff
        if (compDiff != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, theme.primaryBright.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.comparativeDiffTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${compDiff.previousTimestamp} → ${compDiff.currentTimestamp}", color = theme.textSecondary, fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${strings.comparativeKmDeltaLabel}: ${if (compDiff.kmDelta >= 0) "+" else ""}${compDiff.kmDelta} km", color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            val healthColor = if (compDiff.healthScoreDelta >= 0) StatusGreen else StatusRed
                            Text("${strings.comparativeHealthDeltaLabel}: ${if (compDiff.healthScoreDelta >= 0) "+" else ""}${compDiff.healthScoreDelta}", color = healthColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (compDiff.newlyAppearedDtcs.isNotEmpty()) {
                            Text("${strings.comparativeNewDtcLabel}: ${compDiff.newlyAppearedDtcs.joinToString(", ")}", color = StatusRed, fontSize = 11.sp)
                        }
                        if (compDiff.resolvedDtcs.isNotEmpty()) {
                            Text("${strings.comparativeResolvedDtcLabel}: ${compDiff.resolvedDtcs.joinToString(", ")}", color = StatusGreen, fontSize = 11.sp)
                        }
                        val beforeAfterBtn = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Export Before vs. After Service PDF"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Vorher-/Nachher-Service-PDF exportieren"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Servis Əvvəl vs. Sonra PDF Export"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "PDF До и После ремонта"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Önce vs. Sonra Servis PDF İndir"
                        }
                        BmwOutlinedButton(
                            text = beforeAfterBtn,
                            icon = Icons.Default.PictureAsPdf,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onExportPdf
                        )
                    }
                }
            }
        }

        if (selectedDiagTab == 2) item {
            val pdfContext = androidx.compose.ui.platform.LocalContext.current
            var pdfStatus by remember { mutableStateOf<String?>(null) }
            var pdfShareUri by remember { mutableStateOf<android.net.Uri?>(null) }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Markalı Ekspertiz PDF & Müşteri Paylaşımı"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Brendli Ekspertiza PDF & Müştəri Paylaşımı"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Marken-Expertise-PDF & Kunden-Freigabe"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Фирменный PDF-отчёт экспертизы"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Branded Expertise PDF & Customer Share"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Ekspertiz PDF Kaydet"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Ekspertiza PDF Saxla"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Expertise-PDF speichern"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Сохранить PDF"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Save Expertise PDF"
                            },
                            icon = Icons.Default.PictureAsPdf,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val res = com.punhanaghayev.bimmerpro.core.report.PdfExpertiseGenerator.generateAndSave(
                                    context = pdfContext,
                                    profile = profile,
                                    ecus = session.ecus,
                                    dtcs = session.dtcs,
                                    language = strings.language
                                )
                                res.onSuccess { out ->
                                    pdfShareUri = out.shareUri
                                    pdfStatus = "✓ ${out.displayPath}"
                                }.onFailure { err ->
                                    pdfStatus = "Error: ${err.message}"
                                }
                            }
                        )
                        if (pdfShareUri != null) {
                            BmwOutlinedButton(
                                text = when (strings.language) {
                                    AppLanguage.TR -> "PDF Paylaş"
                                    AppLanguage.AZ -> "PDF Paylaş"
                                    AppLanguage.DE -> "PDF teilen"
                                    AppLanguage.RU -> "Поделиться PDF"
                                    AppLanguage.EN -> "Share PDF"
                                },
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    pdfShareUri?.let { uri ->
                                        com.punhanaghayev.bimmerpro.core.report.PdfExpertiseGenerator.sharePdf(pdfContext, uri, profile.vin, strings.language)
                                    }
                                }
                            )
                        }
                    }
                    pdfStatus?.let { msg ->
                        Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "DTC Error & Warning Özeti PDF"
                            AppLanguage.AZ -> "DTC Error & Warning Xülasə PDF"
                            AppLanguage.DE -> "DTC Fehler- & Warnungs-PDF"
                            AppLanguage.RU -> "PDF сводка Error и Warning"
                            AppLanguage.EN -> "DTC Error & Warning Summary PDF"
                        },
                        icon = Icons.Default.PictureAsPdf,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val res = com.punhanaghayev.bimmerpro.core.report.PdfExpertiseGenerator.generateDtcSummaryPdf(
                                context = pdfContext,
                                profile = profile,
                                ecus = session.ecus,
                                dtcs = session.dtcs,
                                language = strings.language
                            )
                            res.onSuccess { out ->
                                pdfShareUri = out.shareUri
                                pdfStatus = "✓ ${out.displayPath}"
                            }.onFailure { err ->
                                pdfStatus = "Error: ${err.message}"
                            }
                        }
                    )
                }
            }
        }

        if (selectedDiagTab == 2) item {
            com.punhanaghayev.bimmerpro.ui.components.PrePurchaseWizardCard(
                session = session,
                onRunFullScan = { onRunScan(null) },
                onExportPdf = onExportPdf
            )
        }

        if (selectedDiagTab == 1) item {
            com.punhanaghayev.bimmerpro.ui.components.EcuTopologyMapCard(
                ecus = session.ecus,
                dtcs = session.dtcs,
                chassisCode = profile.chassis.code,
                profile = profile
            )
        }

        if (selectedDiagTab == 1) item {
            com.punhanaghayev.bimmerpro.ui.components.SensorLocatorCard(
                profile = profile,
                liveChannels = session.liveChannels,
                focusedSensorId = focusedSensorId,
                onSelectSensorId = { focusedSensorId = it }
            )
        }

        if (selectedDiagTab == 2) item {
            val mv = profile.mileageVerification
            val isTampered = mv.status == TamperStatus.SUSPICIOUS_MISMATCH
            val badgeColor = if (isTampered) StatusRed else StatusGreen
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMileageCheck = !showMileageCheck },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isTampered) Icons.Default.Warning else Icons.Default.Shield,
                                contentDescription = null,
                                tint = badgeColor
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                val titleParts = strings.mileageCheckTitle.split(" ", limit = 2)
                                if (titleParts.size == 2 && titleParts[0].contains("ECU", ignoreCase = true)) {
                                    Text(titleParts[0], fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 14.sp)
                                    Text(titleParts[1], fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                                } else {
                                    Text(strings.mileageCheckTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 14.sp)
                                }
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
                            Text(
                                text = if (showMileageCheck) hideLabel else showLabel,
                                color = theme.primaryBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                softWrap = false
                            )
                            Icon(
                                imageVector = if (showMileageCheck) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = theme.primaryBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showMileageCheck) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(mv.status.localized(strings), color = badgeColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(mv.localizedSummary(strings), color = theme.textSecondary, fontSize = 12.sp)
                            mv.readings.forEach { reading ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(reading.localizedModuleName(strings), color = theme.textSecondary, fontSize = 12.sp)
                                    Text(
                                        text = "%,d km".format(reading.mileageKm) + (reading.engineHours?.let { " • ${it}h" } ?: ""),
                                        color = theme.textPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedDiagTab == 0) session.ewsKeyStatus?.let { ews ->
            item {
                var showEwsCard by remember { mutableStateOf(false) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showEwsCard = !showEwsCard },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(ews.localizedTitle(strings.language), fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                                Text(ews.localizedSummary(strings.language), color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Icon(
                                imageVector = if (showEwsCard) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = theme.primaryBright
                            )
                        }
                        com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showEwsCard) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ews.slots.filter { it.isProgrammed }.forEach { slot ->
                                    val statusTxt = if (slot.isEnabled) "ACTIVE" else "DISABLED"
                                    val kmTxt = slot.lastUsedKm?.let { "%,d km".format(it) } ?: "--"
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Key Slot #${slot.slotNumber}", color = theme.textSecondary, fontSize = 11.sp)
                                        Text(
                                            text = "$statusTxt • $kmTxt",
                                            color = if (slot.isEnabled) StatusGreen else StatusRed,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedDiagTab == 0) item {
            val errCount = session.dtcs.count { it.memoryType == DtcMemoryType.ERROR_MEMORY }
            val infoCount = session.dtcs.count { it.memoryType == DtcMemoryType.INFO_MEMORY }
            val permCount = session.dtcs.count { it.memoryType == DtcMemoryType.PERMANENT_MEMORY }
            var memoryDropdownExpanded by remember { mutableStateOf(false) }
            val currentMemoryLabel = when (selectedMemoryTab) {
                null -> "${strings.filterAll} (${session.dtcs.size})"
                DtcMemoryType.ERROR_MEMORY -> "${strings.dtcMemoryErrorLabel} ($errCount)"
                DtcMemoryType.INFO_MEMORY -> "${strings.dtcMemoryInfoLabel} ($infoCount)"
                DtcMemoryType.PERMANENT_MEMORY -> "${strings.dtcMemoryPermanentLabel} ($permCount)"
            }
            val clearMemBtnLabel = when (selectedMemoryTab) {
                DtcMemoryType.INFO_MEMORY -> when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Info Temizle"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Info Təmizlə"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Info Löschen"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Очист. Info"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Clear Info"
                }
                DtcMemoryType.ERROR_MEMORY -> when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Error Temizle"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Error Təmizlə"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Fehler Löschen"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Очист. Error"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Clear Error"
                }
                else -> when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tümünü Temizle"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Hamısını Təmizlə"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Alle Löschen"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Очистить все"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Clear All"
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            Box(modifier = Modifier.weight(1.25f)) {
                OutlinedButton(
                    onClick = { memoryDropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(currentMemoryLabel, fontSize = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = memoryDropdownExpanded,
                    onDismissRequest = { memoryDropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("${strings.filterAll} (${session.dtcs.size})", fontSize = 12.sp) },
                        onClick = {
                            selectedMemoryTab = null
                            memoryDropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.dtcMemoryErrorLabel} ($errCount)", fontSize = 12.sp) },
                        onClick = {
                            selectedMemoryTab = DtcMemoryType.ERROR_MEMORY
                            memoryDropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.dtcMemoryInfoLabel} ($infoCount)", fontSize = 12.sp) },
                        onClick = {
                            selectedMemoryTab = DtcMemoryType.INFO_MEMORY
                            memoryDropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.dtcMemoryPermanentLabel} ($permCount)", fontSize = 12.sp) },
                        onClick = {
                            selectedMemoryTab = DtcMemoryType.PERMANENT_MEMORY
                            memoryDropdownExpanded = false
                        }
                    )
                }
            }
            if (selectedMemoryTab != DtcMemoryType.PERMANENT_MEMORY && session.dtcs.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        pendingClearScope = selectedMemoryTab to null
                        showClearDialog = true
                    },
                    modifier = Modifier.weight(0.85f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(clearMemBtnLabel, fontSize = 11.sp, color = StatusRed, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            }
        }

        if (selectedDiagTab == 0) item {
            var filterDropdownExpanded by remember { mutableStateOf(false) }
            val currentFilterLabel = when (filterMode) {
                DtcFilterMode.ALL -> strings.filterAll
                DtcFilterMode.ACTIVE_AND_WARN -> strings.filterWarn
                DtcFilterMode.SHADOW_ONLY -> strings.filterShadow
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    OutlinedButton(
                        onClick = { filterDropdownExpanded = true },
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(currentFilterLabel, fontSize = 12.sp, maxLines = 1)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = filterDropdownExpanded,
                        onDismissRequest = { filterDropdownExpanded = false }
                    ) {
                        DtcFilterMode.entries.forEach { mode ->
                            val label = when (mode) {
                                DtcFilterMode.ALL -> strings.filterAll
                                DtcFilterMode.ACTIVE_AND_WARN -> strings.filterWarn
                                DtcFilterMode.SHADOW_ONLY -> strings.filterShadow
                            }
                            DropdownMenuItem(
                                text = { Text(label, fontSize = 12.sp) },
                                onClick = {
                                    filterMode = mode
                                    filterDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "${filteredDtcs.size} ${strings.statusFault}",
                    color = theme.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (selectedDiagTab == 0) {
            if (filteredDtcs.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                        border = BorderStroke(1.dp, StatusGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = strings.noDtcInFilter,
                            modifier = Modifier.padding(18.dp),
                            color = StatusGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                items(filteredDtcs, key = { it.id }) { dtc ->
                    ExpandableDtcCard(
                        profile = profile,
                        dtc = dtc,
                        onExpand = { onFetchFreezeFrame(dtc) },
                        onJumpToLive = { pids -> onJumpToLiveSensors(pids) },
                        onStartTestPlan = { activeTestPlanDtc = dtc },
                        onShowSensorOnMap = { sensorId ->
                            focusedSensorId = sensorId
                            selectedDiagTab = 1
                        }
                    )
                }
            }

            val errorEcusCount = session.ecus.count { ecu ->
                session.dtcs.any { it.ecuAddress == ecu.address } || ecu.activeDtcCount > 0 || ecu.shadowDtcCount > 0
            }
            val displayedEcus = if (!showOnlyErrorEcus) {
                session.ecus
            } else {
                session.ecus.filter { ecu ->
                    session.dtcs.any { it.ecuAddress == ecu.address } || ecu.activeDtcCount > 0 || ecu.shadowDtcCount > 0
                }
            }
            val withErrorLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Sadece Hatalılar ($errorEcusCount)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yalnız Xətalılar ($errorEcusCount)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Mit Fehlern ($errorEcusCount)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "С ошибками ($errorEcusCount)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "With Errors ($errorEcusCount)"
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.scannedEcusTitle} (${displayedEcus.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = theme.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !showOnlyErrorEcus,
                            onClick = { showOnlyErrorEcus = false },
                            label = { Text(strings.filterAll, fontSize = 10.sp) }
                        )
                        FilterChip(
                            selected = showOnlyErrorEcus,
                            onClick = { showOnlyErrorEcus = true },
                            label = { Text(withErrorLabel, fontSize = 10.sp) }
                        )
                    }
                }
            }

            items(displayedEcus, key = { it.address }) { ecu ->
                val ecuDtcs = remember(session.dtcs, ecu.address) {
                    session.dtcs.filter { it.ecuAddress == ecu.address }
                }
                ExpandableEcuCard(
                    profile = profile,
                    ecu = ecu,
                    ecuDtcs = ecuDtcs,
                    onClearDtc = { onClearEcuDtcs(ecu.address, ecu.shortName) },
                    onResetEcu = { onSendEcuReset(ecu.address, ecu.shortName, 0x01) }
                )
            }
        }

        // Action Buttons scoped to their natural tabs (Clear All on Scan & DTC, Inspection PDF on Reports & Audit)
        if (selectedDiagTab == 0 && session.dtcs.isNotEmpty()) {
            item {
                BmwDangerButton(
                    text = strings.clearAllDtcBtn,
                    icon = Icons.Default.DeleteSweep,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    onClick = { showClearDialog = true }
                )
            }
        }
        if (selectedDiagTab == 2) {
            item {
                BmwSecondaryButton(
                    text = strings.expertisePdfBtn,
                    icon = Icons.Default.PictureAsPdf,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    onClick = onExportPdf
                )
            }
        }
        }
    }
}

@Composable
private fun ExpandableEcuCard(
    profile: VehicleProfile,
    ecu: EcuModule,
    ecuDtcs: List<DtcFault> = emptyList(),
    onClearDtc: () -> Unit,
    onResetEcu: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var isResetting by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    val ecuScope = androidx.compose.runtime.rememberCoroutineScope()
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val total = ecu.activeDtcCount + ecu.shadowDtcCount

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${ecu.shortName} (${ecu.addressHex}) • ${GlobalTextLocalizer.localize(ecu.fullName, strings.language)}",
                        color = theme.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${ecu.softwareVersion}" +
                            (ecu.variantName?.let { " • $it" } ?: "") +
                            " | ${GlobalTextLocalizer.localize(ecu.codingCapability.label, strings.language)}",
                        color = theme.textSecondary,
                        fontSize = 11.sp
                    )
                }
                val isOffline = total == 0 && (ecu.softwareVersion.contains("error", ignoreCase = true) || ecu.hardwareVersion.contains("error", ignoreCase = true))
                if (isOffline) {
                    BmwStatusBadge(statusType = BadgeStatusType.ERROR, text = "link error —")
                } else if (total > 0) {
                    BmwStatusBadge(statusType = BadgeStatusType.WARNING, count = total)
                } else {
                    BmwStatusBadge(statusType = BadgeStatusType.OK, count = 0)
                }
            }

            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "HW: ${ecu.hardwareVersion}" +
                                (ecu.reportedMileageKm?.let { " • %,d km".format(it) } ?: ""),
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "SW: ${ecu.softwareVersion}",
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "CAFD: ${ecu.cafdId ?: "-"}",
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (!ecu.svkSummary.isNullOrBlank()) {
                        Text(
                            text = "SVK: ${ecu.svkSummary}",
                            color = theme.primaryBright,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (ecuDtcs.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ecuDtcs.forEach { d ->
                                val dColor = when (d.severity) {
                                    DtcSeverity.CRITICAL -> StatusRed
                                    DtcSeverity.WARNING -> StatusAmber
                                    DtcSeverity.INFO -> theme.primaryBright
                                    DtcSeverity.SHADOW -> theme.textSecondary
                                }
                                val ecuDtcCtx = androidx.compose.ui.platform.LocalContext.current
                                val showAiButtons = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.isAiEnabled(ecuDtcCtx)
                                var inlineAiLoading by remember(d.id) { mutableStateOf(false) }
                                var inlineAiAnswer by remember(d.id) { mutableStateOf<String?>(null) }
                                var inlineAiError by remember(d.id) { mutableStateOf<String?>(null) }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = d.code,
                                            color = dColor,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            modifier = Modifier.width(56.dp)
                                        )
                                        Text(
                                            text = GlobalTextLocalizer.localize(d.localizedTitle(strings), strings.language),
                                            color = theme.textPrimary,
                                            fontSize = 11.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val q = android.net.Uri.encode("BMW ${profile.chassis.code} ${profile.engineCode} ${d.code} ${d.title}")
                                                val intent = android.content.Intent(
                                                    android.content.Intent.ACTION_VIEW,
                                                    android.net.Uri.parse("https://www.google.com/search?q=$q")
                                                )
                                                runCatching { ecuDtcCtx.startActivity(intent) }
                                            },
                                            modifier = Modifier.weight(1f).height(28.dp),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text("Google", fontSize = 10.sp, maxLines = 1)
                                        }
                                        if (showAiButtons) {
                                            OutlinedButton(
                                                onClick = {
                                                    inlineAiLoading = true
                                                    inlineAiError = null
                                                    ecuScope.launch {
                                                        val res = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.analyzeDtc(
                                                            context = ecuDtcCtx,
                                                            profile = profile,
                                                            dtc = d,
                                                            language = strings.language
                                                        )
                                                        inlineAiLoading = false
                                                        res.fold(
                                                            onSuccess = { inlineAiAnswer = it },
                                                            onFailure = { inlineAiError = it.message ?: "AI error" }
                                                        )
                                                    }
                                                },
                                                enabled = !inlineAiLoading,
                                                modifier = Modifier.weight(1f).height(28.dp),
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Text(if (inlineAiLoading) "..." else "AI (Gemini)", fontSize = 10.sp, maxLines = 1)
                                            }
                                        }
                                    }
                                    inlineAiError?.let { err ->
                                        Text(err, color = StatusAmber, fontSize = 10.sp)
                                    }
                                    inlineAiAnswer?.let { ans ->
                                        Text(
                                            text = ans,
                                            color = theme.textPrimary,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(theme.surface)
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onClearDtc,
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = StatusRed, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.clearEcuDtcBtn, fontSize = 11.sp, color = StatusRed, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!isResetting) {
                                    isResetting = true
                                    onResetEcu()
                                    ecuScope.launch {
                                        kotlinx.coroutines.delay(900)
                                        isResetting = false
                                        resetDone = true
                                    }
                                }
                            },
                            enabled = !isResetting,
                            border = BorderStroke(
                                1.dp,
                                if (isResetting) theme.primaryBright
                                else if (resetDone) StatusGreen
                                else theme.outline
                            ),
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            if (isResetting) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 2.dp,
                                    color = theme.primaryBright
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("...", fontSize = 11.sp, color = theme.primaryBright, maxLines = 1)
                            } else if (resetDone) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${strings.ecuResetBtn} ✓", fontSize = 11.sp, color = StatusGreen, maxLines = 1, softWrap = false)
                            } else {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.ecuResetBtn, fontSize = 11.sp, color = theme.primaryBright, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun mapDtcToLivePids(dtc: DtcFault): List<String> {
    val text = "${dtc.code} ${dtc.title} ${dtc.technicalDetail}".uppercase()
    return when {
        text.contains("BOOST") || text.contains("TURBO") || text.contains("120308") || text.contains("ŞARJ BASIN") ->
            listOf("boost", "turbo_target", "rpm", "load", "throttle", "iat")
        text.contains("DPF") || text.contains("PARTİKÜL") || text.contains("245700") || text.contains("SOOT") ->
            listOf("dpf_diff", "dpf_soot", "dpf_regen_km", "coolant", "rpm")
        text.contains("FUEL") || text.contains("RAIL") || text.contains("HPFP") || text.contains("YAKIT") ->
            listOf("hpfp_actual", "hpfp_target", "rail", "ltft", "stft", "rpm")
        text.contains("MISFIRE") || text.contains("ATEŞLEME") || text.contains("VANOS") || text.contains("VALVETRONIC") ->
            listOf("misfire_total", "vanos_in", "vanos_in_target", "timing_corr", "rpm", "lambda_afr")
        text.contains("AKÜ") || text.contains("BATTERY") || text.contains("8040B9") || text.contains("IBS") ->
            listOf("batt", "alt_load", "rpm")
        dtc.ecuAddress == com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.EGS ->
            listOf("trans_temp", "rpm", "speed", "load")
        else -> listOf("rpm", "boost", "coolant", "batt", "load")
    }
}

@Composable
private fun ExpandableDtcCard(
    profile: VehicleProfile,
    dtc: DtcFault,
    onExpand: () -> Unit,
    onJumpToLive: (List<String>) -> Unit = {},
    onStartTestPlan: () -> Unit = {},
    onShowSensorOnMap: (String) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val severityColor = when (dtc.severity) {
        DtcSeverity.CRITICAL -> StatusRed
        DtcSeverity.WARNING -> StatusAmber
        DtcSeverity.INFO -> theme.primaryBright
        DtcSeverity.SHADOW -> theme.textSecondary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val next = !expanded
                expanded = next
                if (next) onExpand()
            },
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityColor.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(dtc.code, color = severityColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    val memLabel = when (dtc.memoryType) {
                        DtcMemoryType.ERROR_MEMORY -> strings.dtcMemoryErrorLabel
                        DtcMemoryType.INFO_MEMORY -> strings.dtcMemoryInfoLabel
                        DtcMemoryType.PERMANENT_MEMORY -> strings.dtcMemoryPermanentLabel
                    }
                    val isClearable = dtc.memoryType != DtcMemoryType.PERMANENT_MEMORY
                    val clearBadgeText = if (isClearable) {
                        when (strings.language) {
                            AppLanguage.TR -> "Silinebilir"
                            AppLanguage.AZ -> "Silinə bilər"
                            AppLanguage.DE -> "Löschbar"
                            AppLanguage.RU -> "Удаляемая"
                            AppLanguage.EN -> "Clearable"
                        }
                    } else {
                        when (strings.language) {
                            AppLanguage.TR -> "Silinemez – Kendi Düzelmeli"
                            AppLanguage.AZ -> "Silinməz – Özü Düzəlməli"
                            AppLanguage.DE -> "Nicht löschbar – Selbstheilung"
                            AppLanguage.RU -> "Неудаляемая (Permanent)"
                            AppLanguage.EN -> "Non-Clearable – Self-Heal"
                        }
                    }
                    val clearBadgeColor = if (isClearable) StatusGreen else StatusAmber
                    Column {
                        Text("${dtc.ecuName} • ${dtc.status.localized(strings)} • $memLabel", color = theme.textSecondary, fontSize = 10.sp)
                        Text(clearBadgeText, color = clearBadgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = theme.textSecondary
                )
            }
            Text(
                GlobalTextLocalizer.localize(dtc.localizedTitle(strings), strings.language),
                color = theme.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )

            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        GlobalTextLocalizer.localize(dtc.technicalDetail, strings.language),
                        color = theme.textSecondary,
                        fontSize = 12.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Freeze-Frame: %,d km | %.1f V | %d°C | %d rpm (${strings.freezeFrameOccurrences.format(dtc.freezeFrame.occurrenceCount)})".format(
                                dtc.freezeFrame.mileageKm,
                                dtc.freezeFrame.batteryVoltage,
                                dtc.freezeFrame.coolantTempC,
                                dtc.freezeFrame.engineRpm
                            ),
                            color = theme.textPrimary,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.primary.copy(alpha = 0.16f))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(strings.istaControlPlan, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(GlobalTextLocalizer.localize(dtc.istaGuidance, strings.language), color = theme.textPrimary, fontSize = 12.sp)
                        }
                    }

                    val liveJumpLabel = when (strings.language) {
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Inspect Related Live Sensors →"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Əlaqəli Canlı Sensorları Aç →"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Открыть связанные датчики Live →"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "İlgili Canlı Sensörleri Aç →"
                    }
                    val testPlanLabel = when (strings.language) {
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Start ISTA+ Guided Test Plan"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ISTA+ Test Planını Başlat"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Запустить план проверки ISTA+"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "ISTA+ Arıza Test Planını Başlat"
                    }
                    com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton(
                        text = testPlanLabel,
                        onClick = onStartTestPlan,
                        modifier = Modifier.fillMaxWidth()
                    )
                    com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                        text = liveJumpLabel,
                        onClick = { onJumpToLive(mapDtcToLivePids(dtc)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val matchedSensor = remember(dtc.id, profile.engineCode) {
                        com.punhanaghayev.bimmerpro.core.bmw.BmwSensorCatalog.matchSensorForDtc(dtc, profile)
                    }
                    if (matchedSensor != null) {
                        com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Sensörü Haritada Göster (${matchedSensor.oemPartNumber})"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Sensoru Xəritədə Göstər (${matchedSensor.oemPartNumber})"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Sensor auf Karte zeigen (${matchedSensor.oemPartNumber})"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Показать датчик на карте (${matchedSensor.oemPartNumber})"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Show Sensor on Map (${matchedSensor.oemPartNumber})"
                            },
                            onClick = { onShowSensorOnMap(matchedSensor.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val dtcContext = androidx.compose.ui.platform.LocalContext.current
                    val showAiButtons = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.isAiEnabled(dtcContext)
                    val aiScope = androidx.compose.runtime.rememberCoroutineScope()
                    var aiLoading by remember(dtc.id) { mutableStateOf(false) }
                    var aiResponse by remember(dtc.id) { mutableStateOf<String?>(null) }
                    var aiError by remember(dtc.id) { mutableStateOf<String?>(null) }

                    val googleBtnLabel = when (strings.language) {
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Google'da Ara"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Google-da Axtar"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Bei Google suchen"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Найти в Google"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Search Google"
                    }
                    val aiBtnLabel = when (strings.language) {
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> if (aiLoading) "AI Analiz Ediyor..." else "AI ile Analiz Et"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> if (aiLoading) "AI Analiz Edir..." else "AI ilə Analiz Et"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> if (aiLoading) "KI analysiert..." else "KI-Analyse (Gemini)"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> if (aiLoading) "ИИ анализирует..." else "Анализ ИИ (Gemini)"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> if (aiLoading) "Analyzing..." else "Ask AI (Gemini)"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                            text = googleBtnLabel,
                            onClick = {
                                val q = android.net.Uri.encode("BMW ${profile.chassis.code} ${profile.engineCode} ${dtc.code} ${dtc.title}")
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://www.google.com/search?q=$q")
                                )
                                runCatching { dtcContext.startActivity(intent) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (showAiButtons) {
                            com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                                text = aiBtnLabel,
                                enabled = !aiLoading,
                                onClick = {
                                    aiLoading = true
                                    aiError = null
                                    aiScope.launch {
                                        val res = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.analyzeDtc(
                                            context = dtcContext,
                                            profile = profile,
                                            dtc = dtc,
                                            language = strings.language
                                        )
                                        aiLoading = false
                                        res.fold(
                                            onSuccess = { aiResponse = it },
                                            onFailure = { aiError = it.message ?: "AI error" }
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    aiError?.let { err ->
                        Text(err, color = StatusAmber, fontSize = 11.sp)
                    }
                    aiResponse?.let { ans ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Gemini AI:", color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(ans, color = theme.textPrimary, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DisconnectedPlaceholder(
    title: String,
    subtitle: String,
    onGoToGarage: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
            border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                Text(subtitle, color = theme.textSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Button(onClick = onGoToGarage, colors = ButtonDefaults.buttonColors(containerColor = theme.primary)) {
                    Text(strings.goToGarageBtn, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

private enum class DtcFilterMode(val label: String) {
    ALL("Tümü"),
    ACTIVE_AND_WARN("Kritik / Uyarı"),
    SHADOW_ONLY("Gölge")
}
