package com.zayansd.payra.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProfileRoute(
    onLoggedOut: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // Navigate away when logout completes
    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) onLoggedOut()
    }

    ProfileScreen(
        state = state,
        onBiometricChanged = viewModel::onBiometricChanged,
        onTwoFactorChanged = viewModel::onTwoFactorChanged,
        onPushNotificationsChanged = viewModel::onPushNotificationsChanged,
        onEmailReportsChanged = viewModel::onEmailReportsChanged,
        onLogout = viewModel::logout
    )
}
