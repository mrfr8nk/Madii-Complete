package com.madii.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.madii.app.ui.theme.Motion
import com.madii.app.ui.theme.madii

enum class ButtonStyle { Primary, Glass }

@Composable
fun MadiiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val c = MaterialTheme.madii
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, Motion.snappySpring(), label = "press")
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(28.dp)

    val surface = when (style) {
        ButtonStyle.Primary -> Modifier
            .background(Brush.horizontalGradient(listOf(c.accent, c.accentEnd)))
            // gloss: a bright cap on the upper half makes the button read as a droplet
            .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.34f), 0.55f to Color.Transparent))
        ButtonStyle.Glass -> Modifier.liquidGlass(shape)
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else 0.5f }
            .clip(shape)
            .then(surface)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        val content = if (style == ButtonStyle.Primary) c.onAccent else c.textPrimary
        if (loading) IiMark(markSize = 24.dp, color = content, animated = true)
        else Text(text, style = MaterialTheme.typography.labelLarge, color = content)
    }
}
