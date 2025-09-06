package com.slcatwujian.lztools.tools.qrcode

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.min

data class QRCodeConfig(
    val content: String,
    val size: Int = 512,
    val foregroundColor: Int = Color.BLACK,
    val backgroundColor: Int = Color.WHITE,
    val errorCorrectionLevel: ErrorCorrectionLevel = ErrorCorrectionLevel.M,
    val margin: Int = 4,
    val logo: Bitmap? = null,
    val logoSize: Float = 0.2f // logo相对于二维码的大小比例
)

enum class QRContentType(val displayName: String, val example: String) {
    TEXT("纯文本", "Hello World!"),
    URL("网址链接", "https://www.example.com"),
    EMAIL("电子邮件", "mailto:example@email.com"),
    PHONE("电话号码", "tel:+86-138-0013-8000"),
    SMS("短信", "sms:+86-138-0013-8000?body=Hello"),
    WIFI("WiFi信息", "WIFI:T:WPA;S:网络名称;P:密码;H:false;;"),
    VCARD("联系人", """BEGIN:VCARD
VERSION:3.0
FN:张三
ORG:公司名称
TEL:+86-138-0013-8000
EMAIL:zhangsan@example.com
END:VCARD""")
}

enum class QRTemplate(val displayName: String) {
    URL("网址链接"),
    WIFI("WiFi网络"),
    VCARD("联系人"),
    SMS("短信"),
    EMAIL("电子邮件"),
    PHONE("电话号码"),
    LOCATION("地理位置"),
    APP_DOWNLOAD("应用下载")
}

data class QRCodeResult(
    val bitmap: Bitmap,
    val config: QRCodeConfig,
    val contentType: QRContentType,
    val estimatedSize: String
)

object QRCodeGenerator {
    
    fun generateQRCode(config: QRCodeConfig): QRCodeResult? {
        try {
            if (config.content.isBlank()) return null
            
            val hints = hashMapOf<EncodeHintType, Any>().apply {
                put(EncodeHintType.ERROR_CORRECTION, config.errorCorrectionLevel)
                put(EncodeHintType.MARGIN, config.margin)
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
            }
            
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(
                config.content,
                BarcodeFormat.QR_CODE,
                config.size,
                config.size,
                hints
            )
            
            val bitmap = createBitmap(bitMatrix, config)
            val finalBitmap = if (config.logo != null) {
                addLogoToBitmap(bitmap, config.logo, config.logoSize)
            } else {
                bitmap
            }
            
            return QRCodeResult(
                bitmap = finalBitmap,
                config = config,
                contentType = detectContentType(config.content),
                estimatedSize = estimateBitmapSize(finalBitmap)
            )
            
        } catch (e: WriterException) {
            e.printStackTrace()
            return null
        }
    }
    
