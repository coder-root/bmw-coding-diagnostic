package com.punhanaghayev.bimmerpro

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import com.punhanaghayev.bimmerpro.ui.theme.idriveFocusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.AppLocalization
import com.punhanaghayev.bimmerpro.core.i18n.AppStrings
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.AdapterType
import com.punhanaghayev.bimmerpro.core.protocol.ConnectionState
import com.punhanaghayev.bimmerpro.core.protocol.HardwarePermissionHelper
import com.punhanaghayev.bimmerpro.core.update.OtaCheckState
import com.punhanaghayev.bimmerpro.data.ActiveOperationState
import com.punhanaghayev.bimmerpro.data.ConnectionPurpose
import com.punhanaghayev.bimmerpro.ui.BimmerViewModel
import com.punhanaghayev.bimmerpro.ui.UiEvent
import com.punhanaghayev.bimmerpro.ui.components.BmwRoundelLogo
import com.punhanaghayev.bimmerpro.ui.components.MSportAccentStrip
import com.punhanaghayev.bimmerpro.ui.screens.CodingScreen
import com.punhanaghayev.bimmerpro.ui.screens.DeveloperInfoScreen
import com.punhanaghayev.bimmerpro.ui.screens.DeveloperScreen
import com.punhanaghayev.bimmerpro.ui.screens.DiagnosticsScreen
import com.punhanaghayev.bimmerpro.ui.screens.GarageScreen
import com.punhanaghayev.bimmerpro.ui.screens.LiveScreen
import com.punhanaghayev.bimmerpro.ui.screens.PacketInspectorScreen
import com.punhanaghayev.bimmerpro.ui.screens.PerformanceDynoScreen
import com.punhanaghayev.bimmerpro.ui.screens.SavedVehiclesScreen
import com.punhanaghayev.bimmerpro.ui.screens.ServiceScreen
import com.punhanaghayev.bimmerpro.ui.screens.UpdatesAndReleasesScreen
import com.punhanaghayev.bimmerpro.ui.theme.AppThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.BimmerProTheme
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlinx.coroutines.launch

enum class BimmerTab(val icon: ImageVector) {
    GARAGE(Icons.Default.DirectionsCar),
    DIAGNOSTICS(Icons.Default.Build),
    CODING(Icons.Default.Memory),
    LIVE(Icons.Default.Speed),
    SERVICE(Icons.Default.Tune),
    DEVELOPER(Icons.Default.Settings);

    fun iconFor(pack: com.punhanaghayev.bimmerpro.ui.theme.AppIconPack): ImageVector = when (pack) {
        com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.CLASSIC_OUTLINED -> when (this) {
            GARAGE -> Icons.Outlined.DirectionsCar
            DIAGNOSTICS -> Icons.Outlined.Build
            CODING -> Icons.Outlined.Memory
            LIVE -> Icons.Outlined.Speed
            SERVICE -> Icons.Outlined.Tune
            DEVELOPER -> Icons.Outlined.Settings
        }
        com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.COLORFUL_ICONS -> icon
        com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.MINIMAL_ROUNDED -> when (this) {
            GARAGE -> Icons.Rounded.DirectionsCar
            DIAGNOSTICS -> Icons.Rounded.Build
            CODING -> Icons.Rounded.Memory
            LIVE -> Icons.Rounded.Speed
            SERVICE -> Icons.Rounded.Tune
            DEVELOPER -> Icons.Rounded.Settings
        }
    }

    fun colorFor(pack: com.punhanaghayev.bimmerpro.ui.theme.AppIconPack): Color? =
        if (pack == com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.COLORFUL_ICONS) {
            when (this) {
                GARAGE -> Color(0xFF38BDF8)
                DIAGNOSTICS -> Color(0xFFF59E0B)
                CODING -> Color(0xFFA855F7)
                LIVE -> Color(0xFF10B981)
                SERVICE -> Color(0xFFEF4444)
                DEVELOPER -> Color(0xFF06B6D4)
            }
        } else null

    fun label(strings: AppStrings): String = when (this) {
        GARAGE -> strings.tabGarage
        DIAGNOSTICS -> strings.tabDiagnostics
        CODING -> strings.tabCoding
        LIVE -> strings.tabLive
        SERVICE -> strings.tabService
        DEVELOPER -> strings.tabDeveloper
    }
}

