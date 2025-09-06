package com.slcatwujian.lztools.tools.qrcode.components

import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.math.*

@Composable
fun ColorPreviewButton(
    label: String,
    color: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(color)
            ),
            modifier = Modifier.fillMaxWidth().height(40.dp)
        ) {
            Text(
                text = "选择颜色",
                color = if (androidx.compose.ui.graphics.Color(color).luminance() > 0.5) {
                    androidx.compose.ui.graphics.Color.Black
                } else {
                    androidx.compose.ui.graphics.Color.White
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerDialog(
    title: String,
    currentColor: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    // 预设颜色，参考手持弹幕的配色
    val predefinedColors = listOf(
        Color.WHITE, Color.BLACK, Color.RED, Color.GREEN,
        Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA,
        Color.parseColor("#808080"), Color.parseColor("#FF8000"), 
        Color.parseColor("#8000FF"), Color.parseColor("#00FF80")
    )
    
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // 将当前颜色转换为HSV
    val hsv = FloatArray(3)
    Color.colorToHSV(currentColor, hsv)
    
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    
    val customColor = androidx.compose.ui.graphics.Color(Color.HSVToColor(floatArrayOf(hue, saturation, value)))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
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
                                            androidx.compose.ui.graphics.Color(color),
                                            CircleShape
                                        )
                                        .clickable { onColorSelected(color) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (color == currentColor) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (androidx.compose.ui.graphics.Color(color).luminance() > 0.5) {
                                                androidx.compose.ui.graphics.Color.Black
                                            } else {
                                                androidx.compose.ui.graphics.Color.White
                                            }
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
                                onClick = { onColorSelected(customColor.toArgb()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("应用此颜色")
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 操作按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("取消")
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPalette(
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
                    val hueColor = androidx.compose.ui.graphics.Color(Color.HSVToColor(floatArrayOf(angle.toFloat(), 1f, 1f)))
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
                    color = androidx.compose.ui.graphics.Color.White,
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
                        val color = androidx.compose.ui.graphics.Color(Color.HSVToColor(floatArrayOf(hue, sat, val_)))
                        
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
                    color = androidx.compose.ui.graphics.Color.White,
                    radius = 6.dp.toPx(),
                    center = Offset(indicatorX, indicatorY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = androidx.compose.ui.graphics.Color.Black,
                    radius = 6.dp.toPx(),
                    center = Offset(indicatorX, indicatorY),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}