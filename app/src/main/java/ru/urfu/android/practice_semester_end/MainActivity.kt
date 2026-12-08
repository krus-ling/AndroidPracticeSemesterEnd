package ru.urfu.android.practice_semester_end

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.presentation.MainScreen
import ru.urfu.android.practice_semester_end.presentation.SettingsViewModel
import ru.urfu.android.practice_semester_end.ui.theme.PracticeSemesterEndTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val darkThemeOverride by settingsViewModel.darkTheme.collectAsStateWithLifecycle()
            val darkTheme = darkThemeOverride ?: isSystemInDarkTheme()

            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            PracticeSemesterEndTheme(darkTheme = darkTheme) {
                MainScreen(darkTheme = darkTheme, settingsViewModel = settingsViewModel)
            }
        }
    }
}
