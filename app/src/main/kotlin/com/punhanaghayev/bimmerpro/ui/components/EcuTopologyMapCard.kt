package com.punhanaghayev.bimmerpro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity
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
@Composable
fun EcuTopologyMapCard(
    ecus: List<EcuModule>,
    dtcs: List<DtcFault>,
    chassisCode: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemeStyle.current
    val strings = LocalAppStrings.current
    val defaultExpanded = com.punhanaghayev.bimmerpro.ui.theme.LocalDefaultPanelsExpanded.current
    var expanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var selectedAddress by remember { mutableStateOf<Int?>(null) }
    var isListView by remember { mutableStateOf(false) }

    val mapModeLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "2D Map"
        AppLanguage.AZ -> "2D Xəritə"
        AppLanguage.RU -> "2D Карта"
        AppLanguage.TR -> "2D Harita"
    }
    val listModeLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "List & Info"
        AppLanguage.AZ -> "Siyahı & Təsvir"
        AppLanguage.RU -> "Список и описание"
        AppLanguage.TR -> "Liste & Açıklama"
    }

    val title = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> "2D Chassis ECU Topology Map"
        AppLanguage.AZ -> "2D Şassi ECU Topologiya Xəritəsi"
        AppLanguage.RU -> "2D Карта топологии ЭБУ шасси"
        AppLanguage.TR -> "2D Şasi ECU Topoloji Haritası"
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

    BmwSectionSurface(modifier = modifier) {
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
                // View Mode Toggle: 2D Map | List & Info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardElevated)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(false to mapModeLabel, true to listModeLabel).forEach { (listMode, modeLabel) ->
                        val active = isListView == listMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) theme.primary else Color.Transparent)
                                .clickable { isListView = listMode }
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

                if (isListView) {
                    // Compact List View with Module Descriptions & Health Status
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(theme.cardElevated)
                                    .border(1.dp, nodeColor.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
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
                        }
                    }
                } else {
                // 2D Car Chassis Canvas + Interactive ECU Nodes
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A101B))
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

                // Selected ECU Detail Strip
                val selAddr = selectedAddress
                if (selAddr != null) {
                    val ecu = ecuByAddr[selAddr]
                    val nodeDtcs = dtcsByAddr[selAddr].orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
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
