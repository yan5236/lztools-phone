package com.slcatwujian.lztools.tools.videoaudioextractor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoAudioExtractorScreen(
    onBackClick: () -> Unit,
    videoPickerViewModel: VideoPickerViewModel = viewModel(),
    extractorViewModel: VideoAudioExtractorViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val videoState by videoPickerViewModel.state.collectAsState()
    val extractorState by extractorViewModel.state.collectAsState()
    
    var showFormatDropdown by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("视频提取音频") },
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
            BatchVideoPicker(
                viewModel = videoPickerViewModel
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "输出设置",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "音频格式",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    ExposedDropdownMenuBox(
                        expanded = showFormatDropdown,
                        onExpandedChange = { showFormatDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = extractorState.selectedFormat.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("选择格式") },
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showFormatDropdown,
                            onDismissRequest = { showFormatDropdown = false }
                        ) {
                            AudioFormat.values().forEach { format ->
                                DropdownMenuItem(
                                    text = { 
                                        Column {
                                            Text(format.name)
                                            Text(
                                                text = getFormatDescription(format),
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        extractorViewModel.setSelectedFormat(format)
                                        showFormatDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                extractorViewModel.startExtraction(
                                    context = context,
                                    videos = videoState.selectedVideos
                                )
                            }
                        },
                        enabled = videoState.selectedVideos.isNotEmpty() && !extractorState.isProcessing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (extractorState.isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            if (extractorState.isProcessing) 
                                "提取中... (${extractorState.extractionProgress.currentIndex}/${extractorState.extractionProgress.totalCount})"
                            else "开始提取音频"
                        )
                    }
                    
                    if (extractorState.isProcessing) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "正在处理: ${extractorState.extractionProgress.currentFileName}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                LinearProgressIndicator(
                                    progress = (extractorState.extractionProgress.progress / 100.0).toFloat(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "进度: ${(extractorState.extractionProgress.progress).toInt()}%",
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "${extractorState.completedCount} 完成 / ${extractorState.failedCount} 失败",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    
                    if (extractorState.resultMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (extractorState.resultMessage.contains("失败")) 
                                    MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                text = extractorState.resultMessage,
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

private fun getFormatDescription(format: AudioFormat): String {
    return when (format) {
        AudioFormat.MP3 -> "压缩格式，文件小，兼容性好"
        AudioFormat.OGG -> "开源压缩格式，音质好"
        AudioFormat.WAV -> "无损格式，文件大，音质最佳"
        AudioFormat.AAC -> "高效压缩格式，音质好"
    }
}