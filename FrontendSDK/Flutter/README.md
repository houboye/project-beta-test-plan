# Beta Testing SDK - Flutter

Flutter端Beta测试SDK，用于检查用户是否符合Beta测试条件并展示邀请弹窗。

## 功能特性

- 跨平台支持（iOS和Android）
- 自动获取设备信息
- 网络请求自动重试（指数退避）
- 响应缓存（减少不必要的网络请求）
- 弹窗展示频率控制
- 支持自定义弹窗UI
- 完整的事件回调

## 集成方式

### 1. 添加依赖

在 `pubspec.yaml` 中添加：

```yaml
dependencies:
  beta_testing_sdk:
    path: path/to/beta_testing_sdk
```

### 2. 配置SDK

```dart
import 'package:beta_testing_sdk/beta_testing_sdk.dart';

// 在应用启动时配置
BetaTestingSDK().configure(
  serverHost: 'https://api.example.com',
  debugMode: true,
);

// 设置用户信息
BetaTestingSDK().setUser(
  userId: 'user_123',
  isActiveUser: true,
);
```

### 3. 检查Beta资格

```dart
// 检查并自动展示弹窗
try {
  final response = await BetaTestingSDK().checkBeta(context);
  print('是否符合条件: ${response.eligible}');
} catch (e) {
  print('检查失败: $e');
}

// 仅检查，不展示弹窗
final response = await BetaTestingSDK().checkEligibilityOnly();
```

## 自定义配置

```dart
final config = BTConfig();

// 设置弹窗展示间隔（小时）
config.popupIntervalHours = 24;

// 设置缓存有效期
config.cacheTTL = const Duration(seconds: 300);

// 设置请求超时时间
config.requestTimeout = const Duration(seconds: 30);

// 设置最大重试次数
config.maxRetryCount = 3;
```

## 自定义弹窗

### 使用监听器

```dart
class MyListener implements BTPopupListener {
  @override
  void onPopupWillShow(BTBetaInfo info) { }
  
  @override
  void onPopupDidShow(BTBetaInfo info) { }
  
  @override
  void onPopupDidTapAction(BTBetaInfo info) { }
  
  @override
  void onPopupDidDismiss(BTBetaInfo info) { }
}

BetaTestingSDK().popupListener = MyListener();
```

### 使用自定义弹窗

```dart
class MyPopupBuilder implements BTCustomPopupBuilder {
  @override
  Widget buildPopup(
    BuildContext context,
    BTBetaInfo info, {
    required VoidCallback onAction,
    required VoidCallback onDismiss,
  }) {
    // 返回自定义Widget
  }

  @override
  Future<void> showPopup(
    BuildContext context,
    BTBetaInfo info, {
    required VoidCallback onAction,
    required VoidCallback onDismiss,
  }) async {
    // 展示自定义弹窗
  }
}

BetaTestingSDK().customPopupBuilder = MyPopupBuilder();
```

## Demo运行

1. 启动后端服务器（Java或Node版本）
2. 进入example目录：`cd example`
3. 获取依赖：`flutter pub get`
4. 运行应用：`flutter run`

## 目录结构

```
beta_testing_sdk/
├── lib/
│   ├── beta_testing_sdk.dart    # 主入口
│   └── src/
│       ├── config.dart          # 配置管理
│       ├── cache_manager.dart   # 缓存管理
│       ├── network_manager.dart # 网络请求
│       ├── models/
│       │   ├── platform.dart
│       │   ├── beta_info.dart
│       │   ├── user_context.dart
│       │   └── beta_response.dart
│       └── ui/
│           ├── popup_widget.dart
│           └── popup_builder.dart
├── example/                     # Demo应用
└── pubspec.yaml
```
