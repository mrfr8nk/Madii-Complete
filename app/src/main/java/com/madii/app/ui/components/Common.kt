package com.madii.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.madii.app.domain.User
import com.madii.app.ui.theme.Motion
import com.madii.app.ui.theme.madii

@Composable
fun GlassIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, badge: Boolean = false) {
    val c = MaterialTheme.madii
    Box(modifier.size(44.dp)) {
        GlassSurface(Modifier.fillMaxSize(), shape = CircleShape) {
            Box(Modifier.fillMaxSize().tappable(onClick = onClick), Alignment.Center) {
                Icon(icon, description, tint = c.textPrimary, modifier = Modifier.size(22.dp))
            }
        }
        if (badge) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(3.dp).size(11.dp)
                    .clip(CircleShape).background(c.accent).border(2.dp, c.base, CircleShape),
            )
        }
    }
}

@Composable
fun ScreenHeader(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBack)
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.madii.textPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.Inbox) {
    val c = MaterialTheme.madii
    Column(modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassSurface(Modifier.size(72.dp), shape = CircleShape) {
            Icon(icon, null, tint = c.accent, modifier = Modifier.align(Alignment.Center).size(30.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { IiMark(markSize = 32.dp, animated = true) }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
        color = MaterialTheme.madii.textSecondary, modifier = modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
}


/** Pill with a spring-gliding highlight. Used for the feed switcher and theme picker. */
@Composable
fun SegmentedControl(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.madii
    val haptics = LocalHapticFeedback.current
    GlassSurface(modifier.fillMaxWidth().height(46.dp), shape = CircleShape) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
            val segment = maxWidth / options.size
            val x by animateDpAsState(segment * selected, Motion.softSpring(), label = "segment")
            Box(
                Modifier.offset { IntOffset(x.roundToPx(), 0) }.width(segment).fillMaxHeight()
                    .clip(CircleShape).background(c.accent.copy(alpha = 0.2f)),
            )
            Row(Modifier.fillMaxSize()) {
                options.forEachIndexed { i, label ->
                    val tint by animateColorAsState(if (i == selected) c.accent else c.textSecondary, label = "segmentTint")
                    Box(
                        Modifier.weight(1f).fillMaxHeight().tappable(Role.Tab) {
                            if (i != selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(i)
                        },
                        Alignment.Center,
                    ) { Text(label, style = MaterialTheme.typography.labelLarge, color = tint) }
                }
            }
        }
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.madii
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onAccent, checkedTrackColor = c.accent, checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = c.textSecondary, uncheckedTrackColor = c.glassTop, uncheckedBorderColor = c.borderHigh.copy(alpha = 0.3f),
            ),
        )
    }
}

/** Compact action pill (Follow / Following). */
@Composable
fun FollowChip(text: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.madii
    val shape = CircleShape
    Box(
        modifier.height(36.dp).clip(shape)
            .then(
                if (filled) Modifier.background(Brush.horizontalGradient(listOf(c.accent, c.accentEnd))).background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.3f), 0.55f to Color.Transparent))
                else Modifier.liquidGlass(shape),
            )
            .tappable(onClick = onClick).padding(horizontal = 18.dp),
        Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (filled) c.onAccent else c.textPrimary) }
}

@Composable
fun UserRow(user: User, onClick: () -> Unit, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    val c = MaterialTheme.madii
    Row(modifier.fillMaxWidth().tappable(Role.Button, onClick).padding(horizontal = 24.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(user.photoUrl, user.displayName, 48.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(user.displayName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        trailing()
    }
}
