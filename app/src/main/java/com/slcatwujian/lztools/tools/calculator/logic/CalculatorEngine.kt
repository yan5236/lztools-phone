package com.slcatwujian.lztools.tools.calculator.logic

import kotlin.math.*

class CalculatorEngine {
    
    fun evaluateExpression(expression: String): Double {
        try {
            val cleanExpression = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("π", PI.toString())
                .replace("e", E.toString())
            
            return evaluateBasic(cleanExpression)
        } catch (e: Exception) {
            throw IllegalArgumentException("计算错误")
        }
    }
    
    private fun evaluateBasic(expression: String): Double {
        // 简单的表达式计算器，支持 +, -, *, /, (), 以及科学函数
        val tokens = tokenize(expression)
        return parseExpression(tokens)
    }
    
    private fun tokenize(expression: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val expr = expression.replace(" ", "")
        
        while (i < expr.length) {
            when {
                expr[i].isDigit() || expr[i] == '.' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        i++
                    }
                    tokens.add(expr.substring(start, i))
                }
                expr[i] in "+-*/()" -> {
                    tokens.add(expr[i].toString())
                    i++
                }
                expr[i].isLetter() -> {
                    val start = i
                    while (i < expr.length && (expr[i].isLetter() || expr[i].isDigit())) {
                        i++
                    }
                    tokens.add(expr.substring(start, i))
                }
                else -> i++
            }
        }
        return tokens
    }
    
    private fun parseExpression(tokens: List<String>): Double {
        if (tokens.isEmpty()) return 0.0
        
        val values = mutableListOf<Double>()
        val ops = mutableListOf<String>()
        
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            
            when {
                token.toDoubleOrNull() != null -> {
                    values.add(token.toDouble())
                }
                token == "(" -> {
                    ops.add(token)
                }
                token == ")" -> {
                    while (ops.isNotEmpty() && ops.last() != "(") {
                        values.add(applyOperation(ops.removeAt(ops.size - 1), values.removeAt(values.size - 1), values.removeAt(values.size - 1)))
                    }
                    ops.removeAt(ops.size - 1)
                }
                token in listOf("+", "-", "*", "/") -> {
                    while (ops.isNotEmpty() && hasPrecedence(token, ops.last())) {
                        values.add(applyOperation(ops.removeAt(ops.size - 1), values.removeAt(values.size - 1), values.removeAt(values.size - 1)))
                    }
                    ops.add(token)
                }
                isFunction(token) -> {
                    if (i + 1 < tokens.size && tokens[i + 1] == "(") {
                        // 处理函数调用
                        val funcResult = evaluateFunction(token, tokens, i + 2)
                        values.add(funcResult.first)
                        i = funcResult.second
                    }
                }
            }
            i++
        }
        
        while (ops.isNotEmpty()) {
            values.add(applyOperation(ops.removeAt(ops.size - 1), values.removeAt(values.size - 1), values.removeAt(values.size - 1)))
        }
        
        return if (values.isNotEmpty()) values[0] else 0.0
    }
    
    private fun hasPrecedence(op1: String, op2: String): Boolean {
        if (op2 == "(" || op2 == ")") return false
        return !((op1 == "*" || op1 == "/") && (op2 == "+" || op2 == "-"))
    }
    
    private fun applyOperation(op: String, b: Double, a: Double): Double {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> {
                if (b == 0.0) throw ArithmeticException("除零错误")
                a / b
            }
            else -> throw IllegalArgumentException("未知操作符: $op")
        }
    }
    
    private fun isFunction(token: String): Boolean {
        return token in listOf("sin", "cos", "tan", "asin", "acos", "atan", 
                              "ln", "log", "sqrt", "cbrt", "exp", "exp10")
    }
    
    private fun evaluateFunction(func: String, tokens: List<String>, startIndex: Int): Pair<Double, Int> {
        // 简化的函数处理，假设参数是单个数字
        var endIndex = startIndex
        val args = mutableListOf<Double>()
        
        // 找到函数的参数
        while (endIndex < tokens.size && tokens[endIndex] != ")") {
            val token = tokens[endIndex]
            token.toDoubleOrNull()?.let { args.add(it) }
            endIndex++
        }
        
        if (args.isEmpty()) throw IllegalArgumentException("函数参数错误")
        
        val result = when (func) {
            "sin" -> sin(Math.toRadians(args[0]))
            "cos" -> cos(Math.toRadians(args[0]))
            "tan" -> tan(Math.toRadians(args[0]))
            "asin" -> Math.toDegrees(asin(args[0]))
            "acos" -> Math.toDegrees(acos(args[0]))
            "atan" -> Math.toDegrees(atan(args[0]))
            "ln" -> ln(args[0])
            "log" -> log10(args[0])
            "sqrt" -> sqrt(args[0])
            "cbrt" -> args[0].pow(1.0/3.0)
            "exp" -> exp(args[0])
            "exp10" -> 10.0.pow(args[0])
            else -> throw IllegalArgumentException("未知函数: $func")
        }
        
        return Pair(result, endIndex)
    }
    
    // 程序员计算器功能
    fun convertBase(value: Long, fromBase: Int, toBase: Int): String {
        return when (toBase) {
            2 -> value.toString(2)
            8 -> value.toString(8)
            10 -> value.toString()
            16 -> value.toString(16).uppercase()
            else -> value.toString()
        }
    }
    
    fun bitwiseOperation(a: Long, b: Long, operation: String): Long {
        return when (operation) {
            "AND" -> a and b
            "OR" -> a or b
            "XOR" -> a xor b
            "NOT" -> a.inv()
            "SHL" -> a shl b.toInt()
            "SHR" -> a shr b.toInt()
            else -> 0L
        }
    }
    
    // 阶乘计算
    fun factorial(n: Int): Long {
        if (n < 0) throw IllegalArgumentException("阶乘不能为负数")
        if (n > 20) throw IllegalArgumentException("数字太大")
        
        var result = 1L
        for (i in 1..n) {
            result *= i
        }
        return result
    }
}