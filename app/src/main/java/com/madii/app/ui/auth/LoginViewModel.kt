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

data class Banner(val text: String, val isError: Boolean)

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val banner: Banner? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, banner = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, banner = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        val emailError = Validators.email(s.email)
        val passwordError = if (s.password.isEmpty()) "Enter your password." else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, banner = null) }
            auth.signIn(s.email, s.password).onFailure { e ->
                _state.update { it.copy(isLoading = false, banner = Banner(e.message.orEmpty(), true)) }
            }
            // On success the session flow swaps the whole graph, so there's nothing to navigate here.
        }
    }

    fun forgotPassword() {
        val s = _state.value
        val emailError = Validators.email(s.email)
        if (emailError != null) {
            _state.update { it.copy(emailError = "Enter your email first, then tap Forgot password.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, banner = null) }
            auth.sendPasswordReset(s.email)
                .onSuccess { _state.update { it.copy(isLoading = false, banner = Banner("Reset link sent to ${s.email.trim()}.", false)) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, banner = Banner(e.message.orEmpty(), true)) } }
        }
    }
}
