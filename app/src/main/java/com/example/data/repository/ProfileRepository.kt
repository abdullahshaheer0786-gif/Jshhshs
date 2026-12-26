package com.example.data.repository

import com.example.data.local.SensitivityProfileDao
import com.example.data.local.SensitivityProfileEntity
import com.example.domain.model.SavedSensitivityProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class ProfileRepository(
    private val dao: SensitivityProfileDao
) {
    open val profiles: Flow<List<SavedSensitivityProfile>> =
        dao.observeAllProfiles().map { entities -> entities.map { it.toDomain() } }

    open suspend fun saveNewProfile(profile: SavedSensitivityProfile): Long {
        val now = System.currentTimeMillis()
        val entity = SensitivityProfileEntity.fromDomain(
            profile.copy(id = 0L, createdAt = now, updatedAt = now)
        )
        return dao.insertProfile(entity)
    }

    open suspend fun updateProfile(profile: SavedSensitivityProfile) {
        val entity = SensitivityProfileEntity.fromDomain(
            profile.copy(updatedAt = System.currentTimeMillis())
        )
        dao.updateProfile(entity)
    }

    open suspend fun deleteProfile(id: Long) {
        dao.deleteProfileById(id)
    }

    open suspend fun toggleFavorite(id: Long, currentFavorite: Boolean) {
        dao.setFavorite(id, !currentFavorite, System.currentTimeMillis())
    }
}
