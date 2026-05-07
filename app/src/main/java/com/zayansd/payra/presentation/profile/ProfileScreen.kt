package com.zayansd.payra.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zayansd.payra.R

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBiometricChanged: (Boolean) -> Unit,
    onTwoFactorChanged: (Boolean) -> Unit,
    onPushNotificationsChanged: (Boolean) -> Unit,
    onEmailReportsChanged: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }
            state.profile != null -> {
                val profile = state.profile
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(profile.userName, fontWeight = FontWeight.SemiBold)
                                Text(profile.memberSince, style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(stringResource(R.string.profile_identity_verified))
                            }
                        }
                    }
                    item { Text(stringResource(R.string.profile_security_privacy), fontWeight = FontWeight.Bold) }
                    item { SettingRow(stringResource(R.string.profile_transaction_pin), if (profile.pinActive) stringResource(R.string.profile_active) else stringResource(R.string.profile_inactive)) }
                    item { SettingToggleRow(stringResource(R.string.profile_biometric_login), profile.biometricEnabled, onBiometricChanged) }
                    item { SettingToggleRow(stringResource(R.string.profile_two_factor), profile.twoFactorEnabled, onTwoFactorChanged) }
                    item { Text(stringResource(R.string.profile_preferences), fontWeight = FontWeight.Bold) }
                    item { SettingToggleRow(stringResource(R.string.profile_push_notifications), profile.pushNotificationsEnabled, onPushNotificationsChanged) }
                    item { SettingToggleRow(stringResource(R.string.profile_email_reports), profile.emailReportsEnabled, onEmailReportsChanged) }
                    item { Text(stringResource(R.string.profile_banking_linked), fontWeight = FontWeight.Bold) }
                    items(profile.linkedMethods, key = { it.id }) { method ->
                        SettingRow(method.title, method.subtitle)
                    }
                    item {
                        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), enabled = !state.isLoggingOut) {
                            if (state.isLoggingOut) {
                                CircularProgressIndicator(modifier = Modifier.height(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text(stringResource(R.string.profile_logout))
                            }
                        }
                    }
                }
            }
            state.errorMessage != null -> {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingToggleRow(title: String, enabled: Boolean, onChanged: (Boolean) -> Unit) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Switch(checked = enabled, onCheckedChange = onChanged)
        }
    }
}
