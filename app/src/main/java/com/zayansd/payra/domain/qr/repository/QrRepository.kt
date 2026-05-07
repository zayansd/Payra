package com.zayansd.payra.domain.qr.repository

import android.graphics.Bitmap
import com.zayansd.payra.domain.qr.model.MyQrData
import com.zayansd.payra.domain.qr.model.ScanResult
import kotlinx.coroutines.flow.Flow

interface QrRepository {
    fun observeMyQr(): Flow<MyQrData>
    suspend fun generateQrBitmap(payload: String): Result<Bitmap>
    suspend fun parseScannedCode(rawCode: String): Result<ScanResult>
}
