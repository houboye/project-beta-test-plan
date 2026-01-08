# Beta Testing Boss 管理系统

可视化的Beta测试规则管理平台，用于配置和管理Beta测试规则。

## 功能特性

- 规则创建、编辑、删除
- 规则启用/禁用（同平台同时间只能有一个启用的规则）
- 白名单配置
- 平台选择（iOS/Android）
- 版本号指定
- 用户百分比配置
- 时间窗口设置
- 弹窗内容配置

## 快速开始

### 1. 安装依赖

```bash
cd BackendSDK/Boss
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

## 使用说明

### 前置条件

需要先启动后端服务（Java或Node版本）：

```bash
# Java版本
cd BackendSDK/Java
mvn clean package
java -jar target/beta-testing-sdk-1.0.0.jar

# 或 Node版本
cd BackendSDK/Node
npm run build
npm start
```

### 创建规则

1. 点击"创建规则"按钮
2. 填写规则名称
3. 选择配置方式：
   - **白名单模式**：只有指定用户ID的用户可以参与
   - **条件模式**：根据平台、版本、百分比等条件筛选
4. 配置弹窗内容（标题、消息、跳转链接、按钮文字）
5. 点击"创建规则"保存

### 规则管理

- **启用/禁用**：同一平台同一时间只能有一个启用的规则
- **编辑**：修改规则配置
- **删除**：删除规则

### 配置说明

| 配置项 | 说明 |
|--------|------|
| 白名单模式 | 启用后只检查白名单，其他条件忽略 |
| 单一平台 | 限制规则只在指定平台生效 |
| 目标App版本 | 精确匹配或前缀匹配（如 1.0.*） |
| 目标系统版本 | 支持比较运算符（如 >=16.0） |
| 活跃用户百分比 | 在活跃用户中随机抽取指定比例 |
| 总用户百分比 | 在所有用户中随机抽取指定比例 |
| 时间窗口 | 规则生效的时间范围 |

## 技术栈

- React 18
- TypeScript
- Vite
- CSS Modules

## 目录结构

```
Boss/
├── src/
│   ├── components/
│   │   ├── RuleForm.tsx       # 规则表单组件
│   │   ├── RuleForm.module.css
│   │   ├── RuleList.tsx       # 规则列表组件
│   │   └── RuleList.module.css
│   ├── services/
│   │   └── api.ts             # API服务
│   ├── types/
│   │   └── index.ts           # 类型定义
│   ├── utils/
│   │   └── storage.ts         # 本地存储工具
│   ├── App.tsx                # 主应用
│   ├── App.module.css
│   └── main.tsx               # 入口文件
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```
