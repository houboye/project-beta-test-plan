# Beta Testing SDK - React Native

React Native端Beta测试SDK，用于检查用户是否符合Beta测试条件并展示邀请弹窗。

## 功能特性

- 跨平台支持（iOS和Android）
- TypeScript支持
- 网络请求自动重试（指数退避）
- 响应缓存（减少不必要的网络请求）
- 弹窗展示频率控制
- 支持自定义弹窗UI
- 完整的事件回调

## 集成方式

### 1. 添加SDK

将 `beta-testing-sdk` 文件夹复制到你的项目中，然后在 `package.json` 添加：

```json
{
  "dependencies": {
    "beta-testing-sdk": "file:./beta-testing-sdk"
  }
}
```

### 2. 配置SDK

```typescript
import betaTestingSDK from 'beta-testing-sdk';

// 在应用启动时配置
betaTestingSDK.configure({
  serverHost: 'https://api.example.com',
  debugMode: true,
});

// 设置用户信息
betaTestingSDK.setUser({
  userId: 'user_123',
  isActiveUser: true,
});
```

### 3. 在组件中使用

```tsx
import React, { useState, useEffect } from 'react';
import betaTestingSDK, { PopupModal, PopupState, BTBetaInfo } from 'beta-testing-sdk';

const App = () => {
  const [popupState, setPopupState] = useState<PopupState>({
    visible: false,
    betaInfo: null,
    onAction: () => {},
    onDismiss: () => {},
  });

  useEffect(() => {
    // 设置弹窗状态回调
    betaTestingSDK.setPopupStateCallback(setPopupState);
  }, []);

  const checkBeta = async () => {
    try {
      const response = await betaTestingSDK.checkBeta();
      console.log('是否符合条件:', response.eligible);
    } catch (e) {
      console.error('检查失败:', e);
    }
  };

  return (
    <>
      {/* 你的应用内容 */}
      <Button title="检查Beta资格" onPress={checkBeta} />
      
      {/* 弹窗组件 */}
      {popupState.betaInfo && (
        <PopupModal
          visible={popupState.visible}
          betaInfo={popupState.betaInfo}
          onAction={popupState.onAction}
          onDismiss={() => {
            setPopupState(prev => ({ ...prev, visible: false }));
            popupState.onDismiss();
          }}
        />
      )}
    </>
  );
};
```

## 自定义配置

```typescript
betaTestingSDK.configure({
  serverHost: 'https://api.example.com',
  debugMode: true,
  popupIntervalHours: 24,  // 弹窗展示间隔（小时）
  cacheTTL: 300000,        // 缓存有效期（毫秒）
  requestTimeout: 30000,   // 请求超时时间（毫秒）
  maxRetryCount: 3,        // 最大重试次数
});
```

## 自定义弹窗

### 使用监听器

```typescript
betaTestingSDK.popupListener = {
  onPopupWillShow: (info) => console.log('弹窗将要展示'),
  onPopupDidShow: (info) => console.log('弹窗已展示'),
  onPopupDidTapAction: (info) => console.log('用户点击操作'),
  onPopupDidDismiss: (info) => console.log('弹窗已关闭'),
};
```

### 使用自定义弹窗

```typescript
betaTestingSDK.customPopupBuilder = {
  showPopup: (info, onAction, onDismiss) => {
    // 展示自定义弹窗
  },
};
```

## API参考

### betaTestingSDK.configure(options)

配置SDK。

### betaTestingSDK.setUser(options)

设置用户信息。

### betaTestingSDK.checkBeta(options)

检查Beta资格并展示弹窗。

### betaTestingSDK.checkEligibilityOnly(options)

仅检查资格，不展示弹窗。

### betaTestingSDK.clearCache()

清除所有缓存。

### betaTestingSDK.resetPopupState()

重置弹窗展示状态。

## 目录结构

```
beta-testing-sdk/
├── src/
│   ├── index.ts           # 主入口
│   ├── config.ts          # 配置管理
│   ├── cacheManager.ts    # 缓存管理
│   ├── networkManager.ts  # 网络请求
│   ├── models/
│   │   ├── BetaInfo.ts
│   │   ├── UserContext.ts
│   │   └── BetaResponse.ts
│   └── ui/
│       ├── PopupModal.tsx
│       └── PopupBuilder.ts
├── package.json
└── tsconfig.json
```
