package com.slcatwujian.lztools.tools.qrcode.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.slcatwujian.lztools.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slcatwujian.lztools.tools.qrcode.WiFiInfo
import com.slcatwujian.lztools.tools.qrcode.WiFiConnectionStatus
import com.slcatwujian.lztools.tools.qrcode.WiFiConnector

@Composable
fun WiFiInfoCard(
    wifiInfo: WiFiInfo,
    connectionStatus: WiFiConnectionStatus = WiFiConnectionStatus.Idle,
    onConnect: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPassword by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 标题区域
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wifi),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "WiFi 网络信息",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                // 连接状态指示器
                ConnectionStatusIndicator(status = connectionStatus)
            }
            
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            
            // 网络信息区域
            WiFiInfoSection(
                wifiInfo = wifiInfo,
                showPassword = showPassword,
                onTogglePasswordVisibility = { showPassword = !showPassword },
                onCopy = onCopy
            )
            
            // 连接按钮区域
            ConnectionButtonSection(
                connectionStatus = connectionStatus,
                onConnect = onConnect,
                isPasswordProtected = wifiInfo.password.isNotEmpty()
            )
        }
    }
}

@Composable
private fun ConnectionStatusIndicator(status: WiFiConnectionStatus) {
    val (color, text) = when (status) {
        is WiFiConnectionStatus.Idle -> MaterialTheme.colorScheme.outline to "待连接"
        is WiFiConnectionStatus.Connecting -> MaterialTheme.colorScheme.primary to "连接中..."
        is WiFiConnectionStatus.Connected -> Color(0xFF4CAF50) to "已连接"
        is WiFiConnectionStatus.Failed -> Color(0xFFFF5252) to "连接失败"
        is WiFiConnectionStatus.Disconnected -> MaterialTheme.colorScheme.outline to "已断开"
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (status is WiFiConnectionStatus.Connecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.5.dp,
                    color = color
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = color,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun WiFiInfoSection(
    wifiInfo: WiFiInfo,
    showPassword: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    onCopy: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 网络名称
        WiFiInfoRow(
            label = "网络名称 (SSID)",
            value = wifiInfo.ssid,
            onCopy = { onCopy(wifiInfo.ssid) }
        )
        
        // 安全类型
        WiFiInfoRow(
            label = "安全类型",
            value = formatSecurityType(wifiInfo.security),
            iconRes = if (wifiInfo.password.isNotEmpty()) R.drawable.ic_security else R.drawable.ic_lock_open
        )
        
        // 密码（如果有）
        if (wifiInfo.password.isNotEmpty()) {
            WiFiPasswordRow(
                password = wifiInfo.password,
                showPassword = showPassword,
                onToggleVisibility = onTogglePasswordVisibility,
                onCopy = { onCopy(wifiInfo.password) }
            )
        }
        
        // 隐藏网络
        if (wifiInfo.hidden) {
            WiFiInfoRow(
                label = "网络类型",
                value = "隐藏网络"
            )
        }
        
        // 安全提示
        if (wifiInfo.security.uppercase() == "WEP") {
            SecurityWarningCard()
        }
    }
}

@Composable
private fun WiFiInfoRow(
    label: String,
    value: String,
    iconRes: Int? = null,
    onCopy: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                iconRes?.let {
                    Icon(
                        painter = painterResource(id = it),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        
        onCopy?.let {
            TextButton(
                onClick = it,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "复制",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun WiFiPasswordRow(
    password: String,
    showPassword: Boolean,
    onToggleVisibility: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "网络密码",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_security),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (showPassword) password else "•".repeat(password.length),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onToggleVisibility,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(id = if (showPassword) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                    contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            TextButton(
                onClick = onCopy,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "复制",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SecurityWarningCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚠️",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "WEP 加密不够安全，建议使用 WPA2 或 WPA3",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE65100)
            )
        }
    }
}

@Composable
private fun ConnectionButtonSection(
    connectionStatus: WiFiConnectionStatus,
    onConnect: () -> Unit,
    isPasswordProtected: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (connectionStatus) {
            is WiFiConnectionStatus.Idle -> {
                Button(
                    onClick = onConnect,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wifi),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("连接到此网络")
                }
            }
            
            is WiFiConnectionStatus.Connecting -> {
                Button(
                    onClick = { },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("正在连接...")
                }
            }
            
            is WiFiConnectionStatus.Connected -> {
                Button(
                    onClick = { },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("✓")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("连接成功")
                }
            }
            
            is WiFiConnectionStatus.Failed -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConnect,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("重试连接")
                    }
                    
                    Text(
                        text = connectionStatus.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFF5252)
                    )
                }
            }
            
            is WiFiConnectionStatus.Disconnected -> {
                Button(
                    onClick = onConnect,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wifi),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("重新连接")
                }
            }
        }
        
        // 连接说明
        if (connectionStatus is WiFiConnectionStatus.Idle && isPasswordProtected) {
            Text(
                text = "💡 连接需要位置权限以扫描附近的WiFi网络",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// 辅助函数
private fun formatSecurityType(security: String): String {
    return when (security.uppercase()) {
        "WPA" -> "WPA"
        "WPA2" -> "WPA2"
        "WPA3" -> "WPA3" 
        "WEP" -> "WEP (不安全)"
        "NOPASS", "NONE" -> "开放网络"
        else -> security
    }
}