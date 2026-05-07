package com.zayansd.payra.presentation.transfer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zayansd.payra.R
import com.zayansd.payra.domain.transfer.model.Recipient

// ── Recipient Selection Screen ─────────────────────────────────────────────

@Composable
fun RecipientSelectionScreen(
    state: RecipientSelectionUiState,
    onQueryChanged: (String) -> Unit,
    onRecipientSelected: (Recipient) -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.send_money_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChanged,
                label = { Text(stringResource(R.string.send_money_search_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.recipients, key = { it.id }) { recipient ->
                        RecipientRow(recipient = recipient, onClick = { onRecipientSelected(recipient) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipientRow(recipient: Recipient, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(recipient.name, fontWeight = FontWeight.SemiBold)
            Text(recipient.handle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ── Transfer Amount Screen ─────────────────────────────────────────────────

@Composable
fun TransferAmountScreen(
    state: TransferAmountUiState,
    onAmountInput: (String) -> Unit,
    onNoteInput: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.send_amount_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(state.recipient?.name ?: "")
            Text(state.recipient?.handle ?: "", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.amountInput,
                onValueChange = onAmountInput,
                label = { Text(stringResource(R.string.send_amount_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteInput,
                label = { Text(stringResource(R.string.send_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(16.dp))
            NumericKeypad(
                onDigit = { onAmountInput(state.amountInput + it) },
                onBackspace = { onAmountInput(state.amountInput.dropLast(1)) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.height(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.send_money_cta))
                }
            }
        }
    }
}

@Composable
private fun NumericKeypad(onDigit: (String) -> Unit, onBackspace: () -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "⌫")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { if (key == "⌫") onBackspace() else onDigit(key) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
