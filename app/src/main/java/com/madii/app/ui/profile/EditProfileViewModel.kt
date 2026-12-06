package com.madii.app.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileUi(
    val loaded: Boolean = false,
    val name: String = "",
    val bio: String = "",
    val currentPhoto: String? = null,
    val newPhoto: Uri? = null,
    val nameError: String? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val users: UserRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(EditProfileUi())
    val state: StateFlow<EditProfileUi> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val me = auth.currentUid?.let { users.getUser(it) }
            _state.update { it.copy(loaded = true, name = me?.displayName.orEmpty(), bio = me?.bio.orEmpty(), currentPhoto = me?.photoUrl) }
        }
    }

    fun onName(v: String) = _state.update { it.copy(name = v, nameError = null, error = null) }
    fun onBio(v: String) = _state.update { it.copy(bio = v, error = null) }
    fun onPhoto(uri: Uri?) = _state.update { it.copy(newPhoto = uri) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        if (s.name.isBlank()) { _state.update { it.copy(nameError = "Name can't be empty.") }; return }
        val uid = auth.currentUid ?: return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            users.updateProfile(uid, s.name, s.bio, s.newPhoto)
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message) } }
        }
    }
}
