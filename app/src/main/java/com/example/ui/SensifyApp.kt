package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.GeneratorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SaveProfileDialog
import com.example.ui.theme.NeonContainer
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceLowest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack

private data class NavDestination(
    val tab: SensifyTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val Destinations = listOf(
    NavDestination(SensifyTab.HOME, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(SensifyTab.GENERATOR, Icons.Rounded.Tune, Icons.Outlined.Tune),
    NavDestination(SensifyTab.PROFILES, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    NavDestination(SensifyTab.DEVICE, Icons.Rounded.Smartphone, Icons.Outlined.Smartphone)
)

@Composable
fun SensifyApp(
    viewModel: SensifyViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Handle Android Back button cleanly across non-Home tabs
    BackHandler(enabled = state.activeTab != SensifyTab.HOME) {
        viewModel.navigateBackToHome()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SensifyUiEvent.CopyText -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("SENSIFY AI Settings", event.text))
                    snackbarHostState.showSnackbar(event.message)
                }
                is SensifyUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to SurfaceLowest,
                    0.35f to VoidBlack,
                    1f to VoidBlack
                )
            )
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceCard,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceLowest,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        Destinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonGreenBright,
                                    selectedTextColor = NeonGreenBright,
                                    indicatorColor = NeonContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceLowest,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .background(SurfaceLowest)
                    ) {
                        Spacer(modifier = Modifier.weight(0.15f))
                        Destinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonGreenBright,
                                    selectedTextColor = NeonGreenBright,
                                    indicatorColor = NeonContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = state.activeTab,
                        animationSpec = tween(durationMillis = 200),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            SensifyTab.HOME -> HomeScreen(
                                state = state,
                                onSelectGame = viewModel::selectGame,
                                onOpenGenerator = { viewModel.selectTab(SensifyTab.GENERATOR) },
                                onOpenDevice = { viewModel.selectTab(SensifyTab.DEVICE) },
                                onOpenProfiles = { viewModel.selectTab(SensifyTab.PROFILES) },
                                onCopyAll = viewModel::copyCurrentSettings,
                                onLoadProfile = viewModel::loadProfileForEditing
                            )
                            SensifyTab.GENERATOR -> GeneratorScreen(
                                state = state,
                                onSelectGame = viewModel::selectGame,
                                onSelectTouch = viewModel::selectTouchPreference,
                                onSelectPlayStyle = viewModel::selectPlayStyle,
                                onRecalculate = viewModel::recalculateSensitivity,
                                onUpdateValues = viewModel::updateSensitivityValues,
                                onReset = viewModel::resetToRecommended,
                                onSaveClick = { viewModel.openSaveDialog() },
                                onSaveAsNewClick = viewModel::openSaveNewDialog,
                                onClearEditing = viewModel::clearEditingProfile,
                                onCopyAll = viewModel::copyCurrentSettings
                            )
                            SensifyTab.PROFILES -> ProfilesScreen(
                                state = state,
                                onSetFilter = viewModel::setProfileFilterGame,
                                onSaveNewCurrent = viewModel::openSaveNewDialog,
                                onLoadProfile = viewModel::loadProfileForEditing,
                                onCopyProfile = viewModel::copyProfileSettings,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onDeleteProfile = viewModel::deleteProfile
                            )
                            SensifyTab.DEVICE -> DeviceScreen(
                                state = state,
                                onRescanDevice = viewModel::rescanDevice,
                                onUseDetectedDevice = viewModel::useDetectedDevice,
                                onSelectManualDevice = viewModel::selectManualDevice,
                                onApplyCustomSpecs = viewModel::applyCustomManualSpecs,
                                onSearchQueryChange = viewModel::updateDeviceSearchQuery
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showSaveDialog) {
        SaveProfileDialog(
            state = state,
            onDismiss = viewModel::dismissSaveDialog,
            onConfirmSave = viewModel::saveCurrentProfile
        )
    }
}
