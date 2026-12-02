package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.ExhaustFlapMode
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.ui.components.BmwOutlinedButton
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveBorder
import com.punhanaghayev.bimmerpro.ui.theme.adaptiveCardContainer

@Composable
fun SoundExhaustScreen(
    session: BimmerSessionState,
    onSetExhaustFlapMode: (ExhaustFlapMode) -> Unit,
    onSetAsdEnabled: (Boolean, Int) -> Unit,
    onApplyEqPreset: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    val sound = session.soundTuning
    var selectedEq by remember { mutableIntStateOf(0) }

    val title = when (strings.language) {
        AppLanguage.TR -> "Ses, Egzoz & DSP (ASD / Flap)"
        AppLanguage.AZ -> "Səs, Qazburaxma & DSP (ASD)"
        AppLanguage.DE -> "Sound, Abgasklappe & DSP (ASD)"
        AppLanguage.RU -> "Звук, заслонка выхлопа и DSP (ASD)"
        AppLanguage.EN -> "Sound, Exhaust & DSP (ASD)"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = theme.primaryBright)
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    Text("ASD 0x3F • DME Exhaust Valve", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("HU / AMP EQ", color = theme.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 1. Exhaust Flap Control
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (strings.language) {
                            AppLanguage.TR -> "Egzoz Valfi Kontrolü (DME 0x12)"
                            AppLanguage.AZ -> "Qazburaxma Klapanı (DME 0x12)"
                            AppLanguage.DE -> "Abgasklappensteuerung (DME 0x12)"
                            AppLanguage.RU -> "Управление заслонкой выхлопа (DME 0x12)"
                            AppLanguage.EN -> "Exhaust Flap / Valve Control (DME 0x12)"
                        },
                        color = theme.primaryBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ExhaustFlapMode.OEM_AUTO to strings.exhaustAutoLabel,
                            ExhaustFlapMode.FORCE_OPEN to strings.exhaustOpenLabel,
                            ExhaustFlapMode.FORCE_CLOSED to strings.exhaustClosedLabel
                        ).forEach { (mode, label) ->
                            val sel = sound.exhaustFlapMode == mode
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.2f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { onSetExhaustFlapMode(mode) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(label, color = if (sel) theme.primaryBright else theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Active Sound Design (ASD)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = BorderStroke(1.dp, theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = theme.primaryBright)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Active Sound Design", color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("(ASD 0x3F)", color = theme.primaryBright, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                Text(
                                    text = if (sound.asdEnabled) "Active (${sound.asdVolumePercent}%)" else "Disabled",
                                    color = if (sound.asdEnabled) StatusGreen else theme.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Switch(
                            checked = sound.asdEnabled,
                            onCheckedChange = { onSetAsdEnabled(it, sound.asdVolumePercent) }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(50 to "Comfort 50%", 85 to "Sport 85%", 100 to "M-Perf 100%").forEach { (vol, label) ->
                            val sel = sound.asdEnabled && sound.asdVolumePercent == vol
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.2f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { onSetAsdEnabled(true, vol) }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(label, color = if (sel) theme.primaryBright else theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Harman Kardon / B&W DSP Equalizer Presets
        item {
            val presets = listOf("Logic7 Surround", "B&W Studio", "Concert Hall", "Deep Bass")
            Card(
                colors = CardDefaults.cardColors(containerColor = adaptiveCardContainer(theme.card)),
                border = adaptiveBorder(theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = theme.primaryBright)
                        Column {
                            Text(
                                text = "Harman Kardon",
                                color = theme.primaryBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = when (strings.language) {
                                    AppLanguage.TR -> "B&W DSP EQ Profilleri"
                                    AppLanguage.AZ -> "B&W DSP EQ Profilləri"
                                    AppLanguage.DE -> "B&W DSP EQ-Profile"
                                    AppLanguage.RU -> "Профили B&W DSP EQ"
                                    AppLanguage.EN -> "B&W DSP EQ Presets"
                                },
                                color = theme.primaryBright,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.forEachIndexed { idx, name ->
                            val sel = selectedEq == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) theme.primary.copy(alpha = 0.2f) else theme.cardElevated)
                                    .border(1.dp, if (sel) theme.primaryBright else theme.outline, RoundedCornerShape(8.dp))
                                    .clickable { selectedEq = idx }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    color = if (sel) theme.primaryBright else theme.textPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                    BmwOutlinedButton(
                        text = when (strings.language) {
                            AppLanguage.TR -> "DSP EQ Profilini Uygula (${presets[selectedEq]})"
                            AppLanguage.AZ -> "DSP EQ Profilini Tətbiq Et (${presets[selectedEq]})"
                            AppLanguage.DE -> "DSP EQ-Profil anwenden (${presets[selectedEq]})"
                            AppLanguage.RU -> "Применить профиль DSP (${presets[selectedEq]})"
                            AppLanguage.EN -> "Apply DSP EQ Preset (${presets[selectedEq]})"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onApplyEqPreset(presets[selectedEq]) }
                    )
                }
            }
        }
    }
}
