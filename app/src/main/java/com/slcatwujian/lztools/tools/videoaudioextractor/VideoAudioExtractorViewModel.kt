package com.slcatwujian.lztools.tools.videoaudioextractor

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExtractionProgress(
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val currentFileName: String = "",
    val progress: Double = 0.0
)

data class VideoAudioExtractorState(
    val selectedFormat: AudioFormat = AudioFormat.MP3,
    val isProcessing: Boolean = false,
    val extractionProgress: ExtractionProgress = ExtractionProgress(),
    val completedCount: Int = 0,
    val failedCount: Int = 0,
    val resultMessage: String = "",
    val error: String? = null
)

@UnstableApi
class VideoAudioExtractorViewModel : ViewModel() {
    private val _state = MutableStateFlow(VideoAudioExtractorState())
    val state: StateFlow<VideoAudioExtractorState> = _state.asStateFlow()

    fun setSelectedFormat(format: AudioFormat) {
        _state.value = _state.value.copy(selectedFormat = format)
    }

    fun startExtraction(
        context: Context,
        videos: List<SelectedVideo>
    ) {
        viewModelScope.launch {
            Log.d("VideoAudioExtractorViewModel", "开始提取 ${videos.size} 个视频")
            
            _state.value = _state.value.copy(
                isProcessing = true,
                completedCount = 0,
                failedCount = 0,
                resultMessage = "",
                error = null,
                extractionProgress = ExtractionProgress(
                    totalCount = videos.size
                )
            )

            var successCount = 0
            var failCount = 0

            for ((index, video) in videos.withIndex()) {
                Log.d("VideoAudioExtractorViewModel", "处理第${index + 1}个视频: ${video.name}")
                _state.value = _state.value.copy(
                    extractionProgress = _state.value.extractionProgress.copy(
                        currentIndex = index + 1,
                        currentFileName = video.name,
                        progress = 0.0
                    )
                )

                try {
                    val result = VideoAudioExtractor.extractAudio(
                        context = context,
                        videoUri = video.uri,
                        format = _state.value.selectedFormat,
                        onProgress = { progress ->
                            _state.value = _state.value.copy(
                                extractionProgress = _state.value.extractionProgress.copy(
                                    progress = progress
                                )
                            )
                        }
                    )

                    if (result.isSuccess) {
                        Log.d("VideoAudioExtractorViewModel", "视频 ${video.name} 提取成功")
                        successCount++
                    } else {
                        Log.e("VideoAudioExtractorViewModel", "视频 ${video.name} 提取失败: ${result.error}")
                        failCount++
                    }
                } catch (e: Exception) {
                    Log.e("VideoAudioExtractorViewModel", "视频 ${video.name} 提取异常: ${e.message}", e)
                    failCount++
                }

                _state.value = _state.value.copy(
                    completedCount = successCount,
                    failedCount = failCount
                )
            }

            val sharedPrefs = context.getSharedPreferences("lztools_settings", Context.MODE_PRIVATE)
            val outputDirectory = sharedPrefs.getString("output_directory", "Android/data/com.slcatwujian.lztools/files/Music/lztools/")
            
            val displayPath = if (outputDirectory?.startsWith("content://") == true) {
                "自定义目录"
            } else {
                outputDirectory ?: "默认目录"
            }

            _state.value = _state.value.copy(
                isProcessing = false,
                resultMessage = "提取完成！成功处理 $successCount/${videos.size} 个视频文件\n" +
                        "音频文件保存在：$displayPath",
                extractionProgress = ExtractionProgress()
            )
        }
    }

    fun clearResult() {
        _state.value = _state.value.copy(
            resultMessage = "",
            error = null,
            completedCount = 0,
            failedCount = 0
        )
    }
}