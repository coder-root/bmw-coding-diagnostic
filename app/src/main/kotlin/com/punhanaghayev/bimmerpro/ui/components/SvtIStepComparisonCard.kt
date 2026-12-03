package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.punhanaghayev.bimmerpro.core.bmw.BmwChassis
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen

private enum class SvtModuleStatus {
    ORIGINAL,
    UPDATED,
    RETROFITTED
}

private data class SvtComparisonRow(
    val ecu: EcuModule,
    val status: SvtModuleStatus,
    val svkText: String
)

private fun resolveFactoryIStep(profile: VehicleProfile): String {
    if (profile.factoryILevel.isNotBlank()) return profile.factoryILevel
    if (profile.iLevel.isNotBlank()) return profile.iLevel
    val yy = (profile.productionYear % 100).toString().padStart(2, '0')
    return when (profile.chassis.family) {
        SeriesFamily.E_SERIES -> when (profile.chassis) {
            BmwChassis.E60 -> "E060-10-09-500"
            BmwChassis.E70 -> "E070-12-07-500"
            else -> "E089-11-09-500"
        }
        SeriesFamily.F_SERIES -> when (profile.chassis) {
            BmwChassis.F10 -> "F010-$yy-07-500"
            BmwChassis.F30 -> "F020-$yy-07-500"
            BmwChassis.F15 -> "F025-$yy-07-500"
            else -> "F010-14-07-500"
        }
        SeriesFamily.G_SERIES -> "S15A-$yy-07-520"
        SeriesFamily.I_SERIES -> "S18A-$yy-07-530"
    }
}

/**
 * SVT / I-Step Software & Module History Comparison Card.
 * Compares scanned ECU SVK identities (HWEL / BTLD / SWFL / CAFD) against the expected factory I-Level.
 */
