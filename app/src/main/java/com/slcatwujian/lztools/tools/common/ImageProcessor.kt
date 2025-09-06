package com.slcatwujian.lztools.tools.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.net.Uri
import android.os.Environment
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min

object ImageProcessor {

    suspend fun compressImage(
        context: Context,
        uri: Uri,
        quality: Float,
        maxWidth: Int,
        maxHeight: Int,
        onProgress: (Float) -> Unit = {}
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.1f)
            
            // 读取原图
            val inputStream = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            if (originalBitmap == null) {
                return@withContext Result.failure(Exception("无法解码图片"))
            }
            
            onProgress(0.3f)
            
            // 计算缩放比例
            val scale = calculateScale(originalBitmap.width, originalBitmap.height, maxWidth, maxHeight)
            val newWidth = (originalBitmap.width * scale).toInt()
            val newHeight = (originalBitmap.height * scale).toInt()
            
            onProgress(0.5f)
            
            // 缩放图片
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true)
            originalBitmap.recycle()
            
            onProgress(0.7f)
            
            // 保存压缩后的图片
            val outputUri = createOutputFile(context, "compressed_", ".jpg")
            val outputStream = context.contentResolver.openOutputStream(outputUri)
                ?: throw IOException("无法创建输出文件流")
            
            scaledBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                (quality * 100).toInt(),
                outputStream
            )
            
            outputStream.close()
            scaledBitmap.recycle()
            
            onProgress(1.0f)
            
            Result.success(outputUri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun convertImageFormat(
        context: Context,
        uri: Uri,
        format: Bitmap.CompressFormat,
        extension: String,
        onProgress: (Float) -> Unit = {}
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.2f)
            
            // 读取原图
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            if (bitmap == null) {
                return@withContext Result.failure(Exception("无法解码图片"))
            }
            
            onProgress(0.6f)
            
            // 如果转换为 JPEG，需要添加白色背景（因为 JPEG 不支持透明度）
            val finalBitmap = if (format == Bitmap.CompressFormat.JPEG && bitmap.hasAlpha()) {
                val jpegBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(jpegBitmap)
                canvas.drawColor(android.graphics.Color.WHITE)
                canvas.drawBitmap(bitmap, 0f, 0f, null)
                bitmap.recycle()
                jpegBitmap
            } else {
                bitmap
            }
            
            onProgress(0.8f)
            
            // 保存转换后的图片
            val outputUri = createOutputFile(context, "converted_", extension)
            val outputStream = context.contentResolver.openOutputStream(outputUri)
                ?: throw IOException("无法创建输出文件流")
            
            finalBitmap.compress(format, 95, outputStream)
            outputStream.close()
            finalBitmap.recycle()
            
            onProgress(1.0f)
            
            Result.success(outputUri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun calculateScale(width: Int, height: Int, maxWidth: Int, maxHeight: Int): Float {
        if (width <= maxWidth && height <= maxHeight) {
            return 1.0f
        }
        
        val scaleX = maxWidth.toFloat() / width
        val scaleY = maxHeight.toFloat() / height
        return min(scaleX, scaleY)
    }

    private fun createOutputFile(context: Context, prefix: String, extension: String): Uri {
        val sharedPrefs = context.getSharedPreferences("lztools_settings", Context.MODE_PRIVATE)
        val outputDirectory = sharedPrefs.getString("output_directory", getDefaultOutputDirectory())
        
        return if (outputDirectory != null && outputDirectory.startsWith("content://")) {
            // 使用用户选择的自定义目录
            val customDir = DocumentFile.fromTreeUri(context, Uri.parse(outputDirectory))
            val timestamp = System.currentTimeMillis()
            val fileName = "${prefix}${timestamp}${extension}"
            
            customDir?.createFile(getMimeType(extension), fileName)?.uri
                ?: throw IOException("无法在自定义目录中创建文件")
        } else {
            // 使用默认目录
            val picturesDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "lztools")
            if (!picturesDir.exists()) {
                picturesDir.mkdirs()
            }
            
            val timestamp = System.currentTimeMillis()
            File(picturesDir, "${prefix}${timestamp}${extension}").toUri()
        }
    }
    
    private fun getDefaultOutputDirectory(): String {
        return "Android/data/com.slcatwujian.lztools/files/Pictures/lztools/"
    }
    
    private fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            ".png" -> "image/png"
            ".webp" -> "image/webp"
            ".jpg", ".jpeg" -> "image/jpeg"
            else -> "image/jpeg"
        }
    }

    fun getImageFormatFromExtension(extension: String): Bitmap.CompressFormat {
        return when (extension.lowercase()) {
            "png" -> Bitmap.CompressFormat.PNG
            "webp" -> Bitmap.CompressFormat.WEBP_LOSSY
            else -> Bitmap.CompressFormat.JPEG
        }
    }
}