    private fun createBitmap(bitMatrix: BitMatrix, config: QRCodeConfig): Bitmap {
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x, y,
                    if (bitMatrix[x, y]) config.foregroundColor else config.backgroundColor
                )
            }
        }
        
        return bitmap
    }
    
    private fun addLogoToBitmap(qrBitmap: Bitmap, logo: Bitmap, logoSizeRatio: Float): Bitmap {
        val qrSize = qrBitmap.width
        val logoSize = (qrSize * logoSizeRatio).toInt()
        
        // 缩放logo
        val scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true)
        
        // 创建新的bitmap
        val result = Bitmap.createBitmap(qrSize, qrSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        
        // 绘制二维码
        canvas.drawBitmap(qrBitmap, 0f, 0f, null)
        
        // 在中心位置绘制白色背景
        val logoBackgroundSize = (logoSize * 1.1f).toInt()
        val backgroundLeft = (qrSize - logoBackgroundSize) / 2f
        val backgroundTop = (qrSize - logoBackgroundSize) / 2f
        
        val backgroundPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        
        canvas.drawRect(
            backgroundLeft,
            backgroundTop,
            backgroundLeft + logoBackgroundSize,
            backgroundTop + logoBackgroundSize,
            backgroundPaint
        )
        
        // 在中心位置绘制logo
        val logoLeft = (qrSize - logoSize) / 2f
        val logoTop = (qrSize - logoSize) / 2f
        canvas.drawBitmap(scaledLogo, logoLeft, logoTop, null)
        
        return result
    }
    
    private fun detectContentType(content: String): QRContentType {
        return when {
            content.startsWith("http://") || content.startsWith("https://") -> QRContentType.URL
            content.startsWith("mailto:") -> QRContentType.EMAIL
            content.startsWith("tel:") -> QRContentType.PHONE
            content.startsWith("sms:") -> QRContentType.SMS
            content.startsWith("WIFI:") -> QRContentType.WIFI
            content.startsWith("BEGIN:VCARD") -> QRContentType.VCARD
            else -> QRContentType.TEXT
        }
    }
    
    private fun estimateBitmapSize(bitmap: Bitmap): String {
        val bytes = bitmap.byteCount
        return when {
            bytes < 1024 -> "${bytes}B"
            bytes < 1024 * 1024 -> "${bytes / 1024}KB"
            else -> "${"%.1f".format(bytes / 1024f / 1024f)}MB"
        }
    }
    
    fun getErrorCorrectionLevels(): List<Pair<ErrorCorrectionLevel, String>> {
        return listOf(
            ErrorCorrectionLevel.L to "L - 低 (~7%)",
            ErrorCorrectionLevel.M to "M - 中 (~15%)",
            ErrorCorrectionLevel.Q to "Q - 较高 (~25%)",
            ErrorCorrectionLevel.H to "H - 高 (~30%)"
        )
    }
    
    fun getPresetSizes(): List<Pair<Int, String>> {
        return listOf(
            128 to "128×128 (小)",
            256 to "256×256 (中)",
            512 to "512×512 (大)",
            768 to "768×768 (较大)",
            1024 to "1024×1024 (超大)"
        )
    }
    
    fun createWiFiQRContent(
        networkName: String,
        password: String,
        security: String = "WPA",
        hidden: Boolean = false
    ): String {
        return "WIFI:T:$security;S:$networkName;P:$password;H:$hidden;;"
    }
    
    fun createVCardContent(
        name: String,
        organization: String = "",
        phone: String = "",
        email: String = "",
        website: String = ""
    ): String {
        return buildString {
            appendLine("BEGIN:VCARD")
            appendLine("VERSION:3.0")
            appendLine("FN:$name")
            if (organization.isNotEmpty()) appendLine("ORG:$organization")
            if (phone.isNotEmpty()) appendLine("TEL:$phone")
            if (email.isNotEmpty()) appendLine("EMAIL:$email")
            if (website.isNotEmpty()) appendLine("URL:$website")
            append("END:VCARD")
        }
    }
    
    fun createSMSContent(phoneNumber: String, message: String): String {
        return "sms:$phoneNumber?body=$message"
    }
    
    fun createEmailContent(email: String, subject: String = "", body: String = ""): String {
        return buildString {
            append("mailto:$email")
            val params = mutableListOf<String>()
            if (subject.isNotEmpty()) params.add("subject=$subject")
            if (body.isNotEmpty()) params.add("body=$body")
            if (params.isNotEmpty()) {
                append("?")
                append(params.joinToString("&"))
            }
        }
    }
    
    fun createPhoneContent(phoneNumber: String): String {
        return "tel:$phoneNumber"
    }
    
    fun createLocationContent(latitude: Double, longitude: Double, label: String = ""): String {
        return if (label.isNotEmpty()) {
            "geo:$latitude,$longitude?q=$latitude,$longitude($label)"
        } else {
            "geo:$latitude,$longitude"
        }
    }
    
    fun createAppDownloadContent(
        appName: String,
        androidUrl: String = "",
        iosUrl: String = "",
        description: String = ""
    ): String {
        return buildString {
            appendLine("应用下载: $appName")
            if (description.isNotEmpty()) {
                appendLine("描述: $description")
            }
            if (androidUrl.isNotEmpty()) {
                appendLine("Android: $androidUrl")
            }
            if (iosUrl.isNotEmpty()) {
                appendLine("iOS: $iosUrl")
            }
        }.trim()
    }
    
    fun validateContent(content: String, maxLength: Int = 4296): Pair<Boolean, String> {
        return when {
            content.isBlank() -> false to "内容不能为空"
            content.length > maxLength -> false to "内容长度超出限制 (${content.length}/$maxLength)"
            else -> true to "内容有效"
        }
    }
}