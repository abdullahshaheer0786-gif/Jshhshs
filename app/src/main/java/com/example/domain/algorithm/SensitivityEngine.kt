package com.example.domain.algorithm

import com.example.domain.model.AlgorithmBreakdown
import com.example.domain.model.DeviceProfileInfo
import com.example.domain.model.FactorAdjustment
import com.example.domain.model.GameTitle
import com.example.domain.model.GeneratorResult
import com.example.domain.model.PlayStyle
import com.example.domain.model.SensitivityValues
import com.example.domain.model.TouchPreference
import kotlin.math.roundToInt

/**
 * Deterministic sensitivity recommendation engine calibrated for Free Fire
 * and Free Fire MAX on the current 0–200 in-game sensitivity scale.
 *
 * Uses zero randomness. Every adjustment is derived from physical display
 * dimensions, pixel density, refresh rate, memory tier, selected game, and
 * player control preferences.
 */
object SensitivityEngine {

    private const val BASE_GENERAL = 142.0

    fun generate(
        device: DeviceProfileInfo,
        game: GameTitle,
        touchPreference: TouchPreference,
        playStyle: PlayStyle
    ): GeneratorResult {
        val ram = device.ramGb ?: 6.0
        val hz = device.refreshRateHz ?: 60
        val diagonal = device.screenDiagonalInches.coerceIn(4.5, 13.0)
        val ppi = calculateEffectivePpi(device)

        // 1. Hardware performance / RAM tier factor
        // Lower-memory devices benefit from slightly higher baseline sensitivity so short swipes
        // still complete turns reliably during occasional frame pacing dips.
        val perfDelta = when {
            ram <= 3.0 -> 0.085
            ram <= 4.0 -> 0.060
            ram <= 6.0 -> 0.025
            ram <= 8.0 -> 0.0
            ram <= 12.0 -> -0.020
            else -> -0.032
        }

        // 2. Refresh rate factor
        // Higher refresh rates deliver crisper visual feedback and smoother micro-adjustments,
        // allowing a slightly tighter, steadier multiplier without feeling sluggish.
        val refreshDelta = when {
            hz >= 144 -> -0.040
            hz >= 120 -> -0.024
            hz >= 90 -> -0.008
            else -> 0.032
        }

        // 3. Screen diagonal size factor
        // Larger displays require longer thumb travel for the same angular camera sweep;
        // compact screens hit edge-to-edge faster and need tighter control.
        val screenSizeDelta = when {
            diagonal >= 8.5 -> 0.095
            diagonal >= 6.8 -> 0.038
            diagonal >= 6.5 -> 0.015
            diagonal >= 6.2 -> 0.0
            else -> -0.032
        }

        // 4. Pixel density (PPI) factor
        // Higher native resolution/density screens typically have finer pointer mapping.
        val ppiDelta = when {
            ppi >= 480 -> -0.015
            ppi >= 400 -> 0.0
            ppi >= 320 -> 0.018
            else -> 0.038
        }

        // 5. Touch response preference factor
        val touchDelta = touchPreference.multiplierOffset

        // 6. Game edition calibration
        // Free Fire MAX uses heavier animations and higher texture clarity; slightly calmer
        // mid-range scope ratios help keep tracking smooth on identical hardware.
        val gameDelta = when (game) {
            GameTitle.FREE_FIRE -> 0.015
            GameTitle.FREE_FIRE_MAX -> -0.012
        }

        // 7. Play style baseline multiplier (before per-scope weighting)
        val styleBaseDelta = when (playStyle) {
            PlayStyle.PRECISION -> -0.045
            PlayStyle.ALL_ROUNDER -> 0.0
            PlayStyle.RUSH -> 0.055
            PlayStyle.SNIPER -> -0.030
        }

        val combinedMultiplier = (1.0 + perfDelta + refreshDelta + screenSizeDelta + ppiDelta + touchDelta + gameDelta + styleBaseDelta)
            .coerceIn(0.68, 1.38)

        val generalRaw = BASE_GENERAL * combinedMultiplier

        // Per-scope optical ratios (preserve realistic progression on 0–200 scale)
        val (redDotRatio, s2xRatio, s4xRatio, sniperRatio, freeLookRatio) = when (playStyle) {
            PlayStyle.PRECISION -> ScopeRatios(0.84, 0.72, 0.60, 0.38, 0.68)
            PlayStyle.ALL_ROUNDER -> ScopeRatios(0.88, 0.77, 0.65, 0.44, 0.74)
            PlayStyle.RUSH -> ScopeRatios(0.93, 0.82, 0.68, 0.48, 0.82)
            PlayStyle.SNIPER -> ScopeRatios(0.82, 0.70, 0.56, 0.52, 0.72)
        }

        // Free Fire MAX subtle scope damping for long optics stability
        val maxOpticalOffset = if (game == GameTitle.FREE_FIRE_MAX) -0.02 else 0.0

        val general = generalRaw.roundToInt().coerceIn(70, 200)
        val redDot = (generalRaw * (redDotRatio + maxOpticalOffset)).roundToInt().coerceIn(55, general)
        val scope2x = (generalRaw * (s2xRatio + maxOpticalOffset)).roundToInt().coerceIn(45, redDot)
        val scope4x = (generalRaw * (s4xRatio + maxOpticalOffset)).roundToInt().coerceIn(35, scope2x)
        val sniperScope = (generalRaw * sniperRatio).roundToInt().coerceIn(25, 165)
        val freeLook = (generalRaw * freeLookRatio).roundToInt().coerceIn(55, 200)

        val values = SensitivityValues(
            general = general,
            redDot = redDot,
            scope2x = scope2x,
            scope4x = scope4x,
            sniperScope = sniperScope,
            freeLook = freeLook
        )

        val factors = listOf(
            FactorAdjustment(
                label = "Memory & Tier (${device.ramLabel})",
                detail = if (device.ramGb == null) "Fallback 6 GB baseline used" else "${device.performanceTierLabel.ifBlank { "Standard" }} pacing compensation",
                deltaPercent = (perfDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Refresh Rate (${device.refreshRateLabel})",
                detail = when {
                    hz >= 120 -> "High frame clarity enables tighter tracking"
                    hz >= 90 -> "Balanced smoothness across scopes"
                    else -> "Extra swipe gain offsets 60 Hz latency"
                },
                deltaPercent = (refreshDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Display Size (${device.screenSizeLabel})",
                detail = "${device.sizeClass.label} screen thumb-travel ratio",
                deltaPercent = (screenSizeDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Pixel Density (~${ppi} PPI)",
                detail = "Normalized drag distance for ${device.resolutionLabel}",
                deltaPercent = (ppiDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Touch Feel (${touchPreference.label})",
                detail = touchPreference.description,
                deltaPercent = (touchDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Play Style (${playStyle.label})",
                detail = playStyle.description,
                deltaPercent = (styleBaseDelta * 100).roundToInt()
            ),
            FactorAdjustment(
                label = "Game Build (${game.shortName})",
                detail = if (game == GameTitle.FREE_FIRE_MAX) "Smoother optical curve for HD animations" else "Crisp baseline tuned for standard client",
                deltaPercent = (gameDelta * 100).roundToInt()
            )
        )

        val fireButtonPct = when {
            diagonal >= 8.0 -> 58
            diagonal >= 6.7 -> 48
            diagonal >= 6.3 -> 45
            else -> 42
        }.let { base ->
            when (playStyle) {
                PlayStyle.RUSH -> base + 2
                PlayStyle.PRECISION -> base - 2
                else -> base
            }
        }

        val dpiGuidance = when {
            diagonal >= 8.0 -> "Stock tablet DPI recommended (${device.densityDpi} DPI native)."
            hz >= 120 && ram >= 8.0 -> "Native ${device.densityDpi} DPI is already responsive. Optional: avoid extreme system DPI changes."
            else -> "Native ${device.densityDpi} DPI works well with these values. Test in-game sliders before altering Developer Options."
        }

        val calibrationTip = when (touchPreference) {
            TouchPreference.CONTROL -> "If close-range turns feel heavy, bump General up by +6 to +10 first."
            TouchPreference.BALANCED -> "Play 5 minutes in Training Ground. Lower Red Dot by 4–6 if aim drifts past targets."
            TouchPreference.FAST -> "Keep vertical swipes shorter and steady; lower 4X Scope if long sprays bounce."
            TouchPreference.ULTRA_DRAG -> "Built for rapid sweeps—dial back General by 8–12 if horizontal control feels twitchy."
        }

        val summary = "Calibrated for ${device.fullName} on ${game.displayName} (${(combinedMultiplier * 100).roundToInt()}% of baseline ${BASE_GENERAL.roundToInt()})."

        return GeneratorResult(
            values = values,
            breakdown = AlgorithmBreakdown(
                baseGeneral = BASE_GENERAL.roundToInt(),
                factors = factors,
                combinedMultiplier = combinedMultiplier,
                summary = summary,
                recommendedFireButtonPct = fireButtonPct,
                dpiGuidance = dpiGuidance,
                calibrationTip = calibrationTip
            )
        )
    }

    private fun calculateEffectivePpi(device: DeviceProfileInfo): Int {
        if (device.densityDpi in 160..640) return device.densityDpi
        if (device.widthPx <= 0 || device.heightPx <= 0 || device.screenDiagonalInches <= 0.0) return 400
        val diagPx = kotlin.math.sqrt(
            (device.widthPx.toDouble() * device.widthPx.toDouble()) +
                (device.heightPx.toDouble() * device.heightPx.toDouble())
        )
        return (diagPx / device.screenDiagonalInches).roundToInt().coerceIn(160, 640)
    }

    private data class ScopeRatios(
        val redDot: Double,
        val s2x: Double,
        val s4x: Double,
        val sniper: Double,
        val freeLook: Double
    )
}
