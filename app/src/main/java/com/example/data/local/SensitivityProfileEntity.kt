package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.GameTitle
import com.example.domain.model.PlayStyle
import com.example.domain.model.SavedSensitivityProfile
import com.example.domain.model.SensitivityValues
import com.example.domain.model.TouchPreference

@Entity(tableName = "sensitivity_profiles")
data class SensitivityProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gameTitle: String,
    val deviceLabel: String,
    val ramGb: Double?,
    val resolutionLabel: String,
    val refreshRateHz: Int?,
    val touchPreference: String,
    val playStyle: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val notes: String,
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): SavedSensitivityProfile = SavedSensitivityProfile(
        id = id,
        name = name,
        game = runCatching { GameTitle.valueOf(gameTitle) }.getOrDefault(GameTitle.FREE_FIRE),
        deviceLabel = deviceLabel,
        ramGb = ramGb,
        resolutionLabel = resolutionLabel,
        refreshRateHz = refreshRateHz,
        touchPreference = runCatching { TouchPreference.valueOf(touchPreference) }.getOrDefault(TouchPreference.BALANCED),
        playStyle = runCatching { PlayStyle.valueOf(playStyle) }.getOrDefault(PlayStyle.ALL_ROUNDER),
        values = SensitivityValues(
            general = general,
            redDot = redDot,
            scope2x = scope2x,
            scope4x = scope4x,
            sniperScope = sniperScope,
            freeLook = freeLook
        ).clamped(),
        notes = notes,
        isFavorite = isFavorite,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(profile: SavedSensitivityProfile): SensitivityProfileEntity =
            SensitivityProfileEntity(
                id = profile.id,
                name = profile.name.trim(),
                gameTitle = profile.game.name,
                deviceLabel = profile.deviceLabel,
                ramGb = profile.ramGb,
                resolutionLabel = profile.resolutionLabel,
                refreshRateHz = profile.refreshRateHz,
                touchPreference = profile.touchPreference.name,
                playStyle = profile.playStyle.name,
                general = profile.values.general.coerceIn(0, 200),
                redDot = profile.values.redDot.coerceIn(0, 200),
                scope2x = profile.values.scope2x.coerceIn(0, 200),
                scope4x = profile.values.scope4x.coerceIn(0, 200),
                sniperScope = profile.values.sniperScope.coerceIn(0, 200),
                freeLook = profile.values.freeLook.coerceIn(0, 200),
                notes = profile.notes.trim(),
                isFavorite = profile.isFavorite,
                createdAt = profile.createdAt,
                updatedAt = profile.updatedAt
            )
    }
}
