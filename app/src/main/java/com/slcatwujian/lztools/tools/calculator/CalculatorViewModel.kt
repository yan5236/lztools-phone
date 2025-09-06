package com.slcatwujian.lztools.tools.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slcatwujian.lztools.tools.calculator.logic.CalculatorEngine
import com.slcatwujian.lztools.tools.calculator.logic.CurrencyApi
import com.slcatwujian.lztools.tools.calculator.logic.DateCalculations
import com.slcatwujian.lztools.tools.calculator.logic.UnitConversions
import com.slcatwujian.lztools.tools.calculator.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel : ViewModel() {
    
    private val calculatorEngine = CalculatorEngine()
    
    // 标准计算器状态
    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState: StateFlow<CalculatorState> = _calculatorState.asStateFlow()
    
    // 程序员计算器状态
    private val _programmerValue = MutableStateFlow(0L)
    val programmerValue: StateFlow<Long> = _programmerValue.asStateFlow()
    
    private val _currentBase = MutableStateFlow(10)
    val currentBase: StateFlow<Int> = _currentBase.asStateFlow()
    
    // 单位转换状态
    private val _fromUnit = MutableStateFlow<com.slcatwujian.lztools.tools.calculator.models.Unit?>(null)
    val fromUnit: StateFlow<com.slcatwujian.lztools.tools.calculator.models.Unit?> = _fromUnit.asStateFlow()
    
    private val _toUnit = MutableStateFlow<com.slcatwujian.lztools.tools.calculator.models.Unit?>(null)
    val toUnit: StateFlow<com.slcatwujian.lztools.tools.calculator.models.Unit?> = _toUnit.asStateFlow()
    
    private val _unitValue = MutableStateFlow("")
    val unitValue: StateFlow<String> = _unitValue.asStateFlow()
    
    private val _unitResult = MutableStateFlow("")
    val unitResult: StateFlow<String> = _unitResult.asStateFlow()
    
    private val _selectedUnitCategory = MutableStateFlow(UnitCategory.LENGTH)
    val selectedUnitCategory: StateFlow<UnitCategory> = _selectedUnitCategory.asStateFlow()
    
    // 汇率转换状态
    private val _fromCurrency = MutableStateFlow("USD")
    val fromCurrency: StateFlow<String> = _fromCurrency.asStateFlow()
    
    private val _toCurrency = MutableStateFlow("CNY")
    val toCurrency: StateFlow<String> = _toCurrency.asStateFlow()
    
    private val _currencyAmount = MutableStateFlow(1.0)
    val currencyAmount: StateFlow<Double> = _currencyAmount.asStateFlow()
    
    private val _currencyResult = MutableStateFlow<Double?>(null)
    val currencyResult: StateFlow<Double?> = _currencyResult.asStateFlow()
    
    private val _exchangeRate = MutableStateFlow<Double?>(null)
    val exchangeRate: StateFlow<Double?> = _exchangeRate.asStateFlow()
    
    private val _exchangeRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val exchangeRates: StateFlow<Map<String, Double>> = _exchangeRates.asStateFlow()
    
    private val _currencyLoading = MutableStateFlow(false)
    val currencyLoading: StateFlow<Boolean> = _currencyLoading.asStateFlow()
    
    private val _currencyError = MutableStateFlow<String?>(null)
    val currencyError: StateFlow<String?> = _currencyError.asStateFlow()
    
    private val _currencyHistory = MutableStateFlow<List<String>>(emptyList())
    val currencyHistory: StateFlow<List<String>> = _currencyHistory.asStateFlow()
    
    // 日期计算状态
    private val _dateResult = MutableStateFlow<DateCalculationResult?>(null)
    val dateResult: StateFlow<DateCalculationResult?> = _dateResult.asStateFlow()
    
    private val _dateError = MutableStateFlow<String?>(null)
    val dateError: StateFlow<String?> = _dateError.asStateFlow()
    
    // 标准计算器功能
    fun inputNumber(number: String) {
        val currentState = _calculatorState.value
        val newDisplay = if (currentState.waitingForNewValue) {
            number
        } else {
            if (currentState.display == "0") number else currentState.display + number
        }
        
        // 更新表达式
        val newExpression = if (currentState.waitingForNewValue) {
            if (currentState.expression.isNotEmpty() && 
                (currentState.expression.endsWith("+") || 
                 currentState.expression.endsWith("-") || 
                 currentState.expression.endsWith("×") || 
                 currentState.expression.endsWith("÷"))) {
                // 如果表达式以操作符结尾，追加数字
                "${currentState.expression} $number"
            } else if (currentState.operation != null) {
                // 首次操作
                "${formatNumber(currentState.previousValue)} ${currentState.operation} $number"
            } else {
                // 没有操作符，只有数字
                number
            }
        } else {
            if (currentState.expression.isNotEmpty() && 
                (currentState.expression.endsWith("+") || 
                 currentState.expression.endsWith("-") || 
                 currentState.expression.endsWith("×") || 
                 currentState.expression.endsWith("÷"))) {
                // 如果表达式以操作符结尾，更新最后的数字
                val parts = currentState.expression.split(" ")
                if (parts.size >= 2) {
                    "${parts.dropLast(1).joinToString(" ")} $newDisplay"
                } else {
                    currentState.expression + " " + newDisplay
                }
            } else if (currentState.operation != null) {
                "${formatNumber(currentState.previousValue)} ${currentState.operation} $newDisplay"
            } else {
                newDisplay
            }
        }
        
        // 计算实时预览
        val previewResult = calculatePreview(newExpression)
        
        _calculatorState.value = currentState.copy(
            display = newDisplay,
            waitingForNewValue = false,
            expression = newExpression,
            previewResult = previewResult,
            showResult = false
        )
    }
    
    fun inputOperation(operation: String) {
        val currentState = _calculatorState.value
        val currentValue = currentState.display.toDoubleOrNull() ?: 0.0
        
        // 如果已有操作符且不等待新值，先计算当前部分然后继续构建表达式
        if (currentState.operation != null && !currentState.waitingForNewValue) {
            try {
                val result = when (currentState.operation) {
                    "+" -> currentState.previousValue + currentValue
                    "-" -> currentState.previousValue - currentValue
                    "×" -> currentState.previousValue * currentValue
                    "÷" -> {
                        if (currentValue == 0.0) throw ArithmeticException("除零错误")
                        currentState.previousValue / currentValue
                    }
                    else -> currentValue
                }
                
                // 更新表达式为：当前表达式 + 新操作符
                val newExpression = "${currentState.expression} $operation"
                
                _calculatorState.value = currentState.copy(
                    display = formatNumber(result),
                    previousValue = result,
                    operation = operation,
                    waitingForNewValue = true,
                    expression = newExpression,
                    previewResult = "",
                    showResult = false
                )
                return
            } catch (e: Exception) {
                _calculatorState.value = currentState.copy(
                    display = "错误",
                    waitingForNewValue = true,
                    expression = "错误",
                    previewResult = "",
                    showResult = false
                )
                return
            }
        }
        
        // 首次输入操作符或等待新值时的处理
        val newExpression = if (currentState.expression.isEmpty()) {
            "${formatNumber(currentValue)} $operation"
        } else {
            "${currentState.expression} $operation"
        }
        
        _calculatorState.value = currentState.copy(
            previousValue = currentValue,
            operation = operation,
            waitingForNewValue = true,
            expression = newExpression,
            previewResult = "",
            showResult = false
        )
    }
    
    fun calculate() {
        val currentState = _calculatorState.value
        
        try {
            // 构建完整的表达式
            val fullExpression = if (currentState.operation != null && !currentState.waitingForNewValue) {
                // 如果有未完成的操作，添加当前显示的数值
                "${currentState.expression} ${currentState.display}"
            } else {
                // 如果表达式已完整或只有一个数字
                if (currentState.expression.isNotEmpty()) {
                    currentState.expression
                } else {
                    currentState.display
                }
            }
            
            // 使用计算引擎计算结果
            val result = calculatorEngine.evaluateExpression(fullExpression)
            val resultString = formatNumber(result)
            
            // 创建历史记录条目
            val historyEntry = "$fullExpression = $resultString"
            
            _calculatorState.value = currentState.copy(
                display = resultString,
                operation = null,
                waitingForNewValue = true,
                history = (listOf(historyEntry) + currentState.history).take(10),
                expression = fullExpression,
                previewResult = resultString,
                showResult = true
            )
        } catch (e: Exception) {
            _calculatorState.value = currentState.copy(
                display = "错误",
                waitingForNewValue = true,
                expression = "错误",
                previewResult = "",
                showResult = false
            )
        }
    }
    
    fun scientificFunction(function: String) {
        val currentState = _calculatorState.value
        val value = currentState.display.toDoubleOrNull() ?: 0.0
        
        try {
            val result = when (function) {
                "sin" -> kotlin.math.sin(Math.toRadians(value))
                "cos" -> kotlin.math.cos(Math.toRadians(value))
                "tan" -> kotlin.math.tan(Math.toRadians(value))
                "ln" -> kotlin.math.ln(value)
                "log" -> kotlin.math.log10(value)
                "sqrt" -> kotlin.math.sqrt(value)
                "x²" -> value * value
                "x³" -> value * value * value
                "1/x" -> 1.0 / value
                "!" -> calculatorEngine.factorial(value.toInt()).toDouble()
                "π" -> kotlin.math.PI
                "e" -> kotlin.math.E
                else -> value
            }
            
            val resultString = formatNumber(result)
            val historyEntry = "$function($value) = $resultString"
            
            _calculatorState.value = currentState.copy(
                display = resultString,
                waitingForNewValue = true,
                history = (listOf(historyEntry) + currentState.history).take(10)
            )
        } catch (e: Exception) {
            _calculatorState.value = currentState.copy(
                display = "错误",
                waitingForNewValue = true
            )
        }
    }
    
    fun clear() {
        _calculatorState.value = CalculatorState()
    }
    
    fun showHistoryDialog() {
        val currentState = _calculatorState.value
        _calculatorState.value = currentState.copy(showHistoryDialog = true)
    }
    
    fun hideHistoryDialog() {
        val currentState = _calculatorState.value
        _calculatorState.value = currentState.copy(showHistoryDialog = false)
    }
    
    fun clearHistory() {
        val currentState = _calculatorState.value
        _calculatorState.value = currentState.copy(
            history = emptyList(),
            showHistoryDialog = false
        )
    }
    
    private fun calculatePreview(expression: String): String {
        return try {
            // 使用计算引擎来计算完整表达式的预览
            if (expression.isEmpty()) return ""
            
            // 检查表达式是否以操作符结尾，如果是则不显示预览
            val trimmed = expression.trim()
            if (trimmed.endsWith("+") || trimmed.endsWith("-") || 
                trimmed.endsWith("×") || trimmed.endsWith("÷")) {
                return ""
            }
            
            val result = calculatorEngine.evaluateExpression(expression)
            formatNumber(result)
        } catch (e: Exception) {
            ""
        }
    }
    
    fun clearEntry() {
        val currentState = _calculatorState.value
        _calculatorState.value = currentState.copy(
            display = "0",
            waitingForNewValue = true,
            expression = if (currentState.operation != null) {
                "${formatNumber(currentState.previousValue)} ${currentState.operation}"
            } else {
                "0"
            },
            previewResult = "",
            showResult = false
        )
    }
    
    fun backspace() {
        val currentState = _calculatorState.value
        
        // 如果显示结果状态，删除键应该清除结果回到编辑状态
        if (currentState.showResult) {
            _calculatorState.value = currentState.copy(
                showResult = false,
                waitingForNewValue = false,
                previewResult = calculatePreview(currentState.expression)
            )
            return
        }
        
        // 如果表达式为空，只删除显示的数字
        if (currentState.expression.isEmpty()) {
            if (currentState.display.length <= 1) {
                _calculatorState.value = currentState.copy(
                    display = "0",
                    waitingForNewValue = true
                )
            } else {
                val newDisplay = currentState.display.dropLast(1)
                _calculatorState.value = currentState.copy(
                    display = newDisplay
                )
            }
            return
        }
        
        // 处理复杂表达式的删除
        val expressionParts = currentState.expression.split(" ")
        
        if (currentState.waitingForNewValue) {
            // 如果在等待新值状态，删除最后的操作符
            if (expressionParts.size >= 2) {
                val newExpressionParts = expressionParts.dropLast(1)
                if (newExpressionParts.size == 1) {
                    // 回到只有一个数字的状态
                    _calculatorState.value = currentState.copy(
                        display = newExpressionParts[0],
                        expression = newExpressionParts[0],
                        operation = null,
                        waitingForNewValue = false,
                        previewResult = ""
                    )
                } else if (newExpressionParts.size >= 3) {
                    // 还有更多表达式，设置到上一个操作符状态
                    val newExpression = newExpressionParts.joinToString(" ")
                    val lastNumber = newExpressionParts.last()
                    val lastOperator = if (newExpressionParts.size >= 2) newExpressionParts[newExpressionParts.size - 2] else null
                    
                    _calculatorState.value = currentState.copy(
                        display = lastNumber,
                        expression = newExpression,
                        operation = lastOperator,
                        waitingForNewValue = false,
                        previewResult = calculatePreview(newExpression)
                    )
                }
            } else {
                // 表达式只有一个元素，清空
                _calculatorState.value = currentState.copy(
                    display = "0",
                    expression = "",
                    operation = null,
                    waitingForNewValue = true,
                    previewResult = ""
                )
            }
        } else {
            // 删除当前输入的数字的最后一位
            if (currentState.display.length <= 1) {
                // 数字只有一位，删除后回到前面的状态
                if (expressionParts.size >= 2) {
                    val newExpressionParts = expressionParts.dropLast(1)
                    val newExpression = newExpressionParts.joinToString(" ")
                    val lastElement = newExpressionParts.last()
                    
                    if (isOperator(lastElement)) {
                        // 最后是操作符，进入等待新值状态
                        _calculatorState.value = currentState.copy(
                            display = "0",
                            expression = newExpression,
                            operation = lastElement,
                            waitingForNewValue = true,
                            previewResult = ""
                        )
                    } else {
                        // 最后是数字
                        _calculatorState.value = currentState.copy(
                            display = lastElement,
                            expression = newExpression,
                            waitingForNewValue = false,
                            previewResult = calculatePreview(newExpression)
                        )
                    }
                } else {
                    // 表达式为空
                    _calculatorState.value = currentState.copy(
                        display = "0",
                        expression = "",
                        operation = null,
                        waitingForNewValue = true,
                        previewResult = ""
                    )
                }
            } else {
                // 删除数字的最后一位
                val newDisplay = currentState.display.dropLast(1)
                val newExpressionParts = expressionParts.toMutableList()
                newExpressionParts[newExpressionParts.size - 1] = newDisplay
                val newExpression = newExpressionParts.joinToString(" ")
                
                _calculatorState.value = currentState.copy(
                    display = newDisplay,
                    expression = newExpression,
                    previewResult = calculatePreview(newExpression)
                )
            }
        }
    }
    
    private fun isOperator(str: String): Boolean {
        return str in listOf("+", "-", "×", "÷")
    }
    
    // 程序员计算器功能
    fun setProgrammerValue(value: Long) {
        _programmerValue.value = value
    }
    
    fun setBase(base: Int) {
        _currentBase.value = base
    }
    
    fun bitwiseOperation(operation: String, operand: Long) {
        try {
            val result = calculatorEngine.bitwiseOperation(_programmerValue.value, operand, operation)
            _programmerValue.value = result
        } catch (e: Exception) {
            // 处理错误
        }
    }
    
    // 单位转换功能
    fun setUnitCategory(category: UnitCategory) {
        _selectedUnitCategory.value = category
        _fromUnit.value = null
        _toUnit.value = null
        _unitValue.value = ""
        _unitResult.value = ""
    }
    
    fun setFromUnit(unit: com.slcatwujian.lztools.tools.calculator.models.Unit) {
        _fromUnit.value = unit
        convertUnit()
    }
    
    fun setToUnit(unit: com.slcatwujian.lztools.tools.calculator.models.Unit) {
        _toUnit.value = unit
        convertUnit()
    }
    
    fun setUnitValue(value: String) {
        _unitValue.value = value
        convertUnit()
    }
    
    private fun convertUnit() {
        val fromUnit = _fromUnit.value
        val toUnit = _toUnit.value
        val valueStr = _unitValue.value
        
        if (fromUnit != null && toUnit != null && valueStr.isNotEmpty()) {
            try {
                val value = valueStr.toDouble()
                val result = UnitConversions.convert(value, fromUnit, toUnit)
                _unitResult.value = UnitConversions.formatValue(result)
            } catch (e: Exception) {
                _unitResult.value = "错误"
            }
        } else {
            _unitResult.value = ""
        }
    }
    
    // 汇率转换功能
    fun setFromCurrency(currency: String) {
        _fromCurrency.value = currency
    }
    
    fun setToCurrency(currency: String) {
        _toCurrency.value = currency
    }
    
    fun setCurrencyAmount(amount: Double) {
        _currencyAmount.value = amount
    }
    
    fun convertCurrency() {
        viewModelScope.launch {
            _currencyLoading.value = true
            _currencyError.value = null
            
            try {
                val result = CurrencyApi.convertCurrency(
                    _currencyAmount.value,
                    _fromCurrency.value,
                    _toCurrency.value
                )
                
                _currencyResult.value = result.first
                _exchangeRate.value = result.second
                
                // 添加到历史记录
                val fromCurrencyInfo = CurrencyApi.supportedCurrencies[_fromCurrency.value]
                val toCurrencyInfo = CurrencyApi.supportedCurrencies[_toCurrency.value]
                
                if (fromCurrencyInfo != null && toCurrencyInfo != null) {
                    val historyEntry = "${UnitConversions.formatValue(_currencyAmount.value)} ${fromCurrencyInfo.name} = ${UnitConversions.formatValue(result.first)} ${toCurrencyInfo.name}"
                    _currencyHistory.value = (listOf(historyEntry) + _currencyHistory.value).take(10)
                }
                
            } catch (e: Exception) {
                _currencyError.value = e.message
                _currencyResult.value = null
                _exchangeRate.value = null
            } finally {
                _currencyLoading.value = false
            }
        }
    }
    
    fun fetchExchangeRates(baseCurrency: String = "USD") {
        viewModelScope.launch {
            _currencyLoading.value = true
            _currencyError.value = null
            
            try {
                val rates = CurrencyApi.getExchangeRates(baseCurrency)
                _exchangeRates.value = rates.rates
            } catch (e: Exception) {
                _currencyError.value = e.message
            } finally {
                _currencyLoading.value = false
            }
        }
    }
    
    fun swapCurrencies() {
        val from = _fromCurrency.value
        val to = _toCurrency.value
        _fromCurrency.value = to
        _toCurrency.value = from
    }
    
    fun clearCurrencyHistory() {
        _currencyHistory.value = emptyList()
    }
    
    // 日期计算功能
    fun calculateDateDifference(startDate: String, endDate: String) {
        try {
            val result = DateCalculations.calculateDateDifference(startDate, endDate)
            _dateResult.value = result
            _dateError.value = null
        } catch (e: Exception) {
            _dateError.value = e.message
            _dateResult.value = null
        }
    }
    
    fun addDaysToDate(date: String, days: Int): String? {
        return try {
            val result = DateCalculations.addDaysToDate(date, days)
            _dateError.value = null
            result
        } catch (e: Exception) {
            _dateError.value = e.message
            null
        }
    }
    
    fun getDayOfWeek(date: String): String? {
        return try {
            val result = DateCalculations.getDayOfWeek(date)
            _dateError.value = null
            result
        } catch (e: Exception) {
            _dateError.value = e.message
            null
        }
    }
    
    private fun formatNumber(value: Double): String {
        return when {
            value.isInfinite() -> "∞"
            value.isNaN() -> "错误"
            value == kotlin.math.floor(value) && kotlin.math.abs(value) < 1e10 -> value.toLong().toString()
            kotlin.math.abs(value) >= 1e10 -> String.format("%.2e", value)
            else -> String.format("%.8f", value).trimEnd('0').trimEnd('.')
        }
    }
}