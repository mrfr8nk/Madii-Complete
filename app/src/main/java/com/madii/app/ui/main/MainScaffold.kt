package com.madii.app.ui.main

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.AppViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.madii.app.ui.components.FloatingNavBar
import com.madii.app.ui.components.MainTab
import com.madii.app.ui.discover.DiscoverScreen
import com.madii.app.ui.home.HomeScreen
import com.madii.app.ui.messages.MessagesScreen
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.profile.ProfileScreen

@Composable
fun MainScaffold(uid: String, nav: Navigator) {
    var tab by rememberSaveable { mutableStateOf(MainTab.Home) }

    // Android 13+ needs a runtime grant before background alerts can be shown.
    val askForNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val haze = rememberHazeState()
    val activity = LocalContext.current as ComponentActivity
    val app: AppViewModel = hiltViewModel(activity)
    val wantsCompose by app.openCompose.collectAsStateWithLifecycle()
    LaunchedEffect(wantsCompose) { if (wantsCompose) { app.consumeCompose(); nav.compose() } }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = tab,
            modifier = Modifier.hazeSource(state = haze),
            transitionSpec = { (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.98f)) togetherWith fadeOut(tween(200)) },
            label = "tab",
        ) { current ->
            when (current) {
                MainTab.Home -> HomeScreen(nav)
                MainTab.Discover -> DiscoverScreen(nav)
                MainTab.Messages -> MessagesScreen(nav)
                MainTab.Profile -> ProfileScreen(uid, nav, standalone = false)
            }
        }
        FloatingNavBar(
            selected = tab,
            onSelect = { tab = it },
            onCompose = nav::compose,
            modifier = Modifier.align(Alignment.BottomCenter),
            hazeState = haze,
        )
    }
}
