package com.slcatwujian.lztools.tools.passwordgenerator

import kotlin.random.Random
import kotlin.math.pow

data class PasswordConfig(
    val length: Int = 16,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeNumbers: Boolean = true,
    val includeSymbols: Boolean = true,
    val excludeAmbiguous: Boolean = false,
    val customSymbols: String = "!@#$%^&*()_+-=[]{}|;:,.<>?"
)

data class GeneratedPassword(
    val password: String,
    val strength: String,
    val entropy: Double
)

object PasswordGenerator {
    
    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val NUMBERS = "0123456789"
    private const val SYMBOLS_DEFAULT = "!@#$%^&*()_+-=[]{}|;:,.<>?"
    
    // 容易混淆的字符
    private const val AMBIGUOUS_CHARS = "0O1lI|"
    
    fun generatePassword(config: PasswordConfig): GeneratedPassword {
        val charset = buildCharset(config)
        
        if (charset.isEmpty()) {
            return GeneratedPassword(
                password = "",
                strength = "无效",
                entropy = 0.0
            )
        }
        
        val password = generateSecurePassword(charset, config)
        val entropy = calculateEntropy(charset.length, config.length)
        val strength = calculateStrength(entropy)
        
        return GeneratedPassword(
            password = password,
            strength = strength,
            entropy = entropy
        )
    }
    
    fun generateMultiplePasswords(config: PasswordConfig, count: Int): List<GeneratedPassword> {
        return (1..count).map { generatePassword(config) }
    }
    
    private fun buildCharset(config: PasswordConfig): String {
        val charset = StringBuilder()
        
        if (config.includeUppercase) {
            charset.append(if (config.excludeAmbiguous) {
                UPPERCASE.filter { it !in AMBIGUOUS_CHARS }
            } else {
                UPPERCASE
            })
        }
        
        if (config.includeLowercase) {
            charset.append(if (config.excludeAmbiguous) {
                LOWERCASE.filter { it !in AMBIGUOUS_CHARS }
            } else {
                LOWERCASE
            })
        }
        
        if (config.includeNumbers) {
            charset.append(if (config.excludeAmbiguous) {
                NUMBERS.filter { it !in AMBIGUOUS_CHARS }
            } else {
                NUMBERS
            })
        }
        
        if (config.includeSymbols) {
            val symbols = if (config.customSymbols.isNotEmpty()) {
                config.customSymbols
            } else {
                SYMBOLS_DEFAULT
            }
            
            charset.append(if (config.excludeAmbiguous) {
                symbols.filter { it !in AMBIGUOUS_CHARS }
            } else {
                symbols
            })
        }
        
        return charset.toString()
    }
    
    private fun generateSecurePassword(charset: String, config: PasswordConfig): String {
        if (charset.isEmpty() || config.length <= 0) return ""
        
        val password = StringBuilder()
        
        // 确保每种字符类型至少出现一次（如果被选中）
        val requiredChars = mutableListOf<Char>()
        
        if (config.includeUppercase) {
            val upperChars = if (config.excludeAmbiguous) {
                UPPERCASE.filter { it !in AMBIGUOUS_CHARS }
            } else {
                UPPERCASE
            }
            if (upperChars.isNotEmpty()) {
                requiredChars.add(upperChars.random())
            }
        }
        
        if (config.includeLowercase) {
            val lowerChars = if (config.excludeAmbiguous) {
                LOWERCASE.filter { it !in AMBIGUOUS_CHARS }
            } else {
                LOWERCASE
            }
            if (lowerChars.isNotEmpty()) {
                requiredChars.add(lowerChars.random())
            }
        }
        
        if (config.includeNumbers) {
            val numberChars = if (config.excludeAmbiguous) {
                NUMBERS.filter { it !in AMBIGUOUS_CHARS }
            } else {
                NUMBERS
            }
            if (numberChars.isNotEmpty()) {
                requiredChars.add(numberChars.random())
            }
        }
        
        if (config.includeSymbols) {
            val symbols = if (config.customSymbols.isNotEmpty()) {
                config.customSymbols
            } else {
                SYMBOLS_DEFAULT
            }
            val symbolChars = if (config.excludeAmbiguous) {
                symbols.filter { it !in AMBIGUOUS_CHARS }
            } else {
                symbols
            }
            if (symbolChars.isNotEmpty()) {
                requiredChars.add(symbolChars.random())
            }
        }
        
        // 添加必需的字符
        requiredChars.forEach { password.append(it) }
        
        // 填充剩余长度
        repeat(config.length - requiredChars.size) {
            password.append(charset.random())
        }
        
        // 打乱字符顺序
        val passwordChars = password.toString().toCharArray()
        passwordChars.shuffle()
        
        return passwordChars.concatToString()
    }
    
