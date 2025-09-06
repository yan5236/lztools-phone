package com.slcatwujian.lztools.tools.qrcode

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions

object CameraScanner {
    
    fun createScanOptions(): ScanOptions {
        return ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("将二维码放入取景框内")
            setCameraId(0) // 使用后置摄像头
            setBeepEnabled(true)
            setBarcodeImageEnabled(true)
            setOrientationLocked(true)
        }
    }
    
    fun startScan(
        context: Context,
        scanLauncher: ActivityResultLauncher<ScanOptions>
    ) {
        val options = createScanOptions()
        scanLauncher.launch(options)
    }
    
    fun handleScanResult(
        result: ScanIntentResult,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (result.contents == null) {
            onError("取消扫描")
        } else {
            onSuccess(result.contents)
        }
    }
}