package com.slcatwujian.lztools.tools.calculator.logic

import com.slcatwujian.lztools.tools.calculator.models.Unit
import com.slcatwujian.lztools.tools.calculator.models.UnitCategory

object UnitConversions {
    
    val units = mapOf(
        UnitCategory.LENGTH to listOf(
            Unit("毫米", "mm", UnitCategory.LENGTH, 0.001),
            Unit("厘米", "cm", UnitCategory.LENGTH, 0.01),
            Unit("分米", "dm", UnitCategory.LENGTH, 0.1),
            Unit("米", "m", UnitCategory.LENGTH, 1.0),
            Unit("千米", "km", UnitCategory.LENGTH, 1000.0),
            Unit("英寸", "in", UnitCategory.LENGTH, 0.0254),
            Unit("英尺", "ft", UnitCategory.LENGTH, 0.3048),
            Unit("码", "yd", UnitCategory.LENGTH, 0.9144),
            Unit("英里", "mi", UnitCategory.LENGTH, 1609.34)
        ),
        
        UnitCategory.WEIGHT to listOf(
            Unit("毫克", "mg", UnitCategory.WEIGHT, 0.000001),
            Unit("克", "g", UnitCategory.WEIGHT, 0.001),
            Unit("千克", "kg", UnitCategory.WEIGHT, 1.0),
            Unit("吨", "t", UnitCategory.WEIGHT, 1000.0),
            Unit("盎司", "oz", UnitCategory.WEIGHT, 0.0283495),
            Unit("磅", "lb", UnitCategory.WEIGHT, 0.453592)
        ),
        
        UnitCategory.TEMPERATURE to listOf(
            Unit("摄氏度", "°C", UnitCategory.TEMPERATURE, 1.0),
            Unit("华氏度", "°F", UnitCategory.TEMPERATURE, 1.0),
            Unit("开尔文", "K", UnitCategory.TEMPERATURE, 1.0)
        ),
        
        UnitCategory.AREA to listOf(
            Unit("平方毫米", "mm²", UnitCategory.AREA, 0.000001),
            Unit("平方厘米", "cm²", UnitCategory.AREA, 0.0001),
            Unit("平方米", "m²", UnitCategory.AREA, 1.0),
            Unit("公顷", "ha", UnitCategory.AREA, 10000.0),
            Unit("平方千米", "km²", UnitCategory.AREA, 1000000.0),
            Unit("平方英寸", "in²", UnitCategory.AREA, 0.00064516),
            Unit("平方英尺", "ft²", UnitCategory.AREA, 0.092903),
            Unit("英亩", "acre", UnitCategory.AREA, 4046.86)
        ),
        
        UnitCategory.VOLUME to listOf(
            Unit("毫升", "ml", UnitCategory.VOLUME, 0.001),
            Unit("升", "L", UnitCategory.VOLUME, 1.0),
            Unit("立方米", "m³", UnitCategory.VOLUME, 1000.0),
            Unit("液体盎司", "fl oz", UnitCategory.VOLUME, 0.0295735),
            Unit("杯", "cup", UnitCategory.VOLUME, 0.236588),
            Unit("品脱", "pt", UnitCategory.VOLUME, 0.473176),
            Unit("夸脱", "qt", UnitCategory.VOLUME, 0.946353),
            Unit("加仑", "gal", UnitCategory.VOLUME, 3.78541)
        ),
        
        UnitCategory.DIGITAL_STORAGE to listOf(
            Unit("字节", "B", UnitCategory.DIGITAL_STORAGE, 1.0),
            Unit("千字节", "KB", UnitCategory.DIGITAL_STORAGE, 1024.0),
            Unit("兆字节", "MB", UnitCategory.DIGITAL_STORAGE, 1048576.0),
            Unit("吉字节", "GB", UnitCategory.DIGITAL_STORAGE, 1073741824.0),
            Unit("太字节", "TB", UnitCategory.DIGITAL_STORAGE, 1099511627776.0),
            Unit("拍字节", "PB", UnitCategory.DIGITAL_STORAGE, 1125899906842624.0)
        )
    )
    
    fun convert(value: Double, fromUnit: Unit, toUnit: Unit): Double {
        if (fromUnit.category != toUnit.category) {
            throw IllegalArgumentException("不能在不同类别的单位之间转换")
        }
        
        return when (fromUnit.category) {
            UnitCategory.TEMPERATURE -> convertTemperature(value, fromUnit, toUnit)
            else -> {
                // 先转换到基础单位，再转换到目标单位
                val baseValue = value * fromUnit.toBaseMultiplier
                baseValue / toUnit.toBaseMultiplier
            }
        }
    }
    
    private fun convertTemperature(value: Double, fromUnit: Unit, toUnit: Unit): Double {
        // 先转换为摄氏度
        val celsius = when (fromUnit.symbol) {
            "°C" -> value
            "°F" -> (value - 32) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        
        // 从摄氏度转换为目标单位
        return when (toUnit.symbol) {
            "°C" -> celsius
            "°F" -> celsius * 9.0 / 5.0 + 32
            "K" -> celsius + 273.15
            else -> celsius
        }
    }
    
    fun formatValue(value: Double): String {
        return when {
            value == 0.0 -> "0"
            value.isInfinite() -> "∞"
            value.isNaN() -> "错误"
            kotlin.math.abs(value) < 0.0001 -> String.format("%.6e", value)
            kotlin.math.abs(value) >= 1000000 -> String.format("%.3e", value)
            value == kotlin.math.floor(value) && kotlin.math.abs(value) < 1e15 -> value.toLong().toString()
            else -> String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
    }
}