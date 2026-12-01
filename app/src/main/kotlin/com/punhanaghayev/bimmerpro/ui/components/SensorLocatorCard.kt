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
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .bringIntoViewRequester(detailBringRequester)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF040914))
                            .border(1.dp, theme.outline, RoundedCornerShape(12.dp))
                    ) {
                        val bw = maxWidth
                        val bh = maxHeight
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // 3D Studio Backdrop & Floor Glow
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF071124), Color(0xFF040812), Color(0xFF091529))
                                )
                            )
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF0EA5E9).copy(alpha = 0.28f), Color.Transparent),
                                    center = Offset(w * 0.50f, h * 0.78f),
                                    radius = w * 0.44f
                                ),
                                topLeft = Offset(w * 0.08f, h * 0.65f),
                                size = Size(w * 0.84f, h * 0.26f)
                            )

                            // 3D Perspective BMW G-Series Sedan/Coupe Body (3/4 Front-Left Studio Angle)
                            val bodyShell = Path().apply {
                                moveTo(w * 0.08f, h * 0.65f) // Front splitter left
                                lineTo(w * 0.11f, h * 0.50f) // Front bumper nose
                                lineTo(w * 0.30f, h * 0.37f) // Hood power-dome
                                lineTo(w * 0.46f, h * 0.19f) // Windshield top
                                lineTo(w * 0.74f, h * 0.18f) // Roofline Hofmeister kink
                                lineTo(w * 0.89f, h * 0.36f) // Rear decklid
                                lineTo(w * 0.91f, h * 0.53f) // Rear bumper
                                lineTo(w * 0.74f, h * 0.63f) // Rear diffuser
                                lineTo(w * 0.38f, h * 0.78f) // M-Sport side skirt
                                lineTo(w * 0.14f, h * 0.74f) // Front wheel arch lip
                                close()
                            }
                            drawPath(
                                path = bodyShell,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF283548), Color(0xFF152033), Color(0xFF0B1220)),
                                    start = Offset(w * 0.15f, h * 0.2f),
                                    end = Offset(w * 0.85f, h * 0.8f)
                                )
                            )
                            drawPath(bodyShell, Color(0xFF64748B).copy(alpha = 0.75f), style = Stroke(width = 2.2f, join = StrokeJoin.Round))

                            // 3D Glass Greenhouse with Sky Reflection
                            val glassPath = Path().apply {
                                moveTo(w * 0.33f, h * 0.36f)
                                lineTo(w * 0.47f, h * 0.21f)
                                lineTo(w * 0.72f, h * 0.20f)
                                lineTo(w * 0.83f, h * 0.34f)
                                lineTo(w * 0.54f, h * 0.39f)
                                close()
                            }
                            drawPath(
                                path = glassPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.26f), Color(0xFF0F172A).copy(alpha = 0.85f)),
                                    start = Offset(w * 0.35f, h * 0.20f),
                                    end = Offset(w * 0.75f, h * 0.40f)
                                )
                            )
                            drawPath(glassPath, Color(0xFF94A3B8).copy(alpha = 0.5f), style = Stroke(1.4f))

                            // 3D Illuminated BMW Twin Kidney Grilles + Dual L-Shape Angel-Eye DRLs
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
                                topLeft = Offset(w * 0.125f, h * 0.56f),
                                size = Size(w * 0.045f, h * 0.065f),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = Stroke(2.2f)
                            )
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
                                topLeft = Offset(w * 0.18f, h * 0.575f),
                                size = Size(w * 0.045f, h * 0.065f),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = Stroke(2.2f)
                            )
                            // Angel Eye Laser Headlights
                            drawCircle(Color(0xFF7DD3FC), radius = 5.5f, center = Offset(w * 0.255f, h * 0.575f), style = Stroke(2.2f))
                            drawCircle(Color(0xFF7DD3FC), radius = 5.0f, center = Offset(w * 0.115f, h * 0.545f), style = Stroke(2.0f))

                            // 3D Translucent Engine Bay & Powertrain Cutaway
                            val engineCore = Path().apply {
                                moveTo(w * 0.21f, h * 0.45f)
                                lineTo(w * 0.35f, h * 0.37f)
                                lineTo(w * 0.43f, h * 0.45f)
                                lineTo(w * 0.29f, h * 0.53f)
                                close()
                            }
                            drawPath(
                                path = engineCore,
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF10B981).copy(alpha = 0.38f), Color(0xFF064E3B).copy(alpha = 0.15f)),
                                    center = Offset(w * 0.32f, h * 0.45f),
                                    radius = w * 0.14f
                                )
                            )
                            drawPath(engineCore, Color(0xFF34D399).copy(alpha = 0.85f), style = Stroke(1.8f))
                            // Exhaust / Driveshaft Spine to Rear
                            drawLine(Color(0xFF38BDF8).copy(alpha = 0.55f), Offset(w * 0.36f, h * 0.48f), Offset(w * 0.78f, h * 0.43f), strokeWidth = 3f, cap = StrokeCap.Round)

                            // 3D M-Sport Alloy Wheels + Blue Brake Calipers
                            listOf(Triple(w * 0.37f, h * 0.75f, h * 0.145f), Triple(w * 0.77f, h * 0.53f, h * 0.135f)).forEach { (cx, cy, r) ->
                                drawCircle(Color(0xFF020617), radius = r, center = Offset(cx, cy))
                                drawCircle(Color(0xFF94A3B8), radius = r, center = Offset(cx, cy), style = Stroke(2.6f))
                                drawCircle(Color(0xFF1E293B), radius = r * 0.68f, center = Offset(cx, cy))
                                drawCircle(Color(0xFF0284C7), radius = r * 0.42f, center = Offset(cx - r * 0.15f, cy), style = Stroke(4f))
                                drawCircle(Color(0xFFCBD5E1), radius = r * 0.22f, center = Offset(cx, cy))
                            }

                            // 3D Glowing Sensor Target Halo
                            selectedSensor?.let { sel ->
                                val isoX = 0.22f + sel.mapY * 0.56f
                                val isoY = 0.56f - (sel.mapY * 0.24f) + ((sel.mapX - 0.5f) * 0.22f)
                                val sx = w * isoX.coerceIn(0.14f, 0.86f)
                                val sy = h * isoY.coerceIn(0.18f, 0.84f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(StatusAmber.copy(alpha = 0.55f), Color.Transparent),
                                        center = Offset(sx, sy),
                                        radius = 28f
                                    ),
                                    radius = 28f,
                                    center = Offset(sx, sy)
                                )
                                drawLine(
                                    color = StatusAmber,
                                    start = Offset(sx, sy),
                                    end = Offset(sx, (sy - 26f).coerceAtLeast(16f)),
                                    strokeWidth = 2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
                                )
                            }
                        }

                        // Map sensors onto the isometric X-Ray body coordinates
                        sensors.forEachIndexed { idx, s ->
                            val isSel = selectedSensor?.id == s.id
                            val isoX = (0.22f + s.mapY * 0.56f).coerceIn(0.14f, 0.86f)
                            val isoY = (0.56f - (s.mapY * 0.24f) + ((s.mapX - 0.5f) * 0.22f)).coerceIn(0.18f, 0.84f)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .offset(x = (bw * isoX) - if (isSel) 11.dp else 8.dp, y = (bh * isoY) - if (isSel) 11.dp else 8.dp)
                                    .size(if (isSel) 22.dp else 16.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) StatusAmber else Color(0xFF0EA5E9).copy(alpha = 0.85f))
                                    .border(if (isSel) 2.dp else 1.dp, Color.White, CircleShape)
                                    .clickable {
                                        onSelectSensorId(s.id)
                                        liveTestActive = false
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

                        // Top-left ISTA+ Legend Badge
                        Text(
                            text = "ISTA+ X-RAY • ${profile.chassis.code} ${profile.engineCode}",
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

                    // Selected Sensor Technical Drawing, Pinout, OEM & Live Test
                    selectedSensor?.let { s ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    Text(
                                        text = "OEM: ${s.oemPartNumber}  (Long-press copy)",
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
                                Text("Connector Pinout:", color = theme.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                        filteredSensors.forEach { s ->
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.localizedName(lang), color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(s.oemPartNumber, color = StatusGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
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
