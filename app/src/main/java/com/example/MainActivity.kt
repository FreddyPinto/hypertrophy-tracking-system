package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.HypertrophyDatabase
import com.example.data.repository.HypertrophyRepository
import com.example.ui.HypertrophyApp
import com.example.ui.MainAppViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        HypertrophyRepository(HypertrophyDatabase.getInstance(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBarStyle(darkTheme = true)
        setContent {
            val mainViewModel: MainAppViewModel = viewModel(
                factory = MainAppViewModel.Factory(repository),
            )
            HypertrophyApp(
                mainViewModel = mainViewModel,
                onDarkThemeChanged = { dark -> applySystemBarStyle(dark) },
            )
        }
    }

    private fun applySystemBarStyle(darkTheme: Boolean) {
        if (darkTheme) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            )
        }
    }
}
