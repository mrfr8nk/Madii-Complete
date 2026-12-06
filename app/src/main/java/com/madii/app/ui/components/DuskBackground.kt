package com.madii.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.madii.app.ui.theme.madii
import kotlin.math.max

/**
 * The slow-breathing mesh gradient behind the entire app. Drawn once at the root;
 * animation values are read in the draw phase so nothing recomposes per frame.
 */
@Composable
fun DuskBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val c = MaterialTheme.madii
    val t = rememberInfiniteTransition(label = "mesh")
    val a by t.animateFloat(0f, 1f, infiniteRepeatable(tween(22_000, easing = LinearEasing), RepeatMode.Reverse), label = "a")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(31_000, easing = LinearEasing), RepeatMode.Reverse), label = "b")
    val d by t.animateFloat(0f, 1f, infiniteRepeatable(tween(27_000, easing = LinearEasing), RepeatMode.Reverse), label = "d")

    Box(
        modifier
            .fillMaxSize()
            .background(c.base)
            .drawBehind {
                val w = size.width
                val h = size.height
                val r = max(w, h)
                blob(c.meshA, Offset(w * (0.15f + 0.5f * a), h * (0.10f + 0.2f * b)), r * 0.9f)
                blob(c.meshB, Offset(w * (0.90f - 0.5f * b), h * (0.45f + 0.25f * d)), r * 0.75f)
                blob(c.meshC, Offset(w * (0.20f + 0.4f * d), h * (0.95f - 0.2f * a)), r * 0.65f)
                blob(c.meshD, Offset(w * (0.75f - 0.35f * a), h * (0.70f + 0.15f * b)), r * 0.55f)
            },
        content = content,
    )
}

private fun DrawScope.blob(color: Color, center: Offset, radius: Float) {
    drawRect(Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius))
}
