package com.zayansd.payra.presentation.payments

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
import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.model.PaymentItem
import com.zayansd.payra.domain.payments.model.PaymentStatus
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.absoluteValue

// ── Payments List Screen ───────────────────────────────────────────────────

@Composable
fun PaymentsScreen(
    state: PaymentsUiState,
    onSearchChanged: (String) -> Unit,
    onDirectionChanged: (PaymentDirection) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.payments_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChanged,
                label = { Text(stringResource(R.string.payments_search_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.selectedDirection == PaymentDirection.ALL,
                    onClick = { onDirectionChanged(PaymentDirection.ALL) },
                    label = { Text(stringResource(R.string.payments_filter_all)) }
                )
                FilterChip(
                    selected = state.selectedDirection == PaymentDirection.INCOMING,
                    onClick = { onDirectionChanged(PaymentDirection.INCOMING) },
                    label = { Text(stringResource(R.string.payments_filter_incoming)) }
                )
                FilterChip(
                    selected = state.selectedDirection == PaymentDirection.OUTGOING,
                    onClick = { onDirectionChanged(PaymentDirection.OUTGOING) },
                    label = { Text(stringResource(R.string.payments_filter_outgoing)) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            when {
                state.isLoading -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }

                state.errorMessage != null ->
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)

                state.items.isEmpty() ->
                    Text(stringResource(R.string.payments_empty))

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.items, key = { it.id }) { item ->
                        PaymentRow(item = item, onOpenDetails = onOpenDetails)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentRow(item: PaymentItem, onOpenDetails: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, fontWeight = FontWeight.SemiBold)
                Text(
                    "${item.category} • ${item.timeLabel}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    when (item.status) {
                        PaymentStatus.COMPLETED -> stringResource(R.string.payments_status_completed)
                        PaymentStatus.RECEIVED -> stringResource(R.string.payments_status_received)
                        PaymentStatus.PENDING -> stringResource(R.string.payments_status_pending)
                    },
                    style = MaterialTheme.typography.labelSmall
                )
                TextButton(onClick = { onOpenDetails(item.id) }) {
                    Text(stringResource(R.string.payments_view_details))
                }
            }
            val positive = item.amount >= 0
            Text(
                text = if (positive) "+${money(item.amount)}"
                else "-${money(item.amount.absoluteValue)}",
                fontWeight = FontWeight.SemiBold,
                color = if (positive) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ── Payment Details Screen ─────────────────────────────────────────────────

@Composable
fun PaymentDetailsScreen(state: PaymentDetailsUiState) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.payment_details_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            when {
                state.isLoading -> CircularProgressIndicator()
                state.errorMessage != null ->
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                state.details != null -> {
                    val d = state.details
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(d.merchantName, fontWeight = FontWeight.Bold)
                            Text(d.merchantLocation)
                            Text(d.dateTime)
                            Text(d.category)
                            Text(d.paymentMethodMasked)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${stringResource(R.string.payment_subtotal)} ${money(d.subtotal)}")
                            Text("${stringResource(R.string.payment_vat)} ${money(d.vat)}")
                            Text(
                                "${stringResource(R.string.payment_total)} ${money(d.totalAmount)}",
                                fontWeight = FontWeight.Bold
                            )
                            Text("${stringResource(R.string.payment_auth_code)} ${d.authorizationCode}")
                        }
                    }
                }
            }
        }
    }
}

private fun money(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)
