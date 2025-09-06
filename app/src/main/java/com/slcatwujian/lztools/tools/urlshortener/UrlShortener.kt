package com.slcatwujian.lztools.tools.urlshortener

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.regex.Pattern

@Serializable
data class ShortenerService(
    val id: String,
    val name: String,
    val apiUrl: String,
    val method: String = "GET"
)

@Serializable
data class ShortenResult(
    val success: Boolean,
    val shortUrl: String,
    val originalUrl: String,
    val service: String,
    val timestamp: Long = System.currentTimeMillis(),
    val error: String? = null
)

class UrlShortener {
    private val json = Json { ignoreUnknownKeys = true }
    
    val shortenerServices = listOf(
        ShortenerService(
            id = "yuanmeng",
            name = "远梦API",
            apiUrl = "https://api.mmp.cc/api/dwz"
        ),
        ShortenerService(
            id = "tinyurl",
            name = "TinyURL",
            apiUrl = "https://tinyurl.com/api-create.php"
        ),
        ShortenerService(
            id = "isgd",
            name = "is.gd",
            apiUrl = "https://is.gd/create.php"
        ),
        ShortenerService(
            id = "vgd",
            name = "v.gd",
            apiUrl = "https://v.gd/create.php"
        )
    )

    fun isValidUrl(url: String): Boolean {
        if (url.isBlank()) return false
        
        val urlPattern = Pattern.compile(
            "^(https?|ftp)://[\\w\\-]+(\\.[\\w\\-]+)+([\\w\\-\\.,@?^=%&:/~\\+#]*[\\w\\-\\@?^=%&/~\\+#])?$",
            Pattern.CASE_INSENSITIVE
        )
        
        return urlPattern.matcher(url).matches()
    }

    suspend fun shortenUrl(url: String, serviceId: String): Result<ShortenResult> = withContext(Dispatchers.IO) {
        if (!isValidUrl(url)) {
            return@withContext Result.failure(Exception("无效的URL格式"))
        }

        val service = shortenerServices.find { it.id == serviceId }
            ?: return@withContext Result.failure(Exception("不支持的短链接服务"))

        try {
            val shortUrl = when (serviceId) {
                "yuanmeng" -> processYuanmengAPI(url, service)
                "tinyurl" -> processTinyURL(url, service)
                "isgd" -> processIsGd(url, service)
                "vgd" -> processVGd(url, service)
                else -> throw Exception("未实现的服务")
            }

            Result.success(
                ShortenResult(
                    success = true,
                    shortUrl = shortUrl,
                    originalUrl = url,
                    service = service.name
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun processYuanmengAPI(url: String, service: ShortenerService): String {
        val requestUrl = "${service.apiUrl}?longurl=${URLEncoder.encode(url, "UTF-8")}"
        val connection = URL(requestUrl).openConnection() as HttpURLConnection
        
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
            connectTimeout = 10000
            readTimeout = 10000
        }

        if (connection.responseCode != 200) {
            throw Exception("远梦API请求失败：${connection.responseCode}")
        }

        val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
            it.readText()
        }

        val jsonElement = json.parseToJsonElement(response)
        val obj = jsonElement.jsonObject
        
        val status = obj["status"]?.jsonPrimitive?.content?.toIntOrNull()
        val shortUrl = obj["shorturl"]?.jsonPrimitive?.content
        
        if (status != 200 || shortUrl.isNullOrEmpty()) {
            throw Exception("远梦API返回格式错误")
        }

        return shortUrl
    }

    private suspend fun processTinyURL(url: String, service: ShortenerService): String {
        val requestUrl = "${service.apiUrl}?url=${URLEncoder.encode(url, "UTF-8")}"
        val connection = URL(requestUrl).openConnection() as HttpURLConnection
        
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
            connectTimeout = 10000
            readTimeout = 10000
        }

        if (connection.responseCode != 200) {
            throw Exception("TinyURL请求失败：${connection.responseCode}")
        }

        val shortUrl = BufferedReader(InputStreamReader(connection.inputStream)).use {
            it.readText().trim()
        }

        if (!shortUrl.startsWith("http")) {
            throw Exception("TinyURL返回格式错误")
        }

        return shortUrl
    }

    private suspend fun processIsGd(url: String, service: ShortenerService): String {
        val requestUrl = "${service.apiUrl}?format=simple&url=${URLEncoder.encode(url, "UTF-8")}"
        val connection = URL(requestUrl).openConnection() as HttpURLConnection
        
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
            connectTimeout = 10000
            readTimeout = 10000
        }

        if (connection.responseCode != 200) {
            throw Exception("is.gd请求失败：${connection.responseCode}")
        }

        val shortUrl = BufferedReader(InputStreamReader(connection.inputStream)).use {
            it.readText().trim()
        }

        if (!shortUrl.startsWith("http")) {
            throw Exception("is.gd返回格式错误")
        }

        return shortUrl
    }

    private suspend fun processVGd(url: String, service: ShortenerService): String {
        val requestUrl = "${service.apiUrl}?format=simple&url=${URLEncoder.encode(url, "UTF-8")}"
        val connection = URL(requestUrl).openConnection() as HttpURLConnection
        
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36")
            connectTimeout = 10000
            readTimeout = 10000
        }

        if (connection.responseCode != 200) {
            throw Exception("v.gd请求失败：${connection.responseCode}")
        }

        val shortUrl = BufferedReader(InputStreamReader(connection.inputStream)).use {
            it.readText().trim()
        }

        if (!shortUrl.startsWith("http")) {
            throw Exception("v.gd返回格式错误")
        }

        return shortUrl
    }
}