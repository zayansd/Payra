package com.zayansd.payra.domain.qr.usecase

import android.graphics.Bitmap
import com.zayansd.payra.domain.qr.repository.QrRepository
import javax.inject.Inject

class GenerateQrUseCase @Inject constructor(
    private val repository: QrRepository
) {
    suspend operator fun invoke(payload: String): Result<Bitmap> {
        return repository.generateQrBitmap(payload)
    }
}
