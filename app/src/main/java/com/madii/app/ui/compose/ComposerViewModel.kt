package com.madii.app.ui.compose

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.posts.PostRepository
import com.madii.app.data.posts.PostUpload
import com.madii.app.data.user.UserRepository
import com.madii.app.domain.MediaType
import com.madii.app.domain.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val MAX_POST_LENGTH = 500

data class ComposerUi(
    val text: String = "",
    val media: Uri? = null,
    val mediaType: MediaType = MediaType.None,
    val posting: Boolean = false,
    val progress: Float = 0f,
    val error: String? = null,
    val done: Boolean = false,
) {
    val canPost get() = !posting && (text.isNotBlank() || media != null)
}

@HiltViewModel
class ComposerViewModel @Inject constructor(
    private val posts: PostRepository,
    users: UserRepository,
    auth: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ComposerUi())
    val state: StateFlow<ComposerUi> = _state.asStateFlow()

    val me: StateFlow<User?> = (auth.currentUid?.let { users.observeUser(it) } ?: kotlinx.coroutines.flow.flowOf(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onText(v: String) = _state.update { it.copy(text = v.take(MAX_POST_LENGTH), error = null) }
    fun onMedia(uri: Uri?, type: MediaType) = _state.update { it.copy(media = uri, mediaType = if (uri == null) MediaType.None else type, error = null) }

    fun post() {
        val s = _state.value
        if (!s.canPost) return
        viewModelScope.launch {
            _state.update { it.copy(posting = true, error = null, progress = 0f) }
            posts.create(s.text, s.media, s.mediaType).collect { event ->
                when (event) {
                    is PostUpload.Progress -> _state.update { it.copy(progress = event.fraction) }
                    PostUpload.Done -> _state.update { it.copy(posting = false, done = true, progress = 1f) }
                    is PostUpload.Failed -> _state.update { it.copy(posting = false, error = event.message) }
                }
            }
        }
    }
}
