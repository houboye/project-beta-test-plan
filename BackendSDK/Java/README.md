# Beta Testing SDK - Java

Java后端SDK，用于Beta测试用户资格检查。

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
cd BackendSDK/Java
mvn clean package
```

### 运行Demo服务器

```bash
java -jar target/beta-testing-sdk-1.0.0.jar
# 或指定端口
java -jar target/beta-testing-sdk-1.0.0.jar 9090
```

### 直接运行（无需Maven）

```bash
cd BackendSDK/Java
javac -d out src/main/java/com/by/betatesting/**/*.java demo/BetaTestingDemo.java
java -cp out demo.BetaTestingDemo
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

```java
import com.by.betatesting.BetaTestingService;
import com.by.betatesting.model.*;

// 创建服务实例
BetaTestingService service = new BetaTestingService();

// 创建用户上下文
UserContext context = new UserContext();
context.setUserId("user_123");
context.setPlatform(Platform.IOS);
context.setAppVersion("1.0.0");
context.setOsVersion("17.0");

// 检查资格
BetaResponse response = service.checkEligibility(context);
if (response.isEligible()) {
    BetaInfo info = response.getBetaInfo();
    // 返回给客户端
}
```

### 自定义存储

```java
import com.by.betatesting.storage.RuleStorage;

// 实现自定义存储（如MySQL、Redis等）
public class MySQLRuleStorage implements RuleStorage {
    // 实现接口方法
}

// 使用自定义存储
BetaTestingService service = new BetaTestingService(new MySQLRuleStorage());
```

## 规则优先级

1. 白名单模式：启用白名单后，其他条件不生效
2. 时间窗口：规则必须在有效时间内
3. 平台匹配：检查目标平台
4. 版本匹配：检查App版本
5. 系统版本：检查OS版本
6. 百分比抽样：最后进行随机抽样
