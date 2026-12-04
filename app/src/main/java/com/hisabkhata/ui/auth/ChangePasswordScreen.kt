package com.hisabkhata.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisabkhata.R
import com.hisabkhata.data.cloud.CloudSession
import com.hisabkhata.data.settings.AppPreferences
import com.hisabkhata.data.sync.SyncCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val session: CloudSession,
    private val preferences: AppPreferences,
    private val sync: SyncCoordinator
) : ViewModel() {
    var working by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    fun submit(current: String, password: String) = viewModelScope.launch {
        working = true; error = null
        try {
            session.changeTemporaryPassword(current, password)
            if (preferences.rememberMe.value) preferences.setSavedRefreshToken(session.currentRefreshToken())
            sync.pushNow()
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { error = e.message }
        finally { working = false }
    }
    fun signOut() = viewModelScope.launch {
        preferences.setRememberMe(false); preferences.setSavedRefreshToken(null)
        session.signOut()
    }
}

@Composable
fun ChangePasswordScreen(vm: ChangePasswordViewModel = hiltViewModel()) {
    var current by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.password_change_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.password_change_help))
            OutlinedTextField(current, { current = it }, label = { Text(stringResource(R.string.password_temporary)) },
                visualTransformation = PasswordVisualTransformation(), singleLine = true, enabled = !vm.working)
            OutlinedTextField(password, { password = it }, label = { Text(stringResource(R.string.password_new)) },
                visualTransformation = PasswordVisualTransformation(), singleLine = true, enabled = !vm.working)
            OutlinedTextField(confirmation, { confirmation = it }, label = { Text(stringResource(R.string.password_confirm)) },
                visualTransformation = PasswordVisualTransformation(), singleLine = true, enabled = !vm.working)
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { vm.submit(current, password); current = ""; password = ""; confirmation = "" },
                enabled = !vm.working && com.hisabkhata.domain.auth.PasswordPolicy.canReplace(current, password, confirmation)) {
                Text(stringResource(R.string.password_save))
            }
            TextButton(onClick = { vm.signOut() }, enabled = !vm.working) { Text(stringResource(R.string.password_cancel)) }
        }
    }
}
