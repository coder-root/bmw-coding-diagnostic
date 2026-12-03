package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.AdapterType
import com.punhanaghayev.bimmerpro.core.protocol.ConnectionState
import com.punhanaghayev.bimmerpro.core.protocol.TcpElmStnTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.TcpEnetTransportAdapter
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.data.ConnectionPurpose
import com.punhanaghayev.bimmerpro.ui.components.BatterySafetyPill
import com.punhanaghayev.bimmerpro.ui.components.BmwRoundelLogo
import com.punhanaghayev.bimmerpro.ui.components.MSportAccentStrip
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageScreen(
    session: BimmerSessionState,
    onConnect: (AdapterType, String, Int?, ConnectionPurpose) -> Unit,
    onDisconnect: () -> Unit,
    onSwitchPurpose: (ConnectionPurpose) -> Unit = {},
    onAdjustSimVoltage: (Double) -> Unit,
    onScanHardware: () -> Unit,
    onSelectBleDevice: (String) -> Unit,
    onNavigateToTab: (Int) -> Unit,
    onRunAdapterHealthCheck: () -> Unit = {}
) {
    val physicalAdapters = remember { AdapterType.entries.filter { !it.isSimulator } }
    val simulatorAdapters = remember { AdapterType.entries.filter { it.isSimulator } }

    var isSimulatorMode by remember(session.selectedAdapter) {
        mutableStateOf(
            if (session.connectionState is ConnectionState.Connected) session.selectedAdapter.isSimulator else false
        )
    }
    var selectedPurpose by remember(session.connectionPurpose) { mutableStateOf(session.connectionPurpose) }
    var selectedPhysical by remember { mutableStateOf(AdapterType.VLINKER_BM_WIFI) }
    var selectedSimulator by remember { mutableStateOf(AdapterType.SIMULATOR_F10) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    var vlinkerHost by remember { mutableStateOf(TcpElmStnTransportAdapter.DEFAULT_VLINKER_HOST) }
    var vlinkerPort by remember { mutableStateOf(TcpElmStnTransportAdapter.DEFAULT_VLINKER_PORT.toString()) }
    var enetHost by remember { mutableStateOf(TcpEnetTransportAdapter.DEFAULT_ZGW_HOST) }

    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current

    val activeChoices = if (isSimulatorMode) simulatorAdapters else physicalAdapters
    val activeAdapter = if (isSimulatorMode) selectedSimulator else selectedPhysical

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = com.punhanaghayev.bimmerpro.ui.theme.adaptiveListPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GarageHeroHeader(connectionState = session.connectionState)
        }

        // Dynamic Connect vs Simulator Primary Mode Cards (hides inactive card & expands active card while connected)
        item {
            val isConnectedNow = session.vehicleProfile != null && session.connectionState is ConnectionState.Connected
            val connectedAsSimulator = isConnectedNow && session.selectedAdapter.isSimulator
            val connectedAsPhysical = isConnectedNow && !session.selectedAdapter.isSimulator

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!connectedAsSimulator) {
                    ModeSelectorCard(
                        title = strings.connectModeLabel,
                        subtitle = null,
                        icon = Icons.Default.Wifi,
                        selected = if (isConnectedNow) connectedAsPhysical else !isSimulatorMode,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (!isConnectedNow) {
                                isSimulatorMode = false
                                dropdownExpanded = false
                            }
                        }
                    )
                }
                if (!connectedAsPhysical) {
                    ModeSelectorCard(
                        title = strings.simulatorModeLabel,
                        subtitle = null,
                        icon = Icons.Default.DirectionsCar,
                        selected = if (isConnectedNow) connectedAsSimulator else isSimulatorMode,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (!isConnectedNow) {
                                isSimulatorMode = true
                                dropdownExpanded = false
                            }
                        }
                    )
                }
            }
        }

        if (session.vehicleProfile != null && session.connectionState is ConnectionState.Connected) {
            val profile = session.vehicleProfile
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = profile.modelDisplayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2
                        )

                        Text(
                            text = "VIN: ${profile.vin}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = theme.primaryBright,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )

                        BatterySafetyPill(voltage = profile.batteryVoltage)

                        // Vehicle Technical Information & I-Level (Expandable Show/Hide)
                        var showVehicleInfo by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.cardElevated)
                                .clickable { showVehicleInfo = !showVehicleInfo }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = null,
                                        tint = theme.primaryBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.vehicleTechnicalDetailsTitle,
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (showVehicleInfo) strings.hideBtn else strings.showBtn,
                                    color = theme.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showVehicleInfo) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val techRows = listOf(
                                        strings.chassisLabel to "${profile.chassis.code} (${com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(profile.chassis.family.label, strings.language)})",
                                        strings.engineLabel to com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(profile.engineCode, strings.language),
                                        strings.currentILevelLabel to profile.iLevel,
                                        strings.factoryILevelLabel to profile.factoryILevel,
                                        strings.mileageLabel to "%,d km".format(profile.odometerKm),
                                        strings.typeProdLabel to "${profile.typeCode} • ${profile.productionDate}",
                                        strings.paintLabel to profile.paintCode,
                                        strings.upholsteryLabel to profile.upholsteryCode
                                    )
                                    techRows.forEach { (label, value) ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(theme.card)
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                color = theme.textSecondary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = value,
                                                color = theme.textPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Offline VIN -> Factory Build Sheet & Fluid/Battery Recipe
                        val buildSheet = remember(profile.vin, strings.language) {
                            com.punhanaghayev.bimmerpro.core.bmw.VinBuildSheetDecoder.decode(profile, strings.language)
                        }
                        var showBuildSheet by remember { mutableStateOf(false) }
                        val buildSheetMain = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Fabrika Üretim Kartı"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Zavod İstehsal Kartı"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Werks-Build-Sheet"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Заводская карта"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Factory Build Sheet"
                        }
                        val buildSheetSub = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Yağ / Akü Reçetesi"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yağ / Akü Resepti"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Fluid- / Batterierezept"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Спецификация масел и АКБ"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Fluid/Battery Recipe"
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.cardElevated)
                                .clickable { showBuildSheet = !showBuildSheet }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    Text(
                                        text = buildSheetMain,
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp
                                    )
                                    Text(
                                        text = buildSheetSub,
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        lineHeight = 12.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (showBuildSheet) strings.hideBtn else strings.showBtn,
                                    color = theme.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                            if (showBuildSheet) {
                                val recipeRows = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> listOf(
                                        "Üretim Fabrikası" to buildSheet.plantName,
                                        "Şanzıman" to buildSheet.gearboxSpec,
                                        "Motor Yağı" to buildSheet.engineOilSpec,
                                        "Şanzıman / xDrive Yağı" to buildSheet.transFluidSpec,
                                        "Akü Spesifikasyonu" to buildSheet.batterySpec
                                    )
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> listOf(
                                        "İstehsal Zavodu" to buildSheet.plantName,
                                        "Sürətlər Qutusu" to buildSheet.gearboxSpec,
                                        "Mühərrik Yağı" to buildSheet.engineOilSpec,
                                        "Transmissiya / xDrive Yağı" to buildSheet.transFluidSpec,
                                        "Akkumulyator" to buildSheet.batterySpec
                                    )
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> listOf(
                                        "Werk" to buildSheet.plantName,
                                        "Getriebe" to buildSheet.gearboxSpec,
                                        "Motoröl" to buildSheet.engineOilSpec,
                                        "Getriebeöl / xDrive" to buildSheet.transFluidSpec,
                                        "Batterie" to buildSheet.batterySpec
                                    )
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> listOf(
                                        "Завод сборки" to buildSheet.plantName,
                                        "Коробка передач" to buildSheet.gearboxSpec,
                                        "Моторное масло" to buildSheet.engineOilSpec,
                                        "Масло АКПП / xDrive" to buildSheet.transFluidSpec,
                                        "Аккумулятор" to buildSheet.batterySpec
                                    )
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> listOf(
                                        "Plant" to buildSheet.plantName,
                                        "Gearbox" to buildSheet.gearboxSpec,
                                        "Engine Oil" to buildSheet.engineOilSpec,
                                        "Trans / xDrive" to buildSheet.transFluidSpec,
                                        "Battery" to buildSheet.batterySpec
                                    )
                                }
                                recipeRows.forEach { (k, v) ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.card)
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = k,
                                            color = theme.textSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = v,
                                            color = theme.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                buildSheet.commonSibs.forEach { sib ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "•",
                                            color = com.punhanaghayev.bimmerpro.ui.theme.StatusAmber,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp
                                        )
                                        Text(
                                            text = sib,
                                            color = com.punhanaghayev.bimmerpro.ui.theme.StatusAmber,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // BimmerCode-style Vehicle Equipment (FA/VO) Overview
                        var showEquipment by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.cardElevated)
                                .clickable { showEquipment = !showEquipment }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.vehicleEquipmentLabel.format(profile.faOptions.size),
                                    color = theme.primaryBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (showEquipment) strings.hideBtn else strings.showBtn,
                                    color = theme.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showEquipment) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    profile.faOptions.forEach { opt ->
                                        val localizedOptDesc = com.punhanaghayev.bimmerpro.core.bmw.BmwFaOptionDictionary.lookup(opt.code, strings.language)
                                            ?: com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(opt.description, strings.language)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "•",
                                                color = theme.textPrimary,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "${opt.code} — $localizedOptDesc",
                                                color = theme.textPrimary,
                                                fontSize = 11.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    if (session.connectionPurpose == ConnectionPurpose.CODING) {
                                        Spacer(Modifier.height(4.dp))
                                        com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                                            text = strings.codeEquipmentBtn,
                                            icon = Icons.Default.Memory,
                                            onClick = { onNavigateToTab(2) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        profile.chassis.secureCodingNotice?.let { notice ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StatusAmber.copy(alpha = 0.14f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(notice, strings.language),
                                    color = StatusAmber,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (session.selectedAdapter.isSimulator) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.cardElevated)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = strings.simVoltageTestLabel.format(profile.batteryVoltage),
                                    color = theme.textSecondary,
                                    fontSize = 11.sp
                                )
                                Slider(
                                    value = profile.batteryVoltage.toFloat(),
                                    onValueChange = { onAdjustSimVoltage(((it * 10).toInt()) / 10.0) },
                                    valueRange = 11.4f..14.4f
                                )
                            }
                        }

                        // Seamless Diagnostics <-> Coding Mode Switcher while connected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.cardElevated)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                ConnectionPurpose.DIAGNOSTICS to strings.purposeDiagnosticsLabel,
                                ConnectionPurpose.CODING to strings.purposeCodingLabel
                            ).forEach { (purposeOpt, label) ->
                                val active = session.connectionPurpose == purposeOpt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) theme.primary else Color.Transparent)
                                        .clickable { if (!active) onSwitchPurpose(purposeOpt) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) Color.White else theme.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onDisconnect,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                            border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.disconnectBtn, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // Adapter or Simulator Selection Hub (hidden while connected; reappears on Disconnect)
        if (session.connectionState !is ConnectionState.Connected) {
            item {
                Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isSimulatorMode) strings.simulatorModeLabel else strings.connectionHubTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = theme.textPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = strings.connectionPurposeTitle,
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeSelectorCard(
                            title = strings.purposeDiagnosticsLabel,
                            subtitle = null,
                            icon = Icons.Default.Build,
                            selected = selectedPurpose == ConnectionPurpose.DIAGNOSTICS,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPurpose = ConnectionPurpose.DIAGNOSTICS }
                        )
                        ModeSelectorCard(
                            title = strings.purposeCodingLabel,
                            subtitle = null,
                            icon = Icons.Default.Memory,
                            selected = selectedPurpose == ConnectionPurpose.CODING,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPurpose = ConnectionPurpose.CODING }
                        )
                    }

                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                        label = strings.adapterDropdownLabel,
                        selectedLabel = strings.adapterTitle(activeAdapter),
                        supportingText = strings.adapterDesc(activeAdapter),
                        leadingIcon = when {
                            activeAdapter == AdapterType.VLINKER_BM_WIFI -> Icons.Default.Wifi
                            activeAdapter.isSimulator -> Icons.Default.DirectionsCar
                            else -> Icons.Default.Cable
                        },
                        items = activeChoices,
                        itemLabel = { strings.adapterTitle(it) },
                        onSelect = { adapter ->
                            if (isSimulatorMode) selectedSimulator = adapter else selectedPhysical = adapter
                        }
                    )

                    if (!isSimulatorMode) {
                        when (activeAdapter.transportKind) {
                            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.WIFI_ELM_STN -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(
                                        value = vlinkerHost,
                                        onValueChange = { vlinkerHost = it },
                                        label = "IP",
                                        showClearButton = false,
                                        modifier = Modifier.weight(0.65f)
                                    )
                                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(
                                        value = vlinkerPort,
                                        onValueChange = { vlinkerPort = it.filter { c -> c.isDigit() } },
                                        label = "Port",
                                        showClearButton = false,
                                        modifier = Modifier.weight(0.35f)
                                    )
                                }
                            }

                            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.ENET_TCP -> {
                                com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(
                                    value = enetHost,
                                    onValueChange = { enetHost = it },
                                    label = "Gateway IP (169.254.0.1)",
                                    showClearButton = false,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            else -> Unit
                        }

                        if (session.discoveredGateways.isNotEmpty() || session.discoveredBleDevices.isNotEmpty() || session.discoveredUsbDevices.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.cardElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(strings.discoveredDevicesTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                session.discoveredGateways.forEach { gw ->
                                    Text(
                                        text = "• ENET Gateway: ${gw.ipAddress} ${gw.vin?.let { "($it)" } ?: ""}",
                                        color = theme.textPrimary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            enetHost = gw.ipAddress
                                            selectedPhysical = AdapterType.ENET_WIFI
                                        }
                                    )
                                }
                                session.discoveredBleDevices.forEach { ble ->
                                    val active = session.selectedBleAddress == ble.address
                                    Text(
                                        text = "• BLE: ${ble.name} (${ble.address}) ${if (active) "[OK]" else ""}",
                                        color = if (active) StatusGreen else theme.textPrimary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            onSelectBleDevice(ble.address)
                                            selectedPhysical = AdapterType.BLE_OBD
                                        }
                                    )
                                }
                                session.discoveredUsbDevices.forEach { usb ->
                                    Text(
                                        text = "• USB: ${usb.productName} (VID:0x%04X)".format(usb.vendorId),
                                        color = theme.textPrimary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable { selectedPhysical = AdapterType.USB_KDCAN }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onScanHardware,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, theme.primaryBright.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.scanHardwareBtn,
                                fontSize = 13.sp,
                                color = theme.primaryBright,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (session.connectionState is ConnectionState.Error) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StatusRed.copy(alpha = 0.14f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StatusRed)
                            Spacer(Modifier.width(8.dp))
                            Text(session.connectionState.message, color = StatusRed, fontSize = 12.sp)
                        }
                    }

                    val isConnecting = session.connectionState is ConnectionState.Connecting
                    Button(
                        onClick = {
                            when (activeAdapter.transportKind) {
                                com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.WIFI_ELM_STN -> onConnect(
                                    activeAdapter,
                                    vlinkerHost.trim(),
                                    vlinkerPort.toIntOrNull() ?: TcpElmStnTransportAdapter.DEFAULT_VLINKER_PORT,
                                    selectedPurpose
                                )
                                com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.ENET_TCP -> onConnect(
                                    activeAdapter,
                                    enetHost.trim(),
                                    TcpEnetTransportAdapter.DEFAULT_HSFZ_PORT,
                                    selectedPurpose
                                )
                                else -> onConnect(activeAdapter, "", null, selectedPurpose)
                            }
                        },
                        enabled = !isConnecting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                    ) {
                        if (isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(strings.connectingText, maxLines = 1, softWrap = false)
                        } else {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isSimulatorMode) strings.startSimulatorBtn else strings.connectVehicleBtn,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
            }
        }

        // Adapter Health & Latency Diagnostics Card (Sprint A)
        if (session.connectionState is ConnectionState.Connected) {
            item {
                val report = session.adapterHealthReport
                val healthTitle = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Adapter Health & Latency Test"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Adapter Sağlamlığı və Gecikmə Testi"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Диагностика адаптера и задержка"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Adaptör Sağlık & Gecikme Testi"
                }
                val runTestBtn = when (strings.language) {
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Run 5x Ping & Latency Test"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "5x Ping və Gecikmə Testini Başlat"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Запустить 5x Ping тест"
                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "5x Ping & Gecikme Testi Başlat"
                }
                val gradeColor = when (report?.grade) {
                    com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.EXCELLENT -> StatusGreen
                    com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.GOOD -> theme.primaryBright
                    com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.UNSTABLE -> StatusAmber
                    com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.CRITICAL -> StatusRed
                    null -> theme.outline
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = BorderStroke(1.dp, gradeColor.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(healthTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 13.sp)
                            if (report != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(gradeColor.copy(alpha = 0.18f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(report.grade.name, color = gradeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, softWrap = false)
                                }
                            }
                        }

                        if (report != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VehicleStatChip(label = "Avg RTT", value = "${report.avgLatencyMs} ms", modifier = Modifier.weight(1f))
                                VehicleStatChip(label = "Min / Max", value = "${report.minLatencyMs}/${report.maxLatencyMs} ms", modifier = Modifier.weight(1f))
                                VehicleStatChip(label = "Loss", value = "${report.packetLossPercent}%", modifier = Modifier.weight(1f))
                            }
                            Text(
                                text = report.localizedSummary(strings.language),
                                color = gradeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Auto-Tuner: ${report.targetLiveFpsHz} Hz FPS • ATST${report.recommendedAtstHex}",
                                    color = theme.primaryBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = report.recommendedStpxProfile,
                                    color = theme.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton(
                            text = runTestBtn,
                            icon = Icons.Default.Wifi,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRunAdapterHealthCheck
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelectorCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val theme = LocalThemeStyle.current
    Card(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) theme.primary.copy(alpha = 0.22f) else theme.card
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) theme.primaryBright else theme.outline
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) theme.primaryBright else theme.textSecondary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = title,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = theme.textSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GarageHeroHeader(connectionState: ConnectionState) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BmwRoundelLogo(size = 54.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BMW Expert PRO",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = theme.textPrimary
                    )
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                    Text(
                        text = strings.heroSubtitleLine2,
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    val (statusText, statusColor) = when (connectionState) {
                        is ConnectionState.Connected -> connectionState.endpoint to StatusGreen
                        is ConnectionState.Connecting -> strings.connectingText to StatusAmber
                        is ConnectionState.Error -> "Error" to StatusRed
                        ConnectionState.Disconnected -> strings.disconnectedHint to theme.textSecondary
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(text = statusText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            MSportAccentStrip()
        }
    }
}

@Composable
private fun VehicleStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    val theme = LocalThemeStyle.current
    Column(modifier = modifier.padding(vertical = 2.dp)) {
        Text(text = label, color = theme.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = value, color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    badge: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val theme = LocalThemeStyle.current
    Column(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            color = theme.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (!badge.isNullOrBlank()) {
            Text(badge, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1)
        }
    }
}
