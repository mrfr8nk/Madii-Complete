package com.madii.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModel
import com.madii.app.data.prefs.PrefsRepository
import com.madii.app.domain.AppPrefs
import com.madii.app.domain.ThemeMode
import com.madii.app.ui.MadiiRoot
import com.madii.app.ui.SessionState
import com.madii.app.ui.SessionViewModel
import com.madii.app.ui.theme.MadiiTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(prefs: PrefsRepository) : ViewModel() {
    val prefs: StateFlow<AppPrefs> = prefs.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, AppPrefs())

    /** Set by the launcher's "New post" shortcut; consumed once the signed-in shell is on screen. */
    private val _openCompose = kotlinx.coroutines.flow.MutableStateFlow(false)
    val openCompose: StateFlow<Boolean> = _openCompose
    fun requestCompose() { _openCompose.value = true }
    fun consumeCompose() { _openCompose.value = false }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val session: SessionViewModel by viewModels()
    private val app: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        splash.setKeepOnScreenCondition { session.state.value is SessionState.Loading }

        setContent {
            val prefs by app.prefs.collectAsStateWithLifecycle()
            val dark = when (prefs.theme) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Dark -> true
                ThemeMode.Light -> false
            }
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                )
                onDispose { }
            }
            MadiiTheme(darkTheme = dark) { MadiiRoot() }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent?) {
        if (intent?.action == "com.madii.app.COMPOSE") app.requestCompose()
    }
}
