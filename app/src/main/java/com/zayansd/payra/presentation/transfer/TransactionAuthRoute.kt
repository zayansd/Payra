package com.zayansd.payra.presentation.transfer

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.zayansd.payra.R

@Composable
fun TransactionAuthRoute(
    recipientId: String,
    amount: String,
    note: String,
    onSuccess: (recipientName: String, amount: String, txId: String) -> Unit,
    viewModel: TransactionAuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(recipientId, amount, note) {
        viewModel.init(recipientId, amount, note)
    }

    LaunchedEffect(state.successResult) {
        state.successResult?.let {
            onSuccess(it.recipientName, it.amount.toString(), it.transactionId)
        }
    }

    TransactionAuthScreen(
        state = state,
        onPinChange = viewModel::onPinChange,
        onPinConfirm = viewModel::authenticateWithPin,
        onBiometric = {
            launchBiometricPrompt(
                context = context,
                title = context.getString(R.string.tx_auth_biometric_title),
                subtitle = context.getString(R.string.tx_auth_biometric_subtitle),
                cancel = context.getString(R.string.tx_auth_biometric_cancel),
                onSuccess = viewModel::authenticateWithBiometricSuccess
            )
        }
    )
}

private fun launchBiometricPrompt(
    context: Context,
    title: String,
    subtitle: String,
    cancel: String,
    onSuccess: () -> Unit
) {
    val activity = context as? FragmentActivity ?: return
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        }
    )
    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(cancel)
        .build()
    prompt.authenticate(promptInfo)
}
