package com.slcatwujian.lztools.tools.videoaudioextractor

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume

enum class AudioFormat(val extension: String, val mimeType: String?) {
    MP3("mp3", null), // 让Transformer自动选择编码
    OGG("ogg", null),
    WAV("wav", null),
    AAC("aac", MimeTypes.AUDIO_AAC)
}

data class ExtractionResult(
    val isSuccess: Boolean,
    val outputPath: String? = null,
    val error: String? = null
)

@UnstableApi
object VideoAudioExtractor {
    
    private fun createOutputFile(context: Context, prefix: String, extension: String): Uri {
        val sharedPrefs = context.getSharedPreferences("lztools_settings", Context.MODE_PRIVATE)
        val outputDirectory = sharedPrefs.getString("output_directory", null)
        
        return if (outputDirectory != null && outputDirectory.startsWith("content://")) {
            // 使用用户选择的自定义目录
            val customDir = DocumentFile.fromTreeUri(context, Uri.parse(outputDirectory))
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "${prefix}${timestamp}.${extension}"
            
            customDir?.createFile(getAudioMimeType(extension), fileName)?.uri
                ?: throw Exception("无法在自定义目录中创建文件")
        } else {
            // 使用默认目录
            val musicDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "lztools")
            if (!musicDir.exists()) {
                musicDir.mkdirs()
            }
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "${prefix}${timestamp}.${extension}"
            File(musicDir, fileName).toUri()
        }
    }
    
    private fun getAudioMimeType(extension: String): String {
        return when (extension.lowercase()) {
            "mp3" -> "audio/mpeg"
            "aac" -> "audio/aac"
            "ogg" -> "audio/ogg"
            "wav" -> "audio/wav"
            else -> "audio/mpeg"
        }
    }
    
    
    suspend fun extractAudio(
        context: Context,
        videoUri: Uri,
        format: AudioFormat,
        onProgress: ((Double) -> Unit)? = null
    ): ExtractionResult = withContext(Dispatchers.Main) {
        try {
            Log.d("VideoAudioExtractor", "开始音频提取，URI: $videoUri, 格式: ${format.extension}")
            
            val outputUri = createOutputFile(context, "extracted_audio_", format.extension)
            Log.d("VideoAudioExtractor", "输出URI: $outputUri")
            
            // Media3 Transformer需要文件路径，所以我们需要处理content URI的情况
            val outputPath = if (outputUri.scheme == "content") {
                // 对于content URI，我们需要使用临时文件，然后复制到目标位置
                val tempDir = File(context.cacheDir, "temp_audio")
                if (!tempDir.exists()) tempDir.mkdirs()
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                File(tempDir, "temp_audio_$timestamp.${format.extension}").absolutePath
            } else {
                outputUri.path ?: throw Exception("无法获取输出文件路径")
            }
            
            val mediaItem = MediaItem.fromUri(videoUri)
            val editedMediaItem = EditedMediaItem.Builder(mediaItem)
                .setRemoveVideo(true)
                .build()
            
            Log.d("VideoAudioExtractor", "创建Transformer，音频MIME: ${format.mimeType}")
            
            val transformerBuilder = Transformer.Builder(context)
            format.mimeType?.let { 
                transformerBuilder.setAudioMimeType(it)
            }
            val transformer = transformerBuilder.build()
            
            suspendCancellableCoroutine { continuation ->
                var isCompleted = false
                val progressListener = object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        Log.d("VideoAudioExtractor", "转换完成")
                        if (!isCompleted) {
                            isCompleted = true
                            try {
                                // 如果使用了临时文件，需要复制到最终位置
                                if (outputUri.scheme == "content" && outputPath.contains("temp_audio")) {
                                    val tempFile = File(outputPath)
                                    if (tempFile.exists()) {
                                        val outputStream = context.contentResolver.openOutputStream(outputUri)
                                        if (outputStream != null) {
                                            tempFile.inputStream().use { input ->
                                                outputStream.use { output ->
                                                    input.copyTo(output)
                                                }
                                            }
                                            tempFile.delete()
                                            Log.d("VideoAudioExtractor", "文件已复制到最终位置: $outputUri")
                                        }
                                    }
                                }
                                continuation.resume(ExtractionResult(true, outputUri.toString()))
                            } catch (e: Exception) {
                                Log.e("VideoAudioExtractor", "复制文件失败: ${e.message}", e)
                                continuation.resume(ExtractionResult(false, error = "文件保存失败: ${e.message}"))
                            }
                        }
                    }
                    
                    override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                        Log.e("VideoAudioExtractor", "转换出错: ${exportException.message}", exportException)
                        if (!isCompleted) {
                            isCompleted = true
                            // 清理临时文件
                            if (outputUri.scheme == "content" && outputPath.contains("temp_audio")) {
                                try {
                                    File(outputPath).delete()
                                } catch (e: Exception) {
                                    Log.w("VideoAudioExtractor", "清理临时文件失败: ${e.message}")
                                }
                            }
                            continuation.resume(ExtractionResult(false, error = "提取失败: ${exportException.message}"))
                        }
                    }
                }
                
                transformer.addListener(progressListener)
                
                try {
                    Log.d("VideoAudioExtractor", "启动转换")
                    transformer.start(editedMediaItem, outputPath)
                    Log.d("VideoAudioExtractor", "转换已启动")
                } catch (e: Exception) {
                    Log.e("VideoAudioExtractor", "启动转换失败: ${e.message}", e)
                    if (!isCompleted) {
                        isCompleted = true
                        continuation.resume(ExtractionResult(false, error = "启动转换失败: ${e.message}"))
                        return@suspendCancellableCoroutine
                    }
                }
                
                // 启动进度监听
                val progressHandler = android.os.Handler(android.os.Looper.getMainLooper())
                val progressRunnable = object : Runnable {
                    override fun run() {
                        if (!isCompleted) {
                            try {
                                val progressHolder = ProgressHolder()
                                val state = transformer.getProgress(progressHolder)
                                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                                    onProgress?.invoke((progressHolder.progress * 100).toDouble())
                                }
                                if (state == Transformer.PROGRESS_STATE_AVAILABLE && !isCompleted) {
                                    progressHandler.postDelayed(this, 100) // 每100ms更新一次进度
                                }
                            } catch (e: Exception) {
                                // 忽略进度获取错误
                            }
                        }
                    }
                }
                progressHandler.post(progressRunnable)
                
                continuation.invokeOnCancellation {
                    progressHandler.removeCallbacks(progressRunnable)
                    try {
                        transformer.cancel()
                        // 清理临时文件
                        if (outputUri.scheme == "content" && outputPath.contains("temp_audio")) {
                            File(outputPath).delete()
                        }
                    } catch (e: Exception) {
                        Log.w("VideoAudioExtractor", "取消时清理失败: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            ExtractionResult(false, error = "提取过程中发生错误: ${e.message}")
        }
    }
}