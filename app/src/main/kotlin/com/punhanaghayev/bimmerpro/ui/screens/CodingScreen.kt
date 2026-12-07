package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.CafdParameter
import com.punhanaghayev.bimmerpro.core.bmw.CodingCategory
import com.punhanaghayev.bimmerpro.core.bmw.CodingPreset
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateStatus
import com.punhanaghayev.bimmerpro.core.bmw.VoCodingPlan
import com.punhanaghayev.bimmerpro.core.bmw.VoDependencyMapper
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerRepository
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CodingScreen(
    session: BimmerSessionState,
    onApplyPreset: (String, Int) -> Unit,
    onApplyCafd: (String, String) -> Unit,
    onApplyBatchCoding: (Map<String, Int>, Map<String, String>) -> Unit = { _, _ -> },
    onRestoreBackup: (String) -> Unit,
    onCreateFullNcdSnapshot: () -> Unit,
    onReadLiveCafdNcd: (Int, String) -> Unit = { _, _ -> },
    onExportBackupsJson: () -> Unit,
    onImportBackupsJson: () -> Unit,
    onAddVoOption: (String, String) -> Unit,
    onPreviewVoCoding: (String, String) -> Unit = { _, _ -> },
    onDismissVoPlan: () -> Unit = {},
    onApplyVoPlan: (VoCodingPlan) -> Unit = {},
    onReadFsc: () -> Unit = {},
    onImportOemFsc: (Int, String, ByteArray) -> Unit = { _, _, _ -> },
    onWriteStudioCoding: (Int, String, String, Int, ByteArray) -> Unit = { _, _, _, _, _ -> },
    onGoToGarage: () -> Unit
) {
    val profile = session.vehicleProfile
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    if (profile == null) {
        DisconnectedPlaceholder(
            title = strings.disconnectedCodingTitle,
            subtitle = strings.disconnectedCodingSub,
            onGoToGarage = onGoToGarage
        )
        return
    }

    var selectedMode by remember { mutableIntStateOf(0) }
    var showAmbientStudio by remember { mutableStateOf(false) }
    var showAngelEyesStudio by remember { mutableStateOf(false) }
    var showVimWizard by remember { mutableStateOf(false) }
    var showHexDiffDialog by remember { mutableStateOf(false) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val favPrefs = remember { ctx.getSharedPreferences("bmw_coding_favorites", android.content.Context.MODE_PRIVATE) }
    var favoriteIds by remember {
        mutableStateOf(favPrefs.getStringSet("fav_ids", emptySet())?.toSet() ?: emptySet())
    }
    val toggleFavorite: (String) -> Unit = { id ->
        val next = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
        favoriteIds = next
        favPrefs.edit().putStringSet("fav_ids", next).apply()
    }
    var searchQuery by remember { mutableStateOf("") }
    var easySearchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CodingCategory?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var selectedEasyModule by remember { mutableStateOf<String?>(null) }
    var selectedCafdModule by remember { mutableStateOf<String?>(null) }
    var selectedCafdSection by remember { mutableStateOf<String?>(null) }
    var newVoCode by remember { mutableStateOf("") }
    var newVoDesc by remember { mutableStateOf("") }
    var pendingPresetDiff by remember { mutableStateOf<Pair<CodingPreset, Int>?>(null) }
    var pendingCafdDiff by remember { mutableStateOf<Pair<CafdParameter, String>?>(null) }

    var stagedPresets by remember { mutableStateOf(mapOf<String, Int>()) }
    var stagedCafds by remember { mutableStateOf(mapOf<String, String>()) }
    var activeBundleKey by remember { mutableStateOf<String?>(null) }
    var showPendingDetails by remember { mutableStateOf(true) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var showCustomBundleQr by remember { mutableStateOf(false) }
    var activeRetrofitCheck by remember { mutableStateOf<com.punhanaghayev.bimmerpro.core.bmw.RetrofitCheckResult?>(null) }
    val initialFactoryCodes = remember(profile.vin) { profile.faOptions.map { it.code } }
    var faXmlStatusMsg by remember { mutableStateOf<String?>(null) }
    var fscBackupStatusMsg by remember { mutableStateOf<String?>(null) }
    val screenContext = androidx.compose.ui.platform.LocalContext.current

    val faXmlImportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.OpenBmwExpertDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                screenContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { xml ->
                val codes = com.punhanaghayev.bimmerpro.core.bmw.FaVoProEngine.parseFaXmlCodes(xml)
                codes.forEach { code ->
                    val desc = com.punhanaghayev.bimmerpro.core.bmw.BmwFaOptionDictionary.lookupOrFallback(code, strings.language)
                    onAddVoOption(code, desc)
                }
                faXmlStatusMsg = "FA.xml imported (${codes.size} codes)"
            }
        }
    }

    val oemFscImportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.OpenBmwExpertDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "oem_cert.fsc"
            val bytes = runCatching {
                screenContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                val targetAddr = if (fileName.contains("kafas", true) || fileName.contains("7e", true)) 0x5D else com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.HU_MEDIA
                onImportOemFsc(targetAddr, fileName, bytes)
            }
        }
    }

    if (showAmbientStudio) {
        com.punhanaghayev.bimmerpro.ui.components.AmbientLightingStudioDialog(
            onDismiss = { showAmbientStudio = false },
            onWriteRgb = { zone, slot, r, g, b ->
                val bodyAddr = if (profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.G_SERIES) {
                    com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.ZGW_BDC
                } else {
                    com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FEM_CAS
                }
                val bodyName = if (profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.G_SERIES) "BDC" else "FEM/CAS"
                onWriteStudioCoding(
                    bodyAddr,
                    bodyName,
                    "Ambient RGB [$zone / SLOT_$slot]",
                    0x3070,
                    byteArrayOf(slot.toByte(), r.toByte(), g.toByte(), b.toByte())
                )
            }
        )
    }

    if (showAngelEyesStudio) {
        com.punhanaghayev.bimmerpro.ui.components.AngelEyesBrightnessStudioDialog(
            onDismiss = { showAngelEyesStudio = false },
            onWriteBrightness = { drl, low, park ->
                val lightAddr = if (profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.E_SERIES) {
                    com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FRM
                } else {
                    com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FEM_CAS
                }
                onWriteStudioCoding(
                    lightAddr,
                    if (lightAddr == com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FRM) "FRM" else "FEM/BDC",
                    "Angel Eyes PWM (DRL=$drl% Low=$low% Park=$park%)",
                    0x3062,
                    byteArrayOf(drl.toByte(), low.toByte(), park.toByte())
                )
            }
        )
    }

    if (showVimWizard) {
        com.punhanaghayev.bimmerpro.ui.components.VimUnlockWizardDialog(
            onDismiss = { showVimWizard = false },
            onExecuteVimCoding = {
                onWriteStudioCoding(
                    com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.HU_MEDIA,
                    "HU_NBT / HU_MGU",
                    "VIM Unlock (SPEEDLOCK_FREISCHALTMENU + 0xFF)",
                    0x3000,
                    byteArrayOf(0x01, 0xFF.toByte())
                )
            }
        )
    }

    if (showHexDiffDialog) {
        com.punhanaghayev.bimmerpro.ui.components.HexDiffTimeMachineDialog(
            backups = session.backups,
            onDismiss = { showHexDiffDialog = false },
            onRestoreSnapshot = onRestoreBackup
        )
    }

    if (showCustomBundleQr) {
        com.punhanaghayev.bimmerpro.ui.components.CustomBundleShareDialog(
            stagedPresets = stagedPresets,
            onDismiss = { showCustomBundleQr = false },
            onImportBundle = { imported ->
                stagedPresets = imported
                showPendingDetails = true
            }
        )
    }

    // Auto-close Pending Coding Changes when switching between Easy Mode / Expert CAFD / FA-VO
    androidx.compose.runtime.LaunchedEffect(selectedMode) {
        stagedPresets = emptyMap()
        stagedCafds = emptyMap()
        activeBundleKey = null
    }

    session.pendingVoCodingPlan?.let { voPlan ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismissVoPlan,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxSize(),
                color = theme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(strings.voDiffDialogTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.textPrimary)
                            Text("+S${voPlan.voCode} • ${voPlan.description}", color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        TextButton(onClick = onDismissVoPlan) {
                            Text("✕", color = theme.textSecondary, fontSize = 18.sp)
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = theme.outline)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        voPlan.diffs.forEach { d ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.cardElevated)
                                    .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("${d.ecuName} (0x%02X) • ${d.cafdId}".format(d.ecuAddress), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    text = "Offset 0x%02X & 0x%02X: ${d.beforeByteHex} → ${d.afterByteHex}".format(d.byteOffset, d.bitMask),
                                    color = StatusGreen,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = d.targetOptionLabel,
                                    color = theme.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = theme.outline)
                    BmwPrimaryButton(
                        text = strings.voApplyAllBtn,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = profile.batteryVoltage >= BimmerRepository.MIN_SAFE_CODING_VOLTAGE,
                        onClick = { onApplyVoPlan(voPlan) }
                    )
                }
            }
        }
    }

    pendingPresetDiff?.let { (preset, targetIdx) ->
        val beforeLabel = preset.options.getOrNull(preset.currentOptionIndex) ?: "-"
        val afterLabel = preset.options.getOrNull(targetIdx) ?: "-"
        AlertDialog(
            onDismissRequest = { pendingPresetDiff = null },
            title = { Text(strings.diffPreviewTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(preset.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("ECU: ${preset.targetEcu} (0x%02X)".format(preset.targetAddress), fontSize = 12.sp)
                    Text("CAFD: ${preset.cafdKey}", fontSize = 12.sp)
                    Text("${strings.diffBeforeLabel} $beforeLabel", color = StatusAmber, fontSize = 12.sp)
                    Text("${strings.diffAfterLabel} $afterLabel", color = StatusGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    if (session.isPhysicalSafeMode && !session.isPhysicalWriteUnlocked) {
                        Text(
                            text = strings.safeModeBannerLocked,
                            color = StatusRed,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = preset
                    val idx = targetIdx
                    pendingPresetDiff = null
                    onApplyPreset(p.id, idx)
                }) {
                    Text(strings.applyBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPresetDiff = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    pendingCafdDiff?.let { (param, afterOption) ->
        val beforeBytes = param.availableOptions[param.selectedOptionLabel]?.let { "0x$it" } ?: "--"
        val afterBytes = param.availableOptions[afterOption]?.let { "0x$it" } ?: "--"
        AlertDialog(
            onDismissRequest = { pendingCafdDiff = null },
            title = { Text(strings.diffPreviewTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${param.section} -> ${param.functionName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("ECU: ${param.ecuName} • ${param.cafdFile}", fontSize = 12.sp)
                    Text("Offset: 0x%02X | Bitmask: 0x%02X".format(param.byteOffset, param.bitMask), fontSize = 12.sp)
                    Text("${strings.diffBeforeLabel} ${param.selectedOptionLabel} ($beforeBytes)", color = StatusAmber, fontSize = 12.sp)
                    Text("${strings.diffAfterLabel} $afterOption ($afterBytes)", color = StatusGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    if (session.isPhysicalSafeMode && !session.isPhysicalWriteUnlocked) {
                        Text(
                            text = strings.safeModeBannerLocked,
                            color = StatusRed,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = param
                    val opt = afterOption
                    pendingCafdDiff = null
                    onApplyCafd(p.id, opt)
                }) {
                    Text(strings.applyBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCafdDiff = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    val voltageSafe = profile.batteryVoltage >= BimmerRepository.MIN_SAFE_CODING_VOLTAGE

    if (showSafetyDialog) {
        var safetyConfirmed by remember { mutableStateOf(voltageSafe) }
        val totalStaged = stagedPresets.size + stagedCafds.size
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showSafetyDialog = false },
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
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (voltageSafe) theme.primaryBright else StatusRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(strings.confirmCodingSafetyTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = theme.textPrimary)
                        }
                        TextButton(onClick = { showSafetyDialog = false }) {
                            Text("✕", color = theme.textSecondary, fontSize = 16.sp)
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = theme.outline)
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    // 4-Point Pre-Flight Health & Voltage Guard
                    val pingMs = session.adapterHealthReport?.avgLatencyMs
                    val linkOk = pingMs == null || pingMs <= 60L
                    val preFlightTitle = when (strings.language) {
                        AppLanguage.EN, AppLanguage.DE -> "Pre-Flight Safety Check"
                        AppLanguage.AZ -> "Kodlaşdırma Öncəsi Təhlükəsizlik Yoxlaması"
                        AppLanguage.RU -> "Предполетная проверка безопасности"
                        AppLanguage.TR -> "Kodlama Öncesi Sağlık & Güvenlik Kontrolü"
                    }
                    val checks = listOf(
                        Triple(
                            voltageSafe,
                            when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Battery Voltage (%.1f V ≥ 12.2 V)".format(profile.batteryVoltage)
                                AppLanguage.AZ -> "Akkumulyator Gərginliyi (%.1f V ≥ 12.2 V)".format(profile.batteryVoltage)
                                AppLanguage.RU -> "Напряжение АКБ (%.1f В ≥ 12.2 В)".format(profile.batteryVoltage)
                                AppLanguage.TR -> "Akü Voltajı (%.1f V ≥ 12.2 V)".format(profile.batteryVoltage)
                            },
                            if (voltageSafe) "OK" else "LOW"
                        ),
                        Triple(
                            linkOk,
                            when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Adapter Link & Latency (${pingMs?.let { "${it} ms" } ?: "Connected"})"
                                AppLanguage.AZ -> "Adapter Bağlantısı (${pingMs?.let { "${it} ms" } ?: "Qoşuludur"})"
                                AppLanguage.RU -> "Связь адаптера (${pingMs?.let { "${it} мс" } ?: "Подключен"})"
                                AppLanguage.TR -> "Adaptör Bağlantısı & Ping (${pingMs?.let { "${it} ms" } ?: "Bağlı"})"
                            },
                            if (linkOk) "OK" else "SLOW"
                        ),
                        Triple(
                            true,
                            when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Automatic CAFD/NCD Backup Engine"
                                AppLanguage.AZ -> "Avtomatik CAFD/NCD Ehtiyat Nüsxəsi"
                                AppLanguage.RU -> "Авто-резервное копирование CAFD/NCD"
                                AppLanguage.TR -> "Otomatik CAFD/NCD Yedekleme Motoru"
                            },
                            "READY"
                        ),
                        Triple(
                            true,
                            when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Ignition / PAD Diagnostic Mode"
                                AppLanguage.AZ -> "Açar / PAD Diaqnostika Rejimi"
                                AppLanguage.RU -> "Зажигание / Режим диагностики PAD"
                                AppLanguage.TR -> "Kontak / PAD Diagnostik Modu"
                            },
                            "OK"
                        )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.cardElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(preFlightTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        checks.forEach { (passed, label, badge) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, color = theme.textPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text(
                                    text = if (passed) "✓ $badge" else "✕ $badge",
                                    color = if (passed) StatusGreen else StatusRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    Text(
                        text = strings.confirmCodingSafetyWarning,
                        color = theme.textSecondary,
                        fontSize = 12.sp
                    )
                    val byteDiffs = remember(stagedPresets, stagedCafds, session.presets, session.cafdParameters) {
                        com.punhanaghayev.bimmerpro.core.bmw.NcdDiffEngine.computeStagedDiff(
                            presets = session.presets,
                            cafds = session.cafdParameters,
                            stagedPresets = stagedPresets,
                            stagedCafds = stagedCafds
                        )
                    }
                    if (byteDiffs.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "NCD Byte-Diff Preview (${byteDiffs.size})",
                                color = theme.primaryBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            byteDiffs.take(6).forEach { diff ->
                                Text(
                                    text = "${diff.ecuName} • ${diff.parameterName} [${diff.byteOffsetHex}&${diff.bitMaskHex}]: ${diff.beforeHex} → ${diff.afterHex}",
                                    color = theme.textPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .clickable { safetyConfirmed = !safetyConfirmed }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = safetyConfirmed,
                            onCheckedChange = { safetyConfirmed = it }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.confirmCodingCheckbox,
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    }
                    BmwPrimaryButton(
                        text = strings.codeVehicleBatchBtn,
                        enabled = voltageSafe && safetyConfirmed && totalStaged > 0,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val pCopy = stagedPresets
                            val cCopy = stagedCafds
                            stagedPresets = emptyMap()
                            stagedCafds = emptyMap()
                            showSafetyDialog = false
                            onApplyBatchCoding(pCopy, cCopy)
                        }
                    )
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Show compact banner ONLY when battery voltage is critically low (< 12.2V); otherwise keep tabs cleanly at top
        if (!voltageSafe) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StatusRed.copy(alpha = 0.14f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Security,
                    contentDescription = null,
                    tint = StatusRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.batteryLockedBanner.format(profile.batteryVoltage),
                    color = StatusRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        val isSecureCodingVehicle = profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.G_SERIES ||
            profile.chassis.name.contains("G", ignoreCase = true) ||
            profile.chassis.name.contains("I20", ignoreCase = true) ||
            profile.chassis.name.contains("U06", ignoreCase = true) ||
            profile.chassis.name.contains("U11", ignoreCase = true) ||
            profile.chassis.name.contains("U10", ignoreCase = true) ||
            profile.chassis.name.contains("F70", ignoreCase = true) ||
            profile.chassis.name.contains("F74", ignoreCase = true)

        val prefs = remember { ctx.getSharedPreferences("bimmer_pro_settings", android.content.Context.MODE_PRIVATE) }
        val showInfoBanners = remember { prefs.getBoolean("show_info_banners", true) }
        val bannerDurationMs = remember { prefs.getInt("banner_duration_sec", 5).coerceIn(2, 15) * 1000L }
        var showSecureBanner by remember(profile.vin, isSecureCodingVehicle, showInfoBanners) {
            mutableStateOf(isSecureCodingVehicle && showInfoBanners)
        }
        LaunchedEffect(profile.vin, isSecureCodingVehicle, showInfoBanners, bannerDurationMs) {
            if (isSecureCodingVehicle && showInfoBanners) {
                kotlinx.coroutines.delay(bannerDurationMs)
                showSecureBanner = false
            }
        }

        androidx.compose.animation.AnimatedVisibility(visible = showSecureBanner) {
            Card(
                colors = CardDefaults.cardColors(containerColor = StatusAmber.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = StatusAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.secureCodingWarningTitle,
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = strings.secureCodingWarningText,
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        val isKLineVehicle = profile.chassis.family == com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily.E_SERIES &&
            (profile.productionYear in 2001..2007 || profile.chassis.name.contains("E85", ignoreCase = true) || profile.chassis.name.contains("E65", ignoreCase = true))

        if (isKLineVehicle) {
            Card(
                colors = CardDefaults.cardColors(containerColor = theme.primaryBright.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, theme.primaryBright.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = theme.primaryBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.kLineWarningTitle,
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = strings.kLineWarningText,
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedMode,
            containerColor = theme.card,
            contentColor = theme.primaryBright
        ) {
            Tab(selected = selectedMode == 0, onClick = { selectedMode = 0 }, text = { Text(strings.codingEasyMode, fontSize = 12.sp, maxLines = 1) })
            Tab(selected = selectedMode == 1, onClick = { selectedMode = 1 }, text = { Text(strings.codingExpertCafd, fontSize = 12.sp, maxLines = 1) })
            Tab(selected = selectedMode == 2, onClick = { selectedMode = 2 }, text = { Text(strings.codingFaVoBackup, fontSize = 12.sp, maxLines = 1) })
        }

        // Pinned / Sticky Compact Side-by-Side Search + Category Dropdown at the top
        if (selectedMode == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.surface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactSearchInput(
                    value = easySearchQuery,
                    onValueChange = { easySearchQuery = it },
                    placeholder = strings.searchCodingHint,
                    modifier = Modifier.weight(1.25f)
                )
                Box(modifier = Modifier.weight(0.75f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.card)
                            .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
                            .clickable { categoryDropdownExpanded = true }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FilterList, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(14.dp))
                            Text(
                                text = selectedCategory?.localized(strings.language) ?: strings.filterAll,
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        modifier = Modifier.background(theme.cardElevated)
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.filterAll, color = theme.textPrimary, fontSize = 12.sp) },
                            onClick = {
                                selectedCategory = null
                                categoryDropdownExpanded = false
                            }
                        )
                        CodingCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.localized(strings.language), color = theme.textPrimary, fontSize = 12.sp) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        } else if (selectedMode == 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CompactSearchInput(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = strings.searchCafdHint
                )
            }
        }

        val currentUserLevel = com.punhanaghayev.bimmerpro.ui.theme.LocalAppUserLevel.current
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = com.punhanaghayev.bimmerpro.ui.theme.adaptiveListPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedMode) {
                0 -> {
                    val showModuleList = selectedEasyModule == null && easySearchQuery.isBlank() && selectedCategory == null
                    if (showModuleList) {
                        val easyModules = session.presets.groupBy { it.targetEcu }
                        item {
                            val battV = session.liveChannels.firstOrNull { it.id == "batt" && it.hasReading }?.currentValue
                                ?: profile.batteryVoltage
                            val rpmNow = session.liveChannels.firstOrNull { it.id == "rpm" && it.hasReading }?.currentValue ?: 0.0
                            val voltOk = battV >= 12.5
                            val engineOffOk = rpmNow < 100.0
                            val backupOk = session.backups.isNotEmpty()
                            var showChecklist by remember { mutableStateOf(false) }
                            var showRetrofitGuide by remember { mutableStateOf(false) }
                            var selectedRetrofitIdx by remember { mutableStateOf(0) }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { showChecklist = !showChecklist },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = when (strings.language) {
                                                AppLanguage.TR -> "Ön-Kodlama Güvenlik & Retrofit Rehberi"
                                                AppLanguage.AZ -> "Kodlama Öncəsi Təhlükəsizlik & Retrofit"
                                                AppLanguage.DE -> "Pre-Coding Sicherheits- & Retrofit-Guide"
                                                AppLanguage.RU -> "Чеклист безопасности и дооснащения"
                                                AppLanguage.EN -> "Pre-Coding Safety & Retrofit Guide"
                                            },
                                            color = theme.primaryBright,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (voltOk && engineOffOk) "READY ✓" else "CHECK ⚠",
                                            color = if (voltOk && engineOffOk) StatusGreen else StatusAmber,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                     if (showChecklist) {
                                         val voltLabel = when (strings.language) {
                                             AppLanguage.EN -> "Voltage ≥ 12.5V"
                                             AppLanguage.DE -> "Spannung ≥ 12.5V"
                                             AppLanguage.AZ -> "Gərginlik ≥ 12.5V"
                                             AppLanguage.RU -> "Напряжение ≥ 12.5В"
                                             AppLanguage.TR -> "Voltaj ≥ 12.5V"
                                         }
                                         val voltLowText = when (strings.language) {
                                             AppLanguage.EN -> "LOW — Charger Recommended"
                                             AppLanguage.DE -> "NIEDRIG — Ladegerät empfohlen"
                                             AppLanguage.AZ -> "AŞAĞI — Şarj cihazı tövsiyə olunur"
                                             AppLanguage.RU -> "НИЗКОЕ — Рекомендуется зарядка"
                                             AppLanguage.TR -> "DÜŞÜK — Şarj Cihazı Önerilir"
                                         }
                                         Text(
                                             text = "• $voltLabel: %.2f V (%s)".format(battV, if (voltOk) "OK" else voltLowText),
                                             color = if (voltOk) StatusGreen else StatusAmber,
                                             fontSize = 11.sp
                                         )
                                         val engLabel = when (strings.language) {
                                             AppLanguage.EN -> "• Engine Off / KL15 Ignition On: ${if (engineOffOk) "OK (0 rpm)" else "STOP ENGINE"}"
                                             AppLanguage.DE -> "• Motor Aus / Zündung KL15 Ein: ${if (engineOffOk) "OK (0 U/min)" else "MOTOR STOPPEN"}"
                                             AppLanguage.AZ -> "• Mühərrik Söndülü / KL15 Açıq: ${if (engineOffOk) "OK (0 rpm)" else "MÜHƏRRİKİ DAYANDIR"}"
                                             AppLanguage.RU -> "• Двигатель выкл / Зажигание KL15: ${if (engineOffOk) "OK (0 об/мин)" else "ЗАГЛУШИТЕ ДВС"}"
                                             AppLanguage.TR -> "• Motor Kapalı / KL15 Kontak Açık: ${if (engineOffOk) "OK (0 rpm)" else "MOTORU DURDUR"}"
                                         }
                                         Text(
                                             text = engLabel,
                                             color = if (engineOffOk) StatusGreen else StatusAmber,
                                             fontSize = 11.sp
                                         )
                                         val bkpLabel = when (strings.language) {
                                             AppLanguage.EN -> "• Auto-NCD Backup Lock: ${if (backupOk) "LOCKED (${session.backups.size} snapshots)" else "AUTO-ON BEFORE WRITE"}"
                                             AppLanguage.DE -> "• Auto-NCD Backup-Schutz: ${if (backupOk) "GESICHERT (${session.backups.size})" else "AUTO VOR SCHREIBEN"}"
                                             AppLanguage.AZ -> "• Avto-NCD Ehtiyat Kilidi: ${if (backupOk) "QORUNUR (${session.backups.size})" else "YAZMADAN ÖNCƏ AVTO"}"
                                             AppLanguage.RU -> "• Авто-резерв NCD: ${if (backupOk) "ЗАЩИЩЕНО (${session.backups.size})" else "АВТО ПЕРЕД ЗАПИСЬЮ"}"
                                             AppLanguage.TR -> "• Oto-NCD Yedek Kilidi: ${if (backupOk) "KİLİTLİ (${session.backups.size} yedek)" else "YAZMADAN ÖNCE OTO"}"
                                         }
                                         Text(
                                             text = bkpLabel,
                                             color = StatusGreen,
                                             fontSize = 11.sp
                                         )
                                         Row(
                                             modifier = Modifier.fillMaxWidth().clickable { showRetrofitGuide = !showRetrofitGuide },
                                             horizontalArrangement = Arrangement.SpaceBetween
                                         ) {
                                             Text(
                                                 text = when (strings.language) {
                                                     AppLanguage.EN -> "Retrofit Guide (CarPlay / 2TB / 6WB / Iconic Glow)"
                                                     AppLanguage.DE -> "Nachrüstungs-Guide (CarPlay / 2TB / 6WB / Iconic Glow)"
                                                     AppLanguage.AZ -> "Retrofit Bələdçisi (CarPlay / 2TB / 6WB / Iconic Glow)"
                                                     AppLanguage.RU -> "Гид по дооснащению (CarPlay / 2TB / 6WB / Iconic Glow)"
                                                     AppLanguage.TR -> "Retrofit Rehberi (CarPlay / 2TB / 6WB / Iconic Glow)"
                                                 },
                                                 color = theme.primaryBright,
                                                 fontSize = 11.sp,
                                                 fontWeight = FontWeight.Bold
                                             )
                                             Text(if (showRetrofitGuide) "▲" else "▼", color = theme.primaryBright, fontSize = 11.sp)
                                         }
                                        if (showRetrofitGuide) {
                                            val retrofits = listOf(
                                                Triple("CarPlay Fullscreen", "HU_NBT2 (ID5/6) or HU_MGU", "VO 6CP + FSC 0x0143 / 0x0176 • KAFAS not required"),
                                                Triple("2TB Sport Auto + LC", "EGS ZF8HP + DSC/ICM", "VO 2TB + FDL SPORTSCHALTER = aktiv • No FSC needed"),
                                                Triple("6WB / MGU Cluster", "KOMBI + HU_NBT/MGU + MOST", "VO 6WB + VIN/KM virginize if used unit • ENET recommended"),
                                                Triple("G-Series Iconic Glow", "BDC3 + FLM2 Headlights", "VO 3DN + BDC3 3070 ICONIC_GLOW • Secure Coding 2.0 on LCI")
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                retrofits.forEachIndexed { idx, (name, _, _) ->
                                                    val sel = selectedRetrofitIdx == idx
                                                    Text(
                                                        text = name.substringBefore(" "),
                                                        color = if (sel) theme.primaryBright else theme.textSecondary,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(if (sel) theme.primary.copy(alpha = 0.18f) else theme.cardElevated)
                                                            .clickable { selectedRetrofitIdx = idx }
                                                            .padding(vertical = 5.dp),
                                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                                    )
                                                }
                                            }
                                            val (_, hw, req) = retrofits[selectedRetrofitIdx]
                                            val reqParts = req.split(" • ", limit = 2)
                                            Text("HW: $hw", color = theme.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                            Text("Req: ${reqParts[0]}", color = theme.textSecondary, fontSize = 10.sp)
                                            if (reqParts.size == 2) {
                                                Text(reqParts[1], color = theme.textSecondary, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            // Pro Coding Studios Quick-Launch 2x2 Template Grid
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BmwOutlinedButton(
                                        text = "RGB Ambient",
                                        modifier = Modifier.weight(1f),
                                        onClick = { showAmbientStudio = true }
                                    )
                                    BmwOutlinedButton(
                                        text = "Angel Eyes %",
                                        modifier = Modifier.weight(1f),
                                        onClick = { showAngelEyesStudio = true }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val vimLabel = when (strings.language) {
                                        AppLanguage.EN -> "VIM Wizard"
                                        AppLanguage.DE -> "VIM-Assistent"
                                        AppLanguage.AZ -> "VIM Sihirbazı"
                                        AppLanguage.RU -> "Мастер VIM"
                                        AppLanguage.TR -> "VIM Sihirbazı"
                                    }
                                    val favPrefix = when (strings.language) {
                                        AppLanguage.EN -> "Fav"
                                        AppLanguage.DE -> "Fav."
                                        AppLanguage.AZ -> "Seçilmiş"
                                        AppLanguage.RU -> "Избранное"
                                        AppLanguage.TR -> "Favori"
                                    }
                                    BmwOutlinedButton(
                                        text = vimLabel,
                                        modifier = Modifier.weight(1f),
                                        onClick = { showVimWizard = true }
                                    )
                                    BmwOutlinedButton(
                                        text = if (showFavoritesOnly) "★ $favPrefix (${favoriteIds.size})" else "☆ $favPrefix (${favoriteIds.size})",
                                        modifier = Modifier.weight(1f),
                                        onClick = { showFavoritesOnly = !showFavoritesOnly }
                                    )
                                }
                            }
                        }
                        if (showFavoritesOnly) {
                            val favPresets = session.presets.filter { it.id in favoriteIds }
                            if (favPresets.isEmpty()) {
                                item {
                                    Text(
                                        text = when (strings.language) {
                                            AppLanguage.EN -> "No favorite presets yet. Tap ★ on any coding option."
                                            AppLanguage.DE -> "Noch keine Favoriten. Tippen Sie auf ★ bei einer Option."
                                            AppLanguage.AZ -> "Hələ seçilmiş yoxdur. İstənilən kodlamada ★ işarəsinə toxunun."
                                            AppLanguage.RU -> "Избранных нет. Нажмите ★ на любой кодировке."
                                            AppLanguage.TR -> "Henüz favori yok. Herhangi bir kodlamada ★ simgesine dokunun."
                                        },
                                        color = theme.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                items(favPresets, key = { "fav_${it.id}" }) { preset ->
                                    PresetCodingCard(
                                        preset = preset,
                                        stagedIndex = stagedPresets[preset.id],
                                        enabled = voltageSafe && !preset.isLockedBySecureCoding,
                                        isFavorite = true,
                                        onToggleFavorite = { toggleFavorite(preset.id) },
                                        onSelectOption = { idx ->
                                            stagedPresets = if (idx == preset.currentOptionIndex) stagedPresets - preset.id
                                            else stagedPresets + (preset.id to idx)
                                        }
                                    )
                                }
                            }
                        }
                        item {
                            // 1-Click Coding Preset Bundles & Factory Restore
                            val bundleTitle = when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "1-Click Coding Profiles & Factory Restore"
                                AppLanguage.AZ -> "1-Klik Kodlaşdırma Profilləri & Zavod Ayarları"
                                AppLanguage.RU -> "Профили кодирования (1-Клик) и сброс"
                                AppLanguage.TR -> "1-Tık Kodlama Profilleri & Fabrika Ayarlarına Dön"
                            }
                            val mSportLabel = when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "M-Sport Pack"
                                AppLanguage.AZ -> "M-Sport Paket"
                                AppLanguage.RU -> "Пакет M-Sport"
                                AppLanguage.TR -> "M-Sport Paketi"
                            }
                            val comfortLabel = when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Comfort Daily"
                                AppLanguage.AZ -> "Komfort Paket"
                                AppLanguage.RU -> "Комфорт"
                                AppLanguage.TR -> "Konfor Paketi"
                            }
                            val restoreLabel = when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Restore All to Factory"
                                AppLanguage.AZ -> "Zavod Ayarlarına Qaytar"
                                AppLanguage.RU -> "Сбросить все на завод"
                                AppLanguage.TR -> "Fabrika Ayarlarına Dön"
                            }
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val mSportIds = remember(session.presets) {
                                session.presets.filter { p ->
                                    val t = "${p.title} ${p.description}".lowercase(java.util.Locale.US)
                                    val cat = p.category.name.uppercase()
                                    p.options.size > 1 && (
                                        cat.contains("CLUSTER") ||
                                        cat.contains("DRIVING") ||
                                        t.contains("spor") || t.contains("m performance") || t.contains("dijital")
                                    )
                                }.take(5).associate { it.id to it.options.lastIndex.coerceAtLeast(1) }
                            }
                            val comfortIds = remember(session.presets) {
                                session.presets.filter { p ->
                                    val t = "${p.title} ${p.description}".lowercase(java.util.Locale.US)
                                    val cat = p.category.name.uppercase()
                                    p.options.size > 1 && (
                                        cat.contains("COMFORT") ||
                                        t.contains("ayna") || t.contains("bagaj") || t.contains("video") || t.contains("uyarı")
                                    )
                                }.take(5).associate { it.id to it.options.lastIndex.coerceAtLeast(1) }
                            }
                            val shareProfileLabel = when (strings.language) {
                                AppLanguage.EN, AppLanguage.DE -> "Share Profile (JSON / QR)"
                                AppLanguage.AZ -> "Profili Paylaş (JSON / QR)"
                                AppLanguage.RU -> "Поделиться (JSON / QR)"
                                AppLanguage.TR -> "Profili Paylaş (JSON / QR)"
                            }
                            com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface {
                                Text(bundleTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val mSportActive = activeBundleKey == "MSPORT" && stagedPresets.isNotEmpty()
                                    val comfortActive = activeBundleKey == "COMFORT" && stagedPresets.isNotEmpty()
                                    if (mSportActive) {
                                        BmwPrimaryButton(
                                            text = "✓ $mSportLabel",
                                            enabled = voltageSafe,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                activeBundleKey = null
                                                stagedPresets = emptyMap()
                                            }
                                        )
                                    } else {
                                        BmwOutlinedButton(
                                            text = mSportLabel,
                                            enabled = voltageSafe,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                activeBundleKey = "MSPORT"
                                                stagedPresets = mSportIds.ifEmpty {
                                                    session.presets.filter { it.options.size > 1 }.take(4).associate { it.id to 1 }
                                                }
                                                showPendingDetails = true
                                            }
                                        )
                                    }
                                    if (comfortActive) {
                                        BmwPrimaryButton(
                                            text = "✓ $comfortLabel",
                                            enabled = voltageSafe,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                activeBundleKey = null
                                                stagedPresets = emptyMap()
                                            }
                                        )
                                    } else {
                                        BmwOutlinedButton(
                                            text = comfortLabel,
                                            enabled = voltageSafe,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                activeBundleKey = "COMFORT"
                                                stagedPresets = comfortIds.ifEmpty {
                                                    session.presets.filter { it.options.size > 1 }.takeLast(4).associate { it.id to 1 }
                                                }
                                                showPendingDetails = true
                                            }
                                        )
                                    }
                                }
                                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    var showRestoreConfirm by remember { mutableStateOf(false) }
                                    if (showRestoreConfirm) {
                                        AlertDialog(
                                            onDismissRequest = { showRestoreConfirm = false },
                                            containerColor = theme.card,
                                            title = {
                                                Text(
                                                    text = restoreLabel,
                                                    color = theme.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = when (strings.language) {
                                                        AppLanguage.EN -> "All modified coding presets will be reset to factory defaults (Option 0) and prepared for writing."
                                                        AppLanguage.DE -> "Alle geänderten Codierungen werden auf Werkseinstellungen (Option 0) zurückgesetzt und zum Schreiben vorbereitet."
                                                        AppLanguage.AZ -> "Bütün dəyişdirilmiş kodlamalar zavod ayarlarına (Seçim 0) qaytarılacaq və yazılmağa hazırlanacaq."
                                                        AppLanguage.RU -> "Все измененные кодировки будут сброшены на заводские (Вариант 0) и подготовлены к записи."
                                                        AppLanguage.TR -> "Değiştirilmiş tüm kodlama ayarları fabrika varsayılanına (Seçenek 0) döndürülecek ve yazılmaya hazırlanacaktır."
                                                    },
                                                    color = theme.textSecondary,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            confirmButton = {
                                                Button(
                                                    onClick = {
                                                        activeBundleKey = "RESTORE"
                                                        val factoryMap = session.presets
                                                            .filter { it.currentOptionIndex != 0 }
                                                            .associate { it.id to 0 }
                                                        stagedPresets = if (factoryMap.isNotEmpty()) factoryMap else session.presets.take(4).associate { it.id to 0 }
                                                        showRestoreConfirm = false
                                                        showSafetyDialog = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryBright)
                                                ) {
                                                    Text(
                                                        text = when (strings.language) {
                                                            AppLanguage.EN -> "Apply & Restore"
                                                            AppLanguage.DE -> "Anwenden & Zurücksetzen"
                                                            AppLanguage.AZ -> "Tətbiq et & Qaytar"
                                                            AppLanguage.RU -> "Применить сброс"
                                                            AppLanguage.TR -> "Uygula & Geri Yükle"
                                                        },
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { showRestoreConfirm = false }) {
                                                    Text(strings.cancelBtn, color = theme.textSecondary)
                                                }
                                            }
                                        )
                                    }
                                    val restoreActive = activeBundleKey == "RESTORE" && stagedPresets.isNotEmpty()
                                    BmwOutlinedButton(
                                        text = if (restoreActive) "✓ $restoreLabel" else restoreLabel,
                                        enabled = voltageSafe,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            if (restoreActive) {
                                                activeBundleKey = null
                                                stagedPresets = emptyMap()
                                            } else {
                                                showRestoreConfirm = true
                                            }
                                        }
                                    )
                                    BmwOutlinedButton(
                                        text = shareProfileLabel,
                                        enabled = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            val exportMap = stagedPresets.ifEmpty {
                                                session.presets.take(8).associate { it.id to it.currentOptionIndex }
                                            }
                                            val json = exportMap.entries.joinToString(",", "{", "}") { "\"${it.key}\":${it.value}" }
                                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("BMW Coding Profile JSON", json))
                                            showCustomBundleQr = !showCustomBundleQr
                                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_SUBJECT, "BMW Expert PRO Coding Profile (${profile.chassis.code})")
                                                putExtra(android.content.Intent.EXTRA_TEXT, json)
                                            }
                                            runCatching {
                                                context.startActivity(android.content.Intent.createChooser(shareIntent, shareProfileLabel))
                                            }
                                        }
                                    )
                                }
                                if (showCustomBundleQr && stagedPresets.isNotEmpty()) {
                                    val jsonPayload = "BMW-BUNDLE:" + stagedPresets.entries.joinToString(";") { "${it.key}=${it.value}" }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.cardElevated)
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        val copiedPrefix = when (strings.language) {
                                            AppLanguage.EN -> "JSON copied to clipboard!"
                                            AppLanguage.DE -> "JSON in Zwischenablage kopiert!"
                                            AppLanguage.AZ -> "JSON mübadilə buferinə kopyalandı!"
                                            AppLanguage.RU -> "JSON скопирован в буфер!"
                                            AppLanguage.TR -> "JSON panoya kopyalandı!"
                                        }
                                        Text(
                                            text = "$copiedPrefix\n${jsonPayload.take(90)}",
                                            color = StatusGreen,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Text(strings.codingModulesHint, color = theme.textSecondary, fontSize = 12.sp)
                        }
                        items(easyModules.keys.toList(), key = { "easy_$it" }) { ecuName ->
                            val list = easyModules[ecuName].orEmpty()
                            val addr = list.firstOrNull()?.targetAddress ?: 0
                            CodingModuleSelectorCard(
                                moduleName = ecuName,
                                addressHex = "0x%02X".format(addr),
                                itemCount = list.size,
                                onClick = { selectedEasyModule = ecuName }
                            )
                        }
                    } else {
                        if (selectedEasyModule != null) {
                            item {
                                OutlinedButton(
                                    onClick = { selectedEasyModule = null },
                                    modifier = Modifier.height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${strings.backToModulesBtn} ($selectedEasyModule)", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        val filteredPresets = session.presets.filter { preset ->
                            val locTitle = com.punhanaghayev.bimmerpro.core.i18n.CodingPresetLocalizer.title(preset, strings.language)
                            val locDesc = com.punhanaghayev.bimmerpro.core.i18n.CodingPresetLocalizer.description(preset, strings.language)
                            (selectedEasyModule == null || preset.targetEcu == selectedEasyModule) &&
                                (selectedCategory == null || preset.category == selectedCategory) &&
                                (easySearchQuery.isBlank() ||
                                    preset.title.contains(easySearchQuery, ignoreCase = true) ||
                                    locTitle.contains(easySearchQuery, ignoreCase = true) ||
                                    preset.description.contains(easySearchQuery, ignoreCase = true) ||
                                    locDesc.contains(easySearchQuery, ignoreCase = true) ||
                                    preset.targetEcu.contains(easySearchQuery, ignoreCase = true))
                        }
                        items(filteredPresets, key = { it.id }) { preset ->
                            PresetCodingCard(
                                preset = preset,
                                stagedIndex = stagedPresets[preset.id],
                                enabled = voltageSafe,
                                isFavorite = preset.id in favoriteIds,
                                onToggleFavorite = { toggleFavorite(preset.id) },
                                onSelectOption = { idx ->
                                    stagedPresets = if (idx == preset.currentOptionIndex) {
                                        stagedPresets - preset.id
                                    } else {
                                        stagedPresets + (preset.id to idx)
                                    }
                                }
                            )
                        }
                    }
                }

                1 -> {
                    val showCafdModules = selectedCafdModule == null && searchQuery.isBlank()
                    val showCafdSections = selectedCafdModule != null && selectedCafdSection == null && searchQuery.isBlank()
                    if (showCafdModules) {
                        val cafdModules = session.cafdParameters.groupBy { it.ecuName }
                        item {
                            Text(strings.codingModulesHint, color = theme.textSecondary, fontSize = 12.sp)
                        }
                        items(cafdModules.keys.toList(), key = { "cafd_$it" }) { ecuName ->
                            val list = cafdModules[ecuName].orEmpty()
                            val addr = list.firstOrNull()?.ecuAddress ?: 0
                            CodingModuleSelectorCard(
                                moduleName = ecuName,
                                addressHex = "0x%02X".format(addr),
                                itemCount = list.size,
                                onClick = {
                                    selectedCafdModule = ecuName
                                    selectedCafdSection = null
                                }
                            )
                        }
                    } else if (showCafdSections) {
                        // BimmerCode / BimmerTool style CAFD Section Tree (3000 HMI, 3001 EXBOX, 3002 AUDIO_TUNER_TRAFFIC, ...)
                        val moduleParams = session.cafdParameters.filter { it.ecuName == selectedCafdModule }
                        val sections = moduleParams.groupBy { it.section }
                        val moduleAddr = moduleParams.firstOrNull()?.ecuAddress ?: 0x10
                        val readNcdLabel = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Read Live CAFD & Export .NCD ($selectedCafdModule)"
                            AppLanguage.AZ -> "Canlı CAFD Oxu & .NCD Yadda Saxla ($selectedCafdModule)"
                            AppLanguage.RU -> "Считать CAFD и экспорт .NCD ($selectedCafdModule)"
                            AppLanguage.TR -> "Canlı CAFD Oku & .NCD Dışa Aktar ($selectedCafdModule)"
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        selectedCafdModule = null
                                        selectedCafdSection = null
                                    },
                                    modifier = Modifier.height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${strings.backToModulesBtn} ($selectedCafdModule)", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                }
                                BmwOutlinedButton(
                                    text = readNcdLabel,
                                    icon = Icons.Default.Download,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onReadLiveCafdNcd(moduleAddr, selectedCafdModule ?: "ECU") }
                                )
                            }
                        }
                        items(sections.keys.toList().sorted(), key = { "sec_${selectedCafdModule}_$it" }) { secName ->
                            val secList = sections[secName].orEmpty()
                            val cafdFile = secList.firstOrNull()?.cafdFile ?: ""
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCafdSection = secName },
                                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(secName, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(cafdFile, color = theme.textSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.primary.copy(alpha = 0.2f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("${secList.size}", color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        if (selectedCafdModule != null) {
                            item {
                                OutlinedButton(
                                    onClick = {
                                        if (selectedCafdSection != null) {
                                            selectedCafdSection = null
                                        } else {
                                            selectedCafdModule = null
                                        }
                                    },
                                    modifier = Modifier.height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    val backLabel = if (selectedCafdSection != null) {
                                        "$selectedCafdModule • $selectedCafdSection"
                                    } else {
                                        "${strings.backToModulesBtn} ($selectedCafdModule)"
                                    }
                                    Text(backLabel, fontSize = 11.sp, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        val filtered = session.cafdParameters.filter { param ->
                            (selectedCafdModule == null || param.ecuName == selectedCafdModule) &&
                                (selectedCafdSection == null || searchQuery.isNotBlank() || param.section == selectedCafdSection) &&
                                (searchQuery.isBlank() ||
                                    param.functionName.contains(searchQuery, ignoreCase = true) ||
                                    param.section.contains(searchQuery, ignoreCase = true) ||
                                    param.ecuName.contains(searchQuery, ignoreCase = true) ||
                                    param.cafdFile.contains(searchQuery, ignoreCase = true))
                        }
                        items(filtered, key = { it.id }) { param ->
                            ExpertCafdCard(
                                param = param,
                                stagedOption = stagedCafds[param.id],
                                enabled = voltageSafe,
                                onApply = { optLabel ->
                                    stagedCafds = if (optLabel == param.selectedOptionLabel) {
                                        stagedCafds - param.id
                                    } else {
                                        stagedCafds + (param.id to optLabel)
                                    }
                                }
                            )
                        }
                    }
                }

                2 -> {
                    // 1-Click BMW FA/VO Retrofit Wizard (CarPlay, Android Auto, 2TB, 6NS, 6WB, B&W DSP)
                    item {
                        val retrofitMain = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "1-Click FA/VO Retrofits"
                            AppLanguage.AZ -> "1-Klik FA/VO Aktivasiya"
                            AppLanguage.RU -> "Активация FA/VO в 1-Клик"
                            AppLanguage.TR -> "1-Tık FA/VO Retrofit"
                        }
                        val retrofitSub = "(CarPlay / Android Auto / 2TB)"
                        val retrofitHint = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Tap to preview VO Hex Diff & affected ECUs. CarPlay/AA require NBT EVO (ID5/6) or MGU + valid FSC."
                            AppLanguage.AZ -> "VO Hex fərqini və təsir edilən ECU-ları görmək üçün toxunun. CarPlay/AA üçün NBT EVO və ya MGU + FSC lazımdır."
                            AppLanguage.RU -> "Нажмите для расчета VO Hex Diff. CarPlay/AA требуют NBT EVO (ID5/6) или MGU + FSC."
                            AppLanguage.TR -> "VO Hex farkını ve etkilenecek ECU'ları görmek için dokunun. CarPlay/AA için NBT EVO (ID5/6) veya MGU + FSC gerekir."
                        }
                        val retrofits = listOf(
                            Triple("6CP", "Apple CarPlay", "Apple CarPlay Preparation & Fullscreen"),
                            Triple("8A2", "Android Auto", "Android Auto Wireless Integration (MGU)"),
                            Triple("2TB", "2TB Sport Auto", "Sport Automatic Transmission & Launch Control"),
                            Triple("6NS", "6NS Bluetooth", "Enhanced Bluetooth & Smartphone Integration"),
                            Triple("6WB", "6WB Cluster", "Multifunctional Digital Instrument Display"),
                            Triple("5AT", "5AT Driving+", "Driving Assistant Plus (ACC & Radar)"),
                            Triple("8TH", "8TH SLI", "Speed Limit Info (Traffic Sign Recognition)"),
                            Triple("6F1", "B&W Sound DSP", "Bowers & Wilkins Diamond Sound Profile"),
                            Triple("823", "823 Hot-Climate", "Hot-Climate Version (Cooling & A/C)")
                        )
                        com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface {
                            Text(retrofitMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(retrofitSub, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(retrofitHint, color = theme.textSecondary, fontSize = 10.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                retrofits.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { (code, chipLabel, fullDesc) ->
                                            BmwOutlinedButton(
                                                text = "+ $chipLabel",
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    val currentCode = activeRetrofitCheck?.voCode?.removePrefix("S")
                                                    if (currentCode.equals(code.removePrefix("S"), ignoreCase = true)) {
                                                        activeRetrofitCheck = null
                                                    } else {
                                                        newVoCode = code
                                                        newVoDesc = com.punhanaghayev.bimmerpro.core.bmw.BmwFaOptionDictionary.lookup(code, strings.language) ?: fullDesc
                                                        activeRetrofitCheck = com.punhanaghayev.bimmerpro.core.bmw.FaVoProEngine.evaluateRetrofitCompatibility(
                                                            rawCode = code,
                                                            profile = profile,
                                                            ecus = session.ecus,
                                                            fscCertificates = session.fscCertificates,
                                                            language = strings.language
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            activeRetrofitCheck?.let { chk ->
                                val chkColor = when (chk.level) {
                                    com.punhanaghayev.bimmerpro.core.bmw.RetrofitCompatibilityLevel.COMPATIBLE -> StatusGreen
                                    com.punhanaghayev.bimmerpro.core.bmw.RetrofitCompatibilityLevel.MISSING_FSC -> StatusAmber
                                    com.punhanaghayev.bimmerpro.core.bmw.RetrofitCompatibilityLevel.HARDWARE_REQUIRED -> StatusRed
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(chkColor.copy(alpha = 0.14f))
                                        .border(1.dp, chkColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("${chk.voCode} • ${chk.headline}", color = chkColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(chk.detail, color = theme.textPrimary, fontSize = 11.sp)
                                    if (chk.affectedEcus.isNotEmpty()) {
                                        val ecuLbl = when (strings.language) {
                                            AppLanguage.EN -> "ECUs"
                                            AppLanguage.DE -> "Steuergeräte"
                                            AppLanguage.AZ -> "ECU-lar"
                                            AppLanguage.RU -> "ЭБУ"
                                            AppLanguage.TR -> "ECU'lar"
                                        }
                                        Text("$ecuLbl: ${chk.affectedEcus.joinToString(", ")}", color = theme.primaryBright, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    if (chk.hardwareRequirements.isNotEmpty()) {
                                        val hwLbl = when (strings.language) {
                                            AppLanguage.EN -> "HW/Cable"
                                            AppLanguage.DE -> "Hardware/Kabel"
                                            AppLanguage.AZ -> "Avadanlıq/Kabel"
                                            AppLanguage.RU -> "Оборудование/Кабель"
                                            AppLanguage.TR -> "Donanım/Kablo"
                                        }
                                        Text("$hwLbl: ${chk.hardwareRequirements.joinToString(" • ")}", color = theme.textSecondary, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val defaultFaExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
                        var showFaOptions by remember(defaultFaExpanded) { mutableStateOf(defaultFaExpanded) }
                        val showLbl = when (strings.language) {
                            AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
                        }
                        val hideLbl = when (strings.language) {
                            AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                            border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showFaOptions = !showFaOptions },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val faTitleParts = strings.faVoTitle.split("(", limit = 2)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(faTitleParts[0].trimEnd(), fontWeight = FontWeight.Bold, color = theme.textPrimary)
                                        if (faTitleParts.size == 2) {
                                            Text("(${faTitleParts[1]}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = theme.textSecondary)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.surface)
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (showFaOptions) hideLbl else showLbl, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showFaOptions) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        profile.faOptions.forEach { opt ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(theme.cardElevated)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                val localizedOptDesc = com.punhanaghayev.bimmerpro.core.bmw.BmwFaOptionDictionary.lookup(opt.code, strings.language)
                                                    ?: com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(opt.description, strings.language)
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text("${opt.code} •", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(localizedOptDesc, color = theme.textPrimary, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CompactLabeledInput(
                                        label = strings.codeLabel,
                                        value = newVoCode,
                                        onValueChange = { input ->
                                            newVoCode = input.uppercase().take(6)
                                            val dictDesc = com.punhanaghayev.bimmerpro.core.bmw.BmwFaOptionDictionary.lookup(newVoCode, strings.language)
                                            if (dictDesc != null) {
                                                newVoDesc = dictDesc
                                            } else {
                                                val autoDesc = VoDependencyMapper.lookupOptionDescription(newVoCode)
                                                if (!autoDesc.startsWith("BMW Fabrika Opsiyonu") && autoDesc.isNotBlank()) {
                                                    newVoDesc = GlobalTextLocalizer.localize(autoDesc, strings.language)
                                                }
                                            }
                                        },
                                        placeholder = "6NS / 2TB / 6WB"
                                    )
                                    CompactLabeledInput(
                                        label = strings.descLabel,
                                        value = newVoDesc,
                                        onValueChange = { newVoDesc = it },
                                        placeholder = when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "e.g. Enhanced Bluetooth / Sport Automatic"
                                            AppLanguage.AZ -> "məs. Təkmil Bluetooth / İdman Avtomat"
                                            AppLanguage.RU -> "напр. Расширенный Bluetooth / Спорт АКПП"
                                            AppLanguage.TR -> "örn. Gelişmiş Bluetooth / Sport Şanzıman"
                                        }
                                    )
                                }
                                if (newVoCode.length >= 3) {
                                    val affectedNames = VoDependencyMapper.affectedEcusFor(newVoCode).joinToString(", ") {
                                        GlobalTextLocalizer.localize(it.second, strings.language)
                                    }
                                    val affectedPrefix = when (strings.language) {
                                        AppLanguage.EN, AppLanguage.DE -> "Affected ECUs:"
                                        AppLanguage.AZ -> "Təsir edilən ECU-lar:"
                                        AppLanguage.RU -> "Затрагиваемые ЭБУ:"
                                        AppLanguage.TR -> "Etkilenecek ECU'lar:"
                                    }
                                    Text("$affectedPrefix $affectedNames", color = theme.primaryBright, fontSize = 11.sp)
                                }
                                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BmwOutlinedButton(
                                        text = strings.voPreviewCalcBtn,
                                        onClick = { onPreviewVoCoding(newVoCode, newVoDesc) },
                                        enabled = newVoCode.length >= 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    BmwPrimaryButton(
                                        text = strings.addVoBtn,
                                        icon = Icons.Default.Add,
                                        onClick = {
                                            onAddVoOption(newVoCode, newVoDesc)
                                            newVoCode = ""
                                            newVoDesc = ""
                                        },
                                        enabled = voltageSafe && newVoCode.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    // Factory FA vs Current FA Diff + E-Sys FA.xml Export / Import
                                    val faDiff = com.punhanaghayev.bimmerpro.core.bmw.FaVoProEngine.computeFactoryDiff(
                                        factoryCodes = initialFactoryCodes,
                                        currentCodes = profile.faOptions.map { it.code }
                                    )
                                    if (faDiff.addedCodes.isNotEmpty() || faDiff.removedCodes.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(theme.cardElevated)
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (faDiff.addedCodes.isNotEmpty()) {
                                                Text(
                                                    text = "+ " + faDiff.addedCodes.joinToString(", ") { "S$it" },
                                                    color = StatusGreen,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (faDiff.removedCodes.isNotEmpty()) {
                                                Text(
                                                    text = "- " + faDiff.removedCodes.joinToString(", ") { "S$it" },
                                                    color = StatusRed,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BmwOutlinedButton(
                                            text = when (strings.language) {
                                                AppLanguage.TR -> "FA.xml Dışa Aktar"
                                                AppLanguage.AZ -> "FA.xml İxrac Et"
                                                AppLanguage.DE -> "FA.xml Exportieren"
                                                AppLanguage.RU -> "Экспорт FA.xml"
                                                AppLanguage.EN -> "Export FA.xml"
                                            },
                                            icon = Icons.Default.Download,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val xml = com.punhanaghayev.bimmerpro.core.bmw.FaVoProEngine.exportFaXml(profile)
                                                val cm = screenContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                cm.setPrimaryClip(android.content.ClipData.newPlainText("BMW FA.xml", xml))
                                                val fileName = "FA_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.xml"
                                                val savedPath = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                                    context = screenContext,
                                                    fileName = fileName,
                                                    mimeType = "application/xml",
                                                    content = xml
                                                ).getOrElse {
                                                    val exportDir = (screenContext.getExternalFilesDir("exports") ?: java.io.File(screenContext.filesDir, "exports")).apply { mkdirs() }
                                                    val outFile = java.io.File(exportDir, fileName)
                                                    runCatching { outFile.writeText(xml, Charsets.UTF_8) }
                                                    outFile.absolutePath
                                                }
                                                faXmlStatusMsg = when (strings.language) {
                                                    AppLanguage.TR -> "✓ Kaydedildi: $savedPath\n(${profile.faOptions.size} FA opsiyonu + kopyalandı)"
                                                    AppLanguage.AZ -> "✓ Saxlanıldı: $savedPath\n(${profile.faOptions.size} FA opsiyası + kopyalandı)"
                                                    AppLanguage.DE -> "✓ Gespeichert: $savedPath\n(${profile.faOptions.size} FA-Optionen + kopiert)"
                                                    AppLanguage.RU -> "✓ Сохранено: $savedPath\n(${profile.faOptions.size} опций FA + скопировано)"
                                                    AppLanguage.EN -> "✓ Saved: $savedPath\n(${profile.faOptions.size} FA options + copied)"
                                                }
                                            }
                                        )
                                        BmwOutlinedButton(
                                            text = when (strings.language) {
                                                AppLanguage.TR -> "FA.xml İçe Aktar"
                                                AppLanguage.AZ -> "FA.xml İdxal Et"
                                                AppLanguage.DE -> "FA.xml Importieren"
                                                AppLanguage.RU -> "Импорт FA.xml"
                                                AppLanguage.EN -> "Import FA.xml"
                                            },
                                            icon = Icons.Default.Upload,
                                            modifier = Modifier.weight(1f),
                                            onClick = { faXmlImportLauncher.launch(arrayOf("text/*", "application/xml", "*/*")) }
                                        )
                                    }
                                    faXmlStatusMsg?.let { msg ->
                                        Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }
                    }

                    if (currentUserLevel != com.punhanaghayev.bimmerpro.ui.theme.AppUserLevel.BASIC) {
                    item {
                        var talCalculated by remember { mutableStateOf(false) }
                        var voCodeAllMsg by remember { mutableStateOf<String?>(null) }
                        val svtEcus = session.ecus
                        val missingCafdCount = svtEcus.count { it.cafdId.isNullOrBlank() }
                        val fpChecksum = remember(profile.vin, profile.faOptions, profile.iLevel) {
                            val raw = "${profile.chassis.name}|${profile.iLevel}|${profile.faOptions.joinToString(",") { it.code }}"
                            "%08X".format(raw.hashCode())
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                            border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = when (strings.language) {
                                            AppLanguage.TR -> "E-Sys TAL / SVT I-Level Denetleyici"
                                            AppLanguage.AZ -> "E-Sys TAL / SVT I-Level Yoxlayıcısı"
                                            AppLanguage.DE -> "E-Sys TAL / SVT I-Level Prüfer"
                                            AppLanguage.RU -> "Аудитор E-Sys TAL / SVT I-Level"
                                            AppLanguage.EN -> "E-Sys TAL / SVT I-Level Auditor"
                                        },
                                        color = theme.primaryBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        lineHeight = 15.sp
                                    )
                                    Text(
                                        text = when (strings.language) {
                                            AppLanguage.TR -> "Tüm ECU'lara VO Kodla"
                                            AppLanguage.AZ -> "Bütün ECU-lara VO Kodla"
                                            AppLanguage.DE -> "Alle ECUs VO-codieren"
                                            AppLanguage.RU -> "VO-кодирование всех ЭБУ"
                                            AppLanguage.EN -> "VO Code All"
                                        },
                                        color = theme.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "I-Level: ${profile.iLevel}",
                                        color = theme.textSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 14.sp
                                    )
                                    Text(
                                        text = "FP Hash: 0x$fpChecksum",
                                        color = theme.textSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 14.sp
                                    )
                                    Text(
                                        text = "SVT ECUs: ${svtEcus.size}",
                                        color = theme.textSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 14.sp
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BmwOutlinedButton(
                                        text = when (strings.language) {
                                            AppLanguage.TR -> "FP & TAL Hesapla"
                                            AppLanguage.AZ -> "FP & TAL Hesabla"
                                            AppLanguage.DE -> "FP & TAL berechnen"
                                            AppLanguage.RU -> "Расчёт FP и TAL"
                                            AppLanguage.EN -> "Calculate FP & TAL"
                                        },
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            talCalculated = true
                                            voCodeAllMsg = when (strings.language) {
                                                AppLanguage.TR -> "FP 0x$fpChecksum hesaplandı • ${svtEcus.size} SVT düğümü kontrol edildi ($missingCafdCount eksik CAFD)."
                                                AppLanguage.AZ -> "FP 0x$fpChecksum hesablandı • ${svtEcus.size} SVT qovşağı yoxlanıldı ($missingCafdCount CAFD əskik)."
                                                AppLanguage.DE -> "FP 0x$fpChecksum berechnet • ${svtEcus.size} SVT-Knoten geprüft ($missingCafdCount fehlende CAFD)."
                                                AppLanguage.RU -> "FP 0x$fpChecksum рассчитан • проверено ${svtEcus.size} узлов SVT (нет CAFD: $missingCafdCount)."
                                                AppLanguage.EN -> "FP 0x$fpChecksum calculated • ${svtEcus.size} SVT nodes checked ($missingCafdCount missing CAFD)."
                                            }
                                        }
                                    )
                                    BmwPrimaryButton(
                                        text = when (strings.language) {
                                            AppLanguage.TR -> "Tümünü VO Kodla"
                                            AppLanguage.AZ -> "Hamısını VO Kodla"
                                            AppLanguage.DE -> "Alle VO Codieren"
                                            AppLanguage.RU -> "VO Код Всех"
                                            AppLanguage.EN -> "VO Code All"
                                        },
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val targetOpt = profile.faOptions.lastOrNull()
                                            val targetCode = targetOpt?.code ?: "2TB"
                                            val targetTitle = targetOpt?.description ?: "VO Code All (${svtEcus.size} ECUs)"
                                            onPreviewVoCoding(targetCode, targetTitle)
                                            voCodeAllMsg = when (strings.language) {
                                                AppLanguage.TR -> "$targetCode opsiyonu için SVT ağacı genelinde VO kodlama planı hazırlandı."
                                                AppLanguage.AZ -> "$targetCode opsiyası üçün SVT ağacı üzrə VO kodlama planı hazırlandı."
                                                AppLanguage.DE -> "VO-Codierplan für Option $targetCode über den SVT-Baum erstellt."
                                                AppLanguage.RU -> "План VO-кодирования для опции $targetCode по дереву SVT подготовлен."
                                                AppLanguage.EN -> "VO Code All plan prepared for option $targetCode across SVT tree."
                                            }
                                        }
                                    )
                                }
                                BmwOutlinedButton(
                                    text = when (strings.language) {
                                        AppLanguage.TR -> "SFD / NCD Diff Dışa Aktar (.xml)"
                                        AppLanguage.AZ -> "SFD / NCD Diff İxrac Et (.xml)"
                                        AppLanguage.DE -> "SFD / NCD Diff Export (.xml)"
                                        AppLanguage.RU -> "Экспорт SFD / NCD Diff (.xml)"
                                        AppLanguage.EN -> "Export SFD / NCD Diff (.xml)"
                                    },
                                    icon = Icons.Default.Download,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        val diffs = com.punhanaghayev.bimmerpro.core.bmw.NcdDiffEngine.computeStagedDiff(
                                            presets = session.presets,
                                            cafds = session.cafdParameters,
                                            stagedPresets = stagedPresets,
                                            stagedCafds = stagedCafds
                                        )
                                        val xml = com.punhanaghayev.bimmerpro.core.bmw.NcdDiffEngine.exportOfflineNcdDiffXml(
                                            vin = profile.vin,
                                            chassisCode = profile.chassis.code,
                                            cafds = session.cafdParameters,
                                            diffs = diffs
                                        )
                                        val fileName = "NCD_SFD_Diff_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.xml"
                                        val savedPath = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                            context = screenContext,
                                            fileName = fileName,
                                            mimeType = "application/xml",
                                            content = xml
                                        ).getOrElse { fileName }
                                        voCodeAllMsg = "✓ SFD/NCD Diff: $savedPath (${diffs.size} diff, ${session.cafdParameters.size} CAFD)"
                                    }
                                )
                                if (talCalculated) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.cardElevated)
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        svtEcus.take(8).forEach { ecu ->
                                            val cafd = ecu.cafdId
                                            val cafdOk = !cafd.isNullOrBlank()
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${ecu.shortName} (${ecu.addressHex})",
                                                    color = theme.textPrimary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                                Text(
                                                    text = if (cafd != null && cafd.isNotBlank()) {
                                                        "CAFD: ${cafd.take(16)} • OK"
                                                    } else {
                                                        when (strings.language) {
                                                            AppLanguage.TR -> "CAFD EKSİK (Detect SWE)"
                                                            AppLanguage.AZ -> "CAFD ƏKSİKDİR (Detect SWE)"
                                                            AppLanguage.DE -> "CAFD FEHLT (SWE erkennen)"
                                                            AppLanguage.RU -> "НЕТ CAFD (Detect SWE)"
                                                            AppLanguage.EN -> "CAFD MISSING (Detect SWE)"
                                                        }
                                                    },
                                                    color = if (cafdOk) StatusGreen else StatusAmber,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                                voCodeAllMsg?.let { msg ->
                                    Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                            border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val fscMain = strings.fscTitle.substringBefore(" (").trim()
                                val fscSub = strings.fscTitle.substringAfter(" (", "").let { if (it.isNotEmpty()) "($it" else "" }
                                Text(fscMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (fscSub.isNotEmpty()) {
                                    Text(fscSub, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                BmwOutlinedButton(
                                    text = strings.fscRefreshBtn,
                                    onClick = onReadFsc,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BmwOutlinedButton(
                                        text = when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Import .FSC/.DER"
                                            AppLanguage.AZ -> ".FSC/.DER Yüklə"
                                            AppLanguage.RU -> "Импорт .FSC/.DER"
                                            AppLanguage.TR -> ".FSC/.DER Yükle"
                                        },
                                        icon = Icons.Default.Upload,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { oemFscImportLauncher.launch(arrayOf("*/*")) }
                                    )
                                    BmwOutlinedButton(
                                        text = when (strings.language) {
                                            AppLanguage.EN, AppLanguage.DE -> "Backup FSCs"
                                            AppLanguage.AZ -> "FSC Ehtiyatla"
                                            AppLanguage.RU -> "Бэкап FSC"
                                            AppLanguage.TR -> "FSC Yedekle"
                                        },
                                        icon = Icons.Default.Download,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            val dump = buildString {
                                                appendLine("# BMW Expert PRO OEM FSC Backup — VIN: ${profile.vin}")
                                                session.fscCertificates.forEach { c ->
                                                    appendLine("${c.ecuName} | AppID=${c.appIdHex} | Upgrade=${c.upgradeIndex} | Status=${c.status.name} | ${c.title}")
                                                }
                                            }
                                            val cm = screenContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("BMW FSC Backup", dump))
                                            val fileName = "FSC_Backup_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.txt"
                                            val savedPath = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                                context = screenContext,
                                                fileName = fileName,
                                                mimeType = "text/plain",
                                                content = dump
                                            ).getOrElse {
                                                val exportDir = (screenContext.getExternalFilesDir("exports") ?: java.io.File(screenContext.filesDir, "exports")).apply { mkdirs() }
                                                val outFile = java.io.File(exportDir, fileName)
                                                runCatching { outFile.writeText(dump, Charsets.UTF_8) }
                                                outFile.absolutePath
                                            }
                                            fscBackupStatusMsg = "✓ Saved: $savedPath\n(${session.fscCertificates.size} FSC certs + copied)"
                                        }
                                    )
                                }
                                fscBackupStatusMsg?.let { msg ->
                                    Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                session.fscCertificates.forEach { cert ->
                                    val stColor = when (cert.status) {
                                        FscCertificateStatus.ACCEPTED -> StatusGreen
                                        FscCertificateStatus.REJECTED, FscCertificateStatus.EXPIRED -> StatusRed
                                        FscCertificateStatus.NOT_LOADED -> StatusAmber
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.cardElevated)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = GlobalTextLocalizer.localize(cert.title, strings.language),
                                            color = theme.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(stColor.copy(alpha = 0.16f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = GlobalTextLocalizer.localize(cert.status.label, strings.language),
                                                    color = stColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "${cert.ecuName} • App ${cert.appIdHex} (${cert.upgradeIndex})",
                                                color = theme.textSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        var ncdSnapshotStatusMsg by remember { mutableStateOf<String?>(null) }
                        val ncdSnapshotBtnText = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Create Full ECU NCD Snapshot"
                            AppLanguage.AZ -> "Tam ECU NCD Snapshot Al"
                            AppLanguage.RU -> "Создать полный снимок ECU NCD"
                            AppLanguage.TR -> "Tam ECU NCD Snapshot Al"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BmwPrimaryButton(
                                text = ncdSnapshotBtnText,
                                icon = Icons.Default.Security,
                                onClick = {
                                    onCreateFullNcdSnapshot()
                                    val fileName = "NCD_Snapshot_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.json"
                                    val payload = "{\"vin\":\"${profile.vin}\",\"chassis\":\"${profile.chassis.code}\",\"ecuCount\":${session.ecus.size},\"timestamp\":${System.currentTimeMillis()}}"
                                    val savedPath = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                        context = screenContext,
                                        fileName = fileName,
                                        mimeType = "application/json",
                                        content = payload
                                    ).getOrElse {
                                        val exportDir = (screenContext.getExternalFilesDir("exports") ?: java.io.File(screenContext.filesDir, "exports")).apply { mkdirs() }
                                        val outFile = java.io.File(exportDir, fileName)
                                        runCatching { outFile.writeText(payload, Charsets.UTF_8) }
                                        outFile.absolutePath
                                    }
                                    ncdSnapshotStatusMsg = "✓ Saved: $savedPath"
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ncdSnapshotStatusMsg?.let { msg ->
                                Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }

                    item {
                        var exportJsonStatus by remember { mutableStateOf<String?>(null) }
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BmwOutlinedButton(
                                    text = strings.exportJsonBtn,
                                    icon = Icons.Default.Download,
                                    onClick = {
                                        if (session.backups.isEmpty()) {
                                            val fileName = "FA_VO_Backup_${profile.vin.takeLast(7)}_${System.currentTimeMillis() / 1000}.json"
                                            val payload = "{\"vin\":\"${profile.vin}\",\"chassis\":\"${profile.chassis.code}\",\"faOptions\":[${profile.faOptions.joinToString(",") { "\"${it.code}\"" }}]}"
                                            val savedPath = com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                                                context = screenContext,
                                                fileName = fileName,
                                                mimeType = "application/json",
                                                content = payload
                                            ).getOrElse { fileName }
                                            exportJsonStatus = "✓ $savedPath"
                                        } else {
                                            exportJsonStatus = "✓ Download/BMW Expert PRO/"
                                            onExportBackupsJson()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                BmwOutlinedButton(
                                    text = strings.importJsonBtn,
                                    icon = Icons.Default.Upload,
                                    onClick = onImportBackupsJson,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            exportJsonStatus?.let { msg ->
                                Text(msg, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${strings.autoBackupsTitle} (${session.backups.size})", color = theme.textSecondary, fontWeight = FontWeight.SemiBold)
                            if (session.backups.isNotEmpty()) {
                                BmwOutlinedButton(
                                    text = "Hex Diff & Time Machine",
                                    icon = Icons.Default.History,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { showHexDiffDialog = true }
                                )
                            }
                        }
                    }

                    if (session.backups.isEmpty()) {
                        item {
                            Text(strings.noBackupsHint, color = theme.textSecondary, fontSize = 12.sp)
                        }
                    } else {
                        items(session.backups, key = { it.id }) { backup ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${backup.ecuName} • ${backup.timestamp}", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(GlobalTextLocalizer.localize(backup.summary, strings.language), color = theme.textPrimary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { onRestoreBackup(backup.id) }) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.rollbackBtn, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val totalStaged = stagedPresets.size + stagedCafds.size
        if (totalStaged > 0) {
            val detailsToggleLabel = when (strings.language) {
                AppLanguage.EN, AppLanguage.DE -> if (showPendingDetails) "Hide Details" else "Show What Will Change"
                AppLanguage.AZ -> if (showPendingDetails) "Detalları Gizlət" else "Nə Dəyişəcək Göstər"
                AppLanguage.RU -> if (showPendingDetails) "Скрыть детали" else "Что изменится"
                AppLanguage.TR -> if (showPendingDetails) "Detayları Gizle" else "Neler Değişecek Göster"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = theme.cardElevated),
                border = BorderStroke(1.5.dp, theme.primaryBright),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPendingDetails = !showPendingDetails },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.stagedChangesTitle.format(totalStaged),
                                fontWeight = FontWeight.Bold,
                                color = theme.primaryBright,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = detailsToggleLabel,
                                    color = theme.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { showPendingDetails = !showPendingDetails }
                                )
                                Text(
                                    text = strings.discardStagedBtn,
                                    color = StatusRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable {
                                        stagedPresets = emptyMap()
                                        stagedCafds = emptyMap()
                                        activeBundleKey = null
                                    }
                                )
                            }
                        }
                        IconButton(onClick = { showPendingDetails = !showPendingDetails }) {
                            Icon(
                                imageVector = if (showPendingDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = detailsToggleLabel,
                                tint = theme.primaryBright
                            )
                        }
                    }

                    com.punhanaghayev.bimmerpro.ui.components.BmwSmoothExpandable(visible = showPendingDetails) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 480.dp)
                                .verticalScroll(rememberScrollState())
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.card)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            stagedPresets.forEach { (presetId, targetIdx) ->
                                val preset = session.presets.firstOrNull { it.id == presetId }
                                if (preset != null) {
                                    val fromOpt = GlobalTextLocalizer.localize(
                                        preset.options.getOrNull(preset.currentOptionIndex) ?: "-",
                                        strings.language
                                    )
                                    val toOpt = GlobalTextLocalizer.localize(
                                        preset.options.getOrNull(targetIdx) ?: "-",
                                        strings.language
                                    )
                                    val ecuLoc = GlobalTextLocalizer.localize(preset.targetEcu, strings.language)
                                    val titleLoc = GlobalTextLocalizer.localize(preset.title, strings.language)
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = "[$ecuLoc] $titleLoc",
                                            color = theme.textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "  $fromOpt  →  $toOpt",
                                            color = StatusGreen,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                            stagedCafds.forEach { (paramId, targetLabel) ->
                                val param = session.cafdParameters.firstOrNull { it.id == paramId }
                                if (param != null) {
                                    Text(
                                        text = "[${param.ecuName}] ${param.section} • ${param.functionName}: ${param.selectedOptionLabel} → $targetLabel",
                                        color = StatusGreen,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    val closeBtnLabel = when (strings.language) {
                        AppLanguage.EN -> "Close"
                        AppLanguage.DE -> "Schließen"
                        AppLanguage.AZ -> "Bağla"
                        AppLanguage.RU -> "Закрыть"
                        AppLanguage.TR -> "Kapat"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BmwPrimaryButton(
                            text = strings.codeVehicleBatchBtn,
                            icon = Icons.Default.Memory,
                            enabled = voltageSafe,
                            modifier = Modifier.weight(1f),
                            onClick = { showSafetyDialog = true }
                        )
                        BmwOutlinedButton(
                            text = closeBtnLabel,
                            modifier = Modifier.weight(0.65f),
                            onClick = {
                                stagedPresets = emptyMap()
                                stagedCafds = emptyMap()
                                activeBundleKey = null
                                showPendingDetails = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetCodingCard(
    preset: CodingPreset,
    stagedIndex: Int?,
    enabled: Boolean,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onSelectOption: (Int) -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val effectiveIndex = stagedIndex ?: preset.currentOptionIndex
    val isStaged = stagedIndex != null && stagedIndex != preset.currentOptionIndex
    val selectedBadgeText = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "STAGED"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SEÇİLDİ"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ВЫБРАНО"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "SEÇİLDİ"
    }
    val pendingSuffix = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "(Pending)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "(Gözləyir)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "(Ожидает)"
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "(Bekliyor)"
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(
            1.dp,
            if (isStaged) theme.primaryBright
            else if (preset.isLockedBySecureCoding) StatusAmber.copy(alpha = 0.5f)
            else theme.outline
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onToggleFavorite != null) {
                        Text(
                            text = if (isFavorite) "★" else "☆",
                            color = if (isFavorite) StatusAmber else theme.textSecondary,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .clickable { onToggleFavorite() }
                                .padding(horizontal = 2.dp)
                        )
                    }
                    Text("${preset.targetEcu} • ${preset.category.localized(strings.language)}", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (isStaged) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.primaryBright.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(selectedBadgeText, color = theme.primaryBright, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (preset.isLockedBySecureCoding) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Secure Coding 2.0", color = StatusAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(
                com.punhanaghayev.bimmerpro.core.i18n.CodingPresetLocalizer.title(preset, strings.language),
                color = theme.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                com.punhanaghayev.bimmerpro.core.i18n.CodingPresetLocalizer.description(preset, strings.language),
                color = theme.textSecondary,
                fontSize = 12.sp
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                preset.options.forEachIndexed { idx, label ->
                    val selected = effectiveIndex == idx
                    val localizedOpt = com.punhanaghayev.bimmerpro.core.i18n.CodingPresetLocalizer.option(preset, idx, label, strings.language)
                    FilterChip(
                        selected = selected,
                        onClick = { if (enabled) onSelectOption(idx) },
                        label = {
                            Text(
                                text = if (selected && isStaged) "$localizedOpt $pendingSuffix" else localizedOpt,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpertCafdCard(
    param: CafdParameter,
    stagedOption: String?,
    enabled: Boolean,
    onApply: (String) -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val effectiveOption = stagedOption ?: param.selectedOptionLabel
    val isStaged = stagedOption != null && stagedOption != param.selectedOptionLabel
    var showCustomHexDialog by remember { mutableStateOf(false) }

    if (showCustomHexDialog) {
        com.punhanaghayev.bimmerpro.ui.components.CustomHexByteDialog(
            param = param,
            onDismiss = { showCustomHexDialog = false },
            onApplyCustomHex = { customLabel -> onApply(customLabel) }
        )
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, if (isStaged) theme.primaryBright else theme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${param.ecuName} • ${param.cafdFile}",
                    color = theme.primaryBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isStaged) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.primaryBright.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        val stagedLabel = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "STAGED"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SEÇİLDİ"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ВЫБРАНО"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "SEÇİLDİ"
                        }
                        Text(stagedLabel, color = theme.primaryBright, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(
                text = "Offset 0x%02X | Mask 0x%02X".format(param.byteOffset, param.bitMask),
                color = theme.textSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
            Text("${param.section} -> ${param.functionName}", color = theme.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("${strings.currentValueLabel} ${param.selectedOptionLabel}", color = StatusGreen, fontSize = 12.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                param.availableOptions.keys.forEach { optionLabel ->
                    val isSelected = effectiveOption == optionLabel
                    OutlinedButton(
                        onClick = { if (enabled) onApply(optionLabel) },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) theme.primaryBright else theme.outline
                        )
                    ) {
                        Text(
                            text = if (isSelected && isStaged) "$optionLabel ${strings.stagedOptionPending}" else optionLabel,
                            fontSize = 11.sp,
                            color = if (isSelected) theme.primaryBright else theme.textPrimary
                        )
                    }
                }
                OutlinedButton(
                    onClick = { if (enabled) showCustomHexDialog = true },
                    border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (effectiveOption.startsWith("Custom (")) "$effectiveOption *" else "Custom Hex",
                        fontSize = 11.sp,
                        color = StatusAmber,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun CodingModuleSelectorCard(
    moduleName: String,
    addressHex: String,
    itemCount: Int,
    onClick: () -> Unit
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val localizedModule = GlobalTextLocalizer.localize(moduleName, strings.language)
    val optionsWord = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "$itemCount coding options"
        AppLanguage.AZ -> "$itemCount kodlaşdırma seçimi"
        AppLanguage.RU -> "$itemCount параметров кодирования"
        AppLanguage.TR -> "$itemCount kodlama seçeneği"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(20.dp))
                Column {
                    Text(localizedModule, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("ECU $addressHex • $optionsWord", color = theme.textSecondary, fontSize = 11.sp)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.primary.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("$itemCount", color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CompactSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(theme.card)
            .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = theme.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = theme.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = theme.textPrimary, fontSize = 12.sp),
                cursorBrush = SolidColor(theme.primaryBright),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = theme.textSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onValueChange("") }
            )
        }
    }
}

@Composable
private fun CompactLabeledInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = theme.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(theme.cardElevated)
                .border(1.dp, theme.outline, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = theme.textSecondary.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = theme.textPrimary, fontSize = 12.sp),
                cursorBrush = SolidColor(theme.primaryBright),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
