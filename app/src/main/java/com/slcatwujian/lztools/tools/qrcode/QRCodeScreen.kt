package com.slcatwujian.lztools.tools.qrcode

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.R
import com.slcatwujian.lztools.tools.qrcode.components.*
import com.slcatwujian.lztools.tools.qrcode.templates.TemplateDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: QRCodeViewModel = viewModel(
        factory = QRCodeViewModel.Factory(context)
    )
    
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("生成二维码", "识别二维码")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("二维码工具") },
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
            // Tab切换
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            
            // 根据选择的Tab显示内容
            when (selectedTabIndex) {
                0 -> QRCodeGenerateTab(viewModel)
                1 -> QRCodeDecodeTab(viewModel)
            }
        }
    }
}

@Composable
private fun QRCodeGenerateTab(viewModel: QRCodeViewModel) {
    val generateState = viewModel.generateState
    var showTemplateDialog by remember { mutableStateOf<QRTemplate?>(null) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            // 内容模板选择
            ContentTemplateSelector(
                onTemplateSelected = { template ->
                    showTemplateDialog = template
                }
            )
        }
        
        item {
            // 内容输入
            ContentInputCard(
                content = generateState.content,
                contentType = generateState.selectedContentType,
                validationResult = generateState.validationResult,
                onContentChange = viewModel::updateContent
            )
        }
        
        item {
            // 二维码预览
            QRCodePreviewCard(
                result = generateState.generatedResult,
                isGenerating = generateState.isGenerating,
                onSave = { viewModel.saveQRCodeToGallery(it) }
            )
        }
        
        item {
            // 样式设置
            StyleSettingsCard(
                size = generateState.size,
                foregroundColor = generateState.foregroundColor,
                backgroundColor = generateState.backgroundColor,
                errorCorrection = generateState.errorCorrectionLevel,
                margin = generateState.margin,
                logo = generateState.logo,
                onSizeChange = viewModel::updateSize,
                onColorsChange = viewModel::updateColors,
                onErrorCorrectionChange = viewModel::updateErrorCorrection,
                onMarginChange = viewModel::updateMargin,
                onLogoChange = viewModel::setLogo
            )
        }
        
        item {
            // 隐私保护提示
            PrivacyNoticeCard()
        }
    }
    
    // 模板对话框
    showTemplateDialog?.let { template ->
        TemplateDialog(
            isVisible = true,
            templateType = template.displayName,
            onCreate = { data ->
                when (template) {
                    QRTemplate.URL -> {
                        val url = data as String
                        viewModel.createUrlContent(url)
                    }
                    QRTemplate.WIFI -> {
                        val wifiData = data as List<*>
                        val ssid = wifiData[0] as String
                        val password = wifiData[1] as String
                        val security = wifiData[2] as String
                        val hidden = wifiData[3] as Boolean
                        viewModel.createWiFiContent(ssid, password, security, hidden)
                    }
                    QRTemplate.VCARD -> {
                        val vcardData = data as List<*>
                        val name = vcardData[0] as String
                        val phone = vcardData[1] as String
                        val email = vcardData[2] as String
                        val org = vcardData[3] as String
                        val title = vcardData[4] as String
                        viewModel.createVCardContent(name, org, phone, email, title)
                    }
                    QRTemplate.SMS -> {
                        val smsData = data as Pair<*, *>
                        val phone = smsData.first as String
                        val message = smsData.second as String
                        viewModel.createSMSContent(phone, message)
                    }
                    QRTemplate.EMAIL -> {
                        val emailData = data as Triple<*, *, *>
                        val email = emailData.first as String
                        val subject = emailData.second as String
                        val body = emailData.third as String
                        viewModel.createEmailContent(email, subject, body)
                    }
                    QRTemplate.PHONE -> {
                        val phone = data as String
                        viewModel.createPhoneContent(phone)
                    }
                    QRTemplate.LOCATION -> {
                        val locationData = data as Triple<*, *, *>
                        val lat = (locationData.first as String).toDoubleOrNull() ?: 0.0
                        val lng = (locationData.second as String).toDoubleOrNull() ?: 0.0
                        val label = locationData.third as String
                        viewModel.createLocationContent(lat, lng, label)
                    }
                    QRTemplate.APP_DOWNLOAD -> {
                        val appData = data as List<*>
                        val name = appData[0] as String
                        val android = appData[1] as String
                        val ios = appData[2] as String
                        val desc = appData[3] as String
                        viewModel.createAppDownloadContent(name, android, ios, desc)
                    }
                }
                showTemplateDialog = null
            },
            onDismiss = { showTemplateDialog = null }
        )
    }
}

