package com.slcatwujian.lztools.tools.passwordgenerator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.res.painterResource
import com.slcatwujian.lztools.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordGeneratorScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var config by remember {
        mutableStateOf(
            PasswordConfig(
                length = 16,
                includeUppercase = true,
                includeLowercase = true,
                includeNumbers = true,
                includeSymbols = true,
                excludeAmbiguous = false
            )
        )
    }
    var generatedPasswords by remember { mutableStateOf<List<GeneratedPassword>>(emptyList()) }
    var showSettings by remember { mutableStateOf(false) }
    var batchCount by remember { mutableStateOf(1) }
    
    fun generatePassword() {
        val passwords = if (batchCount > 1) {
            PasswordGenerator.generateMultiplePasswords(config, batchCount)
        } else {
            listOf(PasswordGenerator.generatePassword(config))
        }
        generatedPasswords = passwords
    }
    
    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("密码", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "密码已复制到剪贴板", Toast.LENGTH_SHORT).show()
    }
    
    // 自动生成首个密码
    LaunchedEffect(config) {
        if (generatedPasswords.isEmpty()) {
            generatePassword()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("随机密码生成器") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettings = !showSettings }
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 设置面板
            AnimatedVisibility(visible = showSettings) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "密码生成设置",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // 密码长度
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "密码长度: ${config.length}",
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Slider(
                            value = config.length.toFloat(),
                            onValueChange = { config = config.copy(length = it.roundToInt()) },
                            valueRange = 4f..64f,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        // 字符类型选择
                        Text(
                            text = "包含字符类型",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        CheckboxWithLabel(
                            checked = config.includeUppercase,
                            onCheckedChange = { config = config.copy(includeUppercase = it) },
                            label = "大写字母 (A-Z)"
                        )
                        
                        CheckboxWithLabel(
                            checked = config.includeLowercase,
                            onCheckedChange = { config = config.copy(includeLowercase = it) },
                            label = "小写字母 (a-z)"
                        )
                        
                        CheckboxWithLabel(
                            checked = config.includeNumbers,
                            onCheckedChange = { config = config.copy(includeNumbers = it) },
                            label = "数字 (0-9)"
                        )
                        
                        CheckboxWithLabel(
                            checked = config.includeSymbols,
                            onCheckedChange = { config = config.copy(includeSymbols = it) },
                            label = "特殊字符 (!@#$%^&*等)"
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        
                        // 高级选项
                        CheckboxWithLabel(
                            checked = config.excludeAmbiguous,
                            onCheckedChange = { config = config.copy(excludeAmbiguous = it) },
                            label = "排除易混淆字符 (0O1lI|)"
                        )
                        
                        // 批量生成
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "批量生成数量",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        
                        OutlinedTextField(
                            value = batchCount.toString(),
                            onValueChange = { newValue ->
                                newValue.toIntOrNull()?.let { count ->
                                    if (count in 1..20) {
                                        batchCount = count
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            suffix = { Text("个") }
                        )
                        
                        Text(
                            text = "注意：建议不超过20个以获得最佳性能",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            
            // 字符集信息和生成按钮
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "字符集信息",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Text(
                        text = PasswordGenerator.getCharsetInfo(config),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    // 主要生成按钮
                    Button(
                        onClick = { generatePassword() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("生成密码")
                    }
                    
                    // 操作按钮行
                    if (generatedPasswords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (generatedPasswords.size > 1) {
                                OutlinedButton(
                                    onClick = { 
                                        val allPasswords = generatedPasswords.joinToString("\n") { it.password }
                                        copyToClipboard(allPasswords)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_content_copy),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("复制全部")
                                }
                            }
                            
                            OutlinedButton(
                                onClick = { generatedPasswords = emptyList() },
                                modifier = if (generatedPasswords.size > 1) Modifier.weight(1f) else Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("清空结果")
                            }
                        }
                    }
                }
            }
            
            // 生成的密码列表
            if (generatedPasswords.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "生成的密码",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        generatedPasswords.forEachIndexed { index, password ->
                            PasswordCard(
                                password = password,
                                index = index + 1,
                                showIndex = generatedPasswords.size > 1,
                                onCopy = { copyToClipboard(password.password) }
                            )
                            
                            if (index < generatedPasswords.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }
                
                // 安全性说明
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "安全建议",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• 不要在不安全的环境中生成密码\n• 及时保存到密码管理器中\n• 定期更换重要账户密码\n• 避免在多个账户使用相同密码",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
            
            // 本地处理提示
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3C4) // 浅黄色背景
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔒",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "隐私保护：所有密码生成均在本地设备进行，不会上传到任何服务器",
                        fontSize = 12.sp,
                        color = Color(0xFF8A6914), // 深黄色文字
                        lineHeight = 16.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CheckboxWithLabel(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PasswordCard(
    password: GeneratedPassword,
    index: Int,
    showIndex: Boolean,
    onCopy: () -> Unit
) {
    Column {
        // 密码索引（批量生成时显示）
        if (showIndex) {
            Text(
                text = "密码 #$index",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        
        // 密码文本和复制按钮
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = password.password,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onCopy,
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_content_copy),
                            contentDescription = "复制密码",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "复制此密码",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        
        // 强度和熵值信息
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "强度: ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = PasswordGenerator.getStrengthColor(password.strength)
                ) {
                    Text(
                        text = password.strength,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Text(
                text = "熵值: ${password.entropy.roundToInt()} bits",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Text(
            text = "破解时间: ${PasswordGenerator.estimateGuessingTime(password.entropy)}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}