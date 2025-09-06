package com.slcatwujian.lztools.tools.calculator.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.slcatwujian.lztools.tools.calculator.CalculatorViewModel
import com.slcatwujian.lztools.tools.calculator.logic.UnitConversions
import com.slcatwujian.lztools.tools.calculator.models.Unit
import com.slcatwujian.lztools.tools.calculator.models.UnitCategory
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverter(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCategory by viewModel.selectedUnitCategory.collectAsStateWithLifecycle()
    val fromUnit by viewModel.fromUnit.collectAsStateWithLifecycle()
    val toUnit by viewModel.toUnit.collectAsStateWithLifecycle()
    val unitValue by viewModel.unitValue.collectAsStateWithLifecycle()
    val unitResult by viewModel.unitResult.collectAsStateWithLifecycle()
    
    val categories = UnitCategory.values().toList()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 类别选择
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "选择转换类别",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                    FilterChip(
                        onClick = { viewModel.setUnitCategory(category) },
                        label = { Text(getCategoryName(category)) },
                        selected = selectedCategory == category
                    )
                    }
                }
            }
        }
        
        // 单位选择
        val units = UnitConversions.units[selectedCategory] ?: emptyList()
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 来源单位
            Card(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                    text = "来源单位",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                    )
                    
                    LazyColumn(
                    modifier = Modifier.height(120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                    items(units) { unit ->
                        FilterChip(
                            onClick = { viewModel.setFromUnit(unit) },
                            label = { Text("${unit.name}", fontSize = 12.sp) },
                            selected = fromUnit == unit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }
                }
            }
            
            // 目标单位
            Card(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                    text = "目标单位",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                    )
                    
                    LazyColumn(
                    modifier = Modifier.height(120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                    items(units) { unit ->
                        FilterChip(
                            onClick = { viewModel.setToUnit(unit) },
                            label = { Text("${unit.name}", fontSize = 12.sp) },
                            selected = toUnit == unit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }
                }
            }
        }
        
        // 转换区域
        // 转换输入和结果
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "单位转换",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                
                if (fromUnit != null && toUnit != null) {
                    // 输入值
                    OutlinedTextField(
                        value = unitValue,
                        onValueChange = { viewModel.setUnitValue(it) },
                        label = { Text("输入数值") },
                        suffix = { Text((fromUnit as com.slcatwujian.lztools.tools.calculator.models.Unit).symbol) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    
                    // 转换箭头
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↓",
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    // 结果显示
                    OutlinedTextField(
                        value = unitResult,
                        onValueChange = { },
                        label = { Text("转换结果") },
                        suffix = { Text((toUnit as com.slcatwujian.lztools.tools.calculator.models.Unit).symbol) },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true
                    )
                    
                    // 转换信息
                    if (unitValue.isNotEmpty() && unitResult.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "转换详情",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "$unitValue ${(fromUnit as com.slcatwujian.lztools.tools.calculator.models.Unit).name} = $unitResult ${(toUnit as com.slcatwujian.lztools.tools.calculator.models.Unit).name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    // 交换按钮
                    Button(
                        onClick = {
                            val tempUnit = fromUnit
                            viewModel.setFromUnit(toUnit!!)
                            viewModel.setToUnit(tempUnit!!)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text("交换单位")
                    }
                } else {
                    // 提示选择单位
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "请选择转换单位",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "在上方选择来源单位和目标单位",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        
        // 常用转换示例
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                    text = "常用转换",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                    )
                    
                    when (selectedCategory) {
                    UnitCategory.LENGTH -> {
                        CommonConversionExample("1 米 = 100 厘米")
                        CommonConversionExample("1 千米 = 1000 米")
                        CommonConversionExample("1 英尺 = 12 英寸")
                        CommonConversionExample("1 英里 = 1609.34 米")
                    }
                    UnitCategory.WEIGHT -> {
                        CommonConversionExample("1 千克 = 1000 克")
                        CommonConversionExample("1 吨 = 1000 千克")
                        CommonConversionExample("1 磅 = 0.453592 千克")
                        CommonConversionExample("1 盎司 = 28.3495 克")
                    }
                    UnitCategory.TEMPERATURE -> {
                        CommonConversionExample("0°C = 32°F = 273.15K")
                        CommonConversionExample("100°C = 212°F = 373.15K")
                        CommonConversionExample("20°C = 68°F = 293.15K")
                    }
                    UnitCategory.AREA -> {
                        CommonConversionExample("1 平方米 = 10000 平方厘米")
                        CommonConversionExample("1 公顷 = 10000 平方米")
                        CommonConversionExample("1 平方千米 = 100 公顷")
                    }
                    UnitCategory.VOLUME -> {
                        CommonConversionExample("1 升 = 1000 毫升")
                        CommonConversionExample("1 立方米 = 1000 升")
                        CommonConversionExample("1 加仑 = 3.78541 升")
                    }
                    UnitCategory.DIGITAL_STORAGE -> {
                        CommonConversionExample("1 KB = 1024 字节")
                        CommonConversionExample("1 MB = 1024 KB")
                        CommonConversionExample("1 GB = 1024 MB")
                        CommonConversionExample("1 TB = 1024 GB")
                    }
                    }
                }
            }
        }
    }


@Composable
private fun CommonConversionExample(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun getCategoryName(category: UnitCategory): String {
    return when (category) {
        UnitCategory.LENGTH -> "长度"
        UnitCategory.WEIGHT -> "重量"
        UnitCategory.TEMPERATURE -> "温度"
        UnitCategory.AREA -> "面积"
        UnitCategory.VOLUME -> "体积"
        UnitCategory.DIGITAL_STORAGE -> "数字存储"
    }
}