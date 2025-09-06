package com.slcatwujian.lztools.tools.hashcalculator

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.InputStream
import java.security.MessageDigest

enum class HashAlgorithm(val displayName: String, val algorithm: String) {
    MD5("MD5", "MD5"),
    SHA1("SHA-1", "SHA-1"),
    SHA256("SHA-256", "SHA-256"),
    SHA384("SHA-384", "SHA-384"),
    SHA512("SHA-512", "SHA-512")
}

data class HashResult(
    val algorithm: HashAlgorithm,
    val hash: String,
    val input: String,
    val inputType: HashInputType
)

enum class HashInputType {
    TEXT, FILE
}

object HashCalculator {
    
    fun calculateTextHash(text: String, algorithm: HashAlgorithm): String {
        val digest = MessageDigest.getInstance(algorithm.algorithm)
        val bytes = digest.digest(text.toByteArray(Charsets.UTF_8))
        return bytesToHex(bytes)
    }
    
    suspend fun calculateFileHash(
        context: Context,
        uri: Uri,
        algorithm: HashAlgorithm
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("无法打开文件"))
            
            val hash = calculateStreamHash(inputStream, algorithm)
            inputStream.close()
            Result.success(hash)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun calculateStreamHash(inputStream: InputStream, algorithm: HashAlgorithm): String {
        val digest = MessageDigest.getInstance(algorithm.algorithm)
        val buffer = ByteArray(8192)
        var read: Int
        
        while (inputStream.read(buffer).also { read = it } > 0) {
            digest.update(buffer, 0, read)
        }
        
        return bytesToHex(digest.digest())
    }
    
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = "0123456789abcdef"[v ushr 4]
            hexChars[i * 2 + 1] = "0123456789abcdef"[v and 0x0F]
        }
        return String(hexChars)
    }
    
    fun calculateAllTextHashes(text: String): List<HashResult> {
        return HashAlgorithm.values().map { algorithm ->
            HashResult(
                algorithm = algorithm,
                hash = calculateTextHash(text, algorithm),
                input = text,
                inputType = HashInputType.TEXT
            )
        }
    }
    
    suspend fun calculateAllFileHashes(
        context: Context,
        uri: Uri,
        fileName: String
    ): List<HashResult> = withContext(Dispatchers.IO) {
        HashAlgorithm.values().mapNotNull { algorithm ->
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@mapNotNull null
                
                val hash = calculateStreamHash(inputStream, algorithm)
                inputStream.close()
                
                HashResult(
                    algorithm = algorithm,
                    hash = hash,
                    input = fileName,
                    inputType = HashInputType.FILE
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun compareHashes(hash1: String, hash2: String): Boolean {
        return hash1.lowercase() == hash2.lowercase()
    }
    
    fun formatHash(hash: String, uppercase: Boolean = false): String {
        return if (uppercase) hash.uppercase() else hash.lowercase()
    }
    
    fun getFileExtension(fileName: String): String? {
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < fileName.length - 1) {
            fileName.substring(lastDotIndex + 1).lowercase()
        } else {
            null
        }
    }
    
    fun estimateHashingTime(fileSize: Long): String {
        return when {
            fileSize < 1024 * 1024 -> "< 1 秒"
            fileSize < 10 * 1024 * 1024 -> "1-5 秒"
            fileSize < 100 * 1024 * 1024 -> "5-30 秒"
            fileSize < 1024 * 1024 * 1024 -> "30 秒 - 2 分钟"
            else -> "> 2 分钟"
        }
    }
    
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
            else -> String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }
}