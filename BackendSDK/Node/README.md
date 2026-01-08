# Beta Testing SDK - Node.js

Node.js后端SDK，用于Beta测试用户资格检查。使用TypeScript编写，无第三方依赖。

## 功能特性

- 规则配置与管理
- 白名单匹配
- 平台筛选（iOS/Android）
- 版本号匹配
- 系统版本匹配
- 百分比抽样（活跃用户/总用户）
- 时间窗口控制

## 快速开始

### 编译

```bash
cd BackendSDK/Node
npm run build
```

### 运行Demo服务器

```bash
npm start
# 或指定端口
node dist/demo/server.js 9090
```

### 开发模式

```bash
npm run dev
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
```

**响应示例：**

```json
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

#### 获取所有规则

```
GET /api/v1/rules
```

#### 创建规则

```
POST /api/v1/rules
Content-Type: application/json

{
  "name": "iOS Beta Test",
  "enabled": true,
  "singlePlatform": true,
  "targetPlatform": "iOS",
  "targetAppVersion": "1.0.0",
  "totalUserPercentageEnabled": true,
  "totalUserPercentage": 50,
  "betaInfo": {
    "title": "Beta测试邀请",
    "message": "欢迎加入测试",
    "actionUrl": "https://example.com",
    "buttonText": "加入"
  }
}
```

#### 启用/禁用规则

```
POST /api/v1/rules/{id}/enable
POST /api/v1/rules/{id}/disable
```

## 集成到项目

### 作为SDK使用

```typescript
import { BetaTestingService, createUserContext, Platform } from 'beta-testing-sdk';

// 创建服务实例
const service = new BetaTestingService();

// 创建用户上下文
const context = createUserContext({
  userId: 'user_123',
  platform: 'iOS',
  appVersion: '1.0.0',
  osVersion: '17.0'
});

// 检查资格
const response = service.checkEligibility(context);
if (response.eligible) {
  const { betaInfo } = response;
  // 返回给客户端
}
```

### 自定义存储

```typescript
import { RuleStorage, BetaTestingService } from 'beta-testing-sdk';

// 实现自定义存储（如MySQL、Redis等）
class MySQLRuleStorage implements RuleStorage {
  // 实现接口方法
}

// 使用自定义存储
const service = new BetaTestingService(new MySQLRuleStorage());
```

## 规则优先级

1. 白名单模式：启用白名单后，其他条件不生效
2. 时间窗口：规则必须在有效时间内
3. 平台匹配：检查目标平台
4. 版本匹配：检查App版本
5. 系统版本：检查OS版本
6. 百分比抽样：最后进行随机抽样
