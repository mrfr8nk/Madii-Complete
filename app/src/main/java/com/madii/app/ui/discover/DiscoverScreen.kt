package com.madii.app.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.User
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.FollowChip
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.SectionLabel
import com.madii.app.ui.components.UserRow
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.post.PostActionsViewModel
import com.madii.app.ui.post.postItems
import com.madii.app.ui.theme.madii

@Composable
fun DiscoverScreen(nav: Navigator, vm: UserSearchViewModel = hiltViewModel(), actions: PostActionsViewModel = hiltViewModel()) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val trending by vm.trending.collectAsStateWithLifecycle()
    val following by vm.following.collectAsStateWithLifecycle()
    val liked by actions.liked.collectAsStateWithLifecycle()
    val reposted by actions.reposted.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text("Discover", style = MaterialTheme.typography.displayMedium, color = c.textPrimary, modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 16.dp))
        SearchField(ui.query, vm::onQuery, "Search people", Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))

        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 140.dp)) {
            if (ui.query.isNotBlank()) {
                when {
                    ui.searching -> item { LoadingBox() }
                    ui.results.isEmpty() -> item { EmptyState("No one found", "Try a different name or username.", icon = Icons.Outlined.PersonSearch) }
                    else -> items(ui.results, key = { it.uid }) { u ->
                        UserRow(u, onClick = { nav.profile(u.uid) }) {
                            val f = u.uid in following
                            FollowChip(if (f) "Following" else "Follow", filled = !f, onClick = { vm.toggleFollow(u.uid) })
                        }
                    }
                }
            } else {
                if (ui.suggested.isNotEmpty()) {
                    item { SectionLabel("People to follow") }
                    item {
                        LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(ui.suggested, key = { it.uid }) { u -> SuggestedCard(u, u.uid in following, { nav.profile(u.uid) }, { vm.toggleFollow(u.uid) }) }
                        }
                    }
                }
                if (trending.isNotEmpty()) {
                    item { Spacer(Modifier.height(8.dp)); SectionLabel("Trending now") }
                    postItems(trending, liked, reposted, actions, nav)
                }
            }
        }
    }
}

@Composable
private fun SuggestedCard(user: User, following: Boolean, onOpen: () -> Unit, onFollow: () -> Unit) {
    val c = MaterialTheme.madii
    GlassSurface(Modifier.width(148.dp)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(user.photoUrl, user.displayName, 68.dp, Modifier.tappable(onClick = onOpen))
            Spacer(Modifier.height(10.dp))
            Text(user.displayName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            FollowChip(if (following) "Following" else "Follow", filled = !following, onClick = onFollow)
        }
    }
}
