package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.components.BmwPrimaryButton
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer

@Composable
fun EngineHealthScreen(
    session: BimmerSessionState,
    onRunDidAutoDiscovery: () -> Unit,
    onSaveBenchmarkBaseline: () -> Unit,
    onToggleVoiceGuard: (Boolean) -> Unit,
    onRunDpfRegen: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current

    val injChannels = session.liveChannels.filter { it.id.startsWith("inj_") }
    val maxInj = injChannels.filter { it.history.isNotEmpty() }.maxOfOrNull { kotlin.math.abs(it.currentValue) } ?: 0.35
    val dpfSoot = ((session.dpfHealth?.sootMassGrams ?: 0.0) * 2.5).toInt().coerceIn(0, 100)
    val misfireVal = session.liveChannels.firstOrNull { it.id == "misfire_total" && it.history.isNotEmpty() }?.currentValue?.toInt() ?: 0
    val rawScore = (100 - (maxInj * 12).toInt() - (dpfSoot / 4) - (misfireVal * 3)).coerceIn(35, 100)
    val scoreColor = if (rawScore >= 80) StatusGreen else if (rawScore >= 60) StatusAmber else StatusRed

    val title = when (strings.language) {
        AppLanguage.TR -> "Motor & Güç Sağlığı (DME / DDE)"
        AppLanguage.AZ -> "Mühərrik & Güc Sağlamlığı"
        AppLanguage.DE -> "Motor- & Leistungszustand"
        AppLanguage.RU -> "Состояние двигателя (DME / DDE)"
        AppLanguage.EN -> "Engine & Powertrain Health Hub"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    Text(
                        text = session.engineDidProfile.ecuFamilyTag,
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
            }
        }

        // 1. Overall Engine Health Score
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Genel Motor Sağlık Skoru"
                                AppLanguage.AZ -> "Ümumi Mühərrik Sağlamlıq Skoru"
                                AppLanguage.DE -> "Motor-Gesamtzustand"
                                AppLanguage.RU -> "Общий индекс здоровья двигателя"
                                AppLanguage.EN -> "Overall Engine Health Score"
                            },
                            color = theme.primaryBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text("$rawScore%", color = scoreColor, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                    }
                    LinearProgressIndicator(
                        progress = { rawScore / 100f },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = scoreColor,
                        trackColor = theme.cardElevated
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Max Inj Δ: %.2f mg/hub".format(maxInj),
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Misfire: %d  •  DPF Soot: %d%%".format(misfireVal, dpfSoot),
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // 2. UDS 0x22 DID Auto-Discovery
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "UDS 0x22 DID Otomatik Keşif (Auto-Discovery)"
                            AppLanguage.AZ -> "UDS 0x22 DID Avtomatik Aşkarlama"
                            AppLanguage.DE -> "UDS 0x22 DID Auto-Discovery"
                            AppLanguage.RU -> "Автопоиск UDS 0x22 DID"
                            AppLanguage.EN -> "UDS 0x22 DID Auto-Discovery"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Canlı veride '--' görünen sensörler için alternatif BMW DID adreslerini tarar. Eşleşen: ${session.discoveredDidOverrides.size}"
                            AppLanguage.AZ -> "Canlı datada '--' görünən sensorlar üçün alternativ BMW DID-ləri skan edir. Tapılan: ${session.discoveredDidOverrides.size}"
                            AppLanguage.DE -> "Sucht alternative BMW-DIDs für '--'-Sensoren. Zugeordnet: ${session.discoveredDidOverrides.size}"
                            AppLanguage.RU -> "Ищет альтернативные DID BMW для датчиков со статусом '--'. Найдено: ${session.discoveredDidOverrides.size}"
                            AppLanguage.EN -> "Probes fallback BMW DIDs for sensors showing '--' in Live Data. Mapped: ${session.discoveredDidOverrides.size}"
                        },
                        color = theme.textSecondary,
                        fontSize = 11.sp
                    )
                    BmwPrimaryButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Eksik DID'leri Otomatik Tara & Eşle"
                            AppLanguage.AZ -> "Çatışmayan DID-ləri Avtomatik Axtar"
                            AppLanguage.DE -> "Fehlende DIDs automatisch suchen"
                            AppLanguage.RU -> "Автопоиск недостающих DID"
                            AppLanguage.EN -> "Run DID Auto-Discovery"
                        },
                        icon = Icons.Default.Search,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRunDidAutoDiscovery
                    )
                }
            }
        }

        // 3. Injector Balance & DPF Health
        if (session.injectorCodes.isNotEmpty() || session.dpfHealth != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                    border = adaptiveBorder(theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Enjektör Denge & DPF Durumu"
                                AppLanguage.AZ -> "İnjektor Balansı & DPF Vəziyyəti"
                                AppLanguage.DE -> "Injektor-Abgleich & DPF-Status"
                                AppLanguage.RU -> "Коррекция форсунок и сажевый фильтр (DPF)"
                                AppLanguage.EN -> "Injector Balance & DPF Status"
                            },
                            color = theme.primaryBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        session.injectorCodes.forEach { inj ->
                            val corr = injChannels.firstOrNull { it.id == "inj_${inj.cylinder}" }?.currentValue ?: 0.0
                            val absVal = kotlin.math.abs(corr)
                            val cColor = if (absVal > 2.0) StatusRed else if (absVal > 1.2) StatusAmber else StatusGreen
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("CYL ${inj.cylinder} (IMA: ${inj.imaCode})", color = theme.textPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                Text("%+.2f mg/hub".format(corr), color = cColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                        session.dpfHealth?.let { dpf ->
                            Text(
                                text = "DPF Soot: %.1fg  •  Ash: %.1fg  •  ΔP: %.1f mbar".format(
                                    dpf.sootMassGrams,
                                    dpf.ashMassGrams,
                                    dpf.backpressureMbar
                                ),
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            BmwOutlinedButton(
                                text = when (strings.language) {
                                    AppLanguage.TR -> "DPF Rejenerasyonunu Başlat\n(UDS 0x31)"
                                    AppLanguage.AZ -> "DPF Regenerasiyasını Başlat\n(UDS 0x31)"
                                    AppLanguage.DE -> "DPF-Regeneration starten\n(UDS 0x31)"
                                    AppLanguage.RU -> "Запустить регенерацию DPF\n(UDS 0x31)"
                                    AppLanguage.EN -> "Start DPF Regeneration\n(UDS 0x31)"
                                },
                                icon = Icons.Default.Build,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onRunDpfRegen
                            )
                        }
                    }
                }
            }
        }

        // 4. Driving Voice Guard & Black-Box Lock
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = theme.primaryBright)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (strings.language) {
                                        AppLanguage.TR -> "Sürüş Sesli Uyarı (Voice Guard)"
                                        AppLanguage.AZ -> "Sürüş Səsli Xəbərdarlıq (Voice Guard)"
                                        AppLanguage.DE -> "Sprachwarnung (Voice Guard)"
                                        AppLanguage.RU -> "Голосовой ассистент (Voice Guard)"
                                        AppLanguage.EN -> "Driving Voice Guard"
                                    },
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Coolant > 108°C • Oil > 125°C",
                                    color = theme.textSecondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Knock < -3.0°",
                                    color = theme.textSecondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Black-Box Auto-Locks: ${session.blackBoxLockCount}" +
                                        (session.lastBlackBoxLockReason?.let { " • Last: $it" } ?: ""),
                                    color = theme.textSecondary,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Switch(checked = session.voiceGuardEnabled, onCheckedChange = onToggleVoiceGuard)
                    }
                }
            }
        }

        // 5. Before / After Benchmark Comparison
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Önce / Sonra Araç Benchmark Kıyaslama"
                            AppLanguage.AZ -> "Əvvəl / Sonra Avtomobil Müqayisəsi"
                            AppLanguage.DE -> "Vorher / Nachher Fahrzeug-Benchmark"
                            AppLanguage.RU -> "Сравнение состояния (До / После)"
                            AppLanguage.EN -> "Before / After Vehicle Benchmark"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    val delta = session.benchmarkDelta
                    if (delta != null) {
                        Text(
                            text = "KM: %+d km  •  Battery SOH: %+d%%".format(delta.kmDiff, delta.batterySohDiff),
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "VTG Wear: %+.2f°".format(delta.vtgWearDiff),
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Inj Max: %+.2f mg/hub".format(delta.injectorDiff),
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else {
                        Text(
                            text = when (strings.language) {
                                AppLanguage.TR -> "Bu VIN için henüz referans benchmark kaydı yok."
                                AppLanguage.AZ -> "Bu VIN üçün hələlik referans qeydi yoxdur."
                                AppLanguage.DE -> "Noch keine Referenzmessung für diese VIN."
                                AppLanguage.RU -> "Для этого VIN ещё нет базового снимка."
                                AppLanguage.EN -> "No baseline benchmark saved for this VIN yet."
                            },
                            color = theme.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Mevcut Değerleri Referans (Baseline) Kaydet"
                            AppLanguage.AZ -> "Cari Dəyərləri Referans Kimi Saxla"
                            AppLanguage.DE -> "Aktuelle Werte als Referenz speichern"
                            AppLanguage.RU -> "Сохранить текущие показатели как эталон"
                            AppLanguage.EN -> "Save Current Values as Baseline"
                        },
                        icon = Icons.Default.CompareArrows,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onSaveBenchmarkBaseline
                    )
                }
            }
        }
    }
}
