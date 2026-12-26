package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SensitivityProfileDao {
    @Query("SELECT * FROM sensitivity_profiles ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAllProfiles(): Flow<List<SensitivityProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SensitivityProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: SensitivityProfileEntity)

    @Query("DELETE FROM sensitivity_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("UPDATE sensitivity_profiles SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean, updatedAt: Long)
}
