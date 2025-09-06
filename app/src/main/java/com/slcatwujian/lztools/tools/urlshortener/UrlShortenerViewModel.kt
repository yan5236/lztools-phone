package com.slcatwujian.lztools.tools.urlshortener

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class UrlShortenerState(
    val urlInput: String = "",
    val selectedServiceId: String = "yuanmeng",
    val isLoading: Boolean = false,
    val lastResult: ShortenResult? = null,
    val error: String? = null,
    val history: List<ShortenResult> = emptyList()
)

class UrlShortenerViewModel(context: Context) : ViewModel() {
    private val urlShortener = UrlShortener()
    private val json = Json { ignoreUnknownKeys = true }
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("url_shortener_history", Context.MODE_PRIVATE)
    
    private val _state = MutableStateFlow(UrlShortenerState())
    val state: StateFlow<UrlShortenerState> = _state.asStateFlow()

    init {
        loadHistory()
    }

    fun updateUrlInput(url: String) {
        _state.value = _state.value.copy(urlInput = url, error = null)
    }

    fun updateSelectedService(serviceId: String) {
        _state.value = _state.value.copy(selectedServiceId = serviceId)
    }

    fun shortenUrl() {
        val currentState = _state.value
        if (currentState.urlInput.isBlank() || currentState.isLoading) return

        viewModelScope.launch {
            _state.value = currentState.copy(isLoading = true, error = null)

            urlShortener.shortenUrl(currentState.urlInput, currentState.selectedServiceId)
                .onSuccess { result ->
                    val updatedHistory = (listOf(result) + _state.value.history).take(10)
                    _state.value = _state.value.copy(
                        isLoading = false,
                        lastResult = result,
                        history = updatedHistory
                    )
                    saveHistory()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "生成短链接时发生未知错误"
                    )
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearInput() {
        _state.value = _state.value.copy(urlInput = "", lastResult = null, error = null)
    }

    fun deleteHistoryItem(result: ShortenResult) {
        val updatedHistory = _state.value.history.toMutableList()
        updatedHistory.remove(result)
        _state.value = _state.value.copy(history = updatedHistory)
        saveHistory()
    }

    fun clearHistory() {
        _state.value = _state.value.copy(history = emptyList())
        saveHistory()
    }

    private fun loadHistory() {
        try {
            val historyJson = sharedPreferences.getString("history", null)
            if (!historyJson.isNullOrEmpty()) {
                val history = json.decodeFromString<List<ShortenResult>>(historyJson)
                _state.value = _state.value.copy(history = history)
            }
        } catch (e: Exception) {
            // 如果解析失败，清空历史记录
            sharedPreferences.edit().remove("history").apply()
        }
    }

    private fun saveHistory() {
        try {
            val historyJson = json.encodeToString(_state.value.history)
            sharedPreferences.edit().putString("history", historyJson).apply()
        } catch (e: Exception) {
            // 保存失败时不做处理
        }
    }

    fun getServiceById(serviceId: String): ShortenerService? {
        return urlShortener.shortenerServices.find { it.id == serviceId }
    }
}