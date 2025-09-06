package com.slcatwujian.lztools.tools.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.tools.calculator.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onBackClick: () -> Unit,
    viewModel: CalculatorViewModel = viewModel()
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    
    val tabs = listOf(
        "标准",
        "科学",
        "程序员",
        "日期",
        "单位",
        "汇率"
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("高级计算器") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab 选择器
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index }
                    )
                }
            }
            
            // 内容区域
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> StandardCalculator(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                    1 -> ScientificCalculator(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                    2 -> ProgrammerCalculator(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                    3 -> DateCalculator(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                    4 -> UnitConverter(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                    5 -> CurrencyConverter(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}