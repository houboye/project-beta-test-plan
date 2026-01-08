# Beta Testing SDK - iOS

iOS端Beta测试SDK，用于检查用户是否符合Beta测试条件并展示邀请弹窗。

## 功能特性

- 自动获取设备信息（系统版本、App版本、设备ID）
- 网络请求自动重试（指数退避）
- 响应缓存（减少不必要的网络请求）
- 弹窗展示频率控制
- 支持自定义弹窗UI
- 完整的事件回调

## 集成方式

### 方式1：直接添加源文件（推荐用于Demo）

1. 在 Xcode 中打开 `BateTestingSDKDemo.xcodeproj`
2. 将 `BetaTestingSDK/BetaTestingSDK/` 文件夹（包含 Core、Model、UI、Utils 子文件夹和 BetaTestingSDK.swift）拖入项目
3. 选择 **Copy items if needed** 和 **Create groups**
4. 无需 import 语句，直接使用 SDK 类

### 方式2：使用 Workspace

1. 在 Xcode 中选择 **File → New → Workspace**
2. 保存到 `FrontendSDK/iOS/` 目录
3. 将 `BetaTestingSDK.xcodeproj` 和 `BateTestingSDKDemo.xcodeproj` 拖入 Workspace
4. 在 Demo 的 Target → **General** → **Frameworks** 中添加 `BetaTestingSDK.framework`
5. 在代码中添加 `import BetaTestingSDK`

### 方式3：添加为 Framework 依赖

将 `BetaTestingSDK` 文件夹拖入你的Xcode项目，作为 embedded framework。

### 2. 配置SDK

```swift
import BetaTestingSDK

// 在App启动时配置
BetaTestingSDK.shared.configure(
    serverHost: "https://api.example.com",
    debugMode: true
)

// 设置用户信息
BetaTestingSDK.shared.setUser(
    userId: "user_123",
    isActiveUser: true
)
```

### 3. 检查Beta资格

```swift
// 检查并自动展示弹窗
BetaTestingSDK.shared.checkBeta(in: self) { result in
    switch result {
    case .success(let response):
        print("是否符合条件: \(response.eligible)")
    case .failure(let error):
        print("检查失败: \(error)")
    }
}

// 仅检查，不展示弹窗
BetaTestingSDK.shared.checkEligibilityOnly { result in
    // ...
}
```

## 自定义配置

```swift
let config = BTConfig.shared

// 设置弹窗展示间隔（小时）
config.popupIntervalHours = 24

// 设置缓存有效期（秒）
config.cacheTTL = 300

// 设置请求超时时间（秒）
config.requestTimeout = 30

// 设置最大重试次数
config.maxRetryCount = 3
```

## 自定义弹窗

### 使用协议

```swift
class CustomPopupProvider: BTCustomPopupProvider {
    func createPopupView(for info: BTBetaInfo) -> UIView {
        // 返回自定义视图
    }
    
    func showPopup(for info: BTBetaInfo, in viewController: UIViewController, 
                   onAction: @escaping () -> Void, onDismiss: @escaping () -> Void) {
        // 展示自定义弹窗
    }
}

// 设置自定义弹窗
BetaTestingSDK.shared.customPopupProvider = CustomPopupProvider()
```

### 使用委托

```swift
class MyDelegate: BTPopupDelegate {
    func popupWillShow(_ info: BTBetaInfo) { }
    func popupDidShow(_ info: BTBetaInfo) { }
    func popupDidTapAction(_ info: BTBetaInfo) { }
    func popupDidDismiss(_ info: BTBetaInfo) { }
}

BetaTestingSDK.shared.delegate = MyDelegate()
```

## Demo运行

1. 启动后端服务器（Java或Node版本）
2. 打开 `BateTestingSDKDemo.xcodeproj`
3. 在模拟器或真机上运行
4. 输入服务器地址，点击"检查Beta资格"

## 目录结构

```
BetaTestingSDK/
├── BetaTestingSDK.swift     # 主入口
├── Core/
│   ├── BTConfig.swift       # 配置管理
│   ├── BTNetworkManager.swift # 网络请求
│   └── BTCacheManager.swift # 缓存管理
├── Model/
│   ├── BTBetaInfo.swift     # Beta信息模型
│   ├── BTUserContext.swift  # 用户上下文
│   └── BTBetaResponse.swift # 响应模型
├── UI/
│   ├── BTPopupView.swift    # 默认弹窗
│   └── BTPopupProtocol.swift # 弹窗协议
└── Utils/
    └── BTLogger.swift       # 日志工具
```
