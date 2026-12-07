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
    currentDesignMode: com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode = com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode.DESIGN_BMW,
    onSelectDesignMode: (com.punhanaghayev.bimmerpro.ui.theme.AppDesignMode) -> Unit = {},
    currentLayoutStyle: com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle = com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle.FRAMED,
    onSelectLayoutStyle: (com.punhanaghayev.bimmerpro.ui.theme.UiLayoutStyle) -> Unit = {},
    defaultPanelsExpanded: Boolean = false,
    onSelectDefaultPanelsExpanded: (Boolean) -> Unit = {},
    currentIconPack: com.punhanaghayev.bimmerpro.ui.theme.AppIconPack = com.punhanaghayev.bimmerpro.ui.theme.LocalAppIconPack.current,
    onSelectIconPack: (com.punhanaghayev.bimmerpro.ui.theme.AppIconPack) -> Unit = {},
    currentUserLevel: com.punhanaghayev.bimmerpro.ui.theme.AppUserLevel = com.punhanaghayev.bimmerpro.ui.theme.LocalAppUserLevel.current,
    onSelectUserLevel: (com.punhanaghayev.bimmerpro.ui.theme.AppUserLevel) -> Unit = {},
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
    onSaveWorkshopProfile: (com.punhanaghayev.bimmerpro.data.WorkshopProfile) -> Unit = {},
    idriveControlEnabled: Boolean = false,
    onToggleIdriveControl: (Boolean) -> Unit = {}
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
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                        label = strings.themeTitle,
                        selectedLabel = currentTheme.displayName,
                        leadingIcon = Icons.Default.Palette,
                        items = AppThemeStyle.entries.filter { it != AppThemeStyle.GLOBAL_OLED },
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
                        AppLanguage.EN, AppLanguage.DE -> "UI Layout Style"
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
                                    .padding(horizontal = 8.dp, vertical = 9.dp),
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
                                        fontSize = 11.sp,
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
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = style.localizedSubtitle(strings.language),
                                    color = theme.textSecondary,
                                    fontSize = 9.sp,
                                    maxLines = 2,
                                    lineHeight = 12.sp,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Global Default Show / Hide Panels Preference
        item {
            val panelTitle = when (strings.language) {
                AppLanguage.EN -> "Default Panel State (Show / Hide)"
                AppLanguage.DE -> "Standard-Panelstatus (Anzeigen / Ausblenden)"
                AppLanguage.AZ -> "Standart Panel Vəziyyəti (Göstər / Gizlət)"
                AppLanguage.RU -> "Состояние панелей по умолчанию"
                AppLanguage.TR -> "Varsayılan Panel Durumu (Göster / Gizle)"
            }
            val hideChoice = when (strings.language) {
                AppLanguage.EN -> "Hide (Collapsed)"
                AppLanguage.DE -> "Ausblenden"
                AppLanguage.AZ -> "Gizlət (Bağlı)"
                AppLanguage.RU -> "Скрыть (Свёрнуто)"
                AppLanguage.TR -> "Gizle (Kapalı)"
            }
            val showChoice = when (strings.language) {
                AppLanguage.EN -> "Show (Expanded)"
                AppLanguage.DE -> "Anzeigen"
                AppLanguage.AZ -> "Göstər (Açıq)"
                AppLanguage.RU -> "Показать (Открыто)"
                AppLanguage.TR -> "Göster (Açık)"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(panelTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(false to hideChoice, true to showChoice).forEach { (isShow, label) ->
                            val selected = defaultPanelsExpanded == isShow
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
                                    .clickable { onSelectDefaultPanelsExpanded(isShow) }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) theme.primaryBright else theme.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Icon Pack Selector & Info Banners Toggle
        item {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val prefs = remember { ctx.getSharedPreferences("bimmer_pro_settings", android.content.Context.MODE_PRIVATE) }
            var showInfoBanners by remember { mutableStateOf(prefs.getBoolean("show_info_banners", true)) }
            var bannerDurationSec by remember { mutableStateOf(prefs.getInt("banner_duration_sec", 5).coerceIn(2, 15)) }

            val iconPackTitle = when (strings.language) {
                AppLanguage.EN -> "Icon Pack Style"
                AppLanguage.DE -> "Icon-Paket-Stil"
                AppLanguage.AZ -> "İkon Paketi Üslubu"
                AppLanguage.RU -> "Стиль набора иконок"
                AppLanguage.TR -> "İkon Paketi Stili"
            }
            val bannerTitle = when (strings.language) {
                AppLanguage.EN -> "Show Info & Secure Coding Banners"
                AppLanguage.DE -> "Info- & Secure-Coding-Banner anzeigen"
                AppLanguage.AZ -> "Məlumat və Secure Coding Bannerlərini Göstər"
                AppLanguage.RU -> "Показывать инфо-баннеры и Secure Coding"
                AppLanguage.TR -> "Bilgi ve Secure Coding Bildirimlerini Göster"
            }
            val bannerSub = when (strings.language) {
                AppLanguage.EN -> "Automatically hides Secure Coding 2.0 notice after 5 seconds when enabled"
                AppLanguage.DE -> "Blendet den Secure Coding 2.0-Hinweis nach 5 Sekunden automatisch aus"
                AppLanguage.AZ -> "Aktiv olduqda Secure Coding 2.0 bildirişi 5 saniyə sonra gizlənir"
                AppLanguage.RU -> "Уведомление Secure Coding 2.0 скрывается через 5 секунд при включении"
                AppLanguage.TR -> "Açıkken Secure Coding 2.0 bildirimi 5 saniye sonra otomatik gizlenir"
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(iconPackTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.entries.forEach { pack ->
                            val selected = currentIconPack == pack
                            val previewColor = when (pack) {
                                com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.CLASSIC_OUTLINED -> theme.textSecondary
                                com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.COLORFUL_ICONS -> Color(0xFF38BDF8)
                                com.punhanaghayev.bimmerpro.ui.theme.AppIconPack.MINIMAL_ROUNDED -> theme.primaryBright
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) theme.primary.copy(alpha = 0.18f) else theme.cardElevated)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) theme.primaryBright else theme.outline,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectIconPack(pack) }
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(previewColor)
                                    )
                                    Text(
                                        text = pack.localizedTitle(strings.language),
                                        color = if (selected) theme.primaryBright else theme.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = theme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(bannerTitle, color = theme.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(bannerSub, color = theme.textSecondary, fontSize = 11.sp, lineHeight = 14.sp)
                        }
                        Switch(
                            checked = showInfoBanners,
                            onCheckedChange = { checked ->
                                showInfoBanners = checked
                                prefs.edit().putBoolean("show_info_banners", checked).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = theme.primaryBright
                            )
                        )
                    }

                    val durLabel = when (strings.language) {
                        AppLanguage.EN -> "Notification & Banner Duration: ${bannerDurationSec}s"
                        AppLanguage.DE -> "Benachrichtigungsdauer: ${bannerDurationSec}s"
                        AppLanguage.AZ -> "Bildiriş Müddəti: ${bannerDurationSec} san"
                        AppLanguage.RU -> "Длительность уведомлений: ${bannerDurationSec}с"
                        AppLanguage.TR -> "Bildirim Görünme Süresi: ${bannerDurationSec} sn"
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(durLabel, color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        androidx.compose.material3.Slider(
                            value = bannerDurationSec.toFloat(),
                            onValueChange = { v ->
                                val sec = v.toInt().coerceIn(2, 15)
                                bannerDurationSec = sec
                                prefs.edit().putInt("banner_duration_sec", sec).apply()
                            },
                            valueRange = 2f..15f,
                            steps = 12,
                            modifier = Modifier.fillMaxWidth().height(28.dp)
                        )
                    }

                    HorizontalDivider(color = theme.outline.copy(alpha = 0.4f))

                    val levelTitle = when (strings.language) {
                        AppLanguage.EN -> "UI Complexity Mode (3-Tier)"
                        AppLanguage.DE -> "UI-Komplexitätsmodus (3 Stufen)"
                        AppLanguage.AZ -> "İnterfeys Səviyyəsi (3 Rejim)"
                        AppLanguage.RU -> "Режим интерфейса (3 уровня)"
                        AppLanguage.TR -> "Arayüz Seviyesi (3 Kademeli)"
                    }
                    Text(levelTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.punhanaghayev.bimmerpro.ui.theme.AppUserLevel.entries.forEach { lvl ->
                            val selected = currentUserLevel == lvl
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
                                    .clickable { onSelectUserLevel(lvl) }
                                    .padding(horizontal = 8.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lvl.localizedTitle(strings.language),
                                    color = if (selected) theme.primaryBright else theme.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Date & Time Format Settings (24h / 12h AM-PM & DD.MM.YYYY / MM/DD/YYYY / YYYY-MM-DD)
        item {
            val dtSettings = com.punhanaghayev.bimmerpro.core.i18n.LocalDateTimeSettings.current
            val updateDt = com.punhanaghayev.bimmerpro.core.i18n.LocalDateTimeSettingsUpdater.current
            val dtTitle = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Date & Time Format"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Datums- & Zeitformat"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Tarix və Saat Formatı"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Формат даты и времени"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Tarih ve Saat Formatı"
            }
            val dtPreviewLabel = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Preview: ${dtSettings.formatDateTime()}"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Vorschau: ${dtSettings.formatDateTime()}"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Önizləmə: ${dtSettings.formatDateTime()}"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Пример: ${dtSettings.formatDateTime()}"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Önizleme: ${dtSettings.formatDateTime()}"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(dtTitle, fontWeight = FontWeight.Bold, color = theme.textPrimary, fontSize = 14.sp)
                    Text(dtPreviewLabel, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.punhanaghayev.bimmerpro.core.i18n.DateFormatPattern.entries.forEach { dpPat ->
                            val sel = dtSettings.datePattern == dpPat
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.22f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { updateDt(dtSettings.copy(datePattern = dpPat)) }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dpPat.label,
                                    color = if (sel) theme.primaryBright else theme.textPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.punhanaghayev.bimmerpro.core.i18n.TimeFormatPattern.entries.forEach { tpPat ->
                            val sel = dtSettings.timePattern == tpPat
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.22f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { updateDt(dtSettings.copy(timePattern = tpPat)) }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tpPat.localizedLabel(strings.language),
                                    color = if (sel) theme.primaryBright else theme.textPrimary,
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

        // Android Head Unit / Auto-Cockpit Mode (8:3 / 24:9 Ultrawide & Tablet)
        item {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val layoutClass = com.punhanaghayev.bimmerpro.ui.theme.LocalDeviceLayoutClass.current
            var autoCockpit by remember {
                mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.isAutoCockpitEnabled(ctx))
            }
            val layoutLabel = when (layoutClass) {
                com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.PHONE -> "Phone (Portrait)"
                com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.TABLET -> "Tablet (NavigationRail)"
                com.punhanaghayev.bimmerpro.ui.theme.DeviceLayoutClass.CAR_ULTRAWIDE -> "Car Ultrawide 8:3 / 24:9"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Android Araç Ekranı / Auto-Cockpit Modu"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Android Avtomobil Ekranı / Auto-Cockpit"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Android Head-Unit / Auto-Cockpit-Modus"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Автомагнитола / Режим Auto-Cockpit"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Android Head Unit / Auto-Cockpit Mode"
                                },
                                fontWeight = FontWeight.Bold,
                                color = theme.primaryBright,
                                fontSize = 13.sp
                            )
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Açılışta otomatik vLinker Wi-Fi bağlanır ve Live ekranını açar • Ekran: $layoutLabel"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Açılışda avtomatik vLinker Wi-Fi qoşulur və Live açılır • Ekran: $layoutLabel"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Verbindet beim Start automatisch mit vLinker Wi-Fi • Layout: $layoutLabel"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Автоподключение к vLinker Wi-Fi при запуске • Экран: $layoutLabel"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Auto-connects vLinker Wi-Fi & opens Live on launch • Layout: $layoutLabel"
                                },
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = autoCockpit,
                            onCheckedChange = {
                                autoCockpit = it
                                com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.setAutoCockpitEnabled(ctx, it)
                            }
                        )
                    }
                    androidx.compose.material3.HorizontalDivider(color = theme.outline.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "iDrive / Car Button Navigation"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "iDrive- / Fahrzeugtasten-Steuerung"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "iDrive / Avtomobil Düymələri ilə İdarəetmə"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Управление кнопками авто / iDrive"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "iDrive / Araç Tuşları ile Kontrol"
                                },
                                fontWeight = FontWeight.Bold,
                                color = theme.primaryBright,
                                fontSize = 13.sp
                            )
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Allow navigating app menus with iDrive knob & steering buttons (Off = touch only)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Navigation per iDrive-Controller & Lenkradtasten erlauben (Aus = nur Touch)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "iDrive və sükan düymələri ilə menyuda gəzməyə icazə ver (Bağlı = yalnız sensor)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Навигация по меню шайбой iDrive и кнопками руля (Выкл = только сенсор)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "iDrive kontrolcü ve araç tuşlarıyla menülerde gezinmeye izin ver (Kapalı = sadece dokunmatik)"
                                },
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = idriveControlEnabled,
                            onCheckedChange = {
                                com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.setIdriveControlEnabled(ctx, it)
                                onToggleIdriveControl(it)
                            }
                        )
                    }
                    androidx.compose.material3.HorizontalDivider(color = theme.outline.copy(alpha = 0.45f))
                    var autoCoolDown by remember {
                        mutableStateOf(com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.isAutoCoolDownEnabled(ctx))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Auto Active Cool-Down (≥105°C → 95°C)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Auto-Kühlung (≥105°C → 95°C)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Avto Soyutma (≥105°C → 95°C)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Авто-охлаждение (≥105°C → 95°C)"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Otomatik Aktif Soğutma (≥105°C → 95°C)"
                                },
                                fontWeight = FontWeight.Bold,
                                color = theme.primaryBright,
                                fontSize = 13.sp
                            )
                            Text(
                                text = when (strings.language) {
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Runs radiator fan & water pump at idle when coolant ≥105°C (or oil ≥115°C) until ≤95°C"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Aktiviert Lüfter & Wasserpumpe im Leerlauf ab ≥105°C bis ≤95°C"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Mühərrik rölantidə ≥105°C olduqda fan və su pompasını ≤95°C-dək işlədir"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Включает вентилятор и помпу на холостом ходу при ≥105°C до ≤95°C"
                                    com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Rölantide motor ≥105°C (veya yağ ≥115°C) olduğunda fan ve su pompasını ≤95°C'ye kadar çalıştırır"
                                },
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = autoCoolDown,
                            onCheckedChange = {
                                autoCoolDown = it
                                com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.setAutoCoolDownEnabled(ctx, it)
                            }
                        )
                    }
                }
            }
        }

        // Gemini AI Diagnostic Assistant API Key Card
        item {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            var aiEnabled by remember { mutableStateOf(com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.isAiEnabled(ctx)) }
            var apiKeyDraft by remember { mutableStateOf(com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.getApiKey(ctx)) }
            var savedNotice by remember { mutableStateOf(false) }
            val aiTitle = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "AI Arıza Asistanı (Gemini API Key)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "AI Nasazlıq Asistanı (Gemini API Key)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "KI-Diagnoseassistent (Gemini API-Key)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ИИ-ассистент диагностики (Gemini API Key)"
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "AI Diagnostic Assistant (Gemini API Key)"
            }
            val aiHint = when (strings.language) {
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Teşhis ekranında DTC arızalarını yapay zeka ile analiz etmek için ücretsiz Gemini API anahtarınızı girin."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Diaqnostika bölməsində DTC xətalarını AI ilə analiz etmək üçün pulsuz Gemini API açarınızı daxil edin."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Geben Sie Ihren kostenlosen Gemini API-Schlüssel für die KI-DTC-Analyse ein."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Введите бесплатный ключ Gemini API для ИИ-анализа кодов DTC."
                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Enter your free Gemini API key to enable AI DTC root-cause analysis in Diagnostics."
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
                border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(aiTitle, fontWeight = FontWeight.Bold, color = theme.primaryBright, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Diagnostics'te AI Butonlarını Göster"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Diaqnostikada AI Düymələrini Göstər"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "KI-Buttons in Diagnose anzeigen"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Показывать кнопки ИИ в диагностике"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Show AI Buttons in Diagnostics"
                            },
                            color = theme.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.Switch(
                            checked = aiEnabled,
                            onCheckedChange = {
                                aiEnabled = it
                                com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.setAiEnabled(ctx, it)
                            }
                        )
                    }
                    val sensorPrefs = remember { ctx.getSharedPreferences("bimmer_pro_settings", android.content.Context.MODE_PRIVATE) }
                    var autoScrollSensor by remember { mutableStateOf(sensorPrefs.getBoolean("auto_scroll_sensor", true)) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "Sensör Seçiminde Yukarı Kaydır"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Sensor Seçimində Yuxarı Sürüşdür"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Bei Sensor-Auswahl hochscrollen"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Авто-прокрутка к датчику"
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Auto-Scroll to Sensor Details"
                            },
                            color = theme.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.Switch(
                            checked = autoScrollSensor,
                            onCheckedChange = {
                                autoScrollSensor = it
                                sensorPrefs.edit().putBoolean("auto_scroll_sensor", it).apply()
                            }
                        )
                    }
                    Text(aiHint, color = theme.textSecondary, fontSize = 11.sp)
                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            savedNotice = false
                        },
                        placeholder = "AIzaSy..."
                    )
                    com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton(
                        text = when (strings.language) {
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "API Anahtarını Kaydet"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "API Açarını Yadda Saxla"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "API-Schlüssel speichern"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Сохранить API-ключ"
                            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "Save API Key"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.setApiKey(ctx, apiKeyDraft)
                            savedNotice = true
                        }
                    )
                    if (savedNotice) {
                        Text(
                            text = when (strings.language) {
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> "✓ Gemini API anahtarı kaydedildi."
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "✓ Gemini API açarı yadda saxlanıldı."
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "✓ Gemini API-Schlüssel gespeichert."
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "✓ Ключ Gemini API сохранен."
                                com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN -> "✓ Gemini API key saved."
                            },
                            color = StatusGreen,
                            fontSize = 11.sp
                        )
                    }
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
                                        AppLanguage.EN, AppLanguage.DE -> "Not required in Simulator / Offline mode — applies to physical OBD/ENET adapters only."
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
                }
            }
        }
    }
}
