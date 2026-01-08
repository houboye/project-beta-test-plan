# Beta Testing SDK

Beta测试邀请系统 - 向特定用户发送Beta测试邀请，引导用户下载测试版本。

## 项目简介

此项目可以向特定的用户发送Beta测试信息。例如在iOS app上命中规则的用户会收到弹窗，引导用户去TestFlight下载Beta测试版本。

## 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                          Boss 管理系统                           │
│                    (React + TypeScript SPA)                     │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                          后端 SDK                               │
│              ┌─────────────────┬─────────────────┐              │
│              │   Java SDK      │   Node SDK      │              │
│              │  (纯Java实现)    │ (TypeScript)    │              │
│              └─────────────────┴─────────────────┘              │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                          前端 SDK                               │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐    │
│  │   iOS    │  │ Android  │  │ Flutter  │  │ React Native │    │
│  │  Swift   │  │  Kotlin  │  │   Dart   │  │  TypeScript  │    │
│  └──────────┘  └──────────┘  └──────────┘  └──────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

## 功能特性

### Boss 管理系统
- 白名单配置（userId）
- 平台选择（iOS/Android/全部）
- 版本号指定
- 活跃用户百分比
- 总用户百分比
- 系统版本号筛选
- 跳转链接配置
- 时间窗口控制
- 规则优先级管理

### 后端 SDK
- 规则存储与管理
- 多维度用户筛选
- 白名单匹配
- 版本号匹配
- 百分比抽样
- RESTful API

### 前端 SDK
- 自动获取设备信息
- 网络请求自动重试
- 响应缓存
- 弹窗展示频率控制
- 自定义弹窗UI
- 完整事件回调

## 快速开始

### 1. 启动后端服务

#### Java版本
```bash
cd BackendSDK/Java
mvn clean package
java -jar target/beta-testing-sdk-1.0.0.jar
```

#### Node版本
```bash
cd BackendSDK/Node
npm run build
npm start
```

服务启动后访问 http://localhost:8080

### 2. 启动Boss管理系统

```bash
cd BackendSDK/Boss
npm install
npm run dev
```

访问 http://localhost:3000

### 3. 集成前端SDK

#### iOS
```swift
import BetaTestingSDK

// 配置
BetaTestingSDK.shared.configure(serverHost: "https://api.example.com")
BetaTestingSDK.shared.setUser(userId: "user_123", isActiveUser: true)

// 检查Beta资格
BetaTestingSDK.shared.checkBeta(in: self) { result in
    // 处理结果
}
```

#### Android
```kotlin
import com.by.betatestingsdk.BetaTestingSDK

// 配置
BetaTestingSDK.configure("https://api.example.com", debugMode = true)
BetaTestingSDK.setUser(context, "user_123", isActiveUser = true)

// 检查Beta资格
BetaTestingSDK.checkBeta(activity) { result ->
    // 处理结果
}
```

#### Flutter
```dart
import 'package:beta_testing_sdk/beta_testing_sdk.dart';

// 配置
BetaTestingSDK().configure(serverHost: 'https://api.example.com');
BetaTestingSDK().setUser(userId: 'user_123', isActiveUser: true);

// 检查Beta资格
final response = await BetaTestingSDK().checkBeta(context);
```

#### React Native
```typescript
import betaTestingSDK from 'beta-testing-sdk';

// 配置
betaTestingSDK.configure({ serverHost: 'https://api.example.com' });
betaTestingSDK.setUser({ userId: 'user_123', isActiveUser: true });

// 检查Beta资格
const response = await betaTestingSDK.checkBeta();
```

## API接口

### 检查Beta资格

```
POST /api/v1/beta/check
Content-Type: application/json

{
  "userId": "user_123",
  "platform": "iOS",
  "appVersion": "1.0.0",
  "osVersion": "17.0",
  "deviceId": "device_abc",
  "isActiveUser": true
}

Response:
{
  "eligible": true,
  "betaInfo": {
    "title": "加入Beta测试",
    "message": "您被邀请参加我们的Beta测试计划！",
    "actionUrl": "https://testflight.apple.com/join/xxxxx",
    "buttonText": "立即加入"
  },
  "ruleId": "rule_001"
}
```

### 规则管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/rules | 获取所有规则 |
| POST | /api/v1/rules | 创建规则 |
| GET | /api/v1/rules/{id} | 获取单个规则 |
| PUT | /api/v1/rules/{id} | 更新规则 |
| DELETE | /api/v1/rules/{id} | 删除规则 |
| POST | /api/v1/rules/{id}/enable | 启用规则 |
| POST | /api/v1/rules/{id}/disable | 禁用规则 |

## 项目结构

```
project-beta-test-plan/
├── BackendSDK/
│   ├── Boss/                 # Boss管理系统 (React)
│   ├── Java/                 # Java后端SDK
│   └── Node/                 # Node后端SDK
├── FrontendSDK/
│   ├── iOS/                  # iOS SDK (Swift)
│   ├── Android/              # Android SDK (Kotlin)
│   ├── Flutter/              # Flutter SDK (Dart)
│   └── ReactNative/          # React Native SDK (TypeScript)
├── FEATURES.md               # 功能需求文档
└── README.md                 # 项目说明
```

## 规则匹配优先级

1. **白名单模式**：启用白名单后，其他条件不生效
2. **时间窗口**：规则必须在有效时间范围内
3. **平台匹配**：检查目标平台
4. **版本匹配**：检查App版本号
5. **系统版本**：检查操作系统版本
6. **百分比抽样**：最后进行随机抽样

## 注意事项

- 同一平台同一时间只能有一个启用的规则
- 新规则启用后，同平台的旧规则自动禁用
- 白名单模式下其他筛选条件不生效
- 建议在生产环境使用数据库存储规则

## 技术特点

- **零依赖**：所有SDK均使用系统原生API实现，无第三方依赖
- **跨平台**：支持iOS、Android、Flutter、React Native
- **类型安全**：全面使用TypeScript/Kotlin/Swift等强类型语言
- **可扩展**：支持自定义弹窗UI和存储实现

## License

MIT
