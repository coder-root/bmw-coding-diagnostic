package com.punhanaghayev.bimmerpro.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(titleMain, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp)
                        Text(titleSub, color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
                    }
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
                    // 2D Vehicle & Engine Bay Sensor Location Map
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF080E1A))
                            .border(1.dp, theme.outline, RoundedCornerShape(12.dp))
                    ) {
                        val bw = maxWidth
                        val bh = maxHeight
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Car body outline
                            drawRoundRect(
                                color = Color(0xFF1E293B).copy(alpha = 0.45f),
                                topLeft = Offset(w * 0.14f, h * 0.06f),
                                size = Size(w * 0.72f, h * 0.88f),
                                cornerRadius = CornerRadius(24f, 24f)
                            )
                            drawRoundRect(
                                color = Color(0xFF38BDF8).copy(alpha = 0.55f),
                                topLeft = Offset(w * 0.14f, h * 0.06f),
                                size = Size(w * 0.72f, h * 0.88f),
                                cornerRadius = CornerRadius(24f, 24f),
                                style = Stroke(width = 2f)
                            )
                            // Engine block silhouette (top)
                            drawRoundRect(
                                color = Color(0xFF0EA5E9).copy(alpha = 0.18f),
                                topLeft = Offset(w * 0.34f, h * 0.10f),
                                size = Size(w * 0.32f, h * 0.22f),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                        sensors.forEach { s ->
                            val isSel = selectedSensor?.id == s.id
                            Box(
                                modifier = Modifier
                                    .offset(x = (bw * s.mapX) - if (isSel) 9.dp else 6.dp, y = (bh * s.mapY) - if (isSel) 9.dp else 6.dp)
                                    .size(if (isSel) 18.dp else 12.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) StatusAmber else theme.primaryBright.copy(alpha = 0.75f))
                                    .border(if (isSel) 2.dp else 1.dp, Color.White, CircleShape)
                                    .clickable {
                                        onSelectSensorId(s.id)
                                        liveTestActive = false
                                    }
                            )
                        }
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
                                    Text("OEM: ${s.oemPartNumber}", color = StatusGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(s.localizedLocation(lang), color = theme.textSecondary, fontSize = 11.sp)
                            Text("Pinout: ${s.pinout}", color = theme.primaryBright, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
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
                                    .clickable {
                                        onSelectSensorId(s.id)
                                        liveTestActive = false
                                    }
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
