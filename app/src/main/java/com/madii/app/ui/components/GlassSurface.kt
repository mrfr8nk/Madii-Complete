package com.madii.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import com.madii.app.ui.theme.madii

/**
 * The Dusk "liquid glass" material, as a modifier so buttons, fields and cards share one look:
 *  - a diagonal translucent body (brighter at the light source, top-left)
 *  - a soft specular bloom near the top edge
 *  - a faint underside shade for thickness
 *  - a rim light that catches on opposite corners, like the edge of a lens
 */
@Composable
fun Modifier.liquidGlass(shape: Shape): Modifier {
    val c = MaterialTheme.madii
    return this
        .clip(shape)
        .background(Brush.linearGradient(listOf(c.glassTop, c.glassBottom)))
        .drawWithCache {
            val bloom = Brush.radialGradient(
                listOf(c.sheen, Color.Transparent),
                center = Offset(size.width * 0.18f, 0f),
                radius = size.maxDimension * 0.85f,
            )
            val underside = Brush.verticalGradient(
                0.55f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.10f),
            )
            val rim = Brush.linearGradient(
                listOf(c.borderHigh, c.borderLow, c.borderLow, c.borderHigh.copy(alpha = c.borderHigh.alpha * 0.55f)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            val outline = shape.createOutline(size, layoutDirection, this)
            val stroke = Stroke(width = 2.dp.toPx()) // half sits outside the clip, leaving a crisp 1dp rim
            onDrawWithContent {
                drawRect(bloom)
                drawRect(underside)
                drawContent()
                drawOutline(outline, rim, style = stroke)
            }
        }
}

/**
 * Frosted liquid-glass panel. Pass a [hazeState] (from a sibling `hazeSource`) to blur whatever scrolls
 * beneath it — used for the floating navigation, where content passes under the glass.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    hazeState: HazeState? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = MaterialTheme.madii
    val blurred = if (hazeState != null) {
        modifier.clip(shape).hazeEffect(state = hazeState) {
            style = HazeStyle(
                backgroundColor = c.base,
                tint = HazeTint(c.glassTop),
                blurRadius = 28.dp,
                noiseFactor = 0.04f,
            )
        }
    } else modifier
    Box(blurred.liquidGlass(shape), content = content)
}
