package com.slcatwujian.lztools.tools.common

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SelectedImage(
    val uri: Uri,
    val name: String,
    val size: Long
)

data class ImagePickerState(
    val selectedImages: List<SelectedImage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ImagePickerViewModel : ViewModel() {
    private val _state = MutableStateFlow(ImagePickerState())
    val state: StateFlow<ImagePickerState> = _state.asStateFlow()

    fun addImages(images: List<SelectedImage>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                selectedImages = _state.value.selectedImages + images
            )
        }
    }

    fun removeImage(uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                selectedImages = _state.value.selectedImages.filter { it.uri != uri }
            )
        }
    }

    fun clearImages() {
        viewModelScope.launch {
            _state.value = _state.value.copy(selectedImages = emptyList())
        }
    }

    fun setLoading(isLoading: Boolean) {
        _state.value = _state.value.copy(isLoading = isLoading)
    }

    fun setError(error: String?) {
        _state.value = _state.value.copy(error = error)
    }
}