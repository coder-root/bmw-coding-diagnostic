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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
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
    var yawDeg by remember { mutableStateOf(32f) }
    var pitchTilt by remember { mutableStateOf(0.56f) }
    var autoRotate360 by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(autoRotate360) {
        while (autoRotate360) {
            kotlinx.coroutines.delay(32L)
            yawDeg = (yawDeg + 1.4f) % 360f
        }
    }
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

                    // Modern 360° Interactive 3D BMW Chassis Sensor Map with Anti-Overlap Badges & Leader Lines
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF050A14), Color(0xFF0B1526), Color(0xFF060B15))
                                    )
                                )
                                .border(1.dp, theme.primaryBright.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        autoRotate360 = false
                                        yawDeg = ((yawDeg + dragAmount.x * 0.45f) % 360f + 360f) % 360f
                                        pitchTilt = (pitchTilt + dragAmount.y * 0.002f).coerceIn(0.30f, 0.85f)
                                    }
                                }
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
                                return Offset(
                                    w * (0.5f + rx * 0.68f),
                                    h * (0.55f + ry * pitchTilt - nz * 0.28f)
                                )
                            }

                            // Compute 3D anchor points + collision-free badge positions (in dp space)
                            val badgeLayout = remember(sensors, yawDeg, pitchTilt, boxW.value, boxH.value) {
                                val w = boxW.value
                                val h = boxH.value
                                val anchors = sensors.mapIndexed { idx, s ->
                                    val z = if (s.mapY < 0.35f) 0.30f else if (s.mapY > 0.72f) 0.28f else 0.36f
                                    val pt = project3D(s.mapX, s.mapY, z, w, h)
                                    Triple(idx, s, pt)
                                }
                                val placed = anchors.map { (_, _, pt) -> pt.x to pt.y }.toMutableList()
                                val minDist = 31f
                                // Iterative repulsion pass so numbered badges never overlap
                                repeat(10) {
                                    for (i in placed.indices) {
                                        for (j in i + 1 until placed.size) {
                                            val dx = placed[j].first - placed[i].first
                                            val dy = placed[j].second - placed[i].second
                                            val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                            if (dist < minDist) {
                                                val safeDist = if (dist < 0.1f) 0.1f else dist
                                                val nx = if (dist < 0.1f) (if (i % 2 == 0) 1f else -1f) else dx / safeDist
                                                val ny = if (dist < 0.1f) (if (j % 2 == 0) 0.7f else -0.7f) else dy / safeDist
                                                val push = (minDist - dist) * 0.55f
                                                placed[i] = (placed[i].first - nx * push).coerceIn(22f, w - 22f) to
                                                    (placed[i].second - ny * push).coerceIn(36f, h - 42f)
                                                placed[j] = (placed[j].first + nx * push).coerceIn(22f, w - 22f) to
                                                    (placed[j].second + ny * push).coerceIn(36f, h - 42f)
                                            }
                                        }
                                    }
                                }
                                anchors.mapIndexed { i, (idx, s, anchor) ->
                                    val badge = Offset(placed[i].first, placed[i].second)
                                    Triple(idx, s, anchor to badge)
                                }
                            }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val densityScale = w / boxW.value.coerceAtLeast(1f)

                                // Perspective Floor Grid
                                for (g in 0..6) {
                                    val t = g / 6f
                                    drawLine(Color(0xFF1E293B).copy(alpha = 0.45f), project3D(0.05f, t, 0f, w, h), project3D(0.95f, t, 0f, w, h), strokeWidth = 1f)
                                    drawLine(Color(0xFF1E293B).copy(alpha = 0.45f), project3D(t, 0.05f, 0f, w, h), project3D(t, 0.95f, 0f, w, h), strokeWidth = 1f)
                                }

                                // 4 Wheels (3D Tire Discs)
                                listOf(
                                    0.22f to 0.22f,
                                    0.78f to 0.22f,
                                    0.22f to 0.78f,
                                    0.78f to 0.78f
                                ).forEach { (wx, wy) ->
                                    val wPt = project3D(wx, wy, 0.08f, w, h)
                                    drawCircle(Color(0xFF0F172A), radius = 14f, center = wPt)
                                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.55f), radius = 14f, center = wPt, style = Stroke(2f))
                                    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.5f), radius = 6f, center = wPt)
                                }

                                // Lower Chassis Body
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
                                        colors = listOf(Color(0xFF1E293B).copy(alpha = 0.88f), Color(0xFF0F172A).copy(alpha = 0.85f)),
                                        start = project3D(0.2f, 0.05f, 0.2f, w, h),
                                        end = project3D(0.8f, 0.95f, 0.2f, w, h)
                                    )
                                )
                                drawPath(bodyPath, Color(0xFF38BDF8).copy(alpha = 0.70f), style = Stroke(width = 2.2f, join = StrokeJoin.Round))

                                // 3D Roof & Pillars
                                val roofPts = listOf(
                                    project3D(0.32f, 0.32f, 0.56f, w, h),
                                    project3D(0.68f, 0.32f, 0.56f, w, h),
                                    project3D(0.66f, 0.72f, 0.54f, w, h),
                                    project3D(0.34f, 0.72f, 0.54f, w, h)
                                )
                                val roofPath = Path().apply {
                                    moveTo(roofPts[0].x, roofPts[0].y)
                                    for (i in 1 until roofPts.size) lineTo(roofPts[i].x, roofPts[i].y)
                                    close()
                                }
                                drawPath(roofPath, Color(0xFF0EA5E9).copy(alpha = 0.14f))
                                drawPath(roofPath, Color(0xFF60A5FA).copy(alpha = 0.65f), style = Stroke(1.6f))
                                // A & C Pillars
                                listOf(
                                    project3D(0.24f, 0.24f, 0.28f, w, h) to roofPts[0],
                                    project3D(0.76f, 0.24f, 0.28f, w, h) to roofPts[1],
                                    project3D(0.75f, 0.82f, 0.28f, w, h) to roofPts[2],
                                    project3D(0.25f, 0.82f, 0.28f, w, h) to roofPts[3]
                                ).forEach { (base, top) ->
                                    drawLine(Color(0xFF60A5FA).copy(alpha = 0.45f), base, top, strokeWidth = 1.4f)
                                }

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
                                drawPath(engPath, Color(0xFF10B981).copy(alpha = 0.22f))
                                drawPath(engPath, Color(0xFF34D399).copy(alpha = 0.78f), style = Stroke(1.6f))

                                // BMW Angel-Eye Headlights (Front) & L-Shape Taillights (Rear) + Side Mirrors
                                val hlLeft = project3D(0.32f, 0.05f, 0.16f, w, h)
                                val hlRight = project3D(0.68f, 0.05f, 0.16f, w, h)
                                drawCircle(Color(0xFFBAE6FD), radius = 4.5f, center = hlLeft)
                                drawCircle(Color(0xFFBAE6FD), radius = 4.5f, center = hlRight)
                                val tlLeft = project3D(0.32f, 0.94f, 0.23f, w, h)
                                val tlRight = project3D(0.68f, 0.94f, 0.23f, w, h)
                                drawCircle(Color(0xFFEF4444), radius = 4.5f, center = tlLeft)
                                drawCircle(Color(0xFFEF4444), radius = 4.5f, center = tlRight)
                                // Side Mirrors
                                drawCircle(Color(0xFF38BDF8), radius = 3.5f, center = project3D(0.18f, 0.34f, 0.32f, w, h))
                                drawCircle(Color(0xFF38BDF8), radius = 3.5f, center = project3D(0.82f, 0.34f, 0.32f, w, h))

                                // Front Direction Arrow on 3D Floor
                                val arrowTip = project3D(0.50f, -0.02f, 0.02f, w, h)
                                val arrowBaseL = project3D(0.44f, 0.02f, 0.02f, w, h)
                                val arrowBaseR = project3D(0.56f, 0.02f, 0.02f, w, h)
                                val arrowPath = Path().apply {
                                    moveTo(arrowTip.x, arrowTip.y)
                                    lineTo(arrowBaseL.x, arrowBaseL.y)
                                    lineTo(arrowBaseR.x, arrowBaseR.y)
                                    close()
                                }
                                drawPath(arrowPath, Color(0xFF34D399).copy(alpha = 0.85f))

                                // Leader lines & exact anchor dots on chassis
                                badgeLayout.forEach { (_, s, pts) ->
                                    val isSel = selectedSensor?.id == s.id
                                    val anchorPx = Offset(pts.first.x * densityScale, pts.first.y * densityScale)
                                    val badgePx = Offset(pts.second.x * densityScale, pts.second.y * densityScale)
                                    val lineColor = if (isSel) StatusAmber else Color(0xFF38BDF8).copy(alpha = 0.65f)
                                    drawLine(lineColor, anchorPx, badgePx, strokeWidth = if (isSel) 2.5f else 1.3f)
                                    drawCircle(lineColor, radius = if (isSel) 5.5f else 3.5f, center = anchorPx)
                                }
                            }

                            // Clickable Collision-Free Numbered Sensor Badges
                            badgeLayout.forEach { (idx, s, pts) ->
                                val isSel = selectedSensor?.id == s.id
                                val badgePt = pts.second
                                val badgeSize = if (isSel) 30f else 26f
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .offset(x = (badgePt.x - badgeSize / 2f).dp, y = (badgePt.y - badgeSize / 2f).dp)
                                        .size(badgeSize.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) StatusAmber else Color(0xFF0F172A).copy(alpha = 0.94f))
                                        .border(if (isSel) 2.2.dp else 1.4.dp, if (isSel) Color.White else theme.primaryBright, CircleShape)
                                        .clickable {
                                            onSelectSensorId(s.id)
                                            liveTestActive = false
                                            if (autoScrollOnTap) {
                                                scrollScope.launch { detailBringRequester.bringIntoView() }
                                            }
                                        }
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (isSel) Color.Black else Color.White,
                                        fontSize = if (isSel) 11.sp else 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            // Top-left 360° badge + Top-right Auto-360 / Reset controls
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "360° 3D • ${profile.chassis.code} • ${yawDeg.toInt()}°",
                                    color = Color(0xFF38BDF8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xCC0A1220))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (autoRotate360) "⏸ 360°" else "▶ 360°",
                                        color = if (autoRotate360) StatusAmber else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xCC0A1220))
                                            .border(1.dp, if (autoRotate360) StatusAmber else theme.outline, RoundedCornerShape(6.dp))
                                            .clickable { autoRotate360 = !autoRotate360 }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                    Text(
                                        text = "↺",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xCC0A1220))
                                            .border(1.dp, theme.outline, RoundedCornerShape(6.dp))
                                            .clickable {
                                                autoRotate360 = false
                                                yawDeg = 32f
                                                pitchTilt = 0.56f
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // 3D Projected FRONT / REAR Orientation Badges
                            val frontPt = project3D(0.50f, 0.01f, 0.04f, boxW.value, boxH.value)
                            val rearPt = project3D(0.50f, 0.99f, 0.04f, boxW.value, boxH.value)
                            val frontLabel = when (lang) {
                                AppLanguage.TR -> "ÖN ▲"
                                AppLanguage.AZ -> "ÖN ▲"
                                AppLanguage.DE -> "VORNE ▲"
                                AppLanguage.RU -> "ПЕРЕД ▲"
                                AppLanguage.EN -> "FRONT ▲"
                            }
                            val rearLabel = when (lang) {
                                AppLanguage.TR -> "ARKA ▼"
                                AppLanguage.AZ -> "ARXA ▼"
                                AppLanguage.DE -> "HINTEN ▼"
                                AppLanguage.RU -> "ЗАД ▼"
                                AppLanguage.EN -> "REAR ▼"
                            }
                            Text(
                                text = frontLabel,
                                color = Color(0xFF34D399),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .offset(x = (frontPt.x - 24f).coerceIn(6f, boxW.value - 54f).dp, y = (frontPt.y - 10f).coerceIn(32f, boxH.value - 64f).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xBB050A14))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                            Text(
                                text = rearLabel,
                                color = Color(0xFFF87171),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .offset(x = (rearPt.x - 24f).coerceIn(6f, boxW.value - 54f).dp, y = (rearPt.y - 10f).coerceIn(32f, boxH.value - 64f).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xBB050A14))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )

                            // Bottom floating selected sensor tooltip (2-line wrapped so long sensor names never truncate)
                            selectedSensor?.let { sel ->
                                val selIdx = sensors.indexOfFirst { it.id == sel.id } + 1
                                Text(
                                    text = "#$selIdx • ${sel.localizedName(lang)} (${sel.oemPartNumber})",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xDD0A1220))
                                        .border(1.dp, StatusAmber.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        androidx.compose.material3.Slider(
                            value = yawDeg,
                            onValueChange = {
                                autoRotate360 = false
                                yawDeg = it
                            },
                            valueRange = 0f..360f,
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
