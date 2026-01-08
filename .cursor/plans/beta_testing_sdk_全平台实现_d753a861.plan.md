---
name: Beta Testing SDK 全平台实现
overview: 根据 FEATURES.md 的功能需求，实现完整的 Beta 测试邀请系统，包括 iOS/Android/Flutter/ReactNative 前端 SDK、Java/Node 后端 SDK、以及 React+TypeScript 的 Boss 管理系统。
todos:
  - id: backend-java
    content: 实现 Java 后端 SDK（模型、规则匹配器、存储接口、Demo 服务）
    status: completed
  - id: backend-node
    content: 实现 Node 后端 SDK（TypeScript 版本，包含 Express Demo）
    status: completed
    dependencies:
      - backend-java
  - id: sdk-ios
    content: 实现 iOS SDK（配置、网络、缓存、弹窗 UI、Demo App）
    status: completed
    dependencies:
      - backend-java
  - id: sdk-android
    content: 实现 Android SDK（Kotlin 版本，配置、网络、弹窗、Demo App）
    status: completed
    dependencies:
      - backend-java
  - id: sdk-flutter
    content: 实现 Flutter SDK（Dart 插件 + Demo App）
    status: completed
    dependencies:
      - sdk-ios
      - sdk-android
  - id: sdk-rn
    content: 实现 ReactNative SDK（TypeScript + Demo App）
    status: completed
    dependencies:
      - sdk-ios
      - sdk-android
  - id: boss-system
    content: 实现 Boss 管理系统（React + TypeScript SPA）
    status: completed
    dependencies:
      - backend-node
  - id: docs
    content: 完善 README.md 和 .gitignore 文件
    status: completed
---

# Beta Testing SDK 全平台实现计划

## 系统架构

```mermaid
flowchart TB
    subgraph Frontend [前端 SDK]
        iOS[iOS SDK]
        Android[Android SDK]
        Flutter[Flutter SDK]
        RN[ReactNative SDK]
    end
    
    subgraph Backend [后端服务]
        JavaSDK[Java SDK]
        NodeSDK[Node SDK]
    end
    
    subgraph Admin [管理系统]
        Boss[Boss 管理系统]
        DB[(配置存储)]
    end
    
    iOS --> JavaSDK
    Android --> JavaSDK
    Flutter --> NodeSDK
    RN --> NodeSDK
    JavaSDK --> DB
    NodeSDK --> DB
    Boss --> DB
```

## 数据流设计

```mermaid
sequenceDiagram
    participant App as 客户端 App
    participant SDK as 前端 SDK
    participant Backend as 后端 SDK
    participant Boss as Boss 管理系统
    
    Boss->>Backend: 配置规则
    App->>SDK: 初始化 SDK
    SDK->>Backend: 请求检查 Beta 资格
    Backend->>Backend: 规则匹配
    Backend-->>SDK: 返回结果
    SDK->>App: 展示邀请弹窗
    App->>App: 用户点击跳转
```

---

## 一、iOS SDK 实现

### 文件结构

```
FrontendSDK/iOS/BetaTestingSDK/BetaTestingSDK/
├── BetaTestingSDK.swift          # 主入口
├── Core/
│   ├── BTConfig.swift            # 配置管理
│   ├── BTNetworkManager.swift    # 网络请求
│   └── BTCacheManager.swift      # 缓存管理
├── Model/
│   ├── BTBetaInfo.swift          # Beta 信息模型
│   └── BTUserContext.swift       # 用户上下文
├── UI/
│   ├── BTPopupView.swift         # 默认弹窗视图
│   └── BTPopupProtocol.swift     # 自定义弹窗协议
└── Utils/
    └── BTLogger.swift            # 日志工具
```

### 核心功能

- 初始化配置（域名、AppKey）
- 用户上下文设置（userId、设备信息、版本号）
- 检查 Beta 资格 API
- 默认弹窗 UI + 自定义弹窗协议
- 本地缓存（避免重复请求）
- 频率控制（防止频繁弹窗）

---

## 二、Android SDK 实现

### 文件结构

```
FrontendSDK/Android/BetaTestingSDK/src/main/java/com/by/betatestingsdk/
├── BetaTestingSDK.kt             # 主入口
├── core/
│   ├── BTConfig.kt               # 配置管理
│   ├── BTNetworkManager.kt       # 网络请求
│   └── BTCacheManager.kt         # 缓存管理
├── model/
│   ├── BTBetaInfo.kt             # Beta 信息模型
│   └── BTUserContext.kt          # 用户上下文
├── ui/
│   ├── BTPopupDialog.kt          # 默认弹窗
│   └── BTPopupCustomizer.kt      # 自定义弹窗接口
└── utils/
    └── BTLogger.kt               # 日志工具
```

---

## 三、Flutter SDK 实现

### 文件结构

```
FrontendSDK/Flutter/beta_testing_sdk/
├── lib/
│   ├── beta_testing_sdk.dart     # 主入口
│   ├── src/
│   │   ├── config.dart           # 配置
│   │   ├── network_manager.dart  # 网络请求
│   │   ├── cache_manager.dart    # 缓存
│   │   ├── models/
│   │   │   ├── beta_info.dart
│   │   │   └── user_context.dart
│   │   └── ui/
│   │       ├── popup_widget.dart
│   │       └── popup_builder.dart
├── pubspec.yaml
└── example/                      # Demo App
```

---

## 四、ReactNative SDK 实现

### 文件结构

