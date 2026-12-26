package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.local.SensifyDatabase
import com.example.data.repository.ProfileRepository
import com.example.domain.hardware.DeviceDetector
import com.example.ui.SensifyApp
import com.example.ui.SensifyViewModel
import com.example.ui.theme.SensifyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SensifyViewModel by viewModels {
        val db = SensifyDatabase.getInstance(applicationContext)
        val repository = ProfileRepository(db.profileDao())
        val detector = DeviceDetector(applicationContext)
        SensifyViewModel.Factory(repository, detector)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SensifyTheme {
                SensifyApp(viewModel = viewModel)
            }
        }
    }
}
