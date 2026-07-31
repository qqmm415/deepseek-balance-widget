# DeepSeek 余额桌面小部件

一个 Android 桌面小部件（Widget），占 2×2 网格（4个图标位置），实时显示您的 DeepSeek 账户余额。

## 功能特点

- 🏠 **桌面小部件**：2×2 大小，直观显示余额
- 🔄 **一键刷新**：点击刷新按钮立即获取最新余额
- ⏰ **自动更新**：每30分钟自动刷新一次
- 💰 **缓存支持**：离线时显示上次获取的余额
- 🔒 **安全存储**：API Key 安全存储在本地
- 🎨 **简洁美观**：Material Design 3 风格

## 如何使用

### 方式一：直接下载 APK（推荐）

1. 前往 [GitHub Releases](https://github.com/你的用户名/deepseek-balance-widget/releases) 页面
2. 下载最新的 APK 文件
3. 在手机上安装（可能需要开启"允许安装未知来源应用"）
4. 长按桌面空白处 → 选择"小部件" → 找到 "DeepSeek 余额"
5. 拖到桌面，在弹出的窗口中输入您的 DeepSeek API Key
6. 点击保存，余额即刻显示！

### 方式二：自行编译

1. Fork 此仓库
2. 进入 GitHub Actions 页面
3. 手动触发 `Build Android APK` workflow
4. 构建完成后，下载 `DeepSeekBalanceWidget` artifact
5. 安装到手机

## 获取 DeepSeek API Key

1. 登录 [DeepSeek 开放平台](https://platform.deepseek.com)
2. 进入 API Keys 页面
3. 创建一个新的 API Key 或使用已有的 Key
4. 复制并粘贴到 Widget 配置中

## 技术栈

- **语言**：Kotlin
- **构建工具**：Gradle + Android Gradle Plugin
- **UI**：Material Design 3 (Material Components)
- **网络请求**：OkHttp
- **JSON 解析**：Gson
- **最小 SDK**：Android 5.0 (API 21)
- **目标 SDK**：Android 14 (API 34)

## 项目结构

```
deepseek-balance-widget/
├── app/
│   ├── src/main/
│   │   ├── java/com/deepseek/balancewidget/
│   │   │   ├── BalanceWidget.kt          # Widget 主类
│   │   │   ├── BalanceWidgetConfig.kt    # 配置 Activity
│   │   │   ├── BalanceUpdateService.kt   # 余额更新服务
│   │   │   └── BalanceResponse.kt        # API 数据模型
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── widget_layout.xml     # Widget 布局
│   │   │   │   └── widget_config.xml     # 配置页面布局
│   │   │   ├── drawable/
│   │   │   │   ├── widget_background.xml # Widget 背景
│   │   │   │   └── ic_balance.xml        # 余额图标
│   │   │   ├── xml/
│   │   │   │   └── widget_info.xml       # Widget 配置信息
│   │   │   └── values/
│   │   │       ├── strings.xml           # 字符串资源
│   │   │       └── colors.xml            # 颜色资源
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
├── gradle.properties
└── README.md
```

## 许可证

MIT License