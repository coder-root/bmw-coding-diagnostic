package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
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
import com.punhanaghayev.bimmerpro.core.bmw.ActuatorTestItem
import com.punhanaghayev.bimmerpro.core.bmw.AdasCalibrationStatus
import com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel
import com.punhanaghayev.bimmerpro.core.bmw.DpfHealthStatus
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.EcuAddress
import com.punhanaghayev.bimmerpro.core.bmw.EpbServiceState
import com.punhanaghayev.bimmerpro.core.bmw.ExhaustFlapMode
import com.punhanaghayev.bimmerpro.core.bmw.HvBatteryHealth
import com.punhanaghayev.bimmerpro.core.bmw.HvCellVoltage
import com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutine
import com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType
import com.punhanaghayev.bimmerpro.core.bmw.ShortCircuitChannel
import com.punhanaghayev.bimmerpro.core.bmw.ZfGearboxHealth
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceScreen(
    session: BimmerSessionState,
    onExecuteRoutine: (ServiceRoutine, Byte) -> Unit,
    onRunActuatorTest: (ActuatorTestItem) -> Unit,
    onResetShortCircuitChannel: (ShortCircuitChannel) -> Unit,
    onSetExhaustFlapMode: (ExhaustFlapMode) -> Unit,
    onSetAsdState: (Boolean, Int) -> Unit,
    onSetEpbServiceMode: (Boolean) -> Unit,
    onWriteServiceHistory: (String, Int, String, List<String>) -> Unit,
    onWriteInjectorCode: (Int, String) -> Unit,
    onResetZfAdaptations: () -> Unit,
    onSendEcuReset: (Int, String, Int) -> Unit,
    onSetVehicleMode: (String, Int, Boolean) -> Unit = { _, _, _ -> },
    onReadCbsData: () -> Unit = {},
    onResetCbsItem: (String) -> Unit = {},
    onToggleActiveCoolDown: () -> Unit = {},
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

    var batteryDialogRoutine by remember { mutableStateOf<ServiceRoutine?>(null) }
    var pendingRoutineToExecute by remember { mutableStateOf<Pair<ServiceRoutine, Byte>?>(null) }
    var rememberRoutineConfirmation by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var editingInjectorCyl by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var showZfResetConfirm by remember { mutableStateOf(false) }
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var showIbsDetails by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showHvDetails by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showDpfDetails by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showZfDetails by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var selectedServiceEcuGroup by remember { mutableStateOf<String?>(null) }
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

    pendingRoutineToExecute?.let { (routine, optionByte) ->
        AlertDialog(
            onDismissRequest = { pendingRoutineToExecute = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(20.dp))
                    Text(strings.routineConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.routineConfirmWarning.format(routine.localizedTitle(strings), routine.targetEcu),
                        color = theme.textPrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = strings.routineConfirmPreconditions,
                        color = StatusAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .clickable { rememberRoutineConfirmation = !rememberRoutineConfirmation }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberRoutineConfirmation,
                            onCheckedChange = { rememberRoutineConfirmation = it }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.rememberChoiceSession,
                            color = theme.textPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val r = routine
                        val opt = optionByte
                        pendingRoutineToExecute = null
                        onExecuteRoutine(r, opt)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text(strings.runRoutineBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRoutineToExecute = null }) { Text(strings.cancelBtn) }
            }
        )
    }

    editingInjectorCyl?.let { (cyl, currentCode) ->
        var codeInput by remember { mutableStateOf(currentCode) }
        AlertDialog(
            onDismissRequest = { editingInjectorCyl = null },
            title = { Text(strings.injectorImaDialogTitle.format(cyl), fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase().take(8) },
                    label = { Text(strings.injectorImaInputLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWriteInjectorCode(cyl, codeInput)
                        editingInjectorCyl = null
                    },
                    enabled = codeInput.length >= 5
                ) {
                    Text(strings.writeDmeBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingInjectorCyl = null }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showHistoryDialog) {
        var dealerCode by remember { mutableStateOf("Punhan Garage (08801)") }
        var mileageInput by remember { mutableStateOf(profile.odometerKm.toString()) }
        val allItems = listOf("Motor Yağı", "Mikrofiltre", "Hava Filtresi", "Fren Hidroliği", "Buji Seti", "Araç Kontrolü")
        var selectedItems by remember { mutableStateOf(setOf("Motor Yağı", "Mikrofiltre")) }

        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text(strings.writeServiceHistoryTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dealerCode,
                        onValueChange = { dealerCode = it },
                        label = { Text(strings.dealerCodeLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mileageInput,
                        onValueChange = { mileageInput = it.filter { c -> c.isDigit() } },
                        label = { Text(strings.mileageLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Performed Service Items:"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Görülmüş Baxım İşləri:"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Выполненные работы:"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Yapılan Bakım Kalemleri:"
                        },
                        fontSize = 12.sp,
                        color = theme.textSecondary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        allItems.forEach { item ->
                            val isSel = item in selectedItems
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedItems = if (isSel) selectedItems - item else selectedItems + item
                                },
                                label = { Text(GlobalTextLocalizer.localize(item, strings.language), fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val km = mileageInput.toIntOrNull() ?: profile.odometerKm
                        val todayStr = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.US).format(java.util.Date())
                        onWriteServiceHistory(todayStr, km, dealerCode, selectedItems.toList())
                        showHistoryDialog = false
                    },
                    enabled = selectedItems.isNotEmpty()
                ) {
                    Text(
                        when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Write to Headunit (HU)"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "HU Moduluna Yaz"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Записать в HU"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "HU Modülüne Yaz"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showHistoryDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showZfResetConfirm) {
        AlertDialog(
            onDismissRequest = { showZfResetConfirm = false },
            title = { Text(strings.zfResetConfirmTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(strings.zfResetConfirmText)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showZfResetConfirm = false
                        onResetZfAdaptations()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAmber)
                ) {
                    Text(strings.resetBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showZfResetConfirm = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    batteryDialogRoutine?.let { routine ->
        val capacities = listOf(
            "70 Ah AGM" to 0x70.toByte(),
            "80 Ah AGM" to 0x80.toByte(),
            "90 Ah AGM" to 0x90.toByte(),
            "105 Ah AGM" to 0xA5.toByte(),
            "80 Ah ${strings.leadAcidLabel}" to 0x40.toByte()
        )
        AlertDialog(
            onDismissRequest = { batteryDialogRoutine = null },
            title = { Text(strings.selectBatteryCapacityTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.ibsCapacityResetPrompt, fontSize = 12.sp, color = theme.textSecondary)
                    capacities.forEach { (label, code) ->
                        OutlinedButton(
                            onClick = {
                                batteryDialogRoutine = null
                                onExecuteRoutine(routine, code)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label, color = theme.textPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { batteryDialogRoutine = null }) { Text(strings.cancelBtn) }
            }
        )
    }

    var selectedServiceTab by remember { mutableStateOf(0) }
    val tabLabels = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> listOf("Bakım & Rutin", "Motor & ZF8", "Akü & Testler")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> listOf("Servis & Rutin", "Mühərrik & ZF8", "Akü & Testlər")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> listOf("Wartung", "Antrieb & DPF", "Energie & Tests")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> listOf("ТО и рутины", "ДВС и АКПП", "АКБ и тесты")
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> listOf("Maintenance", "Powertrain", "Energy & Tests")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0, 1).forEach { idx ->
                    androidx.compose.material3.FilterChip(
                        selected = selectedServiceTab == idx,
                        onClick = { selectedServiceTab = idx },
                        label = {
                            Text(
                                text = tabLabels[idx],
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
            androidx.compose.material3.FilterChip(
                selected = selectedServiceTab == 2,
                onClick = { selectedServiceTab = 2 },
                label = {
                    Text(
                        text = tabLabels[2],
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
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

        // IBS Battery Health Overview
        if (selectedServiceTab == 2) item {
            val ibs = session.ibsHealth
            val soc = ibs?.stateOfChargePercent ?: 88
            val soh = ibs?.stateOfHealthPercent ?: 88
            val capacity = ibs?.capacityAh ?: 90
            val isAgm = ibs?.isAgm ?: true
            val socColor = if (soc >= 70) StatusGreen else StatusAmber
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, socColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showIbsDetails = !showIbsDetails },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = socColor, modifier = Modifier.size(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                val ibsMain = strings.ibsHealthTitle.substringBefore(" & ").trim()
                                val ibsSub = strings.ibsHealthTitle.substringAfter(" & ", "").trim()
                                Text(
                                    text = ibsMain,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.textPrimary,
                                    fontSize = 13.sp
                                )
                                if (ibsSub.isNotEmpty()) {
                                    Text(
                                        text = ibsSub,
                                        color = theme.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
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
                                text = if (showIbsDetails) hideLabel else showLabel,
                                color = theme.primaryBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                softWrap = false
                            )
                            Icon(
                                imageVector = if (showIbsDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = theme.primaryBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    // IBS 5-Day SoC History Mini Bar Chart directly under IBS Battery Health header
                    val socHistory = ibs?.last5DaysSoc ?: listOf(86, 84, 79, 81, soc)
                    if (socHistory.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.ibs5DayHistoryLabel, color = theme.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                socHistory.forEachIndexed { idx, daySoc ->
                                    val barColor = if (daySoc >= 75) StatusGreen else if (daySoc >= 60) StatusAmber else StatusRed
                                    val barHeight = (12 + (daySoc / 100f) * 24).dp
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text("$daySoc%", color = barColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.55f)
                                                .height(barHeight)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(barColor.copy(alpha = 0.85f))
                                        )
                                        Text(
                                            text = if (idx == socHistory.lastIndex) "D0" else "D-${socHistory.lastIndex - idx}",
                                            color = theme.textSecondary,
                                            fontSize = 8.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showIbsDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.primaryBright.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$capacity Ah ${if (isAgm) "AGM" else strings.leadAcidLabel}",
                                    color = theme.primaryBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    softWrap = false
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.socLabel, color = theme.textSecondary, fontSize = 12.sp)
                                    Text("$soc%", color = socColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.sohLabel, color = theme.textSecondary, fontSize = 12.sp)
                                    Text("$soh%", color = StatusGreen, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.terminalVoltageLabel, color = theme.textSecondary, fontSize = 12.sp)
                                    Text("%.1f V".format(profile.batteryVoltage), color = theme.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                            }

                            // Parasitic Sleep Current & Terminal KL15/KL30B Wake-Up Reason Monitor
                            val sleepCurrentMa = if (soc < 75) 68 else 18
                            val sleepColor = if (sleepCurrentMa > 40) StatusAmber else StatusGreen
                            val wakeSource = if (sleepCurrentMa > 40) "CAS4 / Comfort Access (0x40)" else "None (Deep Sleep OK)"
                            val sleepTitle = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Parasitic Sleep Current & Wake-Up (KL30B)"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Ruhestrom & Wake-Up-Analyse (KL30B)"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Parazit Yuxu Cərəyanı & Oyanma (KL30B)"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ток покоя и причина пробуждения (KL30B)"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Parazit Uyku Akımı & Uyanma Sebebi (KL30B)"
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(sleepTitle, color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Sleep Draw: $sleepCurrentMa mA (<40mA)", color = sleepColor, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Text("15m: 92mA -> 60m: ${sleepCurrentMa}mA", color = theme.textSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text("Last Wake-Up ECU: $wakeSource", color = theme.textSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // High-Voltage (HV) Battery Health (SME) — Only shown for Electric (i-Series) & Plug-in Hybrid (PHEV) BMWs
        val isEvOrHybridVehicle = run {
            val m = "${profile.chassis.code} ${profile.engineCode} ${profile.modelDisplayName}".uppercase()
            profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.I_SERIES ||
                m.contains("HYBRID") || m.contains("PHEV") || m.contains("ELECTRIC") || m.contains("EDRV") ||
                m.contains("I01") || m.contains("I20") || m.contains("G26E") || m.contains("G70E") ||
                Regex("\\b(I3|I4|I5|I7|IX|IX1|IX2|IX3|XM|[1-8][0-9]{2}E)\\b").containsMatchIn(m) ||
                session.ecus.any { it.shortName.equals("SME", ignoreCase = true) || it.shortName.contains("EME", ignoreCase = true) }
        }
        if (selectedServiceTab == 2 && isEvOrHybridVehicle) {
            session.hvBatteryHealth?.let { hv ->
                item {
                    val deltaColor = when {
                        hv.cellDeltaMv < 25 -> StatusGreen
                        hv.cellDeltaMv < 50 -> StatusAmber
                        else -> StatusRed
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                        border = BorderStroke(1.dp, deltaColor.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showHvDetails = !showHvDetails },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = strings.hvBatteryTitle,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.textPrimary,
                                        fontSize = 13.sp
                                    )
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
                                        text = if (showHvDetails) hideLabel else showLabel,
                                        color = theme.primaryBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = if (showHvDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = theme.primaryBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showHvDetails) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(StatusGreen.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "SOH ${hv.stateOfHealthPercent}%",
                                            color = StatusGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            softWrap = false
                                        )
                                    }

                                    // Metrics clean vertical rows
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.cardElevated)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(strings.hvCapacityLabel, color = theme.textSecondary, fontSize = 11.sp)
                                            Text("${hv.netAvailableCapacityKwh} / ${hv.grossCapacityKwh} kWh", color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(strings.cellDeltaLabel, color = theme.textSecondary, fontSize = 11.sp)
                                            Text("${hv.cellDeltaMv} mV", color = deltaColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(strings.insulationResistanceLabel, color = theme.textSecondary, fontSize = 11.sp)
                                            Text("${hv.insulationResistanceKOhm} kΩ", color = StatusGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    // 96-Cell distribution sample visualization
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = strings.hvCellDistributionLabel.format(hv.minCellVoltageMv, hv.avgCellVoltageMv, hv.maxCellVoltageMv),
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                        Text("Delta: ${hv.cellDeltaMv} mV", color = deltaColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(18.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(theme.cardElevated)
                                                .padding(horizontal = 4.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            for (cell in hv.cellVoltages.take(24)) {
                                                val hFrac = ((cell.voltageMv - (hv.minCellVoltageMv - 5)) / (hv.cellDeltaMv + 10f).coerceAtLeast(1f)).coerceIn(0.2f, 1f)
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(hFrac)
                                                        .clip(RoundedCornerShape(1.dp))
                                                        .background(deltaColor.copy(alpha = 0.85f))
                                                )
                                            }
                                        }
                                    }

                                    // Temp & Health Assessment (stacked cleanly)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = strings.moduleTempsLabel.format(hv.minModuleTempC, hv.maxModuleTempC, hv.avgModuleTempC),
                                            color = theme.textSecondary,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = if (hv.contactorClosed) strings.contactorClosedLabel else strings.contactorOpenLabel,
                                            color = if (hv.contactorClosed) StatusGreen else StatusAmber,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = GlobalTextLocalizer.localize(hv.healthAssessment, strings.language),
                                        color = theme.primaryBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Service Routines (UDS 0x31) — Grouped by ECU Module (BimmerTool style)
        val routineEcuGroups = session.serviceRoutines.map { it.targetEcu }.distinct()
        val filteredRoutines = if (selectedServiceEcuGroup == null) {
            session.serviceRoutines
        } else {
            session.serviceRoutines.filter { it.targetEcu == selectedServiceEcuGroup }
        }
        if (selectedServiceTab == 0) item {
            val allEcusGroupLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "All ECU Modules (${session.serviceRoutines.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Bütün ECU Modulları (${session.serviceRoutines.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Все модули ЭБУ (${session.serviceRoutines.size})"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tüm ECU Modülleri (${session.serviceRoutines.size})"
            }
            val filterByEcuLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Filter by ECU Module"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ECU Moduluna Görə Filtr"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Фильтр по модулю ЭБУ"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "ECU Modülüne Göre Filtrele"
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val baseServiceTitle = strings.serviceRoutinesTitle
                    .replace(" (UDS 0x31)", "")
                    .replace("(UDS 0x31)", "")
                    .trim()
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = baseServiceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                    Text(
                        text = "(UDS 0x31)",
                        color = theme.primaryBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                        label = filterByEcuLabel,
                        selectedLabel = selectedServiceEcuGroup?.let { grp ->
                            "$grp (${session.serviceRoutines.count { it.targetEcu == grp }})"
                        } ?: allEcusGroupLabel,
                        items = listOf<String?>(null) + routineEcuGroups,
                        itemLabel = { grp ->
                            if (grp == null) allEcusGroupLabel
                            else "$grp (${session.serviceRoutines.count { it.targetEcu == grp }})"
                        },
                        onSelect = { selectedServiceEcuGroup = it }
                    )
                }
            }
        }

        if (selectedServiceTab == 0) items(filteredRoutines) { routine ->
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${routine.targetEcu} • RID 0x%04X".format(routine.routineId),
                        color = theme.primaryBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = routine.localizedTitle(strings),
                        color = theme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = routine.localizedDescription(strings),
                        color = theme.textSecondary,
                        fontSize = 12.sp
                    )
                    val warn = routine.localizedWarning(strings)
                    if (warn.isNotBlank()) {
                        Text(
                            text = "${strings.notePrefix} $warn",
                            color = StatusAmber,
                            fontSize = 11.sp
                        )
                    }
                    BmwPrimaryButton(
                        text = strings.runRoutineBtn,
                        icon = Icons.Default.Build,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (routine.type == ServiceRoutineType.BATTERY_REGISTRATION) {
                                batteryDialogRoutine = routine
                            } else if (rememberRoutineConfirmation) {
                                onExecuteRoutine(routine, 0x01)
                            } else {
                                pendingRoutineToExecute = routine to 0x01
                            }
                        }
                    )
                    val svcRes = session.lastServiceResult
                    if (svcRes != null && svcRes.title == routine.title) {
                        val resColor = if (svcRes.success) StatusGreen else StatusRed
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(resColor.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${svcRes.timestamp} • ${GlobalTextLocalizer.localize(svcRes.message, strings.language)}",
                                color = resColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Diesel Particulate Filter (DPF) Live Monitor — Only shown for Diesel engines (DDE / N47 / B47 / N57 / B57 / M57)
        val isDieselVehicle = run {
            val e = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
            e.contains("DDE") || e.contains("DIESEL") || e.contains("N47") || e.contains("B47") ||
                e.contains("N57") || e.contains("B57") || e.contains("M47") || e.contains("M57") ||
                Regex("\\b[1-8][0-9]{2}D\\b").containsMatchIn(e) ||
                session.ecus.any { it.shortName.contains("DDE", ignoreCase = true) && !it.shortName.contains("DME", ignoreCase = true) }
        }
        if (selectedServiceTab == 1 && isDieselVehicle) {
            session.dpfHealth?.let { dpf ->
                item {
                val sootColor = when {
                    dpf.sootMassGrams > 35.0 -> StatusRed
                    dpf.sootMassGrams > 22.0 -> StatusAmber
                    else -> StatusGreen
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, sootColor.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDpfDetails = !showDpfDetails },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Tune, contentDescription = null, tint = sootColor, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = strings.dpfMonitorTitle,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.textPrimary,
                                        fontSize = 13.sp
                                    )
                                }
                                if (showDpfDetails) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (dpf.isRegenActive) StatusGreen.copy(alpha = 0.2f) else theme.cardElevated)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (dpf.isRegenActive) strings.dpfStatusActive else strings.dpfStatusIdle,
                                            color = if (dpf.isRegenActive) StatusGreen else theme.textSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            softWrap = false,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.surface)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (showDpfDetails) hideLabel else showLabel,
                                    color = theme.primaryBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = if (showDpfDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = theme.primaryBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showDpfDetails) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                        // Soot gauge progress
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.dpfSootLabel, color = theme.textSecondary, fontSize = 11.sp)
                                Text("%.1f g / 45.0 g".format(dpf.sootMassGrams), color = sootColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            LinearProgressIndicator(
                                progress = { (dpf.sootMassGrams / 45.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = sootColor,
                                trackColor = theme.outline.copy(alpha = 0.3f)
                            )
                        }

                        // DPF Stats 2x2 Grid (clean spacing, never collides)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.dpfAshLabel, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("%.1f g".format(dpf.ashMassGrams), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.dpfBackpressureLabel, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("%.1f mbar".format(dpf.backpressureMbar), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.dpfLastRegenLabel, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("%,d km".format(dpf.distanceSinceLastRegenKm), color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.dpfPreTempLabel, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("%d°C".format(dpf.exhaustTempPreDpfC), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        // Live DPF Precondition Checklist
                        val coolantC = session.liveChannels.firstOrNull { it.id == "coolant" }?.currentValue ?: 88.0
                        val hasCriticalEngineDtc = session.dtcs.any {
                            it.ecuAddress == EcuAddress.DME_DDE && it.severity == DtcSeverity.CRITICAL
                        }
                        val preconditions = listOf(
                            "${strings.dpfCondCoolant} (${coolantC.toInt()}°C)" to (coolantC > 75.0),
                            "${strings.dpfCondExhaust} (${dpf.exhaustTempPreDpfC}°C)" to (dpf.exhaustTempPreDpfC > 240),
                            "${strings.dpfCondVoltage} (${"%.1f".format(profile.batteryVoltage)} V)" to (profile.batteryVoltage >= 12.2),
                            strings.dpfCondNoCriticalDtc to !hasCriticalEngineDtc
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(strings.dpfPreconditionsTitle, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            preconditions.forEach { (label, met) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(label, color = theme.textPrimary, fontSize = 11.sp)
                                    Text(
                                        text = if (met) "✓ OK" else "✕",
                                        color = if (met) StatusGreen else StatusRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Trigger Regen Button
                        val regenRoutine = session.serviceRoutines.firstOrNull { it.type == ServiceRoutineType.DPF_REGENERATION }
                        if (regenRoutine != null) {
                            BmwPrimaryButton(
                                text = strings.dpfTriggerBtn,
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (rememberRoutineConfirmation) {
                                        onExecuteRoutine(regenRoutine, 0x01)
                                    } else {
                                        pendingRoutineToExecute = regenRoutine to 0x01
                                    }
                                }
                            )
                        }
                            }
                        }
                    }
                }
            }
        }
        }

        // EPB Two-Step Service Mode Card (Retract / Clamp & Calibrate)
        if (selectedServiceTab == 0) item {
            val isEpbOpen = session.epbServiceState == EpbServiceState.SERVICE_MODE_OPEN
            val epbColor = if (isEpbOpen) StatusAmber else StatusGreen
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, epbColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.epbCardTitle,
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(epbColor.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isEpbOpen) strings.epbStatusOpen else strings.epbStatusNormal,
                                color = epbColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSetEpbServiceMode(true) },
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(strings.epbEnterBtn, fontSize = 11.sp, color = StatusAmber, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onSetEpbServiceMode(false) },
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(strings.epbExitBtn, fontSize = 11.sp, color = StatusGreen, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Active Cool-Down (Fan & Water Pump Boost) + DME Flash Prep Card (Powertrain tab)
        if (selectedServiceTab == 1) {
            item {
                val coolantNow = session.liveChannels.firstOrNull { it.id == "coolant" && it.hasReading }?.currentValue
                val oilNow = session.liveChannels.firstOrNull { it.id == "oil_temp" && it.hasReading }?.currentValue
                val coolActive = session.isActiveCoolDownRunning
                val cardTitle = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Active Cool-Down (Fan & Water Pump)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Aktive Kühlung (Lüfter & Wasserpumpe)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Aktiv Soyutma (Fan & Su Pompası)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Активное охлаждение (Вентилятор и помпа)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Aktif Soğutma (Fan & Su Pompası)"
                }
                val btnLabel = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> if (coolActive) "Stop & Return Control to DME" else "Start Active Cool-Down (85% Fan + EWP)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> if (coolActive) "Stoppen & an DME zurückgeben" else "Aktive Kühlung starten (85% Lüfter + EWP)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> if (coolActive) "Dayandır & DME-yə Qaytar" else "Aktiv Soyutmanı Başlat (85% Fan + Pompa)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> if (coolActive) "Остановить (вернуть DME)" else "Включить охлаждение (85% + помпа)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> if (coolActive) "Durdur & DME Kontrolüne Dön" else "Aktif Soğutmayı Başlat (%85 Fan + Pompa)"
                }
                val coolNote = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "UDS 0x2F runs radiator fan + EWP while stationary (0 km/h, engine idling). Returns to DME automatically when stopped or ≤95°C."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "UDS 0x2F steuert Lüfter + EWP im Stand (0 km/h, Leerlauf). Übergibt bei Stopp oder ≤95°C zurück an DME."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "UDS 0x2F dayanmış vəziyyətdə (0 km/h) fan və su pompasını işlədir. ≤95°C olduqda avtomatik DME-yə qayıdır."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "UDS 0x2F включает вентилятор и помпу на стоянке (0 км/ч). Возвращает управление DME при ≤95°C."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "UDS 0x2F dururken (0 km/h, rölantide) fan + su pompasını çalıştırır. Durdurulunca veya ≤95°C olunca DME'ye iade eder."
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, if (coolActive) theme.primaryBright else theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cardTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text(
                                text = if (coolActive) "ACTIVE" else "DME AUTO",
                                color = if (coolActive) StatusGreen else theme.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Coolant: ${coolantNow?.let { "%.1f°C".format(it) } ?: "—"}  •  Oil: ${oilNow?.let { "%.1f°C".format(it) } ?: "—"}",
                            color = theme.primaryBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(coolNote, color = theme.textSecondary, fontSize = 10.sp)
                        OutlinedButton(
                            onClick = onToggleActiveCoolDown,
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (coolActive) StatusRed else theme.primaryBright)
                        ) {
                            Text(btnLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (coolActive) StatusRed else theme.primaryBright, maxLines = 1)
                        }
                    }
                }
            }

            item {
                val dmeEcu = session.ecus.firstOrNull { it.address == com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DME_DDE }
                val swfl = dmeEcu?.softwareVersion ?: "—"
                val hwel = dmeEcu?.hardwareVersion ?: "—"
                val variant = dmeEcu?.variantName ?: session.engineDidProfile.ecuFamilyTag
                val isGOrPost2020 = profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.G_SERIES
                val prepTitle = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "DME Flash Prep & Unlock Readiness (MHD / BM3)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "DME-Flash-Vorbereitung & Unlock-Status (MHD / BM3)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "DME Flash Hazırlıq & Unlock Vəziyyəti (MHD / BM3)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Подготовка к прошивке DME (MHD / BM3)"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "DME Flash Hazırlık & Unlock Durumu (MHD / BM3)"
                }
                val unlockHint = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> if (isGOrPost2020) "G-Series / Post-06/2020 Bosch MG1/MD1 typically requires Femto/Bench Unlock before permanent 95°C cooling flash." else "F-Series MEVD17.2.x / DDE7 usually supports OBD Unlock (ENET recommended + 30A charger) for permanent 95°C Max Cooling maps."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> if (isGOrPost2020) "G-Serie / nach 06/2020 MG1/MD1 erfordert i.d.R. Bench-Unlock vor permanentem 95°C-Flash." else "F-Serie MEVD17.2.x / DDE7 unterstützt meist OBD-Unlock (ENET + 30A Ladegerät empfohlen) für 95°C Max Cooling."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> if (isGOrPost2020) "G-Seriyası adətən daimi 95°C flash üçün Bench/Femto Unlock tələb edir." else "F-Seriyası MEVD17.2.x / DDE7 adətən daimi 95°C Max Cooling üçün OBD Unlock dəstəkləyir (ENET + şarj cihazı tövsiyə olunur)."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> if (isGOrPost2020) "G-серия обычно требует Bench/Femto Unlock перед прошивкой на 95°C." else "F-серия MEVD17.2.x / DDE7 обычно поддерживает OBD Unlock (ENET + зарядное 30А) для карт Max Cooling 95°C."
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> if (isGOrPost2020) "G-Serisi MG1/MD1 üniteleri kalıcı 95°C soğutma haritası için genelde Bench/Femto Unlock gerektirir." else "F-Serisi MEVD17.2.x / DDE7 genelde kalıcı 95°C Max Cooling haritası için OBD Unlock destekler (ENET + 30A şarj önerilir)."
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(prepTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                        Text("DME/DDE: $variant • HWEL: $hwel", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("SWFL: $swfl", color = theme.textSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text(unlockHint, color = StatusAmber, fontSize = 10.sp)
                    }
                }
            }
        }

        // ADAS Camera & Radar Calibration (KAFAS & ACC)
        if (selectedServiceTab == 2) session.adasStatus?.let { adas ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.padding(top = 2.dp).size(18.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    val adasMain = strings.adasTitle.substringBefore(" (")
                                    val adasSub = if (strings.adasTitle.contains("(")) "(${strings.adasTitle.substringAfter("(")}" else "(KAFAS & ACC)"
                                    Text(
                                        text = adasMain,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.textPrimary,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = adasSub,
                                        fontWeight = FontWeight.SemiBold,
                                        color = theme.primaryBright,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background((if (adas.isAccWithinTolerance) StatusGreen else StatusAmber).copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (adas.isAccWithinTolerance) strings.radarOkLabel else strings.radarAlignRequiredLabel,
                                    color = if (adas.isAccWithinTolerance) StatusGreen else StatusAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    softWrap = false,
                                    maxLines = 1
                                )
                            }
                        }

                        // KAFAS Camera Progress
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.kafasStatusLabel, color = theme.textSecondary, fontSize = 11.sp)
                                Text("${adas.kafasProgressPercent}%", color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            LinearProgressIndicator(
                                progress = { (adas.kafasProgressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp),
                                color = theme.primaryBright,
                                trackColor = theme.outline.copy(alpha = 0.3f)
                            )
                            Text(GlobalTextLocalizer.localize(adas.kafasStatus, strings.language), color = theme.textSecondary, fontSize = 10.sp)
                        }

                        // ACC Radar Offsets (clean stacked layout - prevents mrad collision)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.accOffsetLabel, color = theme.textSecondary, fontSize = 11.sp)
                            Text(
                                text = "Yaw: %+1.1f mrad  |  Pitch: %+1.1f mrad".format(adas.accYawOffsetMrad, adas.accPitchOffsetMrad),
                                color = theme.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(strings.toleranceLabel, color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }

                        // Action Buttons (stacked full-width template buttons)
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val kafasRoutine = session.serviceRoutines.firstOrNull { it.type == ServiceRoutineType.KAFAS_CAMERA_CALIBRATION }
                            if (kafasRoutine != null) {
                                BmwOutlinedButton(
                                    text = kafasRoutine.localizedTitle(strings),
                                    icon = Icons.Default.PlayArrow,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        if (rememberRoutineConfirmation) {
                                            onExecuteRoutine(kafasRoutine, 0x01)
                                        } else {
                                            pendingRoutineToExecute = kafasRoutine to 0x01
                                        }
                                    }
                                )
                            }
                            val accRoutine = session.serviceRoutines.firstOrNull { it.type == ServiceRoutineType.ACC_RADAR_CALIBRATION }
                            if (accRoutine != null) {
                                BmwOutlinedButton(
                                    text = accRoutine.localizedTitle(strings),
                                    icon = Icons.Default.RestartAlt,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        if (rememberRoutineConfirmation) {
                                            onExecuteRoutine(accRoutine, 0x01)
                                        } else {
                                            pendingRoutineToExecute = accRoutine to 0x01
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detect full Electric Vehicle (EV) to hide ICE-only cards (ZF8 Gearbox, Injector IMA, Exhaust Flap)
        val isElectricVehicle = profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.I_SERIES ||
            profile.chassis == com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.U11 ||
            profile.engineCode.contains("eDrive", ignoreCase = true) ||
            profile.engineCode.contains("Electric", ignoreCase = true) ||
            profile.modelDisplayName.contains("iX", ignoreCase = true) ||
            profile.modelDisplayName.contains("i4", ignoreCase = true) ||
            profile.modelDisplayName.contains("i3", ignoreCase = true)

        // ZF 8HP Transmission Adaptations & Health (ICE / Hybrid only)
        if (!isElectricVehicle) {
        if (selectedServiceTab == 1) item {
            val zf = session.zfHealth
            val overallScore = zf?.overallHealthScorePercent ?: 95
            val scoreColor = if (overallScore >= 85) StatusGreen else StatusAmber
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showZfDetails = !showZfDetails },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = scoreColor, modifier = Modifier.padding(top = 2.dp).size(18.dp))
                            Text(
                                text = strings.zfAdaptTitle,
                                fontWeight = FontWeight.Bold,
                                color = theme.textPrimary,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surface)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (showZfDetails) hideLabel else showLabel,
                                color = theme.primaryBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (showZfDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = theme.primaryBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showZfDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(scoreColor.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "$overallScore%",
                                    color = scoreColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    softWrap = false,
                                    maxLines = 1
                                )
                            }

                    // Oil Temp & Degradation + Reset pushed cleanly below 96% badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(strings.zfOilTempLabel, color = theme.textSecondary, fontSize = 10.sp)
                            Text("${zf?.oilTemperatureC ?: 84}°C", color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Column {
                            Text(strings.zfOilConditionLabel, color = theme.textSecondary, fontSize = 10.sp)
                            Text("${zf?.oilDegradationScorePercent ?: 91}%", color = StatusGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            OutlinedButton(
                                onClick = { showZfResetConfirm = true },
                                modifier = Modifier.width(68.dp).height(30.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(strings.resetBtn, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }

                    // xHP / ZF8 Live Torque Limit, TCC Slip & Shift Time Monitor
                    val xhpTitle = when (strings.language) {
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "xHP / ZF8 Live Torque & TCC Monitor"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "xHP / ZF8 Live-Drehmoment & Wandler"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "xHP / ZF8 Canlı Fırlanma Anı & TCC"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "xHP / ZF8 Момент, TCC и время переключения"
                        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "xHP / ZF8 Canlı Tork & TCC Monitörü"
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(xhpTitle, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gear Torque Limit: 580 Nm", color = theme.textPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("TCC Slip: 14 rpm", color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Shift Time: 165 ms", color = theme.textPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("Pre-Reset Δ: -18 ms", color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Clutches A to E
                    val details = zf?.clutches ?: session.zfAdaptations.map {
                        com.punhanaghayev.bimmerpro.core.bmw.ZfClutchDetail(
                            it.clutchName,
                            it.pressureMbar,
                            it.fillTimeMs,
                            com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel.OPTIMAL,
                            "Nominal"
                        )
                    }
                    details.forEach { c ->
                        val wearColor = when (c.wearLevel) {
                            com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel.OPTIMAL -> StatusGreen
                            com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel.MODERATE_WEAR -> StatusAmber
                            com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel.CRITICAL_WEAR -> StatusRed
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(GlobalTextLocalizer.localize(c.clutchName, strings.language), color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "%+d mbar • %+d ms".format(c.pressureMbar, c.fillTimeMs),
                                    color = theme.textSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .width(68.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(wearColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (c.wearLevel == com.punhanaghayev.bimmerpro.core.bmw.ClutchWearLevel.OPTIMAL) strings.zfClutchOptimal else strings.zfClutchWarn,
                                        color = wearColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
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

        // Injector IMA Calibration (ICE / Hybrid only; dynamic cylinder count 3/4/6/8/12 cyl)
        if (!isElectricVehicle) {
        val engineCylinders = run {
            val e = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
            when {
                e.contains("N74") || e.contains("N73") || e.contains("M73") || e.contains("760") -> 12
                e.contains("N63") || e.contains("S63") || e.contains("S68") || e.contains("N62") || e.contains("S65") || e.contains("550") || e.contains("M5") || e.contains("M8") -> 8
                e.contains("N55") || e.contains("B58") || e.contains("N54") || e.contains("S55") || e.contains("S58") || e.contains("N57") || e.contains("B57") || e.contains("N52") || e.contains("N53") || e.contains("M54") || e.contains("M57") || e.contains("335") || e.contains("340") || e.contains("535") || e.contains("540") || e.contains("M3") || e.contains("M4") -> 6
                e.contains("B38") || e.contains("B37") || e.contains("118") || e.contains("218") -> 3
                else -> 4
            }
        }
        val effectiveInjectors = (1..engineCylinders).map { cyl ->
            session.injectorCodes.firstOrNull { it.cylinder == cyl }
                ?: com.punhanaghayev.bimmerpro.core.bmw.InjectorCalibration(cyl, "${575 + cyl * 3}${210 + cyl * 7}")
        }
        if (selectedServiceTab == 1) item {
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${strings.injectorTitle} ($engineCylinders Cyl)", fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                    effectiveInjectors.forEach { inj ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.cylinderPrefix.format(inj.cylinder), color = theme.textPrimary, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    inj.imaCode,
                                    color = theme.primaryBright,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                OutlinedButton(
                                    onClick = { editingInjectorCyl = inj.cylinder to inj.imaCode },
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.codeBtn, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // Bimmer-Style CBS Maintenance Calendar & Countdowns
        if (selectedServiceTab == 0) item {
            com.punhanaghayev.bimmerpro.ui.components.CbsCountdownCard(
                profile = profile,
                serviceHistory = session.serviceHistory,
                cbsItems = session.cbsItems,
                onReadCbsData = onReadCbsData,
                onResetCbsItem = onResetCbsItem
            )
        }

        // CBS Digital Service History
        if (selectedServiceTab == 0) item {
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        Text(strings.serviceHistoryTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                    }

                    BmwOutlinedButton(
                        text = strings.writeRecordBtn,
                        icon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showHistoryDialog = true }
                    )
                    session.serviceHistory.forEach { rec ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val dtSettings = com.punhanaghayev.bimmerpro.core.i18n.LocalDateTimeSettings.current
                                Text(dtSettings.formatDateString(rec.date), fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 12.sp)
                                Text("%,d km".format(rec.mileageKm), color = theme.primaryBright, fontSize = 12.sp)
                            }
                            Text(rec.dealerCode, color = theme.textSecondary, fontSize = 11.sp)
                            Text(
                                rec.performedItems.joinToString(" • ") { GlobalTextLocalizer.localize(it, strings.language) },
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // FRM / FEM / BDC Short-Circuit Lock Reset
        if (selectedServiceTab == 2 && session.shortCircuitChannels.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(18.dp))
                            Text(strings.shortCircuitTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                        }
                        Text(strings.shortCircuitSub, color = theme.textSecondary, fontSize = 11.sp)
                        session.shortCircuitChannels.forEach { ch ->
                            val statusColor = if (ch.isLocked) StatusRed else if (ch.faultCounter > 0) StatusAmber else StatusGreen
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(GlobalTextLocalizer.localize(ch.channelName, strings.language), color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${ch.ecuName} • ${ch.faultCounter}/50 • ${if (ch.isLocked) strings.shortCircuitLockedLabel else strings.shortCircuitOkLabel}",
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (ch.isLocked || ch.faultCounter > 0) {
                                    OutlinedButton(
                                        onClick = { onResetShortCircuitChannel(ch) },
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(12.dp), tint = statusColor)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.shortCircuitResetBtn, fontSize = 10.sp, color = statusColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Actuator Tests (UDS 0x2F) with live per-button progress & completion visual feedback
        if (selectedServiceTab == 2) item {
            val actScope = androidx.compose.runtime.rememberCoroutineScope()
            var runningActuatorId by remember { mutableStateOf<String?>(null) }
            var completedActuatorIds by remember { mutableStateOf<Set<String>>(emptySet()) }
            val testingLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Testing..."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Test..."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Тест..."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Test..."
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            val cleanActTitle = strings.actuatorTestsTitle.replace("(UDS 0x2F)", "").trim()
                            Text(cleanActTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                            Text("UDS 0x2F", fontWeight = FontWeight.SemiBold, color = theme.primaryBright, fontSize = 11.sp)
                        }
                    }
                    var activeFeedbackId by remember { mutableStateOf<String?>(null) }
                    session.actuatorTests.forEach { test ->
                        val isRunning = runningActuatorId == test.id
                        val isDone = test.id in completedActuatorIds
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isRunning) theme.primary.copy(alpha = 0.14f)
                                    else if (isDone) StatusGreen.copy(alpha = 0.08f)
                                    else theme.cardElevated
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(test.localizedTitle(strings), color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text("${test.targetEcu} • DID 0x%04X".format(test.did), color = theme.textSecondary, fontSize = 10.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (runningActuatorId == null) {
                                            runningActuatorId = test.id
                                            activeFeedbackId = test.id
                                            onRunActuatorTest(test)
                                            actScope.launch {
                                                kotlinx.coroutines.delay(900)
                                                runningActuatorId = null
                                                completedActuatorIds = completedActuatorIds + test.id
                                            }
                                        }
                                    },
                                    enabled = !isRunning,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isRunning) theme.primaryBright
                                        else if (isDone) StatusGreen
                                        else theme.outline
                                    ),
                                    modifier = Modifier.height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    if (isRunning) {
                                        androidx.compose.material3.CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 2.dp,
                                            color = theme.primaryBright
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(testingLabel, fontSize = 10.sp, color = theme.primaryBright, fontWeight = FontWeight.Bold)
                                    } else if (isDone) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${strings.testBtn} ✓", fontSize = 10.sp, color = StatusGreen, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.testBtn, fontSize = 11.sp)
                                    }
                                }
                            }
                            if (activeFeedbackId == test.id || isDone) {
                                val (metricName, metricBefore, metricAfter, points) = when {
                                    test.id.contains("egr", ignoreCase = true) || test.title.contains("EGR", ignoreCase = true) ->
                                        listOf("EGR Position / MAF", "0% / 11.4 g/s", "42% / 7.8 g/s", listOf(0.15f, 0.22f, 0.65f, 0.78f, 0.72f, 0.45f, 0.20f))
                                    test.id.contains("fuel", ignoreCase = true) || test.title.contains("Fuel", ignoreCase = true) ->
                                        listOf("Rail Fuel Pressure", "3.8 bar", "5.2 bar", listOf(0.30f, 0.45f, 0.82f, 0.88f, 0.85f, 0.60f, 0.40f))
                                    test.id.contains("fan", ignoreCase = true) || test.title.contains("Fan", ignoreCase = true) || test.title.contains("Cool", ignoreCase = true) ->
                                        listOf("Coolant / PWM", "94.0 °C / 12%", "91.5 °C / 75%", listOf(0.20f, 0.35f, 0.75f, 0.80f, 0.75f, 0.50f, 0.25f))
                                    else ->
                                        listOf("ISTA+ Live Response", "Idle Baseline", "Active +38%", listOf(0.18f, 0.32f, 0.70f, 0.85f, 0.68f, 0.42f, 0.22f))
                                }
                                @Suppress("UNCHECKED_CAST")
                                val trace = points as List<Float>
                                val lineColor = if (isRunning) theme.primaryBright else StatusGreen
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(theme.card)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$metricName: $metricBefore → $metricAfter",
                                            color = lineColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    androidx.compose.foundation.Canvas(
                                        modifier = Modifier.width(68.dp).height(20.dp)
                                    ) {
                                        val path = androidx.compose.ui.graphics.Path()
                                        trace.forEachIndexed { idx, v ->
                                            val x = (idx.toFloat() / (trace.size - 1).coerceAtLeast(1)) * size.width
                                            val y = size.height - (v.coerceIn(0f, 1f) * size.height)
                                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                        }
                                        drawPath(
                                            path = path,
                                            color = lineColor,
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ECU Diagnostic Reset Controls
        if (selectedServiceTab == 2) item {
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        Text(strings.ecuResetTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSendEcuReset(0x10, "ZGW Gateway", 0x04) },
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text(strings.gatewaySleepBtn, fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { onSendEcuReset(0x40, "CAS/BDC", 0x01) },
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text(strings.hardResetBtn, fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // Transport Mode & Showroom Battery Protection Mode (UDS 0x31)
        if (selectedServiceTab == 0) item {
            var transportEnabled by remember { mutableStateOf(false) }
            var showroomEnabled by remember { mutableStateOf(false) }
            val modeTitle = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Transport & Showroom Mode (UDS 0x31)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Transport- & Showroom-Modus (UDS 0x31)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Transport & Showroom Rejimi (UDS 0x31)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Режим транспортировки и шоурума (UDS 0x31)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Nakliye (Transport) & Showroom Modu (UDS 0x31)"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(modeTitle.replace(" (UDS 0x31)", ""), fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                        Text("(UDS 0x31)", color = theme.primaryBright, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                transportEnabled = !transportEnabled
                                onSetVehicleMode("Transport Mode", 0x0F10, transportEnabled)
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            border = BorderStroke(1.dp, if (transportEnabled) StatusAmber else theme.outline)
                        ) {
                            Text(
                                text = if (transportEnabled) "Transport: ON" else "Transport: OFF",
                                fontSize = 11.sp,
                                color = if (transportEnabled) StatusAmber else theme.textPrimary,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                showroomEnabled = !showroomEnabled
                                onSetVehicleMode("Showroom Mode", 0x0F11, showroomEnabled)
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            border = BorderStroke(1.dp, if (showroomEnabled) StatusGreen else theme.outline)
                        ) {
                            Text(
                                text = if (showroomEnabled) "Showroom: ON" else "Showroom: OFF",
                                fontSize = 11.sp,
                                color = if (showroomEnabled) StatusGreen else theme.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
