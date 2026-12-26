package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ProfileRepository
import com.example.domain.algorithm.SensitivityEngine
import com.example.domain.hardware.DeviceCatalog
import com.example.domain.hardware.DeviceDetector
import com.example.domain.model.AlgorithmBreakdown
import com.example.domain.model.DeviceProfileInfo
import com.example.domain.model.GameTitle
import com.example.domain.model.PlayStyle
import com.example.domain.model.SavedSensitivityProfile
import com.example.domain.model.SensitivityValues
import com.example.domain.model.TouchPreference
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SensifyTab(val label: String) {
    HOME("Dashboard"),
    GENERATOR("Generator"),
    PROFILES("Profiles"),
    DEVICE("Device")
}

data class SensifyUiState(
    val activeTab: SensifyTab = SensifyTab.HOME,
    val selectedGame: GameTitle = GameTitle.FREE_FIRE_MAX,
    val detectedDevice: DeviceProfileInfo,
    val activeDevice: DeviceProfileInfo,
    val touchPreference: TouchPreference = TouchPreference.BALANCED,
    val playStyle: PlayStyle = PlayStyle.ALL_ROUNDER,
    val recommendedValues: SensitivityValues,
    val currentValues: SensitivityValues,
    val breakdown: AlgorithmBreakdown,
    val isManuallyAdjusted: Boolean = false,
    val editingProfile: SavedSensitivityProfile? = null,
    val savedProfiles: List<SavedSensitivityProfile> = emptyList(),
    val profileFilterGame: GameTitle? = null,
    val showSaveDialog: Boolean = false,
    val generationPulseCount: Int = 0,
    val isCopiedFeedbackVisible: Boolean = false,
    val deviceSearchQuery: String = "",
    val catalogDevices: List<DeviceProfileInfo> = DeviceCatalog.presetDevices
) {
    val filteredProfiles: List<SavedSensitivityProfile>
        get() = if (profileFilterGame == null) {
            savedProfiles
        } else {
            savedProfiles.filter { it.game == profileFilterGame }
        }
}

sealed interface SensifyUiEvent {
    data class CopyText(val text: String, val message: String) : SensifyUiEvent
    data class ShowMessage(val message: String) : SensifyUiEvent
}

