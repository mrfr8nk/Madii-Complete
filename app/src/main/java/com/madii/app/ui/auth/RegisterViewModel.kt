package com.madii.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val displayName: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val displayNameError: String? = null,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val banner: Banner? = null,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onDisplayName(v: String) = _state.update { it.copy(displayName = v, displayNameError = null, banner = null) }
    fun onUsername(v: String) = _state.update { it.copy(username = v.lowercase().filter { c -> !c.isWhitespace() }, usernameError = null, banner = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, banner = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, banner = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        val errors = RegisterUiState(
            displayNameError = Validators.displayName(s.displayName),
            usernameError = Validators.username(s.username),
            emailError = Validators.email(s.email),
            passwordError = Validators.password(s.password),
        )
        if (listOf(errors.displayNameError, errors.usernameError, errors.emailError, errors.passwordError).any { it != null }) {
            _state.update {
                it.copy(
                    displayNameError = errors.displayNameError, usernameError = errors.usernameError,
                    emailError = errors.emailError, passwordError = errors.passwordError,
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, banner = null) }
            auth.register(s.email, s.password, s.displayName, s.username).onFailure { e ->
                _state.update { it.copy(isLoading = false, banner = Banner(e.message.orEmpty(), true)) }
            }
        }
    }
}
