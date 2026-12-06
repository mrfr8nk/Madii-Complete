package com.madii.app.ui.post

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.madii.app.domain.Post
import com.madii.app.ui.components.PostCard
import com.madii.app.ui.navigation.Navigator

/** One place that wires a [PostCard] to actions and navigation, used by Home, Profile and Discover. */
fun LazyListScope.postItems(
    posts: List<Post>,
    liked: Set<String>,
    reposted: Set<String>,
    actions: PostActionsViewModel,
    nav: Navigator,
) {
    items(posts, key = { it.id }) { p ->
        PostCard(
            post = p,
            liked = p.originalId in liked,
            reposted = p.originalId in reposted,
            isMine = p.ownerId == actions.myUid,
            onLike = { actions.toggleLike(p) },
            onRepost = { actions.toggleRepost(p) },
            onComment = { nav.post(p.originalId) },
            onOpen = { nav.post(p.originalId) },
            onProfile = { nav.profile(p.authorId) },
            onDelete = { actions.delete(p) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
        )
    }
}
