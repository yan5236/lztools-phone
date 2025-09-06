package com.slcatwujian.lztools.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.*
import com.slcatwujian.lztools.R
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FavoritesScreen(
    favoritesViewModel: FavoritesViewModel,
    onToolClick: (String) -> Unit = {}
) {
    val favoriteTools by favoritesViewModel.favoriteTools.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<ToolItem?>(null) }
    
    val allTools = listOf(
        ToolItem("image_compress", "图片压缩", "压缩图片大小，支持批量处理", "📷"),
        ToolItem("image_convert", "图片格式转换", "转换图片格式，支持多种格式", "🔄"),
        ToolItem("color_converter", "颜色格式转换", "在HEX、RGB、HSL格式间转换", "🎨"),
        ToolItem("hash_calculator", "哈希计算器", "计算MD5、SHA等哈希值", "🔒"),
        ToolItem("ip_query", "IP查询", "查询IP地址地理位置和网络信息", "🌐"),
        ToolItem("markdown_editor", "Markdown编辑器", "功能完整的Markdown编辑器，支持实时预览", "📝"),
        ToolItem("url_shortener", "短链接工具", "生成短链接，支持多种服务商和历史记录", "🔗"),
        ToolItem("handheld_barrage", "手持弹幕", "app端专属 - 自定义弹幕文字和样式", "📱")
    )
    
    val favoriteToolsList = allTools.filter { favoriteTools.contains(it.id) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "我的收藏",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (favoriteToolsList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⭐",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "暂无收藏",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "在工具页面长按工具卡片即可收藏",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favoriteToolsList) { tool ->
                    FavoriteToolCard(
                        tool = tool,
                        onClick = { onToolClick(tool.id) },
                        onLongClick = { showDeleteDialog = tool }
                    )
                }
            }
        }
    }
    
    showDeleteDialog?.let { tool ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("确认删除") },
            text = { Text("确定要从收藏中移除「${tool.name}」吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        favoritesViewModel.removeFavorite(tool.id)
                        showDeleteDialog = null
                    }
                ) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = null }
                ) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun FavoriteToolCard(
    tool: ToolItem,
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
            Icon(
                painter = painterResource(id = R.drawable.ic_star_filled),
                contentDescription = "已收藏",
                tint = Color(0xFFFFD700),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}