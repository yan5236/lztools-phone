package com.slcatwujian.lztools.tools.calculator.models

data class CalculatorState(
    val display: String = "0",
    val previousValue: Double = 0.0,
    val operation: String? = null,
    val waitingForNewValue: Boolean = true,
    val history: List<String> = emptyList(),
    val expression: String = "",  // 完整的表达式（如 "7+7"）
    val previewResult: String = "",  // 实时预览结果
    val showResult: Boolean = false,  // 是否显示结果（点击等号后）
    val showHistoryDialog: Boolean = false  // 是否显示历史记录弹窗
)

data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String
)

enum class UnitCategory {
    LENGTH,
    WEIGHT,
    TEMPERATURE,
    AREA,
    VOLUME,
    DIGITAL_STORAGE
}

data class Unit(
    val name: String,
    val symbol: String,
    val category: UnitCategory,
    val toBaseMultiplier: Double
)

data class DateCalculationResult(
    val years: Int = 0,
    val months: Int = 0,
    val days: Int = 0,
    val totalDays: Long = 0
)