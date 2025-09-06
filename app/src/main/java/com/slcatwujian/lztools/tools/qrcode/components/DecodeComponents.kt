package com.slcatwujian.lztools.tools.qrcode.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slcatwujian.lztools.tools.qrcode.QRCodeDecoder
import com.slcatwujian.lztools.tools.qrcode.QRContentType
import com.slcatwujian.lztools.tools.qrcode.WiFiConnectionStatus

@Composable
fun DecodeActionsCard(
    onScanQRCode: () -> Unit,
    onSelectImage: () -> Unit,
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
                text = "扫描二维码",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "选择扫描方式",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onScanQRCode,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = com.slcatwujian.lztools.R.drawable.ic_camera
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("拍照扫描")
                }
                
                OutlinedButton(
                    onClick = onSelectImage,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = com.slcatwujian.lztools.R.drawable.ic_image
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("选择图片")
                }
            }
            
            // 使用提示
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "📱 使用提示:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "• 确保二维码清晰完整\n• 避免反光和阴影\n• 保持适当的扫描距离\n• 支持各种二维码格式",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun DecodingCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    strokeWidth = 4.dp
                )
                Text(
                    text = "正在识别二维码...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "请稍候",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DecodeResultCard(
    result: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onClear: () -> Unit,
    onOpenLink: ((String) -> Unit)? = null,
    wifiConnectionStatus: WiFiConnectionStatus = WiFiConnectionStatus.Idle,
    onConnectWiFi: ((String) -> Unit)? = null,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "识别结果",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Row {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "清除结果",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // 结果类型检测
            val resultType = detectResultType(result)
            
            if (resultType != "纯文本") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = "类型: $resultType",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            
            // 结果内容显示
            SelectionContainer {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "内容:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            // 结果统计信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "字符数: ${result.length}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = "字节数: ${result.toByteArray().size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // 操作按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCopy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = com.slcatwujian.lztools.R.drawable.ic_content_copy
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("复制")
                }
                
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = com.slcatwujian.lztools.R.drawable.ic_share
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("分享")
                }
            }
            
            // WiFi二维码的特殊显示
            if (resultType == "WiFi网络") {
                val wifiInfo = QRCodeDecoder.parseWiFiContent(result)
                if (wifiInfo != null) {
                    WiFiInfoCard(
                        wifiInfo = wifiInfo,
                        connectionStatus = wifiConnectionStatus,
                        onConnect = { onConnectWiFi?.invoke(result) },
                        onCopy = { content -> onCopy() }
                    )
                }
            } else {
                // 特殊内容类型的快捷操作
                when (resultType) {
                    "网址链接" -> {
                        Button(
                            onClick = { 
                                onOpenLink?.invoke(result)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text("🔗")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("打开链接")
                        }
                    }
                    "电话号码" -> {
                        Button(
                            onClick = { 
                                // 在这里可以添加拨打电话的逻辑
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text("📞")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("拨打电话")
                        }
                    }
                    "电子邮件" -> {
                        Button(
                            onClick = { 
                                // 在这里可以添加发送邮件的逻辑
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text("✉️")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("发送邮件")
                        }
                    }
                }
            }
        }
    }
}

private fun detectResultType(content: String): String {
    return when {
        content.startsWith("http://") || content.startsWith("https://") -> "网址链接"
        content.startsWith("mailto:") -> "电子邮件"
        content.startsWith("tel:") -> "电话号码"
        content.startsWith("sms:") -> "短信"
        content.startsWith("WIFI:") -> "WiFi网络"
        content.startsWith("BEGIN:VCARD") -> "联系人"
        content.startsWith("geo:") -> "地理位置"
        content.matches(Regex("^\\+?[\\d\\s\\-()]+$")) -> "可能是电话号码"
        content.matches(Regex("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) -> "可能是邮箱地址"
        else -> "纯文本"
    }
}