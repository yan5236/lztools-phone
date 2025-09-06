<div align="center">
  <img src="https://raw.githubusercontent.com/yan5236/lztools-phone/refs/heads/main/app/src/main/res/mipmap-xxhdpi/ic_launcher.webp" alt="LZTools" width="128" height="128">
  
  # LZTools Mobile
  
  这是 [LZ-Tools](https://github.com/yan5236/lz-tools) 的 Android 手机版本
  
  一个基于 Kotlin 和 Jetpack Compose 的 Android 工具箱应用
</div>

## 项目概述

LZTools Mobile 是一个模块化的 Android 工具箱应用，提供多种实用工具，采用现代化的 Material Design 3 设计规范。

## 功能特性

- **颜色格式转换器** - 支持多种颜色格式之间的转换
- **哈希计算器** - 计算文件或文本的哈希值
- **图片压缩工具** - 高效的图片压缩功能
- **图片格式转换** - 支持多种图片格式转换
- **收藏功能** - 收藏常用工具
- **设置中心** - 个性化应用配置

## 技术栈

- **Kotlin** 2.0.0
- **Jetpack Compose** - 现代化 UI 框架
- **Material 3** - Google 最新设计规范
- **Navigation Compose** - 声明式导航
- **ViewModel** - MVVM 架构模式
- **Coil** - 图片加载库

## 系统要求

- Android 8.0 (API Level 26) 及以上版本
- 最佳体验建议 Android 10.0 及以上

## 构建说明

```bash
# 构建调试版本
./gradlew assembleDebug

# 构建发布版本  
./gradlew assembleRelease

# 安装到设备
./gradlew installDebug
```

## 项目架构

采用单 Activity + Navigation Compose 架构：
- **模块化设计** - 每个工具独立模块
- **MVVM 模式** - ViewModel + Compose 状态管理
- **Material 3** - 统一设计语言

## 许可证

本项目基于原项目 [LZ-Tools](https://github.com/yan5236/lz-tools) 开发