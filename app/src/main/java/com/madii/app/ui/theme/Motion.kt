package com.madii.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** One motion language for the whole app: springs for touch, emphasized easing for entrances. */
object Motion {
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> softSpring(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)
    fun <T> snappySpring(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)
    fun <T> enter(durationMs: Int = 600, delayMs: Int = 0): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, delayMillis = delayMs, easing = Emphasized)
}
