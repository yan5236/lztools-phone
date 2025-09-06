package com.slcatwujian.lztools.tools.videoaudioextractor

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SelectedVideo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val duration: Long = 0L
)

data class VideoPickerState(
    val selectedVideos: List<SelectedVideo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class VideoPickerViewModel : ViewModel() {
    private val _state = MutableStateFlow(VideoPickerState())
    val state: StateFlow<VideoPickerState> = _state.asStateFlow()

    fun addVideos(videos: List<SelectedVideo>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                selectedVideos = _state.value.selectedVideos + videos
            )
        }
    }

    fun removeVideo(uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                selectedVideos = _state.value.selectedVideos.filter { it.uri != uri }
            )
        }
    }

    fun clearVideos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(selectedVideos = emptyList())
        }
    }

    fun setLoading(isLoading: Boolean) {
        _state.value = _state.value.copy(isLoading = isLoading)
    }

    fun setError(error: String?) {
        _state.value = _state.value.copy(error = error)
    }
}