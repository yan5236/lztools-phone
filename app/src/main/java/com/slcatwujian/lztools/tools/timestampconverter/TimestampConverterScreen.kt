package com.slcatwujian.lztools.tools.timestampconverter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slcatwujian.lztools.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimestampConverterScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var timestampInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf("local") }
    var useUtc by remember { mutableStateOf(false) }
    var returnMillis by remember { mutableStateOf(true) }
    
    val formats = TimestampConverter.getAvailableFormats()
    
    fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "已复制: $text", Toast.LENGTH_SHORT).show()
    }
    
    fun setCurrentTimestamp() {
        timestampInput = TimestampConverter.getCurrentTimestamp(returnMillis).toString()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("时间戳转换器") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { setCurrentTimestamp() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "获取当前时间戳")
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
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "时间格式选项",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(120.dp)
                    ) {
                        items(formats.size) { index ->
                            val (key, name) = formats[index]
                            FilterChip(
                                onClick = { selectedFormat = key },
                                label = { Text(name, fontSize = 12.sp) },
                                selected = selectedFormat == key,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Switch(
                                checked = useUtc,
                                onCheckedChange = { useUtc = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("使用UTC时间", fontSize = 14.sp)
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Switch(
                                checked = returnMillis,
                                onCheckedChange = { returnMillis = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("毫秒级", fontSize = 14.sp)
                        }
                    }
                }
            }
            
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
                            text = "时间戳转日期",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        TextButton(onClick = { setCurrentTimestamp() }) {
                            Text("当前时间戳")
                        }
                    }
                    
                    OutlinedTextField(
                        value = timestampInput,
                        onValueChange = { timestampInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("输入时间戳") },
                        placeholder = { Text("1609459200 或 1609459200000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = timestampInput.isNotEmpty() && !TimestampConverter.isValidTimestamp(timestampInput),
                        supportingText = {
                            if (timestampInput.isNotEmpty() && !TimestampConverter.isValidTimestamp(timestampInput)) {
                                Text("请输入有效的时间戳", color = MaterialTheme.colorScheme.error)
                            } else if (timestampInput.isNotEmpty()) {
                                Text("支持10位秒级或13位毫秒级时间戳")
                            }
                        }
                    )
                    
                    if (timestampInput.isNotEmpty() && TimestampConverter.isValidTimestamp(timestampInput)) {
                        val timestamp = timestampInput.toLong()
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val normalizedTimestamp = TimestampConverter.normalizeTimestamp(timestampInput)
                        normalizedTimestamp?.let {
                            val dateResult = TimestampConverter.timestampToDate(it, selectedFormat, useUtc)
                            val relativeTime = TimestampConverter.getRelativeTime(it)
                            
                            if (dateResult != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "转换结果",
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                Text(
                                                    text = dateResult,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                Text(
                                                    text = relativeTime,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                            IconButton(
                                                onClick = { copyToClipboard(dateResult, "转换结果") }
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_content_copy),
                                                    contentDescription = "复制",
                                                    modifier = Modifier.size(20.dp),
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "日期转时间戳",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("输入日期时间") },
                        placeholder = { 
                            val example = when(selectedFormat) {
                                "iso8601" -> "2024-01-01T12:00:00Z"
                                "local" -> "2024年01月01日 12:00:00"
                                "standard" -> "2024-01-01 12:00:00"
                                "us" -> "01/01/2024 12:00:00 PM"
                                "european" -> "01/01/2024 12:00:00"
                                else -> "请选择格式"
                            }
                            Text(example)
                        },
                        supportingText = {
                            Text("请按照选择的格式输入日期时间")
                        }
                    )
                    
                    if (dateInput.isNotEmpty()) {
                        val timestampResult = TimestampConverter.dateToTimestamp(dateInput, selectedFormat, returnMillis)
                        
                        if (timestampResult != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "转换结果",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = timestampResult.toString(),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = if (returnMillis) "毫秒级时间戳" else "秒级时间戳",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    IconButton(
                                        onClick = { copyToClipboard(timestampResult.toString(), "时间戳") }
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_content_copy),
                                            contentDescription = "复制",
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "日期格式不正确，请检查输入",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "常用时间戳",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    val commonTimestamps = listOf(
                        "当前时间" to TimestampConverter.getCurrentTimestamp(returnMillis),
                        "今天0点" to run {
                            val calendar = java.util.Calendar.getInstance()
                            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                            calendar.set(java.util.Calendar.MINUTE, 0)
                            calendar.set(java.util.Calendar.SECOND, 0)
                            calendar.set(java.util.Calendar.MILLISECOND, 0)
                            if (returnMillis) calendar.timeInMillis else calendar.timeInMillis / 1000
                        },
                        "Unix纪元" to if (returnMillis) 0L else 0L,
                        "2000年" to if (returnMillis) 946684800000L else 946684800L
                    )
                    
                    commonTimestamps.forEach { (name, timestamp) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = timestamp.toString(),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                TextButton(
                                    onClick = { timestampInput = timestamp.toString() }
                                ) {
                                    Text("使用", fontSize = 12.sp)
                                }
                                IconButton(
                                    onClick = { copyToClipboard(timestamp.toString(), name) }
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_content_copy),
                                        contentDescription = "复制",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        if (commonTimestamps.last() != (name to timestamp)) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }
}