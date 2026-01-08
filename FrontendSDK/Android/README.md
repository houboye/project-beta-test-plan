# Beta Testing SDK - Android

Android端Beta测试SDK，用于检查用户是否符合Beta测试条件并展示邀请弹窗。

## 功能特性

- 自动获取设备信息（系统版本、App版本、设备ID）
- 网络请求自动重试（指数退避）
- 响应缓存（减少不必要的网络请求）
- 弹窗展示频率控制
- 支持自定义弹窗UI
- 完整的事件回调

## 集成方式

### 1. 添加SDK模块

将 `BetaTestingSDK` 模块添加到你的项目中，在 `settings.gradle.kts` 添加：

```kotlin
include(":BetaTestingSDK")
```

在 app 的 `build.gradle.kts` 添加依赖：

```kotlin
dependencies {
    implementation(project(":BetaTestingSDK"))
}
```

### 2. 添加网络权限

在 `AndroidManifest.xml` 添加：

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### 3. 配置SDK

```kotlin
import com.by.betatestingsdk.BetaTestingSDK

// 在Application或Activity中配置
BetaTestingSDK.configure(
    serverHost = "https://api.example.com",
    debugMode = true
)

// 设置用户信息
BetaTestingSDK.setUser(
    context = this,
    userId = "user_123",
    isActiveUser = true
)
```

### 4. 检查Beta资格

```kotlin
// 检查并自动展示弹窗
BetaTestingSDK.checkBeta(activity) { result ->
    result.fold(
        onSuccess = { response ->
            println("是否符合条件: ${response.eligible}")
        },
        onFailure = { error ->
            println("检查失败: ${error.message}")
        }
    )
}

// 仅检查，不展示弹窗
BetaTestingSDK.checkEligibilityOnly(context) { result ->
    // ...
}
```

## 自定义配置

```kotlin
import com.by.betatestingsdk.core.BTConfig

// 设置弹窗展示间隔（小时）
BTConfig.popupIntervalHours = 24

// 设置缓存有效期（毫秒）
BTConfig.cacheTTL = 300000

// 设置请求超时时间（毫秒）
BTConfig.requestTimeout = 30000

// 设置最大重试次数
BTConfig.maxRetryCount = 3
```

## 自定义弹窗

### 使用监听器

```kotlin
import com.by.betatestingsdk.ui.BTPopupListener

BetaTestingSDK.popupListener = object : BTPopupListener {
    override fun onPopupWillShow(info: BTBetaInfo) { }
    override fun onPopupDidShow(info: BTBetaInfo) { }
    override fun onPopupDidTapAction(info: BTBetaInfo) { }
    override fun onPopupDidDismiss(info: BTBetaInfo) { }
}
```

### 使用自定义弹窗

```kotlin
import com.by.betatestingsdk.ui.BTCustomPopupProvider

BetaTestingSDK.customPopupProvider = object : BTCustomPopupProvider {
    override fun createPopupView(context: Context, info: BTBetaInfo): View {
        // 返回自定义视图
    }
    
    override fun showPopup(
        context: Context,
        info: BTBetaInfo,
        onAction: () -> Unit,
        onDismiss: () -> Unit
    ) {
        // 展示自定义弹窗
    }
}
```

## Demo运行

1. 启动后端服务器（Java或Node版本）
2. 用Android Studio打开项目
3. 在模拟器上运行时，服务器地址使用 `http://10.0.2.2:8080`
4. 在真机上运行时，使用电脑的局域网IP地址

## 目录结构

```
BetaTestingSDK/
├── BetaTestingSDK.kt          # 主入口
├── core/
│   ├── BTConfig.kt            # 配置管理
│   ├── BTNetworkManager.kt    # 网络请求
│   ├── BTCacheManager.kt      # 缓存管理
│   └── BTLogger.kt            # 日志工具
├── model/
│   ├── Platform.kt            # 平台枚举
│   ├── BTBetaInfo.kt          # Beta信息模型
│   ├── BTUserContext.kt       # 用户上下文
│   └── BTBetaResponse.kt      # 响应模型
└── ui/
    ├── BTPopupDialog.kt       # 默认弹窗
    └── BTPopupCustomizer.kt   # 弹窗接口
```
