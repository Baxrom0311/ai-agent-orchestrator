package com.kitobxon.app.ui.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.local.TokenStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RootViewModel @Inject constructor(
    tokenStore: TokenStore,
) : ViewModel() {
    /**
     * Tri-state auth flow. Starts as [AuthState.Unknown] until the first value
     * is emitted from DataStore so the UI does not flicker between Login and
     * Home on cold start.
     */
    val authState: StateFlow<AuthState> =
        tokenStore.accessTokenFlow
            .map { token ->
                if (token.isNullOrBlank()) AuthState.Unauthenticated else AuthState.Authenticated
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AuthState.Unknown,
            )
}
