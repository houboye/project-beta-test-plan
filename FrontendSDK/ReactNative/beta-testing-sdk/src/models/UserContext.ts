import { Platform } from 'react-native';

/**
 * 用户上下文信息
 */
export interface BTUserContext {
  userId?: string;
  platform: string;
  appVersion: string;
  osVersion: string;
  deviceId: string;
  isActiveUser: boolean;
}

/**
 * 创建用户上下文
 */
export function createUserContext(options: {
  userId?: string;
  appVersion?: string;
  isActiveUser?: boolean;
}): BTUserContext {
  return {
    userId: options.userId,
    platform: Platform.OS === 'ios' ? 'iOS' : 'Android',
    appVersion: options.appVersion || '1.0.0',
    osVersion: Platform.Version.toString(),
    deviceId: generateDeviceId(),
    isActiveUser: options.isActiveUser || false,
  };
}

function generateDeviceId(): string {
  // 生成简单的设备ID
  return `${Date.now()}-${Math.random().toString(36).substring(2, 15)}`;
}
