package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SensifyDatabase
import com.example.data.repository.ProfileRepository
import com.example.domain.algorithm.SensitivityEngine
import com.example.domain.hardware.DeviceDetector
import com.example.domain.model.GameTitle
import com.example.domain.model.PlayStyle
import com.example.domain.model.SavedSensitivityProfile
import com.example.domain.model.TouchPreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name resource matches SENSIFY AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SENSIFY AI", context.getString(R.string.app_name))
    }

    @Test
    fun `device detector returns valid normalized profile without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val detector = DeviceDetector(context)
        val device = detector.detectCurrentDevice()
        assertTrue(device.fullName.isNotBlank())
        assertTrue(device.widthPx > 0)
        assertTrue(device.heightPx >= device.widthPx)
        assertTrue(device.screenDiagonalInches > 0.0)
    }

    @Test
    fun `room repository persists updates and deletes profiles locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SensifyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ProfileRepository(db.profileDao())
            val device = DeviceDetector(context).detectCurrentDevice()
            val generated = SensitivityEngine.generate(
                device = device,
                game = GameTitle.FREE_FIRE,
                touchPreference = TouchPreference.FAST,
                playStyle = PlayStyle.RUSH
            )

            val id = repo.saveNewProfile(
                SavedSensitivityProfile(
                    name = "Clash Squad",
                    game = GameTitle.FREE_FIRE,
                    deviceLabel = device.fullName,
                    ramGb = device.ramGb,
                    resolutionLabel = device.resolutionLabel,
                    refreshRateHz = device.refreshRateHz,
                    touchPreference = TouchPreference.FAST,
                    playStyle = PlayStyle.RUSH,
                    values = generated.values,
                    notes = "Training ground tested"
                )
            )

            val savedList = repo.profiles.first()
            assertEquals(1, savedList.size)
            assertEquals("Clash Squad", savedList.first().name)
            assertEquals(generated.values, savedList.first().values)

            repo.updateProfile(savedList.first().copy(name = "Clash Squad V2"))
            val updatedList = repo.profiles.first()
            assertEquals("Clash Squad V2", updatedList.first().name)

            repo.toggleFavorite(id, false)
            assertTrue(repo.profiles.first().first().isFavorite)

            repo.deleteProfile(id)
            assertTrue(repo.profiles.first().isEmpty())
        } finally {
            db.close()
        }
    }
}
