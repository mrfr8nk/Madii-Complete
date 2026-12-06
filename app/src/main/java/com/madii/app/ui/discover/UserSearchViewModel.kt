package com.madii.app.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.posts.PostRepository
import com.madii.app.data.social.SocialGraphRepository
import com.madii.app.data.user.UserRepository
import com.madii.app.domain.Post
import com.madii.app.domain.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscoverUi(
    val query: String = "",
    val searching: Boolean = false,
    val results: List<User> = emptyList(),
    val suggested: List<User> = emptyList(),
)

/** Powers both Discover and the New Message picker. */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class UserSearchViewModel @Inject constructor(
    private val users: UserRepository,
    private val graph: SocialGraphRepository,
    posts: PostRepository,
    auth: AuthRepository,
) : ViewModel() {
    val myUid = auth.currentUid
    private val query = MutableStateFlow("")
    private val suggested = MutableStateFlow<List<User>>(emptyList())
    private val searching = MutableStateFlow(false)

    private val results = query.debounce(300).distinctUntilChanged()
        .onEach { searching.value = it.isNotBlank() }
        .mapLatest { q -> if (q.isBlank()) emptyList() else users.search(q).filter { it.uid != myUid } }
        .onEach { searching.value = false }

    val state: StateFlow<DiscoverUi> = combine(query, results, suggested, searching) { q, r, s, busy ->
        DiscoverUi(q, busy, if (q.isBlank()) emptyList() else r, s)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiscoverUi())

    val trending: StateFlow<List<Post>> = posts.trending().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val following: StateFlow<Set<String>> = graph.followingIds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch { suggested.value = users.suggested().filter { it.uid != myUid } }
    }

    fun onQuery(v: String) { query.value = v }
    fun toggleFollow(uid: String) { viewModelScope.launch { graph.setFollowing(uid, uid !in following.value) } }
}
