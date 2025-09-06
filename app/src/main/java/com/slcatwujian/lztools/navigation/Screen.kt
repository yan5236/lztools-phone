package com.slcatwujian.lztools.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    Tools("tools", "工具", Icons.Default.Build),
    Favorites("favorites", "收藏", Icons.Default.Favorite),
    Settings("settings", "设置", Icons.Default.Settings),
    ImageCompress("image_compress", "图片压缩"),
    ImageConvert("image_convert", "图片格式转换"),
    ColorConverter("color_converter", "颜色格式转换"),
    HashCalculator("hash_calculator", "哈希计算器"),
    IpQuery("ip_query", "IP查询"),
    MarkdownEditor("markdown_editor", "Markdown编辑器"),
    UrlShortener("url_shortener", "短链接工具"),
    HandheldBarrage("handheld_barrage", "手持弹幕"),
    HandheldBarrageDisplay("handheld_barrage_display", "弹幕显示"),
    TimestampConverter("timestamp_converter", "时间戳转换器"),
    VideoAudioExtractor("video_audio_extractor", "视频提取音频"),
    PasswordChecker("password_checker", "密码安全检查器"),
    PasswordGenerator("password_generator", "随机密码生成器"),
    QRCode("qr_code", "二维码工具"),
    Calculator("calculator", "高级计算器")
}