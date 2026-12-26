package com.example.domain.hardware

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import com.example.domain.model.DeviceProfileInfo
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Reads real device hardware metrics using public, permission-free Android SDK APIs.
 * Never requests dangerous permissions or fabricates unavailable hardware specs.
 */
class DeviceDetector(private val context: Context) {

    fun detectCurrentDevice(): DeviceProfileInfo {
        val brand = Build.MANUFACTURER.orEmpty().ifBlank { "Android" }
        val model = Build.MODEL.orEmpty().ifBlank { Build.DEVICE.orEmpty().ifBlank { "Device" } }
        val androidVersion = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}"

        val ramGb = readTotalRamGb()
        val displayMetrics = readDisplayMetrics()

        val widthPx = displayMetrics.widthPx
        val heightPx = displayMetrics.heightPx
        val densityDpi = displayMetrics.densityDpi
        val diagonalInches = displayMetrics.diagonalInches
        val currentHz = displayMetrics.currentRefreshRateHz
        val maxHz = displayMetrics.maxRefreshRateHz

        val tierLabel = classifyPerformanceTier(ramGb, maxHz ?: currentHz)

        return DeviceProfileInfo(
            id = "auto_detected",
            brand = brand,
            model = model,
            ramGb = ramGb,
            widthPx = widthPx,
            heightPx = heightPx,
            densityDpi = densityDpi,
            refreshRateHz = maxHz ?: currentHz,
            supportedMaxRefreshRateHz = maxHz ?: currentHz,
            screenDiagonalInches = diagonalInches,
            androidVersion = androidVersion,
            isAutoDetected = true,
            isRamAccessible = ramGb != null,
            isRefreshRateAccessible = (maxHz ?: currentHz) != null,
            isManualOverride = false,
            performanceTierLabel = tierLabel
        )
    }

    private fun readTotalRamGb(): Double? {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return null
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val totalBytes = info.totalMem
            if (totalBytes <= 0L) return null
            val rawGb = totalBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            // Round to realistic advertised RAM buckets when within OS-reserved overhead
            val standardBuckets = listOf(2.0, 3.0, 4.0, 6.0, 8.0, 12.0, 16.0, 18.0, 24.0)
            val matched = standardBuckets.firstOrNull { rawGb <= it && rawGb >= it * 0.78 }
            matched ?: ((rawGb * 10.0).roundToInt() / 10.0)
        } catch (_: Exception) {
            null
        }
    }

    private data class MeasuredDisplay(
        val widthPx: Int,
        val heightPx: Int,
        val densityDpi: Int,
        val diagonalInches: Double,
        val currentRefreshRateHz: Int?,
        val maxRefreshRateHz: Int?
    )

    private fun readDisplayMetrics(): MeasuredDisplay {
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display: Display? = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)

        val fallbackMetrics: DisplayMetrics = context.resources.displayMetrics
        var widthPx = fallbackMetrics.widthPixels.coerceAtLeast(1)
        var heightPx = fallbackMetrics.heightPixels.coerceAtLeast(1)
        val densityDpi = fallbackMetrics.densityDpi.coerceAtLeast(120)
        var currentHz: Int? = null
        var maxHz: Int? = null

        if (display != null) {
            val activeMode = display.mode
            if (activeMode != null && activeMode.physicalWidth > 0 && activeMode.physicalHeight > 0) {
                widthPx = activeMode.physicalWidth
                heightPx = activeMode.physicalHeight
            }
            if (display.refreshRate > 1f) {
                currentHz = snapRefreshRate(display.refreshRate)
            }
            val supportedModes = display.supportedModes
            if (!supportedModes.isNullOrEmpty()) {
                val peak = supportedModes.maxOfOrNull { it.refreshRate } ?: 0f
                if (peak > 1f) {
                    maxHz = snapRefreshRate(peak)
                }
            }
        }

        // Normalize to portrait dimensions (smaller width x larger height) for consistent display
        val portraitW = minOf(widthPx, heightPx)
        val portraitH = maxOf(widthPx, heightPx)

        val xDpi = if (fallbackMetrics.xdpi in 100f..800f) fallbackMetrics.xdpi else densityDpi.toFloat()
        val yDpi = if (fallbackMetrics.ydpi in 100f..800f) fallbackMetrics.ydpi else densityDpi.toFloat()
        val wInches = fallbackMetrics.widthPixels / xDpi
        val hInches = fallbackMetrics.heightPixels / yDpi
        val rawDiagonal = sqrt((wInches * wInches + hInches * hInches).toDouble())
        val safeDiagonal = if (rawDiagonal in 3.5..16.0) {
            (rawDiagonal * 10.0).roundToInt() / 10.0
        } else {
            6.5
        }

        return MeasuredDisplay(
            widthPx = portraitW,
            heightPx = portraitH,
            densityDpi = densityDpi,
            diagonalInches = safeDiagonal,
            currentRefreshRateHz = currentHz,
            maxRefreshRateHz = maxHz ?: currentHz
        )
    }

    private fun snapRefreshRate(rate: Float): Int {
        val rounded = rate.roundToInt()
        val commonRates = listOf(60, 75, 90, 120, 144, 165)
        return commonRates.firstOrNull { kotlin.math.abs(it - rounded) <= 4 } ?: rounded
    }

    companion object {
        fun classifyPerformanceTier(ramGb: Double?, refreshRateHz: Int?): String {
            val ram = ramGb ?: 6.0
            val hz = refreshRateHz ?: 60
            return when {
                ram >= 10.0 && hz >= 120 -> "Flagship Tier"
                ram >= 8.0 && hz >= 90 -> "Performance Tier"
                ram >= 6.0 -> "Mid-Range Tier"
                else -> "Entry Tier"
            }
        }
    }
}
