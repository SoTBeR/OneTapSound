package ru.sotber.onetapsound

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.data.preferences.UserPreferencesRepository
import ru.sotber.onetapsound.navigation.AppRoot
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private var currentAppTheme by mutableStateOf(AppTheme.DEFAULT)
    private var isThemeLoaded by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition { !isThemeLoaded }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userPreferencesRepository.observeAppTheme().collect { theme ->
                    currentAppTheme = theme
                    isThemeLoaded = true
                }
            }
        }

        applyEdgeToEdge(isDark = false)

        setContent {
            val useDarkTheme = currentAppTheme.isDark ?: isSystemInDarkTheme()
            LaunchedEffect(useDarkTheme) {
                applyEdgeToEdge(isDark = useDarkTheme)
            }

            OneTapSoundTheme(appTheme = currentAppTheme) {
                AppRoot()
            }
        }
    }

    private fun applyEdgeToEdge(isDark: Boolean) {
        val barStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle,
        )
        // На Android 10+ отключаем принудительное системное затемнение под жестовой панелью.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }
}
