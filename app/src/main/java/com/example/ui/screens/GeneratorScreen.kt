package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.GameTitle
import com.example.domain.model.PlayStyle
import com.example.domain.model.SensitivityValues
import com.example.domain.model.TouchPreference
import com.example.ui.SensifyUiState
import com.example.ui.components.CopyAllButton
import com.example.ui.components.GameSelectorRow
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SensifyCard
import com.example.ui.components.SensitivitySliderCard
import com.example.ui.theme.ActiveBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonContainer
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    state: SensifyUiState,
    onSelectGame: (GameTitle) -> Unit,
    onSelectTouch: (TouchPreference) -> Unit,
    onSelectPlayStyle: (PlayStyle) -> Unit,
    onRecalculate: () -> Unit,
    onUpdateValues: ((SensitivityValues) -> SensitivityValues) -> Unit,
    onReset: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveAsNewClick: () -> Unit,
    onClearEditing: () -> Unit,
    onCopyAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBreakdown by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("generator_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SENSITIVITY ENGINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                        Text(
                            text = "Generate & Fine-Tune",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = onRecalculate,
                        border = BorderStroke(1.dp, ActiveBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("recalculate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recalc",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonGreenBright
                        )
                    }
                }
            }

            // Editing active profile banner
            if (state.editingProfile != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = NeonContainer,
                        border = BorderStroke(1.dp, ActiveBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EDITING SAVED PROFILE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreenBright
                                )
                                Text(
                                    text = state.editingProfile.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            IconButton(onClick = onClearEditing) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Exit editing mode",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Game Toggle
            item {
                GameSelectorRow(
                    selectedGame = state.selectedGame,
                    onSelectGame = onSelectGame
                )
            }

            // Touch Preference + Play Style Card
            item {
                SensifyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "TOUCH RESPONSE",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TouchPreference.entries.forEach { pref ->
                                val selected = state.touchPreference == pref
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTouch(pref) },
                                    label = {
                                        Text(
                                            text = pref.label,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    modifier = Modifier.testTag("touch_${pref.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonContainer,
                                        selectedLabelColor = NeonGreenBright,
                                        containerColor = SurfaceElevated,
                                        labelColor = TextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = HairlineBorder,
                                        selectedBorderColor = NeonGreen
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = HairlineBorder)

                        Text(
                            text = "PLAY STYLE",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlayStyle.entries.forEach { style ->
                                val selected = state.playStyle == style
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPlayStyle(style) },
                                    label = {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    modifier = Modifier.testTag("style_${style.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonContainer,
                                        selectedLabelColor = NeonGreenBright,
                                        containerColor = SurfaceElevated,
                                        labelColor = TextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = HairlineBorder,
                                        selectedBorderColor = NeonGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons Row (Save, Reset, Copy All)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = if (state.editingProfile != null) "Update" else "Save",
                        icon = Icons.Rounded.BookmarkAdd,
                        onClick = onSaveClick,
                        testTag = "generator_save_button",
                        modifier = Modifier.weight(1f)
                    )
                    CopyAllButton(
                        onClick = onCopyAll,
                        testTag = "generator_copy_button",
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onReset,
                        enabled = state.isManuallyAdjusted,
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (state.isManuallyAdjusted) NeonAmber.copy(alpha = 0.65f) else HairlineBorder
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("generator_reset_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.action_reset),
                                tint = if (state.isManuallyAdjusted) NeonAmber else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (state.editingProfile != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onSaveAsNewClick,
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Save as New Copy",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                    }
                }
            }

            // 6 Interactive Sliders
            item {
                val cur = state.currentValues
                val rec = state.recommendedValues
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_general),
                        subtitle = "Camera pan & close-range turn speed",
                        icon = Icons.Rounded.Speed,
                        value = cur.general,
                        recommendedValue = rec.general,
                        accentColor = NeonGreen,
                        testTagPrefix = "sens_general",
                        onValueChange = { v -> onUpdateValues { it.copy(general = v) } }
                    )
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_red_dot),
                        subtitle = "ADS aim & non-magnified sights",
                        icon = Icons.Rounded.GpsFixed,
                        value = cur.redDot,
                        recommendedValue = rec.redDot,
                        accentColor = NeonGreenBright,
                        testTagPrefix = "sens_red_dot",
                        onValueChange = { v -> onUpdateValues { it.copy(redDot = v) } }
                    )
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_scope_2x),
                        subtitle = "Short-to-mid range magnification",
                        icon = Icons.Rounded.CenterFocusStrong,
                        value = cur.scope2x,
                        recommendedValue = rec.scope2x,
                        accentColor = NeonMint,
                        testTagPrefix = "sens_2x",
                        onValueChange = { v -> onUpdateValues { it.copy(scope2x = v) } }
                    )
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_scope_4x),
                        subtitle = "Long-range AR & DMR tracking",
                        icon = Icons.Rounded.FilterCenterFocus,
                        value = cur.scope4x,
                        recommendedValue = rec.scope4x,
                        accentColor = NeonMint,
                        testTagPrefix = "sens_4x",
                        onValueChange = { v -> onUpdateValues { it.copy(scope4x = v) } }
                    )
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_sniper),
                        subtitle = "Bolt-action flicks & steady hold",
                        icon = Icons.Rounded.MyLocation,
                        value = cur.sniperScope,
                        recommendedValue = rec.sniperScope,
                        accentColor = NeonLime,
                        testTagPrefix = "sens_sniper",
                        onValueChange = { v -> onUpdateValues { it.copy(sniperScope = v) } }
                    )
                    SensitivitySliderCard(
                        label = stringResource(R.string.sens_free_look),
                        subtitle = "360° situational camera sweep",
                        icon = Icons.Rounded.Visibility,
                        value = cur.freeLook,
                        recommendedValue = rec.freeLook,
                        accentColor = Color(0xFF7AE582),
                        testTagPrefix = "sens_free_look",
                        onValueChange = { v -> onUpdateValues { it.copy(freeLook = v) } }
                    )
                }
            }

            // Expandable Algorithm Breakdown
            item {
                SensifyCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showBreakdown = !showBreakdown }
                                .padding(16.dp)
                                .testTag("toggle_breakdown_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Algorithm Breakdown",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Base ${state.breakdown.baseGeneral} · ${state.breakdown.factors.size} real hardware factors",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showBreakdown) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (showBreakdown) "Collapse breakdown" else "Expand breakdown",
                                tint = TextSecondary
                            )
                        }

                        AnimatedVisibility(visible = showBreakdown) {
                            Column(
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(color = HairlineBorder)
                                Text(
                                    text = state.breakdown.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonGreenBright
                                )
                                state.breakdown.factors.forEach { factor ->
                                    val deltaStr = when {
                                        factor.deltaPercent > 0 -> "+${factor.deltaPercent}%"
                                        factor.deltaPercent < 0 -> "${factor.deltaPercent}%"
                                        else -> "0%"
                                    }
                                    val deltaColor = when {
                                        factor.deltaPercent > 0 -> NeonGreen
                                        factor.deltaPercent < 0 -> NeonMint
                                        else -> TextMuted
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = factor.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = factor.detail,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        Text(
                                            text = deltaStr,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = deltaColor,
                                            modifier = Modifier.padding(start = 12.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = HairlineBorder)
                                Text(
                                    text = "Calibration tip: ${state.breakdown.calibrationTip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "DPI note: ${state.breakdown.dpiGuidance}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
