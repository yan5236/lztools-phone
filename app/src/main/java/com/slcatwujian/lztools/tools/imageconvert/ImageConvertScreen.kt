package com.slcatwujian.lztools.tools.imageconvert

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.tools.common.BatchImagePicker
import com.slcatwujian.lztools.tools.common.ImagePickerViewModel
import com.slcatwujian.lztools.tools.common.ImageProcessor
import kotlinx.coroutines.launch

enum class ImageFormat(val displayName: String, val extension: String, val bitmapFormat: Bitmap.CompressFormat) {
    JPEG("JPEG", ".jpg", Bitmap.CompressFormat.JPEG),
    PNG("PNG", ".png", Bitmap.CompressFormat.PNG),
    WEBP("WebP", ".webp", Bitmap.CompressFormat.WEBP_LOSSY)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageConvertScreen(
    onBackClick: () -> Unit,
    imagePickerViewModel: ImagePickerViewModel = viewModel()
) {
    var selectedFormat by remember { mutableStateOf(ImageFormat.JPEG) }
    var isProcessing by remember { mutableStateOf(false) }
    var processedCount by remember { mutableIntStateOf(0) }
    var resultMessage by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imageState by imagePickerViewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("图片格式转换") },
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
                .padding(16.dp)
        ) {
            BatchImagePicker(
                viewModel = imagePickerViewModel
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "转换设置",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "目标格式",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Column(modifier = Modifier.selectableGroup()) {
                        ImageFormat.values().forEach { format ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .selectable(
                                        selected = (format == selectedFormat),
                                        onClick = { selectedFormat = format },
                                        role = Role.RadioButton
                                    )
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (format == selectedFormat),
                                    onClick = null
                                )
                                Text(
                                    text = format.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(start = 16.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                isProcessing = true
                                processedCount = 0
                                resultMessage = ""
                                
                                try {
                                    val images = imageState.selectedImages
                                    var successCount = 0
                                    
                                    for ((index, image) in images.withIndex()) {
                                        val result = ImageProcessor.convertImageFormat(
                                            context = context,
                                            uri = image.uri,
                                            format = selectedFormat.bitmapFormat,
                                            extension = selectedFormat.extension
                                        )
                                        
                                        if (result.isSuccess) {
                                            successCount++
                                        }
                                        
                                        processedCount = index + 1
                                    }
                                    
                                    val sharedPrefs = context.getSharedPreferences("lztools_settings", android.content.Context.MODE_PRIVATE)
                                    val outputDirectory = sharedPrefs.getString("output_directory", "Android/data/com.slcatwujian.lztools/files/Pictures/lztools/")
                                    
                                    val displayPath = if (outputDirectory?.startsWith("content://") == true) {
                                        "自定义目录"
                                    } else {
                                        outputDirectory ?: "默认目录"
                                    }
                                    
                                    resultMessage = "转换完成！成功处理 $successCount/${images.size} 张图片\n" +
                                            "目标格式：${selectedFormat.displayName}\n" +
                                            "文件保存在：$displayPath"
                                } catch (e: Exception) {
                                    resultMessage = "处理失败：${e.message}"
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        enabled = imageState.selectedImages.isNotEmpty() && !isProcessing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            if (isProcessing) "转换中... ($processedCount/${imageState.selectedImages.size})" 
                            else "开始转换"
                        )
                    }
                    
                    if (resultMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (resultMessage.contains("失败")) 
                                    MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                text = resultMessage,
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}