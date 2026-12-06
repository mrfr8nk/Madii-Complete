package com.madii.app.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.social.SocialGraphRepository
import com.madii.app.domain.User
import com.madii.app.ui.navigation.UserListRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserListViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val graph: SocialGraphRepository,
    auth: AuthRepository,
) : ViewModel() {
    private val route = handle.toRoute<UserListRoute>()
    val title = if (route.followers) "Followers" else "Following"
    val myUid = auth.currentUid

    private val _users = MutableStateFlow<List<User>?>(null)
    val users: StateFlow<List<User>?> = _users.asStateFlow()
    val following: StateFlow<Set<String>> = graph.followingIds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch { _users.value = if (route.followers) graph.followers(route.uid) else graph.following(route.uid) }
    }

    fun toggle(uid: String) { viewModelScope.launch { graph.setFollowing(uid, uid !in following.value) } }
}
