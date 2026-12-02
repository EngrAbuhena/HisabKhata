package com.hisabkhata.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hisabkhata.R
import com.hisabkhata.data.cloud.AdminProfile
import com.hisabkhata.ui.components.CompactSearchField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onBack: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val totalUsers = state.profiles.size
    val activeUsers = state.profiles.count { it.status == "active" }
    val disabledUsers = totalUsers - activeUsers
    val notesCount = state.publicNotes.size
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        CreateUserDialog(
            isSuperAdmin = state.myRole == "superadmin",
            onDismiss = { showCreateDialog = false },
            onCreate = { email, password, name, role ->
                viewModel.createUser(email, password, name, role) { showCreateDialog = false }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_dashboard_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.admin_create_user))
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.admin_refresh))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.error?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // KPI Summary Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(stringResource(R.string.admin_kpi_total), totalUsers.toString(), Modifier.weight(1f))
                KpiCard(stringResource(R.string.admin_kpi_active), activeUsers.toString(), Modifier.weight(1f))
                KpiCard(stringResource(R.string.admin_kpi_disabled), disabledUsers.toString(), Modifier.weight(1f))
                KpiCard(stringResource(R.string.admin_kpi_notes), notesCount.toString(), Modifier.weight(1f))
            }

            // Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = state.tab == AdminTab.USERS,
                    onClick = { viewModel.selectTab(AdminTab.USERS) },
                    label = { Text(stringResource(R.string.admin_tab_users)) }
                )
                FilterChip(
                    selected = state.tab == AdminTab.NOTES,
                    onClick = { viewModel.selectTab(AdminTab.NOTES) },
                    label = { Text(stringResource(R.string.admin_tab_notes)) }
                )
                if (state.myRole == "superadmin") {
                    FilterChip(
                        selected = state.tab == AdminTab.EVENTS,
                        onClick = { viewModel.selectTab(AdminTab.EVENTS) },
                        label = { Text(stringResource(R.string.admin_tab_events)) }
                    )
                }
            }

            when (state.tab) {
                AdminTab.USERS -> {
                    CompactSearchField(
                        value = state.query,
                        onValueChange = viewModel::setQuery,
                        hint = stringResource(R.string.admin_search_users),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val filtered = state.profiles.filter {
                        val q = state.query.trim()
                        q.isEmpty() || it.displayName.contains(q, ignoreCase = true) || it.role.contains(q, ignoreCase = true)
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filtered, key = { it.userId }) { profile ->
                            UserRowCard(
                                profile = profile,
                                isSuperAdminCaller = state.myRole == "superadmin",
                                onToggleStatus = { viewModel.toggleUserStatus(profile) },
                                onToggleRole = { viewModel.toggleUserRole(profile) }
                            )
                        }
                    }
                }
                AdminTab.NOTES -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(state.publicNotes, key = { it.id }) { note ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(
                                        text = note.title.ifBlank { stringResource(R.string.notepad_untitled) },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (note.body.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = note.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = note.authorDisplayName ?: stringResource(R.string.notepad_author_anonymous),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                AdminTab.EVENTS -> {
                    if (state.events.isEmpty()) {
                        Text(
                            text = stringResource(R.string.admin_no_events),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(state.events, key = { it.id }) { ev ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(ev.action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                        Text(ev.createdAt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun UserRowCard(
    profile: AdminProfile,
    isSuperAdminCaller: Boolean,
    onToggleStatus: () -> Unit,
    onToggleRole: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(profile.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${profile.role.uppercase()} • ${profile.status.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (profile.status == "active") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            if (profile.role != "superadmin") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onToggleStatus) {
                        Text(stringResource(if (profile.status == "active") R.string.admin_disable else R.string.admin_enable))
                    }
                    if (isSuperAdminCaller) {
                        OutlinedButton(onClick = onToggleRole) {
                            Text(stringResource(if (profile.role == "admin") R.string.admin_make_user else R.string.admin_make_admin))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateUserDialog(
    isSuperAdmin: Boolean,
    onDismiss: () -> Unit,
    onCreate: (email: String, password: String, name: String, role: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("user") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.admin_create_user)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.admin_user_email)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.admin_user_password)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.admin_user_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isSuperAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = role == "user",
                            onClick = { role = "user" },
                            label = { Text(stringResource(R.string.admin_role_user)) }
                        )
                        FilterChip(
                            selected = role == "admin",
                            onClick = { role = "admin" },
                            label = { Text(stringResource(R.string.admin_role_admin)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(email, password, name, role) },
                enabled = email.contains('@') && password.length >= 6
            ) {
                Text(stringResource(R.string.admin_create_submit))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
