package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BlackBoxSnapshot(
    val timestamp: String,
    val triggerReason: String,
    val frameCount: Int,
    val summaryLine: String,
    val csvPayload: String
)

/**
 * Automatic Black-Box Pre-Trigger Recorder (60s Rolling Ring-Buffer).
 * Automatically locks a pre/post anomaly snapshot when Coolant > 108°C, Battery < 11.8V,
 * Boost > 1.8 bar, or Misfire > 0 — or via 1-tap manual Lock Snapshot.
 */
@Composable
fun BlackBoxRecorderCard(
    channels: List<LiveSensorChannel>,
    isLiveRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var armed by remember { mutableStateOf(true) }
    val ringBuffer = remember { mutableStateListOf<String>() }
    val lockedSnapshots = remember { mutableStateListOf<BlackBoxSnapshot>() }
    var copiedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(channels.map { it.currentValue }, armed, isLiveRunning) {
        if (!armed || channels.isEmpty()) return@LaunchedEffect
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val top4 = channels.take(4)
        val line = "$ts," + top4.joinToString(",") { "%.2f".format(Locale.US, it.currentValue) }
        ringBuffer.add(line)
        if (ringBuffer.size > 60) ringBuffer.removeAt(0)

        val byId = channels.associateBy { it.id }
        val coolantCh = byId["coolant"]?.takeIf { it.hasReading }
        val battCh = byId["batt"]?.takeIf { it.hasReading }
        val boostCh = byId["boost"]?.takeIf { it.hasReading }
        val targetBoostCh = byId["turbo_target"]?.takeIf { it.hasReading }
        val misfireCh = byId["misfire_total"]?.takeIf { it.hasReading }
        val timingCh = byId["timing_corr"]?.takeIf { it.hasReading }
        val trigger = when {
            (coolantCh?.currentValue ?: 0.0) > 108.0 -> "Coolant > 108°C"
            battCh != null && battCh.currentValue < 11.8 -> "Battery < 11.8V"
            (boostCh?.currentValue ?: 0.0) > 1.8 -> "Boost > 1.8 bar"
            (misfireCh?.currentValue ?: 0.0) > 0.0 -> "Misfire Detected"
            (timingCh?.currentValue ?: 0.0) <= -3.0 -> "Knock / Timing Pull (%.1f°)".format(timingCh?.currentValue ?: 0.0)
            boostCh != null && targetBoostCh != null && targetBoostCh.currentValue > 0.35 && (targetBoostCh.currentValue - boostCh.currentValue) >= 0.40 ->
                "Boost Drop (-%.2f bar)".format(targetBoostCh.currentValue - boostCh.currentValue)
            else -> null
        }
        if (trigger != null && lockedSnapshots.firstOrNull()?.triggerReason != trigger) {
            val header = "Time," + top4.joinToString(",") { it.name }
            lockedSnapshots.add(
                0,
                BlackBoxSnapshot(
                    timestamp = ts,
                    triggerReason = trigger,
                    frameCount = ringBuffer.size,
                    summaryLine = top4.chunked(2).joinToString("\n") { pair ->
                        pair.joinToString(" | ") { "${it.id.uppercase()}: %.1f${it.unit}".format(it.currentValue) }
                    },
                    csvPayload = "$header\n" + ringBuffer.joinToString("\n")
                )
            )
            if (lockedSnapshots.size > 5) lockedSnapshots.removeAt(lockedSnapshots.lastIndex)
        }
    }

    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Black-Box Pre-Trigger Recorder (60s)"
        AppLanguage.AZ -> "Qara Qutu Avtomatik Qeydiyyatçı (60 san)"
        AppLanguage.RU -> "Черный ящик (Буфер 60 сек + автозахват)"
        AppLanguage.TR -> "Arıza Anı Kara Kutusu (60 sn Ring-Buffer)"
    }
    val sub = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> if (armed) "Armed • ${ringBuffer.size}s buffered • ${lockedSnapshots.size} locked" else "Disarmed"
        AppLanguage.AZ -> if (armed) "Aktiv • ${ringBuffer.size} san bufer • ${lockedSnapshots.size} kilidli" else "Passiv"
        AppLanguage.RU -> if (armed) "Активен • ${ringBuffer.size}с в буфере • ${lockedSnapshots.size} сохр." else "Выключен"
        AppLanguage.TR -> if (armed) "Aktif • ${ringBuffer.size} sn tampon • ${lockedSnapshots.size} kilitli kayıt" else "Devre dışı"
    }
    val showLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Show"
        AppLanguage.AZ -> "Göstər"
        AppLanguage.RU -> "Показать"
        AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Hide"
        AppLanguage.AZ -> "Gizlət"
        AppLanguage.RU -> "Скрыть"
        AppLanguage.TR -> "Gizle"
    }
    val manualLockBtn = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Lock 60s Snapshot Now"
        AppLanguage.AZ -> "60 san Qeydi İndi Kilidlə"
        AppLanguage.RU -> "Зафиксировать 60с сейчас"
        AppLanguage.TR -> "Son 60 Saniyeyi Kilitle"
    }

    BmwSectionSurface(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.FiberManualRecord,
                    contentDescription = null,
                    tint = if (armed) StatusRed else theme.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(sub, color = if (lockedSnapshots.isNotEmpty()) StatusAmber else StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.EN, AppLanguage.DE -> "Auto-Lock on Anomaly"
                            AppLanguage.AZ -> "Anomaliyada Avto-Kilidləmə"
                            AppLanguage.RU -> "Автозахват при аномалии"
                            AppLanguage.TR -> "Anomalide Otomatik Kilitle"
                        },
                        color = theme.textPrimary,
                        fontSize = 12.sp
                    )
                    Switch(checked = armed, onCheckedChange = { armed = it })
                }
                BmwOutlinedButton(
                    text = manualLockBtn,
                    icon = Icons.Default.Lock,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                        val top4 = channels.take(4)
                        val header = "Time," + top4.joinToString(",") { it.name }
                        lockedSnapshots.add(
                            0,
                            BlackBoxSnapshot(
                                timestamp = ts,
                                triggerReason = "Manual Lock",
                                frameCount = ringBuffer.size.coerceAtLeast(1),
                                summaryLine = top4.chunked(2).joinToString("\n") { pair ->
                        pair.joinToString(" | ") { "${it.id.uppercase()}: %.1f${it.unit}".format(it.currentValue) }
                    },
                                csvPayload = "$header\n" + ringBuffer.joinToString("\n")
                            )
                        )
                    }
                )
                lockedSnapshots.forEach { snap ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .clickable {
                                val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                cm.setPrimaryClip(android.content.ClipData.newPlainText("BlackBox Snapshot", snap.csvPayload))
                                copiedNotice = true
                            }
                            .padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${snap.timestamp} • ${snap.triggerReason}", color = StatusAmber, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("${snap.frameCount}f • ${if (copiedNotice) "Copied" else "Tap Copy"}", color = theme.primaryBright, fontSize = 10.sp)
                        }
                        Text(snap.summaryLine, color = theme.textSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
