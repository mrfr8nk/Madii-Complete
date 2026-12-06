package com.madii.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.notifications.NotificationRepository
import com.madii.app.data.posts.FEED_PAGE
import com.madii.app.data.posts.FeedMode
import com.madii.app.data.posts.PostRepository
import com.madii.app.domain.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUi(
    val mode: FeedMode = FeedMode.ForYou,
    val posts: List<Post> = emptyList(),
    val loading: Boolean = true,
    val hasUnread: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    posts: PostRepository,
    notifications: NotificationRepository,
) : ViewModel() {
    private val mode = MutableStateFlow(FeedMode.ForYou)
    private val limit = MutableStateFlow(FEED_PAGE)

    // null = still loading. Growing the limit keeps the current list on screen while more arrives.
    private val feed = combine(mode, limit) { m, l -> m to l }.distinctUntilChanged().flatMapLatest { (m, l) ->
        posts.feed(m, l).map<List<Post>, List<Post>?> { it }.onStart { if (l == FEED_PAGE) emit(null) }
    }

    val state: StateFlow<HomeUi> = combine(mode, feed, notifications.unreadCount) { m, list, unread ->
        HomeUi(m, list.orEmpty(), loading = list == null, hasUnread = unread > 0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUi())

    fun setMode(m: FeedMode) { if (mode.value != m) { limit.value = FEED_PAGE; mode.value = m } }
    fun loadMore() { if (state.value.posts.size >= limit.value) limit.value += FEED_PAGE }
}
