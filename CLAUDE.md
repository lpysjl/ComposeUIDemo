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

## 应用概述

**家庭物资管家（Pantry）** —— 一个用于记录家中物品购入日期、保质期、并在临期/过期时提醒的单模块 Android 应用（`com.example.mydemo`）。所有 UI 均使用 **Jetpack Compose** 构建，不含任何 XML 布局文件。

## 核心技术栈

- Kotlin 2.2.10、AGP 9.1.0、Gradle 9.3.1
- Compose BOM `2026.02.01`、Material 3、Navigation Compose
- Room 2.7.1（持久化，使用 KSP2 注解处理）
- DataStore Preferences（设置项）
- WorkManager（定时检查临期/过期物品并发送通知）
- ML Kit Image Labeling（拍照识别物品名称）
- Coil（图片加载）
- 编译/目标 SDK 36，最低 SDK 24，Java 11

## 架构分层

应用采用 **Repository + ViewModel + Compose** 单向数据流，按功能分包：

- `data/` —— Room 数据层
  - `Item` 实体、`ItemDao`、`AppDatabase`、`ItemRepository`（仓库门面，Flow 暴露数据）
  - `ShelfLifeMap`：常见物品默认保质期映射表
- `ui/`
  - `list/` —— 物品列表（`ItemListScreen` + `ItemListViewModel`），支持左滑删除
  - `form/` —— 添加/编辑物品表单
  - `settings/` —— 设置界面
  - `theme/` —— Material 3 主题
  - `PantryNavHost.kt` —— Navigation Compose 路由表
  - `ImageStorage.kt` —— 拍照图片本地存储工具
- `settings/` —— `SettingsRepository`（DataStore 封装，临期天数等配置）
- `notification/` —— WorkManager Worker + 通知渠道
- `recognition/` —— ML Kit 图片识别封装
- `PantryApp.kt` —— `Application` 子类，懒加载提供 `itemRepository` / `settingsRepository` 等单例（**无 DI 框架，靠 Application 持有**）
- `MainActivity.kt` —— 仅作为 Compose 入口，承载 `PantryNavHost`

**依赖注入：** 不使用 Hilt/Koin，统一通过 `LocalContext.current.applicationContext as PantryApp` 获取仓库实例，并用 `viewModelFactory { initializer { … } }` 手动构造 ViewModel。新增 ViewModel 时按此模式即可。

**依赖管理：** 所有版本号统一在 `gradle/libs.versions.toml`（版本目录）中声明。添加依赖时，应先更新版本目录，再在 `app/build.gradle` 中通过 `libs.*` 别名引用。

## 测试目录

- `app/src/test/` — JUnit 4 单元测试（运行在宿主 JVM）
- `app/src/androidTest/` — Espresso / Compose UI 测试（运行在设备或模拟器上）

## 网络环境注意事项

国内环境下 Maven Central / Google 源直连可能 TLS 握手失败。当前 `settings.gradle` 已配置腾讯镜像（`mirrors.tencent.com/nexus/repository/maven-public/`），`gradle.properties` 设置了 `systemProp.java.net.preferIPv4Stack=true` 和 `systemProp.https.protocols=TLSv1.3,TLSv1.2`。如果走 VPN/代理（TUN 模式），这两项必须保留，否则 JVM 会绕过代理导致下载失败。

## 已知约束

- **Room 必须 ≥ 2.7.0**：旧版本的 annotation processor 与 Kotlin 2.2 + KSP2 不兼容，会抛 `unexpected jvm signature V`。
