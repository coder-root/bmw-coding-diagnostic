package com.punhanaghayev.bimmerpro.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.EcuAddress
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.ConnectionState
import com.punhanaghayev.bimmerpro.core.report.PdfExpertiseGenerator
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.GuidedTestPlanDialog
import com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode

private val GlobalBg = Color(0xFF0A0A0C)
private val GlobalCard = Color(0xFF141519)
private val GlobalCardElevated = Color(0xFF1C1E24)
private val GlobalBorder = Color(0xFF252730)
private val GlobalYellow = Color(0xFFFBBF24)
private val GlobalGreen = Color(0xFF22C55E)
private val GlobalBlue = Color(0xFF3B82F6)
private val GlobalRed = Color(0xFFEF4444)
private val GlobalTextPrimary = Color(0xFFF8FAFC)
private val GlobalTextMuted = Color(0xFF94A3B8)

enum class GlobalSubRoute {
    GARAGE,
    CODING,
    LIVE,
    SERVICE,
    SETTINGS,
    PERFORMANCE,
    SAVED_VEHICLES,
    PACKET_INSPECTOR,
    TOPOLOGY_SENSORS
}

@Composable
fun GlobalDesignShell(
    session: BimmerSessionState,
    snackbarHostState: SnackbarHostState,
    onRunScan: (Set<Int>?) -> Unit,
    onClearAllDtcs: () -> Unit,
    onSwitchDesignMode: (AppDesignMode) -> Unit,
    onOpenSubRoute: (GlobalSubRoute) -> Unit,
    activeSubRoute: GlobalSubRoute?,
    onCloseSubRoute: () -> Unit,
    subRouteContent: @Composable () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = strings.language
    val context = LocalContext.current
    val profile = session.vehicleProfile
    val isConnected = session.connectionState is ConnectionState.Connected
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeTestPlanDtc by remember { mutableStateOf<DtcFault?>(null) }

    activeTestPlanDtc?.let { dtc ->
        GuidedTestPlanDialog(
            dtc = dtc,
            onDismiss = { activeTestPlanDtc = null }
        )
    }

    val navLabels = when (lang) {
        AppLanguage.TR -> listOf("Ana Sayfa", "Araç", "Arızalar", "Daha Fazla")
        AppLanguage.AZ -> listOf("Əsas", "Avtomobil", "Xətalar", "Daha Çox")
        AppLanguage.DE -> listOf("Start", "Fahrzeug", "Fehler", "Mehr")
        AppLanguage.RU -> listOf("Главная", "Авто", "Ошибки", "Ещё")
        AppLanguage.EN -> listOf("Home", "Vehicle", "Faults", "More")
    }

    if (activeSubRoute != null) {
        val routeTitle = when (activeSubRoute) {
            GlobalSubRoute.GARAGE -> strings.tabGarage
            GlobalSubRoute.CODING -> strings.tabCoding
            GlobalSubRoute.LIVE -> strings.tabLive
            GlobalSubRoute.SERVICE -> strings.tabService
            GlobalSubRoute.SETTINGS -> strings.tabDeveloper
            GlobalSubRoute.PERFORMANCE -> "Performance & Dyno"
            GlobalSubRoute.SAVED_VEHICLES -> "Saved Vehicles (CRM)"
            GlobalSubRoute.PACKET_INSPECTOR -> "CAN / UDS Inspector"
            GlobalSubRoute.TOPOLOGY_SENSORS -> "ECU Map & Sensors"
        }
        Scaffold(
            containerColor = GlobalBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlobalCard)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCloseSubRoute) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GlobalTextPrimary)
                    }
                    Text(routeTitle, color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                subRouteContent()
            }
        }
        return
    }

    Scaffold(
        containerColor = GlobalBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0E0F13)) {
                val icons = listOf(Icons.Default.Home, Icons.Default.DirectionsCar, Icons.Default.Notifications, Icons.Default.Menu)
                icons.forEachIndexed { idx, icon ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = {
                            Box {
                                Icon(icon, contentDescription = navLabels[idx])
                                if (idx == 2 && session.dtcs.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(GlobalRed)
                                    )
                                }
                            }
                        },
                        label = {
                            Text(
                                text = navLabels[idx],
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GlobalTextPrimary,
                            selectedTextColor = GlobalTextPrimary,
                            indicatorColor = GlobalCardElevated,
                            unselectedIconColor = GlobalTextMuted,
                            unselectedTextColor = GlobalTextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> GlobalHomeTab(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                session = session,
                isConnected = isConnected,
                lang = lang,
                onConnectClick = { onOpenSubRoute(GlobalSubRoute.GARAGE) },
                onScanClick = { onRunScan(null) },
                onClearDtcs = onClearAllDtcs,
                onOpenFaults = { selectedTab = 2 },
                onOpenCoding = { onOpenSubRoute(GlobalSubRoute.CODING) },
                onOpenLive = { onOpenSubRoute(GlobalSubRoute.LIVE) },
                onOpenService = { onOpenSubRoute(GlobalSubRoute.SERVICE) }
            )

            1 -> GlobalVehicleTab(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                session = session,
                lang = lang,
                onOpenSubRoute = onOpenSubRoute,
                onExportPdf = {
                    val p = profile ?: return@GlobalVehicleTab
                    val res = PdfExpertiseGenerator.generateAndSave(context, p, session.ecus, session.dtcs)
                    res.onSuccess { out ->
                        Toast.makeText(context, "PDF Saved: ${out.displayPath}", Toast.LENGTH_LONG).show()
                        out.shareUri?.let { PdfExpertiseGenerator.sharePdf(context, it, p.vin) }
                    }
                }
            )

            2 -> GlobalFaultsTab(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                session = session,
                lang = lang,
                onSelectDtc = { activeTestPlanDtc = it },
                onClearAll = onClearAllDtcs
            )

            3 -> GlobalMoreTab(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                session = session,
                lang = lang,
                onSwitchDesignMode = onSwitchDesignMode,
                onOpenSubRoute = onOpenSubRoute
            )
        }
    }
}

