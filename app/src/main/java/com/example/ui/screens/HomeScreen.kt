package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.GameTitle
import com.example.domain.model.SavedSensitivityProfile
import com.example.ui.SensifyUiState
import com.example.ui.components.CopyAllButton
import com.example.ui.components.GameSelectorRow
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ReticleScoreGauge
import com.example.ui.components.SensifyCard
import com.example.ui.components.SensitivityMetricTile
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.ActiveBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NeonContainer
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: SensifyUiState,
    onSelectGame: (GameTitle) -> Unit,
    onOpenGenerator: () -> Unit,
    onOpenDevice: () -> Unit,
    onOpenProfiles: () -> Unit,
    onCopyAll: () -> Unit,
    onLoadProfile: (SavedSensitivityProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_reticle_1798270375525)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, ActiveBorder)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_hero_reticle_1798270375525,
                            contentDescription = "SENSIFY AI precision reticle artwork",
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to VoidBlack.copy(alpha = 0.94f),
                                        0.58f to VoidBlack.copy(alpha = 0.72f),
                                        1f to VoidBlack.copy(alpha = 0.16f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = NeonContainer.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(NeonGreen, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ENGINE ACTIVE · OFFLINE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonGreenBright
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = TextPrimary)) { append("SENSIFY ") }
                                        withStyle(SpanStyle(color = NeonGreen)) { append("AI") }
                                    },
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 36.sp,
                                    lineHeight = 38.sp,
                                    letterSpacing = (-0.8).sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Deterministic sensitivity tuning for ${state.selectedGame.displayName} calibrated to your real display & memory specs.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth(0.76f)
                                )
                            }
                        }
                    }
                }
            }

            // Game Selection Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELECT GAME",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "SCALE 0–200",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                    }
                    GameSelectorRow(
                        selectedGame = state.selectedGame,
                        onSelectGame = onSelectGame
                    )
                }
            }

            // Detected Device Snapshot Card
            item {
                SensifyCard(
                    onClick = onOpenDevice,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_device_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(NeonContainer, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Smartphone,
                                        contentDescription = null,
                                        tint = NeonGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.activeDevice.isManualOverride) {
                                            "MANUAL DEVICE PRESET"
                                        } else {
                                            "AUTO-DETECTED HARDWARE"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonGreenBright
                                    )
                                    Text(
                                        text = state.activeDevice.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "View device settings",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryChip(
                                label = "RAM",
                                value = state.activeDevice.ramLabel,
                                highlighted = state.activeDevice.isRamAccessible,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryChip(
                                label = "Refresh",
                                value = state.activeDevice.refreshRateLabel,
                                highlighted = (state.activeDevice.refreshRateHz ?: 60) >= 90,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryChip(
                                label = "Display",
                                value = state.activeDevice.resolutionLabel,
                                modifier = Modifier.weight(1.35f)
                            )
                        }
                    }
                }
            }

            // Current Recommended Setup Card
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    SensifyCard(
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.editingProfile?.name ?: "${state.touchPreference.label} · ${state.playStyle.label}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${state.selectedGame.displayName} · ${if (state.isManuallyAdjusted) "Custom tuned" else "Recommended baseline"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                ReticleScoreGauge(
                                    multiplierPercent = (state.breakdown.combinedMultiplier * 100).roundToInt()
                                )
                            }

                            val v = state.currentValues
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SensitivityMetricTile("General", v.general, NeonGreen, modifier = Modifier.weight(1f))
                                    SensitivityMetricTile("Red Dot", v.redDot, NeonGreenBright, modifier = Modifier.weight(1f))
                                    SensitivityMetricTile("2X Scope", v.scope2x, NeonMint, modifier = Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SensitivityMetricTile("4X Scope", v.scope4x, NeonMint, modifier = Modifier.weight(1f))
                                    SensitivityMetricTile("Sniper", v.sniperScope, NeonLime, modifier = Modifier.weight(1f))
                                    SensitivityMetricTile("Free Look", v.freeLook, Color(0xFF7AE582), modifier = Modifier.weight(1f))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PrimaryActionButton(
                                    text = stringResource(R.string.action_open_generator),
                                    icon = Icons.Rounded.Tune,
                                    onClick = onOpenGenerator,
                                    testTag = "home_open_generator_button",
                                    modifier = Modifier.weight(1f)
                                )
                                CopyAllButton(
                                    onClick = onCopyAll,
                                    testTag = "home_copy_all_button"
                                )
                            }
                        }
                    }
                }
            }

            // Recent Saved Profiles
            if (state.savedProfiles.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SAVED PROFILES (${state.savedProfiles.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            TextButton(onClick = onOpenProfiles) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonGreen
                                )
                            }
                        }
                        state.savedProfiles.take(2).forEach { profile ->
                            SensifyCard(
                                onClick = { onLoadProfile(profile) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = null,
                                            tint = NeonGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = profile.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${profile.game.shortName} · Gen ${profile.values.general} · Red ${profile.values.redDot} · 2X ${profile.values.scope2x}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Load profile",
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Honest Calibration Disclaimer
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = NeonMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Fire button tip: ${state.breakdown.recommendedFireButtonPct}% size · Transparent tuning",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = stringResource(R.string.calibration_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
