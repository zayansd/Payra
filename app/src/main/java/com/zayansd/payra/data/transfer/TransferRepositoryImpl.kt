package com.zayansd.payra.data.transfer

import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.model.TransferDraft
import com.zayansd.payra.domain.transfer.model.TransferResult
import com.zayansd.payra.domain.transfer.repository.TransferRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TransferRepositoryImpl @Inject constructor() : TransferRepository {
    private val recipients = listOf(
        Recipient("r1", "Abigail Thorne", "@abithorne"),
        Recipient("r2", "Benjamin Miller", "+1 (555) 098-1234"),
        Recipient("r3", "Caleb Foster", "@cfoster_dev"),
        Recipient("r4", "Diana Starling", "@diana"),
        Recipient("r5", "Julian Walters", "@julian_w")
    )

    private val recipientsFlow = MutableStateFlow(recipients)

    override fun observeRecipients(): Flow<List<Recipient>> = recipientsFlow.asStateFlow()

    override suspend fun searchRecipients(query: String): List<Recipient> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return recipients
        return recipients.filter {
            it.name.lowercase().contains(q) || it.handle.lowercase().contains(q)
        }
    }

    override suspend fun sendMoney(draft: TransferDraft): Result<TransferResult> {
        if (draft.amount <= 0.0) return Result.failure(IllegalArgumentException("Amount must be greater than 0."))
        val ts = SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault()).format(Date())
        return Result.success(
            TransferResult(
                transactionId = "PAY-${UUID.randomUUID().toString().take(8).uppercase()}",
                recipientName = draft.recipient.name,
                amount = draft.amount,
                timestamp = ts
            )
        )
    }
}
