package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.punhanaghayev.bimmerpro.ui.components.MSportAccentStrip
import com.punhanaghayev.bimmerpro.ui.components.BmwDangerButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.BmwEcuAndPidCatalog
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.VirtualDynoResult
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.data.DragMode
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    session: BimmerSessionState,
    isLiveStreamRunning: Boolean,
    isRefreshing: Boolean = false,
    onRefreshLive: () -> Unit = {},
    availableLiveChannels: List<LiveSensorChannel>,
    onToggleLiveStream: () -> Unit,
    onTogglePerformanceRun: () -> Unit,
    onExportCsv: () -> Unit,
    onSetSelectedPids: (List<String>) -> Unit,
    onSetAndroidAutoPids: (List<String>) -> Unit,
    onMoveLiveChannel: (Int, Int) -> Unit,
    onSelectDragMode: (DragMode) -> Unit = {},
    onRunVirtualDynoPull: () -> Unit = {},
    onOpenPerformanceDyno: () -> Unit = {},
    ultrawideSelectedTab: Int? = null,
    onGoToGarage: () -> Unit
) {
    val profile = session.vehicleProfile
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    if (profile == null) {
        DisconnectedPlaceholder(
            title = strings.disconnectedLiveTitle,
            subtitle = strings.disconnectedLiveSub,
            onGoToGarage = onGoToGarage
        )
        return
    }

    var autoStartedLive by remember(profile.vin) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(profile.vin) {
        if (!autoStartedLive && !isLiveStreamRunning) {
            autoStartedLive = true
            onToggleLiveStream()
        }
    }

    var showCustomizeSensorsDialog by remember { mutableStateOf(false) }
    var showAndroidAutoDialog by remember { mutableStateOf(false) }
    var draftSelectedPids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var draftAutoPids by remember { mutableStateOf<List<String>>(emptyList()) }
    var isReorderMode by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(LiveViewMode.LIST) }
    val dialStyle = remember { mutableStateOf("M-Cluster") }
    var chartSelectedIds by remember(session.liveChannels.map { it.id }) {
        mutableStateOf(session.liveChannels.take(3).map { it.id }.toSet())
    }

    if (showAndroidAutoDialog) {
        if (draftAutoPids.isEmpty()) {
            draftAutoPids = session.androidAutoPidIds
        }
        AlertDialog(
            onDismissRequest = { showAndroidAutoDialog = false },
            title = {
                Text(strings.androidAutoSensorsTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = theme.textPrimary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BmwEcuAndPidCatalog.livePidDefinitions.forEach { def ->
                        val selected = def.id in draftAutoPids
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    draftAutoPids = when {
                                        selected && draftAutoPids.size > 1 -> draftAutoPids - def.id
                                        !selected && draftAutoPids.size < 4 -> draftAutoPids + def.id
                                        !selected -> draftAutoPids.drop(1) + def.id
                                        else -> draftAutoPids
                                    }
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { checked ->
                                    draftAutoPids = when {
                                        !checked && draftAutoPids.size > 1 -> draftAutoPids - def.id
                                        checked && draftAutoPids.size < 4 -> draftAutoPids + def.id
                                        checked -> draftAutoPids.drop(1) + def.id
                                        else -> draftAutoPids
                                    }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(def.name, strings.language),
                                    fontSize = 12.sp,
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(def.unit, fontSize = 10.sp, color = theme.textSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftAutoPids.isNotEmpty()) onSetAndroidAutoPids(draftAutoPids)
                        showAndroidAutoDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text(strings.applyBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAndroidAutoDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showCustomizeSensorsDialog) {
        if (draftSelectedPids.isEmpty()) {
            draftSelectedPids = session.liveChannels.map { it.id }.toSet().ifEmpty {
                setOf("rpm", "speed", "boost", "coolant", "oil_temp", "batt")
            }
        }
        val ecuNames = remember { BmwEcuAndPidCatalog.allBmwEcus.associateBy { it.address } }
        val catalogIds = remember(availableLiveChannels) { availableLiveChannels.map { it.id }.toSet() }
        val groupedPids = remember(catalogIds) {
            BmwEcuAndPidCatalog.livePidDefinitions
                .filter { catalogIds.isEmpty() || it.id in catalogIds }
                .groupBy { it.ecuAddress }
        }

        AlertDialog(
            onDismissRequest = { showCustomizeSensorsDialog = false },
            title = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.customizeSensorsTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = theme.textPrimary
                        )
                        IconButton(onClick = { showCustomizeSensorsDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = theme.textSecondary)
                        }
                    }
                    Text(
                        text = "${draftSelectedPids.size} / ${BmwEcuAndPidCatalog.livePidDefinitions.size} selected",
                        fontSize = 11.sp,
                        color = theme.textSecondary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MSportAccentStrip()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                draftSelectedPids = BmwEcuAndPidCatalog.livePidDefinitions.map { it.id }.toSet()
                            },
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(strings.allModulesLabel, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                draftSelectedPids = setOf("rpm", "speed", "boost", "coolant", "oil_temp", "batt")
                            },
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("Default (6)", fontSize = 11.sp)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groupedPids.forEach { (ecuAddr, defs) ->
                            val ecuTitle = ecuNames[ecuAddr]?.let { "${it.shortName} (0x%02X)".format(it.address) }
                                ?: "ECU 0x%02X".format(ecuAddr)
                            Text(ecuTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            defs.forEach { def ->
                                val checked = def.id in draftSelectedPids
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            draftSelectedPids = if (checked && draftSelectedPids.size > 1) {
                                                draftSelectedPids - def.id
                                            } else {
                                                draftSelectedPids + def.id
                                            }
                                        }
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            draftSelectedPids = if (!isChecked && draftSelectedPids.size > 1) {
                                                draftSelectedPids - def.id
                                            } else if (isChecked) {
                                                draftSelectedPids + def.id
                                            } else draftSelectedPids
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(def.name, strings.language),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = theme.textPrimary
                                        )
                                        Text("DID 0x%04X • %s".format(def.did, def.unit), fontSize = 10.sp, color = theme.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentIds = session.liveChannels.map { it.id }
                        val preservedOrder = currentIds.filter { it in draftSelectedPids } +
                            BmwEcuAndPidCatalog.livePidDefinitions.map { it.id }.filter { it in draftSelectedPids && it !in currentIds }
                        if (preservedOrder.isNotEmpty()) {
                            onSetSelectedPids(preservedOrder)
                        }
                        showCustomizeSensorsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text(strings.applyBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCustomizeSensorsDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    val userLevel = com.punhanaghayev.bimmerpro.ui.theme.LocalAppUserLevel.current
    val layoutClass = com.punhanaghayev.bimmerpro.ui.theme.LocalDeviceLayoutClass.current
    var selectedLiveTabInternal by remember(userLevel) { androidx.compose.runtime.mutableIntStateOf(0) }
    val selectedLiveTab = if (layoutClass == com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE && ultrawideSelectedTab != null) {
        ultrawideSelectedTab
    } else {
        selectedLiveTabInternal
    }
    val isCarUltrawide = layoutClass == com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE
    val liveTabs = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> listOf("Canlı PID & Gövde", "Osiloskop & Loglar", "Motor & CAN-Bus")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> listOf("Canlı PID & Gövdə", "Osiloskop & Loqlar", "Mühərrik & CAN-Bus")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> listOf("Live-PIDs & Karosserie", "Oszilloskop & Logs", "Motor & CAN-Bus")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> listOf("Live PID и Кузов", "Осциллограф и Логи", "ДВС и CAN-Bus")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> listOf("Live PIDs & Body", "Scope & Logs", "Engine & CAN")
    }

    if (isCarUltrawide && selectedLiveTab == 0) {
        // Zero-scroll single-screen iDrive Cockpit for F10 8:3 / 24:9 Control Panel
        val cockpitChannels = remember(session.liveChannels) {
            val active = session.liveChannels.filter { it.hasReading }
            val fallback = session.liveChannels
            (active.ifEmpty { fallback }).take(15)
        }
        val cols = when {
            cockpitChannels.size <= 8 -> 4
            cockpitChannels.size <= 12 -> 4
            else -> 5
        }
        val gridRows = cockpitChannels.chunked(cols)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            gridRows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { ch ->
                        val ratio = ((ch.currentValue - ch.minExpected) / (ch.maxExpected - ch.minExpected).coerceAtLeast(0.1))
                            .toFloat().coerceIn(0f, 1f)
                        val valColor = when {
                            ratio >= 0.90f && (ch.id == "coolant" || ch.id == "oil_temp" || ch.id == "boost") -> StatusRed
                            ratio >= 0.78f -> StatusAmber
                            else -> theme.primaryBright
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                            border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(ch.name, strings.language),
                                    color = theme.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (ch.hasReading) "%.1f".format(ch.currentValue) else "--",
                                        color = if (ch.hasReading) valColor else theme.textSecondary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = ch.unit,
                                        color = theme.textSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { if (ch.hasReading) ratio else 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = valColor,
                                    trackColor = theme.surface
                                )
                            }
                        }
                    }
                    repeat((cols - rowItems.size).coerceAtLeast(0)) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!isCarUltrawide && userLevel != com.punhanaghayev.bimmerpro.ui.theme.AppUserLevel.BASIC) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1).forEach { idx ->
                    FilterChip(
                        selected = selectedLiveTab == idx,
                        onClick = { selectedLiveTabInternal = idx },
                        label = {
                            Text(
                                text = liveTabs[idx],
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            FilterChip(
                selected = selectedLiveTab == 2,
                onClick = { selectedLiveTabInternal = 2 },
                label = {
                    Text(
                        text = liveTabs[2],
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        }

        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefreshLive,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        // Telemetry Stream Header + Start & CSV Buttons (only on Live PIDs & Body tab)
        if (selectedLiveTab == 0) item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.liveTelemetryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                    Text(
                        text = "UDS 0x22 • ${session.engineDidProfile.ecuFamilyTag}",
                        color = theme.primaryBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "(${session.engineDidProfile.localizedName(strings.language)})",
                        color = theme.primaryBright,
                        fontSize = 11.sp
                    )
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isLiveStreamRunning) {
                            BmwDangerButton(
                                text = strings.stopBtn,
                                icon = Icons.Default.Stop,
                                modifier = Modifier.weight(1f),
                                onClick = onToggleLiveStream
                            )
                        } else {
                            BmwPrimaryButton(
                                text = strings.startBtn,
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.weight(1f),
                                onClick = onToggleLiveStream
                            )
                        }

                        BmwOutlinedButton(
                            text = strings.exportCsvBtn,
                            icon = Icons.Default.Download,
                            modifier = Modifier.weight(1f),
                            onClick = onExportCsv
                        )
                    }
                }
            }
        }
        }

        // Multi-Channel Live Oscilloscope & Telemetry Cards grouped by Sub-Tab
        if (session.liveChannels.isNotEmpty()) {
            if (selectedLiveTab == 0) {
                item {
                    com.punhanaghayev.bimmerpro.ui.components.LiveThresholdAlertsCard(
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.SmoothRunningBalanceCard(
                        profile = profile,
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.LiveVehicleChassisRadarCard(
                        profile = profile,
                        channels = session.liveChannels,
                        isSimulator = session.selectedAdapter.isSimulator
                    )
                }
            }
            if (selectedLiveTab == 1) {
                item {
                    com.punhanaghayev.bimmerpro.ui.components.BlackBoxRecorderCard(
                        channels = session.liveChannels,
                        isLiveRunning = isLiveStreamRunning
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.BoostLeakAnalyzerCard(
                        profile = profile,
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.MisfireKnockMapCard(
                        profile = profile,
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.MhdLogAnalyzerCard(
                        profile = profile,
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.LiveOscilloscopeCard(
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.DatalogReplayCard(
                        liveChannels = session.liveChannels
                    )
                }
            }
            if (selectedLiveTab == 2) {
                item {
                    com.punhanaghayev.bimmerpro.ui.components.EngineHealthSuiteCard(
                        profile = profile,
                        channels = session.liveChannels
                    )
                }
                item {
                    com.punhanaghayev.bimmerpro.ui.components.LogReplayCard(
                        channels = session.liveChannels
                    )
                }
            }
        }

        // Live Sensors Toolbar (Android Auto & Customize Modules below title with equal width + template Reorder button)
        if (selectedLiveTab == 0) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${strings.tabLive} (${session.liveChannels.size})",
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BmwOutlinedButton(
                        text = strings.androidAutoSensorsBtn,
                        icon = Icons.Default.DirectionsCar,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            draftAutoPids = session.androidAutoPidIds
                            showAndroidAutoDialog = true
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BmwOutlinedButton(
                            text = strings.customizeSensorsBtn,
                            icon = Icons.Default.DashboardCustomize,
                            modifier = Modifier.weight(1.35f),
                            onClick = {
                                draftSelectedPids = session.liveChannels.map { it.id }.toSet()
                                showCustomizeSensorsDialog = true
                            }
                        )
                        if (isReorderMode) {
                            BmwPrimaryButton(
                                text = strings.doneBtn,
                                icon = Icons.Default.Check,
                                modifier = Modifier.weight(0.65f),
                                onClick = { isReorderMode = false }
                            )
                        } else {
                            BmwOutlinedButton(
                                text = strings.editOrderBtn,
                                icon = Icons.Default.SwapVert,
                                modifier = Modifier.weight(0.65f),
                                onClick = { isReorderMode = true }
                            )
                        }
                    }
                }
            }
        }

        if (isReorderMode) {
            item {
                Text(
                    text = strings.reorderHintLabel,
                    color = theme.primaryBright,
                    fontSize = 11.sp
                )
            }
        }

        // View Mode Switcher: List / Chart / Dashboard / Actual vs Expected
        item {
            val actualExpLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Actual / Exp"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Ist / Soll"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Faktiki / Hədəf"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Факт / Цель"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Gerçek / Hedef"
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = viewMode == LiveViewMode.LIST,
                        onClick = { viewMode = LiveViewMode.LIST },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ViewList, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text(strings.liveModeListLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = viewMode == LiveViewMode.CHART,
                        onClick = { viewMode = LiveViewMode.CHART },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text(strings.liveModeChartLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = viewMode == LiveViewMode.DASHBOARD,
                        onClick = { viewMode = LiveViewMode.DASHBOARD },
                        leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text(strings.liveModeDashboardLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = viewMode == LiveViewMode.ACTUAL_VS_EXPECTED,
                        onClick = { viewMode = LiveViewMode.ACTUAL_VS_EXPECTED },
                        leadingIcon = { Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text(actualExpLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        when (viewMode) {
            LiveViewMode.ACTUAL_VS_EXPECTED -> {
                item {
                    ActualVsExpectedCard(channels = session.liveChannels)
                }
            }

            LiveViewMode.CHART -> {
                item {
                    LiveTelemetryChartCard(
                        channels = session.liveChannels,
                        selectedIds = chartSelectedIds,
                        onToggleChannel = { id ->
                            chartSelectedIds = if (id in chartSelectedIds && chartSelectedIds.size > 1) {
                                chartSelectedIds - id
                            } else if (chartSelectedIds.size < 4) {
                                chartSelectedIds + id
                            } else {
                                chartSelectedIds.drop(1).toSet() + id
                            }
                        }
                    )
                }
            }

            LiveViewMode.DASHBOARD -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("M-Cluster", "Alpina", "iDrive 8").forEach { styleName ->
                            FilterChip(
                                selected = dialStyle.value == styleName,
                                onClick = { dialStyle.value = styleName },
                                label = { Text(styleName, fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                val engTagDash = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
                val isSixOrMoreDash = engTagDash.contains("N55") || engTagDash.contains("B58") || engTagDash.contains("N54") ||
                    engTagDash.contains("S55") || engTagDash.contains("S58") || engTagDash.contains("N57") ||
                    engTagDash.contains("B57") || engTagDash.contains("N52") || engTagDash.contains("N53") ||
                    engTagDash.contains("N63") || engTagDash.contains("S63") || engTagDash.contains("N74") ||
                    engTagDash.contains("535") || engTagDash.contains("540") || engTagDash.contains("550") ||
                    engTagDash.contains("335") || engTagDash.contains("340") || engTagDash.contains("M3") || engTagDash.contains("M4")
                val visibleDashChannels = if (isSixOrMoreDash) session.liveChannels else session.liveChannels.filterNot { it.id == "timing_corr_5" || it.id == "timing_corr_6" }
                val dashCols = when (layoutClass) {
                    com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE -> 4
                    com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.TABLET -> 3
                    com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.PHONE -> 2
                }
                val rows = visibleDashChannels.chunked(dashCols)
                itemsIndexed(rows, key = { rowIdx, pair -> "dash-$rowIdx-${pair.first().id}" }) { _, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { ch ->
                            DashboardArcGaugeCard(
                                channel = ch,
                                dialStyle = dialStyle.value,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            LiveViewMode.LIST -> {
                val engTagList = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
                val isSixOrMoreList = engTagList.contains("N55") || engTagList.contains("B58") || engTagList.contains("N54") ||
                    engTagList.contains("S55") || engTagList.contains("S58") || engTagList.contains("N57") ||
                    engTagList.contains("B57") || engTagList.contains("N52") || engTagList.contains("N53") ||
                    engTagList.contains("N63") || engTagList.contains("S63") || engTagList.contains("N74") ||
                    engTagList.contains("535") || engTagList.contains("540") || engTagList.contains("550") ||
                    engTagList.contains("335") || engTagList.contains("340") || engTagList.contains("M3") || engTagList.contains("M4")
                val visibleListChannels = if (isSixOrMoreList) session.liveChannels else session.liveChannels.filterNot { it.id == "timing_corr_5" || it.id == "timing_corr_6" }
                // Sensor Cards List
                itemsIndexed(visibleListChannels, key = { _, ch -> ch.id }) { index, channel ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(channel.localizedName(strings), color = theme.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${channel.id.replace("_", " ").uppercase()} • ${channel.localizedUnit(strings)}", color = theme.textSecondary, fontSize = 10.sp)
                                }
                                if (isReorderMode) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (index > 0) onMoveLiveChannel(index, index - 1) },
                                            enabled = index > 0,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { if (index < session.liveChannels.size - 1) onMoveLiveChannel(index, index + 1) },
                                            enabled = index < session.liveChannels.size - 1,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                } else {
                                    Text(
                                        text = if (channel.hasReading) {
                                            "%.1f %s".format(channel.currentValue, channel.localizedUnit(strings))
                                        } else {
                                            "--"
                                        },
                                        color = if (channel.hasReading) theme.primaryBright else theme.textSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                            val fraction = if (channel.hasReading && channel.maxExpected > channel.minExpected) {
                                ((channel.currentValue - channel.minExpected) / (channel.maxExpected - channel.minExpected)).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp),
                                color = theme.primaryBright,
                                trackColor = theme.outline.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }
        }
        }
    }
    }
}

private enum class LiveViewMode {
    LIST,
    CHART,
    DASHBOARD,
    ACTUAL_VS_EXPECTED
}

@Composable
private fun ActualVsExpectedCard(
    channels: List<LiveSensorChannel>
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val byId = remember(channels) { channels.associateBy { it.id } }

    data class CompareRow(
        val label: String,
        val actual: Double,
        val expected: Double,
        val unit: String,
        val hasReading: Boolean = true,
        val warnDeltaPct: Double = 10.0,
        val critDeltaPct: Double = 20.0
    )

    val boostCh = byId["boost"]
    val boostAct = boostCh?.currentValue ?: 0.0
    val boostExp = byId["turbo_target"]?.takeIf { it.hasReading }?.currentValue ?: (boostAct + 0.02)
    val vanosCh = byId["vanos_in"]
    val vanosAct = vanosCh?.currentValue ?: 0.0
    val vanosExp = byId["vanos_in_target"]?.takeIf { it.hasReading }?.currentValue ?: 14.8
    val hpfpCh = byId["hpfp_actual"]?.takeIf { it.hasReading } ?: byId["rail"]
    val hpfpAct = hpfpCh?.currentValue ?: 0.0
    val hpfpExp = byId["hpfp_target"]?.takeIf { it.hasReading }?.currentValue ?: 185.0
    val coolantCh = byId["coolant"]
    val coolantAct = coolantCh?.currentValue ?: 0.0
    val battCh = byId["batt"]
    val battAct = battCh?.currentValue ?: 0.0
    val ltftCh = byId["ltft"]
    val ltftAct = ltftCh?.currentValue ?: 0.0

    val rows = listOf(
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("Turbo Boost Basıncı", strings.language),
            actual = boostAct,
            expected = boostExp,
            unit = "bar",
            hasReading = boostCh?.hasReading == true,
            warnDeltaPct = 12.0,
            critDeltaPct = 25.0
        ),
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("VANOS Emme Gerçek Açısı", strings.language),
            actual = vanosAct,
            expected = vanosExp,
            unit = "°CA",
            hasReading = vanosCh?.hasReading == true,
            warnDeltaPct = 8.0,
            critDeltaPct = 18.0
        ),
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("HPFP Gerçek Yakıt Basıncı", strings.language),
            actual = hpfpAct,
            expected = hpfpExp,
            unit = "bar",
            hasReading = hpfpCh?.hasReading == true,
            warnDeltaPct = 8.0,
            critDeltaPct = 15.0
        ),
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("Soğutma Suyu Sıcaklığı", strings.language),
            actual = coolantAct,
            expected = 90.0,
            unit = "°C",
            hasReading = coolantCh?.hasReading == true,
            warnDeltaPct = 12.0,
            critDeltaPct = 20.0
        ),
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("Akü / Alternatör Voltajı", strings.language),
            actual = battAct,
            expected = 14.2,
            unit = "V",
            hasReading = battCh?.hasReading == true,
            warnDeltaPct = 6.0,
            critDeltaPct = 12.0
        ),
        CompareRow(
            label = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize("Uzun Yakıt Trimi (LTFT)", strings.language),
            actual = ltftAct,
            expected = 0.0,
            unit = "%",
            hasReading = ltftCh?.hasReading == true,
            warnDeltaPct = 8.0,
            critDeltaPct = 15.0
        )
    )

    val title = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Actual vs Expected (Target Deviation)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Faktiki / Hədəf Müqayisəsi (Sapma %)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Факт / Цель (Отклонение %)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Gerçekleşen / Hedeflenen (Sapma %)"
    }
    val colActual = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Actual"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Faktiki"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Факт"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Gerçek"
    }
    val colExpected = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Expected"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Hədəf"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Цель"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Hedef"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            rows.forEach { row ->
                val denom = kotlin.math.abs(row.expected).coerceAtLeast(1.0)
                val deltaPct = if (!row.hasReading) 0.0 else if (row.expected == 0.0) kotlin.math.abs(row.actual) else (kotlin.math.abs(row.actual - row.expected) / denom) * 100.0
                val deltaColor = when {
                    !row.hasReading -> theme.textSecondary
                    deltaPct >= row.critDeltaPct -> StatusRed
                    deltaPct >= row.warnDeltaPct -> StatusAmber
                    else -> StatusGreen
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardElevated)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(row.label, color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(deltaColor.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (row.hasReading) "Δ %.1f%%".format(deltaPct) else "--",
                                color = deltaColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (row.hasReading) "$colActual: %.2f %s".format(row.actual, row.unit) else "$colActual: -- ${row.unit}",
                            color = if (row.hasReading) theme.primaryBright else theme.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "$colExpected: %.2f %s".format(row.expected, row.unit),
                            color = theme.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                    val ratio = if (!row.hasReading) 0f else if (kotlin.math.abs(row.expected) > 0.01) {
                        (row.actual / row.expected).toFloat().coerceIn(0f, 1.5f) / 1.5f
                    } else 0.5f
                    LinearProgressIndicator(
                        progress = { ratio.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                        color = deltaColor,
                        trackColor = theme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveTelemetryChartCard(
    channels: List<LiveSensorChannel>,
    selectedIds: Set<String>,
    onToggleChannel: (String) -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val palette = listOf(theme.primaryBright, StatusGreen, StatusAmber, StatusRed)
    val plotted = channels.filter { it.id in selectedIds }.take(4)

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = strings.liveChartSelectHint,
                color = theme.textSecondary,
                fontSize = 11.sp
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.cardElevated)
                    .padding(12.dp)
            ) {
                val w = size.width
                val h = size.height
                val gridColor = theme.outline.copy(alpha = 0.35f)
                for (i in 0..4) {
                    val y = h * (i / 4f)
                    drawLine(gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
                }

                plotted.forEachIndexed { idx, channel ->
                    if (!channel.hasReading) return@forEachIndexed
                    val pts = channel.history
                    if (pts.size < 2) return@forEachIndexed
                    val span = (channel.maxExpected - channel.minExpected).takeIf { it > 0.0 } ?: 1.0
                    val lineColor = palette[idx % palette.size]
                    val path = Path()
                    pts.forEachIndexed { pIdx, rawVal ->
                        val x = w * (pIdx.toFloat() / (pts.size - 1).coerceAtLeast(1))
                        val norm = ((rawVal - channel.minExpected) / span).toFloat().coerceIn(0.02f, 0.98f)
                        val y = h * (1f - norm)
                        if (pIdx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = lineColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                }
            }

            // Legend for active plotted channels
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                plotted.forEachIndexed { idx, ch ->
                    val color = palette[idx % palette.size]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(color)
                            )
                            Text(ch.localizedName(strings), color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(
                            text = if (ch.hasReading) "%.1f %s".format(ch.currentValue, ch.unit) else "-- ${ch.unit}",
                            color = if (ch.hasReading) color else theme.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Channel Selector List (stacked vertically one below the other)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                channels.forEach { ch ->
                    val active = ch.id in selectedIds
                    FilterChip(
                        selected = active,
                        onClick = { onToggleChannel(ch.id) },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ch.localizedName(strings), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("%.1f %s".format(ch.currentValue, ch.unit), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardArcGaugeCard(
    channel: LiveSensorChannel,
    dialStyle: String = "M-Cluster",
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val span = (channel.maxExpected - channel.minExpected).takeIf { it > 0.0 } ?: 1.0
    val fraction = if (channel.hasReading) {
        ((channel.currentValue - channel.minExpected) / span).toFloat().coerceIn(0f, 1f)
    } else 0f
    val styleAccent = when (dialStyle) {
        "Alpina" -> Color(0xFF00C853)
        "iDrive 8" -> Color(0xFF00E5FF)
        else -> theme.primaryBright
    }
    val gaugeColor = when {
        !channel.hasReading -> theme.textSecondary
        fraction >= 0.9f -> StatusRed
        fraction >= 0.75f -> StatusAmber
        else -> styleAccent
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(108.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val strokePx = 10.dp.toPx()
                    val arcSize = Size(size.width, size.height)
                    drawArc(
                        color = theme.outline.copy(alpha = 0.35f),
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        size = arcSize
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = 150f,
                        sweepAngle = 240f * fraction,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        size = arcSize
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (channel.hasReading) "%.1f".format(channel.currentValue) else "--",
                        color = if (channel.hasReading) theme.textPrimary else theme.textSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp
                    )
                    Text(
                        text = channel.localizedUnit(strings),
                        color = theme.textSecondary,
                        fontSize = 10.sp
                    )
                }
            }
            Text(
                text = channel.localizedName(strings),
                color = theme.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                maxLines = 1
            )
            Text(
                text = "%.0f – %.0f %s".format(channel.minExpected, channel.maxExpected, channel.unit),
                color = theme.textSecondary,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun LiveSportGauge(
    title: String,
    value: String,
    unit: String,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardElevated)
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = theme.textSecondary, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, color = theme.primaryBright, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(unit, color = theme.textSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 2.dp))
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = theme.primaryBright,
                trackColor = theme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun VirtualDynoCard(
    dyno: VirtualDynoResult?,
    onRunDynoPull: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current

    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.virtualDynoTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = onRunDynoPull,
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(strings.virtualDynoPullBtn, fontSize = 11.sp, color = theme.primaryBright, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            if (dyno != null && dyno.points.size >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${dyno.peakHp} HP @ ${dyno.peakHpRpm} rpm",
                        color = theme.primaryBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${dyno.peakTorqueNm} Nm @ ${dyno.peakTorqueRpm} rpm",
                        color = StatusAmber,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardElevated)
                        .padding(10.dp)
                ) {
                    val pts = dyno.points
                    val maxVal = maxOf(
                        pts.maxOf { it.horsepower },
                        pts.maxOf { it.torqueNm },
                        100.0
                    )
                    val gridColor = theme.outline.copy(alpha = 0.25f)
                    for (i in 1..3) {
                        val y = size.height * i / 4f
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }

                    val hpPath = Path()
                    val nmPath = Path()
                    val denom = (pts.size - 1).coerceAtLeast(1)
                    pts.forEachIndexed { idx, pt ->
                        val x = size.width * idx / denom.toFloat()
                        val hpY = size.height - ((pt.horsepower / maxVal).toFloat().coerceIn(0f, 1f) * size.height)
                        val nmY = size.height - ((pt.torqueNm / maxVal).toFloat().coerceIn(0f, 1f) * size.height)
                        if (idx == 0) {
                            hpPath.moveTo(x, hpY)
                            nmPath.moveTo(x, nmY)
                        } else {
                            hpPath.lineTo(x, hpY)
                            nmPath.lineTo(x, nmY)
                        }
                    }
                    drawPath(hpPath, color = theme.primaryBright, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                    drawPath(nmPath, color = StatusAmber, style = Stroke(width = 3f, cap = StrokeCap.Round))
                }
                Text(
                    text = "${dyno.summary} • ${dyno.vehicleMassKg} kg",
                    color = theme.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
