package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.DeviceProfileInfo
import com.example.ui.SensifyUiState
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SensifyCard
import com.example.ui.theme.ActiveBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonContainer
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceScreen(
    state: SensifyUiState,
    onRescanDevice: () -> Unit,
    onUseDetectedDevice: () -> Unit,
    onSelectManualDevice: (DeviceProfileInfo) -> Unit,
    onApplyCustomSpecs: (
        brand: String,
        model: String,
        ramGb: Double,
        refreshRateHz: Int,
        screenInches: Double,
        widthPx: Int,
        heightPx: Int
    ) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomForm by remember { mutableStateOf(false) }
    var customBrand by remember { mutableStateOf(state.activeDevice.brand) }
    var customModel by remember { mutableStateOf(state.activeDevice.model) }
    var customRam by remember { mutableStateOf((state.activeDevice.ramGb ?: 6.0).toInt()) }
    var customHz by remember { mutableStateOf(state.activeDevice.refreshRateHz ?: 90) }
    var customInches by remember { mutableStateOf(state.activeDevice.screenSizeLabel.removeSuffix("\"")) }
    var customWidth by remember { mutableStateOf(state.activeDevice.widthPx.toString()) }
    var customHeight by remember { mutableStateOf(state.activeDevice.heightPx.toString()) }

    val filteredCatalog = remember(state.deviceSearchQuery, state.catalogDevices) {
        val q = state.deviceSearchQuery.trim()
        if (q.isEmpty()) state.catalogDevices
        else state.catalogDevices.filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.brand.contains(q, ignoreCase = true) ||
                it.ramLabel.contains(q, ignoreCase = true)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("device_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HARDWARE TELEMETRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                        Text(
                            text = "Device Detection",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = onRescanDevice,
                        border = BorderStroke(1.dp, ActiveBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rescan_device_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Re-scan", color = NeonGreenBright, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Detected Device Hardware Card
            item {
                val detected = state.detectedDevice
                val isUsingDetected = !state.activeDevice.isManualOverride
                SensifyCard(
                    highlighted = isUsingDetected,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = detected.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${detected.androidVersion.ifBlank { "Android" }} · ${detected.performanceTierLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (isUsingDetected) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NeonContainer,
                                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonGreenBright,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = HairlineBorder)

                        SpecRow("Brand / Model", detected.fullName, status = "Detected")
                        SpecRow(
                            "Total RAM",
                            detected.ramLabel,
                            status = if (detected.isRamAccessible) "Detected" else "Restricted"
                        )
                        SpecRow("Screen Resolution", detected.resolutionLabel, status = "Detected")
                        SpecRow("Pixel Density", "${detected.densityDpi} DPI", status = "Detected")
                        SpecRow("Estimated Diagonal", "${detected.screenSizeLabel} (${detected.sizeClass.label})", status = "Calculated")
                        SpecRow(
                            "Refresh Rate",
                            detected.refreshRateLabel,
                            status = if (detected.isRefreshRateAccessible) "Detected" else "Fallback"
                        )

                        if (!isUsingDetected) {
                            Spacer(modifier = Modifier.height(4.dp))
                            PrimaryActionButton(
                                text = stringResource(R.string.action_use_detected),
                                icon = Icons.Rounded.CheckCircle,
                                onClick = onUseDetectedDevice,
                                testTag = "use_detected_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Permissions & Native Android Access Explanation Card
            item {
                SensifyCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = NeonMint,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.permissions_note_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(R.string.permissions_note_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Toggle Custom Manual Spec Entry
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MANUAL DEVICE OVERRIDE",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    OutlinedButton(
                        onClick = { showCustomForm = !showCustomForm },
                        border = BorderStroke(1.dp, if (showCustomForm) NeonGreen else HairlineBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showCustomForm) "Hide Custom" else "Custom Specs",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            if (showCustomForm) {
                item {
                    SensifyCard(
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Enter Manual Hardware Specs",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = customBrand,
                                    onValueChange = { customBrand = it },
                                    label = { Text("Brand") },
                                    singleLine = true,
                                    colors = sensifyTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = customModel,
                                    onValueChange = { customModel = it },
                                    label = { Text("Model") },
                                    singleLine = true,
                                    colors = sensifyTextFieldColors(),
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                            Text("RAM (GB)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3, 4, 6, 8, 12, 16).forEach { ramOpt ->
                                    val selected = customRam == ramOpt
                                    FilterChip(
                                        selected = selected,
                                        onClick = { customRam = ramOpt },
                                        label = { Text("${ramOpt}GB") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonContainer,
                                            selectedLabelColor = NeonGreenBright,
                                            containerColor = SurfaceElevated,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                            Text("Refresh Rate (Hz)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(60, 90, 120, 144, 165).forEach { hzOpt ->
                                    val selected = customHz == hzOpt
                                    FilterChip(
                                        selected = selected,
                                        onClick = { customHz = hzOpt },
                                        label = { Text("${hzOpt}Hz") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonContainer,
                                            selectedLabelColor = NeonGreenBright,
                                            containerColor = SurfaceElevated,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = customInches,
                                    onValueChange = { customInches = it },
                                    label = { Text("Screen \"") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = sensifyTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = customWidth,
                                    onValueChange = { customWidth = it },
                                    label = { Text("W (px)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = sensifyTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = customHeight,
                                    onValueChange = { customHeight = it },
                                    label = { Text("H (px)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = sensifyTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            PrimaryActionButton(
                                text = "Apply Custom Device & Recalculate",
                                icon = Icons.Rounded.CheckCircle,
                                onClick = {
                                    onApplyCustomSpecs(
                                        customBrand,
                                        customModel,
                                        customRam.toDouble(),
                                        customHz,
                                        customInches.toDoubleOrNull() ?: 6.5,
                                        customWidth.toIntOrNull() ?: 1080,
                                        customHeight.toIntOrNull() ?: 2400
                                    )
                                    showCustomForm = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Search Catalog
            item {
                OutlinedTextField(
                    value = state.deviceSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search catalog (Samsung, POCO, OnePlus, iQOO...)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    },
                    singleLine = true,
                    colors = sensifyTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device_search_input")
                )
            }

            items(items = filteredCatalog, key = { it.id }) { preset ->
                val isSelected = state.activeDevice.isManualOverride && state.activeDevice.id == preset.id
                SensifyCard(
                    highlighted = isSelected,
                    onClick = { onSelectManualDevice(preset) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_device_${preset.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${preset.ramLabel} · ${preset.refreshRateLabel} · ${preset.resolutionLabel} · ${preset.screenSizeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active device preset",
                                tint = NeonGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = "Use",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonGreen
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SpecRow(
    label: String,
    value: String,
    status: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                style = MaterialTheme.typography.bodySmall
            )
            val ok = status == "Detected" || status == "Calculated"
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (ok) NeonContainer else SurfaceElevated
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ok) NeonGreenBright else NeonAmber,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun sensifyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = HairlineBorder,
    focusedLabelColor = NeonGreenBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = NeonGreen,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SurfaceElevated,
    unfocusedContainerColor = SurfaceElevated
)
