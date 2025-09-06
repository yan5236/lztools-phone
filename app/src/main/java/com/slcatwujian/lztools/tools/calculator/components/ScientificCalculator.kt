package com.slcatwujian.lztools.tools.calculator.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.slcatwujian.lztools.R
import com.slcatwujian.lztools.tools.calculator.CalculatorViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScientificCalculator(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val calculatorState by viewModel.calculatorState.collectAsStateWithLifecycle()
    
    // 主计算区域
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
            // 显示屏
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 历史记录按钮（左下角）
                    IconButton(
                        onClick = { viewModel.showHistoryDialog() },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_history),
                            contentDescription = "历史记录",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    // 计算内容区域
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        // 公式显示区域
                        if (calculatorState.expression.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState(), reverseScrolling = true),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = calculatorState.expression,
                                    fontSize = if (calculatorState.showResult) 16.sp else 20.sp,
                                    fontWeight = if (calculatorState.showResult) FontWeight.Normal else FontWeight.Medium,
                                    textAlign = TextAlign.End,
                                    color = if (calculatorState.showResult) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                        
                        // 结果显示区域
                        if (calculatorState.showResult) {
                            // 点击等号后，显示大字结果
                            Text(
                                text = calculatorState.display,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (calculatorState.previewResult.isNotEmpty()) {
                            // 实时预览结果（小字体）
                            Text(
                                text = "= ${calculatorState.previewResult}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (calculatorState.expression.isEmpty()) {
                            // 没有表达式时显示当前输入的数字
                            Text(
                                text = calculatorState.display,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            
            // 科学函数按钮区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 常数和特殊函数行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "π",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("π") },
                        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    CalculatorButton(
                        text = "e",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("e") },
                        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    CalculatorButton(
                        text = "C",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.clear() },
                        backgroundColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                    CalculatorButton(
                        text = "⌫",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.backspace() },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                
                // 三角函数行1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "sin",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("sin") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "cos",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("cos") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "tan",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("tan") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "÷",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputOperation("÷") },
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 对数和指数行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "ln",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("ln") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "log",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("log") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "√",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("sqrt") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "×",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputOperation("×") },
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 指数运算行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "x²",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("x²") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "x³",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("x³") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "1/x",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("1/x") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CalculatorButton(
                        text = "-",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputOperation("-") },
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 数字行1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "7",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("7") }
                    )
                    CalculatorButton(
                        text = "8",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("8") }
                    )
                    CalculatorButton(
                        text = "9",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("9") }
                    )
                    CalculatorButton(
                        text = "+",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputOperation("+") },
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 数字行2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "4",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("4") }
                    )
                    CalculatorButton(
                        text = "5",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("5") }
                    )
                    CalculatorButton(
                        text = "6",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("6") }
                    )
                    CalculatorButton(
                        text = "!",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.scientificFunction("!") },
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                
                // 数字行3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "1",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("1") }
                    )
                    CalculatorButton(
                        text = "2",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("2") }
                    )
                    CalculatorButton(
                        text = "3",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("3") }
                    )
                    CalculatorButton(
                        text = "(",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber("(") },
                        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                
                // 数字行4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculatorButton(
                        text = "0",
                        modifier = Modifier.weight(2f),
                        onClick = { viewModel.inputNumber("0") }
                    )
                    CalculatorButton(
                        text = ".",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber(".") }
                    )
                    CalculatorButton(
                        text = ")",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.inputNumber(")") },
                        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                
                // 等号按钮
                CalculatorButton(
                    text = "=",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    onClick = { viewModel.calculate() },
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        
        // 历史记录弹窗
        if (calculatorState.showHistoryDialog) {
            ScientificHistoryDialog(
                history = calculatorState.history,
                onDismiss = { viewModel.hideHistoryDialog() },
                onClearHistory = { viewModel.clearHistory() }
            )
        }
    }


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScientificHistoryDialog(
    history: List<String>,
    onDismiss: () -> Unit,
    onClearHistory: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.6f),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // 标题栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "计算历史",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row {
                        TextButton(
                            onClick = onClearHistory,
                            enabled = history.isNotEmpty()
                        ) {
                            Text("清空")
                        }
                        TextButton(onClick = onDismiss) {
                            Text("关闭")
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // 历史记录列表
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无历史记录",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { entry ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Text(
                                    text = entry,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(10.dp),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Card(
        modifier = modifier.height(48.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}