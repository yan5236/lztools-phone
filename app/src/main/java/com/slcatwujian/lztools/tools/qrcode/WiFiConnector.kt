package com.slcatwujian.lztools.tools.qrcode

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

sealed class WiFiConnectionStatus {
    object Idle : WiFiConnectionStatus()
    object Connecting : WiFiConnectionStatus()
    object Connected : WiFiConnectionStatus()
    data class Failed(val message: String) : WiFiConnectionStatus()
    object Disconnected : WiFiConnectionStatus()
}

data class WiFiConnectionInfo(
    val ssid: String,
    val isConnected: Boolean,
    val signalStrength: Int = 0,
    val frequency: Int = 0,
    val linkSpeed: Int = 0
)

class WiFiConnector(private val context: Context) {
    
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    
    /**
     * 连接WiFi网络
     */
    fun connectToWiFi(wifiInfo: WiFiInfo): Flow<WiFiConnectionStatus> = callbackFlow {
        trySend(WiFiConnectionStatus.Connecting)
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                connectWiFiApi29Plus(wifiInfo).collect { status ->
                    trySend(status)
                }
            } else {
                @Suppress("DEPRECATION")
                connectWiFiLegacy(wifiInfo).collect { status ->
                    trySend(status)
                }
            }
        } catch (e: Exception) {
            trySend(WiFiConnectionStatus.Failed("连接失败: ${e.message}"))
        }
        
        awaitClose { }
    }.distinctUntilChanged()
    
    /**
     * Android 10+ (API 29+) 连接方式
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun connectWiFiApi29Plus(wifiInfo: WiFiInfo): Flow<WiFiConnectionStatus> = callbackFlow {
        val specifier = WifiNetworkSpecifier.Builder()
            .setSsid(wifiInfo.ssid)
            .apply {
                when (wifiInfo.security.uppercase()) {
                    "WPA", "WPA2", "WPA3" -> setWpa2Passphrase(wifiInfo.password)
                    "WEP" -> setWpa2Passphrase(wifiInfo.password) // WEP 也使用相同方法
                    "NOPASS", "NONE" -> {
                        // 开放网络，无需密码
                    }
                }
            }
            .build()
        
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .setNetworkSpecifier(specifier)
            .build()
        
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(WiFiConnectionStatus.Connected)
            }
            
            override fun onUnavailable() {
                trySend(WiFiConnectionStatus.Failed("网络不可用"))
            }
            
            override fun onLost(network: Network) {
                trySend(WiFiConnectionStatus.Disconnected)
            }
        }
        
        connectivityManager.requestNetwork(request, networkCallback)
        
        awaitClose {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        }
    }
    
    /**
     * Android 9及以下版本的连接方式（已弃用但仍可用）
     */
    @Suppress("DEPRECATION")
    private fun connectWiFiLegacy(wifiInfo: WiFiInfo): Flow<WiFiConnectionStatus> = callbackFlow {
        if (!wifiManager.isWifiEnabled) {
            wifiManager.isWifiEnabled = true
        }
        
        val wifiConfig = WifiConfiguration().apply {
            SSID = "\"${wifiInfo.ssid}\""
            
            when (wifiInfo.security.uppercase()) {
                "WPA", "WPA2" -> {
                    preSharedKey = "\"${wifiInfo.password}\""
                    allowedProtocols.set(WifiConfiguration.Protocol.RSN)
                    allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK)
                    allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP)
                    allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP)
                }
                "WEP" -> {
                    wepKeys[0] = "\"${wifiInfo.password}\""
                    wepTxKeyIndex = 0
                    allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
                    allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40)
                }
                "NOPASS", "NONE" -> {
                    allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
                }
            }
            
            if (wifiInfo.hidden) {
                hiddenSSID = true
            }
        }
        
        val networkId = wifiManager.addNetwork(wifiConfig)
        if (networkId != -1) {
            wifiManager.disconnect()
            wifiManager.enableNetwork(networkId, true)
            wifiManager.reconnect()
            
            // 检查连接状态
            kotlinx.coroutines.delay(3000) // 等待3秒让WiFi连接
            
            if (isConnectedToWiFi(wifiInfo.ssid)) {
                trySend(WiFiConnectionStatus.Connected)
            } else {
                trySend(WiFiConnectionStatus.Failed("连接超时或密码错误"))
            }
        } else {
            trySend(WiFiConnectionStatus.Failed("无法添加网络配置"))
        }
        
        awaitClose { }
    }
    
    /**
     * 获取当前WiFi连接信息
     */
    @Suppress("DEPRECATION")
    fun getCurrentWiFiInfo(): WiFiConnectionInfo? {
        if (!wifiManager.isWifiEnabled) return null
        
        val wifiInfo = wifiManager.connectionInfo ?: return null
        val ssid = wifiInfo.ssid?.removeSurrounding("\"") ?: return null
        
        return WiFiConnectionInfo(
            ssid = ssid,
            isConnected = true,
            signalStrength = WifiManager.calculateSignalLevel(wifiInfo.rssi, 5),
            frequency = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) wifiInfo.frequency else 0,
            linkSpeed = wifiInfo.linkSpeed
        )
    }
    
    /**
     * 检查是否已连接到指定WiFi
     */
    fun isConnectedToWiFi(ssid: String): Boolean {
        val currentInfo = getCurrentWiFiInfo()
        return currentInfo?.ssid == ssid && currentInfo.isConnected
    }
    
    /**
     * 获取WiFi信号强度描述
     */
    fun getSignalStrengthDescription(level: Int): String {
        return when (level) {
            4 -> "优秀"
            3 -> "良好"
            2 -> "一般"
            1 -> "较弱"
            0 -> "很弱"
            else -> "未知"
        }
    }
    
    /**
     * 检查是否有必要的权限
     */
    fun hasRequiredPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == 
                android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    
    /**
     * 获取所需权限列表
     */
    fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            emptyArray()
        }
    }
    
    /**
     * 断开当前WiFi连接
     */
    fun disconnect() {
        if (wifiManager.isWifiEnabled) {
            wifiManager.disconnect()
        }
    }
    
    /**
     * 格式化安全类型显示
     */
    fun formatSecurityType(security: String): String {
        return when (security.uppercase()) {
            "WPA" -> "WPA"
            "WPA2" -> "WPA2"
            "WPA3" -> "WPA3" 
            "WEP" -> "WEP (不安全)"
            "NOPASS", "NONE" -> "开放网络"
            else -> security
        }
    }
}