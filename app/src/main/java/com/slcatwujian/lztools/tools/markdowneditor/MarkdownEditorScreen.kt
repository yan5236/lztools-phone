package com.slcatwujian.lztools.tools.markdowneditor

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.R
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkdownEditorScreen(
    onBackClick: () -> Unit,
    viewModel: MarkdownEditorViewModel = viewModel()
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Markdown编辑器") },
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
            ToolBar(viewModel = viewModel)
            
            if (isLandscape && !viewModel.isPreviewMode) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    EditorPane(
                        modifier = Modifier.weight(1f),
                        viewModel = viewModel
                    )
                    
                    Divider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                    )
                    
                    PreviewPane(
                        modifier = Modifier.weight(1f),
                        text = viewModel.markdownText.text
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    if (viewModel.isPreviewMode) {
                        PreviewPane(
                            modifier = Modifier.fillMaxSize(),
                            text = viewModel.markdownText.text
                        )
                    } else {
                        EditorPane(
                            modifier = Modifier.fillMaxSize(),
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolBar(
    viewModel: MarkdownEditorViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolBarButton(
                iconRes = R.drawable.ic_format_bold,
                contentDescription = "粗体",
                onClick = { viewModel.insertBold() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_format_italic,
                contentDescription = "斜体",
                onClick = { viewModel.insertItalic() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_format_strikethrough,
                contentDescription = "删除线",
                onClick = { viewModel.insertStrikethrough() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_title,
                contentDescription = "标题",
                onClick = { viewModel.insertHeader() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_format_list_bulleted,
                contentDescription = "无序列表",
                onClick = { viewModel.insertBulletList() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_format_list_numbered,
                contentDescription = "有序列表",
                onClick = { viewModel.insertNumberedList() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_link,
                contentDescription = "链接",
                onClick = { viewModel.insertLink() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_image,
                contentDescription = "图片",
                onClick = { viewModel.insertImage() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_code,
                contentDescription = "代码块",
                onClick = { viewModel.insertCodeBlock() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_format_quote,
                contentDescription = "引用",
                onClick = { viewModel.insertQuote() }
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_table,
                contentDescription = "表格",
                onClick = { viewModel.insertTable() }
            )
            
            Divider(
                modifier = Modifier
                    .height(24.dp)
                    .width(1.dp)
            )
            
            ToolBarButton(
                iconRes = R.drawable.ic_visibility,
                contentDescription = if (viewModel.isPreviewMode) "编辑" else "预览",
                isToggled = viewModel.isPreviewMode,
                onClick = { viewModel.togglePreviewMode() }
            )
        }
    }
}

@Composable
private fun ToolBarButton(
    iconRes: Int,
    contentDescription: String,
    isToggled: Boolean = false,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .background(
                color = if (isToggled) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                shape = MaterialTheme.shapes.small
            )
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = if (isToggled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EditorPane(
    modifier: Modifier = Modifier,
    viewModel: MarkdownEditorViewModel
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextField(
            value = viewModel.markdownText,
            onValueChange = { viewModel.updateText(it) },
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            placeholder = { Text("在这里输入Markdown内容...") },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 20.sp
            )
        )
    }
}

@Composable
private fun PreviewPane(
    modifier: Modifier = Modifier,
    text: String
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarkdownPreview(text = text)
        }
    }
}

@Composable
private fun MarkdownPreview(text: String) {
    val lines = text.split('\n')
    var inCodeBlock = false
    val codeBlockContent = mutableListOf<String>()
    var codeBlockLanguage = ""
    var orderedListNumber = 1
    var lastWasOrderedList = false
    
    for (line in lines) {
        when {
            line.startsWith("```") -> {
                if (inCodeBlock) {
                    CodeBlock(content = codeBlockContent.joinToString("\n"), language = codeBlockLanguage)
                    codeBlockContent.clear()
                    codeBlockLanguage = ""
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                    codeBlockLanguage = line.substring(3).trim()
                }
            }
            inCodeBlock -> {
                codeBlockContent.add(line)
            }
            line.startsWith("# ") -> {
                HeaderText(text = line.substring(2), level = 1)
                lastWasOrderedList = false
            }
            line.startsWith("## ") -> {
                HeaderText(text = line.substring(3), level = 2)
                lastWasOrderedList = false
            }
            line.startsWith("### ") -> {
                HeaderText(text = line.substring(4), level = 3)
                lastWasOrderedList = false
            }
            line.startsWith("> ") -> {
                QuoteText(text = line.substring(2))
                lastWasOrderedList = false
            }
            line.startsWith("- ") || line.startsWith("* ") -> {
                BulletListItem(text = line.substring(2))
                lastWasOrderedList = false
            }
            line.matches(Regex("^\\d+\\. .*")) -> {
                if (!lastWasOrderedList) {
                    orderedListNumber = 1
                }
                NumberedListItem(text = line.substringAfter(". "), number = orderedListNumber)
                orderedListNumber++
                lastWasOrderedList = true
            }
            line.startsWith("~~") && line.endsWith("~~") -> {
                StrikethroughText(text = line.substring(2, line.length - 2))
                lastWasOrderedList = false
            }
            line.startsWith("|") && line.endsWith("|") && !line.contains("---") -> {
                TableRow(text = line)
                lastWasOrderedList = false
            }
            line.startsWith("|") && line.contains("---") -> {
                // 跳过表格分割线
                lastWasOrderedList = false
            }
            line.contains(Regex("!\\[(.*)\\]\\((.+)\\)")) -> {
                // 处理包含图片的行
                ImageLinePreview(text = line)
                lastWasOrderedList = false
            }
            line.isBlank() -> {
                Spacer(modifier = Modifier.height(8.dp))
                lastWasOrderedList = false
            }
            else -> {
                BodyText(text = line)
                lastWasOrderedList = false
            }
        }
    }
    
    if (inCodeBlock && codeBlockContent.isNotEmpty()) {
        CodeBlock(content = codeBlockContent.joinToString("\n"), language = codeBlockLanguage)
    }
}

@Composable
private fun HeaderText(text: String, level: Int) {
    val fontSize = when (level) {
        1 -> 24.sp
        2 -> 20.sp
        3 -> 18.sp
        else -> 16.sp
    }
    
    Text(
        text = formatInlineMarkdown(text),
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun BodyText(text: String) {
    if (text.isNotBlank()) {
        Text(
            text = formatInlineMarkdown(text),
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun QuoteText(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = formatInlineMarkdown(text),
            fontSize = 14.sp,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun BulletListItem(text: String) {
    Row(
        modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 2.dp)
    ) {
        Text(
            text = "• ",
            fontSize = 14.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = formatInlineMarkdown(text),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun NumberedListItem(text: String, number: Int) {
    Row(
        modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 2.dp)
    ) {
        Text(
            text = "$number. ",
            fontSize = 14.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = formatInlineMarkdown(text),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ImageLinePreview(text: String) {
    val imagePattern = Regex("!\\[([^\\]]*)\\]\\(([^\\)]+)\\)")
    val imageLinkPattern = Regex("\\[!\\[([^\\]]*)\\]\\(([^\\)]+)\\)\\]\\([^\\)]+\\)")
    
    // 先检查是否是图片链接语法
    val imageLinkMatches = imageLinkPattern.findAll(text)
    if (imageLinkMatches.any()) {
        // 处理图片链接语法，只显示图片部分
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            var lastIndex = 0
            
            imageLinkMatches.forEach { match ->
                // 添加图片链接前的文本
                if (match.range.first > lastIndex) {
                    val beforeText = text.substring(lastIndex, match.range.first)
                    if (beforeText.isNotBlank()) {
                        BodyText(text = beforeText)
                    }
                }
                
                // 只显示图片部分
                ImagePreview(description = match.groupValues[1], url = match.groupValues[2])
                
                lastIndex = match.range.last + 1
            }
            
            // 添加最后剩余的文本
            if (lastIndex < text.length) {
                val afterText = text.substring(lastIndex)
                if (afterText.isNotBlank()) {
                    BodyText(text = afterText)
                }
            }
        }
        return
    }
    
    // 处理普通图片语法
    val matches = imagePattern.findAll(text)
    
    if (matches.count() == 1 && text.trim() == matches.first().value) {
        // 整行只有一个图片，使用卡片样式显示
        val match = matches.first()
        ImagePreview(description = match.groupValues[1], url = match.groupValues[2])
    } else {
        // 行内有图片和其他文本，使用混合显示
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            var lastIndex = 0
            
            matches.forEach { match ->
                // 添加图片前的文本
                if (match.range.first > lastIndex) {
                    val beforeText = text.substring(lastIndex, match.range.first)
                    if (beforeText.isNotBlank()) {
                        BodyText(text = beforeText)
                    }
                }
                
                // 添加图片
                ImagePreview(description = match.groupValues[1], url = match.groupValues[2])
                
                lastIndex = match.range.last + 1
            }
            
            // 添加最后剩余的文本
            if (lastIndex < text.length) {
                val afterText = text.substring(lastIndex)
                if (afterText.isNotBlank()) {
                    BodyText(text = afterText)
                }
            }
        }
    }
}

@Composable
private fun ImagePreview(description: String, url: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = url,
                contentDescription = description,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp),
                contentScale = ContentScale.Fit,
                error = painterResource(id = R.drawable.ic_image),
                placeholder = painterResource(id = R.drawable.ic_image)
            )
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun StrikethroughText(text: String) {
    Text(
        text = formatInlineMarkdown(text),
        fontSize = 14.sp,
        textDecoration = TextDecoration.LineThrough,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
private fun TableRow(text: String) {
    val cells = text.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            cells.forEachIndexed { index, cell ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (index % 2 == 0) Color.Transparent 
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                        )
                        .padding(8.dp)
                ) {
                    Text(
                        text = formatInlineMarkdown(cell),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (index < cells.size - 1) {
                    Divider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeBlock(content: String, language: String = "") {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black
        )
    ) {
        Column {
            if (language.isNotEmpty()) {
                Text(
                    text = language,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 12.dp)
                )
            }
            Text(
                text = content,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                textAlign = TextAlign.Start
            )
        }
    }
}

private fun formatInlineMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        val patterns = listOf(
            // 粗体 **text** (优先级更高)
            Regex("\\*\\*(.+?)\\*\\*") to SpanStyle(fontWeight = FontWeight.Bold),
            // 删除线 ~~text~~
            Regex("~~(.+?)~~") to SpanStyle(textDecoration = TextDecoration.LineThrough),
            // 斜体 *text* (避免与粗体冲突)
            Regex("(?<!\\*)\\*([^*]+?)\\*(?!\\*)") to SpanStyle(fontStyle = FontStyle.Italic),
            // 行内代码 `code`
            Regex("`(.+?)`") to SpanStyle(
                fontFamily = FontFamily.Monospace,
                background = Color.Gray.copy(alpha = 0.2f)
            )
        )
        
        val allMatches = mutableListOf<Triple<IntRange, String, SpanStyle>>()
        
        // 收集所有匹配项
        for ((pattern, style) in patterns) {
            pattern.findAll(text).forEach { match ->
                allMatches.add(Triple(match.range, match.groupValues[1], style))
            }
        }
        
        // 处理链接 [text](url) （但不包括图片）
        val linkPattern = Regex("(?<!!)\\[(.+?)]\\((.+?)\\)")
        linkPattern.findAll(text).forEach { match ->
            allMatches.add(Triple(
                match.range, 
                match.groupValues[1], 
                SpanStyle(color = Color.Blue, textDecoration = TextDecoration.Underline)
            ))
        }
        
        // 按位置排序并处理重叠
        allMatches.sortBy { it.first.first }
        
        // 构建带格式的文本
        var lastIndex = 0
        for ((range, content, style) in allMatches) {
            if (range.first >= lastIndex) {
                // 添加普通文本
                append(text.substring(lastIndex, range.first))
                // 添加格式化文本
                withStyle(style) {
                    append(content)
                }
                lastIndex = range.last + 1
            }
        }
        
        // 添加剩余文本
        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}