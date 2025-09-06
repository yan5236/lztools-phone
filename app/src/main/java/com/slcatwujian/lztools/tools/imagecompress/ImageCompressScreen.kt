package com.slcatwujian.lztools.tools.imagecompress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.tools.common.BatchImagePicker
import com.slcatwujian.lztools.tools.common.ImagePickerViewModel
import com.slcatwujian.lztools.tools.common.ImageProcessor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageCompressScreen(
    onBackClick: () -> Unit,
    imagePickerViewModel: ImagePickerViewModel = viewModel()
) {
    var quality by remember { mutableFloatStateOf(0.8f) }
    var maxWidth by remember { mutableIntStateOf(1920) }
    var maxHeight by remember { mutableIntStateOf(1080) }
    var isProcessing by remember { mutableStateOf(false) }
    var processedCount by remember { mutableIntStateOf(0) }
    var resultMessage by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imageState by imagePickerViewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("图片压缩") },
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
                        text = "压缩设置",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "图片质量: ${(quality * 100).toInt()}%",
                        fontSize = 14.sp
                    )
                    Slider(
                        value = quality,
                        onValueChange = { quality = it },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "最大宽度",
                                fontSize = 14.sp
                            )
                            OutlinedTextField(
                                value = maxWidth.toString(),
                                onValueChange = { value ->
                                    maxWidth = value.toIntOrNull() ?: maxWidth
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "最大高度",
                                fontSize = 14.sp
                            )
                            OutlinedTextField(
                                value = maxHeight.toString(),
                                onValueChange = { value ->
                                    maxHeight = value.toIntOrNull() ?: maxHeight
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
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
                                        val result = ImageProcessor.compressImage(
                                            context = context,
                                            uri = image.uri,
                                            quality = quality,
                                            maxWidth = maxWidth,
                                            maxHeight = maxHeight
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
                                    
                                    resultMessage = "压缩完成！成功处理 $successCount/${images.size} 张图片\n" +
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
                            if (isProcessing) "压缩中... ($processedCount/${imageState.selectedImages.size})" 
                            else "开始压缩"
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