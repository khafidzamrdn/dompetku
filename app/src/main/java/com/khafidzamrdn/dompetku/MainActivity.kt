package com.khafidzamrdn.dompetku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khafidzamrdn.dompetku.data.settings.ThemeMode
import com.khafidzamrdn.dompetku.ui.AppViewModelFactory
import com.khafidzamrdn.dompetku.ui.navigation.DompetkuNavHost
import com.khafidzamrdn.dompetku.ui.settings.SettingsViewModel
import com.khafidzamrdn.dompetku.ui.theme.DompetkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as DompetkuApp).container

        setContent {
            val factory = remember(container) { AppViewModelFactory(container) }
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (settingsState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                val controller = WindowCompat.getInsetsController(this@MainActivity.window, this@MainActivity.window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
                onDispose {}
            }

            DompetkuTheme(themeMode = settingsState.themeMode) {
                DompetkuNavHost(
                    container = container,
                    settingsViewModel = settingsViewModel,
                )
            }
        }
    }
}
