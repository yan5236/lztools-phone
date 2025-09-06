package com.slcatwujian.lztools.tools.qrcode.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

@Composable
fun StyleSettingsCard(
    size: Int,
    foregroundColor: Int,
    backgroundColor: Int,
    errorCorrection: ErrorCorrectionLevel,
    margin: Int,
    logo: Bitmap?,
    onSizeChange: (Int) -> Unit,
    onColorsChange: (Int, Int) -> Unit,
    onErrorCorrectionChange: (ErrorCorrectionLevel) -> Unit,
    onMarginChange: (Int) -> Unit,
    onLogoChange: (Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "样式设置",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            // 二维码尺寸设置
            SizeSelector(
                size = size, 
                onSizeChange = onSizeChange
            )
            
            // 颜色设置
            ColorSelector(
                foregroundColor = foregroundColor,
                backgroundColor = backgroundColor,
                onColorsChange = onColorsChange
            )
            
            // 容错级别设置
            ErrorCorrectionSelector(
                errorCorrection = errorCorrection,
                onErrorCorrectionChange = onErrorCorrectionChange
            )
            
            // 边距设置
            MarginSelector(
                margin = margin,
                onMarginChange = onMarginChange
            )
            
            // Logo设置
            LogoSelector(
                logo = logo,
                onLogoChange = onLogoChange
            )
        }
    }
}

@Composable
private fun SizeSelector(
    size: Int,
    onSizeChange: (Int) -> Unit
) {
    Column {
        Text(
            text = "二维码尺寸: ${size}px",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // 预设尺寸快捷选择
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            val presetSizes = listOf(256, 512, 768, 1024)
            items(presetSizes) { presetSize ->
                FilterChip(
                    onClick = { onSizeChange(presetSize) },
                    label = { Text("${presetSize}px") },
                    selected = size == presetSize
                )
            }
        }
        
        // 滑块精确调整
        Slider(
            value = size.toFloat(),
            onValueChange = { onSizeChange(it.toInt()) },
            valueRange = 128f..1024f,
            steps = 31,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ColorSelector(
    foregroundColor: Int,
    backgroundColor: Int,
    onColorsChange: (Int, Int) -> Unit
) {
    var showColorDialog by remember { mutableStateOf(false) }
    var editingForeground by remember { mutableStateOf(true) }
    
    Column {
        Text(
            text = "颜色设置",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 前景色选择
            ColorPreviewButton(
                label = "前景色",
                color = foregroundColor,
                onClick = {
                    editingForeground = true
                    showColorDialog = true
                },
                modifier = Modifier.weight(1f)
            )
            
            // 背景色选择
            ColorPreviewButton(
                label = "背景色",
                color = backgroundColor,
                onClick = {
                    editingForeground = false
                    showColorDialog = true
                },
                modifier = Modifier.weight(1f)
            )
        }
        
        // 快捷颜色组合
        Text(
            text = "快捷组合",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val colorCombinations = listOf(
                "经典黑白" to (android.graphics.Color.BLACK to android.graphics.Color.WHITE),
                "白色黑底" to (android.graphics.Color.WHITE to android.graphics.Color.BLACK),
                "蓝色白底" to (android.graphics.Color.BLUE to android.graphics.Color.WHITE),
                "红色白底" to (android.graphics.Color.RED to android.graphics.Color.WHITE)
            )
            
            items(colorCombinations) { (name, colors) ->
                FilterChip(
                    onClick = { onColorsChange(colors.first, colors.second) },
                    label = { Text(name) },
                    selected = foregroundColor == colors.first && backgroundColor == colors.second
                )
            }
        }
    }
    
    if (showColorDialog) {
        ColorPickerDialog(
            title = if (editingForeground) "选择前景色" else "选择背景色",
            currentColor = if (editingForeground) foregroundColor else backgroundColor,
            onColorSelected = { color ->
                if (editingForeground) {
                    onColorsChange(color, backgroundColor)
                } else {
                    onColorsChange(foregroundColor, color)
                }
                showColorDialog = false
            },
            onDismiss = { showColorDialog = false }
        )
    }
}

@Composable
private fun ErrorCorrectionSelector(
    errorCorrection: ErrorCorrectionLevel,
    onErrorCorrectionChange: (ErrorCorrectionLevel) -> Unit
) {
    Column {
        Text(
            text = "容错级别",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "级别越高，二维码越能承受损坏，但密度会增加",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        val levels = listOf(
            ErrorCorrectionLevel.L to "低 (7%)",
            ErrorCorrectionLevel.M to "中 (15%)",
            ErrorCorrectionLevel.Q to "高 (25%)",
            ErrorCorrectionLevel.H to "最高 (30%)"
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(levels) { (level, label) ->
                FilterChip(
                    onClick = { onErrorCorrectionChange(level) },
                    label = { Text(label) },
                    selected = errorCorrection == level
                )
            }
        }
    }
}

@Composable
private fun MarginSelector(
    margin: Int,
    onMarginChange: (Int) -> Unit
) {
    Column {
        Text(
            text = "边距: ${margin}px",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "边距是二维码周围的空白区域，建议保持适当边距以便识别",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // 预设边距快捷选择
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            val presetMargins = listOf(0, 4, 8, 16)
            items(presetMargins) { presetMargin ->
                FilterChip(
                    onClick = { onMarginChange(presetMargin) },
                    label = { Text("${presetMargin}px") },
                    selected = margin == presetMargin
                )
            }
        }
        
        // 滑块精确调整
        Slider(
            value = margin.toFloat(),
            onValueChange = { onMarginChange(it.toInt()) },
            valueRange = 0f..32f,
            steps = 15,
            modifier = Modifier.fillMaxWidth()
        )
    }
}