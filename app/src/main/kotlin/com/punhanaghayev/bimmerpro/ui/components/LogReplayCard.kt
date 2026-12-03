package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import kotlinx.coroutines.delay
import java.io.File

private data class ReplaySeries(
    val name: String,
    val values: List<Float>,
    val color: Color
)

private data class ReplayDataset(
    val label: String,
    val timestamps: List<String>,
    val series: List<ReplaySeries>
)

private val replayPalette = listOf(
    Color(0xFF42A5F5),
    Color(0xFF00E676),
    Color(0xFFFFB300),
    Color(0xFFAB47BC)
)

private fun loadCsvReplay(file: File): ReplayDataset? {
    val lines = runCatching { file.readLines() }.getOrNull()?.filter { it.isNotBlank() } ?: return null
    if (lines.size < 2) return null
    val headers = lines.first().split(",").map { it.trim() }
    if (headers.size < 2) return null

    val timestamps = mutableListOf<String>()
    val colCount = (headers.size - 1).coerceAtMost(4)
    val columns = List(colCount) { mutableListOf<Float>() }

    lines.drop(1).forEach { row ->
        val parts = row.split(",")
        if (parts.size >= 2) {
            timestamps.add(parts[0].trim())
            for (c in 0 until colCount) {
                val parsed = parts.getOrNull(c + 1)?.trim()?.toFloatOrNull() ?: 0f
                columns[c].add(parsed)
            }
        }
    }
    if (timestamps.isEmpty()) return null

    val series = (0 until colCount).map { idx ->
        ReplaySeries(
            name = headers[idx + 1].take(18),
            values = columns[idx],
            color = replayPalette[idx % replayPalette.size]
        )
    }
    return ReplayDataset(label = file.name, timestamps = timestamps, series = series)
}

private fun buildLiveBufferReplay(channels: List<LiveSensorChannel>, label: String): ReplayDataset? {
    val active = channels.filter { it.history.size >= 2 }.take(4)
    if (active.isEmpty()) return null
    val maxLen = active.maxOf { it.history.size }
    val timestamps = (0 until maxLen).map { "#${it + 1}" }
    val series = active.mapIndexed { idx, ch ->
        val vals = if (ch.history.size == maxLen) {
            ch.history
        } else {
            val pad = List(maxLen - ch.history.size) { ch.history.firstOrNull() ?: 0f }
            pad + ch.history
        }
        ReplaySeries(
            name = "${ch.id.replace("_", " ").uppercase()} (${ch.unit})".trim(),
            values = vals,
            color = replayPalette[idx % replayPalette.size]
        )
    }
    return ReplayDataset(label = label, timestamps = timestamps, series = series)
}

/**
 * Interactive Telemetry Log Replay (CSV & Live Ring-Buffer Scrubber).
 * Allows scrubbing forward/backward through recorded driving logs with synchronized waveform playback.
 */
