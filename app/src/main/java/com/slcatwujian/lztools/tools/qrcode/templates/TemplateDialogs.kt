package com.slcatwujian.lztools.tools.qrcode.templates

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.slcatwujian.lztools.tools.qrcode.QRTemplate

@Composable
fun TemplateDialog(
    isVisible: Boolean,
    templateType: String,
    onCreate: (Any) -> Unit,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        Dialog(onDismissRequest = onDismiss) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "创建${templateType}二维码",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    when (templateType) {
                        "网址链接" -> UrlTemplateForm(
                            onCreate = { onCreate(it) },
                            onCancel = onDismiss
                        )
                        "电子邮件" -> EmailTemplateForm(
                            onCreate = { email, subject, body -> onCreate(Triple(email, subject, body)) },
                            onCancel = onDismiss
                        )
                        "电话号码" -> PhoneTemplateForm(
                            onCreate = { onCreate(it) },
                            onCancel = onDismiss
                        )
                        "地理位置" -> LocationTemplateForm(
                            onCreate = { lat, lng, label -> onCreate(Triple(lat, lng, label)) },
                            onCancel = onDismiss
                        )
                        "应用下载" -> AppDownloadTemplateForm(
                            onCreate = { name, android, ios, desc -> 
                                onCreate(listOf(name, android, ios, desc)) 
                            },
                            onCancel = onDismiss
                        )
                        "WiFi网络" -> WiFiTemplateForm(
                            onCreate = { ssid, pass, sec, hidden -> 
                                onCreate(listOf(ssid, pass, sec, hidden)) 
                            },
                            onCancel = onDismiss
                        )
                        "联系人" -> VCardTemplateForm(
                            onCreate = { name, phone, email, org, title -> 
                                onCreate(listOf(name, phone, email, org, title)) 
                            },
                            onCancel = onDismiss
                        )
                        "短信" -> SMSTemplateForm(
                            onCreate = { phone, msg -> onCreate(Pair(phone, msg)) },
                            onCancel = onDismiss
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UrlTemplateForm(
    onCreate: (String) -> Unit,
    onCancel: () -> Unit
) {
    var url by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入网址链接",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("网址链接") },
            placeholder = { Text("https://www.example.com") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(url) },
                enabled = url.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun EmailTemplateForm(
    onCreate: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入邮件信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("邮箱地址") },
            placeholder = { Text("example@example.com") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("主题(可选)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text("内容(可选)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 3
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(email, subject, body) },
                enabled = email.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun PhoneTemplateForm(
    onCreate: (String) -> Unit,
    onCancel: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入电话号码",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("电话号码") },
            placeholder = { Text("+86 138 0013 8000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(phone) },
                enabled = phone.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun LocationTemplateForm(
    onCreate: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入位置信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = latitude,
                onValueChange = { latitude = it },
                label = { Text("纬度") },
                placeholder = { Text("39.9042") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            
            OutlinedTextField(
                value = longitude,
                onValueChange = { longitude = it },
                label = { Text("经度") },
                placeholder = { Text("116.4074") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("位置标签(可选)") },
            placeholder = { Text("北京天安门") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(latitude, longitude, label) },
                enabled = latitude.isNotBlank() && longitude.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun AppDownloadTemplateForm(
    onCreate: (String, String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var appName by remember { mutableStateOf("") }
    var androidUrl by remember { mutableStateOf("") }
    var iosUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入应用信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = appName,
            onValueChange = { appName = it },
            label = { Text("应用名称") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = androidUrl,
            onValueChange = { androidUrl = it },
            label = { Text("Android下载链接(可选)") },
            placeholder = { Text("https://play.google.com/...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = iosUrl,
            onValueChange = { iosUrl = it },
            label = { Text("iOS下载链接(可选)") },
            placeholder = { Text("https://apps.apple.com/...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("应用描述(可选)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(appName, androidUrl, iosUrl, description) },
                enabled = appName.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun WiFiTemplateForm(
    onCreate: (String, String, String, Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var ssid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var security by remember { mutableStateOf("WPA") }
    var hidden by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    
    val securityOptions = listOf("WPA", "WEP", "nopass")
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入WiFi网络信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = ssid,
            onValueChange = { ssid = it },
            label = { Text("Wi-Fi名称(SSID)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        @OptIn(ExperimentalMaterial3Api::class)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = security,
                onValueChange = { },
                label = { Text("加密方式") },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                securityOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { 
                            Text(when(option) {
                                "WPA" -> "WPA/WPA2"
                                "WEP" -> "WEP"
                                "nopass" -> "无密码"
                                else -> option
                            })
                        },
                        onClick = {
                            security = option
                            expanded = false
                        }
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("隐藏网络")
            Switch(
                checked = hidden,
                onCheckedChange = { hidden = it }
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(ssid, password, security, hidden) },
                enabled = ssid.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun VCardTemplateForm(
    onCreate: (String, String, String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入联系人信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("姓名") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("电话(可选)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("邮箱(可选)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = organization,
            onValueChange = { organization = it },
            label = { Text("公司(可选)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("职位(可选)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(name, phone, email, organization, title) },
                enabled = name.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}

@Composable
private fun SMSTemplateForm(
    onCreate: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "请输入短信信息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("手机号码") },
            placeholder = { Text("+86 138 0013 8000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("短信内容") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("取消")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onCreate(phone, message) },
                enabled = phone.isNotBlank() && message.isNotBlank()
            ) {
                Text("创建")
            }
        }
    }
}