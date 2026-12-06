package com.madii.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.AppNotification
import com.madii.app.domain.NotificationType
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii
import com.madii.app.ui.util.relativeTime
import kotlinx.coroutines.delay

@Composable
fun NotificationsScreen(nav: Navigator, vm: NotificationsViewModel = hiltViewModel()) {
    val items by vm.items.collectAsStateWithLifecycle()
    // Leave the unread highlight visible for a moment so it can actually be seen.
    LaunchedEffect(items?.size) { delay(1_800); vm.markAllRead() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Activity", onBack = nav::back)
        val list = items
        when {
            list == null -> LoadingBox()
            list.isEmpty() -> EmptyState("All caught up", "Likes, comments, follows and messages will show up here.", icon = Icons.Outlined.NotificationsNone)
            else -> LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)) {
                items(list, key = { it.id }) { n -> NotificationRow(n) { open(nav, n) } }
            }
        }
    }
}

private fun open(nav: Navigator, n: AppNotification) {
    when (n.type) {
        NotificationType.Follow -> nav.profile(n.actorId)
        NotificationType.Message -> nav.chat(n.actorId)
        else -> n.refId?.let(nav::post) ?: nav.profile(n.actorId)
    }
}

private fun NotificationType.visual(): Pair<ImageVector, Color> = when (this) {
    NotificationType.Like -> Icons.Filled.Favorite to Color(0xFFFF8F5E)
    NotificationType.Comment -> Icons.Filled.ChatBubble to Color(0xFF7DD3C0)
    NotificationType.Follow -> Icons.Filled.PersonAdd to Color(0xFFB49CFF)
    NotificationType.Repost -> Icons.Filled.Repeat to Color(0xFF9FB0FF)
    NotificationType.Message -> Icons.Filled.Sms to Color(0xFFFFB38A)
}

@Composable
private fun NotificationRow(n: AppNotification, onClick: () -> Unit) {
    val c = MaterialTheme.madii
    val (icon, tint) = n.type.visual()
    val action = when (n.type) {
        NotificationType.Like -> "liked your post"
        NotificationType.Comment -> "commented on your post"
        NotificationType.Follow -> "started following you"
        NotificationType.Repost -> "reposted your post"
        NotificationType.Message -> "sent you a message"
    }
    Row(
        Modifier.fillMaxWidth()
            .background(if (n.read) Color.Transparent else c.accent.copy(alpha = 0.07f))
            .tappable(Role.Button, onClick).padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box {
            Avatar(n.actorPhoto, n.actorName, 48.dp)
            Box(
                Modifier.align(Alignment.BottomEnd).size(22.dp).clip(CircleShape).background(c.base),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp)) }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                    append(n.actorName)
                    pop()
                    append(" $action")
                },
                style = MaterialTheme.typography.bodyMedium, color = c.textPrimary,
            )
            if (!n.preview.isNullOrBlank()) {
                Text(n.preview, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(relativeTime(n.createdAt), style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
    }
}
