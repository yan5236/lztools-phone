package com.slcatwujian.lztools.tools.qrcode

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class QRCodeViewModel(private val context: Context) : ViewModel() {
    
    // 生成二维码的状态
    var generateState by mutableStateOf(GenerateState())
        private set
    
    // 识别二维码的状态
    var decodeState by mutableStateOf(DecodeState())
        private set
    
    // UI状态
    var uiState by mutableStateOf(UIState())
        private set
    
    // WiFi连接器
    private val wifiConnector = WiFiConnector(context)
    
    // WiFi连接状态
    var wifiConnectionStatus by mutableStateOf<WiFiConnectionStatus>(WiFiConnectionStatus.Idle)
        private set
    
    fun updateContent(content: String) {
        generateState = generateState.copy(
            content = content,
            validationResult = QRCodeGenerator.validateContent(content)
        )
        
        // 如果内容有效，自动生成二维码预览
        if (generateState.validationResult.first && content.isNotEmpty()) {
            generateQRCodePreview()
        } else {
            generateState = generateState.copy(generatedResult = null)
        }
    }
    
    fun updateSize(size: Int) {
        generateState = generateState.copy(size = size)
        if (generateState.content.isNotEmpty()) {
            generateQRCodePreview()
        }
    }
    
    fun updateColors(foreground: Int, background: Int) {
        generateState = generateState.copy(
            foregroundColor = foreground,
            backgroundColor = background
        )
        if (generateState.content.isNotEmpty()) {
            generateQRCodePreview()
        }
    }
    
    fun updateErrorCorrection(level: ErrorCorrectionLevel) {
        generateState = generateState.copy(errorCorrectionLevel = level)
        if (generateState.content.isNotEmpty()) {
            generateQRCodePreview()
        }
    }
    
    fun updateMargin(margin: Int) {
        generateState = generateState.copy(margin = margin)
        if (generateState.content.isNotEmpty()) {
            generateQRCodePreview()
        }
    }
    
    fun setLogo(logo: Bitmap?) {
        generateState = generateState.copy(logo = logo)
        if (generateState.content.isNotEmpty()) {
            generateQRCodePreview()
        }
    }
    
    fun setContentType(type: QRContentType) {
        generateState = generateState.copy(selectedContentType = type)
        // 如果内容为空，使用示例内容
        if (generateState.content.isEmpty()) {
            updateContent(type.example)
        }
    }
    
    private fun generateQRCodePreview() {
        viewModelScope.launch {
            generateState = generateState.copy(isGenerating = true)
            
            withContext(Dispatchers.Default) {
                val config = QRCodeConfig(
                    content = generateState.content,
                    size = generateState.size,
                    foregroundColor = generateState.foregroundColor,
                    backgroundColor = generateState.backgroundColor,
                    errorCorrectionLevel = generateState.errorCorrectionLevel,
                    margin = generateState.margin,
                    logo = generateState.logo,
                    logoSize = generateState.logoSize
                )
                
                val result = QRCodeGenerator.generateQRCode(config)
                
                withContext(Dispatchers.Main) {
                    generateState = generateState.copy(
                        generatedResult = result,
                        isGenerating = false
                    )
                }
            }
        }
    }
    
    fun saveQRCodeToGallery(onResult: (Boolean, String) -> Unit) {
        val result = generateState.generatedResult
        if (result == null) {
            onResult(false, "没有可保存的二维码")
            return
        }
        
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val filename = "QRCode_${System.currentTimeMillis()}.png"
                    
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        // Android 10+ 使用 MediaStore
                        val contentValues = ContentValues().apply {
                            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                        }
                        
                        val uri = context.contentResolver.insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            contentValues
                        )
                        
                        if (uri != null) {
                            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                                result.bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                            }
                            withContext(Dispatchers.Main) {
                                onResult(true, "二维码已保存到相册")
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                onResult(false, "保存失败")
                            }
                        }
                    } else {
                        // Android 9及以下版本
                        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                        val file = File(picturesDir, filename)
                        
                        FileOutputStream(file).use { outputStream ->
                            result.bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        }
                        
                        // 通知媒体扫描器
                        val mediaScanIntent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                        mediaScanIntent.data = Uri.fromFile(file)
                        context.sendBroadcast(mediaScanIntent)
                        
                        withContext(Dispatchers.Main) {
                            onResult(true, "二维码已保存到相册")
                        }
                    }
                } catch (e: IOException) {
                    withContext(Dispatchers.Main) {
                        onResult(false, "保存失败: ${e.message}")
                    }
                }
            }
        }
    }
    
    fun decodeImageFromUri(uri: Uri, onResult: (Result<QRDecodeResult>) -> Unit) {
        viewModelScope.launch {
            decodeState = decodeState.copy(isDecoding = true)
            
            withContext(Dispatchers.Default) {
                val result = QRCodeDecoder.decodeFromUri(context, uri)
                
                withContext(Dispatchers.Main) {
                    decodeState = decodeState.copy(
                        decodeResult = result.getOrNull(),
                        isDecoding = false
                    )
                    onResult(result)
                }
            }
        }
    }
    
    fun decodeImageFromBitmap(bitmap: Bitmap, onResult: (Result<QRDecodeResult>) -> Unit) {
        viewModelScope.launch {
            decodeState = decodeState.copy(isDecoding = true)
            
            withContext(Dispatchers.Default) {
                val result = QRCodeDecoder.decodeFromBitmap(bitmap)
                
                withContext(Dispatchers.Main) {
                    decodeState = decodeState.copy(
                        decodeResult = result.getOrNull(),
                        isDecoding = false
                    )
                    onResult(result)
                }
            }
        }
    }
    
    fun clearDecodeResult() {
        decodeState = decodeState.copy(decodeResult = null)
    }
    
    fun decodeFromCameraResult(content: String) {
        viewModelScope.launch {
            decodeState = decodeState.copy(isDecoding = true)
            
            withContext(Dispatchers.Default) {
                val contentType = QRCodeDecoder.detectContentType(content)
                val actions = QRCodeDecoder.createActions(content, contentType)
                val metadata = QRMetadata(
                    errorCorrectionLevel = "M",
                    version = null,
                    dataType = "QR_CODE",
                    length = content.length
                )
                
                val result = QRDecodeResult(
                    content = content,
                    contentType = contentType,
                    format = "QR_CODE",
                    actions = actions,
                    metadata = metadata
                )
                
                withContext(Dispatchers.Main) {
                    decodeState = decodeState.copy(
                        decodeResult = result,
                        isDecoding = false
                    )
                }
            }
        }
    }
    
    fun resetGenerator() {
        generateState = GenerateState()
    }
    
    fun createWiFiContent(ssid: String, password: String, security: String, hidden: Boolean) {
        val content = QRCodeGenerator.createWiFiQRContent(ssid, password, security, hidden)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.WIFI)
    }
    
    fun createVCardContent(name: String, org: String, phone: String, email: String, website: String) {
        val content = QRCodeGenerator.createVCardContent(name, org, phone, email, website)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.VCARD)
    }
    
    fun createSMSContent(phone: String, message: String) {
        val content = QRCodeGenerator.createSMSContent(phone, message)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.SMS)
    }
    
    fun createEmailContent(email: String, subject: String, body: String) {
        val content = QRCodeGenerator.createEmailContent(email, subject, body)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.EMAIL)
    }
    
    fun createPhoneContent(phoneNumber: String) {
        val content = QRCodeGenerator.createPhoneContent(phoneNumber)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.PHONE)
    }
    
    fun createLocationContent(latitude: Double, longitude: Double, label: String) {
        val content = QRCodeGenerator.createLocationContent(latitude, longitude, label)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.TEXT)
    }
    
    fun createAppDownloadContent(appName: String, androidUrl: String, iosUrl: String, description: String) {
        val content = QRCodeGenerator.createAppDownloadContent(appName, androidUrl, iosUrl, description)
        updateContent(content)
        generateState = generateState.copy(selectedContentType = QRContentType.TEXT)
    }
    
    fun createUrlContent(url: String) {
        updateContent(url)
        generateState = generateState.copy(selectedContentType = QRContentType.URL)
    }
    
    // WiFi连接相关方法
    fun connectToWiFi(wifiInfo: WiFiInfo) {
        viewModelScope.launch {
            wifiConnector.connectToWiFi(wifiInfo).collectLatest { status ->
                wifiConnectionStatus = status
            }
        }
    }
    
    fun getCurrentWiFiInfo(): WiFiConnectionInfo? {
        return wifiConnector.getCurrentWiFiInfo()
    }
    
    fun isConnectedToWiFi(ssid: String): Boolean {
        return wifiConnector.isConnectedToWiFi(ssid)
    }
    
    fun hasWiFiPermissions(): Boolean {
        return wifiConnector.hasRequiredPermissions()
    }
    
    fun getRequiredWiFiPermissions(): Array<String> {
        return wifiConnector.getRequiredPermissions()
    }
    
    fun resetWiFiConnectionStatus() {
        wifiConnectionStatus = WiFiConnectionStatus.Idle
    }
    
    fun disconnectWiFi() {
        wifiConnector.disconnect()
        wifiConnectionStatus = WiFiConnectionStatus.Disconnected
    }
    
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(QRCodeViewModel::class.java)) {
                return QRCodeViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class GenerateState(
    val content: String = "",
    val size: Int = 512,
    val foregroundColor: Int = Color.BLACK,
    val backgroundColor: Int = Color.WHITE,
    val errorCorrectionLevel: ErrorCorrectionLevel = ErrorCorrectionLevel.M,
    val margin: Int = 4,
    val logo: Bitmap? = null,
    val logoSize: Float = 0.2f,
    val selectedContentType: QRContentType = QRContentType.TEXT,
    val generatedResult: QRCodeResult? = null,
    val isGenerating: Boolean = false,
    val validationResult: Pair<Boolean, String> = true to "内容有效"
)

data class DecodeState(
    val decodeResult: QRDecodeResult? = null,
    val isDecoding: Boolean = false
)

data class UIState(
    val selectedTab: Int = 0,
    val showColorPicker: Boolean = false,
    val showAdvancedSettings: Boolean = false
)