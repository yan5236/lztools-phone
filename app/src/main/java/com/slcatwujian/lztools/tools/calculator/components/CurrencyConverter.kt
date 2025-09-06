package com.slcatwujian.lztools.tools.calculator.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slcatwujian.lztools.tools.calculator.CalculatorViewModel
import com.slcatwujian.lztools.tools.calculator.logic.CurrencyApi
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverter(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val fromCurrency by viewModel.fromCurrency.collectAsStateWithLifecycle()
    val toCurrency by viewModel.toCurrency.collectAsStateWithLifecycle()
    val currencyAmount by viewModel.currencyAmount.collectAsStateWithLifecycle()
    val currencyResult by viewModel.currencyResult.collectAsStateWithLifecycle()
    val exchangeRate by viewModel.exchangeRate.collectAsStateWithLifecycle()
    val currencyLoading by viewModel.currencyLoading.collectAsStateWithLifecycle()
    val currencyError by viewModel.currencyError.collectAsStateWithLifecycle()
    val currencyHistory by viewModel.currencyHistory.collectAsStateWithLifecycle()
    val exchangeRates by viewModel.exchangeRates.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.fetchExchangeRates("USD")
    }
    
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 主要转换区域
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 转换器标题
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "汇率换算器",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "实时汇率数据",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 输入金额
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "输入金额",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    OutlinedTextField(
                        value = currencyAmount.toString(),
                        onValueChange = { value ->
                            value.toDoubleOrNull()?.let { 
                                viewModel.setCurrencyAmount(it)
                            }
                        },
                        label = { Text("金额") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }
            
            // 货币选择
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "选择货币",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // 来源货币
                    Text(
                        text = "从",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    CurrencyDropdown(
                        selectedCurrency = fromCurrency,
                        onCurrencySelected = { viewModel.setFromCurrency(it) }
                    )
                    
                    // 交换按钮
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { viewModel.swapCurrencies() }
                        ) {
                            Text(
                                text = "⇄",
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    // 目标货币
                    Text(
                        text = "到",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    CurrencyDropdown(
                        selectedCurrency = toCurrency,
                        onCurrencySelected = { viewModel.setToCurrency(it) }
                    )
                }
            }
            
            // 转换按钮
            Button(
                onClick = { viewModel.convertCurrency() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !currencyLoading && currencyAmount > 0
            ) {
                if (currencyLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("转换中...")
                } else {
                    Text("转换货币")
                }
            }
            
            // 错误显示
            currencyError?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            // 结果显示
            currencyResult?.let { result ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val fromCurrencyInfo = CurrencyApi.supportedCurrencies[fromCurrency]
                        val toCurrencyInfo = CurrencyApi.supportedCurrencies[toCurrency]
                        
                        Text(
                            text = "转换结果",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Text(
                            text = CurrencyApi.formatCurrencyAmount(result, toCurrencyInfo!!),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Text(
                            text = "${toCurrencyInfo.name} (${toCurrencyInfo.code})",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        exchangeRate?.let { rate ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "汇率: 1 $fromCurrency = ${CurrencyApi.formatExchangeRate(rate)} $toCurrency",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
            
            // 快捷转换
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "快捷转换",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    val quickConversions = listOf(
                        "USD" to "CNY",
                        "CNY" to "USD", 
                        "EUR" to "CNY",
                        "GBP" to "CNY",
                        "JPY" to "CNY",
                        "KRW" to "CNY"
                    )
                    
                    quickConversions.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { (from, to) ->
                                val fromInfo = CurrencyApi.supportedCurrencies[from]
                                val toInfo = CurrencyApi.supportedCurrencies[to]
                                
                                OutlinedButton(
                                    onClick = {
                                        viewModel.setFromCurrency(from)
                                        viewModel.setToCurrency(to)
                                        viewModel.setCurrencyAmount(100.0)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${fromInfo?.flag}${fromInfo?.code}→${toInfo?.flag}${toInfo?.code}",
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // 侧边信息区域
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 转换历史
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "转换历史",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (currencyHistory.isEmpty()) {
                        Text(
                            text = "暂无转换记录",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(150.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(currencyHistory) { entry ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = entry,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                        }
                        
                        TextButton(
                            onClick = { viewModel.clearCurrencyHistory() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("清除历史", fontSize = 11.sp)
                        }
                    }
                }
            }
            
            // 常用汇率
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "常用汇率 (相对USD)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    val popularCurrencies = listOf("CNY", "EUR", "GBP", "JPY", "KRW")
                    
                    popularCurrencies.forEach { currency ->
                        val currencyInfo = CurrencyApi.supportedCurrencies[currency]
                        val rate = exchangeRates[currency]
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = currencyInfo?.flag ?: "", fontSize = 12.sp)
                                Text(
                                    text = currency,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            Text(
                                text = rate?.let { CurrencyApi.formatExchangeRate(it) } ?: "-",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    if (currencyLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { viewModel.fetchExchangeRates("USD") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("刷新汇率", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    selectedCurrency: String,
    onCurrencySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedCurrencyInfo = CurrencyApi.supportedCurrencies[selectedCurrency]
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = "${selectedCurrencyInfo?.flag} ${selectedCurrencyInfo?.code} - ${selectedCurrencyInfo?.name}",
            onValueChange = { },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            CurrencyApi.supportedCurrencies.forEach { (code, currency) ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = currency.flag)
                            Text(text = "${currency.code} - ${currency.name}")
                        }
                    },
                    onClick = {
                        onCurrencySelected(code)
                        expanded = false
                    }
                )
            }
        }
    }
}