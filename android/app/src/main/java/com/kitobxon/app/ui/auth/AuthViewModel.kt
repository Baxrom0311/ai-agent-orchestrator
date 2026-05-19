package com.kitobxon.app.ui.auth

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true; error = null
            try { repo.login(email, password); onSuccess() }
            catch (e: Exception) { error = e.message ?: "Xatolik" }
            finally { loading = false }
        }
    }

    fun register(email: String, password: String, fullName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true; error = null
            try { repo.register(email, password, fullName); onSuccess() }
            catch (e: Exception) { error = e.message ?: "Xatolik" }
            finally { loading = false }
        }
    }
}
