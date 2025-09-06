package com.slcatwujian.lztools.tools.ipquery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IpQueryState(
    val isLoading: Boolean = false,
    val ipInput: String = "",
    val ipInfo: IpInfo? = null,
    val error: String? = null,
    val isAutoDetecting: Boolean = false
)

class IpQueryViewModel : ViewModel() {
    private val ipQuery = IpQuery()
    
    private val _state = MutableStateFlow(IpQueryState())
    val state: StateFlow<IpQueryState> = _state.asStateFlow()
    
    fun updateIpInput(ip: String) {
        _state.value = _state.value.copy(
            ipInput = ip,
            error = null
        )
    }
    
    fun queryIP(ip: String = _state.value.ipInput) {
        if (ip.isBlank()) {
            _state.value = _state.value.copy(error = "请输入IP地址")
            return
        }
        
        if (!ipQuery.isValidIP(ip)) {
            _state.value = _state.value.copy(error = "无效的IP地址格式")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                ipInfo = null
            )
            
            ipQuery.queryIP(ip).fold(
                onSuccess = { info ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        ipInfo = info,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "查询失败"
                    )
                }
            )
        }
    }
    
    fun autoDetectCurrentIP() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isAutoDetecting = true,
                error = null
            )
            
            ipQuery.getCurrentIP().fold(
                onSuccess = { ip ->
                    _state.value = _state.value.copy(
                        ipInput = ip,
                        isAutoDetecting = false
                    )
                    queryIP(ip)
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isAutoDetecting = false,
                        error = exception.message ?: "无法获取当前IP地址"
                    )
                }
            )
        }
    }
    
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
    
    fun clearResults() {
        _state.value = _state.value.copy(
            ipInfo = null,
            error = null
        )
    }
}