package com.example.domain.model

enum class GameTitle(
    val displayName: String,
    val shortName: String,
    val subtitle: String,
    val sensitivityScaleMax: Int = 200
) {
    FREE_FIRE(
        displayName = "Free Fire",
        shortName = "FF",
        subtitle = "Standard build · 0–200 scale"
    ),
    FREE_FIRE_MAX(
        displayName = "Free Fire MAX",
        shortName = "FF MAX",
        subtitle = "HD visuals · 0–200 scale"
    )
}

enum class TouchPreference(
    val label: String,
    val description: String,
    val multiplierOffset: Double
) {
    CONTROL(
        label = "Control",
        description = "Smoother micro-aim, less overshoot",
        multiplierOffset = -0.09
    ),
    BALANCED(
        label = "Balanced",
        description = "Even flick speed and tracking stability",
        multiplierOffset = 0.0
    ),
    FAST(
        label = "Fast",
        description = "Quick turns and responsive vertical lift",
        multiplierOffset = 0.075
    ),
    ULTRA_DRAG(
        label = "Ultra Drag",
        description = "High-speed flicks for aggressive sweeps",
        multiplierOffset = 0.145
    )
}

enum class PlayStyle(
    val label: String,
    val description: String
) {
    PRECISION(
        label = "Precision",
        description = "Mid-to-long range control"
    ),
    ALL_ROUNDER(
        label = "All-Rounder",
        description = "Versatile BR & Clash Squad"
    ),
    RUSH(
        label = "Rusher",
        description = "Close-range fast SMG sweeps"
    ),
    SNIPER(
        label = "Sniper",
        description = "Steady AWM / marksman flicks"
    )
}

enum class ScreenSizeClass(val label: String) {
    COMPACT("Compact"),
    STANDARD("Standard"),
    LARGE("Large"),
    TABLET("Tablet")
}

data class DeviceProfileInfo(
    val id: String,
    val brand: String,
    val model: String,
    val ramGb: Double?,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRateHz: Int?,
    val supportedMaxRefreshRateHz: Int? = refreshRateHz,
    val screenDiagonalInches: Double,
    val androidVersion: String = "",
    val isAutoDetected: Boolean = false,
    val isRamAccessible: Boolean = ramGb != null,
    val isRefreshRateAccessible: Boolean = refreshRateHz != null,
    val isManualOverride: Boolean = false,
    val performanceTierLabel: String = ""
) {
    val fullName: String
        get() {
            val cleanBrand = brand.trim().replaceFirstChar { it.uppercaseChar() }
            val cleanModel = model.trim()
            return if (cleanModel.startsWith(cleanBrand, ignoreCase = true)) {
                cleanModel
            } else {
                "$cleanBrand $cleanModel".trim()
            }
        }

    val resolutionLabel: String
        get() = if (widthPx > 0 && heightPx > 0) "${widthPx} × ${heightPx}" else "Unknown"

    val ramLabel: String
        get() = ramGb?.let {
            if (it % 1.0 == 0.0) "${it.toInt()} GB" else String.format("%.1f GB", it)
        } ?: "Unavailable"

    val refreshRateLabel: String
        get() = refreshRateHz?.let { "${it} Hz" } ?: "Unavailable"

    val screenSizeLabel: String
        get() = String.format("%.1f\"", screenDiagonalInches)

    val sizeClass: ScreenSizeClass
        get() = when {
            screenDiagonalInches >= 8.0 -> ScreenSizeClass.TABLET
            screenDiagonalInches >= 6.65 -> ScreenSizeClass.LARGE
            screenDiagonalInches >= 6.1 -> ScreenSizeClass.STANDARD
            else -> ScreenSizeClass.COMPACT
        }
}

data class SensitivityValues(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int
) {
    fun clamped(max: Int = 200): SensitivityValues = copy(
        general = general.coerceIn(0, max),
        redDot = redDot.coerceIn(0, max),
        scope2x = scope2x.coerceIn(0, max),
        scope4x = scope4x.coerceIn(0, max),
        sniperScope = sniperScope.coerceIn(0, max),
        freeLook = freeLook.coerceIn(0, max)
    )

    fun toFormattedClipboardText(
        profileName: String,
        game: GameTitle,
        device: DeviceProfileInfo,
        touch: TouchPreference,
        style: PlayStyle
    ): String = buildString {
        appendLine("SENSIFY AI — ${game.displayName}")
        if (profileName.isNotBlank()) appendLine("Profile: $profileName")
        appendLine("Device: ${device.fullName} (${device.ramLabel}, ${device.refreshRateLabel}, ${device.resolutionLabel})")
        appendLine("Tuning: ${touch.label} · ${style.label}")
        appendLine("--------------------------")
        appendLine("General: $general")
        appendLine("Red Dot: $redDot")
        appendLine("2X Scope: $scope2x")
        appendLine("4X Scope: $scope4x")
        appendLine("Sniper Scope: $sniperScope")
        appendLine("Free Look: $freeLook")
    }.trim()

    companion object {
        const val MIN_VALUE = 0
        const val MAX_VALUE = 200
    }
}

data class FactorAdjustment(
    val label: String,
    val detail: String,
    val deltaPercent: Int
)

data class AlgorithmBreakdown(
    val baseGeneral: Int,
    val factors: List<FactorAdjustment>,
    val combinedMultiplier: Double,
    val summary: String,
    val recommendedFireButtonPct: Int,
    val dpiGuidance: String,
    val calibrationTip: String
)

data class GeneratorResult(
    val values: SensitivityValues,
    val breakdown: AlgorithmBreakdown
)

data class SavedSensitivityProfile(
    val id: Long = 0,
    val name: String,
    val game: GameTitle,
    val deviceLabel: String,
    val ramGb: Double?,
    val resolutionLabel: String,
    val refreshRateHz: Int?,
    val touchPreference: TouchPreference,
    val playStyle: PlayStyle,
    val values: SensitivityValues,
    val notes: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
