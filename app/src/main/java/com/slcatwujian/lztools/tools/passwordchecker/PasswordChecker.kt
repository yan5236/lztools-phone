package com.slcatwujian.lztools.tools.passwordchecker

import java.util.regex.Pattern
import kotlin.math.log2
import kotlin.math.pow

data class PasswordAnalysis(
    val score: Int, // 0-100
    val strength: PasswordStrength,
    val checks: List<SecurityCheck>,
    val suggestions: List<String>,
    val entropy: Double,
    val crackTime: String
)

enum class PasswordStrength(val displayName: String, val color: androidx.compose.ui.graphics.Color) {
    WEAK("弱", androidx.compose.ui.graphics.Color.Red),
    MEDIUM("中", androidx.compose.ui.graphics.Color(0xFFFF9800)),
    STRONG("强", androidx.compose.ui.graphics.Color.Green)
}

data class SecurityCheck(
    val name: String,
    val passed: Boolean,
    val description: String,
    val points: Int
)

object PasswordChecker {
    
    private val commonPasswords = setOf(
        "123456", "password", "123456789", "12345678", "12345", "1234567",
        "1234567890", "qwerty", "abc123", "111111", "123123", "admin",
        "letmein", "welcome", "monkey", "1234", "dragon", "pass", "master",
        "hello", "freedom", "whatever", "qazwsx", "trustno1", "jordan23",
        "harley", "robert", "matthew", "jordan", "michelle", "daniel",
        "andrew", "andrea", "joshua", "joshua1", "ferrari", "honda"
    )
    
