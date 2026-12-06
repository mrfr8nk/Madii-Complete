package com.madii.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.madii.app.ui.theme.Motion
import com.madii.app.ui.theme.madii

enum class MainTab(val label: String, val icon: ImageVector, val iconSelected: ImageVector) {
    Home("Home", Icons.Outlined.Home, Icons.Filled.Home),
    Discover("Discover", Icons.Outlined.Search, Icons.Filled.Search),
    Messages("Messages", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble),
    Profile("Profile", Icons.Outlined.PersonOutline, Icons.Filled.Person);

    /** Position in the pill. Slot 2 is reserved for the compose button. */
    val slot: Int get() = if (ordinal < 2) ordinal else ordinal + 1
}

private val SlotSize = 56.dp
private const val ComposeSlot = 2

/** Floating glass pill with a spring-gliding highlight and a central compose action. */
@Composable
fun FloatingNavBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    onCompose: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val c = MaterialTheme.madii
    val haptics = LocalHapticFeedback.current
    val target = SlotSize * selected.slot
    val highlightX by animateDpAsState(target, Motion.softSpring(), label = "highlight")

    GlassSurface(
        modifier = modifier.navigationBarsPadding().padding(bottom = 12.dp),
        shape = RoundedCornerShape(36.dp),
        hazeState = hazeState,
    ) {
        Box(Modifier.padding(8.dp)) {
            // Liquid droplet: it stretches between where it was and where it's going, then pools into place.
            val left = minOf(highlightX, target)
            val stretch = (target - highlightX).let { if (it < 0.dp) -it else it }
            Box(
                Modifier
                    .offset { IntOffset(left.roundToPx(), 0) }
                    .width(SlotSize + stretch)
                    .height(SlotSize)
                    .padding(3.dp)
                    .liquidGlass(CircleShape)
                    .background(c.accent.copy(alpha = 0.22f)),
            )
            Row {
                for (slot in 0..4) {
                    if (slot == ComposeSlot) {
                        ComposeButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCompose()
                        })
                    } else {
                        val tab = MainTab.entries.first { it.slot == slot }
                        TabItem(tab, tab == selected) {
                            if (tab != selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(tab)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabItem(tab: MainTab, isSelected: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.madii
    val tint by animateColorAsState(if (isSelected) c.accent else c.textSecondary, label = "tabTint")
    Box(
        Modifier
            .size(SlotSize)
            .semantics { selected = isSelected }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (isSelected) tab.iconSelected else tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun ComposeButton(onClick: () -> Unit) {
    val c = MaterialTheme.madii
    Box(Modifier.size(SlotSize), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(c.accent, c.accentEnd)))
                .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.36f), 0.55f to Color.Transparent))
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Create post", tint = c.onAccent, modifier = Modifier.size(24.dp))
        }
    }
}
