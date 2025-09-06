package com.slcatwujian.lztools.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.*
import com.slcatwujian.lztools.R
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

data class ToolItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: String = "🔧"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    favoritesViewModel: FavoritesViewModel,
    onToolClick: (String) -> Unit = {}
) {
    val favoriteTools by favoritesViewModel.favoriteTools.collectAsState()
    var showToast by remember { mutableStateOf<String?>(null) }
    
    // 使用持久化的滚动状态
    val savedScrollIndex = rememberSaveable { mutableIntStateOf(0) }
    val savedScrollOffset = rememberSaveable { mutableIntStateOf(0) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedScrollIndex.intValue,
        initialFirstVisibleItemScrollOffset = savedScrollOffset.intValue
    )
    
    // 保存滚动位置
    LaunchedEffect(listState) {
        snapshotFlow { 
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset 
        }.collect { (index, offset) ->
            savedScrollIndex.intValue = index
            savedScrollOffset.intValue = offset
        }
    }
    val tools = listOf(
        ToolItem("image_compress", "图片压缩", "压缩图片大小，支持批量处理", "📷"),
        ToolItem("image_convert", "图片格式转换", "转换图片格式，支持多种格式", "🔄"),
        ToolItem("color_converter", "颜色格式转换", "在HEX、RGB、HSL格式间转换", "🎨"),
        ToolItem("hash_calculator", "哈希计算器", "计算MD5、SHA等哈希值", "🔒"),
        ToolItem("ip_query", "IP查询", "查询IP地址地理位置和网络信息", "🌐"),
        ToolItem("markdown_editor", "Markdown编辑器", "功能完整的Markdown编辑器，支持实时预览", "📝"),
        ToolItem("url_shortener", "短链接工具", "生成短链接，支持多种服务商和历史记录", "🔗"),
        ToolItem("handheld_barrage", "手持弹幕", "app端专属 - 自定义弹幕文字和样式", "📱"),
        ToolItem("timestamp_converter", "时间戳转换器", "Unix时间戳与可读日期时间格式互转", "⏰"),
        ToolItem("video_audio_extractor", "视频提取音频", "从视频文件中提取音频，支持多种输出格式", "🎵"),
        ToolItem("password_checker", "密码安全检查器", "检查密码强度和安全性，提供详细的安全分析和改进建议", "🔐"),
        ToolItem("password_generator", "随机密码生成器", "生成安全的随机密码，支持多种字符类型和长度配置", "🔑"),
        ToolItem("qr_code", "二维码工具", "生成自定义二维码和解码二维码图片，支持logo嵌入", "📱"),
        ToolItem("calculator", "高级计算器", "多功能计算器，支持标准计算、科学计算、程序员计算、日期计算、单位转换和汇率换算", "🔢")
    )

    showToast?.let { message ->
        LaunchedEffect(message) {
            kotlinx.coroutines.delay(2000)
            showToast = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "工具箱",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tools) { tool ->
                    ToolCard(
                        tool = tool,
                        isFavorite = favoriteTools.contains(tool.id),
                        onClick = { onToolClick(tool.id) },
                        onLongClick = {
                            favoritesViewModel.toggleFavorite(tool.id)
                            val message = if (favoriteTools.contains(tool.id)) {
                                "${tool.name} 已从收藏中移除"
                            } else {
                                "${tool.name} 已添加到收藏"
                            }
                            showToast = message
                        }
                    )
                }
            }
        }
        
        showToast?.let { message ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun ToolCard(
    tool: ToolItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tool.icon,
                fontSize = 32.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = tool.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = tool.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isFavorite) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_star_filled),
                    contentDescription = "已收藏",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}