```
FrontendSDK/ReactNative/beta-testing-sdk/
├── src/
│   ├── index.ts                  # 主入口
│   ├── config.ts                 # 配置
│   ├── networkManager.ts         # 网络请求
│   ├── cacheManager.ts           # 缓存
│   ├── models/
│   │   ├── BetaInfo.ts
│   │   └── UserContext.ts
│   └── ui/
│       ├── PopupModal.tsx        # 默认弹窗
│       └── PopupBuilder.ts       # 自定义构建器
├── package.json
└── example/                      # Demo App
```

---

## 五、Java 后端 SDK 实现

### 文件结构

```
BackendSDK/Java/
├── src/main/java/com/by/betatesting/
│   ├── BetaTestingService.java   # 主服务
│   ├── config/
│   │   └── BetaConfig.java       # 配置类
│   ├── model/
│   │   ├── Rule.java             # 规则模型
│   │   ├── UserContext.java      # 用户上下文
│   │   └── BetaResponse.java     # 响应模型
│   ├── matcher/
│   │   ├── RuleMatcher.java      # 规则匹配器
│   │   ├── WhitelistMatcher.java # 白名单匹配
│   │   ├── VersionMatcher.java   # 版本匹配
│   │   └── PercentageMatcher.java # 百分比匹配
│   └── storage/
│       └── RuleStorage.java      # 规则存储接口
├── pom.xml
└── demo/                         # Spring Boot Demo
```

### API 设计

```
POST /api/v1/beta/check
Request: { userId, platform, appVersion, osVersion, deviceId }
Response: { eligible, betaInfo: { title, message, actionUrl } }
```

---

## 六、Node 后端 SDK 实现

### 文件结构

```
BackendSDK/Node/
├── src/
│   ├── index.ts                  # 主入口
│   ├── config.ts                 # 配置
│   ├── models/
│   │   ├── Rule.ts
│   │   ├── UserContext.ts
│   │   └── BetaResponse.ts
│   ├── matchers/
│   │   ├── RuleMatcher.ts
│   │   ├── WhitelistMatcher.ts
│   │   ├── VersionMatcher.ts
│   │   └── PercentageMatcher.ts
│   └── storage/
│       └── RuleStorage.ts
├── package.json
├── tsconfig.json
└── demo/                         # Express Demo
```

---

## 七、Boss 管理系统（React + TypeScript）

### 文件结构

```
BackendSDK/Boss/
├── src/
│   ├── App.tsx
│   ├── index.tsx
│   ├── components/
│   │   ├── RuleForm/             # 规则配置表单
│   │   ├── RuleList/             # 规则列表
│   │   ├── WhitelistEditor/      # 白名单编辑
│   │   └── common/               # 通用组件
│   ├── pages/
│   │   ├── Dashboard.tsx         # 仪表盘
│   │   ├── RuleManagement.tsx    # 规则管理
│   │   └── Settings.tsx          # 设置
│   ├── services/
│   │   └── api.ts                # API 服务
│   ├── types/
│   │   └── index.ts              # 类型定义
│   └── utils/
│       └── storage.ts            # 本地存储
├── package.json
├── tsconfig.json
└── index.html
```

### 功能页面

1. **规则管理页** - 创建/编辑/启用/禁用规则
2. **白名单管理** - 用户 ID 批量导入导出
3. **规则预览** - 测试规则匹配结果
4. **历史记录** - 规则变更日志

---

## 八、补充功能（未在原文档中明确的场景）

### 前端 SDK 增强

| 功能 | 说明 |

|------|------|

| 频率控制 | 同一用户 N 小时内不重复弹窗 |

| 网络重试 | 请求失败自动重试（指数退避） |

| 离线缓存 | 缓存上次结果，网络异常时使用 |

| 生命周期 | App 前后台切换时的处理 |

| 埋点回调 | 弹窗展示/点击/关闭事件回调 |

| A/B 测试 | 支持多套弹窗样式对比 |

### 后端 SDK 增强

| 功能 | 说明 |

|------|------|

| 设备指纹 | 基于 deviceId 的去重 |

| 地区过滤 | 根据 IP 判断地区 |

| 时间窗口 | 规则生效时间范围 |

| 灰度发布 | 按百分比逐步放量 |

| 规则优先级 | 多规则时的优先级排序 |

| 统计报表 | 命中率/转化率统计 |

### Boss 管理系统增强

| 功能 | 说明 |

|------|------|

| 规则模板 | 常用规则快速创建 |

| 批量操作 | 批量启用/禁用规则 |

| 导入导出 | 规则配置 JSON 导出 |

| 操作日志 | 记录所有配置变更 |

| 权限管理 | 多角色权限控制 |

---

## 九、文档完善

### README.md 内容

1. 项目简介与架构图
2. 快速开始指南
3. 各平台 SDK 集成文档
4. API 接口文档
5. Demo 运行说明
6. 常见问题

### .gitignore 配置

- iOS: `*.xcuserstate`, `Pods/`, `build/`
- Android: `*.iml`, `.gradle/`, `build/`
- Flutter: `.dart_tool/`, `build/`
- Node: `node_modules/`, `dist/`
- 通用: `.DS_Store`, `*.log`, `.env`

---

## 实现顺序建议

1. 先完成后端 SDK（Java/Node），定义好 API 接口
2. 再完成 iOS/Android SDK，验证端到端流程
3. 然后完成 Flutter/ReactNative SDK
4. 最后完成 Boss 管理系统
5. 完善 README 和 .gitignore