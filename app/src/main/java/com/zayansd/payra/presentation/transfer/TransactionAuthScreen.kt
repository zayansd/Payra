package com.zayansd.payra.presentation.transfer

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zayansd.payra.R

// ── Transaction Auth Screen (PIN + Biometric) ──────────────────────────────

@Composable
fun TransactionAuthScreen(
    state: TransactionAuthUiState,
    onPinChange: (String) -> Unit,
    onPinConfirm: () -> Unit,
    onBiometric: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.tx_auth_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.tx_auth_subtitle))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.pinInput,
                onValueChange = onPinChange,
                label = { Text(stringResource(R.string.tx_auth_pin_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onPinConfirm,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.height(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.tx_auth_confirm_pin))
                }
            }
            if (state.biometricEnabled && canUseBiometric(LocalContext.current)) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onBiometric,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.tx_auth_use_biometric))
                }
            }
        }
    }
}

fun canUseBiometric(context: Context): Boolean {
    val manager = BiometricManager.from(context)
    return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
        BiometricManager.BIOMETRIC_SUCCESS
}
