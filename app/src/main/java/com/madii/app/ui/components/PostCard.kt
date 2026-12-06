package com.madii.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.madii.app.domain.MediaType
import com.madii.app.domain.Post
import com.madii.app.ui.util.compact
import com.madii.app.ui.util.relativeTime
import com.madii.app.ui.theme.madii

private val RepostColor = Color(0xFF9FB0FF)

@Composable
fun PostCard(
    post: Post,
    liked: Boolean,
    reposted: Boolean,
    isMine: Boolean,
    onLike: () -> Unit,
    onRepost: () -> Unit,
    onComment: () -> Unit,
    onOpen: (() -> Unit)?,
    onProfile: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = MaterialTheme.madii
    var menu by remember { mutableStateOf(false) }
    val open: Modifier = if (onOpen != null) Modifier.tappable(Role.Button, onOpen) else Modifier

    GlassSurface(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)) {
            post.reposterName?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Repeat, null, tint = RepostColor, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$it reposted", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                }
                Spacer(Modifier.height(10.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(post.authorPhoto, post.authorName, 44.dp, Modifier.tappable(Role.Button, onProfile))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).tappable(Role.Button, onProfile)) {
                    Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("@${post.authorUsername} · ${relativeTime(post.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                }
                if (isMine) {
                    Box {
                        Icon(
                            Icons.Filled.MoreHoriz, "More options", tint = c.textSecondary,
                            modifier = Modifier.size(32.dp).clip(CircleShape).tappable { menu = true }.padding(4.dp),
                        )
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(if (post.repostOfId != null) "Undo repost" else "Delete post") },
                                onClick = { menu = false; onDelete() },
                            )
                        }
                    }
                }
            }
            if (post.text.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(post.text, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = open.fillMaxWidth())
            }
            if (post.mediaUrl != null) {
                Spacer(Modifier.height(12.dp))
                val mediaModifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                when (post.mediaType) {
                    MediaType.Image -> AsyncImage(
                        model = post.mediaUrl, contentDescription = "Photo by ${post.authorName}", contentScale = ContentScale.Crop,
                        modifier = mediaModifier.clip(RoundedCornerShape(22.dp)).background(c.glassTop).then(open),
                    )
                    MediaType.Video -> VideoPlayer(post.mediaUrl, mediaModifier)
                    MediaType.None -> Unit
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ActionButton(Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite, post.likeCount, liked, c.accent, "Like", onLike)
                ActionButton(Icons.Outlined.ChatBubbleOutline, Icons.Outlined.ChatBubbleOutline, post.commentCount, false, c.accent, "Comment", onComment)
                ActionButton(Icons.Filled.Repeat, Icons.Filled.Repeat, post.repostCount, reposted, RepostColor, "Repost", onRepost)
            }
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector, activeIcon: ImageVector, count: Int, active: Boolean,
    activeColor: Color, description: String, onClick: () -> Unit,
) {
    val c = MaterialTheme.madii
    val scale = remember { Animatable(1f) }
    var wasActive by remember { mutableStateOf(active) }
    LaunchedEffect(active) {
        if (active && !wasActive) {
            scale.animateTo(1.35f, tween(90))
            scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
        }
        wasActive = active
    }
    val tint = if (active) activeColor else c.textSecondary
    Row(
        Modifier.clip(CircleShape).tappable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (active) activeIcon else icon, description, tint = tint,
            modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value },
        )
        if (count > 0) {
            Spacer(Modifier.width(6.dp))
            AnimatedContent(
                targetState = count,
                transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) },
                label = "count",
            ) { Text(it.compact(), style = MaterialTheme.typography.labelMedium, color = tint) }
        }
    }
}
