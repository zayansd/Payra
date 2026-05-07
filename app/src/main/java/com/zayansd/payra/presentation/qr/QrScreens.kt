package com.zayansd.payra.presentation.qr

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zayansd.payra.R

// ── Scan QR Screen ─────────────────────────────────────────────────────────

@Composable
fun ScanQrScreen(
    state: ScanQrUiState,
    onRawCodeChanged: (String) -> Unit,
    onScan: () -> Unit,
    onOpenMyQr: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.scan_qr_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = stringResource(R.string.scan_qr_subtitle))
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .border(2.dp, Color(0xFF73F0DA), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = stringResource(R.string.scan_qr_frame_hint), color = Color.White)
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = state.rawCode,
                onValueChange = onRawCodeChanged,
                label = { Text(stringResource(R.string.scan_qr_input_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onScan, enabled = !state.isLoading) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.height(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.scan_qr_cta))
                    }
                }
                Button(onClick = onOpenMyQr) {
                    Text(stringResource(R.string.scan_qr_show_my_qr))
                }
            }
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
            }
            if (state.scanResult != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("${stringResource(R.string.scan_qr_result_name)} ${state.scanResult.recipientName}")
                Text("${stringResource(R.string.scan_qr_result_id)} ${state.scanResult.payraId}")
            }
        }
    }
}

// ── My QR Screen ───────────────────────────────────────────────────────────

@Composable
fun MyQrScreen(state: MyQrUiState) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.my_qr_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            when {
                state.isLoading -> CircularProgressIndicator()
                state.errorMessage != null -> Text(
                    state.errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
                state.qrData != null -> {
                    Text(state.qrData.userName, fontWeight = FontWeight.SemiBold)
                    Text("${stringResource(R.string.my_qr_id)} ${state.qrData.payraId}")
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .background(Color(0xFFEFF6FF), RoundedCornerShape(16.dp))
                            .border(2.dp, Color(0xFF2A63B8), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.qrBitmap != null) {
                            Image(
                                bitmap = state.qrBitmap.asImageBitmap(),
                                contentDescription = "QR Code",
                                modifier = Modifier.size(240.dp)
                            )
                        } else {
                            Text(
                                state.qrData.encodedPayload,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.my_qr_refresh_in, state.qrData.refreshInMinutes),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {}) { Text(stringResource(R.string.my_qr_download)) }
                        Button(onClick = {}) { Text(stringResource(R.string.my_qr_share)) }
                    }
                }
            }
        }
    }
}
