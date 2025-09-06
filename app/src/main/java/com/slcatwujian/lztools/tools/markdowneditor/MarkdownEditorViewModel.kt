package com.slcatwujian.lztools.tools.markdowneditor

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

class MarkdownEditorViewModel : ViewModel() {
    
    var markdownText by mutableStateOf(TextFieldValue(
        text = "# Markdown编辑器\n\n这是一个功能完整的Markdown编辑器。\n\n## 功能特性\n\n- **粗体文本**\n- *斜体文本*\n- [链接](https://example.com)\n- `代码块`\n\n### 列表示例\n\n1. 有序列表项1\n2. 有序列表项2\n\n- 无序列表项1\n- 无序列表项2\n\n> 这是一个引用块\n\n```kotlin\n// 这是代码块\nfun main() {\n    println(\"Hello Markdown!\")\n}\n```"
    ))
        private set
    
    var isPreviewMode by mutableStateOf(false)
        private set
    
    fun updateText(newValue: TextFieldValue) {
        markdownText = newValue
    }
    
    fun togglePreviewMode() {
        isPreviewMode = !isPreviewMode
    }
    
    fun insertText(insertText: String, wrapText: Boolean = false) {
        val currentText = markdownText.text
        val selection = markdownText.selection
        
        if (wrapText && selection.length > 0) {
            val selectedText = currentText.substring(selection.start, selection.end)
            val parts = insertText.split("text")
            val newText = if (parts.size == 2) {
                currentText.replaceRange(
                    selection.start,
                    selection.end,
                    "${parts[0]}$selectedText${parts[1]}"
                )
            } else {
                currentText.replaceRange(selection.start, selection.end, insertText)
            }
            val newCursorPos = selection.start + insertText.length
            markdownText = markdownText.copy(
                text = newText,
                selection = TextRange(newCursorPos)
            )
        } else {
            val newText = currentText.replaceRange(
                selection.start,
                selection.end,
                insertText
            )
            val newCursorPos = selection.start + insertText.length
            markdownText = markdownText.copy(
                text = newText,
                selection = TextRange(newCursorPos)
            )
        }
    }
    
    fun insertBold() {
        insertText("**text**", true)
    }
    
    fun insertItalic() {
        insertText("*text*", true)
    }
    
    fun insertHeader() {
        val currentText = markdownText.text
        val selection = markdownText.selection
        val lines = currentText.split('\n')
        val currentLineStart = currentText.lastIndexOf('\n', selection.start - 1) + 1
        
        val newText = currentText.replaceRange(currentLineStart, currentLineStart, "# ")
        val newCursorPos = selection.start + 2
        markdownText = markdownText.copy(
            text = newText,
            selection = TextRange(newCursorPos)
        )
    }
    
    fun insertBulletList() {
        val currentText = markdownText.text
        val selection = markdownText.selection
        val currentLineStart = currentText.lastIndexOf('\n', selection.start - 1) + 1
        
        val newText = currentText.replaceRange(currentLineStart, currentLineStart, "- ")
        val newCursorPos = selection.start + 2
        markdownText = markdownText.copy(
            text = newText,
            selection = TextRange(newCursorPos)
        )
    }
    
    fun insertNumberedList() {
        val currentText = markdownText.text
        val selection = markdownText.selection
        val currentLineStart = currentText.lastIndexOf('\n', selection.start - 1) + 1
        
        val newText = currentText.replaceRange(currentLineStart, currentLineStart, "1. ")
        val newCursorPos = selection.start + 3
        markdownText = markdownText.copy(
            text = newText,
            selection = TextRange(newCursorPos)
        )
    }
    
    fun insertLink() {
        insertText("[链接文字](https://example.com)")
    }
    
    fun insertImage() {
        insertText("![图片描述](https://example.com/image.jpg)")
    }
    
    fun insertCodeBlock() {
        insertText("\n```\n代码内容\n```\n")
    }
    
    fun insertQuote() {
        val currentText = markdownText.text
        val selection = markdownText.selection
        val currentLineStart = currentText.lastIndexOf('\n', selection.start - 1) + 1
        
        val newText = currentText.replaceRange(currentLineStart, currentLineStart, "> ")
        val newCursorPos = selection.start + 2
        markdownText = markdownText.copy(
            text = newText,
            selection = TextRange(newCursorPos)
        )
    }
    
    fun insertStrikethrough() {
        insertText("~~text~~", true)
    }
    
    fun insertTable() {
        insertText("\n| 列1 | 列2 | 列3 |\n|-----|-----|-----|\n| 内容1 | 内容2 | 内容3 |\n")
    }
}