class SensifyViewModel(
    private val repository: ProfileRepository,
    private val deviceDetector: DeviceDetector
) : ViewModel() {

    private val _events = MutableSharedFlow<SensifyUiEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    private val initialDevice = deviceDetector.detectCurrentDevice()
    private val initialResult = SensitivityEngine.generate(
        device = initialDevice,
        game = GameTitle.FREE_FIRE_MAX,
        touchPreference = TouchPreference.BALANCED,
        playStyle = PlayStyle.ALL_ROUNDER
    )

    private val _coreState = MutableStateFlow(
        SensifyUiState(
            detectedDevice = initialDevice,
            activeDevice = initialDevice,
            recommendedValues = initialResult.values,
            currentValues = initialResult.values,
            breakdown = initialResult.breakdown
        )
    )

    val uiState: StateFlow<SensifyUiState> = combine(
        _coreState,
        repository.profiles
    ) { core, profiles ->
        core.copy(savedProfiles = profiles)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _coreState.value
    )

    fun selectTab(tab: SensifyTab) {
        _coreState.update { it.copy(activeTab = tab) }
    }

    fun navigateBackToHome() {
        _coreState.update { it.copy(activeTab = SensifyTab.HOME) }
    }

    fun selectGame(game: GameTitle) {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.activeDevice,
                game = game,
                touchPreference = state.touchPreference,
                playStyle = state.playStyle
            )
            state.copy(
                selectedGame = game,
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
    }

    fun selectTouchPreference(preference: TouchPreference) {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.activeDevice,
                game = state.selectedGame,
                touchPreference = preference,
                playStyle = state.playStyle
            )
            state.copy(
                touchPreference = preference,
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
    }

    fun selectPlayStyle(style: PlayStyle) {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.activeDevice,
                game = state.selectedGame,
                touchPreference = state.touchPreference,
                playStyle = style
            )
            state.copy(
                playStyle = style,
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
    }

    fun recalculateSensitivity() {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.activeDevice,
                game = state.selectedGame,
                touchPreference = state.touchPreference,
                playStyle = state.playStyle
            )
            state.copy(
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Sensitivity calibrated for current hardware"))
    }

    fun updateSensitivityValues(transform: (SensitivityValues) -> SensitivityValues) {
        _coreState.update { state ->
            val updated = transform(state.currentValues).clamped()
            state.copy(
                currentValues = updated,
                isManuallyAdjusted = updated != state.recommendedValues
            )
        }
    }

    fun resetToRecommended() {
        _coreState.update { state ->
            state.copy(
                currentValues = state.recommendedValues,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Reset to recommended values"))
    }

    fun rescanDevice() {
        val fresh = deviceDetector.detectCurrentDevice()
        _coreState.update { state ->
            val useFreshAsActive = !state.activeDevice.isManualOverride
            val nextActive = if (useFreshAsActive) fresh else state.activeDevice
            val result = SensitivityEngine.generate(
                device = nextActive,
                game = state.selectedGame,
                touchPreference = state.touchPreference,
                playStyle = state.playStyle
            )
            state.copy(
                detectedDevice = fresh,
                activeDevice = nextActive,
                recommendedValues = result.values,
                currentValues = if (useFreshAsActive) result.values else state.currentValues,
                breakdown = result.breakdown,
                isManuallyAdjusted = if (useFreshAsActive) false else state.isManuallyAdjusted,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Hardware scan refreshed"))
    }

    fun useDetectedDevice() {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.detectedDevice,
                game = state.selectedGame,
                touchPreference = state.touchPreference,
                playStyle = state.playStyle
            )
            state.copy(
                activeDevice = state.detectedDevice,
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Switched to detected device"))
    }

    fun selectManualDevice(device: DeviceProfileInfo) {
        val manualDevice = device.copy(
            isAutoDetected = false,
            isManualOverride = true,
            performanceTierLabel = DeviceDetector.classifyPerformanceTier(device.ramGb, device.refreshRateHz)
        )
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = manualDevice,
                game = state.selectedGame,
                touchPreference = state.touchPreference,
                playStyle = state.playStyle
            )
            state.copy(
                activeDevice = manualDevice,
                recommendedValues = result.values,
                currentValues = result.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = false,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Selected ${manualDevice.fullName}"))
    }

    fun applyCustomManualSpecs(
        brand: String,
        model: String,
        ramGb: Double,
        refreshRateHz: Int,
        screenInches: Double,
        widthPx: Int,
        heightPx: Int
    ) {
        val safeW = widthPx.coerceIn(480, 3200)
        val safeH = heightPx.coerceIn(800, 4000)
        val diagPx = kotlin.math.sqrt((safeW * safeW + safeH * safeH).toDouble())
        val computedDpi = (diagPx / screenInches.coerceIn(4.5, 13.0)).toInt().coerceIn(180, 640)

        val customDevice = DeviceProfileInfo(
            id = "custom_manual",
            brand = brand.trim().ifBlank { "Custom" },
            model = model.trim().ifBlank { "Android Device" },
            ramGb = ramGb.coerceIn(2.0, 24.0),
            widthPx = safeW,
            heightPx = safeH,
            densityDpi = computedDpi,
            refreshRateHz = refreshRateHz.coerceIn(60, 165),
            supportedMaxRefreshRateHz = refreshRateHz.coerceIn(60, 165),
            screenDiagonalInches = screenInches.coerceIn(4.5, 13.0),
            isAutoDetected = false,
            isRamAccessible = true,
            isRefreshRateAccessible = true,
            isManualOverride = true,
            performanceTierLabel = DeviceDetector.classifyPerformanceTier(ramGb, refreshRateHz)
        )
        selectManualDevice(customDevice)
    }

    fun updateDeviceSearchQuery(query: String) {
        _coreState.update { it.copy(deviceSearchQuery = query) }
    }

    fun setProfileFilterGame(game: GameTitle?) {
        _coreState.update { it.copy(profileFilterGame = game) }
    }

    fun openSaveDialog(existingProfile: SavedSensitivityProfile? = null) {
        _coreState.update {
            it.copy(
                showSaveDialog = true,
                editingProfile = existingProfile ?: it.editingProfile
            )
        }
    }

    fun openSaveNewDialog() {
        _coreState.update {
            it.copy(
                showSaveDialog = true,
                editingProfile = null
            )
        }
    }

    fun dismissSaveDialog() {
        _coreState.update { it.copy(showSaveDialog = false) }
    }

    fun saveCurrentProfile(name: String, notes: String, saveAsNew: Boolean) {
        val state = _coreState.value
        val cleanName = name.trim().ifBlank {
            "${state.selectedGame.shortName} · ${state.playStyle.label}"
        }
        val editing = state.editingProfile

        viewModelScope.launch {
            if (editing != null && !saveAsNew) {
                val updated = editing.copy(
                    name = cleanName,
                    game = state.selectedGame,
                    deviceLabel = state.activeDevice.fullName,
                    ramGb = state.activeDevice.ramGb,
                    resolutionLabel = state.activeDevice.resolutionLabel,
                    refreshRateHz = state.activeDevice.refreshRateHz,
                    touchPreference = state.touchPreference,
                    playStyle = state.playStyle,
                    values = state.currentValues,
                    notes = notes.trim()
                )
                repository.updateProfile(updated)
                _coreState.update { it.copy(showSaveDialog = false, editingProfile = updated) }
                _events.tryEmit(SensifyUiEvent.ShowMessage("Updated \"$cleanName\""))
            } else {
                val newProfile = SavedSensitivityProfile(
                    name = cleanName,
                    game = state.selectedGame,
                    deviceLabel = state.activeDevice.fullName,
                    ramGb = state.activeDevice.ramGb,
                    resolutionLabel = state.activeDevice.resolutionLabel,
                    refreshRateHz = state.activeDevice.refreshRateHz,
                    touchPreference = state.touchPreference,
                    playStyle = state.playStyle,
                    values = state.currentValues,
                    notes = notes.trim()
                )
                val id = repository.saveNewProfile(newProfile)
                _coreState.update {
                    it.copy(
                        showSaveDialog = false,
                        editingProfile = newProfile.copy(id = id)
                    )
                }
                _events.tryEmit(SensifyUiEvent.ShowMessage("Saved \"$cleanName\" locally"))
            }
        }
    }

    fun loadProfileForEditing(profile: SavedSensitivityProfile) {
        _coreState.update { state ->
            val result = SensitivityEngine.generate(
                device = state.activeDevice,
                game = profile.game,
                touchPreference = profile.touchPreference,
                playStyle = profile.playStyle
            )
            state.copy(
                activeTab = SensifyTab.GENERATOR,
                selectedGame = profile.game,
                touchPreference = profile.touchPreference,
                playStyle = profile.playStyle,
                recommendedValues = result.values,
                currentValues = profile.values,
                breakdown = result.breakdown,
                isManuallyAdjusted = profile.values != result.values,
                editingProfile = profile,
                generationPulseCount = state.generationPulseCount + 1
            )
        }
        _events.tryEmit(SensifyUiEvent.ShowMessage("Loaded \"${profile.name}\""))
    }

    fun clearEditingProfile() {
        _coreState.update { it.copy(editingProfile = null) }
    }

    fun deleteProfile(profile: SavedSensitivityProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile.id)
            _coreState.update { state ->
                if (state.editingProfile?.id == profile.id) {
                    state.copy(editingProfile = null)
                } else {
                    state
                }
            }
            _events.tryEmit(SensifyUiEvent.ShowMessage("Deleted \"${profile.name}\""))
        }
    }

    fun toggleFavorite(profile: SavedSensitivityProfile) {
        viewModelScope.launch {
            repository.toggleFavorite(profile.id, profile.isFavorite)
        }
    }

    fun copyCurrentSettings() {
        val state = _coreState.value
        val formatted = state.currentValues.toFormattedClipboardText(
            profileName = state.editingProfile?.name.orEmpty(),
            game = state.selectedGame,
            device = state.activeDevice,
            touch = state.touchPreference,
            style = state.playStyle
        )
        _events.tryEmit(SensifyUiEvent.CopyText(formatted, "All 6 settings copied to clipboard"))
    }

    fun copyProfileSettings(profile: SavedSensitivityProfile) {
        val info = DeviceProfileInfo(
            id = "saved_${profile.id}",
            brand = "",
            model = profile.deviceLabel,
            ramGb = profile.ramGb,
            widthPx = 0,
            heightPx = 0,
            densityDpi = 400,
            refreshRateHz = profile.refreshRateHz,
            screenDiagonalInches = 6.5
        )
        val formatted = buildString {
            appendLine("SENSIFY AI — ${profile.game.displayName}")
            appendLine("Profile: ${profile.name}")
            appendLine("Device: ${profile.deviceLabel} (${info.ramLabel}, ${info.refreshRateLabel}, ${profile.resolutionLabel})")
            appendLine("Tuning: ${profile.touchPreference.label} · ${profile.playStyle.label}")
            appendLine("--------------------------")
            appendLine("General: ${profile.values.general}")
            appendLine("Red Dot: ${profile.values.redDot}")
            appendLine("2X Scope: ${profile.values.scope2x}")
            appendLine("4X Scope: ${profile.values.scope4x}")
            appendLine("Sniper Scope: ${profile.values.sniperScope}")
            appendLine("Free Look: ${profile.values.freeLook}")
            if (profile.notes.isNotBlank()) appendLine("Note: ${profile.notes}")
        }.trim()
        _events.tryEmit(SensifyUiEvent.CopyText(formatted, "Copied \"${profile.name}\""))
    }

    class Factory(
        private val repository: ProfileRepository,
        private val deviceDetector: DeviceDetector
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SensifyViewModel(repository, deviceDetector) as T
        }
    }
}
