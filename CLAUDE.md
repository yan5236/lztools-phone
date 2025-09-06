# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

lztools 是一个基于 Kotlin 和 Jetpack Compose 的 Android 工具箱应用。应用采用模块化架构，提供多种实用工具。

## 构建和开发命令

```bash
# 构建调试版本
./gradlew assembleDebug

# 构建发布版本
./gradlew assembleRelease

# 运行单元测试
./gradlew test

# 运行UI测试
./gradlew connectedAndroidTest

# 清理项目
./gradlew clean

# 安装调试版本到设备
./gradlew installDebug
```

## 项目架构

### 核心架构
- **单Activity架构**: 使用 `MainActivity` 作为入口点
- **Jetpack Compose**: 全 Compose UI 构建
- **Navigation Compose**: 页面导航管理
- **MVVM模式**: ViewModel + Compose 状态管理

### 目录结构
```
app/src/main/java/com/slcatwujian/lztools/
├── MainActivity.kt                    # 应用入口和导航配置
├── navigation/
│   └── Screen.kt                     # 路由定义枚举
├── ui/
│   ├── screens/                      # 主要屏幕
│   │   ├── ToolsScreen.kt           # 工具列表页面
│   │   ├── FavoritesScreen.kt       # 收藏页面
│   │   └── SettingsScreen.kt        # 设置页面
│   └── theme/                        # Material3 主题配置
└── tools/                            # 工具模块
    ├── common/                       # 公共组件
    │   ├── ImageProcessor.kt         # 图片处理核心类
    │   ├── BatchImagePicker.kt       # 批量图片选择器
    │   └── ImagePickerViewModel.kt   # 图片选择ViewModel
    ├── colorconverter/               # 颜色格式转换工具
    ├── hashcalculator/               # 哈希计算器工具
    ├── imagecompress/                # 图片压缩工具
    └── imageconvert/                 # 图片格式转换工具
```

### 工具模块设计模式
每个工具模块遵循统一的组织结构：
- `XXXScreen.kt`: Compose UI 界面
- `XXX.kt`: 核心业务逻辑（如果需要）
- `XXXViewModel.kt`: ViewModel（如果有复杂状态管理）

### 核心组件

#### ImageProcessor (图片处理核心)
- 提供图片压缩和格式转换功能
- 支持自定义输出目录配置
- 协程异步处理和进度回调
- 自动内存管理和资源释放

#### Navigation
- 使用 Navigation Compose 管理路由
- 底部导航栏集成
- 屏幕转场动画（水平滑动）

## 技术栈

### 主要依赖
- **Kotlin**: 2.0.0
- **Compose BOM**: 2024.09.00
- **Navigation Compose**: 2.8.1
- **Lifecycle ViewModel**: 2.8.4
- **Coil**: 2.7.0 (图片加载)
- **DocumentFile**: 1.0.1 (文件操作)
- **ExifInterface**: 1.3.6 (图片元数据)

### Android 配置
- minSdk: 26 (Android 8.0)
- targetSdk: 35
- compileSdk: 35
- Java: 11

## 添加新工具

1. 在 `tools/` 下创建新的工具包目录
2. 创建 `XXXScreen.kt` 实现 Compose UI
3. 在 `navigation/Screen.kt` 中添加新路由
4. 在 `MainActivity.kt` 中添加 composable 导航项
5. 在 `ToolsScreen.kt` 的工具列表中添加新工具项

## 开发注意事项

- 使用 Material3 设计规范
- 遵循现有的模块化架构模式
- 图片处理相关工具应复用 `ImageProcessor` 类
- 文件选择使用 `BatchImagePicker` 组件
- 所有异步操作使用协程和适当的进度指示
- 在进行开发时，不要运行构建命令，如果你在开发时需要图标不应该使用依赖的图标，应该开发完毕后，告知用户完成并向说出需要的图标，用户会去fonts.google找到合适的图标，图标要求格式为： ic_文件名示例.xml - 图标名（英文，因为fonts.google只支持英文检索） 用途（告知用户这个图标干嘛）