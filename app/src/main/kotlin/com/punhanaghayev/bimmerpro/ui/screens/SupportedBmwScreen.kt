package com.punhanaghayev.bimmerpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punhanaghayev.bimmerpro.core.bmw.BmwModelSupportCatalog
import com.punhanaghayev.bimmerpro.core.bmw.ModelSupportLevel
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer
import com.punhanaghayev.bimmerpro.core.i18n.LocalAppStrings
import com.punhanaghayev.bimmerpro.ui.theme.LocalThemeStyle
import com.punhanaghayev.bimmerpro.ui.theme.StatusAmber
import com.punhanaghayev.bimmerpro.ui.theme.StatusGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupportedBmwScreen(
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val theme = LocalThemeStyle.current
    var selectedBrand by remember { mutableStateOf("Tümü") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    val availableCategories = remember(selectedBrand) { BmwModelSupportCatalog.categoriesForBrand(selectedBrand) }
    val filteredModels = remember(selectedBrand, selectedCategory) {
        BmwModelSupportCatalog.filterByBrandAndCategory(selectedBrand, selectedCategory)
    }
    val groupedByBrand = remember(filteredModels) { filteredModels.groupBy { it.brand } }

    val screenTitle = when (strings.language) {
        AppLanguage.EN -> "Supported Vehicles & Models"
        AppLanguage.DE -> "Unterstützte Fahrzeuge & Modelle"
        AppLanguage.AZ -> "Dəstəklənən Avtomobil Modelləri"
        AppLanguage.RU -> "Поддерживаемые марки и модели"
        AppLanguage.TR -> "Desteklenen Markalar & Modeller"
    }
    val brandFilterLabel = when (strings.language) {
        AppLanguage.EN -> "Brand"
        AppLanguage.DE -> "Marke"
        AppLanguage.AZ -> "Marka"
        AppLanguage.RU -> "Марка"
        AppLanguage.TR -> "Marka"
    }
    val seriesLabel = when (strings.language) {
        AppLanguage.EN -> "Select Series / Model"
        AppLanguage.DE -> "Baureihe / Modell wählen"
        AppLanguage.AZ -> "Seriya / Model Seçin"
        AppLanguage.RU -> "Выберите серию / модель"
        AppLanguage.TR -> "Seri / Model Seçin"
    }
    val modelsCountLabel = when (strings.language) {
        AppLanguage.EN -> "${filteredModels.size} Supported Models & Chassis"
        AppLanguage.DE -> "${filteredModels.size} Unterstützte Modelle & Baureihen"
        AppLanguage.AZ -> "${filteredModels.size} Dəstəklənən Model və Kuzov"
        AppLanguage.RU -> "${filteredModels.size} поддерживаемых моделей и кузовов"
        AppLanguage.TR -> "${filteredModels.size} Desteklenen Model & Kasa"
    }
    val diagPrefix = when (strings.language) {
        AppLanguage.EN -> "• Diagnostics:"
        AppLanguage.DE -> "• Diagnose:"
        AppLanguage.AZ -> "• Diaqnostika:"
        AppLanguage.RU -> "• Диагностика:"
        AppLanguage.TR -> "• Teşhis:"
    }
    val codingPrefix = when (strings.language) {
        AppLanguage.EN -> "• Coding:"
        AppLanguage.DE -> "• Codierung:"
        AppLanguage.AZ -> "• Kodlaşdırma:"
        AppLanguage.RU -> "• Кодирование:"
        AppLanguage.TR -> "• Kodlama:"
    }
    val adapterPrefix = when (strings.language) {
        AppLanguage.EN -> "• Required Adapter:"
        AppLanguage.DE -> "• Benötigter Adapter:"
        AppLanguage.AZ -> "• Tələb olunan Adapter:"
        AppLanguage.RU -> "• Необходимый адаптер:"
        AppLanguage.TR -> "• Gerekli Adaptör:"
    }
    val limitPrefix = when (strings.language) {
        AppLanguage.EN -> "⚠️ Limitation:"
        AppLanguage.DE -> "⚠️ Einschränkung:"
        AppLanguage.AZ -> "⚠️ Məhdudiyyət:"
        AppLanguage.RU -> "⚠️ Ограничение:"
        AppLanguage.TR -> "⚠️ Kısıtlama Nedeni:"
    }
    val solutionPrefix = when (strings.language) {
        AppLanguage.EN -> "💡 Solution:"
        AppLanguage.DE -> "💡 Lösung:"
        AppLanguage.AZ -> "💡 Həll yolu:"
        AppLanguage.RU -> "💡 Решение:"
        AppLanguage.TR -> "💡 Çözüm:"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
                }
                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = theme.primaryBright, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(screenTitle, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = theme.card),
                border = BorderStroke(1.dp, theme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(brandFilterLabel, color = theme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BmwModelSupportCatalog.allBrands.forEach { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = {
                                    selectedBrand = brand
                                    selectedCategory = "Tümü"
                                },
                                label = {
                                    Text(
                                        text = if (brand == "Tümü") GlobalTextLocalizer.localize("Tümü", strings.language) else brand,
                                        fontSize = 11.sp
                                    )
                                }
                            )
                        }
                    }

                    com.punhanaghayev.bimmerpro.ui.components.BmwCompactDropdown(
                        label = seriesLabel,
                        selectedLabel = if (selectedCategory == "Tümü") {
                            GlobalTextLocalizer.localize("Tümü", strings.language)
                        } else {
                            val prefixed = if (selectedBrand != "Tümü" && !selectedCategory.startsWith(selectedBrand, ignoreCase = true)) {
                                "$selectedBrand - $selectedCategory"
                            } else if (selectedBrand == "Tümü" && !selectedCategory.startsWith("MINI") && !selectedCategory.startsWith("Toyota") && !selectedCategory.startsWith("BMW")) {
                                "BMW - $selectedCategory"
                            } else selectedCategory
                            GlobalTextLocalizer.localize(prefixed, strings.language)
                        },
                        items = availableCategories,
                        itemLabel = { cat ->
                            if (cat == "Tümü") GlobalTextLocalizer.localize("Tümü", strings.language)
                            else {
                                val prefixed = if (!cat.startsWith("MINI") && !cat.startsWith("Toyota") && !cat.startsWith("BMW")) {
                                    "BMW - $cat"
                                } else cat
                                GlobalTextLocalizer.localize(prefixed, strings.language)
                            }
                        },
                        onSelect = { selectedCategory = it }
                    )

                    Text(modelsCountLabel, color = theme.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        groupedByBrand.forEach { (brandName, brandModels) ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = brandName.uppercase(),
                        color = theme.primaryBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${brandModels.size}",
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(brandModels) { model ->
                val badgeColor = when (model.supportLevel) {
                    ModelSupportLevel.FULL -> StatusGreen
                    ModelSupportLevel.PARTIAL_SECURE_CODING -> StatusAmber
                    ModelSupportLevel.K_LINE_HARDWARE -> theme.primaryBright
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = theme.card),
                    border = BorderStroke(1.dp, theme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.primary.copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = model.chassisCodes,
                                    color = theme.primaryBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = GlobalTextLocalizer.localize(model.supportLevel.label, strings.language),
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = "${GlobalTextLocalizer.localize(model.displayCategoryWithBrand, strings.language)} (${model.yearRange})",
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        listOf(
                            diagPrefix to GlobalTextLocalizer.localize(model.diagnosticSummary, strings.language),
                            codingPrefix to GlobalTextLocalizer.localize(model.codingSummary, strings.language)
                        ).forEach { (pfx, body) ->
                            val hasBullet = pfx.startsWith("•")
                            val cleanPfx = pfx.removePrefix("•").trimStart()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (hasBullet) {
                                    Text("•", color = theme.textSecondary, fontSize = 11.sp)
                                }
                                Text(
                                    text = "$cleanPfx $body",
                                    color = theme.textSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val hasBullet = adapterPrefix.startsWith("•")
                            val cleanPfx = adapterPrefix.removePrefix("•").trimStart()
                            if (hasBullet) {
                                Text("•", color = theme.primaryBright, fontSize = 11.sp)
                            }
                            Text(
                                text = "$cleanPfx ${GlobalTextLocalizer.localize(model.requiredAdapter, strings.language)}",
                                color = theme.primaryBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (model.limitationNote != null) {
                            val cleanLimitPfx = limitPrefix.removePrefix("⚠️").trimStart()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("⚠️", fontSize = 11.sp)
                                Text(
                                    text = "$cleanLimitPfx ${GlobalTextLocalizer.localize(model.limitationNote, strings.language)}",
                                    color = StatusAmber,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (model.howToSupportSolution != null) {
                            val cleanSolPfx = solutionPrefix.removePrefix("💡").trimStart()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("💡", fontSize = 11.sp)
                                Text(
                                    text = "$cleanSolPfx ${GlobalTextLocalizer.localize(model.howToSupportSolution, strings.language)}",
                                    color = StatusGreen,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
