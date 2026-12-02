package com.punhanaghayev.bimmerpro.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.CsvDatalogParser
import com.punhanaghayev.bimmerpro.core.bmw.DatalogReplaySession
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed
import kotlinx.coroutines.delay

/**
 * Interactive CSV Datalog Replay Player & Fault-Moment Timeline Analyzer.
 * Supports loading exported BMW Expert PRO CSV datalogs via SAF or inspecting
 * the current live session history buffer with play/pause & frame scrubbing.
 */
@Composable
fun DatalogReplayCard(
    liveChannels: List<LiveSensorChannel>,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var replaySession by remember { mutableStateOf<DatalogReplaySession?>(null) }
    var frameIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var loadedFileName by remember { mutableStateOf<String?>(null) }

    val csvLauncher = rememberLauncherForActivityResult(
        com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.OpenBmwExpertDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                val parsed = CsvDatalogParser.parse(text)
                if (parsed.frameCount > 1) {
                    replaySession = parsed
                    frameIndex = 0
                    isPlaying = false
                    loadedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "datalog.csv"
                }
            }
        }
    }

    LaunchedEffect(isPlaying, replaySession) {
        val sess = replaySession ?: return@LaunchedEffect
        while (isPlaying && sess.frameCount > 1) {
            delay(180)
            frameIndex = (frameIndex + 1) % sess.frameCount
        }
    }

    val titleMain = when (strings.language) {
        AppLanguage.EN -> "CSV Datalog Replay"
        AppLanguage.DE -> "CSV Datalog-Wiedergabe"
        AppLanguage.AZ -> "CSV Datalog Oynadıcı"
        AppLanguage.RU -> "Воспроизведение CSV лога"
        AppLanguage.TR -> "CSV Datalog Oynatıcı"
    }
    val titleSub = when (strings.language) {
        AppLanguage.EN -> "Timeline Analyzer"
        AppLanguage.DE -> "Zeitachsen-Analyse"
        AppLanguage.AZ -> "Zaman Analizi"
        AppLanguage.RU -> "Анализ временной шкалы"
        AppLanguage.TR -> "Arıza Anı Analizi"
    }
    val sub = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> loadedFileName ?: "Load CSV log or capture current live buffer"
        AppLanguage.AZ -> loadedFileName ?: "CSV faylı açın və ya canlı buferi yükləyin"
        AppLanguage.RU -> loadedFileName ?: "Загрузите CSV или текущий буфер Live"
        AppLanguage.TR -> loadedFileName ?: "CSV dosyası açın veya mevcut canlı kaydı inceleyin"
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
    val loadCsvLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Open .CSV"
        AppLanguage.AZ -> ".CSV Aç"
        AppLanguage.RU -> "Открыть .CSV"
        AppLanguage.TR -> ".CSV Aç"
    }
    val captureBufferLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "Use Live Buffer"
        AppLanguage.AZ -> "Canlı Buferi Yüklə"
        AppLanguage.RU -> "Из буфера Live"
        AppLanguage.TR -> "Canlı Kaydı Yükle"
    }

    val palette = listOf(theme.primaryBright, StatusGreen, StatusAmber, StatusRed)

    BmwSectionSurface(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                Text(titleSub, color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                Text(sub, color = theme.textSecondary, fontSize = 11.sp, lineHeight = 13.sp)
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
                Text(
                    text = if (expanded) hideLabel else showLabel,
                    color = theme.primaryBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    softWrap = false
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = theme.primaryBright,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        BmwSmoothExpandable(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BmwOutlinedButton(
                        text = loadCsvLabel,
                        icon = Icons.Default.FolderOpen,
                        modifier = Modifier.weight(1f),
                        onClick = { csvLauncher.launch(arrayOf("text/*", "*/*")) }
                    )
                    BmwOutlinedButton(
                        text = captureBufferLabel,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val active = liveChannels.take(4)
                            val maxPts = active.maxOfOrNull { it.history.size } ?: 0
                            if (maxPts >= 2) {
                                val csv = buildString {
                                    appendLine("Time," + active.joinToString(",") { it.localizedName(strings) })
                                    for (i in 0 until maxPts) {
                                        val rowVals = active.joinToString(",") { ch ->
                                            val v = ch.history.getOrNull(i) ?: ch.currentValue
                                            "%.2f".format(java.util.Locale.US, v)
                                        }
                                        appendLine("T+${i}s,$rowVals")
                                    }
                                }
                                replaySession = CsvDatalogParser.parse(csv)
                                frameIndex = 0
                                isPlaying = false
                                loadedFileName = when (strings.language) {
                                    AppLanguage.TR -> "Canlı Kayıt ($maxPts kare)"
                                    AppLanguage.AZ -> "Canlı Bufer ($maxPts kadr)"
                                    AppLanguage.DE -> "Live-Puffer ($maxPts Frames)"
                                    AppLanguage.RU -> "Буфер Live ($maxPts кадров)"
                                    AppLanguage.EN -> "Live Buffer ($maxPts frames)"
                                }
                            }
                        }
                    )
                }

                val sess = replaySession
                if (sess != null && sess.frameCount > 1) {
                    val safeFrame = frameIndex.coerceIn(0, sess.frameCount - 1)
                    val plotChannels = sess.channels.take(4)

                    // Multi-Channel Replay Canvas with Scrub Cursor
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0A101B))
                    ) {
                        val w = size.width
                        val h = size.height
                        val pad = 10f

                        for (g in 1..3) {
                            val y = h * (g / 4f)
                            drawLine(Color(0xFF1E293B), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        }

                        plotChannels.forEachIndexed { cIdx, series ->
                            val span = (series.maxValue - series.minValue).coerceAtLeast(0.001)
                            val path = Path()
                            series.values.forEachIndexed { idx, v ->
                                val x = pad + (w - pad * 2) * (idx.toFloat() / (sess.frameCount - 1).coerceAtLeast(1))
                                val norm = ((v - series.minValue) / span).toFloat().coerceIn(0f, 1f)
                                val y = (h - pad) - norm * (h - pad * 2)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, palette[cIdx % palette.size], style = Stroke(width = 2.5f))
                        }

                        // Vertical playback cursor
                        val cx = pad + (w - pad * 2) * (safeFrame.toFloat() / (sess.frameCount - 1).coerceAtLeast(1))
                        drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, 0f), Offset(cx, h), strokeWidth = 2f)
                    }

                    // Play/Pause + Frame Timeline Scrubber
                    val playLabel = when (strings.language) {
                        AppLanguage.TR -> "Oynat"; AppLanguage.AZ -> "Oxut"; AppLanguage.DE -> "Start"; AppLanguage.RU -> "Пуск"; AppLanguage.EN -> "Play"
                    }
                    val pauseLabel = when (strings.language) {
                        AppLanguage.TR -> "Duraklat"; AppLanguage.AZ -> "Fasilə"; AppLanguage.DE -> "Pause"; AppLanguage.RU -> "Пауза"; AppLanguage.EN -> "Pause"
                    }
                    val timeLabel = when (strings.language) {
                        AppLanguage.TR -> "Zaman"; AppLanguage.AZ -> "Zaman"; AppLanguage.DE -> "Zeit"; AppLanguage.RU -> "Время"; AppLanguage.EN -> "Timestamp"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BmwOutlinedButton(
                            text = if (isPlaying) pauseLabel else playLabel,
                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            onClick = { isPlaying = !isPlaying }
                        )
                        Slider(
                            value = safeFrame.toFloat(),
                            onValueChange = {
                                isPlaying = false
                                frameIndex = it.toInt().coerceIn(0, sess.frameCount - 1)
                            },
                            valueRange = 0f..(sess.frameCount - 1).toFloat(),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${safeFrame + 1}/${sess.frameCount}",
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Frame Values Readout (stacked vertically to prevent horizontal overflow)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "$timeLabel: ${sess.timestamps.getOrNull(safeFrame) ?: "-"}",
                            color = theme.primaryBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        plotChannels.forEachIndexed { idx, ch ->
                            val curVal = sess.valueAt(idx, safeFrame) ?: 0.0
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.cardElevated)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(palette[idx % palette.size]))
                                    Text(ch.name, color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    text = "%.2f  (Min %.1f / Max %.1f)".format(curVal, ch.minValue, ch.maxValue),
                                    color = palette[idx % palette.size],
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
