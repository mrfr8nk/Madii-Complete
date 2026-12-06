package com.madii.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.data.posts.FeedMode
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.GlassIconButton
import com.madii.app.ui.components.IiMark
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.SegmentedControl
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.post.PostActionsViewModel
import com.madii.app.ui.post.postItems
import com.madii.app.ui.theme.madii

@Composable
fun HomeScreen(nav: Navigator, vm: HomeViewModel = hiltViewModel(), actions: PostActionsViewModel = hiltViewModel()) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val liked by actions.liked.collectAsStateWithLifecycle()
    val reposted by actions.reposted.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii
    val listState = rememberLazyListState()

    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, ui.posts.size) { if (nearEnd && ui.posts.isNotEmpty()) vm.loadMore() }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IiMark(markSize = 26.dp)
            Spacer(Modifier.width(10.dp))
            Text("Madii", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, letterSpacing = (-1).sp), color = c.textPrimary, modifier = Modifier.weight(1f))
            GlassIconButton(Icons.Outlined.NotificationsNone, "Notifications", nav::notifications, badge = ui.hasUnread)
        }
        Spacer(Modifier.height(16.dp))
        SegmentedControl(
            listOf("For you", "Following"), ui.mode.ordinal, { vm.setMode(FeedMode.entries[it]) },
            Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(8.dp))
        when {
            ui.loading -> LoadingBox()
            ui.posts.isEmpty() -> EmptyState(
                icon = Icons.Outlined.DynamicFeed,
                title = if (ui.mode == FeedMode.Following) "Nothing here yet" else "It's quiet",
                body = if (ui.mode == FeedMode.Following) "Follow people in Discover and their posts will appear here." else "Be the first to share something with Madii.",
            )
            else -> LazyColumn(state = listState, contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 6.dp, bottom = 140.dp), verticalArrangement = Arrangement.Top) {
                postItems(ui.posts, liked, reposted, actions, nav)
            }
        }
    }
}
