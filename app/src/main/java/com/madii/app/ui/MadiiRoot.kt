package com.madii.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.ui.components.DuskBackground
import com.madii.app.ui.components.IiMark
import com.madii.app.ui.navigation.AuthNavHost
import com.madii.app.ui.navigation.MainNavHost

/**
 * One DuskBackground for the whole app, so the mesh never "resets" between screens.
 * Every screen above it is transparent.
 */
@Composable
fun MadiiRoot(viewModel: SessionViewModel = hiltViewModel()) {
    val session by viewModel.state.collectAsStateWithLifecycle()

    DuskBackground {
        AnimatedContent(
            targetState = session,
            contentKey = { it::class },
            transitionSpec = { fadeIn(tween(500)) togetherWith fadeOut(tween(300)) },
            label = "session",
        ) { state ->
            when (state) {
                SessionState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { IiMark(markSize = 40.dp, animated = true) }
                SessionState.SignedOut -> AuthNavHost()
                is SessionState.SignedIn -> MainNavHost(state.uid)
            }
        }
    }
}