@Composable
private fun GlobalHeaderBar(
    session: BimmerSessionState,
    isConnected: Boolean,
    onConnectClick: () -> Unit
) {
    val profile = session.vehicleProfile
    val healthScore = session.offlineReport?.overallScore ?: (100 - session.dtcs.size * 6).coerceIn(25, 100)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.clickable { onConnectClick() }
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isConnected) GlobalGreen else GlobalYellow)
            )
            Text(
                text = if (isConnected) "Connected • ${session.selectedAdapter.displayName}" else "Tap to Connect Adapter",
                color = GlobalTextMuted,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = profile?.modelDisplayName ?: "BMW Expert PRO",
                color = GlobalTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlobalPillBadge(icon = Icons.Default.Favorite, text = "$healthScore", tint = GlobalTextPrimary)
                GlobalPillBadge(
                    icon = Icons.Default.Speed,
                    text = profile?.let { "%.1fV".format(it.batteryVoltage) } ?: "--",
                    tint = GlobalGreen
                )
            }
        }
    }
}

@Composable
private fun GlobalPillBadge(icon: ImageVector, text: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GlobalCardElevated)
            .border(1.dp, GlobalBorder, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Text(text, color = GlobalTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GlobalHomeTab(
    modifier: Modifier,
    session: BimmerSessionState,
    isConnected: Boolean,
    lang: AppLanguage,
    onConnectClick: () -> Unit,
    onScanClick: () -> Unit,
    onClearDtcs: () -> Unit,
    onOpenFaults: () -> Unit,
    onOpenCoding: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenService: () -> Unit
) {
    val engineFaults = session.dtcs.count { it.ecuAddress == EcuAddress.DME_DDE || it.ecuAddress == EcuAddress.EGS }
    val absFaults = session.dtcs.count { it.ecuAddress == EcuAddress.DSC }
    val airbagFaults = session.dtcs.count { it.ecuAddress == 0x01 || it.ecuName.contains("ACSM", true) }
    val epsFaults = session.dtcs.count { it.ecuAddress == 0x30 || it.ecuName.contains("EPS", true) }
    val otherFaults = (session.dtcs.size - engineFaults - absFaults - airbagFaults - epsFaults).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlobalHeaderBar(session = session, isConnected = isConnected, onConnectClick = onConnectClick)
        }

        // 5 Circular Subsystem Status Icons
        item {
            val subsystems = listOf(
                Triple(Icons.Default.Build, engineFaults, "DME"),
                Triple(Icons.Default.Speed, absFaults, "ABS"),
                Triple(Icons.Default.Security, airbagFaults, "SRS"),
                Triple(Icons.Default.DirectionsCar, epsFaults, "EPS"),
                Triple(Icons.Default.Warning, otherFaults, "SYS")
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                subsystems.forEach { (icon, count, label) ->
                    val hasFault = count > 0
                    Box(contentAlignment = Alignment.TopEnd) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { if (hasFault) onOpenFaults() else onScanClick() }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (hasFault) GlobalYellow.copy(alpha = 0.16f) else GlobalCardElevated)
                                    .border(1.dp, if (hasFault) GlobalYellow.copy(alpha = 0.7f) else GlobalBorder, CircleShape)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (hasFault) GlobalYellow else GlobalTextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(label, color = GlobalTextMuted, fontSize = 10.sp)
                        }
                        if (hasFault) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(GlobalYellow)
                            ) {
                                Text("$count", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }

        // Scan / Faults Summary Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (session.isScanning) {
                        val pct = (session.scanProgress * 100).toInt().coerceIn(0, 100)
                        Button(
                            onClick = {},
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlobalYellow, contentColor = Color.Black)
                        ) {
                            Text("Scanning... $pct%", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        LinearProgressIndicator(
                            progress = { session.scanProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = GlobalYellow,
                            trackColor = GlobalCardElevated
                        )
                    } else {
                        val faultCount = session.dtcs.size
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (faultCount > 0) onOpenFaults() else onScanClick() },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (faultCount > 0) "$faultCount faults found" else "No faults detected",
                                    color = if (faultCount > 0) GlobalYellow else GlobalGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = if (faultCount > 0) "Tap to see all detected faults" else "Tap Rescan to run full ECU check",
                                    color = GlobalTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onClearDtcs,
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GlobalCardElevated, contentColor = GlobalTextPrimary)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clear", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = onScanClick,
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GlobalCardElevated, contentColor = GlobalTextPrimary)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Rescan", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // One-Click Apps Carousel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenCoding() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = GlobalTextMuted, modifier = Modifier.size(18.dp))
                            Text("One-Click Apps", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
                    }
                    val quickApps = listOf(
                        "Apple CarPlay Fullscreen" to "HU_NBT2",
                        "M-Sport Cluster Logo" to "KOMBI",
                        "Video in Motion (VIM)" to "HU_NBT",
                        "Auto Start-Stop Memory" to "FEM / BDC",
                        "Digital Speedometer" to "KOMBI"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(quickApps) { (title, ecu) ->
                            Column(
                                modifier = Modifier
                                    .width(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2438), GlobalCardElevated)))
                                    .border(1.dp, GlobalBorder, RoundedCornerShape(12.dp))
                                    .clickable { onOpenCoding() }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Memory, contentDescription = null, tint = GlobalBlue, modifier = Modifier.size(22.dp))
                                Text(title, color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(ecu, color = GlobalTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }

        // Maintenance Reminders (CBS)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBorder),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.clickable { onOpenService() }
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Maintenance reminders", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlobalCardElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${session.vehicleProfile?.modelDisplayName ?: "BMW"} Engine Oil & CBS",
                            color = GlobalTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text("All good • Next service in ~6,400 km", color = GlobalGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        LinearProgressIndicator(
                            progress = { 0.72f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = GlobalGreen,
                            trackColor = GlobalBg
                        )
                    }
                }
            }
        }

        // Live Telemetry & Car Alerts Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalYellow.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.clickable { onOpenLive() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Live Data & Telemetry", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = "Monitor RPM, Boost, Coolant, VANOS & CAN-Bus in real time.",
                            color = GlobalTextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GlobalYellow.copy(alpha = 0.16f))
                            .border(1.dp, GlobalYellow, CircleShape)
                    ) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = GlobalYellow)
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalVehicleTab(
    modifier: Modifier,
    session: BimmerSessionState,
    lang: AppLanguage,
    onOpenSubRoute: (GlobalSubRoute) -> Unit,
    onExportPdf: () -> Unit
) {
    val context = LocalContext.current
    val profile = session.vehicleProfile
    val copyText: (String, String) -> Unit = { label, value ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, "$label copied: $value", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlobalHeaderBar(session = session, isConnected = session.connectionState is ConnectionState.Connected, onConnectClick = { onOpenSubRoute(GlobalSubRoute.GARAGE) })
        }

        // Vehicle Details Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Vehicle details", color = GlobalTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    val rows = listOf(
                        "Make & model" to (profile?.modelDisplayName ?: "Not connected"),
                        "VIN" to (profile?.vin ?: "--"),
                        "Mileage" to (profile?.let { "%,d km".format(it.odometerKm) } ?: "--"),
                        "Production year" to (profile?.productionYear?.toString() ?: "--"),
                        "I-Level" to (profile?.iLevel ?: "--")
                    )
                    rows.forEachIndexed { idx, (k, v) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { copyText(k, v) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(k, color = GlobalTextMuted, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(v, color = GlobalTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = if (k == "VIN") FontFamily.Monospace else FontFamily.Default)
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GlobalTextMuted, modifier = Modifier.size(14.dp))
                            }
                        }
                        if (idx < rows.lastIndex) HorizontalDivider(color = GlobalBorder.copy(alpha = 0.6f))
                    }
                }
            }
        }

        // Digital Odometer Display
        item {
            val kmStr = (profile?.odometerKm ?: 0).toString().padStart(7, '0')
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Odometer", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(profile?.chassis?.code ?: "BMW", color = GlobalGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        kmStr.forEach { digit ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlobalCardElevated)
                                    .border(1.dp, GlobalBorder, RoundedCornerShape(8.dp))
                            ) {
                                Text(digit.toString(), color = GlobalTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }

        // Tools and Diagnostics 2x2 Grid
        item {
            Text("Tools and diagnostics", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Code, "Apps / Coding") { onOpenSubRoute(GlobalSubRoute.CODING) }
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Memory, "Control units (${session.ecus.size})") { onOpenSubRoute(GlobalSubRoute.TOPOLOGY_SENSORS) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Speed, "Live Data") { onOpenSubRoute(GlobalSubRoute.LIVE) }
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Build, "Service & Resets") { onOpenSubRoute(GlobalSubRoute.SERVICE) }
                }
            }
        }

        // Car Inspection 2x2 Grid
        item {
            Text("Car inspection", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.PictureAsPdf, "Expertise PDF", onClick = onExportPdf)
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Sensors, "Sensor Catalog") { onOpenSubRoute(GlobalSubRoute.TOPOLOGY_SENSORS) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.Speed, "Performance & Dyno") { onOpenSubRoute(GlobalSubRoute.PERFORMANCE) }
                    GlobalFeatureTile(Modifier.weight(1f), Icons.Default.DirectionsCar, "Garage & Adapter") { onOpenSubRoute(GlobalSubRoute.GARAGE) }
                }
            }
        }
    }
}

