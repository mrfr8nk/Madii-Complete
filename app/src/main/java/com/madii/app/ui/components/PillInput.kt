package com.madii.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.madii.app.ui.theme.Motion
import com.madii.app.ui.theme.madii

/** Glass message/comment bar with a send button that wakes up once there is something to send. */
@Composable
fun PillInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    sending: Boolean = false,
) {
    val c = MaterialTheme.madii
    val ready = value.isNotBlank() && !sending
    val scale by animateFloatAsState(if (ready) 1f else 0.88f, Motion.snappySpring(), label = "send")
    GlassSurface(modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp)) {
        Row(Modifier.padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(vertical = 8.dp)) {
                if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
                BasicTextField(
                    value = value, onValueChange = onValueChange, maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                    cursorBrush = SolidColor(c.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                Modifier.size(42.dp).graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (ready) 1f else 0.45f }
                    .clip(CircleShape).background(Brush.linearGradient(listOf(c.accent, c.accentEnd)))
                    .tappable { if (ready) onSend() },
                Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = c.onAccent, modifier = Modifier.size(20.dp)) }
        }
    }
}
