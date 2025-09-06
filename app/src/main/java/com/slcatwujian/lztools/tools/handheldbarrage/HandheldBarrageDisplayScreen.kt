package com.slcatwujian.lztools.tools.handheldbarrage

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

@Composable
fun HandheldBarrageDisplayScreen(
    config: BarrageConfig,
    onExit: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val configuration = LocalConfiguration.current
    var showExitDialog by remember { mutableStateOf(false) }

    // 设置全屏模式和屏幕方向
    LaunchedEffect(config.isLandscape) {
        activity?.let { act ->
            // 设置屏幕方向
            act.requestedOrientation = if (config.isLandscape) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }

            // 隐藏状态栏和导航栏
            WindowCompat.setDecorFitsSystemWindows(act.window, false)
            val windowInsetsController = WindowInsetsControllerCompat(act.window, act.window.decorView)
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    // 退出时恢复设置
    DisposableEffect(Unit) {
        onDispose {
            activity?.let { act ->
                // 恢复屏幕方向
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                
                // 显示状态栏和导航栏
                WindowCompat.setDecorFitsSystemWindows(act.window, true)
                val windowInsetsController = WindowInsetsControllerCompat(act.window, act.window.decorView)
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(config.backgroundColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        showExitDialog = true
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (config.enableScroll) {
            ScrollingText(config = config)
        } else {
            StaticText(config = config)
        }
    }

    // 退出确认对话框
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(text = "退出手持弹幕")
            },
            text = {
                Text(text = "确定要退出手持弹幕模式吗？")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExit()
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitDialog = false }
                ) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun ScrollingText(config: BarrageConfig) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val infiniteTransition = rememberInfiniteTransition(label = "barrage_scroll")
    
    val offsetX by infiniteTransition.animateFloat(
        initialValue = screenWidth.value,
        targetValue = -screenWidth.value * 2,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (3000 / config.scrollSpeed).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "scroll_animation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = offsetX.dp),
        contentAlignment = Alignment.Center
    ) {
        if (config.enableBlink) {
            BlinkingText(config = config)
        } else {
            Text(
                text = config.text,
                color = config.textColor,
                fontSize = config.textSize.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StaticText(config: BarrageConfig) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (config.enableBlink) {
            BlinkingText(config = config)
        } else {
            Text(
                text = config.text,
                color = config.textColor,
                fontSize = config.textSize.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun BlinkingText(config: BarrageConfig) {
    var isVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500) // 闪烁间隔500ms
            isVisible = !isVisible
        }
    }

    Text(
        text = config.text,
        color = if (isVisible) config.textColor else Color.Transparent,
        fontSize = config.textSize.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(16.dp)
    )
}