@Composable
fun LogReplayCard(
    channels: List<LiveSensorChannel>,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val defaultExpanded = LocalDefaultPanelsExpanded.current

    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var fileMenuExpanded by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var speedMultiplier by remember { mutableIntStateOf(1) }
    var currentFrameFloat by remember { mutableFloatStateOf(0f) }

    val csvFiles = remember(refreshTrigger) {
        val dir = File(context.cacheDir, "reports")
        dir.listFiles { f -> f.isFile && f.extension.equals("csv", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    val liveBufferLabel = when (strings.language) {
        AppLanguage.TR -> "Aktif Oturum Tamponu (Canlı Geçmiş)"
        AppLanguage.AZ -> "Aktiv Sessiya Buferi (Canlı Tarixçə)"
        AppLanguage.DE -> "Aktiver Sitzungspuffer (Live-Verlauf)"
        AppLanguage.RU -> "Буфер текущей сессии (История)"
        AppLanguage.EN -> "Active Session Buffer (Live History)"
    }

    val dataset = remember(selectedFileName, csvFiles, channels, refreshTrigger) {
        val chosen = selectedFileName?.let { name -> csvFiles.firstOrNull { it.name == name } }
            ?: csvFiles.firstOrNull()
        chosen?.let { loadCsvReplay(it) } ?: buildLiveBufferReplay(channels, liveBufferLabel)
    }

    val frameCount = dataset?.timestamps?.size ?: 0
    val safeFrameIndex = if (frameCount > 0) currentFrameFloat.toInt().coerceIn(0, frameCount - 1) else 0

    LaunchedEffect(isPlaying, speedMultiplier, frameCount) {
        while (isPlaying && frameCount > 1) {
            delay((240L / speedMultiplier).coerceAtLeast(40L))
            val next = safeFrameIndex + 1
            if (next >= frameCount) {
                currentFrameFloat = 0f
                isPlaying = false
            } else {
                currentFrameFloat = next.toFloat()
            }
        }
    }

    val title = when (strings.language) {
        AppLanguage.TR -> "Kayıt Tekrar Oynatma (Log Replay)"
        AppLanguage.AZ -> "Qeyd Təkrar Oynatma (Log Replay)"
        AppLanguage.DE -> "Log-Wiedergabe (Telemetry Replay)"
        AppLanguage.RU -> "Воспроизведение логов (Log Replay)"
        AppLanguage.EN -> "Telemetry Log Replay (Scrubber)"
    }
    val showLabel = when (strings.language) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (strings.language) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)),
        border = BorderStroke(1.dp, theme.primaryBright.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                    Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(if (expanded) hideLabel else showLabel, color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { fileMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth().height(34.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = dataset?.label ?: liveBufferLabel,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            DropdownMenu(
                                expanded = fileMenuExpanded,
                                onDismissRequest = { fileMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(liveBufferLabel, fontSize = 11.sp) },
                                    onClick = {
                                        selectedFileName = "__LIVE__"
                                        currentFrameFloat = 0f
                                        isPlaying = false
                                        fileMenuExpanded = false
                                    }
                                )
                                csvFiles.forEach { file ->
                                    DropdownMenuItem(
                                        text = { Text(file.name, fontSize = 11.sp) },
                                        onClick = {
                                            selectedFileName = file.name
                                            currentFrameFloat = 0f
                                            isPlaying = false
                                            fileMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                refreshTrigger++
                                currentFrameFloat = 0f
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh logs", tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                        }
                    }

                    if (dataset == null || frameCount < 2) {
                        val emptyText = when (strings.language) {
                            AppLanguage.TR -> "Tekrar oynatmak için önce Canlı Veri akışını başlatın veya CSV Dışa Aktar yapın."
                            AppLanguage.AZ -> "Oynatmaq üçün əvvəlcə Canlı axını başladın və ya CSV İxrac edin."
                            AppLanguage.DE -> "Starten Sie Live-Daten oder exportieren Sie zuerst eine CSV-Datei."
                            AppLanguage.RU -> "Запустите поток данных или экспортируйте CSV для воспроизведения."
                            AppLanguage.EN -> "Start live streaming or export a CSV log first to replay telemetry."
                        }
                        Text(emptyText, color = theme.textSecondary, fontSize = 11.sp)
                    } else {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.surface)
                                .padding(8.dp)
                        ) {
                            dataset.series.forEach { s ->
                                val minV = s.values.minOrNull() ?: 0f
                                val maxV = s.values.maxOrNull() ?: 1f
                                val span = (maxV - minV).coerceAtLeast(0.01f)
                                val path = Path()
                                s.values.forEachIndexed { idx, v ->
                                    val x = (idx.toFloat() / (frameCount - 1).coerceAtLeast(1)) * size.width
                                    val y = size.height - (((v - minV) / span).coerceIn(0f, 1f) * size.height)
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, color = s.color, style = Stroke(width = 2.6f))
                            }
                            val cursorX = (safeFrameIndex.toFloat() / (frameCount - 1).coerceAtLeast(1)) * size.width
                            drawLine(
                                color = Color.White,
                                start = Offset(cursorX, 0f),
                                end = Offset(cursorX, size.height),
                                strokeWidth = 2.5f
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.primaryBright.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = theme.primaryBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Slider(
                                value = safeFrameIndex.toFloat(),
                                onValueChange = {
                                    isPlaying = false
                                    currentFrameFloat = it
                                },
                                valueRange = 0f..(frameCount - 1).toFloat(),
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = theme.primaryBright,
                                    activeTrackColor = theme.primaryBright
                                )
                            )
                            OutlinedButton(
                                onClick = {
                                    speedMultiplier = when (speedMultiplier) {
                                        1 -> 2
                                        2 -> 5
                                        else -> 1
                                    }
                                },
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("${speedMultiplier}x", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "Frame ${safeFrameIndex + 1}/$frameCount (${dataset.timestamps[safeFrameIndex]})",
                            color = theme.textSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dataset.series.forEach { s ->
                                val valAtCursor = s.values.getOrNull(safeFrameIndex) ?: 0f
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(theme.surface)
                                        .padding(horizontal = 4.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = s.name.substringBefore(" ("),
                                        color = theme.textSecondary,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "%.2f".format(valAtCursor),
                                        color = s.color,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        softWrap = false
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
