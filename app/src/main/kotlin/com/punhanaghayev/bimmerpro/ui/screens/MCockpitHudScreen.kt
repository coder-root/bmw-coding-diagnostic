package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.MSportAccentStrip
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.StatusRed

/**
 * Full-Screen M-Cockpit / Track HUD Mode with LED Shift-Light Bar
 * and 1-tap Windshield HUD Mirror Reflection (scaleX = -1f).
 */
@Composable
fun MCockpitHudScreen(
    session: BimmerSessionState,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    var mirrorHud by remember { mutableStateOf(false) }

    val byId = remember(session.liveChannels) { session.liveChannels.associateBy { it.id } }
    val rpm = (byId["rpm"]?.currentValue ?: 0.0).toInt()
    val speed = (byId["speed"]?.currentValue ?: 0.0).toInt()
    val boost = byId["boost"]?.currentValue ?: 0.0
    val coolant = (byId["coolant"]?.currentValue ?: 90.0).toInt()
    val oil = (byId["oil_temp"]?.currentValue ?: 96.0).toInt()
    val batt = byId["batt"]?.currentValue ?: (session.vehicleProfile?.batteryVoltage ?: 12.6)
    val rpmRatio = (rpm / 7000f).coerceIn(0f, 1f)

    val hudLabel = when (strings.language) {
        AppLanguage.EN, AppLanguage.DE -> if (mirrorHud) "HUD Mirror ON" else "HUD Mirror"
        AppLanguage.AZ -> if (mirrorHud) "HUD Güzgü AÇIQ" else "HUD Güzgü"
        AppLanguage.RU -> if (mirrorHud) "Зеркало HUD ВКЛ" else "Зеркало HUD"
        AppLanguage.TR -> if (mirrorHud) "Ön Cam HUD AÇIK" else "Ön Cam HUD Ayna"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.bg)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Control Bar (never mirrored so user can always exit/toggle)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                }
                Text(
                    text = "M-COCKPIT TRACK HUD",
                    color = theme.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 1.5.sp
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (mirrorHud) theme.primary else theme.card)
                    .border(1.dp, theme.primaryBright, RoundedCornerShape(10.dp))
                    .clickable { mirrorHud = !mirrorHud }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                Icon(
                    Icons.Default.Flip,
                    contentDescription = null,
                    tint = if (mirrorHud) Color.White else theme.primaryBright,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    hudLabel,
                    color = if (mirrorHud) Color.White else theme.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Main M-Cluster Cockpit Content (Flips horizontally in HUD Mirror Mode!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer { scaleX = if (mirrorHud) -1f else 1f },
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 16-LED Shift Light Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0 until 16) {
                    val threshold = (i + 1) / 16f
                    val lit = rpmRatio >= threshold
                    val ledColor = when {
                        i < 9 -> StatusGreen
                        i < 13 -> StatusAmber
                        else -> StatusRed
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (lit) ledColor else theme.cardElevated)
                    )
                }
            }

            // Huge Center Speed & RPM Readout
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$speed",
                    color = theme.textPrimary,
                    fontSize = 86.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "KM/H   •   $rpm RPM",
                    color = if (rpm >= 6200) StatusRed else theme.primaryBright,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            MSportAccentStrip()

            // Bottom 4 Live Track Telemetry Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HudMetricTile("BOOST", "%.2f bar".format(boost), theme.primaryBright, Modifier.weight(1f))
                HudMetricTile("COOLANT", "${coolant}°C", if (coolant > 105) StatusRed else StatusGreen, Modifier.weight(1f))
                HudMetricTile("OIL", "${oil}°C", if (oil > 122) StatusRed else StatusAmber, Modifier.weight(1f))
                HudMetricTile("BATT", "%.1f V".format(batt), if (batt < 12.0) StatusRed else StatusGreen, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HudMetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val theme = LocalThemeStyle.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(theme.card)
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = theme.textSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, maxLines = 1)
    }
}
