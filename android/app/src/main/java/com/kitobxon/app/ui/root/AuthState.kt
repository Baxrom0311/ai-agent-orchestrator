package com.kitobxon.app.ui.root

/**
 * Tri-state representation of authentication used while the app boots.
 *
 * [Unknown] is the initial value emitted before the persisted token has been
 * read from DataStore. The navigation layer uses it to render a loading
 * placeholder instead of briefly flashing the login screen.
 */
sealed interface AuthState {
    data object Unknown : AuthState
    data object Authenticated : AuthState
    data object Unauthenticated : AuthState
}
