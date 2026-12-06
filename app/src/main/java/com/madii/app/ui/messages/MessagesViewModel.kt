package com.madii.app.ui.messages

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.chat.ChatRepository
import com.madii.app.data.user.UserRepository
import com.madii.app.domain.Chat
import com.madii.app.domain.Message
import com.madii.app.domain.User
import com.madii.app.ui.navigation.ChatRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessagesViewModel @Inject constructor(chats: ChatRepository) : ViewModel() {
    /** null while the first snapshot is loading. */
    val chats: StateFlow<List<Chat>?> = chats.chats.map<List<Chat>, List<Chat>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class ChatUi(val chatId: String? = null, val error: String? = null, val draft: String = "", val sending: Boolean = false)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChatViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val chats: ChatRepository,
    users: UserRepository,
    auth: AuthRepository,
) : ViewModel() {
    private val otherUid = handle.toRoute<ChatRoute>().otherUid
    val myUid = auth.currentUid

    val other: StateFlow<User?> = users.observeUser(otherUid).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _ui = MutableStateFlow(ChatUi())
    val ui: StateFlow<ChatUi> = _ui.asStateFlow()

    val messages: StateFlow<List<Message>> = _ui.map { it.chatId }.filterNotNull().distinctUntilChanged()
        .flatMapLatest { chats.messages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            chats.open(otherUid)
                .onSuccess { id -> _ui.update { it.copy(chatId = id) } }
                .onFailure { e -> _ui.update { it.copy(error = e.message) } }
        }
    }

    fun onDraft(v: String) = _ui.update { it.copy(draft = v) }

    fun send() {
        val s = _ui.value
        val id = s.chatId ?: return
        val text = s.draft.trim()
        if (text.isEmpty() || s.sending) return
        viewModelScope.launch {
            _ui.update { it.copy(draft = "", sending = true) } // clear instantly; Firestore delivers it locally at once
            chats.send(id, otherUid, text).onFailure { e -> _ui.update { it.copy(draft = text, error = e.message) } }
            _ui.update { it.copy(sending = false) }
        }
    }

    fun markRead() { _ui.value.chatId?.let { id -> viewModelScope.launch { chats.markRead(id) } } }
}