@Composable
private fun QRCodeDecodeTab(viewModel: QRCodeViewModel) {
    val context = LocalContext.current
    val decodeState = viewModel.decodeState
    
    // 相机扫描启动器
    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        CameraScanner.handleScanResult(
            result = result,
            onSuccess = { content ->
                viewModel.decodeFromCameraResult(content)
                Toast.makeText(context, "扫描成功", Toast.LENGTH_SHORT).show()
            },
            onError = { error ->
                if (error != "取消扫描") {
                    Toast.makeText(context, "扫描失败: $error", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
    
    // 权限请求
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            CameraScanner.startScan(context, scanLauncher)
        } else {
            Toast.makeText(context, "需要相机权限才能扫描二维码", Toast.LENGTH_SHORT).show()
        }
    }
    
    // WiFi权限请求
    val wifiPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Toast.makeText(context, "权限已授予，可以连接WiFi", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "需要位置权限才能连接WiFi网络", Toast.LENGTH_SHORT).show()
        }
    }
    
    // 图片选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { 
            viewModel.decodeImageFromUri(it) { result ->
                result.fold(
                    onSuccess = { 
                        Toast.makeText(context, "识别成功", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { 
                        Toast.makeText(context, "识别失败: 未找到二维码", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            // 操作按钮
            DecodeActionsCard(
                onScanQRCode = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) 
                        == PackageManager.PERMISSION_GRANTED) {
                        CameraScanner.startScan(context, scanLauncher)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onSelectImage = { imagePickerLauncher.launch("image/*") }
            )
        }
        
        item {
            // 识别结果
            if (decodeState.isDecoding) {
                DecodingCard()
            } else if (decodeState.decodeResult != null) {
                DecodeResultCard(
                    result = decodeState.decodeResult.content,
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("二维码内容", decodeState.decodeResult.content))
                        Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
                    },
                    onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, decodeState.decodeResult.content)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "分享二维码内容"))
                    },
                    onClear = viewModel::clearDecodeResult,
                    onOpenLink = { url ->
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "无法打开链接", Toast.LENGTH_SHORT).show()
                        }
                    },
                    wifiConnectionStatus = viewModel.wifiConnectionStatus,
                    onConnectWiFi = { content ->
                        // 请求WiFi权限（如果需要）
                        if (!viewModel.hasWiFiPermissions()) {
                            wifiPermissionLauncher.launch(viewModel.getRequiredWiFiPermissions())
                        } else {
                            // 解析WiFi信息并连接
                            QRCodeDecoder.parseWiFiContent(content)?.let { wifiInfo ->
                                viewModel.connectToWiFi(wifiInfo)
                            }
                        }
                    }
                )
            }
        }
        
        item {
            // 隐私保护提示
            PrivacyNoticeCard()
        }
    }
}

@Composable
private fun ContentTemplateSelector(
    onTemplateSelected: (QRTemplate) -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "内容模板",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QRTemplate.values()) { template ->
                    OutlinedButton(
                        onClick = { onTemplateSelected(template) }
                    ) {
                        Text(template.displayName)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentInputCard(
    content: String,
    contentType: QRContentType,
    validationResult: Pair<Boolean, String>,
    onContentChange: (String) -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "生成内容",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = { Text("使用上方模板生成内容，或手动输入...") },
                isError = !validationResult.first,
                supportingText = {
                    Text(
                        text = validationResult.second,
                        color = if (validationResult.first) 
                            MaterialTheme.colorScheme.onSurfaceVariant 
                        else 
                            MaterialTheme.colorScheme.error
                    )
                },
                maxLines = 5
            )
            
            if (content.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "内容长度: ${content.length} 字符",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QRCodePreviewCard(
    result: QRCodeResult?,
    isGenerating: Boolean,
    onSave: ((Boolean, String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "二维码预览",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isGenerating -> {
                            CircularProgressIndicator()
                        }
                        result != null -> {
                            Image(
                                bitmap = result.bitmap.asImageBitmap(),
                                contentDescription = "生成的二维码",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            Text(
                                text = "使用模板或输入内容生成二维码",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            if (result != null) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // 二维码信息
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "类型: ${result.contentType.displayName}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "大小: ${result.config.size}×${result.config.size}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "文件大小: ${result.estimatedSize}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 保存按钮
                Button(
                    onClick = { 
                        onSave { success, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_save),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("保存到相册")
                }
            }
        }
    }
}

@Composable
private fun PrivacyNoticeCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFFFFF3C4) // 浅黄色背景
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
                text = "隐私保护：所有二维码生成和识别均在本地设备进行，不会上传到任何服务器",
                fontSize = 12.sp,
                color = androidx.compose.ui.graphics.Color(0xFF8A6914), // 深黄色文字
                lineHeight = 16.sp
            )
        }
    }
}