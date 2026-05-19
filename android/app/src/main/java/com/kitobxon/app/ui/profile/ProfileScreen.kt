package com.kitobxon.app.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitobxon.app.data.api.AuthApi
import com.kitobxon.app.data.api.UserResponse
import com.kitobxon.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val authApi: AuthApi, private val authRepo: AuthRepository) : ViewModel() {
    var user by mutableStateOf<UserResponse?>(null); private set
    init { viewModelScope.launch { try { user = authApi.getMe() } catch (_: Exception) {} } }
    fun logout(onDone: () -> Unit) { viewModelScope.launch { authRepo.logout(); onDone() } }
}

@Composable
fun ProfileScreen(onLogout: () -> Unit, vm: ProfileViewModel = hiltViewModel()) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Profil", style = MaterialTheme.typography.headlineMedium)
        vm.user?.let { u ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ism: ${u.full_name}", style = MaterialTheme.typography.bodyLarge)
                    Text("Email: ${u.email}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = { vm.logout(onLogout) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Chiqish")
        }
    }
}
