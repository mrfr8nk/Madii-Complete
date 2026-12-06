package com.madii.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.prefs.PrefsRepository
import com.madii.app.data.user.UserRepository
import com.madii.app.domain.AppPrefs
import com.madii.app.domain.ThemeMode
import com.madii.app.domain.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeleteUi(val visible: Boolean = false, val password: String = "", val busy: Boolean = false, val error: String? = null)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val prefsRepo: PrefsRepository,
) : ViewModel() {
    private val uid = auth.currentUid

    val user: StateFlow<User?> = (uid?.let { users.observeUser(it) } ?: flowOf(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val prefs: StateFlow<AppPrefs> = prefsRepo.prefs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPrefs())

    private val _delete = MutableStateFlow(DeleteUi())
    val delete: StateFlow<DeleteUi> = _delete.asStateFlow()

    fun setTheme(m: ThemeMode) { viewModelScope.launch { prefsRepo.setTheme(m) } }
    fun setNotifyLikes(v: Boolean) { viewModelScope.launch { prefsRepo.setNotifyLikes(v) } }
    fun setNotifyComments(v: Boolean) { viewModelScope.launch { prefsRepo.setNotifyComments(v) } }
    fun setNotifyFollows(v: Boolean) { viewModelScope.launch { prefsRepo.setNotifyFollows(v) } }
    fun setNotifyMessages(v: Boolean) { viewModelScope.launch { prefsRepo.setNotifyMessages(v) } }

    fun setPrivate(v: Boolean) { uid?.let { viewModelScope.launch { users.updateSettings(it, privateAccount = v) } } }
    fun setDiscoverable(v: Boolean) { uid?.let { viewModelScope.launch { users.updateSettings(it, discoverable = v) } } }
    fun setOpenMessages(v: Boolean) { uid?.let { viewModelScope.launch { users.updateSettings(it, openMessages = v) } } }

    fun signOut() { viewModelScope.launch { auth.signOut() } }

    fun showDelete() = _delete.update { DeleteUi(visible = true) }
    fun hideDelete() = _delete.update { DeleteUi() }
    fun onDeletePassword(v: String) = _delete.update { it.copy(password = v, error = null) }
    fun confirmDelete() {
        val d = _delete.value
        if (d.busy) return
        if (d.password.isEmpty()) { _delete.update { it.copy(error = "Enter your password to continue.") }; return }
        viewModelScope.launch {
            _delete.update { it.copy(busy = true, error = null) }
            auth.deleteAccount(d.password).onFailure { e -> _delete.update { it.copy(busy = false, error = e.message) } }
            // On success the session flow signs the user out of the whole signed-in graph.
        }
    }
}
