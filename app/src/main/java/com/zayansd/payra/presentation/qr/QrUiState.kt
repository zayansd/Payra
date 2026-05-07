package com.zayansd.payra.presentation.qr

import android.graphics.Bitmap
import com.zayansd.payra.domain.qr.model.MyQrData
import com.zayansd.payra.domain.qr.model.ScanResult

data class ScanQrUiState(
    val rawCode: String = "",
    val isLoading: Boolean = false,
    val scanResult: ScanResult? = null,
    val errorMessage: String? = null
)

data class MyQrUiState(
    val isLoading: Boolean = true,
    val qrData: MyQrData? = null,
    val qrBitmap: Bitmap? = null,
    val errorMessage: String? = null
)
