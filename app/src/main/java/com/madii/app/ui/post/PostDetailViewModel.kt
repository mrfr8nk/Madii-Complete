package com.madii.app.ui.post

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.madii.app.data.posts.PostRepository
import com.madii.app.domain.Comment
import com.madii.app.domain.Post
import com.madii.app.ui.navigation.PostDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommentDraft(val text: String = "", val sending: Boolean = false, val error: String? = null)

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val posts: PostRepository,
) : ViewModel() {
    private val postId = handle.toRoute<PostDetailRoute>().postId

    val post: StateFlow<Post?> = posts.post(postId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val comments: StateFlow<List<Comment>> = posts.comments(postId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _draft = MutableStateFlow(CommentDraft())
    val draft: StateFlow<CommentDraft> = _draft.asStateFlow()

    fun onText(v: String) = _draft.update { it.copy(text = v, error = null) }

    fun send() {
        val p = post.value ?: return
        val text = _draft.value.text.trim()
        if (text.isEmpty() || _draft.value.sending) return
        viewModelScope.launch {
            _draft.update { it.copy(sending = true) }
            posts.addComment(p, text)
                .onSuccess { _draft.value = CommentDraft() }
                .onFailure { e -> _draft.update { it.copy(sending = false, error = e.message) } }
        }
    }
}
