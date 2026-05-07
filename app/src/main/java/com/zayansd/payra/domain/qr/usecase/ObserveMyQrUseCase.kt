package com.zayansd.payra.domain.qr.usecase

import com.zayansd.payra.domain.qr.model.MyQrData
import com.zayansd.payra.domain.qr.repository.QrRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMyQrUseCase @Inject constructor(
    private val repository: QrRepository
) {
    operator fun invoke(): Flow<MyQrData> = repository.observeMyQr()
}
