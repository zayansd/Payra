package com.zayansd.payra.domain.transfer.usecase

import com.zayansd.payra.domain.transfer.model.TransferDraft
import com.zayansd.payra.domain.transfer.model.TransferResult
import com.zayansd.payra.domain.transfer.repository.TransferRepository
import javax.inject.Inject

class SendMoneyUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    suspend operator fun invoke(draft: TransferDraft): Result<TransferResult> = repository.sendMoney(draft)
}
