import { Platform, platformFromString } from './Platform';

/**
 * 用户上下文信息
 */
export interface UserContext {
  userId?: string;
  platform: Platform;
  appVersion?: string;
  osVersion?: string;
  deviceId?: string;
  isActiveUser: boolean;
}

export function createUserContext(data: Record<string, unknown>): UserContext {
  return {
    userId: data.userId as string | undefined,
    platform: platformFromString(data.platform as string | undefined),
    appVersion: data.appVersion as string | undefined,
    osVersion: data.osVersion as string | undefined,
    deviceId: data.deviceId as string | undefined,
    isActiveUser: Boolean(data.isActiveUser)
  };
}