@Composable
fun SvtIStepComparisonCard(
    profile: VehicleProfile,
    ecus: List<EcuModule>,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }

    val factoryIStep = remember(profile.chassis, profile.productionYear, profile.factoryILevel, profile.iLevel) {
        resolveFactoryIStep(profile)
    }

    val rows = remember(ecus, profile.productionYear) {
        ecus.map { ecu ->
            val svk = ecu.svkSummary ?: "SW: ${ecu.softwareVersion}${ecu.cafdId?.let { " • CAFD: $it" } ?: ""}"
            val status = when {
                ecu.softwareVersion.contains("LIVE", ignoreCase = true) ||
                    svk.contains("SWFL_LIVE", ignoreCase = true) ||
                    ecu.variantName?.contains("Updated", ignoreCase = true) == true -> SvtModuleStatus.UPDATED
                ecu.shortName.contains("ASD", ignoreCase = true) ||
                    (ecu.shortName.contains("NBT", ignoreCase = true) && profile.productionYear < 2013) -> SvtModuleStatus.RETROFITTED
                else -> SvtModuleStatus.ORIGINAL
            }
            SvtComparisonRow(ecu = ecu, status = status, svkText = svk)
        }
    }

    val originalCount = rows.count { it.status == SvtModuleStatus.ORIGINAL }
    val changedCount = rows.size - originalCount

    val titleLine1 = when (strings.language) {
        AppLanguage.EN -> "SVT / I-Step Software"
        AppLanguage.DE -> "SVT / I-Stufe Software"
        AppLanguage.AZ -> "SVT / I-Step Proqram"
        AppLanguage.RU -> "SVT / I-Step ПО"
        AppLanguage.TR -> "SVT / I-Step Yazılım"
    }
    val titleLine2 = when (strings.language) {
        AppLanguage.EN -> "Module History"
        AppLanguage.DE -> "& Modulhistorie"
        AppLanguage.AZ -> "və Modul Tarixçəsi"
        AppLanguage.RU -> "и история модулей"
        AppLanguage.TR -> "& Modül Geçmişi"
    }
    val showLabel = when (strings.language) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (strings.language) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    BmwSectionSurface(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.padding(top = 2.dp).size(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(titleLine1, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    Text(titleLine2, color = theme.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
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
                Text(if (expanded) hideLabel else showLabel, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, softWrap = false)
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = theme.primaryBright,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        BmwSmoothExpandable(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.surface)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.EN -> "Target Factory I-Level"
                                AppLanguage.DE -> "Werkseitige I-Stufe"
                                AppLanguage.AZ -> "Zavod I-Level Səviyyəsi"
                                AppLanguage.RU -> "Заводской уровень I-Step"
                                AppLanguage.TR -> "Fabrika I-Level Seviyesi"
                            },
                            color = theme.textSecondary,
                            fontSize = 10.sp
                        )
                        Text(
                            text = factoryIStep,
                            color = theme.primaryBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN -> "Original: $originalCount • Updated: $changedCount"
                            AppLanguage.DE -> "Original: $originalCount • Geändert: $changedCount"
                            AppLanguage.AZ -> "Orijinal: $originalCount • Yenilənmiş: $changedCount"
                            AppLanguage.RU -> "Ориг: $originalCount • Обновл: $changedCount"
                            AppLanguage.TR -> "Orijinal: $originalCount • Güncel/Değişen: $changedCount"
                        },
                        color = if (changedCount == 0) StatusGreen else StatusAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (rows.isEmpty()) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN -> "Run ECU scan to compare SVT/CAFD software identities."
                            AppLanguage.DE -> "ECU-Scan starten, um SVT/CAFD-Daten zu vergleichen."
                            AppLanguage.AZ -> "SVT/CAFD müqayisəsi üçün ECU skanı başladın."
                            AppLanguage.RU -> "Запустите скан ЭБУ для сравнения SVT/CAFD."
                            AppLanguage.TR -> "SVT/CAFD yazılım kimliklerini karşılaştırmak için ECU taraması başlatın."
                        },
                        color = theme.textSecondary,
                        fontSize = 11.sp
                    )
                } else {
                    rows.forEach { row ->
                        val badgeColor = if (row.status == SvtModuleStatus.ORIGINAL) StatusGreen else StatusAmber
                        val badgeText = when (row.status) {
                            SvtModuleStatus.ORIGINAL -> when (strings.language) {
                                AppLanguage.EN -> "ORIGINAL"
                                AppLanguage.DE -> "ORIGINAL"
                                AppLanguage.AZ -> "ORİJİNAL"
                                AppLanguage.RU -> "ОРИГИНАЛ"
                                AppLanguage.TR -> "ORİJİNAL"
                            }
                            SvtModuleStatus.UPDATED -> when (strings.language) {
                                AppLanguage.EN -> "UPDATED"
                                AppLanguage.DE -> "AKTUALISIERT"
                                AppLanguage.AZ -> "YENİLƏNİB"
                                AppLanguage.RU -> "ОБНОВЛЁН"
                                AppLanguage.TR -> "GÜNCELLENMİŞ"
                            }
                            SvtModuleStatus.RETROFITTED -> when (strings.language) {
                                AppLanguage.EN -> "RETROFIT"
                                AppLanguage.DE -> "NACHRÜSTUNG"
                                AppLanguage.AZ -> "SONRADAN"
                                AppLanguage.RU -> "ДООСНАЩЕНИЕ"
                                AppLanguage.TR -> "SONRADAN"
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardElevated)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${row.ecu.shortName} (${row.ecu.addressHex})",
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(badgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(badgeText, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            val formattedSvk = row.svkText
                                .replace(" • SWFL:", "\nSWFL:")
                                .replace(" | SWFL:", "\nSWFL:")
                                .replace(" • SWFL_", "\nSWFL: SWFL_")
                                .replace(" | SWFL_", "\nSWFL: SWFL_")
                            Text(
                                text = formattedSvk,
                                color = theme.textSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
