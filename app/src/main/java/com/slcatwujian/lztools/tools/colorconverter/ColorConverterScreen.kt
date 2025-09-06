package com.slcatwujian.lztools.tools.colorconverter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.slcatwujian.lztools.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorConverterScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var hexInput by remember { mutableStateOf("#FF5722") }
    var rgbR by remember { mutableStateOf("255") }
    var rgbG by remember { mutableStateOf("87") }
    var rgbB by remember { mutableStateOf("34") }
    var hslH by remember { mutableStateOf("14") }
    var hslS by remember { mutableStateOf("100") }
    var hslL by remember { mutableStateOf("56") }
    
    var currentColor by remember { mutableStateOf(Color(0xFFFF5722)) }
    var isUpdatingFromHex by remember { mutableStateOf(false) }
    var isUpdatingFromRgb by remember { mutableStateOf(false) }
    var isUpdatingFromHsl by remember { mutableStateOf(false) }
    
    fun updateFromHex(updateHsv: (Float, Float, Float) -> Unit) {
        if (isUpdatingFromHex) return
        val rgb = ColorConverter.hexToRgb(hexInput)
        if (rgb != null) {
            isUpdatingFromRgb = true
            isUpdatingFromHsl = true
            
            rgbR = rgb.r.toString()
            rgbG = rgb.g.toString()
            rgbB = rgb.b.toString()
            
            val hsl = ColorConverter.rgbToHsl(rgb)
            hslH = hsl.h.roundToInt().toString()
            hslS = (hsl.s * 100).roundToInt().toString()
            hslL = (hsl.l * 100).roundToInt().toString()
            
            currentColor = ColorConverter.rgbToComposeColor(rgb)
            
            // 更新HSV调色盘位置
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(currentColor.toArgb(), hsv)
            updateHsv(hsv[0], hsv[1], hsv[2])
            
            isUpdatingFromRgb = false
            isUpdatingFromHsl = false
        }
    }
    
    fun updateFromRgb(updateHsv: (Float, Float, Float) -> Unit) {
        if (isUpdatingFromRgb) return
        val r = rgbR.toIntOrNull()?.coerceIn(0, 255)
        val g = rgbG.toIntOrNull()?.coerceIn(0, 255)
        val b = rgbB.toIntOrNull()?.coerceIn(0, 255)
        
        if (r != null && g != null && b != null) {
            isUpdatingFromHex = true
            isUpdatingFromHsl = true
            
            val rgb = RgbColor(r, g, b)
            hexInput = ColorConverter.rgbToHex(rgb)
            
            val hsl = ColorConverter.rgbToHsl(rgb)
            hslH = hsl.h.roundToInt().toString()
            hslS = (hsl.s * 100).roundToInt().toString()
            hslL = (hsl.l * 100).roundToInt().toString()
            
            currentColor = ColorConverter.rgbToComposeColor(rgb)
            
            // 更新HSV调色盘位置
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(currentColor.toArgb(), hsv)
            updateHsv(hsv[0], hsv[1], hsv[2])
            
            isUpdatingFromHex = false
            isUpdatingFromHsl = false
        }
    }
    
    fun updateFromHsl(updateHsv: (Float, Float, Float) -> Unit) {
        if (isUpdatingFromHsl) return
        val h = hslH.toFloatOrNull()?.coerceIn(0f, 360f)
        val s = hslS.toFloatOrNull()?.coerceIn(0f, 100f)?.div(100f)
        val l = hslL.toFloatOrNull()?.coerceIn(0f, 100f)?.div(100f)
        
        if (h != null && s != null && l != null) {
            isUpdatingFromHex = true
            isUpdatingFromRgb = true
            
            val hsl = HslColor(h, s, l)
            val rgb = ColorConverter.hslToRgb(hsl)
            
            hexInput = ColorConverter.rgbToHex(rgb)
            rgbR = rgb.r.toString()
            rgbG = rgb.g.toString()
            rgbB = rgb.b.toString()
            
            currentColor = ColorConverter.rgbToComposeColor(rgb)
            
            // 更新HSV调色盘位置
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(currentColor.toArgb(), hsv)
            updateHsv(hsv[0], hsv[1], hsv[2])
            
            isUpdatingFromHex = false
            isUpdatingFromRgb = false
        }
    }
    
    fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "已复制: $text", Toast.LENGTH_SHORT).show()
    }
    
    // HSV颜色选择器状态
    var hue by remember { mutableFloatStateOf(14f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var brightness by remember { mutableFloatStateOf(0.56f) }
    
    fun updateColorFromHsv(h: Float, s: Float, v: Float) {
        isUpdatingFromHex = true
        isUpdatingFromRgb = true
        isUpdatingFromHsl = true
        
        hue = h
        saturation = s
        brightness = v
        
        val color = Color.hsv(h, s, v)
        val rgb = ColorConverter.composeColorToRgb(color)
        
        hexInput = ColorConverter.rgbToHex(rgb)
        rgbR = rgb.r.toString()
        rgbG = rgb.g.toString()
        rgbB = rgb.b.toString()
        
        val hsl = ColorConverter.rgbToHsl(rgb)
        hslH = hsl.h.roundToInt().toString()
        hslS = (hsl.s * 100).roundToInt().toString()
        hslL = (hsl.l * 100).roundToInt().toString()
        
        currentColor = color
        
        isUpdatingFromHex = false
        isUpdatingFromRgb = false
        isUpdatingFromHsl = false
    }
    
    // 初始化时同步HSV值
    LaunchedEffect(Unit) {
        updateFromHex { h, s, v ->
            hue = h
            saturation = s
            brightness = v
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("颜色格式转换") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 颜色预览
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(currentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "颜色预览",
                        color = if (currentColor.luminance() > 0.5f) Color.Black else Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            // HSV 调色盘
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "调色盘",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    // 主色彩选择区域 (饱和度 vs 亮度)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(hue) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val s = (offset.x / size.width).coerceIn(0f, 1f)
                                            val v = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                                            updateColorFromHsv(hue, s, v)
                                        },
                                        onDrag = { change, _ ->
                                            val s = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val v = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                            updateColorFromHsv(hue, s, v)
                                        }
                                    )
                                }
                        ) {
                            drawColorSaturationBrightnessRect(hue)
                            
                            // 绘制选择指示器
                            val x = saturation * size.width
                            val y = (1f - brightness) * size.height
                            drawCircle(
                                color = Color.White,
                                radius = 8.dp.toPx(),
                                center = Offset(x, y),
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = Color.Black,
                                radius = 8.dp.toPx(),
                                center = Offset(x, y),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                    
                    // 色相滑块
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clip(RoundedCornerShape(15.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val h = (offset.x / size.width * 360f).coerceIn(0f, 360f)
                                            updateColorFromHsv(h, saturation, brightness)
                                        },
                                        onDrag = { change, _ ->
                                            val h = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                                            updateColorFromHsv(h, saturation, brightness)
                                        }
                                    )
                                }
                        ) {
                            drawHueBar()
                            
                            // 绘制色相指示器
                            val x = hue / 360f * size.width
                            drawLine(
                                color = Color.White,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 4.dp.toPx()
                            )
                            drawLine(
                                color = Color.Black,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                }
            }
            
            // HEX 输入
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HEX 格式",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(
                            onClick = { copyToClipboard(hexInput, "HEX") }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_content_copy),
                                contentDescription = "复制",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { 
                            hexInput = it
                            updateFromHex { h, s, v ->
                                hue = h
                                saturation = s
                                brightness = v
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("#FF5722") },
                        isError = !ColorConverter.isValidHex(hexInput)
                    )
                }
            }
            
            // RGB 输入
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RGB 格式",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(
                            onClick = { copyToClipboard("rgb($rgbR, $rgbG, $rgbB)", "RGB") }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_content_copy),
                                contentDescription = "复制",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rgbR,
                            onValueChange = { 
                                rgbR = it.filter { char -> char.isDigit() }
                                updateFromRgb { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("R") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = rgbR.toIntOrNull()?.let { it < 0 || it > 255 } ?: true
                        )
                        OutlinedTextField(
                            value = rgbG,
                            onValueChange = { 
                                rgbG = it.filter { char -> char.isDigit() }
                                updateFromRgb { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("G") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = rgbG.toIntOrNull()?.let { it < 0 || it > 255 } ?: true
                        )
                        OutlinedTextField(
                            value = rgbB,
                            onValueChange = { 
                                rgbB = it.filter { char -> char.isDigit() }
                                updateFromRgb { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("B") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = rgbB.toIntOrNull()?.let { it < 0 || it > 255 } ?: true
                        )
                    }
                }
            }
            
            // HSL 输入
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HSL 格式",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(
                            onClick = { copyToClipboard("hsl($hslH, ${hslS}%, ${hslL}%)", "HSL") }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_content_copy),
                                contentDescription = "复制",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = hslH,
                            onValueChange = { 
                                hslH = it.filter { char -> char.isDigit() }
                                updateFromHsl { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("H (0-360)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = hslH.toIntOrNull()?.let { it < 0 || it > 360 } ?: true
                        )
                        OutlinedTextField(
                            value = hslS,
                            onValueChange = { 
                                hslS = it.filter { char -> char.isDigit() }
                                updateFromHsl { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("S (0-100)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = hslS.toIntOrNull()?.let { it < 0 || it > 100 } ?: true
                        )
                        OutlinedTextField(
                            value = hslL,
                            onValueChange = { 
                                hslL = it.filter { char -> char.isDigit() }
                                updateFromHsl { h, s, v ->
                                    hue = h
                                    saturation = s
                                    brightness = v
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("L (0-100)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = hslL.toIntOrNull()?.let { it < 0 || it > 100 } ?: true
                        )
                    }
                }
            }
        }
    }
}

// 绘制HSV颜色选择器的辅助函数
private fun DrawScope.drawColorSaturationBrightnessRect(hue: Float) {
    val colors = mutableListOf<Color>()
    val positions = mutableListOf<Float>()
    
    // 创建渐变色彩
    for (i in 0..10) {
        val saturation = i / 10f
        colors.add(Color.hsv(hue, saturation, 1f))
        positions.add(saturation)
    }
    
    val horizontalGradient = Brush.horizontalGradient(
        colors = colors,
        startX = 0f,
        endX = size.width
    )
    
    // 绘制水平渐变（饱和度）
    drawRect(
        brush = horizontalGradient,
        size = size
    )
    
    // 绘制垂直渐变（亮度）
    val verticalGradient = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black),
        startY = 0f,
        endY = size.height
    )
    
    drawRect(
        brush = verticalGradient,
        size = size
    )
}

private fun DrawScope.drawHueBar() {
    val hueColors = mutableListOf<Color>()
    val positions = mutableListOf<Float>()
    
    // 创建色相渐变
    for (i in 0..360 step 30) {
        hueColors.add(Color.hsv(i.toFloat(), 1f, 1f))
        positions.add(i / 360f)
    }
    
    val hueGradient = Brush.horizontalGradient(
        colors = hueColors,
        startX = 0f,
        endX = size.width
    )
    
    drawRect(
        brush = hueGradient,
        size = size
    )
}