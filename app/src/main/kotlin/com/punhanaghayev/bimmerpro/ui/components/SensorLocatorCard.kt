package com.punhanaghayev.bimmerpro.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.BmwSensorCatalog
import com.punhanaghayev.bimmerpro.core.bmw.BmwSensorSpec
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.SensorIconType
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SensorLocatorCard(
    profile: VehicleProfile,
    liveChannels: List<LiveSensorChannel>,
    focusedSensorId: String? = null,
    onSelectSensorId: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val lang = LocalAppStrings.current.language
    val context = LocalContext.current
    val defaultExpanded = LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded, focusedSensorId) {
        mutableStateOf(defaultExpanded || focusedSensorId != null)
    }

    val sensors = remember(profile.engineCode, profile.modelDisplayName) {
        BmwSensorCatalog.sensorsFor(profile)
    }
    val selectedSensor: BmwSensorSpec? = remember(focusedSensorId, sensors) {
        sensors.firstOrNull { it.id == focusedSensorId } ?: sensors.firstOrNull()
    }
    var searchQuery by remember { mutableStateOf("") }
    var liveTestActive by remember { mutableStateOf(false) }
    var yawDeg by remember { mutableStateOf(-26f) }
    val detailBringRequester = remember { BringIntoViewRequester() }
    val scrollScope = rememberCoroutineScope()
    val autoScrollOnTap = remember(expanded) {
        context.getSharedPreferences("bimmer_pro_settings", Context.MODE_PRIVATE)
            .getBoolean("auto_scroll_sensor", true)
    }

    val filteredSensors = remember(sensors, searchQuery, lang) {
        if (searchQuery.isBlank()) sensors
        else sensors.filter {
            it.localizedName(lang).contains(searchQuery, ignoreCase = true) ||
                it.oemPartNumber.contains(searchQuery, ignoreCase = true) ||
                it.localizedLocation(lang).contains(searchQuery, ignoreCase = true)
        }
    }

    val titleMain = when (lang) {
        AppLanguage.TR -> "Sensör Konum & OEM Kataloğu"
        AppLanguage.AZ -> "Sensor Mövqeyi & OEM Kataloqu"
        AppLanguage.DE -> "Sensor-Position & OEM-Katalog"
        AppLanguage.RU -> "Расположение датчиков и OEM"
        AppLanguage.EN -> "Sensor Locator & OEM Catalog"
    }
    val titleSub = when (lang) {
        AppLanguage.TR -> "${profile.engineCode} • ${sensors.size} sensör & canlı test"
        AppLanguage.AZ -> "${profile.engineCode} • ${sensors.size} sensor & canlı test"
        AppLanguage.DE -> "${profile.engineCode} • ${sensors.size} Sensoren & Live-Test"
        AppLanguage.RU -> "${profile.engineCode} • ${sensors.size} датчиков и тест"
        AppLanguage.EN -> "${profile.engineCode} • ${sensors.size} sensors & live test"
    }
    val showLabel = when (lang) {
        AppLanguage.EN -> "Show"; AppLanguage.DE -> "Anzeigen"; AppLanguage.AZ -> "Göstər"; AppLanguage.RU -> "Показать"; AppLanguage.TR -> "Göster"
    }
    val hideLabel = when (lang) {
        AppLanguage.EN -> "Hide"; AppLanguage.DE -> "Ausblenden"; AppLanguage.AZ -> "Gizlət"; AppLanguage.RU -> "Скрыть"; AppLanguage.TR -> "Gizle"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
        border = adaptiveBorder(theme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                    Text(titleSub, color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.cardElevated)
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // BMW ISTA+ X-Ray Isometric Vehicle & Wiring Harness Sensor Map
                    val copyOem: (String) -> Unit = { oem ->
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("BMW OEM", oem))
                        val msg = when (lang) {
                            AppLanguage.TR -> "OEM Kopyalandı: $oem"
                            AppLanguage.AZ -> "OEM Kopyalandı: $oem"
                            AppLanguage.DE -> "OEM kopiert: $oem"
                            AppLanguage.RU -> "OEM скопирован: $oem"
                            AppLanguage.EN -> "OEM copied: $oem"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }

                    // Interactive 3D Isometric BMW Chassis Sensor Map (same 3D engine as ECU Topology Map)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF070C16))
                                .border(1.dp, theme.outline, RoundedCornerShape(12.dp))
                        ) {
                            val boxW = maxWidth
                            val boxH = maxHeight
                            val rad = Math.toRadians(yawDeg.toDouble())
                            val cosY = kotlin.math.cos(rad).toFloat()
                            val sinY = kotlin.math.sin(rad).toFloat()

                            fun project3D(nx: Float, ny: Float, nz: Float, w: Float, h: Float): Offset {
                                val cx = nx - 0.5f
                                val cy = ny - 0.5f
                                val rx = cx * cosY - cy * sinY
                                val ry = cx * sinY + cy * cosY
                                return Offset(w * (0.5f + rx * 0.72f), h * (0.56f + ry * 0.54f - nz * 0.24f))
                            }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                for (g in 0..4) {
                                    val t = g / 4f
                                    drawLine(Color(0xFF1E293B).copy(alpha = 0.45f), project3D(0.05f, t, 0f, w, h), project3D(0.95f, t, 0f, w, h), strokeWidth = 1f)
                                    drawLine(Color(0xFF1E293B).copy(alpha = 0.45f), project3D(t, 0.05f, 0f, w, h), project3D(t, 0.95f, 0f, w, h), strokeWidth = 1f)
                                }
                                val bodyPts = listOf(
                                    project3D(0.28f, 0.05f, 0.14f, w, h),
                                    project3D(0.50f, 0.03f, 0.16f, w, h),
                                    project3D(0.72f, 0.05f, 0.14f, w, h),
                                    project3D(0.78f, 0.22f, 0.28f, w, h),
                                    project3D(0.77f, 0.80f, 0.30f, w, h),
                                    project3D(0.72f, 0.94f, 0.22f, w, h),
                                    project3D(0.50f, 0.96f, 0.22f, w, h),
                                    project3D(0.28f, 0.94f, 0.22f, w, h),
                                    project3D(0.23f, 0.80f, 0.30f, w, h),
                                    project3D(0.22f, 0.22f, 0.28f, w, h)
                                )
                                val bodyPath = Path().apply {
                                    moveTo(bodyPts[0].x, bodyPts[0].y)
                                    for (i in 1 until bodyPts.size) lineTo(bodyPts[i].x, bodyPts[i].y)
                                    close()
                                }
                                drawPath(
                                    bodyPath,
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF1E293B).copy(alpha = 0.9f), Color(0xFF0F172A).copy(alpha = 0.85f)),
                                        start = project3D(0.2f, 0.05f, 0.2f, w, h),
                                        end = project3D(0.8f, 0.95f, 0.2f, w, h)
                                    )
                                )
                                drawPath(bodyPath, Color(0xFF38BDF8).copy(alpha = 0.65f), style = Stroke(width = 2.0f, join = StrokeJoin.Round))

                                // 3D Roof & Windshield Glass
                                val roofPts = listOf(
                                    project3D(0.32f, 0.30f, 0.56f, w, h),
                                    project3D(0.68f, 0.30f, 0.56f, w, h),
                                    project3D(0.66f, 0.72f, 0.54f, w, h),
                                    project3D(0.34f, 0.72f, 0.54f, w, h)
                                )
                                val roofPath = Path().apply {
                                    moveTo(roofPts[0].x, roofPts[0].y)
                                    for (i in 1 until roofPts.size) lineTo(roofPts[i].x, roofPts[i].y)
                                    close()
                                }
                                drawPath(roofPath, Color(0xFF0EA5E9).copy(alpha = 0.14f))
                                drawPath(roofPath, Color(0xFF60A5FA).copy(alpha = 0.55f), style = Stroke(1.4f))

                                // Glowing Engine Bay Cutaway
                                val engPts = listOf(
                                    project3D(0.35f, 0.10f, 0.26f, w, h),
                                    project3D(0.65f, 0.10f, 0.26f, w, h),
                                    project3D(0.63f, 0.30f, 0.26f, w, h),
                                    project3D(0.37f, 0.30f, 0.26f, w, h)
                                )
                                val engPath = Path().apply {
                                    moveTo(engPts[0].x, engPts[0].y)
                                    for (i in 1 until engPts.size) lineTo(engPts[i].x, engPts[i].y)
                                    close()
                                }
                                drawPath(engPath, Color(0xFF10B981).copy(alpha = 0.20f))
                                drawPath(engPath, Color(0xFF34D399).copy(alpha = 0.7f), style = Stroke(1.5f))
                            }

                            sensors.forEachIndexed { idx, s ->
                                val isSel = selectedSensor?.id == s.id
                                val pt = project3D(s.mapX, s.mapY, 0.34f, boxW.value, boxH.value)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .offset(x = (pt.x - if (isSel) 12f else 9f).dp, y = (pt.y - if (isSel) 12f else 9f).dp)
                                        .size(if (isSel) 24.dp else 18.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) StatusAmber else theme.primaryBright.copy(alpha = 0.88f))
                                        .border(if (isSel) 2.dp else 1.dp, Color.White, CircleShape)
                                        .clickable {
                                            onSelectSensorId(s.id)
                                            liveTestActive = false
                                            val autoScroll = context.getSharedPreferences("bimmer_pro_settings", Context.MODE_PRIVATE)
                                                .getBoolean("auto_scroll_sensor", true)
                                            if (autoScroll) {
                                                scrollScope.launch { detailBringRequester.bringIntoView() }
                                            }
                                        }
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (isSel) Color.Black else Color.White,
                                        fontSize = if (isSel) 9.sp else 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Text(
                                text = "3D MAP • ${profile.chassis.code} ${profile.engineCode}",
                                color = Color(0xFF38BDF8),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xCC0A1220))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        androidx.compose.material3.Slider(
                            value = yawDeg,
                            onValueChange = { yawDeg = it },
                            valueRange = -70f..70f,
                            modifier = Modifier.fillMaxWidth().height(26.dp)
                        )
                    }

                    // Selected Sensor Technical Drawing, Pinout, OEM & Live Test
                    selectedSensor?.let { s ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewRequester(detailBringRequester)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.cardElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Offline Vector Technical Icon
                                SensorVectorDiagram(iconType = s.iconType, accent = theme.primaryBright)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(s.localizedName(lang), color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    val copyHint = when (lang) {
                                        AppLanguage.TR -> "(Basılı tut kopyala)"
                                        AppLanguage.AZ -> "(Basılı saxla kopyala)"
                                        AppLanguage.DE -> "(Gedrückt halten)"
                                        AppLanguage.RU -> "(Удерж. для копир.)"
                                        AppLanguage.EN -> "(Long-press copy)"
                                    }
                                    Text(
                                        text = "OEM: ${s.oemPartNumber}  $copyHint",
                                        color = StatusGreen,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .combinedClickable(
                                                onClick = {},
                                                onLongClick = { copyOem(s.oemPartNumber) }
                                            )
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                            Text(s.localizedLocation(lang), color = theme.textSecondary, fontSize = 11.sp)
                            // Color-coded vertical Pinout list
                            val pinEntries = remember(s.pinout) {
                                s.pinout.split(Regex("\\s*[|;]\\s*|(?=Pin\\s+\\d+:)"))
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0A1220))
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val pinoutTitle = when (lang) {
                                    AppLanguage.TR -> "Soket Pinout Şeması:"
                                    AppLanguage.AZ -> "Soket Pinout Sxemi:"
                                    AppLanguage.DE -> "Stecker-Belegung (Pinout):"
                                    AppLanguage.RU -> "Распиновка разъёма (Pinout):"
                                    AppLanguage.EN -> "Connector Pinout:"
                                }
                                Text(pinoutTitle, color = theme.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                pinEntries.forEachIndexed { pIdx, entry ->
                                    val parts = entry.split(":", limit = 2)
                                    val pinBadge = if (parts.size == 2) parts[0].trim() else "Pin ${pIdx + 1}"
                                    val pinDesc = if (parts.size == 2) parts[1].trim() else entry
                                    val pinColor = when {
                                        pinDesc.contains("5V", true) || pinDesc.contains("12V", true) || pinDesc.contains("Supply", true) || pinDesc.contains("Besleme", true) -> Color(0xFFEF4444)
                                        pinDesc.contains("GND", true) || pinDesc.contains("Ground", true) || pinDesc.contains("Şase", true) -> Color(0xFF38BDF8)
                                        pinDesc.contains("Signal", true) || pinDesc.contains("Sinyal", true) || pinDesc.contains("NTC", true) -> StatusGreen
                                        else -> Color(0xFFA855F7)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = pinBadge,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(pinColor.copy(alpha = 0.85f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                        Text(
                                            text = pinDesc,
                                            color = theme.textPrimary,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                            Text("Spec: ${s.normalRange}", color = theme.textPrimary, fontSize = 10.sp)

                            if (liveTestActive) {
                                val ch = s.livePidId?.let { pid -> liveChannels.firstOrNull { it.id == pid } }
                                val liveValText = if (ch != null) {
                                    "${ch.localizedName(LocalAppStrings.current)}: %.2f %s".format(ch.currentValue, ch.unit)
                                } else {
                                    "PID: ${s.livePidId ?: "N/A"} (Connect / Start Live)"
                                }
                                Text(
                                    text = "✓ $liveValText",
                                    color = StatusGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(StatusGreen.copy(alpha = 0.14f))
                                        .padding(6.dp)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { liveTestActive = !liveTestActive },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.TR -> "Canlı Test"
                                            AppLanguage.AZ -> "Canlı Test"
                                            AppLanguage.DE -> "Live-Test"
                                            AppLanguage.RU -> "Тест Live"
                                            AppLanguage.EN -> "Live Test"
                                        },
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val q = Uri.encode("BMW ${profile.chassis.code} ${profile.engineCode} ${s.oemPartNumber} ${s.nameEn} location")
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?tbm=isch&q=$q"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.TR -> "Fotoğraf / Konum"
                                            AppLanguage.AZ -> "Şəkil / Mövqe"
                                            AppLanguage.DE -> "Foto / Lage"
                                            AppLanguage.RU -> "Фото / Место"
                                            AppLanguage.EN -> "Photo / Location"
                                        },
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val q = Uri.encode("BMW ${profile.chassis.code} ${profile.engineCode} ${s.oemPartNumber} ${s.nameEn} replacement DIY")
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?tbm=vid&q=$q"))
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier.fillMaxWidth().height(32.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.TR -> "Değişim Videosu Ara (Google Video)"
                                        AppLanguage.AZ -> "Dəyişmə Videosu Axtar (Google Video)"
                                        AppLanguage.DE -> "Austausch-Video suchen (Google)"
                                        AppLanguage.RU -> "Найти видео замены (Google)"
                                        AppLanguage.EN -> "Search Replacement Video (Google)"
                                    },
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    BmwCompactTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = when (lang) {
                            AppLanguage.TR -> "Sensör veya OEM kod ara..."
                            AppLanguage.AZ -> "Sensor və ya OEM kod axtar..."
                            AppLanguage.DE -> "Sensor oder OEM-Nr. suchen..."
                            AppLanguage.RU -> "Поиск датчика или OEM..."
                            AppLanguage.EN -> "Search sensor or OEM code..."
                        }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        filteredSensors.forEachIndexed { idx, s ->
                            val active = s.id == selectedSensor?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) theme.primary.copy(alpha = 0.16f) else theme.cardElevated)
                                    .border(1.dp, if (active) theme.primaryBright else theme.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .combinedClickable(
                                        onClick = {
                                            onSelectSensorId(s.id)
                                            liveTestActive = false
                                            val autoScroll = context.getSharedPreferences("bimmer_pro_settings", Context.MODE_PRIVATE)
                                                .getBoolean("auto_scroll_sensor", true)
                                            if (autoScroll) {
                                                scrollScope.launch { detailBringRequester.bringIntoView() }
                                            }
                                        },
                                        onLongClick = { copyOem(s.oemPartNumber) }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (active) StatusAmber else theme.primaryBright.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (active) Color.Black else theme.primaryBright,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.localizedName(lang), color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${s.oemPartNumber} • ${s.localizedLocation(lang)}", color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("▶", color = if (active) theme.primaryBright else theme.textSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorVectorDiagram(iconType: SensorIconType, accent: Color) {
    Canvas(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A1220))
            .padding(6.dp)
    ) {
        val w = size.width
        val h = size.height
        when (iconType) {
            SensorIconType.PRESSURE_TMAP -> {
                drawRoundRect(accent, Offset(w * 0.2f, h * 0.15f), Size(w * 0.6f, h * 0.45f), CornerRadius(6f, 6f), style = Stroke(2.2f))
                drawLine(accent, Offset(w * 0.5f, h * 0.6f), Offset(w * 0.5f, h * 0.92f), strokeWidth = 3f)
            }
            SensorIconType.SOLENOID_VANOS -> {
                drawCircle(accent, radius = w * 0.26f, center = Offset(w * 0.35f, h * 0.35f), style = Stroke(2.2f))
                drawRect(accent, Offset(w * 0.45f, h * 0.45f), Size(w * 0.4f, h * 0.28f), style = Stroke(2.2f))
            }
            SensorIconType.OXYGEN_LAMBDA -> {
                drawLine(accent, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.85f, h * 0.5f), strokeWidth = 4f)
                drawCircle(StatusAmber, radius = 5f, center = Offset(w * 0.2f, h * 0.5f))
            }
            else -> {
                drawRoundRect(accent, Offset(w * 0.25f, h * 0.2f), Size(w * 0.5f, h * 0.6f), CornerRadius(6f, 6f), style = Stroke(2.2f))
                drawCircle(accent, radius = 4f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
    }
}
