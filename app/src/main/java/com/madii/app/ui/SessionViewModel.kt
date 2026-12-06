package com.madii.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madii.app.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val uid: String) : SessionState
}

@HiltViewModel
class SessionViewModel @Inject constructor(auth: AuthRepository) : ViewModel() {
    val state: StateFlow<SessionState> = auth.session
        .map { uid -> if (uid == null) SessionState.SignedOut else SessionState.SignedIn(uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)
}
