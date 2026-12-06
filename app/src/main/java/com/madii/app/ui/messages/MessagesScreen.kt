package com.madii.app.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.Chat
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.GlassIconButton
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii
import com.madii.app.ui.util.relativeTime

@Composable
fun MessagesScreen(nav: Navigator, vm: MessagesViewModel = hiltViewModel()) {
    val chats by vm.chats.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp, top = 16.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Messages", style = MaterialTheme.typography.displayMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
            GlassIconButton(Icons.Outlined.Edit, "New message", nav::newChat)
        }
        val list = chats
        when {
            list == null -> LoadingBox()
            list.isEmpty() -> EmptyState("No conversations yet", "Start one with the pencil above, or tap Message on someone's profile.", icon = Icons.Outlined.ChatBubbleOutline)
            else -> LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 140.dp)) {
                items(list, key = { it.id }) { chat -> ChatRow(chat) { nav.chat(chat.otherUid) } }
            }
        }
    }
}

@Composable
private fun ChatRow(chat: Chat, onClick: () -> Unit) {
    val c = MaterialTheme.madii
    Row(Modifier.fillMaxWidth().tappable(Role.Button, onClick).padding(horizontal = 24.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(chat.otherPhoto, chat.otherName, 54.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                chat.otherName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = if (chat.hasUnread) FontWeight.Bold else FontWeight.SemiBold),
                color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                chat.lastMessage, style = MaterialTheme.typography.bodyMedium,
                color = if (chat.hasUnread) c.textPrimary else c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(relativeTime(chat.lastMessageAt), style = MaterialTheme.typography.labelMedium, color = if (chat.hasUnread) c.accent else c.textSecondary)
            if (chat.hasUnread) Spacer(Modifier.padding(top = 6.dp).size(10.dp).clip(CircleShape).background(c.accent))
        }
    }
}
