package com.punhanaghayev.bimmerpro.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.core.update.AppReleaseInfo
import com.punhanaghayev.bimmerpro.core.update.DataPackStatus
import com.punhanaghayev.bimmerpro.core.update.OtaCheckState
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.MSportAccentStrip
import com.punhanaghayev.bimmerpro.ui.theme.AppThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperScreen(
    otaState: OtaCheckState,
    dataPackStatus: DataPackStatus,
    currentLanguage: AppLanguage,
    currentTheme: AppThemeStyle,
    currentLayoutStyle: com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle = com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle.FRAMED,
    onSelectLayoutStyle: (com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle) -> Unit = {},
    protocolLogs: List<com.punhanaghayev.bimmerpro.core.protocol.ProtocolLogEntry> = emptyList(),
    onOpenLiveTerminal: () -> Unit = {},
    isPhysicalSafeMode: Boolean,
    isPhysicalWriteUnlocked: Boolean,
    isSimulatorActive: Boolean = true,
    dtcDictionaryCount: Int,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onCheckOta: () -> Unit,
    onDownloadOta: (AppReleaseInfo) -> Unit,
    onTogglePhysicalWriteUnlock: (Boolean) -> Unit,
    onDownloadDataPack: () -> Unit,
    onExportSupportBundle: () -> Unit,
    onOpenUpdatesAndReleases: () -> Unit = {},
    onOpenDeveloperInfo: () -> Unit = {},
    workshopProfile: com.punhanaghayev.bimmerpro.data.WorkshopProfile = com.punhanaghayev.bimmerpro.data.WorkshopProfile(),
    onSaveWorkshopProfile: (com.punhanaghayev.bimmerpro.data.WorkshopProfile) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    var themeExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = com.punhanaghayev.bimmerpro.ui.theme.adaptiveListPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Modern App Language Selector Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = theme.primaryBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.languageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = theme.textPrimary
                            )
                        }

                        val languagePairs = AppLanguage.entries.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            languagePairs.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { lang ->
                                        val isSelected = lang == currentLanguage
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectLanguage(lang) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) {
                                                    theme.primary.copy(alpha = 0.16f)
                                                } else {
                                                    theme.cardElevated
                                                }
                                            ),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) theme.primaryBright else theme.outline.copy(alpha = 0.6f)
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(
                                                                if (isSelected) theme.primary else theme.card
                                                            )
                                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(
                                                            text = lang.flagCode,
                                                            color = if (isSelected) Color.White else theme.primaryBright,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    }
                                                    Text(
                                                        text = lang.nativeName,
                                                        color = theme.textPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = StatusGreen,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    MSportAccentStrip()
                }
            }
        }

        // Compact App Theme & Dual UI Layout Style Selector
        item {
            com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface {
                com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                    label = strings.themeTitle,
                    selectedLabel = currentTheme.displayName,
                    leadingIcon = Icons.Default.Palette,
                    items = AppThemeStyle.entries,
                    itemLabel = { it.displayName },
                    itemLeadingContent = { style ->
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(style.primaryBright)
                        )
                    },
                    onSelect = onSelectTheme
                )

                HorizontalDivider(color = theme.outline.copy(alpha = 0.35f))

                val layoutSectionLabel = when (strings.language) {
                    AppLanguage.EN -> "UI Layout Style"
                    AppLanguage.AZ -> "İnterfeys Dizayn Üslubu"
                    AppLanguage.RU -> "Стиль интерфейса"
                    AppLanguage.TR -> "Arayüz Tasarım Stili"
                }
                Text(
                    text = layoutSectionLabel,
                    color = theme.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle.entries.forEach { style ->
                        val selected = currentLayoutStyle == style
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.primary.copy(alpha = 0.18f) else theme.cardElevated)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) theme.primaryBright else theme.outline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectLayoutStyle(style) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = style.localizedTitle(strings.language),
                                    color = if (selected) theme.primaryBright else theme.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = style.localizedSubtitle(strings.language),
                                color = theme.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 2,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Live OBD / CAN Terminal & Connection Diagnostics Console
        item {
            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
            var copiedNotice by remember { mutableStateOf(false) }
            val termTitle = when (strings.language) {
                AppLanguage.EN -> "Live OBD / CAN Terminal & AT Console"
                AppLanguage.AZ -> "Canlı OBD / CAN Terminalı & AT Konsolu"
                AppLanguage.RU -> "Живой терминал OBD / CAN и консоль AT"
                AppLanguage.TR -> "Canlı OBD / CAN Terminali & AT Konsolu"
            }
            val termEmpty = when (strings.language) {
                AppLanguage.EN -> "No AT/CAN/UDS traffic captured yet. Connect to a vehicle or simulator to stream live hex frames."
                AppLanguage.AZ -> "Hələlik AT/CAN/UDS trafiki qeydə alınmayıb. Canlı hex paketləri görmək üçün qoşulun."
                AppLanguage.RU -> "Трафик AT/CAN/UDS пока не зафиксирован. Подключитесь к авто для просмотра hex-кадров."
                AppLanguage.TR -> "Henüz AT/CAN/UDS trafiği yakalanmadı. Canlı hex paketleri için araca veya simülatöre bağlanın."
            }
            val copyLabel = when (strings.language) {
                AppLanguage.EN -> if (copiedNotice) "Copied!" else "Copy Raw Hex Log"
                AppLanguage.AZ -> if (copiedNotice) "Kopyalandı!" else "Ham Hex Logu Kopyala"
                AppLanguage.RU -> if (copiedNotice) "Скопировано!" else "Копировать Hex лог"
                AppLanguage.TR -> if (copiedNotice) "Kopyalandı!" else "Ham Hex Logu Kopyala"
            }
            val openConsoleLabel = when (strings.language) {
                AppLanguage.EN -> "Open Full Packet Inspector (${protocolLogs.size})"
                AppLanguage.AZ -> "Tam Paket İnspektorunu Aç (${protocolLogs.size})"
                AppLanguage.RU -> "Открыть инспектор пакетов (${protocolLogs.size})"
                AppLanguage.TR -> "Tam Paket Konsolunu Aç (${protocolLogs.size})"
            }
            com.punhanaghayev.bimmerpro.ui.components.BmwSectionSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        Text(termTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0A0F18))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (protocolLogs.isEmpty()) {
                        Text(termEmpty, color = Color(0xFF94A3B8), fontSize = 10.sp)
                    } else {
                        protocolLogs.takeLast(6).forEach { entry ->
                            val dirColor = when {
                                entry.isError -> Color(0xFFF87171)
                                entry.direction.equals("TX", ignoreCase = true) -> Color(0xFF38BDF8)
                                entry.direction.equals("RX", ignoreCase = true) -> Color(0xFF4ADE80)
                                else -> Color(0xFFFBBF24)
                            }
                            Text(
                                text = "[${entry.direction}] 0x%02X ${entry.rawHex}  ${entry.summary}".format(entry.ecuAddress),
                                color = dirColor,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BmwOutlinedButton(
                        text = copyLabel,
                        onClick = {
                            val raw = protocolLogs.joinToString("\n") {
                                "[${it.timestamp}] [${it.direction}] 0x%02X | ${it.rawHex} | ${it.summary}".format(it.ecuAddress)
                            }
                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(raw))
                            copiedNotice = true
                        },
                        enabled = protocolLogs.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    BmwOutlinedButton(
                        text = openConsoleLabel,
                        onClick = onOpenLiveTerminal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Physical Safe Mode, Cloud DTC DataPack & Support Bundle Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.physicalSafeUnlockTitle,
                                color = if (isPhysicalWriteUnlocked) StatusRed else theme.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isSimulatorActive) {
                                    when (strings.language) {
                                        AppLanguage.EN -> "Not required in Simulator / Offline mode — applies to physical OBD/ENET adapters only."
                                        AppLanguage.AZ -> "Simulyator / Oflayn rejimdə tələb olunmur — yalnız fiziki OBD/ENET adapterlər üçündür."
                                        AppLanguage.RU -> "Не требуется в симуляторе / офлайн — только для физических адаптеров OBD/ENET."
                                        AppLanguage.TR -> "Simülatör / Çevrimdışı modda gerekmez — yalnızca fiziksel OBD/ENET adaptörler içindir."
                                    }
                                } else if (isPhysicalSafeMode && !isPhysicalWriteUnlocked) {
                                    strings.safeModeBannerLocked
                                } else if (isPhysicalWriteUnlocked) {
                                    strings.safeModeBannerUnlocked
                                } else {
                                    strings.disclaimerBullet1
                                },
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = !isSimulatorActive && isPhysicalWriteUnlocked,
                            onCheckedChange = onTogglePhysicalWriteUnlock,
                            enabled = !isSimulatorActive,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StatusRed,
                                uncheckedThumbColor = StatusAmber
                            )
                        )
                    }

                    HorizontalDivider(color = theme.outline.copy(alpha = 0.4f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.supportBundleTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(strings.supportBundleSub, color = theme.textSecondary, fontSize = 11.sp)
                        BmwOutlinedButton(
                            text = strings.supportBundleBtn,
                            onClick = onExportSupportBundle,
                            icon = Icons.Default.Share,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