private enum class OverlayRoute {
    SAVED_VEHICLES,
    PACKET_INSPECTOR,
    SUPPORTED_BMW,
    WORKSHOP_BRANDING,
    PERFORMANCE_DYNO,
    M_COCKPIT_HUD,
    TRANSMISSION,
    BATTERY_ENERGY,
    ENGINE_HEALTH,
    SOUND_EXHAUST,
    UPDATES_RELEASES,
    DEVELOPER_INFO,
    SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(
    viewModel: BimmerViewModel = viewModel()
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val isLiveRunning by viewModel.isLiveStreamRunning.collectAsStateWithLifecycle()
    val isLiveRefreshing by viewModel.isLiveRefreshing.collectAsStateWithLifecycle()
    val otaState by viewModel.otaState.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val themeStyle by viewModel.themeStyle.collectAsStateWithLifecycle()
    val workshopProfile by viewModel.workshopProfile.collectAsStateWithLifecycle()
    val isLanguageConfirmed by viewModel.isLanguageConfirmed.collectAsStateWithLifecycle()
    val isDisclaimerAccepted by viewModel.isDisclaimerAccepted.collectAsStateWithLifecycle()
    val otaPromptDismissed by viewModel.otaPromptDismissed.collectAsStateWithLifecycle()
    val strings = remember(appLanguage) { AppLocalization.stringsFor(appLanguage) }
    val navCtx = androidx.compose.ui.platform.LocalContext.current
    var defaultPanelsExpanded by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.PanelDefaultStorage.load(navCtx))
    }

    val isConnected = session.vehicleProfile != null && session.connectionState is ConnectionState.Connected
    val visibleTabs = remember(isConnected, session.connectionPurpose) {
        if (!isConnected) {
            listOf(BimmerTab.GARAGE)
        } else if (session.connectionPurpose == ConnectionPurpose.CODING) {
            listOf(BimmerTab.GARAGE, BimmerTab.CODING)
        } else {
            listOf(BimmerTab.GARAGE, BimmerTab.DIAGNOSTICS, BimmerTab.LIVE, BimmerTab.SERVICE)
        }
    }

    val availableLiveChannels = remember(session.engineDidProfile, session.discoveredDidOverrides) {
        viewModel.availableLiveChannels()
    }
    var activeTab by remember { mutableStateOf(BimmerTab.GARAGE) }
    var activeOverlay by remember { mutableStateOf<OverlayRoute?>(null) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var layoutStyle by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStorage.load(context))
    }
    var designMode by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.AppDesignStorage.load(context))
    }
    var iconPack by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.AppIconPackStorage.load(context))
    }
    var userLevel by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.AppUserLevelStorage.load(context))
    }
    var idriveControlEnabled by remember {
        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.isIdriveControlEnabled(context))
    }
    var globalSubRoute by remember {
        mutableStateOf<com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute?>(null)
    }

    // Keep activeTab valid when visibleTabs changes (e.g. on disconnect or purpose change)
    LaunchedEffect(visibleTabs) {
        if (activeTab !in visibleTabs) {
            activeTab = BimmerTab.GARAGE
        }
    }

    // Auto-close Performance & Dyno / M-Cockpit HUD overlays if disconnected or switched to Coding mode
    LaunchedEffect(isConnected, session.connectionPurpose) {
        if ((activeOverlay == OverlayRoute.PERFORMANCE_DYNO || activeOverlay == OverlayRoute.M_COCKPIT_HUD) &&
            (!isConnected || session.connectionPurpose != ConnectionPurpose.DIAGNOSTICS)
        ) {
            activeOverlay = null
        }
    }

    // CAN Bus Collision Guard: Auto-pause live PID polling when leaving Live / Performance / HUD screens
    LaunchedEffect(activeTab, activeOverlay, isLiveRunning) {
        val onLiveSurface = activeTab == BimmerTab.LIVE ||
            activeOverlay == OverlayRoute.PERFORMANCE_DYNO ||
            activeOverlay == OverlayRoute.M_COCKPIT_HUD
        if (isLiveRunning && !onLiveSurface) {
            viewModel.stopLiveTelemetry()
        }
    }

    // Automatic silent OTA check on startup once onboarding dialogs are done
    LaunchedEffect(isLanguageConfirmed, isDisclaimerAccepted) {
        if (isLanguageConfirmed && isDisclaimerAccepted) {
            viewModel.checkForOtaUpdates(silent = true)
            if (com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.isAutoCockpitEnabled(context) &&
                session.connectionState is ConnectionState.Disconnected
            ) {
                viewModel.connect(
                    adapterType = AdapterType.VLINKER_BM_WIFI,
                    customHost = com.punhanaghayev.bimmerpro.core.protocol.TcpElmStnTransportAdapter.DEFAULT_VLINKER_HOST,
                    customPort = com.punhanaghayev.bimmerpro.core.protocol.TcpElmStnTransportAdapter.DEFAULT_VLINKER_PORT,
                    purpose = ConnectionPurpose.DIAGNOSTICS
                )
                activeTab = BimmerTab.LIVE
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.OpenBmwExpertDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text != null) viewModel.importBackupsJson(text)
        }
    }

    val importTraceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text != null) viewModel.connectWithTraceReplay(text)
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.scanHardware()
    }

    val snackbarScope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(Unit) {
        var snackbarDismissJob: kotlinx.coroutines.Job? = null
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> {
                    val localizedMsg = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(
                        event.message,
                        viewModel.appLanguage.value
                    )
                    snackbarDismissJob?.cancel()
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val durMs = context.getSharedPreferences("bimmer_pro_settings", android.content.Context.MODE_PRIVATE)
                        .getInt("banner_duration_sec", 5).coerceIn(2, 15) * 1000L
                    snackbarDismissJob = snackbarScope.launch {
                        val showJob = snackbarScope.launch {
                            snackbarHostState.showSnackbar(
                                message = localizedMsg,
                                duration = androidx.compose.material3.SnackbarDuration.Indefinite
                            )
                        }
                        kotlinx.coroutines.delay(durMs)
                        snackbarHostState.currentSnackbarData?.dismiss()
                        showJob.cancel()
                    }
                }
                is UiEvent.ShareFile -> {
                    runCatching {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            event.file
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = event.mimeType
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, "BMW Expert PRO: ${event.file.name}")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, event.chooserTitle))
                    }.onFailure { err ->
                        snackbarHostState.showSnackbar("Saved: ${event.file.name} (${err.message ?: ""})")
                    }
                }
                is UiEvent.InstallApk -> {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                        !context.packageManager.canRequestPackageInstalls()
                    ) {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    android.net.Uri.parse("package:${context.packageName}")
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                        snackbarHostState.showSnackbar("Enable 'Install unknown apps' for BMW Expert PRO, then tap Update again.")
                    } else {
                        val apkUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            event.apkFile
                        )
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(apkUri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(installIntent)
                        }.onFailure {
                            snackbarHostState.showSnackbar(event.apkFile.name)
                        }
                    }
                }
            }
        }
    }

    BimmerProTheme(
        themeStyle = if (designMode == com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode.DESIGN_GLOBAL) {
            AppThemeStyle.GLOBAL_OLED
        } else {
            themeStyle
        },
        layoutStyle = layoutStyle
    ) {
        val theme = LocalThemeStyle.current
        val deviceLayoutClass = com.punhanaghayev.bimmerpro.ui.theme.rememberDeviceLayoutClass()
        var dateTimeSettings by remember {
            mutableStateOf(com.punhanaghayev.bimmerpro.core.i18n.DateTimeSettingsStorage.load(context))
        }
        CompositionLocalProvider(
            LocalAppStrings provides strings,
            com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded provides defaultPanelsExpanded,
            com.punhanaghayev.bimmerpro.ui.theme.LocalAppDesignMode provides designMode,
            com.punhanaghayev.bimmerpro.ui.theme.LocalAppIconPack provides iconPack,
            com.punhanaghayev.bimmerpro.ui.theme.LocalAppUserLevel provides userLevel,
            com.punhanaghayev.bimmerpro.ui.theme.LocalDeviceLayoutClass provides deviceLayoutClass,
            com.punhanaghayev.bimmerpro.ui.theme.LocalIdriveControlEnabled provides idriveControlEnabled,
            com.punhanaghayev.bimmerpro.core.i18n.LocalDateTimeSettings provides dateTimeSettings,
            com.punhanaghayev.bimmerpro.core.i18n.LocalDateTimeSettingsUpdater provides { updated ->
                dateTimeSettings = updated
                com.punhanaghayev.bimmerpro.core.i18n.DateTimeSettingsStorage.save(context, updated)
            }
        ) {
            androidx.activity.compose.BackHandler(enabled = activeOverlay != null) {
                activeOverlay = null
            }
            // 1. First-launch Language & Theme Picker (auto-detected, EN default)
            if (!isLanguageConfirmed) {
                var draftLang by remember { mutableStateOf(appLanguage) }
                val draftStrings = remember(draftLang) { AppLocalization.stringsFor(draftLang) }
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text(draftStrings.welcomeLangTitle, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(draftStrings.welcomeLangSub, fontSize = 12.sp)
                            AppLanguage.entries.forEach { lang ->
                                val selected = lang == draftLang
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { draftLang = lang },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) theme.primary.copy(alpha = 0.22f) else theme.card
                                    ),
                                    border = BorderStroke(1.dp, if (selected) theme.primaryBright else theme.outline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${lang.flagCode} • ${lang.nativeName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        if (selected) Text("✓", color = theme.primaryBright, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when (draftLang) {
                                    AppLanguage.EN -> "Theme"
                                    AppLanguage.DE -> "Design / Thema"
                                    AppLanguage.AZ -> "Mövzu (Tema)"
                                    AppLanguage.RU -> "Тема оформления"
                                    AppLanguage.TR -> "Tema Seçimi"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            com.punhanaghayev.bimmerpro.ui.theme.AppThemeStyle.entries.forEach { tStyle ->
                                val tSelected = tStyle == themeStyle
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.setThemeStyle(tStyle) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (tSelected) theme.primary.copy(alpha = 0.22f) else theme.card
                                    ),
                                    border = BorderStroke(1.dp, if (tSelected) theme.primaryBright else theme.outline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                                    .background(tStyle.primaryBright)
                                                    .border(1.dp, tStyle.outline, androidx.compose.foundation.shape.CircleShape)
                                            )
                                            Text(tStyle.displayName, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                        if (tSelected) Text("✓", color = theme.primaryBright, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = { viewModel.confirmInitialLanguage(draftLang) }) {
                            Text(draftStrings.continueBtn)
                        }
                    }
                )
            } else if (!isDisclaimerAccepted) {
                // 2. Legal & Vehicle Safety Disclaimer
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text(strings.disclaimerTitle, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.disclaimerBullet1, fontSize = 12.sp)
                            Text(strings.disclaimerBullet2, fontSize = 12.sp)
                            Text(strings.disclaimerBullet3, fontSize = 12.sp)
                        }
                    },
                    confirmButton = {
                        Button(onClick = viewModel::acceptDisclaimer) {
                            Text(strings.disclaimerAcceptBtn)
                        }
                    }
                )
            } else if (otaState is OtaCheckState.UpdateAvailable && !otaPromptDismissed) {
                // 3. Startup Automatic Update Prompt
                val latest = (otaState as OtaCheckState.UpdateAvailable).latest
                AlertDialog(
                    onDismissRequest = viewModel::dismissOtaPrompt,
                    title = { Text("${strings.updateAvailableTitle} (${latest.tagName})", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(latest.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(latest.changelog.take(280), fontSize = 12.sp)
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            viewModel.dismissOtaPrompt()
                            viewModel.downloadAndInstallOta(context, latest)
                        }) {
                            Text(strings.updateNowBtn)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = viewModel::dismissOtaPrompt) {
                            Text(strings.updateLaterBtn)
                        }
                    }
                )
            }

            val activeOp = session.activeOperation
            if (activeOp != null && activeOp.inProgress) {
                OperationProgressDialog(
                    operation = activeOp,
                    strings = strings,
                    theme = theme,
                    onDismiss = viewModel::dismissActiveOperation
                )
            }

            if (designMode == com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode.DESIGN_GLOBAL && activeOverlay == null) {
                com.punhanaghayev.bimmerpro.ui.screens.GlobalDesignShell(
                    session = session,
                    snackbarHostState = snackbarHostState,
                    onConnect = { adapter: com.punhanaghayev.bimmerpro.core.protocol.AdapterType, host: String, port: Int?, purpose: com.punhanaghayev.bimmerpro.data.ConnectionPurpose ->
                        if (adapter == com.punhanaghayev.bimmerpro.core.protocol.AdapterType.USB_KDCAN) {
                            HardwarePermissionHelper.requestUsbKdcanPermissionIfNeeded(context)
                        }
                        viewModel.connect(adapter, host, port, purpose)
                    },
                    onDisconnect = viewModel::disconnect,
                    onRunScan = { selected -> viewModel.runFullScan(selected) },
                    onClearAllDtcs = viewModel::clearAllDtcs,
                    onClearEcuDtcs = viewModel::clearEcuDtcs,
                    onSendEcuReset = viewModel::sendEcuReset,
                    onSwitchDesignMode = { newMode ->
                        designMode = newMode
                        com.punhanaghayev.bimmerpro.ui.theme.AppDesignStorage.save(context, newMode)
                        globalSubRoute = null
                    },
                    onOpenSubRoute = { route -> globalSubRoute = route },
                    activeSubRoute = globalSubRoute,
                    onCloseSubRoute = { globalSubRoute = null },
                    subRouteContent = {
                        when (globalSubRoute) {
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.GARAGE -> Unit
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.CONTROL_UNITS -> Unit
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.CAR_COMPARE -> Unit
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.CODING -> CodingScreen(
                                session = session,
                                onApplyPreset = viewModel::applyPresetCoding,
                                onApplyCafd = viewModel::applyCafdParameter,
                                onApplyBatchCoding = viewModel::applyBatchCoding,
                                onRestoreBackup = viewModel::restoreBackup,
                                onCreateFullNcdSnapshot = viewModel::createFullNcdSnapshot,
                                onReadLiveCafdNcd = { addr, name -> viewModel.readAndExportCafdNcd(context, addr, name) },
                                onExportBackupsJson = { viewModel.exportBackupsJson(context) },
                                onImportBackupsJson = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                onAddVoOption = viewModel::addVehicleOrderOption,
                                onPreviewVoCoding = viewModel::previewVoCodingPlan,
                                onDismissVoPlan = viewModel::dismissVoCodingPlan,
                                onApplyVoPlan = viewModel::applyVoCodingPlan,
                                onReadFsc = viewModel::readFscCertificates,
                                onImportOemFsc = viewModel::importOemFscCertificate,
                                onWriteStudioCoding = viewModel::writeStudioCoding,
                                onGoToGarage = { globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.GARAGE }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.LIVE -> LiveScreen(
                                session = session,
                                isLiveStreamRunning = isLiveRunning,
                                isRefreshing = isLiveRefreshing,
                                onRefreshLive = viewModel::refreshLiveTelemetryOnce,
                                availableLiveChannels = availableLiveChannels,
                                onToggleLiveStream = viewModel::toggleLiveTelemetry,
                                onTogglePerformanceRun = viewModel::togglePerformanceRun,
                                onExportCsv = { viewModel.exportTelemetryCsv(context) },
                                onSetSelectedPids = viewModel::setSelectedLivePids,
                                onSetAndroidAutoPids = viewModel::setAndroidAutoPids,
                                onMoveLiveChannel = viewModel::moveLiveChannel,
                                onSelectDragMode = viewModel::setDragMode,
                                onRunVirtualDynoPull = viewModel::runVirtualDynoPull,
                                onOpenPerformanceDyno = { globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.PERFORMANCE },
                                onGoToGarage = { globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.GARAGE }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.SERVICE -> ServiceScreen(
                                session = session,
                                onExecuteRoutine = viewModel::executeServiceRoutine,
                                onRunActuatorTest = viewModel::runActuatorTest,
                                onResetShortCircuitChannel = viewModel::resetShortCircuitChannel,
                                onSetExhaustFlapMode = viewModel::setExhaustFlapMode,
                                onSetAsdState = viewModel::setAsdState,
                                onSetEpbServiceMode = viewModel::setEpbServiceMode,
                                onWriteServiceHistory = viewModel::writeServiceHistory,
                                onWriteInjectorCode = viewModel::writeInjectorCode,
                                onResetZfAdaptations = viewModel::resetZfAdaptations,
                                onSendEcuReset = viewModel::sendEcuReset,
                                onReadCbsData = viewModel::readCbsServiceData,
                                onResetCbsItem = viewModel::resetCbsServiceItem,
                                onSetVehicleMode = viewModel::setVehicleOperationalMode,
                                onToggleActiveCoolDown = viewModel::toggleActiveCoolDown,
                                onGoToGarage = { globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.GARAGE }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.TOPOLOGY_SENSORS -> DiagnosticsScreen(
                                session = session,
                                onRunScan = { selected -> viewModel.runFullScan(selected) },
                                onClearAllDtcs = viewModel::clearAllDtcs,
                                onClearDtcsByScope = { mem, ecus -> viewModel.clearDtcsByScope(mem, ecus) },
                                onRunQuickHealthCheck = viewModel::runQuickHealthCheck,
                                onClearEcuDtcs = viewModel::clearEcuDtcs,
                                onSendEcuReset = viewModel::sendEcuReset,
                                onFetchFreezeFrame = viewModel::fetchDtcFreezeFrame,
                                onExportPdf = { viewModel.generateInspectionPdf(context) },
                                onJumpToLiveSensors = { pidIds ->
                                    if (pidIds.isNotEmpty()) viewModel.setSelectedLivePids(pidIds)
                                    viewModel.startLiveTelemetry()
                                    globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.LIVE
                                },
                                onDismissClearSummary = viewModel::dismissDtcClearSummary,
                                onGoToGarage = { globalSubRoute = com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.GARAGE }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.PERFORMANCE -> PerformanceDynoScreen(
                                session = session,
                                onTogglePerformanceRun = viewModel::togglePerformanceRun,
                                onSelectDragMode = viewModel::setDragMode,
                                onRunVirtualDynoPull = viewModel::runVirtualDynoPull,
                                onToggleXdriveDyno = viewModel::setXdriveDynoMode,
                                onRefreshZf8LaunchCounter = viewModel::refreshZf8LaunchCounter,
                                onBack = { globalSubRoute = null }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.SAVED_VEHICLES -> SavedVehiclesScreen(
                                savedVehicles = session.savedVehicles,
                                onConnectSaved = { adapter ->
                                    viewModel.connect(adapter, "", null, session.connectionPurpose)
                                    globalSubRoute = null
                                },
                                onRemoveSavedVehicle = viewModel::removeSavedVehicle,
                                onClearAllSavedVehicles = viewModel::clearAllSavedVehicles,
                                onReloadSavedVehicles = viewModel::reloadSavedVehicles,
                                onBack = { globalSubRoute = null }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.PACKET_INSPECTOR -> {
                                val globalLogs by viewModel.protocolLogs.collectAsStateWithLifecycle()
                                PacketInspectorScreen(
                                    protocolLogs = globalLogs,
                                    isConnected = isConnected,
                                    onSendManualUds = { addr, hex, cb -> viewModel.sendManualUdsCommand(addr, hex, cb) },
                                    onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                                    onExportTrace = { viewModel.exportSessionTrace(context) },
                                    onImportAndReplayTrace = { importTraceLauncher.launch(arrayOf("text/*", "*/*")) },
                                    onClearLogs = viewModel::clearProtocolLogs,
                                    onBack = { globalSubRoute = null }
                                )
                            }
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.SETTINGS -> DeveloperScreen(
                                otaState = otaState,
                                dataPackStatus = session.dataPackStatus,
                                currentLanguage = appLanguage,
                                currentTheme = themeStyle,
                                currentDesignMode = designMode,
                                onSelectDesignMode = { newMode ->
                                    designMode = newMode
                                    com.punhanaghayev.bimmerpro.ui.theme.AppDesignStorage.save(context, newMode)
                                    globalSubRoute = null
                                },
                                currentLayoutStyle = layoutStyle,
                                onSelectLayoutStyle = {
                                    layoutStyle = it
                                    com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStorage.save(context, it)
                                },
                                defaultPanelsExpanded = defaultPanelsExpanded,
                                onSelectDefaultPanelsExpanded = {
                                    defaultPanelsExpanded = it
                                    com.punhanaghayev.bimmerpro.ui.theme.PanelDefaultStorage.save(context, it)
                                },
                                currentIconPack = iconPack,
                                onSelectIconPack = {
                                    iconPack = it
                                    com.punhanaghayev.bimmerpro.ui.theme.AppIconPackStorage.save(context, it)
                                },
                                currentUserLevel = userLevel,
                                onSelectUserLevel = {
                                    userLevel = it
                                    com.punhanaghayev.bimmerpro.ui.theme.AppUserLevelStorage.save(context, it)
                                },
                                isPhysicalSafeMode = session.isPhysicalSafeMode,
                                isPhysicalWriteUnlocked = session.isPhysicalWriteUnlocked,
                                isSimulatorActive = session.selectedAdapter.isSimulator || !isConnected,
                                dtcDictionaryCount = session.dtcDictionaryCount,
                                onSelectLanguage = viewModel::setAppLanguage,
                                onSelectTheme = viewModel::setThemeStyle,
                                onCheckOta = { viewModel.checkForOtaUpdates(silent = false) },
                                onDownloadOta = { release -> viewModel.downloadAndInstallOta(context, release) },
                                onTogglePhysicalWriteUnlock = viewModel::setPhysicalWriteUnlocked,
                                onDownloadDataPack = viewModel::downloadDataPack,
                                onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                                onOpenUpdatesAndReleases = { activeOverlay = OverlayRoute.UPDATES_RELEASES },
                                onOpenDeveloperInfo = { activeOverlay = OverlayRoute.DEVELOPER_INFO },
                                workshopProfile = workshopProfile,
                                onSaveWorkshopProfile = viewModel::saveWorkshopProfile
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.SUPPORTED_BMW -> com.punhanaghayev.bimmerpro.ui.screens.SupportedBmwScreen(
                                onBack = { globalSubRoute = null }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.UPDATES -> UpdatesAndReleasesScreen(
                                otaState = otaState,
                                dataPackStatus = session.dataPackStatus,
                                dtcDictionaryCount = session.dtcDictionaryCount,
                                onCheckOta = { viewModel.checkForOtaUpdates(silent = false) },
                                onDownloadOta = { release -> viewModel.downloadAndInstallOta(context, release) },
                                onDownloadDataPack = viewModel::downloadDataPack,
                                onBack = { globalSubRoute = null }
                            )
                            com.punhanaghayev.bimmerpro.ui.screens.GlobalSubRoute.ABOUT -> DeveloperInfoScreen(
                                onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                                onBack = { globalSubRoute = null }
                            )
                            null -> Unit
                        }
                    }
                )
            } else {
            val isUltrawideLive = deviceLayoutClass == com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE &&
                activeTab == BimmerTab.LIVE &&
                activeOverlay == null
            var ultrawideLiveTab by remember { androidx.compose.runtime.mutableIntStateOf(0) }
            var ultrawideFullscreen by remember { mutableStateOf(true) }
            var showConnectionPopup by remember { mutableStateOf(false) }
            var topMenuExpanded by remember { mutableStateOf(false) }

            val focusManager = LocalFocusManager.current
            Scaffold(
                modifier = Modifier.onPreviewKeyEvent { keyEvent ->
                    val k = keyEvent.key
                    val isNavKey = k == Key.DirectionUp ||
                        k == Key.DirectionDown ||
                        k == Key.DirectionLeft ||
                        k == Key.DirectionRight ||
                        k == Key.DirectionCenter ||
                        k == Key.Enter ||
                        k == Key.NumPadEnter ||
                        k == Key.Tab ||
                        k == Key.PageUp ||
                        k == Key.PageDown
                    if (!idriveControlEnabled) {
                        return@onPreviewKeyEvent isNavKey
                    }
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when (k) {
                            Key.DirectionDown -> {
                                focusManager.moveFocus(FocusDirection.Down)
                                true
                            }
                            Key.DirectionUp -> {
                                focusManager.moveFocus(FocusDirection.Up)
                                true
                            }
                            Key.DirectionRight -> {
                                focusManager.moveFocus(FocusDirection.Right)
                                true
                            }
                            Key.DirectionLeft -> {
                                focusManager.moveFocus(FocusDirection.Left)
                                true
                            }
                            Key.Menu -> {
                                showConnectionPopup = false
                                topMenuExpanded = !topMenuExpanded
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                },
                containerColor = theme.bg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!(isUltrawideLive && ultrawideFullscreen)) {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = theme.surface,
                                titleContentColor = theme.textPrimary
                            ),
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .border(
                                                width = 2.dp,
                                                color = if (isConnected) StatusGreen else StatusRed,
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            )
                                            .clickable {
                                                topMenuExpanded = false
                                                showConnectionPopup = !showConnectionPopup
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BmwRoundelLogo(size = 26.dp)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("BMW Expert PRO", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 17.sp)
                                            Text(
                                                text = "v${BuildConfig.VERSION_NAME}",
                                                color = StatusGreen,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                            )
                                        }
                                        val liveBatt = session.liveChannels.firstOrNull { it.id == "batt" && it.hasReading }?.currentValue
                                            ?: session.vehicleProfile?.batteryVoltage
                                        val statusText = session.vehicleProfile?.let { p ->
                                            val vStr = liveBatt?.let { " • %.1fV".format(it) } ?: ""
                                            "${p.chassis.code} • ${p.vin.takeLast(7)}$vStr • ${userLevel.localizedTitle(strings.language)}"
                                        } ?: "${activeTab.label(strings)} • ${userLevel.localizedTitle(strings.language)}"
                                        Text(
                                            text = statusText,
                                            color = theme.primaryBright,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            actions = {
                                var showLanguagePickerDialog by remember { mutableStateOf(false) }

                                if (showLanguagePickerDialog) {
                                    AlertDialog(
                                        onDismissRequest = { showLanguagePickerDialog = false },
                                        containerColor = theme.surface,
                                        title = {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Language,
                                                        contentDescription = null,
                                                        tint = theme.primaryBright,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Text(
                                                        text = strings.languageTitle,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = theme.textPrimary
                                                    )
                                                }
                                                MSportAccentStrip()
                                            }
                                        },
                                        text = {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                AppLanguage.entries.forEach { lang ->
                                                    val isSelected = lang == appLanguage
                                                    Card(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .clickable {
                                                                viewModel.setAppLanguage(lang)
                                                                showLanguagePickerDialog = false
                                                            },
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = if (isSelected) {
                                                                theme.primary.copy(alpha = 0.18f)
                                                            } else {
                                                                theme.card
                                                            }
                                                        ),
                                                        border = BorderStroke(
                                                            width = if (isSelected) 1.5.dp else 1.dp,
                                                            color = if (isSelected) theme.primaryBright else theme.outline
                                                        ),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                        .background(if (isSelected) theme.primary else theme.cardElevated)
                                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                                ) {
                                                                    Text(
                                                                        text = lang.flagCode,
                                                                        color = if (isSelected) Color.White else theme.primaryBright,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.ExtraBold
                                                                    )
                                                                }
                                                                Text(
                                                                    text = lang.nativeName,
                                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                    color = theme.textPrimary,
                                                                    fontSize = 14.sp
                                                                )
                                                            }
                                                            if (isSelected) {
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = StatusGreen,
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        confirmButton = {
                                            TextButton(onClick = { showLanguagePickerDialog = false }) {
                                                Text(strings.cancelBtn, color = theme.primaryBright, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    )
                                }

                                IconButton(onClick = {
                                    topMenuExpanded = false
                                    showLanguagePickerDialog = true
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = strings.languageTitle,
                                        tint = theme.primaryBright
                                    )
                                }
                            }
                        )
                        MSportAccentStrip()
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showConnectionPopup,
                            enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
                            exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut()
                        ) {
                            val endpoint = (session.connectionState as? com.punhanaghayev.bimmerpro.core.protocol.ConnectionState.Connected)?.endpoint
                                ?.takeIf { it.isNotBlank() && it != "-" }
                            val connLabel = when (val cs = session.connectionState) {
                                is com.punhanaghayev.bimmerpro.core.protocol.ConnectionState.Connected -> {
                                    val base = when (strings.language) {
                                        AppLanguage.EN -> "Connected"
                                        AppLanguage.DE -> "Verbunden"
                                        AppLanguage.AZ -> "Qoşulub"
                                        AppLanguage.RU -> "Подключено"
                                        AppLanguage.TR -> "Bağlı"
                                    }
                                    if (endpoint != null) "$base • $endpoint" else base
                                }
                                is com.punhanaghayev.bimmerpro.core.protocol.ConnectionState.Connecting ->
                                    when (strings.language) {
                                        AppLanguage.EN -> "Connecting..."
                                        AppLanguage.DE -> "Verbinden..."
                                        AppLanguage.AZ -> "Qoşulur..."
                                        AppLanguage.RU -> "Подключение..."
                                        AppLanguage.TR -> "Bağlanıyor..."
                                    }
                                is com.punhanaghayev.bimmerpro.core.protocol.ConnectionState.Error ->
                                    when (strings.language) {
                                        AppLanguage.EN -> "Error: ${cs.message}"
                                        AppLanguage.DE -> "Fehler: ${cs.message}"
                                        AppLanguage.AZ -> "Xəta: ${cs.message}"
                                        AppLanguage.RU -> "Ошибка: ${cs.message}"
                                        AppLanguage.TR -> "Hata: ${cs.message}"
                                    }
                                else -> when (strings.language) {
                                    AppLanguage.EN -> "Disconnected"
                                    AppLanguage.DE -> "Getrennt"
                                    AppLanguage.AZ -> "Qoşulmayıb"
                                    AppLanguage.RU -> "Отключено"
                                    AppLanguage.TR -> "Bağlı değil"
                                }
                            }
                            val liveBatt = session.liveChannels.firstOrNull { it.id == "batt" && it.hasReading }?.currentValue
                                ?: session.vehicleProfile?.batteryVoltage
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(theme.surface)
                                    .clickable { showConnectionPopup = false }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = connLabel,
                                        color = if (isConnected) StatusGreen else StatusRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text("✕", color = theme.textSecondary, fontSize = 12.sp)
                                }
                                session.vehicleProfile?.let { vp ->
                                    val vStr = liveBatt?.let { " • %.2f V".format(it) } ?: ""
                                    Text(
                                        text = "${vp.modelDisplayName} (${vp.chassis.code})",
                                        color = theme.primaryBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "VIN ${vp.vin.takeLast(7)}$vStr",
                                        color = theme.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                if (isConnected) {
                                    val report = session.adapterHealthReport
                                    val healthTitle = when (strings.language) {
                                        AppLanguage.EN, AppLanguage.DE -> "Adapter Health & Latency Test"
                                        AppLanguage.AZ -> "Adapter Sağlamlığı və Gecikmə Testi"
                                        AppLanguage.RU -> "Диагностика адаптера и задержка"
                                        AppLanguage.TR -> "Adaptör Sağlık & Gecikme Testi"
                                    }
                                    val runTestBtn = when (strings.language) {
                                        AppLanguage.EN, AppLanguage.DE -> "Run 5x Ping & Latency Test"
                                        AppLanguage.AZ -> "5x Ping və Gecikmə Testini Başlat"
                                        AppLanguage.RU -> "Запустить 5x Ping тест"
                                        AppLanguage.TR -> "5x Ping & Gecikme Testi Başlat"
                                    }
                                    val gradeColor = when (report?.grade) {
                                        com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.EXCELLENT -> StatusGreen
                                        com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.GOOD -> theme.primaryBright
                                        com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.UNSTABLE -> com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
                                        com.punhanaghayev.bimmerpro.core.protocol.AdapterReadinessGrade.CRITICAL -> StatusRed
                                        null -> theme.outline
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    androidx.compose.material3.HorizontalDivider(color = theme.outline.copy(alpha = 0.5f))
                                    Spacer(Modifier.height(4.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(theme.card)
                                            .border(1.dp, gradeColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(healthTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 11.sp)
                                            if (report != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(gradeColor.copy(alpha = 0.18f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(report.grade.name, color = gradeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, softWrap = false)
                                                }
                                            }
                                        }
                                        if (report != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf(
                                                    "Avg RTT" to "${report.avgLatencyMs} ms",
                                                    "Min/Max" to "${report.minLatencyMs}/${report.maxLatencyMs} ms",
                                                    "Loss" to "${report.packetLossPercent}%"
                                                ).forEach { (lbl, valStr) ->
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(theme.surface)
                                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(lbl, color = theme.textSecondary, fontSize = 9.sp, maxLines = 1)
                                                        Text(valStr, color = theme.primaryBright, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "Auto-Tuner: ${report.targetLiveFpsHz} Hz • ATST${report.recommendedAtstHex}",
                                                color = theme.primaryBright,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.runAdapterHealthCheck() },
                                            modifier = Modifier.fillMaxWidth().height(34.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            border = BorderStroke(1.dp, theme.primaryBright.copy(alpha = 0.65f))
                                        ) {
                                            Text(runTestBtn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = theme.primaryBright, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                },
                bottomBar = {
                    if (deviceLayoutClass == com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.PHONE) {
                        val activeIconPack = com.punhanaghayev.bimmerpro.ui.theme.LocalAppIconPack.current
                        NavigationBar(containerColor = theme.surface) {
                            visibleTabs.forEach { tab ->
                                val tabLabel = tab.label(strings)
                                NavigationBarItem(
                                    selected = activeOverlay == null && activeTab == tab && !topMenuExpanded,
                                    onClick = {
                                        topMenuExpanded = false
                                        showConnectionPopup = false
                                        activeOverlay = null
                                        activeTab = tab
                                    },
                                    icon = {
                                        val customTint = tab.colorFor(activeIconPack)
                                        if (customTint != null) {
                                            Icon(tab.iconFor(activeIconPack), contentDescription = tabLabel, tint = customTint)
                                        } else {
                                            Icon(tab.iconFor(activeIconPack), contentDescription = tabLabel)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = theme.primaryBright,
                                        selectedTextColor = theme.primaryBright,
                                        indicatorColor = theme.card,
                                        unselectedIconColor = theme.textSecondary,
                                        unselectedTextColor = theme.textSecondary
                                    )
                                )
                            }
                            val menuLabel = when (strings.language) {
                                AppLanguage.EN -> "Menu"
                                AppLanguage.DE -> "Menü"
                                AppLanguage.AZ -> "Menyu"
                                AppLanguage.RU -> "Меню"
                                AppLanguage.TR -> "Menü"
                            }
                            NavigationBarItem(
                                selected = topMenuExpanded,
                                onClick = {
                                    showConnectionPopup = false
                                    topMenuExpanded = !topMenuExpanded
                                },
                                icon = {
                                    Icon(Icons.Default.Menu, contentDescription = menuLabel)
                                },
                                label = {
                                    Text(
                                        text = menuLabel,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = theme.primaryBright,
                                    selectedTextColor = theme.primaryBright,
                                    indicatorColor = theme.card,
                                    unselectedIconColor = theme.textSecondary,
                                    unselectedTextColor = theme.textSecondary
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (deviceLayoutClass != com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.PHONE) {
                        val activeIconPack = com.punhanaghayev.bimmerpro.ui.theme.LocalAppIconPack.current
                        Surface(
                            color = theme.surface,
                            modifier = Modifier
                                .width(76.dp)
                                .fillMaxHeight()
                                .clipToBounds()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                visibleTabs.forEach { tab ->
                                    val tabLabel = tab.label(strings)
                                    val customTint = tab.colorFor(activeIconPack)
                                    CompactRailItem(
                                        selected = activeOverlay == null && activeTab == tab && !topMenuExpanded,
                                        icon = tab.iconFor(activeIconPack),
                                        label = tabLabel,
                                        iconTint = customTint,
                                        theme = theme,
                                        onClick = {
                                            topMenuExpanded = false
                                            showConnectionPopup = false
                                            activeOverlay = null
                                            activeTab = tab
                                        }
                                    )
                                }
                                val railMenuLabel = when (strings.language) {
                                    AppLanguage.EN -> "Menu"
                                    AppLanguage.DE -> "Menü"
                                    AppLanguage.AZ -> "Menyu"
                                    AppLanguage.RU -> "Меню"
                                    AppLanguage.TR -> "Menü"
                                }
                                CompactRailItem(
                                    selected = topMenuExpanded,
                                    icon = Icons.Default.Menu,
                                    label = railMenuLabel,
                                    iconTint = null,
                                    theme = theme,
                                    onClick = {
                                        showConnectionPopup = false
                                        topMenuExpanded = !topMenuExpanded
                                    }
                                )
                                if (isUltrawideLive) {
                                    androidx.compose.material3.HorizontalDivider(
                                        modifier = Modifier.width(48.dp).padding(vertical = 2.dp),
                                        color = theme.outline
                                    )
                                    CompactRailItem(
                                        selected = ultrawideLiveTab == 0,
                                        icon = Icons.Default.Speed,
                                        label = "Cockpit",
                                        iconTint = null,
                                        theme = theme,
                                        onClick = { ultrawideLiveTab = 0 }
                                    )
                                    CompactRailItem(
                                        selected = ultrawideLiveTab == 1,
                                        icon = Icons.Default.Tune,
                                        label = "Scope",
                                        iconTint = null,
                                        theme = theme,
                                        onClick = { ultrawideLiveTab = 1 }
                                    )
                                    CompactRailItem(
                                        selected = ultrawideLiveTab == 2,
                                        icon = Icons.Default.Build,
                                        label = "Engine",
                                        iconTint = null,
                                        theme = theme,
                                        onClick = { ultrawideLiveTab = 2 }
                                    )
                                    CompactRailItem(
                                        selected = isLiveRunning,
                                        icon = if (isLiveRunning) Icons.Default.CheckCircle else Icons.Default.Speed,
                                        label = if (isLiveRunning) strings.stopBtn else strings.startBtn,
                                        iconTint = if (isLiveRunning) StatusGreen else com.punhanaghayev.bimmerpro.ui.theme.StatusAmber,
                                        theme = theme,
                                        onClick = { viewModel.toggleLiveTelemetry() }
                                    )
                                    CompactRailItem(
                                        selected = ultrawideFullscreen,
                                        icon = Icons.Default.Memory,
                                        label = if (ultrawideFullscreen) "Bar" else "Full",
                                        iconTint = null,
                                        theme = theme,
                                        onClick = { ultrawideFullscreen = !ultrawideFullscreen }
                                    )
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                ) {
                    when (activeOverlay) {
                        OverlayRoute.SAVED_VEHICLES -> SavedVehiclesScreen(
                            savedVehicles = session.savedVehicles,
                            onConnectSaved = { adapter ->
                                viewModel.connect(adapter, "", null, session.connectionPurpose)
                            },
                            onRemoveSavedVehicle = viewModel::removeSavedVehicle,
                            onClearAllSavedVehicles = viewModel::clearAllSavedVehicles,
                            onReloadSavedVehicles = viewModel::reloadSavedVehicles,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.PACKET_INSPECTOR -> {
                            val liveProtocolLogs by viewModel.protocolLogs.collectAsStateWithLifecycle()
                            PacketInspectorScreen(
                                protocolLogs = liveProtocolLogs,
                                isConnected = isConnected,
                                onSendManualUds = { addr, hex, cb -> viewModel.sendManualUdsCommand(addr, hex, cb) },
                                onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                                onExportTrace = { viewModel.exportSessionTrace(context) },
                                onImportAndReplayTrace = { importTraceLauncher.launch(arrayOf("text/*", "*/*")) },
                                onClearLogs = viewModel::clearProtocolLogs,
                                onBack = { activeOverlay = null }
                            )
                        }

                        OverlayRoute.SUPPORTED_BMW -> com.punhanaghayev.bimmerpro.ui.screens.SupportedBmwScreen(
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.WORKSHOP_BRANDING -> com.punhanaghayev.bimmerpro.ui.screens.WorkshopBrandingScreen(
                            workshopProfile = workshopProfile,
                            onSaveWorkshopProfile = viewModel::saveWorkshopProfile,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.PERFORMANCE_DYNO -> PerformanceDynoScreen(
                            session = session,
                            onTogglePerformanceRun = viewModel::togglePerformanceRun,
                            onSelectDragMode = viewModel::setDragMode,
                            onRunVirtualDynoPull = viewModel::runVirtualDynoPull,
                            onToggleXdriveDyno = viewModel::setXdriveDynoMode,
                            onRefreshZf8LaunchCounter = viewModel::refreshZf8LaunchCounter,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.M_COCKPIT_HUD -> com.punhanaghayev.bimmerpro.ui.screens.MCockpitHudScreen(
                            session = session,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.TRANSMISSION -> com.punhanaghayev.bimmerpro.ui.screens.TransmissionScreen(
                            session = session,
                            onToggleXdriveDyno = viewModel::setXdriveDynoMode,
                            onResetVtgOil = {
                                session.serviceRoutines.firstOrNull {
                                    it.type == com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType.VTG_TRANSFER_CASE_RESET
                                }?.let { viewModel.executeServiceRoutine(it) }
                            },
                            onResetZf8Adaptation = {
                                viewModel.sendManualUdsCommand(0x18, "31010F0A") {}
                            },
                            onRunTransmissionRoutine = { ecuAddr, hex ->
                                viewModel.sendManualUdsCommand(ecuAddr, hex) {}
                            },
                            onRefreshLaunchCounter = viewModel::refreshZf8LaunchCounter,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.BATTERY_ENERGY -> com.punhanaghayev.bimmerpro.ui.screens.BatteryEnergyScreen(
                            session = session,
                            onRegisterBattery = { _, _ ->
                                session.serviceRoutines.firstOrNull {
                                    it.type == com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType.BATTERY_REGISTRATION
                                }?.let { viewModel.executeServiceRoutine(it) }
                            },
                            onRunHvContactorCheck = {
                                session.serviceRoutines.firstOrNull {
                                    it.type == com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType.HV_BATTERY_CONTACTOR_CHECK
                                }?.let { viewModel.executeServiceRoutine(it) }
                            },
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.ENGINE_HEALTH -> com.punhanaghayev.bimmerpro.ui.screens.EngineHealthScreen(
                            session = session,
                            onRunDidAutoDiscovery = viewModel::runDidAutoDiscovery,
                            onSaveBenchmarkBaseline = viewModel::saveBenchmarkBaseline,
                            onToggleVoiceGuard = viewModel::setVoiceGuardEnabled,
                            onRunDpfRegen = viewModel::runDpfRegeneration,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.SOUND_EXHAUST -> com.punhanaghayev.bimmerpro.ui.screens.SoundExhaustScreen(
                            session = session,
                            onSetExhaustFlapMode = viewModel::setExhaustFlapMode,
                            onSetAsdEnabled = viewModel::setAsdEnabled,
                            onApplyEqPreset = viewModel::applyDspEqPreset,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.UPDATES_RELEASES -> UpdatesAndReleasesScreen(
                            otaState = otaState,
                            dataPackStatus = session.dataPackStatus,
                            dtcDictionaryCount = session.dtcDictionaryCount,
                            onCheckOta = { viewModel.checkForOtaUpdates(silent = false) },
                            onDownloadOta = { release -> viewModel.downloadAndInstallOta(context, release) },
                            onDownloadDataPack = viewModel::downloadDataPack,
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.DEVELOPER_INFO -> DeveloperInfoScreen(
                            onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                            onBack = { activeOverlay = null }
                        )

                        OverlayRoute.SETTINGS -> DeveloperScreen(
                            otaState = otaState,
                            dataPackStatus = session.dataPackStatus,
                            currentLanguage = appLanguage,
                            currentTheme = themeStyle,
                            currentDesignMode = designMode,
                            onSelectDesignMode = { newMode ->
                                designMode = newMode
                                com.punhanaghayev.bimmerpro.ui.theme.AppDesignStorage.save(context, newMode)
                            },
                            currentLayoutStyle = layoutStyle,
                            onSelectLayoutStyle = {
                                layoutStyle = it
                                com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStorage.save(context, it)
                            },
                            defaultPanelsExpanded = defaultPanelsExpanded,
                            onSelectDefaultPanelsExpanded = {
                                defaultPanelsExpanded = it
                                com.punhanaghayev.bimmerpro.ui.theme.PanelDefaultStorage.save(context, it)
                            },
                            currentIconPack = iconPack,
                            onSelectIconPack = {
                                iconPack = it
                                com.punhanaghayev.bimmerpro.ui.theme.AppIconPackStorage.save(context, it)
                            },
                            currentUserLevel = userLevel,
                            onSelectUserLevel = {
                                userLevel = it
                                com.punhanaghayev.bimmerpro.ui.theme.AppUserLevelStorage.save(context, it)
                            },
                            isPhysicalSafeMode = session.isPhysicalSafeMode,
                            isPhysicalWriteUnlocked = session.isPhysicalWriteUnlocked,
                            isSimulatorActive = session.selectedAdapter.isSimulator || !isConnected,
                            dtcDictionaryCount = session.dtcDictionaryCount,
                            onSelectLanguage = viewModel::setAppLanguage,
                            onSelectTheme = viewModel::setThemeStyle,
                            onCheckOta = { viewModel.checkForOtaUpdates(silent = false) },
                            onDownloadOta = { release -> viewModel.downloadAndInstallOta(context, release) },
                            onTogglePhysicalWriteUnlock = viewModel::setPhysicalWriteUnlocked,
                            onDownloadDataPack = viewModel::downloadDataPack,
                            onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                            onOpenUpdatesAndReleases = { activeOverlay = OverlayRoute.UPDATES_RELEASES },
                            onOpenDeveloperInfo = { activeOverlay = OverlayRoute.DEVELOPER_INFO },
                            workshopProfile = workshopProfile,
                            onSaveWorkshopProfile = viewModel::saveWorkshopProfile,
                            idriveControlEnabled = idriveControlEnabled,
                            onToggleIdriveControl = { idriveControlEnabled = it }
                        )

                        null -> when (activeTab) {
                            BimmerTab.GARAGE -> GarageScreen(
                                session = session,
                                onConnect = { adapter, host, port, purpose ->
                                    if (adapter == AdapterType.USB_KDCAN) {
                                        HardwarePermissionHelper.requestUsbKdcanPermissionIfNeeded(context)
                                    }
                                    viewModel.connect(adapter, host, port, purpose)
                                },
                                onDisconnect = viewModel::disconnect,
                                onSwitchPurpose = viewModel::switchConnectionPurpose,
                                onAdjustSimVoltage = viewModel::adjustSimulatedVoltage,
                                onScanHardware = {
                                    val missingBt = HardwarePermissionHelper.requiredBluetoothPermissions()
                                    if (missingBt.isNotEmpty() && !HardwarePermissionHelper.hasAllBluetoothPermissions(context)) {
                                        btPermissionLauncher.launch(missingBt)
                                    } else {
                                        HardwarePermissionHelper.requestUsbKdcanPermissionIfNeeded(context)
                                        viewModel.scanHardware()
                                    }
                                },
                                onSelectBleDevice = viewModel::selectBleDevice,
                                onNavigateToTab = { tabIndex ->
                                    activeTab = when (tabIndex) {
                                        1 -> BimmerTab.DIAGNOSTICS
                                        2 -> BimmerTab.CODING
                                        3 -> BimmerTab.LIVE
                                        4 -> BimmerTab.SERVICE
                                        5 -> BimmerTab.DEVELOPER
                                        else -> BimmerTab.GARAGE
                                    }
                                },
                                onRunAdapterHealthCheck = viewModel::runAdapterHealthCheck
                            )

                            BimmerTab.DIAGNOSTICS -> DiagnosticsScreen(
                                session = session,
                                onRunScan = { selected -> viewModel.runFullScan(selected) },
                                onClearAllDtcs = viewModel::clearAllDtcs,
                                onClearDtcsByScope = { mem, ecus -> viewModel.clearDtcsByScope(mem, ecus) },
                                onRunQuickHealthCheck = viewModel::runQuickHealthCheck,
                                onClearEcuDtcs = viewModel::clearEcuDtcs,
                                onSendEcuReset = viewModel::sendEcuReset,
                                onFetchFreezeFrame = viewModel::fetchDtcFreezeFrame,
                                onExportPdf = { viewModel.generateInspectionPdf(context) },
                                onJumpToLiveSensors = { pidIds ->
                                    if (pidIds.isNotEmpty()) {
                                        viewModel.setSelectedLivePids(pidIds)
                                    }
                                    viewModel.startLiveTelemetry()
                                    activeTab = BimmerTab.LIVE
                                },
                                onDismissClearSummary = viewModel::dismissDtcClearSummary,
                                onGoToGarage = { activeTab = BimmerTab.GARAGE }
                            )

                            BimmerTab.CODING -> CodingScreen(
                                session = session,
                                onApplyPreset = viewModel::applyPresetCoding,
                                onApplyCafd = viewModel::applyCafdParameter,
                                onApplyBatchCoding = viewModel::applyBatchCoding,
                                onRestoreBackup = viewModel::restoreBackup,
                                onCreateFullNcdSnapshot = viewModel::createFullNcdSnapshot,
                                onReadLiveCafdNcd = { addr, name -> viewModel.readAndExportCafdNcd(context, addr, name) },
                                onExportBackupsJson = { viewModel.exportBackupsJson(context) },
                                onImportBackupsJson = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                onAddVoOption = viewModel::addVehicleOrderOption,
                                onPreviewVoCoding = viewModel::previewVoCodingPlan,
                                onDismissVoPlan = viewModel::dismissVoCodingPlan,
                                onApplyVoPlan = viewModel::applyVoCodingPlan,
                                onReadFsc = viewModel::readFscCertificates,
                                onImportOemFsc = viewModel::importOemFscCertificate,
                                onWriteStudioCoding = viewModel::writeStudioCoding,
                                onGoToGarage = { activeTab = BimmerTab.GARAGE }
                            )

                            BimmerTab.LIVE -> LiveScreen(
                                session = session,
                                isLiveStreamRunning = isLiveRunning,
                                isRefreshing = isLiveRefreshing,
                                onRefreshLive = viewModel::refreshLiveTelemetryOnce,
                                availableLiveChannels = availableLiveChannels,
                                onToggleLiveStream = viewModel::toggleLiveTelemetry,
                                onTogglePerformanceRun = viewModel::togglePerformanceRun,
                                onExportCsv = { viewModel.exportTelemetryCsv(context) },
                                onSetSelectedPids = viewModel::setSelectedLivePids,
                                onSetAndroidAutoPids = viewModel::setAndroidAutoPids,
                                onMoveLiveChannel = viewModel::moveLiveChannel,
                                onSelectDragMode = viewModel::setDragMode,
                                onRunVirtualDynoPull = viewModel::runVirtualDynoPull,
                                onOpenPerformanceDyno = { activeOverlay = OverlayRoute.PERFORMANCE_DYNO },
                                ultrawideSelectedTab = if (deviceLayoutClass == com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE) ultrawideLiveTab else null,
                                onGoToGarage = { activeTab = BimmerTab.GARAGE }
                            )

                            BimmerTab.SERVICE -> ServiceScreen(
                                session = session,
                                onExecuteRoutine = viewModel::executeServiceRoutine,
                                onRunActuatorTest = viewModel::runActuatorTest,
                                onResetShortCircuitChannel = viewModel::resetShortCircuitChannel,
                                onSetExhaustFlapMode = viewModel::setExhaustFlapMode,
                                onSetAsdState = viewModel::setAsdState,
                                onSetEpbServiceMode = viewModel::setEpbServiceMode,
                                onWriteServiceHistory = viewModel::writeServiceHistory,
                                onWriteInjectorCode = viewModel::writeInjectorCode,
                                onResetZfAdaptations = viewModel::resetZfAdaptations,
                                onSendEcuReset = viewModel::sendEcuReset,
                                onReadCbsData = viewModel::readCbsServiceData,
                                onResetCbsItem = viewModel::resetCbsServiceItem,
                                onSetVehicleMode = viewModel::setVehicleOperationalMode,
                                onToggleActiveCoolDown = viewModel::toggleActiveCoolDown,
                                onGoToGarage = { activeTab = BimmerTab.GARAGE }
                            )

                            BimmerTab.DEVELOPER -> DeveloperScreen(
                                otaState = otaState,
                                dataPackStatus = session.dataPackStatus,
                                currentLanguage = appLanguage,
                                currentTheme = themeStyle,
                                currentDesignMode = designMode,
                                onSelectDesignMode = { newMode ->
                                    designMode = newMode
                                    com.punhanaghayev.bimmerpro.ui.theme.AppDesignStorage.save(context, newMode)
                                },
                                currentLayoutStyle = layoutStyle,
                                onSelectLayoutStyle = {
                                    layoutStyle = it
                                    com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStorage.save(context, it)
                                },
                                defaultPanelsExpanded = defaultPanelsExpanded,
                                onSelectDefaultPanelsExpanded = {
                                    defaultPanelsExpanded = it
                                    com.punhanaghayev.bimmerpro.ui.theme.PanelDefaultStorage.save(context, it)
                                },
                                currentIconPack = iconPack,
                                onSelectIconPack = {
                                    iconPack = it
                                    com.punhanaghayev.bimmerpro.ui.theme.AppIconPackStorage.save(context, it)
                                },
                                currentUserLevel = userLevel,
                                onSelectUserLevel = {
                                    userLevel = it
                                    com.punhanaghayev.bimmerpro.ui.theme.AppUserLevelStorage.save(context, it)
                                },
                                isPhysicalSafeMode = session.isPhysicalSafeMode,
                                isPhysicalWriteUnlocked = session.isPhysicalWriteUnlocked,
                                isSimulatorActive = session.selectedAdapter.isSimulator || !isConnected,
                                dtcDictionaryCount = session.dtcDictionaryCount,
                                onSelectLanguage = viewModel::setAppLanguage,
                                onSelectTheme = viewModel::setThemeStyle,
                                onCheckOta = { viewModel.checkForOtaUpdates(silent = false) },
                                onDownloadOta = { release -> viewModel.downloadAndInstallOta(context, release) },
                                onTogglePhysicalWriteUnlock = viewModel::setPhysicalWriteUnlocked,
                                onDownloadDataPack = viewModel::downloadDataPack,
                                onExportSupportBundle = { viewModel.exportSupportBundle(context) },
                                onOpenUpdatesAndReleases = { activeOverlay = OverlayRoute.UPDATES_RELEASES },
                                onOpenDeveloperInfo = { activeOverlay = OverlayRoute.DEVELOPER_INFO },
                                workshopProfile = workshopProfile,
                                onSaveWorkshopProfile = viewModel::saveWorkshopProfile,
                                idriveControlEnabled = idriveControlEnabled,
                                onToggleIdriveControl = { idriveControlEnabled = it }
                            )
                        }
                    }
                if (topMenuExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable { topMenuExpanded = false }
                    )
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = topMenuExpanded,
                    enter = androidx.compose.animation.slideInHorizontally(initialOffsetX = { it }) + androidx.compose.animation.fadeIn(),
                    exit = androidx.compose.animation.slideOutHorizontally(targetOffsetX = { it }) + androidx.compose.animation.fadeOut(),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Surface(
                        color = theme.surface,
                        tonalElevation = 6.dp,
                        shadowElevation = 14.dp,
                        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                        modifier = Modifier
                            .widthIn(min = 240.dp, max = 300.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp)
                        ) {
                            if (isConnected && session.connectionPurpose == ConnectionPurpose.DIAGNOSTICS) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, tint = theme.primaryBright) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.EN, AppLanguage.DE -> "Performance & Dyno"
                                                AppLanguage.AZ -> "Performans & Dyno"
                                                AppLanguage.RU -> "Динамика и Dyno"
                                                AppLanguage.TR -> "Performans & Dyno"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.PERFORMANCE_DYNO
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, tint = StatusRed) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.EN, AppLanguage.DE -> "M-Cockpit / Track HUD"
                                                AppLanguage.AZ -> "M-Kokpit / Ön Şüşə HUD"
                                                AppLanguage.RU -> "M-Кокпит / Проекция HUD"
                                                AppLanguage.TR -> "M-Kokpit / Ön Cam HUD"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        viewModel.startLiveTelemetry()
                                        activeOverlay = OverlayRoute.M_COCKPIT_HUD
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, tint = theme.primaryBright) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.TR -> "Şanzıman & Aktarma (EGS / xDrive)"
                                                AppLanguage.AZ -> "Sürətlər Qutusu & Ötürücü (EGS / xDrive)"
                                                AppLanguage.DE -> "Getriebe & Antrieb (EGS / xDrive)"
                                                AppLanguage.RU -> "КПП и Трансмиссия (EGS / xDrive)"
                                                AppLanguage.EN -> "Transmission & Drivetrain (EGS / xDrive)"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.TRANSMISSION
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = StatusGreen) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.TR -> "Akü, IBS & Yüksek Voltaj (HV)"
                                                AppLanguage.AZ -> "Akkumulyator, IBS & HV"
                                                AppLanguage.DE -> "Batterie, IBS & Hochvolt (HV)"
                                                AppLanguage.RU -> "АКБ, IBS и HV Батарея"
                                                AppLanguage.EN -> "Battery, IBS & HV Energy"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.BATTERY_ENERGY
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, tint = theme.primaryBright) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.TR -> "Motor & Güç Sağlığı (DME/DDE)"
                                                AppLanguage.AZ -> "Mühərrik & Güc Sağlamlığı"
                                                AppLanguage.DE -> "Motor- & Leistungszustand"
                                                AppLanguage.RU -> "Двигатель и здоровье (DME)"
                                                AppLanguage.EN -> "Engine & Powertrain Health"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.ENGINE_HEALTH
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = theme.primaryBright) },
                                    text = {
                                        Text(
                                            when (strings.language) {
                                                AppLanguage.TR -> "Ses, Egzoz & DSP (ASD)"
                                                AppLanguage.AZ -> "Səs, Qazburaxma & DSP"
                                                AppLanguage.DE -> "Sound, Abgasklappe & DSP"
                                                AppLanguage.RU -> "Звук, выхлоп и DSP (ASD)"
                                                AppLanguage.EN -> "Sound, Exhaust & DSP (ASD)"
                                            }
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.SOUND_EXHAUST
                                    }
                                )
                            }
                            if (isConnected || viewModel.protocolLogs.value.isNotEmpty()) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = theme.primaryBright) },
                                    text = { Text("Live HSFZ") },
                                    onClick = {
                                        topMenuExpanded = false
                                        activeOverlay = OverlayRoute.PACKET_INSPECTOR
                                    }
                                )
                            }
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.History, contentDescription = null, tint = theme.primaryBright) },
                                text = { Text(strings.savedVehiclesTitle) },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.SAVED_VEHICLES
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = theme.primaryBright) },
                                text = {
                                    Text(
                                        when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Supported BMW"
                                            AppLanguage.AZ -> "Dəstəklənən BMW"
                                            AppLanguage.RU -> "Поддерживаемые BMW"
                                            AppLanguage.TR -> "Desteklenen BMW"
                                        }
                                    )
                                },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.SUPPORTED_BMW
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = theme.primaryBright) },
                                text = {
                                    Text(
                                        when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Workshop & PDF Branding"
                                            AppLanguage.AZ -> "Servis & PDF Markalama"
                                            AppLanguage.RU -> "Брендинг сервиса и PDF"
                                            AppLanguage.TR -> "Servis & PDF Markalama"
                                        }
                                    )
                                },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.WORKSHOP_BRANDING
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = theme.primaryBright) },
                                text = { Text(strings.tabDeveloper) },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.SETTINGS
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = theme.primaryBright) },
                                text = {
                                    Text(
                                        when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Update & Releases"
                                            AppLanguage.AZ -> "Yeniləmə & Buraxılışlar"
                                            AppLanguage.RU -> "Обновления и релизы"
                                            AppLanguage.TR -> "Güncelleme & Sürümler"
                                        }
                                    )
                                },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.UPDATES_RELEASES
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = theme.primaryBright) },
                                text = {
                                    Text(
                                        when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Developer"
                                            AppLanguage.AZ -> "Tərtibatçı"
                                            AppLanguage.RU -> "Разработчик"
                                            AppLanguage.TR -> "Geliştirici"
                                        }
                                    )
                                },
                                onClick = {
                                    topMenuExpanded = false
                                    activeOverlay = OverlayRoute.DEVELOPER_INFO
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
}
}

@Composable
private fun CompactRailItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    iconTint: Color?,
    theme: AppThemeStyle,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .idriveFocusable()
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (selected) theme.primary.copy(alpha = 0.22f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint ?: if (selected) theme.primaryBright else theme.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            maxLines = 1,
            softWrap = false,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            color = if (selected) theme.primaryBright else theme.textSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OperationProgressDialog(
    operation: ActiveOperationState,
    strings: AppStrings,
    theme: AppThemeStyle,
    onDismiss: () -> Unit
) {
    LaunchedEffect(operation.isCompleted, operation.isSuccess) {
        if (operation.isCompleted) {
            kotlinx.coroutines.delay(if (operation.isSuccess) 400L else 1800L)
            onDismiss()
        }
    }
    AlertDialog(
        onDismissRequest = {
            if (operation.isCompleted) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = operation.isCompleted,
            dismissOnClickOutside = operation.isCompleted
        ),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(
                        operation.title.ifBlank { strings.operationProgressTitle },
                        strings.language
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = theme.textPrimary
                )
                MSportAccentStrip()
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!operation.isCompleted) {
                    CircularProgressIndicator(
                        progress = { operation.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.size(54.dp),
                        color = theme.primaryBright,
                        strokeWidth = 4.dp,
                        trackColor = theme.outline.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "${(operation.progress.coerceIn(0f, 1f) * 100).toInt()}%",
                        color = theme.primaryBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                } else {
                    Icon(
                        imageVector = if (operation.isSuccess) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (operation.isSuccess) StatusGreen else StatusRed,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(operation.currentStep, strings.language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (operation.isCompleted && !operation.isSuccess) StatusRed else theme.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (operation.details.isNotBlank()) {
                        Text(
                            text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(operation.details, strings.language),
                            fontSize = 12.sp,
                            color = theme.textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                    if (operation.errorMessage != null) {
                        Text(
                            text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(operation.errorMessage, strings.language),
                            fontSize = 11.sp,
                            color = StatusRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}