    fun analyzePassword(password: String): PasswordAnalysis {
        val checks = mutableListOf<SecurityCheck>()
        var totalScore = 0
        val suggestions = mutableListOf<String>()
        
        // 长度检查
        val lengthCheck = checkLength(password)
        checks.add(lengthCheck)
        totalScore += if (lengthCheck.passed) lengthCheck.points else 0
        
        // 字符类型检查
        val uppercaseCheck = checkUppercase(password)
        checks.add(uppercaseCheck)
        totalScore += if (uppercaseCheck.passed) uppercaseCheck.points else 0
        
        val lowercaseCheck = checkLowercase(password)
        checks.add(lowercaseCheck)
        totalScore += if (lowercaseCheck.passed) lowercaseCheck.points else 0
        
        val digitCheck = checkDigits(password)
        checks.add(digitCheck)
        totalScore += if (digitCheck.passed) digitCheck.points else 0
        
        val specialCharCheck = checkSpecialChars(password)
        checks.add(specialCharCheck)
        totalScore += if (specialCharCheck.passed) specialCharCheck.points else 0
        
        // 模式检查
        val sequentialCheck = checkSequentialChars(password)
        checks.add(sequentialCheck)
        if (!sequentialCheck.passed) totalScore -= 10
        
        val repeatingCheck = checkRepeatingChars(password)
        checks.add(repeatingCheck)
        if (!repeatingCheck.passed) totalScore -= 10
        
        val commonPasswordCheck = checkCommonPassword(password)
        checks.add(commonPasswordCheck)
        if (!commonPasswordCheck.passed) totalScore -= 20
        
        val dictionaryCheck = checkDictionaryWords(password)
        checks.add(dictionaryCheck)
        if (!dictionaryCheck.passed) totalScore -= 15
        
        // 确保分数在0-100范围内
        totalScore = totalScore.coerceIn(0, 100)
        
        // 生成建议
        generateSuggestions(checks, suggestions)
        
        // 计算熵值和破解时间
        val entropy = calculateEntropy(password)
        val crackTime = estimateCrackTime(entropy)
        
        // 确定强度
        val strength = when {
            totalScore >= 80 -> PasswordStrength.STRONG
            totalScore >= 50 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
        
        return PasswordAnalysis(totalScore, strength, checks, suggestions, entropy, crackTime)
    }
    
    private fun checkLength(password: String): SecurityCheck {
        return when {
            password.length >= 12 -> SecurityCheck(
                "长度检查",
                true,
                "密码长度: ${password.length} 字符 (推荐≥12)",
                25
            )
            password.length >= 8 -> SecurityCheck(
                "长度检查",
                true,
                "密码长度: ${password.length} 字符 (建议≥12)",
                15
            )
            else -> SecurityCheck(
                "长度检查",
                false,
                "密码长度: ${password.length} 字符 (太短，建议≥8)",
                0
            )
        }
    }
    
    private fun checkUppercase(password: String): SecurityCheck {
        val hasUppercase = password.any { it.isUpperCase() }
        return SecurityCheck(
            "大写字母",
            hasUppercase,
            if (hasUppercase) "包含大写字母" else "未包含大写字母",
            if (hasUppercase) 15 else 0
        )
    }
    
    private fun checkLowercase(password: String): SecurityCheck {
        val hasLowercase = password.any { it.isLowerCase() }
        return SecurityCheck(
            "小写字母",
            hasLowercase,
            if (hasLowercase) "包含小写字母" else "未包含小写字母",
            if (hasLowercase) 15 else 0
        )
    }
    
    private fun checkDigits(password: String): SecurityCheck {
        val hasDigits = password.any { it.isDigit() }
        return SecurityCheck(
            "数字",
            hasDigits,
            if (hasDigits) "包含数字" else "未包含数字",
            if (hasDigits) 15 else 0
        )
    }
    
    private fun checkSpecialChars(password: String): SecurityCheck {
        val specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?"
        val hasSpecialChars = password.any { it in specialChars }
        return SecurityCheck(
            "特殊字符",
            hasSpecialChars,
            if (hasSpecialChars) "包含特殊字符" else "未包含特殊字符",
            if (hasSpecialChars) 20 else 0
        )
    }
    
    private fun checkSequentialChars(password: String): SecurityCheck {
        val sequences = listOf(
            "abcdefghijklmnopqrstuvwxyz",
            "0123456789",
            "qwertyuiop",
            "asdfghjkl",
            "zxcvbnm"
        )
        
        val lowercasePassword = password.lowercase()
        for (sequence in sequences) {
            for (i in 0..sequence.length - 3) {
                val subSeq = sequence.substring(i, i + 3)
                if (lowercasePassword.contains(subSeq) || lowercasePassword.contains(subSeq.reversed())) {
                    return SecurityCheck(
                        "连续字符检查",
                        false,
                        "包含连续字符序列: $subSeq",
                        0
                    )
                }
            }
        }
        
        return SecurityCheck(
            "连续字符检查",
            true,
            "未发现连续字符序列",
            10
        )
    }
    
    private fun checkRepeatingChars(password: String): SecurityCheck {
        val repeatingPattern = Pattern.compile("(.)\\1{2,}")
        val hasRepeating = repeatingPattern.matcher(password).find()
        
        return SecurityCheck(
            "重复字符检查",
            !hasRepeating,
            if (hasRepeating) "包含重复字符" else "未包含重复字符",
            if (!hasRepeating) 10 else 0
        )
    }
    
    private fun checkCommonPassword(password: String): SecurityCheck {
        val isCommon = commonPasswords.contains(password.lowercase())
        return SecurityCheck(
            "常见密码检查",
            !isCommon,
            if (isCommon) "这是一个常见的弱密码" else "不是常见的弱密码",
            if (!isCommon) 10 else 0
        )
    }
    
    private fun checkDictionaryWords(password: String): SecurityCheck {
        val commonWords = setOf(
            "admin", "user", "root", "test", "guest", "login", "password",
            "welcome", "hello", "world", "computer", "internet", "security",
            "system", "network", "server", "database", "website"
        )
        
        val lowercasePassword = password.lowercase()
        val containsWord = commonWords.any { lowercasePassword.contains(it) }
        
        return SecurityCheck(
            "字典单词检查",
            !containsWord,
            if (containsWord) "包含常见英文单词" else "未包含常见字典单词",
            if (!containsWord) 5 else 0
        )
    }
    
    private fun generateSuggestions(checks: List<SecurityCheck>, suggestions: MutableList<String>) {
        checks.forEach { check ->
            if (!check.passed) {
                when (check.name) {
                    "长度检查" -> suggestions.add("建议密码长度至少12位，更长的密码更安全")
                    "大写字母" -> suggestions.add("添加大写字母以增强安全性")
                    "小写字母" -> suggestions.add("添加小写字母以增强安全性")
                    "数字" -> suggestions.add("添加数字以增强安全性")
                    "特殊字符" -> suggestions.add("添加特殊字符(!@#$%等)以大幅提升安全性")
                    "连续字符检查" -> suggestions.add("避免使用连续的字符序列(如abc, 123)")
                    "重复字符检查" -> suggestions.add("避免使用重复字符(如aaa, 111)")
                    "常见密码检查" -> suggestions.add("请使用更加独特和复杂的密码")
                    "字典单词检查" -> suggestions.add("避免使用完整的英文单词")
                }
            }
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("您的密码安全性很好！建议定期更换密码。")
        }
    }
    
    private fun calculateEntropy(password: String): Double {
        if (password.isEmpty()) return 0.0
        
        var charsetSize = 0
        
        // 计算字符集大小
        if (password.any { it.isLowerCase() }) charsetSize += 26
        if (password.any { it.isUpperCase() }) charsetSize += 26
        if (password.any { it.isDigit() }) charsetSize += 10
        if (password.any { "!@#$%^&*()_+-=[]{}|;:,.<>?".contains(it) }) charsetSize += 32
        
        return password.length * log2(charsetSize.toDouble())
    }
    
    private fun estimateCrackTime(entropy: Double): String {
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