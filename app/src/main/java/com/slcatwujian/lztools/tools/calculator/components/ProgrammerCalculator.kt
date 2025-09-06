package com.slcatwujian.lztools.tools.calculator.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slcatwujian.lztools.tools.calculator.CalculatorViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgrammerCalculator(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val programmerValue by viewModel.programmerValue.collectAsStateWithLifecycle()
    val currentBase by viewModel.currentBase.collectAsStateWithLifecycle()
    var inputValue by remember { mutableStateOf("0") }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 进制转换显示区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "进制转换",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // 二进制显示
                BaseDisplay(
                    label = "BIN",
                    value = programmerValue.toString(2),
                    isSelected = currentBase == 2,
                    onClick = { viewModel.setBase(2) }
                )
                
                // 八进制显示
                BaseDisplay(
                    label = "OCT",
                    value = programmerValue.toString(8),
                    isSelected = currentBase == 8,
                    onClick = { viewModel.setBase(8) }
                )
                
                // 十进制显示
                BaseDisplay(
                    label = "DEC",
                    value = programmerValue.toString(10),
                    isSelected = currentBase == 10,
                    onClick = { viewModel.setBase(10) }
                )
                
                // 十六进制显示
                BaseDisplay(
                    label = "HEX",
                    value = programmerValue.toString(16).uppercase(),
                    isSelected = currentBase == 16,
                    onClick = { viewModel.setBase(16) }
                )
            }
        }
        
        // 当前输入值
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "当前值 ($currentBase 进制)",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SelectionContainer {
                    Text(
                        text = when (currentBase) {
                            2 -> programmerValue.toString(2)
                            8 -> programmerValue.toString(8)
                            16 -> programmerValue.toString(16).uppercase()
                            else -> programmerValue.toString()
                        },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
        
        // 输入区域
        OutlinedTextField(
            value = inputValue,
            onValueChange = { newValue ->
                inputValue = newValue
                try {
                    val value = when (currentBase) {
                        2 -> newValue.toLong(2)
                        8 -> newValue.toLong(8)
                        16 -> newValue.toLong(16)
                        else -> newValue.toLong()
                    }
                    viewModel.setProgrammerValue(value)
                } catch (e: NumberFormatException) {
                    // 忽略无效输入
                }
            },
            label = { Text("输入数值") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        // 数字按钮区域（根据当前进制显示相应按钮）
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "数字输入",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                when (currentBase) {
                    2 -> BinaryButtons { digit ->
                        inputValue = if (inputValue == "0") digit else inputValue + digit
                        viewModel.setProgrammerValue(inputValue.toLong(2))
                    }
                    8 -> OctalButtons { digit ->
                        inputValue = if (inputValue == "0") digit else inputValue + digit
                        viewModel.setProgrammerValue(inputValue.toLong(8))
                    }
                    10 -> DecimalButtons { digit ->
                        inputValue = if (inputValue == "0") digit else inputValue + digit
                        viewModel.setProgrammerValue(inputValue.toLong())
                    }
                    16 -> HexButtons { digit ->
                        inputValue = if (inputValue == "0") digit else inputValue + digit
                        viewModel.setProgrammerValue(inputValue.toLong(16))
                    }
                }
                
                // 清除按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            inputValue = "0"
                            viewModel.setProgrammerValue(0L)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text("清除")
                    }
                    
                    Button(
                        onClick = {
                            inputValue = inputValue.dropLast(1).ifEmpty { "0" }
                            try {
                                val value = when (currentBase) {
                                    2 -> inputValue.toLong(2)
                                    8 -> inputValue.toLong(8)
                                    16 -> inputValue.toLong(16)
                                    else -> inputValue.toLong()
                                }
                                viewModel.setProgrammerValue(value)
                            } catch (e: NumberFormatException) {
                                viewModel.setProgrammerValue(0L)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text("删除")
                    }
                }
            }
        }
        
        // 位运算区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "位运算",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BitwiseButton(
                        text = "AND",
                        modifier = Modifier.weight(1f)
                    ) { /* 实现位与操作 */ }
                    
                    BitwiseButton(
                        text = "OR",
                        modifier = Modifier.weight(1f)
                    ) { /* 实现位或操作 */ }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BitwiseButton(
                        text = "XOR",
                        modifier = Modifier.weight(1f)
                    ) { /* 实现位异或操作 */ }
                    
                    BitwiseButton(
                        text = "NOT",
                        modifier = Modifier.weight(1f)
                    ) {
                        val notValue = programmerValue.inv()
                        viewModel.setProgrammerValue(notValue)
                        inputValue = when (currentBase) {
                            2 -> notValue.toString(2)
                            8 -> notValue.toString(8)
                            16 -> notValue.toString(16)
                            else -> notValue.toString()
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BitwiseButton(
                        text = "<<",
                        modifier = Modifier.weight(1f)
                    ) {
                        val shiftedValue = programmerValue shl 1
                        viewModel.setProgrammerValue(shiftedValue)
                        inputValue = when (currentBase) {
                            2 -> shiftedValue.toString(2)
                            8 -> shiftedValue.toString(8)
                            16 -> shiftedValue.toString(16)
                            else -> shiftedValue.toString()
                        }
                    }
                    
                    BitwiseButton(
                        text = ">>",
                        modifier = Modifier.weight(1f)
                    ) {
                        val shiftedValue = programmerValue shr 1
                        viewModel.setProgrammerValue(shiftedValue)
                        inputValue = when (currentBase) {
                            2 -> shiftedValue.toString(2)
                            8 -> shiftedValue.toString(8)
                            16 -> shiftedValue.toString(16)
                            else -> shiftedValue.toString()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaseDisplay(
    label: String,
    value: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            SelectionContainer {
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BinaryButtons(onDigitClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DigitButton("0", Modifier.weight(1f), onDigitClick)
        DigitButton("1", Modifier.weight(1f), onDigitClick)
    }
}

@Composable
private fun OctalButtons(onDigitClick: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0..3) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 4..7) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
    }
}

@Composable
private fun DecimalButtons(onDigitClick: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 1..3) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 4..6) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 7..9) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            DigitButton("0", Modifier.weight(1f), onDigitClick)
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun HexButtons(onDigitClick: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0..3) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 4..7) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 8..9) {
                DigitButton(i.toString(), Modifier.weight(1f), onDigitClick)
            }
            listOf("A", "B").forEach { digit ->
                DigitButton(digit, Modifier.weight(1f), onDigitClick)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("C", "D", "E", "F").forEach { digit ->
                DigitButton(digit, Modifier.weight(1f), onDigitClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DigitButton(
    digit: String,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit
) {
    Card(
        onClick = { onClick(digit) },
        modifier = modifier.height(40.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = digit,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BitwiseButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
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