@Composable
private fun GlobalFeatureTile(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF141E30), GlobalCard)))
            .border(1.dp, GlobalBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, contentDescription = title, tint = GlobalBlue, modifier = Modifier.size(24.dp))
        Text(title, color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun GlobalFaultsTab(
    modifier: Modifier,
    session: BimmerSessionState,
    lang: AppLanguage,
    onSelectDtc: (DtcFault) -> Unit,
    onClearAll: () -> Unit
) {
    val highCount = session.dtcs.count { it.severity == DtcSeverity.CRITICAL }
    val medCount = session.dtcs.count { it.severity == DtcSeverity.WARNING }
    val lowCount = session.dtcs.count { it.severity == DtcSeverity.INFO || it.severity == DtcSeverity.SHADOW }
    val grouped = remember(session.dtcs) { session.dtcs.groupBy { it.ecuName } }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GlobalCard),
                    border = BorderStroke(1.dp, GlobalBorder),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Faults summary", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = if (highCount == 0) "We've found 0 high severity faults!" else "$highCount high severity faults require attention!",
                            color = GlobalTextMuted,
                            fontSize = 13.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (highCount > 0) {
                                Text(" $highCount High-risk ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(GlobalRed).padding(horizontal = 6.dp, vertical = 3.dp))
                            }
                            Text(" $medCount Medium-risk ", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(GlobalYellow).padding(horizontal = 6.dp, vertical = 3.dp))
                            Text(" $lowCount Low-risk ", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFCBD5E1)).padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            if (grouped.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GlobalCard),
                        border = BorderStroke(1.dp, GlobalGreen.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GlobalGreen)
                            Text("No fault codes stored across scanned ECUs.", color = GlobalGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                grouped.forEach { (ecuName, dtcs) ->
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GlobalCard),
                            border = BorderStroke(1.dp, GlobalBorder),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(GlobalCardElevated)
                                    ) {
                                        Icon(Icons.Default.Memory, contentDescription = null, tint = GlobalYellow)
                                    }
                                    Column {
                                        Text(ecuName, color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("Faults: ${dtcs.size} • ID: 0x%02X".format(dtcs.first().ecuAddress), color = GlobalTextMuted, fontSize = 12.sp)
                                    }
                                }
                                dtcs.forEach { d ->
                                    val barColor = if (d.severity == DtcSeverity.CRITICAL) GlobalRed else GlobalYellow
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GlobalCardElevated)
                                            .clickable { onSelectDtc(d) }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.width(3.dp).height(34.dp).clip(RoundedCornerShape(2.dp)).background(barColor))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(d.code, color = GlobalYellow, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                            Text(GlobalTextLocalizer.localize(d.title, lang), color = GlobalTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (session.dtcs.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(GlobalBg.copy(alpha = 0.92f))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onClearAll,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = GlobalCardElevated, contentColor = GlobalTextPrimary)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(GlobalGreen)
                    ) {
                        Text("»", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("Clear all", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun GlobalMoreTab(
    modifier: Modifier,
    session: BimmerSessionState,
    lang: AppLanguage,
    onSwitchDesignMode: (AppDesignMode) -> Unit,
    onOpenSubRoute: (GlobalSubRoute) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "More",
                color = GlobalTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        // Design Switcher Banner (Switch back to Design BMW anytime)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GlobalCard),
                border = BorderStroke(1.dp, GlobalBlue.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.clickable { onSwitchDesignMode(AppDesignMode.DESIGN_BMW) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = GlobalBlue)
                        Column {
                            Text("Active: Design Global", color = GlobalTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Tap to switch back to Design BMW", color = GlobalBlue, fontSize = 11.sp)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
                }
            }
        }

        val menuItems = listOf(
            Triple(Icons.Default.DirectionsCar, "Device (${session.selectedAdapter.displayName})") { onOpenSubRoute(GlobalSubRoute.GARAGE) },
            Triple(Icons.Default.Settings, "Settings & Design") { onOpenSubRoute(GlobalSubRoute.SETTINGS) },
            Triple(Icons.Default.Memory, "Saved Vehicles (CRM)") { onOpenSubRoute(GlobalSubRoute.SAVED_VEHICLES) },
            Triple(Icons.Default.SystemUpdate, "CAN / UDS Packet Inspector") { onOpenSubRoute(GlobalSubRoute.PACKET_INSPECTOR) },
            Triple(Icons.Default.Sensors, "ECU Topology & Sensor Catalog") { onOpenSubRoute(GlobalSubRoute.TOPOLOGY_SENSORS) },
            Triple(Icons.Default.Speed, "Performance & Virtual Dyno") { onOpenSubRoute(GlobalSubRoute.PERFORMANCE) }
        )

        items(menuItems) { (icon, title, action) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlobalCard)
                    .border(1.dp, GlobalBorder, RoundedCornerShape(14.dp))
                    .clickable { action() }
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(icon, contentDescription = title, tint = GlobalTextMuted, modifier = Modifier.size(20.dp))
                    Text(title, color = GlobalTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlobalTextMuted)
            }
        }
    }
}
