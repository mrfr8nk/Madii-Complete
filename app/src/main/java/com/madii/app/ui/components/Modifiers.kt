package com.madii.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.madii.app.ui.theme.Motion

/** Staggered entrance: fade in while drifting up. Stagger with [delayMs]. */
@Composable
fun Modifier.fadeUp(delayMs: Int = 0, distance: Dp = 18.dp): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, Motion.enter(700, delayMs)) }
    val px = with(LocalDensity.current) { distance.toPx() }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * px
    }
}

/** Tap target without a ripple — the Dusk look relies on motion, not ink. */
@Composable
fun Modifier.tappable(role: androidx.compose.ui.semantics.Role = androidx.compose.ui.semantics.Role.Button, onClick: () -> Unit): Modifier =
    this.clickable(
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        indication = null, role = role, onClick = onClick,
    )
