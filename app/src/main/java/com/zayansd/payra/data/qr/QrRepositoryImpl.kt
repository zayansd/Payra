package com.zayansd.payra.data.qr

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.zayansd.payra.domain.qr.model.MyQrData
import com.zayansd.payra.domain.qr.model.ScanResult
import com.zayansd.payra.domain.qr.repository.QrRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class QrRepositoryImpl @Inject constructor() : QrRepository {
    private val myQrFlow = MutableStateFlow(
        MyQrData(
            userName = "Julian Thorne",
            payraId = "8829-3310-XT",
            encodedPayload = "payra://pay?uid=8829-3310-XT",
            refreshInMinutes = 30
        )
    )

    override fun observeMyQr(): Flow<MyQrData> = myQrFlow.asStateFlow()

    override suspend fun generateQrBitmap(payload: String): Result<Bitmap> {
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(payload, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            Result.success(bitmap)
        } catch (e: WriterException) {
            Result.failure(e)
        }
    }

    override suspend fun parseScannedCode(rawCode: String): Result<ScanResult> {
        if (rawCode.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid QR code."))
        }
        
        // Parse Payra QR format: payra://pay?uid=USER_ID&amount=OPTIONAL_AMOUNT
        return if (rawCode.startsWith("payra://pay?")) {
            val params = rawCode.substringAfter("payra://pay?").split("&")
            val uidParam = params.find { it.startsWith("uid=") }?.substringAfter("uid=")
            val amountParam = params.find { it.startsWith("amount=") }?.substringAfter("amount=")
            
            if (uidParam != null) {
                Result.success(
                    ScanResult(
                        recipientName = "User $uidParam",
                        payraId = uidParam,
                        suggestedAmount = amountParam?.toDoubleOrNull()
                    )
                )
            } else {
                Result.failure(IllegalArgumentException("Invalid Payra QR format"))
            }
        } else {
            Result.failure(IllegalArgumentException("Unsupported QR format"))
        }
    }
}
