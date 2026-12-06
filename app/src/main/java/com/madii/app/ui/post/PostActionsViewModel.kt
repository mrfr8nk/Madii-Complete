package com.madii.app.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.posts.PostRepository
import com.madii.app.domain.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Like / repost / delete, shared by every screen that lists posts. */
@HiltViewModel
class PostActionsViewModel @Inject constructor(
    private val posts: PostRepository,
    auth: AuthRepository,
) : ViewModel() {
    val myUid: String? = auth.currentUid
    val liked: StateFlow<Set<String>> = posts.likedIds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    val reposted: StateFlow<Set<String>> = posts.repostedIds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleLike(post: Post) { viewModelScope.launch { posts.setLiked(post, post.originalId !in liked.value) } }
    fun toggleRepost(post: Post) { viewModelScope.launch { posts.setReposted(post, post.originalId !in reposted.value) } }
    fun delete(post: Post) { viewModelScope.launch { posts.delete(post) } }
}