    private fun calculateEntropy(charsetSize: Int, length: Int): Double {
        if (charsetSize <= 0 || length <= 0) return 0.0
        return length * kotlin.math.log2(charsetSize.toDouble())
    }
    
    private fun calculateStrength(entropy: Double): String {
        return when {
            entropy >= 128 -> "极强"
            entropy >= 80 -> "很强"
            entropy >= 60 -> "强"
            entropy >= 40 -> "中等"
            entropy >= 25 -> "弱"
            else -> "很弱"
        }
    }
    
    fun getStrengthColor(strength: String): androidx.compose.ui.graphics.Color {
        return when (strength) {
            "极强" -> androidx.compose.ui.graphics.Color(0xFF2E7D32) // 深绿
            "很强" -> androidx.compose.ui.graphics.Color.Green
            "强" -> androidx.compose.ui.graphics.Color(0xFF8BC34A) // 浅绿
            "中等" -> androidx.compose.ui.graphics.Color(0xFFFF9800) // 橙色
            "弱" -> androidx.compose.ui.graphics.Color(0xFFFF5722) // 深橙
            "很弱" -> androidx.compose.ui.graphics.Color.Red
            else -> androidx.compose.ui.graphics.Color.Gray
        }
    }
    
    fun getCharsetInfo(config: PasswordConfig): String {
        val parts = mutableListOf<String>()
        var totalChars = 0
        
        if (config.includeUppercase) {
            val count = if (config.excludeAmbiguous) {
                UPPERCASE.count { it !in AMBIGUOUS_CHARS }
            } else {
                UPPERCASE.length
            }
            parts.add("大写字母($count)")
            totalChars += count
        }
        
        if (config.includeLowercase) {
            val count = if (config.excludeAmbiguous) {
                LOWERCASE.count { it !in AMBIGUOUS_CHARS }
            } else {
                LOWERCASE.length
            }
            parts.add("小写字母($count)")
            totalChars += count
        }
        
        if (config.includeNumbers) {
            val count = if (config.excludeAmbiguous) {
                NUMBERS.count { it !in AMBIGUOUS_CHARS }
            } else {
                NUMBERS.length
            }
            parts.add("数字($count)")
            totalChars += count
        }
        
        if (config.includeSymbols) {
            val symbols = if (config.customSymbols.isNotEmpty()) {
                config.customSymbols
            } else {
                SYMBOLS_DEFAULT
            }
            val count = if (config.excludeAmbiguous) {
                symbols.count { it !in AMBIGUOUS_CHARS }
            } else {
                symbols.length
            }
            parts.add("符号($count)")
            totalChars += count
        }
        
        return if (parts.isNotEmpty()) {
            "${parts.joinToString(" + ")} = 总共 $totalChars 个字符"
        } else {
            "未选择任何字符类型"
        }
    }
    
    fun estimateGuessingTime(entropy: Double): String {
        if (entropy <= 0) return "无法估算"
        
        // 假设攻击者每秒可以尝试 10^9 次（1GH/s）
        val attemptsPerSecond = 1e9
        val totalCombinations = 2.0.pow(entropy)
        val averageAttempts = totalCombinations / 2.0 // 平均需要尝试一半的组合
        val seconds = averageAttempts / attemptsPerSecond
        
        return when {
            seconds < 1.0 -> "不到1秒"
            seconds < 60.0 -> "${seconds.toInt()}秒"
            seconds < 3600.0 -> "${(seconds / 60.0).toInt()}分钟"
            seconds < 86400.0 -> "${(seconds / 3600.0).toInt()}小时"
            seconds < 31536000.0 -> "${(seconds / 86400.0).toInt()}天"
            seconds < 31536000000.0 -> "${(seconds / 31536000.0).toInt()}年"
            else -> "数百万年以上"
        }
    }
}