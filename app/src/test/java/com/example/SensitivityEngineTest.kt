package com.example

import com.example.domain.algorithm.SensitivityEngine
import com.example.domain.hardware.DeviceCatalog
import com.example.domain.model.GameTitle
import com.example.domain.model.PlayStyle
import com.example.domain.model.TouchPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitivityEngineTest {

    @Test
    fun `algorithm is strictly deterministic for identical inputs`() {
        val device = DeviceCatalog.presetDevices.first { it.id == "poco_x6_pro" }
        val first = SensitivityEngine.generate(
            device = device,
            game = GameTitle.FREE_FIRE_MAX,
            touchPreference = TouchPreference.BALANCED,
            playStyle = PlayStyle.ALL_ROUNDER
        )
        val second = SensitivityEngine.generate(
            device = device,
            game = GameTitle.FREE_FIRE_MAX,
            touchPreference = TouchPreference.BALANCED,
            playStyle = PlayStyle.ALL_ROUNDER
        )
        assertEquals(first.values, second.values)
        assertEquals(first.breakdown.combinedMultiplier, second.breakdown.combinedMultiplier, 0.0001)
    }

    @Test
    fun `all generated values stay within 0 to 200 scale and maintain optical order`() {
        DeviceCatalog.presetDevices.forEach { device ->
            GameTitle.entries.forEach { game ->
                TouchPreference.entries.forEach { touch ->
                    PlayStyle.entries.forEach { style ->
                        val v = SensitivityEngine.generate(device, game, touch, style).values
                        listOf(v.general, v.redDot, v.scope2x, v.scope4x, v.sniperScope, v.freeLook).forEach {
                            assertTrue("Value $it out of range for ${device.fullName}", it in 0..200)
                        }
                        assertTrue("General should be >= Red Dot", v.general >= v.redDot)
                        assertTrue("Red Dot should be >= 2X", v.redDot >= v.scope2x)
                        assertTrue("2X should be >= 4X", v.scope2x >= v.scope4x)
                    }
                }
            }
        }
    }

    @Test
    fun `ultra drag produces higher general sensitivity than control`() {
        val device = DeviceCatalog.presetDevices.first { it.id == "samsung_a54" }
        val control = SensitivityEngine.generate(device, GameTitle.FREE_FIRE, TouchPreference.CONTROL, PlayStyle.ALL_ROUNDER)
        val ultra = SensitivityEngine.generate(device, GameTitle.FREE_FIRE, TouchPreference.ULTRA_DRAG, PlayStyle.ALL_ROUNDER)
        assertTrue(ultra.values.general > control.values.general)
    }

    @Test
    fun `clipboard formatter includes game, device, and all six scopes`() {
        val device = DeviceCatalog.presetDevices.first { it.id == "oneplus_12" }
        val result = SensitivityEngine.generate(device, GameTitle.FREE_FIRE_MAX, TouchPreference.FAST, PlayStyle.RUSH)
        val text = result.values.toFormattedClipboardText(
            profileName = "Rank Push",
            game = GameTitle.FREE_FIRE_MAX,
            device = device,
            touch = TouchPreference.FAST,
            style = PlayStyle.RUSH
        )
        assertTrue(text.contains("SENSIFY AI"))
        assertTrue(text.contains("Free Fire MAX"))
        assertTrue(text.contains("Rank Push"))
        assertTrue(text.contains("General: ${result.values.general}"))
        assertTrue(text.contains("Red Dot: ${result.values.redDot}"))
        assertTrue(text.contains("2X Scope: ${result.values.scope2x}"))
        assertTrue(text.contains("4X Scope: ${result.values.scope4x}"))
        assertTrue(text.contains("Sniper Scope: ${result.values.sniperScope}"))
        assertTrue(text.contains("Free Look: ${result.values.freeLook}"))
    }
}
