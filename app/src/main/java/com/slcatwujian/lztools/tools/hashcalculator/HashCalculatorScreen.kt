package com.slcatwujian.lztools.tools.hashcalculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.slcatwujian.lztools.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HashCalculatorScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var textInput by remember { mutableStateOf("") }
    var textHashResults by remember { mutableStateOf<List<HashResult>>(emptyList()) }
    var fileHashResults by remember { mutableStateOf<List<HashResult>>(emptyList()) }
    var isCalculating by remember { mutableStateOf(false) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var selectedFileSize by remember { mutableStateOf<Long?>(null) }
    
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                isCalculating = true
                try {
                    val cursor = context.contentResolver.query(selectedUri, null, null, null, null)
                    var fileName = "未知文件"
                    var fileSize = 0L
                    
                    cursor?.use {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
                        
                        if (it.moveToFirst()) {
                            if (nameIndex >= 0) fileName = it.getString(nameIndex)
                            if (sizeIndex >= 0) fileSize = it.getLong(sizeIndex)
                        }
                    }
                    
                    selectedFileName = fileName
                    selectedFileSize = fileSize
                    
                    val results = HashCalculator.calculateAllFileHashes(context, selectedUri, fileName)
                    fileHashResults = results
                } catch (e: Exception) {
                    Toast.makeText(context, "文件处理失败: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isCalculating = false
                }
            }
        }
    }
    
    fun calculateTextHashes() {
        if (textInput.isNotBlank()) {
            isCalculating = true
            coroutineScope.launch {
                textHashResults = HashCalculator.calculateAllTextHashes(textInput)
                isCalculating = false
            }
        }
    }
    
    fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "已复制 $label", Toast.LENGTH_SHORT).show()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("哈希计算器") },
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
            // Tab 切换
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("文本哈希") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("文件哈希") }
                )
            }
            
            when (selectedTabIndex) {
                0 -> TextHashTab(
                    textInput = textInput,
                    onTextInputChange = { textInput = it },
                    onCalculate = { calculateTextHashes() },
                    results = textHashResults,
                    isCalculating = isCalculating,
                    onCopy = { text, label -> copyToClipboard(text, label) }
                )
                1 -> FileHashTab(
                    onSelectFile = { filePickerLauncher.launch("*/*") },
                    results = fileHashResults,
                    isCalculating = isCalculating,
                    selectedFileName = selectedFileName,
                    selectedFileSize = selectedFileSize,
                    onCopy = { text, label -> copyToClipboard(text, label) }
                )
            }
        }
    }
}

@Composable
private fun TextHashTab(
    textInput: String,
    onTextInputChange: (String) -> Unit,
    onCalculate: () -> Unit,
    results: List<HashResult>,
    isCalculating: Boolean,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 输入区域
        Card {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "输入文本",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = textInput,
                    onValueChange = onTextInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    placeholder = { Text("在此输入要计算哈希值的文本...") },
                    maxLines = 5
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCalculate,
                        enabled = textInput.isNotBlank() && !isCalculating,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isCalculating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("计算哈希")
                    }
                    
                    OutlinedButton(
                        onClick = { onTextInputChange("") },
                        enabled = !isCalculating
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("清空")
                    }
                }
            }
        }
        
        // 结果显示
        if (results.isNotEmpty()) {
            Text(
                text = "哈希结果",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { result ->
                    HashResultCard(
                        result = result,
                        onCopy = onCopy
                    )
                }
            }
        }
    }
}

@Composable
private fun FileHashTab(
    onSelectFile: () -> Unit,
    results: List<HashResult>,
    isCalculating: Boolean,
    selectedFileName: String?,
    selectedFileSize: Long?,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 文件选择区域
        Card {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "选择文件",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Button(
                    onClick = onSelectFile,
                    enabled = !isCalculating,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("选择文件")
                }
                
                // 文件信息显示
                selectedFileName?.let { fileName ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "已选择文件: $fileName",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            selectedFileSize?.let { size ->
                                Text(
                                    text = "文件大小: ${HashCalculator.formatFileSize(size)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "预计计算时间: ${HashCalculator.estimateHashingTime(size)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
                
                if (isCalculating) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("正在计算哈希值...")
                    }
                }
            }
        }
        
        // 结果显示
        if (results.isNotEmpty()) {
            Text(
                text = "哈希结果",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { result ->
                    HashResultCard(
                        result = result,
                        onCopy = onCopy
                    )
                }
            }
        }
    }
}

@Composable
private fun HashResultCard(
    result: HashResult,
    onCopy: (String, String) -> Unit
) {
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
                    text = result.algorithm.displayName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = { onCopy(result.hash, result.algorithm.displayName) }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_content_copy),
                        contentDescription = "复制",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            SelectionContainer {
                Text(
                    text = result.hash,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth(),
                    lineHeight = 20.sp
                )
            }
        }
    }
}