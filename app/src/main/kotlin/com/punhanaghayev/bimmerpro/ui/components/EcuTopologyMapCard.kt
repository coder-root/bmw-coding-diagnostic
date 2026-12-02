package com.punhanaghayev.bimmerpro.ui.components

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import kotlinx.coroutines.launch
import com.punhanaghayev.bimmerpro.core.bmw.EcuAddress
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

private data class TopologyNodeSpec(
    val label: String,
    val address: Int,
    val xFraction: Float,
    val yFraction: Float,
    val descEn: String,
    val descTr: String,
    val descAz: String,
    val descRu: String
) {
    fun localizedDesc(language: AppLanguage): String = when (language) {
        AppLanguage.EN, AppLanguage.DE -> descEn
        AppLanguage.TR -> descTr
        AppLanguage.AZ -> descAz
        AppLanguage.RU -> descRu
    }
}

/**
 * Interactive 2D top-down BMW chassis ECU topology map showing physical module locations
 * color-coded by live diagnostic health (Green = OK, Amber = Warning/Shadow, Red = Critical).
 */
private enum class TopologyViewMode { MAP_2D, MAP_3D, LIST }

@Composable
fun EcuTopologyMapCard(
    ecus: List<EcuModule>,
    dtcs: List<DtcFault>,
    chassisCode: String,
    profile: VehicleProfile? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var selectedAddress by remember { mutableStateOf<Int?>(null) }
    var viewMode by remember { mutableStateOf(TopologyViewMode.MAP_2D) }
    var yawDeg by remember { mutableStateOf(-26f) }

    val mapModeLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "2D Map"
        AppLanguage.AZ -> "2D Xəritə"
        AppLanguage.RU -> "2D Карта"
        AppLanguage.TR -> "2D Harita"
    }
    val map3dModeLabel = when (strings.language) {
        AppLanguage.EN -> "3D Map"
        AppLanguage.DE -> "3D Karte"
        AppLanguage.AZ -> "3D Xəritə"
        AppLanguage.RU -> "3D Карта"
        AppLanguage.TR -> "3D Harita"
    }
    val listModeLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "List & Info"
        AppLanguage.AZ -> "Siyahı & Təsvir"
        AppLanguage.RU -> "Список и описание"
        AppLanguage.TR -> "Liste & Açıklama"
    }

    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "2D/3D Chassis ECU Topology Map"
        AppLanguage.AZ -> "2D/3D Şassi ECU Topologiya Xəritəsi"
        AppLanguage.RU -> "2D/3D Карта топологии ЭБУ шасси"
        AppLanguage.TR -> "2D/3D Şasi ECU Topoloji Haritası"
    }
    val subtitle = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "$chassisCode • Tap any module node for details"
        AppLanguage.AZ -> "$chassisCode • Detallar üçün modula toxunun"
        AppLanguage.RU -> "$chassisCode • Нажмите на модуль для деталей"
        AppLanguage.TR -> "$chassisCode • Detay için modül üzerine dokunun"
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

    val nodes = remember {
        listOf(
            // Front engine bay
            TopologyNodeSpec("DME", EcuAddress.DME_DDE, 0.50f, 0.14f, "Engine Management (DME / DDE)", "Motor Kontrol Ünitesi (DME / DDE)", "Mühərrik İdarəetmə Bloku (DME / DDE)", "Блок управления двигателем (DME / DDE)"),
            TopologyNodeSpec("DSC", EcuAddress.DSC, 0.22f, 0.20f, "Dynamic Stability & ABS Braking", "Dinamik Denge ve ABS Fren Sistemi", "Dinamik Sabitlik və ABS Əyləc Sistemi", "Система курсовой устойчивости и ABS"),
            TopologyNodeSpec("EPS", 0x30, 0.78f, 0.20f, "Electric Power Steering", "Elektrikli Direksiyon Sistemi", "Elektrikli Sükan Gücləndiricisi", "Электроусилитель руля (EPS)"),
            // Dash / Firewall
            TopologyNodeSpec("KOMBI", EcuAddress.KOMBI, 0.25f, 0.37f, "Instrument Cluster & Odometer", "Gösterge Paneli ve Kilometre", "Cihaz Paneli və Odometr", "Комбинация приборов и пробег"),
            TopologyNodeSpec("KAFAS", 0x5D, 0.50f, 0.34f, "Camera-Based Driver Assistance", "Ön Cam Kamera ve Sürüş Asistanı", "Ön Şüşə Kamera və Sürüş Asistenti", "Камера ассистентов вождения (KAFAS)"),
            TopologyNodeSpec("FEM", EcuAddress.FEM_CAS, 0.76f, 0.37f, "Front Electronic / Key Access (FEM/CAS)", "Ön Elektronik / Anahtar Modülü (FEM/CAS)", "Ön Elektron / Açar Modulu (FEM/CAS)", "Передний электронный модуль / Ключ (FEM/CAS)"),
            // Center / Cabin
            TopologyNodeSpec("ZGW", EcuAddress.ZGW_BDC, 0.24f, 0.54f, "Central Gateway / Body Domain (ZGW/BDC)", "Merkezi Ağ Geçidi / Gövde Modülü (ZGW/BDC)", "Mərkəzi Şəbəkə Keçidi / Kuzov (ZGW/BDC)", "Центральный шлюз / Кузовной блок (ZGW/BDC)"),
            TopologyNodeSpec("EGS", EcuAddress.EGS, 0.50f, 0.52f, "ZF 8HP Automatic Transmission", "ZF 8HP Otomatik Şanzıman Kontrolü", "ZF 8HP Avtomatik Sürətlər Qutusu", "Блок управления АКПП (ZF 8HP)"),
            TopologyNodeSpec("HU", EcuAddress.HU_MEDIA, 0.76f, 0.54f, "Head Unit / iDrive Infotainment", "Multimedya ve iDrive Ana Ünitesi", "Multimedia və iDrive Baş Qurğusu", "Головное устройство / iDrive"),
            // Mid-rear / Trunk
            TopologyNodeSpec("IHKA", EcuAddress.IHKA, 0.26f, 0.70f, "Automatic Climate Control", "Otomatik Klima ve Isıtma Kontrolü", "Avtomatik İqlim və İsitmə Sistemi", "Блок климат-контроля (IHKA)"),
            TopologyNodeSpec("EKP", 0x17, 0.50f, 0.72f, "Electronic Fuel Pump Control", "Elektronik Yakıt Pompası Modülü", "Elektron Yanacaq Nasosu Modulu", "Блок управления топливным насосом"),
            TopologyNodeSpec("REM", 0x72, 0.74f, 0.70f, "Rear Electronic Module (Lighting/PDC)", "Arka Elektronik Modülü (Stop/Aydınlatma)", "Arxa Elektron Modulu (İşıq/Stop)", "Задний электронный модуль (REM)"),
            TopologyNodeSpec("PDC", 0x64, 0.50f, 0.87f, "Park Distance Control & Cameras", "Park Mesafe Kontrolü ve Sensörler", "Park Məsafə Nəzarəti və Sensorlar", "Парктроник и датчики парковки (PDC)")
        )
    }

    val ecuByAddr = remember(ecus) { ecus.associateBy { it.address } }
    val dtcsByAddr = remember(dtcs) { dtcs.groupBy { it.ecuAddress } }

    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer(theme.card)
        ),
        border = com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder(theme.outline),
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, color = theme.primaryBright, fontSize = 11.sp)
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
                // View Mode Toggle: 2D Map | 3D BMW | List & Info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardElevated)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        TopologyViewMode.MAP_2D to mapModeLabel,
                        TopologyViewMode.MAP_3D to map3dModeLabel,
                        TopologyViewMode.LIST to listModeLabel
                    ).forEach { (mode, modeLabel) ->
                        val active = viewMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) theme.primary else Color.Transparent)
                                .clickable { viewMode = mode }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = modeLabel,
                                color = if (active) Color.White else theme.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(StatusGreen, when (strings.language) {
                        AppLanguage.EN, AppLanguage.DE -> "OK"
                        AppLanguage.AZ -> "Normal"
                        AppLanguage.RU -> "ОК"
                        AppLanguage.TR -> "Sağlıklı"
                    })
                    LegendDot(StatusAmber, when (strings.language) {
                        AppLanguage.EN, AppLanguage.DE -> "Warning"
                        AppLanguage.AZ -> "Xəbərdarlıq"
                        AppLanguage.RU -> "Внимание"
                        AppLanguage.TR -> "Uyarı"
                    })
                    LegendDot(StatusRed, when (strings.language) {
                        AppLanguage.EN, AppLanguage.DE -> "Fault"
                        AppLanguage.AZ -> "Xəta"
                        AppLanguage.RU -> "Ошибка"
                        AppLanguage.TR -> "Arıza"
                    })
                    LegendDot(Color(0xFF64748B), when (strings.language) {
                        AppLanguage.EN, AppLanguage.DE -> "Offline"
                        AppLanguage.AZ -> "Passiv"
                        AppLanguage.RU -> "Нет ответа"
                        AppLanguage.TR -> "Yanıtsız"
                    })
                }

                when (viewMode) {
                    TopologyViewMode.LIST -> {
                    // Compact List View with Module Descriptions, Health Status & Individual DTC Codes
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        nodes.forEach { node ->
                            val ecu = ecuByAddr[node.address]
                            val nodeDtcs = dtcsByAddr[node.address].orEmpty()
                            val nodeColor = when {
                                nodeDtcs.any { it.severity == DtcSeverity.CRITICAL } -> StatusRed
                                nodeDtcs.isNotEmpty() || (ecu?.activeDtcCount ?: 0) > 0 -> StatusAmber
                                ecu != null -> StatusGreen
                                else -> Color(0xFF64748B)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(theme.cardElevated)
                                    .border(1.dp, nodeColor.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(nodeColor)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = "${ecu?.shortName ?: node.label} (0x%02X)".format(node.address),
                                                color = theme.textPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                text = node.localizedDesc(strings.language),
                                                color = theme.textSecondary,
                                                fontSize = 11.sp
                                            )
                                            if (ecu != null && ecu.softwareVersion.isNotBlank()) {
                                                Text(
                                                    text = "SW: ${ecu.softwareVersion}",
                                                    color = theme.primaryBright.copy(alpha = 0.85f),
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(nodeColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                nodeDtcs.isNotEmpty() -> "${nodeDtcs.size} DTC"
                                                ecu != null -> "OK"
                                                else -> "-"
                                            },
                                            color = nodeColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (nodeDtcs.isNotEmpty()) {
                                    val listCtx = androidx.compose.ui.platform.LocalContext.current
                                    val listScope = androidx.compose.runtime.rememberCoroutineScope()
                                    val showAiButtons = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.isAiEnabled(listCtx)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(theme.surface)
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        nodeDtcs.forEach { d ->
                                            val dColor = when (d.severity) {
                                                DtcSeverity.CRITICAL -> StatusRed
                                                DtcSeverity.WARNING -> StatusAmber
                                                DtcSeverity.INFO -> theme.primaryBright
                                                DtcSeverity.SHADOW -> theme.textSecondary
                                            }
                                            var aiBusy by remember(d.id) { mutableStateOf(false) }
                                            var aiText by remember(d.id) { mutableStateOf<String?>(null) }
                                            var aiErr by remember(d.id) { mutableStateOf<String?>(null) }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Text(
                                                        text = d.code,
                                                        color = dColor,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                    Text(
                                                        text = com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(
                                                            d.localizedTitle(strings),
                                                            strings.language
                                                        ),
                                                        color = theme.textPrimary,
                                                        fontSize = 10.sp,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            val q = android.net.Uri.encode("BMW $chassisCode ${profile?.engineCode.orEmpty()} ${d.code} ${d.title}")
                                                            val intent = android.content.Intent(
                                                                android.content.Intent.ACTION_VIEW,
                                                                android.net.Uri.parse("https://www.google.com/search?q=$q")
                                                            )
                                                            runCatching { listCtx.startActivity(intent) }
                                                        },
                                                        modifier = Modifier.weight(1f).height(26.dp),
                                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                                    ) {
                                                        Text("Google", fontSize = 10.sp, maxLines = 1)
                                                    }
                                                    if (showAiButtons && profile != null) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                aiBusy = true
                                                                aiErr = null
                                                                listScope.launch {
                                                                    val res = com.punhanaghayev.bimmerpro.core.ai.GeminiDiagnosticAssistant.analyzeDtc(
                                                                        context = listCtx,
                                                                        profile = profile,
                                                                        dtc = d,
                                                                        language = strings.language
                                                                    )
                                                                    aiBusy = false
                                                                    res.fold(
                                                                        onSuccess = { aiText = it },
                                                                        onFailure = { aiErr = it.message ?: "AI error" }
                                                                    )
                                                                }
                                                            },
                                                            enabled = !aiBusy,
                                                            modifier = Modifier.weight(1f).height(26.dp),
                                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                                        ) {
                                                            Text(if (aiBusy) "..." else "AI (Gemini)", fontSize = 10.sp, maxLines = 1)
                                                        }
                                                    }
                                                }
                                                aiErr?.let { err ->
                                                    Text(err, color = StatusAmber, fontSize = 10.sp)
                                                }
                                                aiText?.let { ans ->
                                                    Text(
                                                        text = ans,
                                                        color = theme.textPrimary,
                                                        fontSize = 10.sp,
                                                        lineHeight = 14.sp,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(theme.cardElevated)
                                                            .padding(6.dp)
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
                    TopologyViewMode.MAP_3D -> {
                        // Interactive 3D Isometric BMW Chassis & ECU Placement View
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.cardElevated)
                                    .border(1.dp, theme.outline, RoundedCornerShape(12.dp))
                            ) {
                                val boxW = maxWidth
                                val boxH = maxHeight
                                val rad = Math.toRadians(yawDeg.toDouble())
                                val cosY = kotlin.math.cos(rad).toFloat()
                                val sinY = kotlin.math.sin(rad).toFloat()

                                fun project3D(nx: Float, ny: Float, nz: Float, w: Float, h: Float): Offset {
                                    // Centered normalized coordinates: x in [-0.5..0.5], y (length) in [-0.5..0.5], z (height) in [0..1]
                                    val cx = nx - 0.5f
                                    val cy = ny - 0.5f
                                    val rx = cx * cosY - cy * sinY
                                    val ry = cx * sinY + cy * cosY
                                    val px = w * (0.5f + rx * 0.72f)
                                    val py = h * (0.56f + ry * 0.54f - nz * 0.24f)
                                    return Offset(px, py)
                                }

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    // Subtle 3D floor grid
                                    for (g in 0..4) {
                                        val t = g / 4f
                                        drawLine(
                                            Color(0xFF1E293B).copy(alpha = 0.45f),
                                            project3D(0.05f, t, 0f, w, h),
                                            project3D(0.95f, t, 0f, w, h),
                                            strokeWidth = 1f
                                        )
                                        drawLine(
                                            Color(0xFF1E293B).copy(alpha = 0.45f),
                                            project3D(t, 0.05f, 0f, w, h),
                                            project3D(t, 0.95f, 0f, w, h),
                                            strokeWidth = 1f
                                        )
                                    }

                                    // Soft ground ambient shadow & radial glow
                                    val shadowPath = Path().apply {
                                        val s0 = project3D(0.18f, 0.04f, 0f, w, h)
                                        val s1 = project3D(0.82f, 0.04f, 0f, w, h)
                                        val s2 = project3D(0.84f, 0.96f, 0f, w, h)
                                        val s3 = project3D(0.16f, 0.96f, 0f, w, h)
                                        moveTo(s0.x, s0.y); lineTo(s1.x, s1.y); lineTo(s2.x, s2.y); lineTo(s3.x, s3.y); close()
                                    }
                                    drawPath(
                                        shadowPath,
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF0EA5E9).copy(alpha = 0.22f), Color(0xFF020617).copy(alpha = 0.92f)),
                                            center = project3D(0.50f, 0.50f, 0f, w, h),
                                            radius = w * 0.45f
                                        )
                                    )

                                    // Curved 3D BMW Fastback/Sedan Lower Body Shell (gradient shaded)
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
                                            colors = listOf(Color(0xFF1E3A5F).copy(alpha = 0.82f), Color(0xFF0F172A).copy(alpha = 0.92f))
                                        )
                                    )
                                    drawPath(bodyPath, Color(0xFF38BDF8).copy(alpha = 0.72f), style = Stroke(width = 2.2f))

                                    // Sculpted Hood Powerdome Creases
                                    drawLine(
                                        Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                        project3D(0.37f, 0.07f, 0.26f, w, h),
                                        project3D(0.34f, 0.32f, 0.42f, w, h),
                                        strokeWidth = 1.6f
                                    )
                                    drawLine(
                                        Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                        project3D(0.63f, 0.07f, 0.26f, w, h),
                                        project3D(0.66f, 0.32f, 0.42f, w, h),
                                        strokeWidth = 1.6f
                                    )

                                    // Aerodynamic Tinted Greenhouse / Cabin Roofline
                                    val glassPts = listOf(
                                        project3D(0.30f, 0.30f, 0.42f, w, h),
                                        project3D(0.70f, 0.30f, 0.42f, w, h),
                                        project3D(0.67f, 0.78f, 0.44f, w, h),
                                        project3D(0.33f, 0.78f, 0.44f, w, h)
                                    )
                                    val roofPts = listOf(
                                        project3D(0.34f, 0.38f, 0.72f, w, h),
                                        project3D(0.66f, 0.38f, 0.72f, w, h),
                                        project3D(0.64f, 0.68f, 0.72f, w, h),
                                        project3D(0.36f, 0.68f, 0.72f, w, h)
                                    )
                                    val cabinPath = Path().apply {
                                        moveTo(glassPts[0].x, glassPts[0].y)
                                        glassPts.drop(1).forEach { lineTo(it.x, it.y) }
                                        close()
                                    }
                                    drawPath(cabinPath, Color(0xFF0284C7).copy(alpha = 0.22f))
                                    val roofPath = Path().apply {
                                        moveTo(roofPts[0].x, roofPts[0].y)
                                        roofPts.drop(1).forEach { lineTo(it.x, it.y) }
                                        close()
                                    }
                                    drawPath(
                                        roofPath,
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.30f), Color(0xFF1E293B).copy(alpha = 0.65f))
                                        )
                                    )
                                    drawPath(roofPath, Color(0xFF7DD3FC).copy(alpha = 0.85f), style = Stroke(width = 2f))
                                    for (i in 0..3) {
                                        drawLine(Color(0xFF7DD3FC).copy(alpha = 0.68f), glassPts[i], roofPts[i], strokeWidth = 1.8f)
                                    }

                                    // 4 Alloy Wheels with Brake Calipers in 3D
                                    listOf(
                                        0.20f to 0.22f, 0.80f to 0.22f,
                                        0.20f to 0.78f, 0.80f to 0.78f
                                    ).forEach { (wx, wy) ->
                                        val wc = project3D(wx, wy, 0.08f, w, h)
                                        drawCircle(Color(0xFF1E293B), radius = 12f, center = wc)
                                        drawCircle(Color(0xFF94A3B8), radius = 11f, center = wc, style = Stroke(width = 2.5f))
                                        drawCircle(Color(0xFF38BDF8), radius = 5f, center = wc)
                                    }

                                    // Iconic BMW Double-Kidney Grille + Angel-Eye DRLs
                                    val kL0 = project3D(0.41f, 0.04f, 0.22f, w, h)
                                    val kL1 = project3D(0.48f, 0.04f, 0.22f, w, h)
                                    val kR0 = project3D(0.52f, 0.04f, 0.22f, w, h)
                                    val kR1 = project3D(0.59f, 0.04f, 0.22f, w, h)
                                    drawLine(Color(0xFF38BDF8), kL0, kL1, strokeWidth = 4f)
                                    drawLine(Color(0xFF38BDF8), kR0, kR1, strokeWidth = 4f)
                                    drawLine(Color(0xFFE0F2FE), project3D(0.28f, 0.06f, 0.25f, w, h), project3D(0.37f, 0.05f, 0.25f, w, h), strokeWidth = 3f)
                                    drawLine(Color(0xFFE0F2FE), project3D(0.63f, 0.05f, 0.25f, w, h), project3D(0.72f, 0.06f, 0.25f, w, h), strokeWidth = 3f)

                                    // L-Shaped Red LED Taillights
                                    drawLine(Color(0xFFEF4444), project3D(0.28f, 0.94f, 0.28f, w, h), project3D(0.40f, 0.95f, 0.28f, w, h), strokeWidth = 3.5f)
                                    drawLine(Color(0xFFEF4444), project3D(0.60f, 0.95f, 0.28f, w, h), project3D(0.72f, 0.94f, 0.28f, w, h), strokeWidth = 3.5f)

                                    // Central CAN/FlexRay backbone in 3D
                                    val gw3d = project3D(0.24f, 0.54f, 0.30f, w, h)
                                    nodes.forEach { node ->
                                        val nz = when {
                                            node.yFraction < 0.25f -> 0.30f
                                            node.yFraction < 0.60f -> 0.42f
                                            else -> 0.32f
                                        }
                                        val np = project3D(node.xFraction, node.yFraction, nz, w, h)
                                        val ecu = ecuByAddr[node.address]
                                        val nodeDtcs = dtcsByAddr[node.address].orEmpty()
                                        val lineColor = when {
                                            nodeDtcs.any { it.severity == DtcSeverity.CRITICAL } -> StatusRed
                                            nodeDtcs.isNotEmpty() -> StatusAmber
                                            ecu != null -> Color(0xFF1E3A8A).copy(alpha = 0.75f)
                                            else -> Color(0xFF1E293B).copy(alpha = 0.5f)
                                        }
                                        drawLine(lineColor, gw3d, np, strokeWidth = 1.6f)
                                    }
                                }

                                // 3D Projected Interactive ECU Badges
                                nodes.forEach { node ->
                                    val ecu = ecuByAddr[node.address]
                                    val nodeDtcs = dtcsByAddr[node.address].orEmpty()
                                    val nodeColor = when {
                                        nodeDtcs.any { it.severity == DtcSeverity.CRITICAL } -> StatusRed
                                        nodeDtcs.isNotEmpty() || (ecu?.activeDtcCount ?: 0) > 0 -> StatusAmber
                                        ecu != null -> StatusGreen
                                        else -> Color(0xFF475569)
                                    }
                                    val isSelected = selectedAddress == node.address
                                    val nz = when {
                                        node.yFraction < 0.25f -> 0.30f
                                        node.yFraction < 0.60f -> 0.42f
                                        else -> 0.32f
                                    }
                                    val cx = node.xFraction - 0.5f
                                    val cy = node.yFraction - 0.5f
                                    val rx = cx * cosY - cy * sinY
                                    val ry = cx * sinY + cy * cosY
                                    val pxFrac = (0.5f + rx * 0.72f).coerceIn(0.08f, 0.92f)
                                    val pyFrac = (0.56f + ry * 0.54f - nz * 0.24f).coerceIn(0.08f, 0.90f)

                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = (boxW * pxFrac) - 24.dp,
                                                y = (boxH * pyFrac) - 11.dp
                                            )
                                            .width(48.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(nodeColor.copy(alpha = if (ecu != null) 0.90f else 0.42f))
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) Color.White else nodeColor,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable { selectedAddress = if (isSelected) null else node.address }
                                            .padding(vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ecu?.shortName?.take(6) ?: node.label,
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // 3D Rotation Slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("3D Yaw: ${yawDeg.toInt()}°", color = theme.textSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                androidx.compose.material3.Slider(
                                    value = yawDeg,
                                    onValueChange = { yawDeg = it },
                                    valueRange = -45f..45f,
                                    modifier = Modifier.weight(1f).height(24.dp)
                                )
                            }
                        }
                    }
                    TopologyViewMode.MAP_2D -> {
                // 2D Car Chassis Canvas + Interactive ECU Nodes
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.cardElevated)
                        .border(1.dp, theme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    val boxW = maxWidth
                    val boxH = maxHeight

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val bodyW = w * 0.62f
                        val bodyH = h * 0.88f
                        val bodyLeft = (w - bodyW) / 2f
                        val bodyTop = (h - bodyH) / 2f

                        // Wheels (4 corners)
                        val wheelW = w * 0.055f
                        val wheelH = h * 0.14f
                        val wheelColor = Color(0xFF1E293B)
                        drawRoundRect(wheelColor, Offset(bodyLeft - wheelW * 0.7f, bodyTop + bodyH * 0.12f), Size(wheelW, wheelH), CornerRadius(6f, 6f))
                        drawRoundRect(wheelColor, Offset(bodyLeft + bodyW - wheelW * 0.3f, bodyTop + bodyH * 0.12f), Size(wheelW, wheelH), CornerRadius(6f, 6f))
                        drawRoundRect(wheelColor, Offset(bodyLeft - wheelW * 0.7f, bodyTop + bodyH * 0.72f), Size(wheelW, wheelH), CornerRadius(6f, 6f))
                        drawRoundRect(wheelColor, Offset(bodyLeft + bodyW - wheelW * 0.3f, bodyTop + bodyH * 0.72f), Size(wheelW, wheelH), CornerRadius(6f, 6f))

                        // Main BMW Chassis Outline
                        drawRoundRect(
                            color = Color(0xFF132033),
                            topLeft = Offset(bodyLeft, bodyTop),
                            size = Size(bodyW, bodyH),
                            cornerRadius = CornerRadius(42f, 42f)
                        )
                        drawRoundRect(
                            color = Color(0xFF38BDF8).copy(alpha = 0.45f),
                            topLeft = Offset(bodyLeft, bodyTop),
                            size = Size(bodyW, bodyH),
                            cornerRadius = CornerRadius(42f, 42f),
                            style = Stroke(width = 2.2f)
                        )

                        // Windshield & Rear Glass Blueprint Lines
                        drawRoundRect(
                            color = Color(0xFF38BDF8).copy(alpha = 0.16f),
                            topLeft = Offset(bodyLeft + bodyW * 0.10f, bodyTop + bodyH * 0.27f),
                            size = Size(bodyW * 0.80f, bodyH * 0.13f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            color = Color(0xFF38BDF8).copy(alpha = 0.14f),
                            topLeft = Offset(bodyLeft + bodyW * 0.12f, bodyTop + bodyH * 0.67f),
                            size = Size(bodyW * 0.76f, bodyH * 0.11f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )

                        // CAN Backbone Bus Line (Center)
                        drawLine(
                            color = Color(0xFF0066B1).copy(alpha = 0.45f),
                            start = Offset(w * 0.50f, bodyTop + bodyH * 0.12f),
                            end = Offset(w * 0.50f, bodyTop + bodyH * 0.88f),
                            strokeWidth = 2f
                        )
                    }

                    nodes.forEach { node ->
                        val ecu = ecuByAddr[node.address]
                        val nodeDtcs = dtcsByAddr[node.address].orEmpty()
                        val nodeColor = when {
                            nodeDtcs.any { it.severity == DtcSeverity.CRITICAL } -> StatusRed
                            nodeDtcs.isNotEmpty() || (ecu?.activeDtcCount ?: 0) > 0 -> StatusAmber
                            ecu != null -> StatusGreen
                            else -> Color(0xFF64748B)
                        }
                        val isSelected = selectedAddress == node.address
                        val chipW = 58.dp
                        val chipH = 26.dp

                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (boxW * node.xFraction) - (chipW / 2),
                                    y = (boxH * node.yFraction) - (chipH / 2)
                                )
                                .size(width = chipW, height = chipH)
                                .clip(RoundedCornerShape(7.dp))
                                .background(nodeColor.copy(alpha = if (isSelected) 0.35f else 0.18f))
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = nodeColor,
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .clickable { selectedAddress = node.address },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ecu?.shortName?.take(6) ?: node.label,
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }
                }
                }
                } // end when(viewMode)

                // Selected ECU Detail Strip (shared by 2D Map & 3D View)
                val selAddr = selectedAddress
                if (selAddr != null && viewMode != TopologyViewMode.LIST) {
                    val ecu = ecuByAddr[selAddr]
                    val nodeDtcs = dtcsByAddr[selAddr].orEmpty()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${ecu?.shortName ?: "ECU"} (0x%02X) — ${ecu?.fullName ?: "Not scanned"}".format(selAddr),
                                    color = theme.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "SW: ${ecu?.softwareVersion?.ifBlank { "-" } ?: "-"} • DTC: ${nodeDtcs.size}",
                                    color = theme.textSecondary,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            val stColor = when {
                                nodeDtcs.any { it.severity == DtcSeverity.CRITICAL } -> StatusRed
                                nodeDtcs.isNotEmpty() -> StatusAmber
                                ecu != null -> StatusGreen
                                else -> theme.textSecondary
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(stColor.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (nodeDtcs.isEmpty()) "OK" else "${nodeDtcs.size} DTC",
                                    color = stColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (nodeDtcs.isNotEmpty()) {
                            nodeDtcs.forEach { d ->
                                Text(
                                    text = "${d.code} • ${com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(d.localizedTitle(strings), strings.language)}",
                                    color = StatusAmber,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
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

@Composable
private fun LegendDot(color: Color, label: String) {
    val theme = LocalThemeStyle.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, color = theme.textSecondary, fontSize = 10.sp)
    }
}
