package com.slcatwujian.lztools.tools.timestampconverter

import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

object TimestampConverter {
    
    private val dateFormats = mapOf(
        "iso8601" to SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") },
        "local" to SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss", Locale.getDefault()),
        "standard" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()),
        "us" to SimpleDateFormat("MM/dd/yyyy hh:mm:ss a", Locale.US),
        "european" to SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    )
    
    fun timestampToDate(timestamp: Long, format: String = "local", useUtc: Boolean = false): String? {
        return try {
            val date = Date(if (timestamp.toString().length == 10) timestamp * 1000 else timestamp)
            val formatter = dateFormats[format]?.clone() as? SimpleDateFormat ?: return null
            
            if (useUtc) {
                formatter.timeZone = TimeZone.getTimeZone("UTC")
            }
            
            formatter.format(date)
        } catch (e: Exception) {
            null
        }
    }
    
    fun dateToTimestamp(dateString: String, format: String = "local", returnMillis: Boolean = true): Long? {
        return try {
            val formatter = dateFormats[format] ?: return null
            val date = formatter.parse(dateString) ?: return null
            if (returnMillis) date.time else date.time / 1000
        } catch (e: Exception) {
            null
        }
    }
    
    fun getRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val inputTime = if (timestamp.toString().length == 10) timestamp * 1000 else timestamp
        val diff = now - inputTime
        
        return when {
            diff < 0 -> {
                val absDiff = abs(diff)
                when {
                    absDiff < 60_000 -> "${absDiff / 1000}秒后"
                    absDiff < 3600_000 -> "${absDiff / 60_000}分钟后"
                    absDiff < 86400_000 -> "${absDiff / 3600_000}小时后"
                    else -> "${absDiff / 86400_000}天后"
                }
            }
            diff < 60_000 -> "${diff / 1000}秒前"
            diff < 3600_000 -> "${diff / 60_000}分钟前"
            diff < 86400_000 -> "${diff / 3600_000}小时前"
            diff < 2592000_000 -> "${diff / 86400_000}天前"
            diff < 31536000_000 -> "${diff / 2592000_000}个月前"
            else -> "${diff / 31536000_000}年前"
        }
    }
    
    fun isValidTimestamp(input: String): Boolean {
        val timestamp = input.toLongOrNull() ?: return false
        val timestampString = timestamp.toString()
        
        return when (timestampString.length) {
            10 -> {
                timestamp in 0..4102444800L
            }
            13 -> {
                timestamp in 0..4102444800000L
            }
            else -> false
        }
    }
    
    fun getCurrentTimestamp(inMillis: Boolean = true): Long {
        return if (inMillis) System.currentTimeMillis() else System.currentTimeMillis() / 1000
    }
    
    fun normalizeTimestamp(input: String): Long? {
        val timestamp = input.toLongOrNull() ?: return null
        return if (timestamp.toString().length == 10) timestamp * 1000 else timestamp
    }
    
    fun formatTimestamp(timestamp: Long, includeMillis: Boolean = true): String {
        return if (includeMillis) {
            timestamp.toString()
        } else {
            (timestamp / 1000).toString()
        }
    }
    
    fun getAvailableFormats(): List<Pair<String, String>> {
        return listOf(
            "iso8601" to "ISO 8601 (UTC)",
            "local" to "本地化格式",
            "standard" to "标准格式",
            "us" to "美式格式",
            "european" to "欧式格式"
        )
    }
}