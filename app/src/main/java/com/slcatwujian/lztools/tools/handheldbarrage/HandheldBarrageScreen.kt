package com.slcatwujian.lztools.tools.handheldbarrage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandheldBarrageScreen(
    onBackClick: () -> Unit = {},
    onShowBarrage: (BarrageConfig) -> Unit = {},
    viewModel: HandheldBarrageViewModel = viewModel()
) {
    val config = viewModel.config

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("手持弹幕设置") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 文本内容输入
            OutlinedTextField(
                value = config.text,
                onValueChange = viewModel::updateText,
                label = { Text("弹幕文字") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // 文本大小调节
            Column {
                Text(
                    text = "文字大小: ${config.textSize.toInt()}sp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = config.textSize,
                    onValueChange = viewModel::updateTextSize,
                    valueRange = 12f..72f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 滚动速度调节
            Column {
                Text(
                    text = "滚动速度: ${String.format("%.1f", config.scrollSpeed)}x",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = config.scrollSpeed,
                    onValueChange = viewModel::updateScrollSpeed,
                    valueRange = 0.5f..5f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 颜色选择区域
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 文字颜色
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "文字颜色",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                    ColorPicker(
                        color = config.textColor,
                        onColorChange = viewModel::updateTextColor,
                        label = "文字"
                    )
                }

                // 背景颜色
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "背景颜色",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                    ColorPicker(
                        color = config.backgroundColor,
                        onColorChange = viewModel::updateBackgroundColor,
                        label = "背景"
                    )
                }
            }

            // 屏幕方向选择
            Column {
                Text(
                    text = "显示方向",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
                Row {
                    FilterChip(
                        onClick = { viewModel.updateIsLandscape(true) },
                        label = { Text("横屏") },
                        selected = config.isLandscape
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        onClick = { viewModel.updateIsLandscape(false) },
                        label = { Text("竖屏") },
                        selected = !config.isLandscape
                    )
                }
            }

            // 滚动开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("滚动弹幕", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = config.enableScroll,
                    onCheckedChange = viewModel::updateEnableScroll
                )
            }

            // 闪烁开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("文字闪烁", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = config.enableBlink,
                    onCheckedChange = viewModel::updateEnableBlink
                )
            }

            // 预览区域
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(config.backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = config.text,
                        color = config.textColor,
                        fontSize = (config.textSize / 2).sp
                    )
                }
            }

            // 显示弹幕按钮
            Button(
                onClick = { onShowBarrage(config) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "显示弹幕",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    label: String
) {
    var showColorDialog by remember { mutableStateOf(false) }

    Button(
        onClick = { showColorDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = Modifier.fillMaxWidth().height(40.dp)
    ) {
        Text(
            text = label,
            color = if (color.luminance() > 0.5) Color.Black else Color.White
        )
    }

    if (showColorDialog) {
        ColorPickerDialog(
            currentColor = color,
            onColorSelected = { selectedColor ->
                onColorChange(selectedColor)
                showColorDialog = false
            },
            onDismiss = { showColorDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerDialog(
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    val predefinedColors = listOf(
        Color.White, Color.Black, Color.Red, Color.Green,
        Color.Blue, Color.Yellow, Color.Cyan, Color.Magenta,
        Color(0xFF808080), Color(0xFFFF8000), Color(0xFF8000FF), Color(0xFF00FF80)
    )
    
    var selectedTab by remember { mutableStateOf(0) }
    
    // 将当前颜色转换为HSV
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(currentColor.toArgb(), hsv)
    
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    
    val customColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择颜色") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Tab选择器
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    ) {
                        Text("预设颜色", modifier = Modifier.padding(16.dp))
                    }
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    ) {
                        Text("自定义", modifier = Modifier.padding(16.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                when (selectedTab) {
                    0 -> {
                        // 预设颜色选择器
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(120.dp)
                        ) {
                            items(predefinedColors.size) { index ->
                                val color = predefinedColors[index]
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            color,
                                            CircleShape
                                        )
                                        .clickable { onColorSelected(color) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (color == currentColor) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (color.luminance() > 0.5) Color.Black else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // 自定义颜色选择器
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 颜色预览
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .background(customColor, MaterialTheme.shapes.medium)
                            )
                            
                            // HSV调色盘
                            ColorPalette(
                                hue = hue,
                                saturation = saturation,
                                value = value,
                                onHueChange = { hue = it },
                                onSaturationValueChange = { s, v -> 
                                    saturation = s
                                    value = v 
                                },
                                modifier = Modifier.size(200.dp)
                            )
                            
                            // 亮度滑块
                            Column {
                                Text("亮度: ${(value * 100).toInt()}%")
                                Slider(
                                    value = value,
                                    onValueChange = { value = it },
                                    colors = SliderDefaults.colors(
                                        thumbColor = customColor,
                                        activeTrackColor = customColor.copy(alpha = 0.7f)
                                    )
                                )
                            }
                            
                            // 应用自定义颜色按钮
                            Button(
                                onClick = { onColorSelected(customColor) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("应用此颜色")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun ColorPalette(
    hue: Float,
    saturation: Float,
    value: Float,
    onHueChange: (Float) -> Unit,
    onSaturationValueChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 色相环
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val offset = change.position - center
                            val angle = atan2(offset.y, offset.x) * 180 / PI.toFloat()
                            val normalizedAngle = if (angle < 0) angle + 360 else angle
                            onHueChange(normalizedAngle)
                        }
                    }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f
                
                // 绘制色相环
                for (angle in 0..360) {
                    val hueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(angle.toFloat(), 1f, 1f)))
                    drawArc(
                        color = hueColor,
                        startAngle = angle.toFloat() - 0.5f,
                        sweepAngle = 1f,
                        useCenter = false,
                        size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                        topLeft = Offset(center.x - radius, center.y - radius),
                        style = Stroke(width = 15.dp.toPx())
                    )
                }
                
                // 绘制当前色相指示器
                val currentAngle = hue * PI / 180
                val indicatorRadius = radius - 7.dp.toPx()
                val indicatorX = center.x + cos(currentAngle) * indicatorRadius
                val indicatorY = center.y + sin(currentAngle) * indicatorRadius
                
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = Offset(indicatorX.toFloat(), indicatorY.toFloat()),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
        
        // 饱和度/亮度方形区域
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(MaterialTheme.shapes.small)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val newSaturation = (change.position.x / size.width).coerceIn(0f, 1f)
                            val newValue = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            onSaturationValueChange(newSaturation, newValue)
                        }
                    }
            ) {
                val steps = 50
                val stepWidth = size.width / steps
                val stepHeight = size.height / steps
                
                // 绘制饱和度/亮度渐变
                for (x in 0 until steps) {
                    for (y in 0 until steps) {
                        val sat = x.toFloat() / steps
                        val val_ = 1f - (y.toFloat() / steps)
                        val color = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, val_)))
                        
                        drawRect(
                            color = color,
                            topLeft = Offset(x * stepWidth, y * stepHeight),
                            size = androidx.compose.ui.geometry.Size(stepWidth + 1, stepHeight + 1)
                        )
                    }
                }
                
                // 绘制当前选择指示器
                val indicatorX = saturation * size.width
                val indicatorY = (1f - value) * size.height
                
                drawCircle(
                    color = Color.White,
                    radius = 6.dp.toPx(),
                    center = Offset(indicatorX, indicatorY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color.Black,
                    radius = 6.dp.toPx(),
                    center = Offset(indicatorX, indicatorY),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}