package com.slcatwujian.lztools.tools.ipquery

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.*
import com.slcatwujian.lztools.R
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpQueryScreen(
    onBackClick: () -> Unit,
    viewModel: IpQueryViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IP查询") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // IP输入区域
            IpInputSection(
                ipInput = state.ipInput,
                onIpInputChange = viewModel::updateIpInput,
                onQueryClick = { viewModel.queryIP() },
                onAutoDetectClick = viewModel::autoDetectCurrentIP,
                onClearClick = {
                    viewModel.updateIpInput("")
                    viewModel.clearResults()
                },
                isLoading = state.isLoading,
                isAutoDetecting = state.isAutoDetecting
            )
            
            // 错误提示
            state.error?.let { error ->
                ErrorCard(
                    error = error,
                    onDismiss = viewModel::clearError
                )
            }
            
            // 加载指示器
            if (state.isLoading) {
                LoadingCard()
            }
            
            // IP信息显示
            state.ipInfo?.let { ipInfo ->
                IpInfoCard(
                    ipInfo = ipInfo,
                    onCopyClick = { text ->
                        copyToClipboard(context, text)
                        Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun IpInputSection(
    ipInput: String,
    onIpInputChange: (String) -> Unit,
    onQueryClick: () -> Unit,
    onAutoDetectClick: () -> Unit,
    onClearClick: () -> Unit,
    isLoading: Boolean,
    isAutoDetecting: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "🌐 IP地址查询",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            
            OutlinedTextField(
                value = ipInput,
                onValueChange = onIpInputChange,
                label = { Text("输入IP地址") },
                placeholder = { Text("例如: 8.8.8.8 或 2001:4860:4860::8888") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { onQueryClick() }
                ),
                trailingIcon = {
                    if (ipInput.isNotEmpty()) {
                        IconButton(onClick = onClearClick) {
                            Icon(Icons.Default.Clear, contentDescription = "清空")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && !isAutoDetecting
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAutoDetectClick,
                    enabled = !isLoading && !isAutoDetecting,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isAutoDetecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_my_location),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isAutoDetecting) "检测中..." else "检测我的IP")
                }
                
                Button(
                    onClick = onQueryClick,
                    enabled = !isLoading && !isAutoDetecting && ipInput.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isLoading) "查询中..." else "查询")
                }
            }
        }
    }
}

@Composable
private fun ErrorCard(
    error: String,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "❌ $error",
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Default.Clear,
                    contentDescription = "关闭",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("正在查询IP地理位置信息...")
        }
    }
}

@Composable
private fun IpInfoCard(
    ipInfo: IpInfo,
    onCopyClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📍 IP地址信息",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                TextButton(
                    onClick = { onCopyClick(formatIpInfoForCopy(ipInfo)) }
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
            
            InfoItem(
                label = "IP地址",
                value = ipInfo.ip,
                icon = "🌐",
                onCopyClick = onCopyClick
            )
            
            if (ipInfo.countryName.isNotEmpty()) {
                InfoItem(
                    label = "国家",
                    value = "${ipInfo.countryName} ${if (ipInfo.countryCode.isNotEmpty()) "(${ipInfo.countryCode})" else ""}",
                    icon = "🏳️",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.region.isNotEmpty()) {
                InfoItem(
                    label = "省份/地区",
                    value = ipInfo.region,
                    icon = "📍",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.city.isNotEmpty()) {
                InfoItem(
                    label = "城市",
                    value = ipInfo.city,
                    icon = "🏙️",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.latitude != 0.0 || ipInfo.longitude != 0.0) {
                InfoItem(
                    label = "经纬度",
                    value = "${ipInfo.latitude}, ${ipInfo.longitude}",
                    icon = "🗺️",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.timezone.isNotEmpty()) {
                InfoItem(
                    label = "时区",
                    value = ipInfo.timezone,
                    icon = "⏰",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.org.isNotEmpty()) {
                InfoItem(
                    label = "运营商/组织",
                    value = ipInfo.org,
                    icon = "🏢",
                    onCopyClick = onCopyClick
                )
            }
            
            if (ipInfo.asn.isNotEmpty()) {
                InfoItem(
                    label = "ASN",
                    value = ipInfo.asn,
                    icon = "🔗",
                    onCopyClick = onCopyClick
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    label: String,
    value: String,
    icon: String,
    onCopyClick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 20.sp,
            modifier = Modifier.width(32.dp)
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        IconButton(
            onClick = { onCopyClick(value) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_content_copy),
                contentDescription = "复制",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatIpInfoForCopy(ipInfo: IpInfo): String {
    return buildString {
        appendLine("IP地址: ${ipInfo.ip}")
        if (ipInfo.countryName.isNotEmpty()) {
            appendLine("国家: ${ipInfo.countryName} ${if (ipInfo.countryCode.isNotEmpty()) "(${ipInfo.countryCode})" else ""}")
        }
        if (ipInfo.region.isNotEmpty()) {
            appendLine("省份/地区: ${ipInfo.region}")
        }
        if (ipInfo.city.isNotEmpty()) {
            appendLine("城市: ${ipInfo.city}")
        }
        if (ipInfo.latitude != 0.0 || ipInfo.longitude != 0.0) {
            appendLine("经纬度: ${ipInfo.latitude}, ${ipInfo.longitude}")
        }
        if (ipInfo.timezone.isNotEmpty()) {
            appendLine("时区: ${ipInfo.timezone}")
        }
        if (ipInfo.org.isNotEmpty()) {
            appendLine("运营商/组织: ${ipInfo.org}")
        }
        if (ipInfo.asn.isNotEmpty()) {
            appendLine("ASN: ${ipInfo.asn}")
        }
    }.trimEnd()
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("IP信息", text)
    clipboard.setPrimaryClip(clip)
}