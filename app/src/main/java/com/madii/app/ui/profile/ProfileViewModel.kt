package com.madii.app.ui.profile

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUi(
    val user: User? = null,
    val isSelf: Boolean = false,
    val isFollowing: Boolean = false,
    /** Private accounts hide posts from people who don't follow them. */
    val locked: Boolean = false,
    val posts: List<Post>? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    users: UserRepository,
    posts: PostRepository,
    private val graph: SocialGraphRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private val uid = MutableStateFlow<String?>(null)

    private val user = uid.filterNotNull().flatMapLatest { users.observeUser(it) }

    val state: StateFlow<ProfileUi> = combine(
        uid.filterNotNull(), user, graph.followingIds,
        uid.filterNotNull().flatMapLatest { id -> posts.userPosts(id).map<List<Post>, List<Post>?> { it } },
    ) { id, u, following, list ->
        val self = id == auth.currentUid
        val isFollowing = id in following
        val locked = u != null && u.privateAccount && !self && !isFollowing
        ProfileUi(u, self, isFollowing, locked, if (locked) emptyList() else list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUi())

    fun load(uid: String) { this.uid.value = uid }

    fun toggleFollow() {
        val s = state.value
        val target = s.user?.uid ?: return
        viewModelScope.launch { graph.setFollowing(target, !s.isFollowing) }
    }

    fun signOut() { viewModelScope.launch { auth.signOut() } }
}
