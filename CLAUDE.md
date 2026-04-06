# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在本仓库中工作时提供指导。

## 构建命令

```bash
# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK
./gradlew assembleRelease

# 运行单元测试
./gradlew test

# 运行单个单元测试类
./gradlew testDebugUnitTest --tests "com.example.mydemo.ExampleUnitTest"

# 运行仪器测试（需要连接设备或模拟器）
./gradlew connectedAndroidTest

# 运行代码检查
./gradlew lint

# 安装 Debug APK 到已连接设备
./gradlew installDebug

# 清理构建产物
./gradlew clean
```

## 架构说明

这是一个单模块 Android 应用（`com.example.mydemo`），所有 UI 均使用 **Jetpack Compose** 构建，不含任何 XML 布局文件。

**核心技术栈：**
- Kotlin 2.2.10、AGP 9.1.0、Gradle 9.3.1
- Compose BOM `2026.02.01`、Material 3
- 编译/目标 SDK 36，最低 SDK 24，Java 11

**源码结构：**
- `app/src/main/java/com/example/mydemo/` — 主源码目录，目前包含 `MainActivity.kt` 和 `ui/theme/`
- `app/src/test/` — JUnit 4 单元测试（运行在宿主 JVM）
- `app/src/androidTest/` — Espresso / Compose UI 测试（运行在设备或模拟器上）

**依赖管理：** 所有版本号统一在 `gradle/libs.versions.toml`（版本目录）中声明。添加依赖时，应先更新版本目录，再在 `app/build.gradle` 中通过 `libs.*` 别名引用。

**UI 入口：** `MainActivity` 继承 `ComponentActivity`，调用 `enableEdgeToEdge()` 后通过 `setContent { MyDemoTheme { … } }` 设置内容。主题定义在 `ui/theme/Theme.kt` 中，支持 Android 12+ 的动态取色功能。

**当前尚无架构分层** — 项目中暂无 ViewModel、Repository、Navigation 或依赖注入框架，是一个可直接进行功能开发的初始模板。
