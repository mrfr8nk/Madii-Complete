package com.madii.app.ui.post

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.Comment
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.PillInput
import com.madii.app.ui.components.PostCard
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii
import com.madii.app.ui.util.relativeTime

@Composable
fun PostDetailScreen(nav: Navigator, vm: PostDetailViewModel = hiltViewModel(), actions: PostActionsViewModel = hiltViewModel()) {
    val post by vm.post.collectAsStateWithLifecycle()
    val comments by vm.comments.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()
    val liked by actions.liked.collectAsStateWithLifecycle()
    val reposted by actions.reposted.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader("Post", onBack = nav::back)
        val p = post
        if (p == null) {
            LoadingBox(Modifier.weight(1f))
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)) {
                item {
                    PostCard(
                        post = p, liked = p.id in liked, reposted = p.id in reposted, isMine = p.ownerId == actions.myUid,
                        onLike = { actions.toggleLike(p) }, onRepost = { actions.toggleRepost(p) }, onComment = {},
                        onOpen = null, onProfile = { nav.profile(p.authorId) },
                        onDelete = { actions.delete(p); nav.back() },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
                item {
                    Text(
                        if (comments.isEmpty()) "No comments yet — start the conversation." else "Comments",
                        style = MaterialTheme.typography.titleSmall, color = c.textSecondary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    )
                }
                items(comments, key = { it.id }) { CommentRow(it, onProfile = { uid -> nav.profile(uid) }) }
            }
            draft.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.danger, modifier = Modifier.padding(horizontal = 28.dp)) }
            PillInput(
                value = draft.text, onValueChange = vm::onText, placeholder = "Add a comment", onSend = vm::send, sending = draft.sending,
                modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun CommentRow(comment: Comment, onProfile: (String) -> Unit) {
    val c = MaterialTheme.madii
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp)) {
        Avatar(comment.authorPhoto, comment.authorName, 36.dp, Modifier.tappable(Role.Button) { onProfile(comment.authorId) })
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.authorName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(Modifier.width(8.dp))
                Text(relativeTime(comment.createdAt), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        }
    }
}
