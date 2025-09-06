package com.slcatwujian.lztools.tools.calculator.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slcatwujian.lztools.tools.calculator.CalculatorViewModel
import com.slcatwujian.lztools.tools.calculator.logic.DateCalculations
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalculator(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val dateResult by viewModel.dateResult.collectAsStateWithLifecycle()
    val dateError by viewModel.dateError.collectAsStateWithLifecycle()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("日期差值", "日期加减", "工作日计算", "其他功能")
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab 选择
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    text = { Text(title, fontSize = 12.sp) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index }
                )
            }
        }
        
        // 错误显示
        dateError?.let { error ->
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
        
        when (selectedTab) {
            0 -> DateDifferenceTab(viewModel, dateResult)
            1 -> DateAddSubtractTab(viewModel)
            2 -> WorkdaysTab(viewModel)
            3 -> OtherFunctionsTab(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDifferenceTab(
    viewModel: CalculatorViewModel,
    dateResult: com.slcatwujian.lztools.tools.calculator.models.DateCalculationResult?
) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "计算两个日期之间的差值",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("开始日期") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = endDate,
                onValueChange = { endDate = it },
                label = { Text("结束日期") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Button(
                onClick = {
                    if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
                        viewModel.calculateDateDifference(startDate, endDate)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = startDate.isNotEmpty() && endDate.isNotEmpty()
            ) {
                Text("计算差值")
            }
            
            dateResult?.let { result ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "计算结果",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text("年数：${result.years}")
                        Text("月数：${result.months}")
                        Text("天数：${result.days}")
                        Text("总天数：${result.totalDays}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateAddSubtractTab(viewModel: CalculatorViewModel) {
    var inputDate by remember { mutableStateOf("") }
    var daysToAdd by remember { mutableStateOf("") }
    var monthsToAdd by remember { mutableStateOf("") }
    var yearsToAdd by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }
    
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "日期加减计算",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = inputDate,
                onValueChange = { inputDate = it },
                label = { Text("基准日期") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = daysToAdd,
                    onValueChange = { daysToAdd = it },
                    label = { Text("天数") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = monthsToAdd,
                    onValueChange = { monthsToAdd = it },
                    label = { Text("月数") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = yearsToAdd,
                    onValueChange = { yearsToAdd = it },
                    label = { Text("年数") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            
            Text(
                text = "正数为加，负数为减",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Button(
                onClick = {
                    if (inputDate.isNotEmpty()) {
                        try {
                            var tempResult = inputDate
                            
                            if (daysToAdd.isNotEmpty()) {
                                tempResult = viewModel.addDaysToDate(tempResult, daysToAdd.toInt()) ?: tempResult
                            }
                            if (monthsToAdd.isNotEmpty()) {
                                tempResult = DateCalculations.addMonthsToDate(tempResult, monthsToAdd.toInt())
                            }
                            if (yearsToAdd.isNotEmpty()) {
                                tempResult = DateCalculations.addYearsToDate(tempResult, yearsToAdd.toInt())
                            }
                            
                            result = tempResult
                        } catch (e: Exception) {
                            result = "计算错误: ${e.message}"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = inputDate.isNotEmpty() && 
                         (daysToAdd.isNotEmpty() || monthsToAdd.isNotEmpty() || yearsToAdd.isNotEmpty())
            ) {
                Text("计算结果")
            }
            
            result?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "计算结果",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(res)
                        Text(
                            text = DateCalculations.formatDateWithWeekday(res),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkdaysTab(viewModel: CalculatorViewModel) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var workdaysResult by remember { mutableStateOf<Int?>(null) }
    
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "工作日计算",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "计算两个日期之间的工作日数量（排除周末）",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("开始日期") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = endDate,
                onValueChange = { endDate = it },
                label = { Text("结束日期") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Button(
                onClick = {
                    if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
                        try {
                            workdaysResult = DateCalculations.calculateWorkdays(startDate, endDate)
                        } catch (e: Exception) {
                            workdaysResult = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = startDate.isNotEmpty() && endDate.isNotEmpty()
            ) {
                Text("计算工作日")
            }
            
            workdaysResult?.let { days ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "工作日数量",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "$days 天",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OtherFunctionsTab(viewModel: CalculatorViewModel) {
    var queryDate by remember { mutableStateOf("") }
    var dayOfWeekResult by remember { mutableStateOf<String?>(null) }
    var yearInput by remember { mutableStateOf("") }
    var monthInput by remember { mutableStateOf("") }
    var yearInfoResult by remember { mutableStateOf<String?>(null) }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 星期几查询
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "查询星期几",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                OutlinedTextField(
                    value = queryDate,
                    onValueChange = { queryDate = it },
                    label = { Text("查询日期") },
                    placeholder = { Text("yyyy-MM-dd") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Button(
                    onClick = {
                        if (queryDate.isNotEmpty()) {
                            dayOfWeekResult = viewModel.getDayOfWeek(queryDate)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = queryDate.isNotEmpty()
                ) {
                    Text("查询星期几")
                }
                
                dayOfWeekResult?.let { result ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = result,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        
        // 年月信息查询
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "年月信息查询",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { yearInput = it },
                        label = { Text("年份") },
                        placeholder = { Text("2024") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = monthInput,
                        onValueChange = { monthInput = it },
                        label = { Text("月份") },
                        placeholder = { Text("1-12") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                Button(
                    onClick = {
                        try {
                            val year = yearInput.toInt()
                            val isLeapYear = DateCalculations.isLeapYear(year)
                            val daysInYear = DateCalculations.getDaysInYear(year)
                            
                            var result = "年份 $year：\n"
                            result += if (isLeapYear) "是闰年\n" else "不是闰年\n"
                            result += "共 $daysInYear 天\n"
                            
                            if (monthInput.isNotEmpty()) {
                                val month = monthInput.toInt()
                                if (month in 1..12) {
                                    val daysInMonth = DateCalculations.getDaysInMonth(year, month)
                                    result += "$month 月有 $daysInMonth 天"
                                } else {
                                    result += "月份输入错误（应为1-12）"
                                }
                            }
                            
                            yearInfoResult = result
                        } catch (e: Exception) {
                            yearInfoResult = "输入错误：${e.message}"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = yearInput.isNotEmpty()
                ) {
                    Text("查询信息")
                }
                
                yearInfoResult?.let { result ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = result,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
        
        // 当前日期显示
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "今天",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = DateCalculations.getCurrentDate(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = DateCalculations.formatDateWithWeekday(DateCalculations.getCurrentDate()),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}