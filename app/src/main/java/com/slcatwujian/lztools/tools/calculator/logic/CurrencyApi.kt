package com.slcatwujian.lztools.tools.calculator.logic

import com.slcatwujian.lztools.tools.calculator.models.Currency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object CurrencyApi {
    
    private const val BASE_URL = "https://api.frankfurter.app"
    
    val supportedCurrencies = mapOf(
        "USD" to Currency("USD", "美元", "$", "🇺🇸"),
        "EUR" to Currency("EUR", "欧元", "€", "🇪🇺"),
        "GBP" to Currency("GBP", "英镑", "£", "🇬🇧"),
        "JPY" to Currency("JPY", "日元", "¥", "🇯🇵"),
        "CNY" to Currency("CNY", "人民币", "¥", "🇨🇳"),
        "KRW" to Currency("KRW", "韩元", "₩", "🇰🇷"),
        "HKD" to Currency("HKD", "港币", "HK$", "🇭🇰"),
        "AUD" to Currency("AUD", "澳元", "A$", "🇦🇺"),
        "CAD" to Currency("CAD", "加元", "C$", "🇨🇦"),
        "CHF" to Currency("CHF", "瑞士法郎", "Fr", "🇨🇭"),
        "SGD" to Currency("SGD", "新加坡元", "S$", "🇸🇬"),
        "NZD" to Currency("NZD", "新西兰元", "NZ$", "🇳🇿")
    )
    
    data class ExchangeRates(
        val base: String,
        val date: String,
        val rates: Map<String, Double>
    )
    
    suspend fun getExchangeRates(baseCurrency: String = "USD"): ExchangeRates = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL/latest?from=$baseCurrency")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(response)
                
                val rates = mutableMapOf<String, Double>()
                val ratesObject = jsonObject.getJSONObject("rates")
                
                // 添加基础货币的汇率（1.0）
                rates[baseCurrency] = 1.0
                
                // 添加其他货币的汇率
                for (key in ratesObject.keys()) {
                    rates[key] = ratesObject.getDouble(key)
                }
                
                ExchangeRates(
                    base = jsonObject.getString("base"),
                    date = jsonObject.getString("date"),
                    rates = rates
                )
            } else {
                throw Exception("获取汇率失败: HTTP ${connection.responseCode}")
            }
        } catch (e: Exception) {
            throw Exception("网络错误: ${e.message}")
        }
    }
    
    suspend fun convertCurrency(
        amount: Double,
        fromCurrency: String,
        toCurrency: String
    ): Pair<Double, Double> = withContext(Dispatchers.IO) {
        try {
            if (fromCurrency == toCurrency) {
                return@withContext Pair(amount, 1.0)
            }
            
            val url = URL("$BASE_URL/latest?from=$fromCurrency&to=$toCurrency")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(response)
                
                val ratesObject = jsonObject.getJSONObject("rates")
                val exchangeRate = ratesObject.getDouble(toCurrency)
                val convertedAmount = amount * exchangeRate
                
                Pair(convertedAmount, exchangeRate)
            } else {
                throw Exception("获取汇率失败: HTTP ${connection.responseCode}")
            }
        } catch (e: Exception) {
            throw Exception("转换失败: ${e.message}")
        }
    }
    
    fun formatCurrencyAmount(amount: Double, currency: Currency): String {
        return when {
            amount == 0.0 -> "${currency.symbol}0"
            kotlin.math.abs(amount) >= 1000000 -> "${currency.symbol}${String.format("%.2e", amount)}"
            kotlin.math.abs(amount) >= 1 -> "${currency.symbol}${String.format("%.2f", amount)}"
            else -> "${currency.symbol}${String.format("%.4f", amount)}"
        }
    }
    
    fun formatExchangeRate(rate: Double): String {
        return when {
            rate >= 1000 -> String.format("%.2f", rate)
            rate >= 1 -> String.format("%.4f", rate)
            else -> String.format("%.6f", rate)
        }
    }
}