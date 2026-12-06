package com.madii.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.madii.app.ui.theme.madii

/**
 * The Madii mark: two soft vertical strokes ("ii").
 * When [animated], the strokes trade height — used as the app's loading indicator.
 */
@Composable
fun IiMark(
    modifier: Modifier = Modifier,
    markSize: Dp = 24.dp,
    color: Color = MaterialTheme.madii.accent,
    animated: Boolean = false,
) {
    val phase: State<Float> = if (animated) {
        rememberInfiniteTransition(label = "ii").animateFloat(
            0f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "phase",
        )
    } else remember { mutableStateOf(0f) }

    Canvas(modifier.size(markSize)) {
        val stroke = this.size.width * 0.22f
        fun bar(x: Float, fraction: Float) {
            val len = (this.size.height * fraction - stroke).coerceAtLeast(0f)
            val cy = this.size.height / 2f
            drawLine(color, Offset(x, cy - len / 2f), Offset(x, cy + len / 2f), stroke, StrokeCap.Round)
        }
        val p = phase.value
        bar(this.size.width * 0.30f, 0.95f - 0.40f * p)
        bar(this.size.width * 0.70f, 0.55f + 0.40f * p)
    }
}
