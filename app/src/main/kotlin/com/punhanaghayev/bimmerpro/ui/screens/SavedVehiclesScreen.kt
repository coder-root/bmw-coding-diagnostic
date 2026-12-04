package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.data.SavedVehicleRecord
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.protocol.AdapterType
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle

@Composable
fun SavedVehiclesScreen(
    savedVehicles: List<SavedVehicleRecord>,
    onConnectSaved: (AdapterType) -> Unit,
    onRemoveSavedVehicle: (String) -> Unit,
    onClearAllSavedVehicles: () -> Unit = {},
    onReloadSavedVehicles: () -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current

    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    if (showDeleteAllConfirm) {
        val confirmTitle = when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Delete All Garage History"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Gesamten Verlauf löschen"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Bütün Qaraj Tarixçəsini Sil"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Удалить всю историю гаража"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tüm Garaj Geçmişini Sil"
        }
        val confirmBody = when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Are you sure you want to delete all saved vehicles and diagnostic history?"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Möchten Sie wirklich alle gespeicherten Fahrzeuge und den Verlauf löschen?"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yadda saxlanmış bütün avtomobilləri və tarixçəni silmək istədiyinizə əminsiniz?"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Удалить все сохранённые автомобили и историю диагностики?"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Kayıtlı tüm araçları ve geçmişi silmek istediğinizden emin misiniz?"
        }
        val confirmBtn = when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Delete All History"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Verlauf löschen"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Tarixçəni Sil"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Удалить историю"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tüm Geçmişi Sil"
        }
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text(confirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(confirmBody) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteAllConfirm = false
                    onClearAllSavedVehicles()
                }) {
                    Text(confirmBtn, color = com.punhanaghayev.bimmerpro.ui.theme.StatusRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                    }
                    Text(
                        text = strings.savedVehiclesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (savedVehicles.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showDeleteAllConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, com.punhanaghayev.bimmerpro.ui.theme.StatusRed.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.punhanaghayev.bimmerpro.ui.theme.StatusRed
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tüm Geçmişi Sil"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Bütün Tarixçəni Sil"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Verlauf löschen"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Удалить всю историю"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Delete All History"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            var vaultStatus by remember { mutableStateOf<String?>(null) }
            val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    val res = com.punhanaghayev.bimmerpro.core.backup.BimmerVaultManager.exportToUri(
                        context = context,
                        uri = uri,
                        savedVehicles = savedVehicles
                    )
                    vaultStatus = res.fold(
                        onSuccess = { count -> "✓ .bimmervault exported ($count vehicles)" },
                        onFailure = { err -> "✗ Export error: ${err.message}" }
                    )
                }
            }
            val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.OpenBmwExpertDocument()
            ) { uri ->
                if (uri != null) {
                    val res = com.punhanaghayev.bimmerpro.core.backup.BimmerVaultManager.importFromUri(
                        context = context,
                        uri = uri
                    )
                    vaultStatus = res.fold(
                        onSuccess = { s ->
                            onReloadSavedVehicles()
                            "✓ Imported ${s.vehicleCount} vehicles & ${s.rawPrefsCount} prefs (v${s.appVersion})"
                        },
                        onFailure = { err -> "✗ Import error: ${err.message}" }
                    )
                }
            }
            val vaultTitle = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Atölye Bulut Yedekleme & Senkronizasyon (.bimmervault)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Servis Bulud Yedəkləmə & Sinxronizasiya (.bimmervault)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Werkstatt-Cloud-Backup & Multi-Device-Sync (.bimmervault)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Облачный бэкап и синхронизация (.bimmervault)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Workshop Cloud Backup & Multi-Device Sync (.bimmervault)"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = theme.card),
                border = BorderStroke(1.dp, theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(vaultTitle, color = theme.primaryBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { exportLauncher.launch("bmw_workshop_backup.bimmervault") },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Export .bimmervault", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Import .bimmervault", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    vaultStatus?.let { st ->
                        Text(st, color = theme.textSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        if (savedVehicles.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = theme.card),
                    border = BorderStroke(1.dp, theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(36.dp))
                        Text(strings.noSavedVehiclesHint, color = theme.textSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = onBack) {
                            Text(strings.goToGarageBtn, color = theme.primaryBright)
                        }
                    }
                }
            }
        } else {
            items(savedVehicles, key = { it.vin }) { saved ->
                val context = androidx.compose.ui.platform.LocalContext.current
                val crmPrefs = remember { context.getSharedPreferences("bmw_crm_dossier", android.content.Context.MODE_PRIVATE) }
                var editingCrm by remember { mutableStateOf(false) }
                var plate by remember(saved.vin) { mutableStateOf(crmPrefs.getString("plate_${saved.vin}", "") ?: "") }
                var customerName by remember(saved.vin) { mutableStateOf(crmPrefs.getString("cust_${saved.vin}", "") ?: "") }
                var customerPhone by remember(saved.vin) { mutableStateOf(crmPrefs.getString("phone_${saved.vin}", "") ?: "") }

                if (editingCrm) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { editingCrm = false },
                        title = {
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Customer & Vehicle CRM Dossier"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Müştəri & Avtomobil CRM Dosyesi"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "CRM Досье клиента и авто"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Müşteri & Araç CRM Dosyası"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(value = plate, onValueChange = { plate = it.uppercase() }, placeholder = "34 BMW 99 / 99-AA-001")
                                val custNameHint = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Customer Name"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Kundenname"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Müştəri Adı"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Имя клиента"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Müşteri Adı"
                                }
                                com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(value = customerName, onValueChange = { customerName = it }, placeholder = custNameHint)
                                com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(value = customerPhone, onValueChange = { customerPhone = it }, placeholder = "+90 / +994 Phone")
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                crmPrefs.edit()
                                    .putString("plate_${saved.vin}", plate.trim())
                                    .putString("cust_${saved.vin}", customerName.trim())
                                    .putString("phone_${saved.vin}", customerPhone.trim())
                                    .apply()
                                editingCrm = false
                            }) { Text(strings.doneBtn, color = theme.primaryBright, fontWeight = FontWeight.Bold) }
                        },
                        dismissButton = {
                            TextButton(onClick = { editingCrm = false }) { Text(strings.cancelBtn) }
                        }
                    )
                }

                Card(
                    modifier = Modifier.clickable {
                        val matched = AdapterType.entries.firstOrNull { it.displayName == saved.adapterName }
                            ?: AdapterType.SIMULATOR_F10
                        onConnectSaved(matched)
                        onBack()
                    },
                    colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                    border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (plate.isNotBlank()) "${saved.modelName} [$plate]" else saved.modelName,
                                color = theme.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (customerName.isNotBlank() || customerPhone.isNotBlank()) {
                                Text(
                                    text = listOf(customerName, customerPhone).filter { it.isNotBlank() }.joinToString(" • "),
                                    color = theme.primaryBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text("VIN: ${saved.vin}", color = theme.primaryBright, fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 1, softWrap = false)
                            Text("${saved.chassisCode} • ${saved.lastConnected} • %,d km".format(saved.odometerKm), color = theme.textSecondary, fontSize = 11.sp)
                            val latestSnap = saved.scanSnapshots.firstOrNull()
                            val prevSnap = saved.scanSnapshots.getOrNull(1)
                            if (latestSnap != null) {
                                val snapSummary = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "${saved.scanSnapshots.size} scan(s) • Last Score: ${latestSnap.healthScorePercent}/100 (${latestSnap.dtcCodes.size} DTC)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "${saved.scanSnapshots.size} skan tarixçəsi • Son Bal: ${latestSnap.healthScorePercent}/100 (${latestSnap.dtcCodes.size} DTC)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "${saved.scanSnapshots.size} скан. • Последний балл: ${latestSnap.healthScorePercent}/100 (${latestSnap.dtcCodes.size} DTC)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "${saved.scanSnapshots.size} tarama geçmişi • Son Skor: ${latestSnap.healthScorePercent}/100 (${latestSnap.dtcCodes.size} DTC)"
                                }
                                Text(
                                    text = snapSummary,
                                    color = theme.primaryBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (prevSnap != null) {
                                    val kmDelta = latestSnap.odometerKm - prevSnap.odometerKm
                                    val dtcDelta = latestSnap.dtcCodes.size - prevSnap.dtcCodes.size
                                    val scoreDelta = latestSnap.healthScorePercent - prevSnap.healthScorePercent
                                    val clearedDtcs = prevSnap.dtcCodes.filter { it !in latestSnap.dtcCodes }
                                    val newDtcs = latestSnap.dtcCodes.filter { it !in prevSnap.dtcCodes }
                                    Text(
                                        text = "Δ Since last visit: %+,d km | %+d DTC | Score: %+d".format(kmDelta, dtcDelta, scoreDelta),
                                        color = theme.textSecondary,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    if (clearedDtcs.isNotEmpty()) {
                                        Text(
                                            text = "Cleared: ${clearedDtcs.joinToString(", ")}",
                                            color = com.punhanaghayev.bimmerpro.ui.theme.StatusGreen,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    if (newDtcs.isNotEmpty()) {
                                        Text(
                                            text = "New: ${newDtcs.joinToString(", ")}",
                                            color = com.punhanaghayev.bimmerpro.ui.theme.StatusRed,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = { editingCrm = true }) {
                                Text("CRM", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onRemoveSavedVehicle(saved.vin) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
