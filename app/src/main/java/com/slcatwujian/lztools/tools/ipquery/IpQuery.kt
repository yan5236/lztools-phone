package com.slcatwujian.lztools.tools.ipquery

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlin.random.Random
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class IpInfo(
    val ip: String,
    val countryName: String,
    val region: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val countryCode: String,
    val org: String,
    val asn: String
)

data class IpGeoService(
    val url: String,
    val name: String,
    val buildUrl: (String) -> String,
    val formatter: (JsonElement, String) -> IpInfo
)

class IpQuery {
    private val maxRetries = 3
    private val json = Json { ignoreUnknownKeys = true }
    
    private val ipGeoServices = listOf(
        IpGeoService(
            url = "https://realip.cc/",
            name = "realip.cc",
            buildUrl = { ip -> "https://realip.cc/$ip" },
            formatter = { data, clientIP ->
                val obj = data.jsonObject
                IpInfo(
                    ip = clientIP,
                    countryName = obj["country"]?.jsonPrimitive?.content ?: "",
                    region = obj["province"]?.jsonPrimitive?.content ?: "",
                    city = obj["city"]?.jsonPrimitive?.content ?: "",
                    latitude = obj["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    longitude = obj["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    timezone = obj["time_zone"]?.jsonPrimitive?.content ?: "",
                    countryCode = obj["iso_code"]?.jsonPrimitive?.content ?: "",
                    org = obj["isp"]?.jsonPrimitive?.content ?: "",
                    asn = obj["network"]?.jsonPrimitive?.content ?: ""
                )
            }
        ),
        IpGeoService(
            url = "https://api.ip.sb/geoip/",
            name = "ip.sb",
            buildUrl = { ip -> "https://api.ip.sb/geoip/$ip" },
            formatter = { data, clientIP ->
                val obj = data.jsonObject
                IpInfo(
                    ip = clientIP,
                    countryName = obj["country"]?.jsonPrimitive?.content ?: "",
                    region = obj["region"]?.jsonPrimitive?.content ?: "",
                    city = obj["city"]?.jsonPrimitive?.content ?: "",
                    latitude = obj["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    longitude = obj["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    timezone = obj["timezone"]?.jsonPrimitive?.content ?: "",
                    countryCode = obj["country_code"]?.jsonPrimitive?.content ?: "",
                    org = obj["organization"]?.jsonPrimitive?.content ?: obj["isp"]?.jsonPrimitive?.content ?: "",
                    asn = obj["asn"]?.jsonPrimitive?.content?.let { "AS$it" } ?: ""
                )
            }
        ),
        IpGeoService(
            url = "https://ipapi.co/json/",
            name = "ipapi.co",
            buildUrl = { ip -> "https://ipapi.co/$ip/json/" },
            formatter = { data, clientIP ->
                val obj = data.jsonObject
                IpInfo(
                    ip = clientIP,
                    countryName = obj["country_name"]?.jsonPrimitive?.content ?: "",
                    region = obj["region"]?.jsonPrimitive?.content ?: "",
                    city = obj["city"]?.jsonPrimitive?.content ?: "",
                    latitude = obj["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    longitude = obj["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    timezone = obj["timezone"]?.jsonPrimitive?.content ?: "",
                    countryCode = obj["country_code"]?.jsonPrimitive?.content ?: "",
                    org = obj["org"]?.jsonPrimitive?.content ?: "",
                    asn = obj["asn"]?.jsonPrimitive?.content ?: ""
                )
            }
        ),
        IpGeoService(
            url = "https://freeipapi.com/api/json",
            name = "freeipapi.com",
            buildUrl = { ip -> "https://freeipapi.com/api/json/$ip" },
            formatter = { data, clientIP ->
                val obj = data.jsonObject
                IpInfo(
                    ip = clientIP,
                    countryName = obj["countryName"]?.jsonPrimitive?.content ?: "",
                    region = obj["regionName"]?.jsonPrimitive?.content ?: "",
                    city = obj["cityName"]?.jsonPrimitive?.content ?: "",
                    latitude = obj["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    longitude = obj["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    timezone = obj["timeZone"]?.jsonPrimitive?.content ?: "",
                    countryCode = obj["countryCode"]?.jsonPrimitive?.content ?: "",
                    org = "Unknown",
                    asn = ""
                )
            }
        ),
        IpGeoService(
            url = "https://ipwhois.app/json/",
            name = "ipwhois.app",
            buildUrl = { ip -> "https://ipwhois.app/json/$ip" },
            formatter = { data, clientIP ->
                val obj = data.jsonObject
                IpInfo(
                    ip = clientIP,
                    countryName = obj["country"]?.jsonPrimitive?.content ?: "",
                    region = obj["region"]?.jsonPrimitive?.content ?: "",
                    city = obj["city"]?.jsonPrimitive?.content ?: "",
                    latitude = obj["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    longitude = obj["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                    timezone = obj["timezone"]?.jsonPrimitive?.content ?: "",
                    countryCode = obj["country_code"]?.jsonPrimitive?.content ?: "",
                    org = obj["org"]?.jsonPrimitive?.content ?: obj["isp"]?.jsonPrimitive?.content ?: "",
                    asn = obj["asn"]?.jsonPrimitive?.content ?: ""
                )
            }
        )
    )
    
    fun isValidIP(ip: String): Boolean {
        if (ip.isBlank()) return false
        
        // IPv4 正则表达式
        val ipv4Regex = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")
        // IPv6 正则表达式（简化版）
        val ipv6Regex = Regex("^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::1$|^::$")
        
        if (ipv4Regex.matches(ip)) {
            val parts = ip.split(".").map { it.toIntOrNull() }
            return parts.all { it != null && it in 0..255 }
        }
        
        return ipv6Regex.matches(ip)
    }
    
    fun isLocalIP(ip: String): Boolean {
        if (ip.isBlank()) return true
        
        // IPv6 localhost
        if (ip == "::1" || ip == "::ffff:127.0.0.1") return true
        
        // IPv4 localhost and private networks
        if (ip.startsWith("127.") || 
            ip.startsWith("192.168.") || 
            ip.startsWith("10.") ||
            (ip.startsWith("172.") && ip.split(".").getOrNull(1)?.toIntOrNull()?.let { it in 16..31 } == true)) {
            return true
        }
        
        return false
    }
    
    fun isPublicIP(ip: String): Boolean {
        if (!isValidIP(ip) || isLocalIP(ip)) return false
        
        val parts = ip.split(".").mapNotNull { it.toIntOrNull() }
        if (parts.size != 4) return true // IPv6 暂时认为是公网IP
        
        // 排除更多私有和保留IP段
        return !(
            // 私有网络
            (parts[0] == 10) ||
            (parts[0] == 172 && parts[1] in 16..31) ||
            (parts[0] == 192 && parts[1] == 168) ||
            // 回环地址
            (parts[0] == 127) ||
            // 链路本地地址
            (parts[0] == 169 && parts[1] == 254) ||
            // 组播地址
            (parts[0] in 224..239) ||
            // 保留地址
            (parts[0] >= 240)
        )
    }
    
    private fun createFallbackResponse(clientIP: String): IpInfo {
        return IpInfo(
            ip = clientIP,
            countryName = if (isLocalIP(clientIP)) "本地环境" else "未知",
            region = if (isLocalIP(clientIP)) "本地" else "未知",
            city = if (isLocalIP(clientIP)) "本地" else "未知",
            latitude = 0.0,
            longitude = 0.0,
            timezone = if (isLocalIP(clientIP)) "Asia/Shanghai" else "UTC",
            countryCode = if (isLocalIP(clientIP)) "LOCAL" else "",
            org = if (isLocalIP(clientIP)) "本地开发环境" else "无法获取地理位置信息",
            asn = ""
        )
    }
    
    suspend fun queryIP(ip: String): Result<IpInfo> = withContext(Dispatchers.IO) {
        if (!isValidIP(ip)) {
            return@withContext Result.failure(Exception("无效的IP地址格式"))
        }
        
        if (isLocalIP(ip)) {
            return@withContext Result.success(createFallbackResponse(ip))
        }
        
        val shuffledServices = ipGeoServices.shuffled()
        var lastError: Exception? = null
        
        repeat(maxRetries) { attempt ->
            val serviceIndex = attempt % shuffledServices.size
            val service = shuffledServices[serviceIndex]
            
            try {
                val url = URL(service.buildUrl(ip))
                val connection = url.openConnection() as HttpURLConnection
                
                connection.apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                    connectTimeout = 10000
                    readTimeout = 10000
                }
                
                if (connection.responseCode == 200) {
                    val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                        it.readText()
                    }
                    
                    val jsonElement = json.parseToJsonElement(response)
                    val ipInfo = service.formatter(jsonElement, ip)
                    
                    return@withContext Result.success(ipInfo)
                } else {
                    throw Exception("HTTP ${connection.responseCode}: ${connection.responseMessage}")
                }
            } catch (e: Exception) {
                lastError = e
                if (attempt < maxRetries - 1) {
                    delay(1000)
                }
            }
        }
        
        // 所有尝试都失败，返回基本信息
        Result.success(createFallbackResponse(ip))
    }
    
    suspend fun getCurrentIP(): Result<String> = withContext(Dispatchers.IO) {
        val services = listOf(
            "https://api.ipify.org",
            "https://ipinfo.io/ip",
            "https://icanhazip.com"
        ).shuffled()
        
        var lastError: Exception? = null
        
        services.forEach { serviceUrl ->
            try {
                val url = URL(serviceUrl)
                val connection = url.openConnection() as HttpURLConnection
                
                connection.apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                
                if (connection.responseCode == 200) {
                    val ip = BufferedReader(InputStreamReader(connection.inputStream)).use {
                        it.readText().trim()
                    }
                    
                    if (isValidIP(ip)) {
                        return@withContext Result.success(ip)
                    }
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        
        Result.failure(lastError ?: Exception("无法获取当前IP地址"))
    }
}