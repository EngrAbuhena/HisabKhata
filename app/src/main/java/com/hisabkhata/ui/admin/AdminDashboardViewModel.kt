package com.hisabkhata.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisabkhata.data.cloud.AdminEvent
import com.hisabkhata.data.cloud.AdminProfile
import com.hisabkhata.data.cloud.AdminPublicNote
import com.hisabkhata.data.cloud.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdminTab { USERS, NOTES, EVENTS }

data class AdminDashboardUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val myRole: String = "user",
    val tab: AdminTab = AdminTab.USERS,
    val query: String = "",
    val profiles: List<AdminProfile> = emptyList(),
    val publicNotes: List<AdminPublicNote> = emptyList(),
    val events: List<AdminEvent> = emptyList()
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val repo: AdminRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AdminDashboardUiState())
    val state: StateFlow<AdminDashboardUiState> = _state.asStateFlow()

    init { refresh() }

    fun selectTab(tab: AdminTab) { _state.update { it.copy(tab = tab) } }
    fun setQuery(query: String) { _state.update { it.copy(query = query) } }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val role = repo.fetchMyRole() ?: "user"
                val profiles = repo.fetchProfiles()
                val notes = repo.fetchPublicNotes()
                val events = if (role == "superadmin") repo.fetchAccountEvents() else emptyList()
                _state.update {
                    it.copy(
                        loading = false,
                        myRole = role,
                        profiles = profiles,
                        publicNotes = notes,
                        events = events
                    )
                }
            }.onFailure { err ->
                _state.update { it.copy(loading = false, error = err.message ?: "Failed to load") }
            }
        }
    }

    fun toggleUserStatus(profile: AdminProfile) {
        viewModelScope.launch {
            runCatching {
                repo.setUserStatus(profile.userId, active = profile.status != "active")
            }.onSuccess { refresh() }
                .onFailure { err -> _state.update { it.copy(error = err.message) } }
        }
    }

    fun toggleUserRole(profile: AdminProfile) {
        if (_state.value.myRole != "superadmin") return
        val nextRole = if (profile.role == "admin") "user" else "admin"
        viewModelScope.launch {
            runCatching {
                repo.setUserRole(profile.userId, nextRole)
            }.onSuccess { refresh() }
                .onFailure { err -> _state.update { it.copy(error = err.message) } }
        }
    }

    fun resetPassword(profile: AdminProfile, password: String, done: () -> Unit) {
        if (_state.value.myRole != "superadmin") return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.resetPassword(profile.userId, password) }
                .onSuccess { done(); refresh() }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun createUser(email: String, password: String, displayName: String, role: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repo.createUser(email, password, displayName, role)
            }.onSuccess {
                onDone()
                refresh()
            }.onFailure { err ->
                _state.update { it.copy(loading = false, error = err.message ?: "Failed to create user") }
            }
        }
    }
}
