package com.madii.app.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.Message
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.GlassIconButton
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.PillInput
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii

@Composable
fun ChatScreen(nav: Navigator, vm: ChatViewModel = hiltViewModel()) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val other by vm.other.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii
    val listState = rememberLazyListState()

    // Newest-first list with reverseLayout: new messages appear at the bottom and the list follows them.
    LaunchedEffect(messages.firstOrNull()?.id) {
        if (messages.isNotEmpty()) { listState.animateScrollToItem(0); vm.markRead() }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", nav::back)
            Spacer(Modifier.width(14.dp))
            val o = other
            Row(
                Modifier.weight(1f).then(if (o != null) Modifier.tappable { nav.profile(o.uid) } else Modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(o?.photoUrl, o?.displayName.orEmpty(), 40.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(o?.displayName.orEmpty(), style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1)
                    if (o != null) Text("@${o.username}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
            }
        }
        when {
            ui.error != null && ui.chatId == null -> Box(Modifier.weight(1f).fillMaxWidth().padding(32.dp), Alignment.Center) {
                Text(ui.error.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            }
            ui.chatId == null -> LoadingBox(Modifier.weight(1f))
            else -> LazyColumn(
                state = listState, reverseLayout = true, modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
            ) {
                items(messages, key = { it.id }) { m -> Bubble(m, mine = m.senderId == vm.myUid) }
            }
        }
        if (ui.error != null && ui.chatId != null) {
            Text(ui.error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.danger, modifier = Modifier.padding(horizontal = 28.dp))
        }
        PillInput(
            value = ui.draft, onValueChange = vm::onDraft, placeholder = "Message", onSend = vm::send, sending = ui.sending,
            modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun Bubble(m: Message, mine: Boolean) {
    val c = MaterialTheme.madii
    val shape = RoundedCornerShape(22.dp, 22.dp, if (mine) 6.dp else 22.dp, if (mine) 22.dp else 6.dp)
    Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        if (mine) {
            Box(Modifier.widthIn(max = 290.dp).clip(shape).background(Brush.linearGradient(listOf(c.accent, c.accentEnd))).padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(m.text, style = MaterialTheme.typography.bodyLarge, color = c.onAccent)
            }
        } else {
            GlassSurface(Modifier.widthIn(max = 290.dp), shape = shape) {
                Text(m.text, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }
    }
}
