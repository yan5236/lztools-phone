package com.slcatwujian.lztools.tools.handheldbarrage

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel

data class BarrageConfig(
    val text: String = "这里是弹幕文字",
    val textSize: Float = 32f,
    val scrollSpeed: Float = 2f,
    val textColor: Color = Color.White,
    val backgroundColor: Color = Color.Black,
    val isLandscape: Boolean = true,
    val enableScroll: Boolean = true,
    val enableBlink: Boolean = false
)

class HandheldBarrageViewModel : ViewModel() {
    var config by mutableStateOf(BarrageConfig())
        private set

    fun updateText(text: String) {
        config = config.copy(text = text)
    }

    fun updateTextSize(size: Float) {
        config = config.copy(textSize = size)
    }

    fun updateScrollSpeed(speed: Float) {
        config = config.copy(scrollSpeed = speed)
    }

    fun updateTextColor(color: Color) {
        config = config.copy(textColor = color)
    }

    fun updateBackgroundColor(color: Color) {
        config = config.copy(backgroundColor = color)
    }

    fun updateIsLandscape(isLandscape: Boolean) {
        config = config.copy(isLandscape = isLandscape)
    }

    fun updateEnableScroll(enableScroll: Boolean) {
        config = config.copy(enableScroll = enableScroll)
    }

    fun updateEnableBlink(enableBlink: Boolean) {
        config = config.copy(enableBlink = enableBlink)
    }
}