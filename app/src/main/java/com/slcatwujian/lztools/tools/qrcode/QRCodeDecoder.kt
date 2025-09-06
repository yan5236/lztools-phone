package com.slcatwujian.lztools.tools.qrcode

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.io.InputStream

data class QRDecodeResult(
    val content: String,
    val contentType: QRContentType,
    val format: String,
    val actions: List<QRAction>,
    val metadata: QRMetadata
)

data class QRAction(
    val icon: String,
    val label: String,
    val action: () -> Unit
)

data class QRMetadata(
    val errorCorrectionLevel: String?,
    val version: String?,
    val dataType: String?,
    val length: Int
)

sealed class DecodeError {
    object NoQRCodeFound : DecodeError()
    object InvalidImage : DecodeError()
    object FileReadError : DecodeError()
    data class UnknownError(val message: String) : DecodeError()
}

object QRCodeDecoder {
    
    fun decodeFromBitmap(bitmap: Bitmap): Result<QRDecodeResult> {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            
            val reader = MultiFormatReader().apply {
                setHints(mapOf(
                    DecodeHintType.CHARACTER_SET to "UTF-8",
                    DecodeHintType.TRY_HARDER to true,
                    DecodeHintType.POSSIBLE_FORMATS to listOf(
                        com.google.zxing.BarcodeFormat.QR_CODE
                    )
                ))
            }
            
            val result = reader.decode(binaryBitmap)
            val content = result.text
            val contentType = detectContentType(content)
            val actions = createActions(content, contentType)
            
            val metadata = QRMetadata(
                errorCorrectionLevel = result.resultMetadata?.get(
                    com.google.zxing.ResultMetadataType.ERROR_CORRECTION_LEVEL
                )?.toString(),
                version = result.resultMetadata?.get(
                    com.google.zxing.ResultMetadataType.STRUCTURED_APPEND_SEQUENCE
                )?.toString(),
                dataType = result.barcodeFormat.toString(),
                length = content.length
            )
            
            Result.success(
                QRDecodeResult(
                    content = content,
                    contentType = contentType,
                    format = result.barcodeFormat.toString(),
                    actions = actions,
                    metadata = metadata
                )
            )
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun decodeFromUri(context: Context, uri: Uri): Result<QRDecodeResult> {
        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(Exception("无法打开文件"))
            
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                ?: return Result.failure(Exception("无法解析图片"))
            
            inputStream.close()
            decodeFromBitmap(bitmap)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun detectContentType(content: String): QRContentType {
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
    
    fun createActions(content: String, contentType: QRContentType): List<QRAction> {
        val actions = mutableListOf<QRAction>()
        
        // 基础操作 - 复制
        actions.add(
            QRAction(
                icon = "📋",
                label = "复制内容"
            ) { /* 将在UI层实现 */ }
        )
        
        // 根据内容类型添加特定操作
        when (contentType) {
            QRContentType.URL -> {
                actions.add(
                    QRAction(
                        icon = "🌐",
                        label = "打开链接"
                    ) { /* 将在UI层实现 */ }
                )
                actions.add(
                    QRAction(
                        icon = "📤",
                        label = "分享链接"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.EMAIL -> {
                actions.add(
                    QRAction(
                        icon = "✉️",
                        label = "发送邮件"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.PHONE -> {
                actions.add(
                    QRAction(
                        icon = "📞",
                        label = "拨打电话"
                    ) { /* 将在UI层实现 */ }
                )
                actions.add(
                    QRAction(
                        icon = "👤",
                        label = "添加联系人"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.SMS -> {
                actions.add(
                    QRAction(
                        icon = "💬",
                        label = "发送短信"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.WIFI -> {
                actions.add(
                    QRAction(
                        icon = "📶",
                        label = "连接WiFi"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.VCARD -> {
                actions.add(
                    QRAction(
                        icon = "👤",
                        label = "添加联系人"
                    ) { /* 将在UI层实现 */ }
                )
            }
            
            QRContentType.TEXT -> {
                actions.add(
                    QRAction(
                        icon = "📤",
                        label = "分享文本"
                    ) { /* 将在UI层实现 */ }
                )
            }
        }
        
        return actions
    }
    
    fun parseWiFiContent(content: String): WiFiInfo? {
        if (!content.startsWith("WIFI:")) return null
        
        return try {
            val params = content.substringAfter("WIFI:").substringBeforeLast(";;")
            val parts = params.split(";").associate { part ->
                val (key, value) = part.split(":", limit = 2)
                key to value
            }
            
            WiFiInfo(
                ssid = parts["S"] ?: "",
                password = parts["P"] ?: "",
                security = parts["T"] ?: "WPA",
                hidden = parts["H"]?.toBoolean() ?: false
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun parseVCardContent(content: String): VCardInfo? {
        if (!content.startsWith("BEGIN:VCARD")) return null
        
        return try {
            val lines = content.lines()
            val info = VCardInfo()
            
            lines.forEach { line ->
                when {
                    line.startsWith("FN:") -> info.name = line.substringAfter("FN:")
                    line.startsWith("ORG:") -> info.organization = line.substringAfter("ORG:")
                    line.startsWith("TEL:") -> info.phone = line.substringAfter("TEL:")
                    line.startsWith("EMAIL:") -> info.email = line.substringAfter("EMAIL:")
                    line.startsWith("URL:") -> info.website = line.substringAfter("URL:")
                }
            }
            
            info
        } catch (e: Exception) {
            null
        }
    }
    
    fun parseSMSContent(content: String): SMSInfo? {
        if (!content.startsWith("sms:")) return null
        
        return try {
            val uri = android.net.Uri.parse(content)
            SMSInfo(
                phoneNumber = uri.schemeSpecificPart.substringBefore("?"),
                message = uri.getQueryParameter("body") ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun formatContentForDisplay(content: String, contentType: QRContentType): String {
        return when (contentType) {
            QRContentType.WIFI -> {
                parseWiFiContent(content)?.let { wifi ->
                    "WiFi网络\n" +
                    "网络名称: ${wifi.ssid}\n" +
                    "安全类型: ${wifi.security}\n" +
                    "密码: ${if (wifi.password.isNotEmpty()) "•".repeat(wifi.password.length) else "无"}\n" +
                    "隐藏网络: ${if (wifi.hidden) "是" else "否"}"
                } ?: content
            }
            
            QRContentType.VCARD -> {
                parseVCardContent(content)?.let { vcard ->
                    buildString {
                        appendLine("联系人信息")
                        if (vcard.name.isNotEmpty()) appendLine("姓名: ${vcard.name}")
                        if (vcard.organization.isNotEmpty()) appendLine("公司: ${vcard.organization}")
                        if (vcard.phone.isNotEmpty()) appendLine("电话: ${vcard.phone}")
                        if (vcard.email.isNotEmpty()) appendLine("邮箱: ${vcard.email}")
                        if (vcard.website.isNotEmpty()) appendLine("网站: ${vcard.website}")
                    }.trim()
                } ?: content
            }
            
            QRContentType.SMS -> {
                parseSMSContent(content)?.let { sms ->
                    "短信内容\n" +
                    "收件人: ${sms.phoneNumber}\n" +
                    "内容: ${sms.message}"
                } ?: content
            }
            
            else -> content
        }
    }
}

data class WiFiInfo(
    val ssid: String = "",
    val password: String = "",
    val security: String = "WPA",
    val hidden: Boolean = false
)

data class VCardInfo(
    var name: String = "",
    var organization: String = "",
    var phone: String = "",
    var email: String = "",
    var website: String = ""
)

data class SMSInfo(
    val phoneNumber: String,
    val message: String
)