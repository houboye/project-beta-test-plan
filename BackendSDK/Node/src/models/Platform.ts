/**
 * 平台枚举
 */
export enum Platform {
  IOS = 'iOS',
  ANDROID = 'Android',
  ALL = 'all'
}

export function platformFromString(value: string | undefined): Platform {
  if (!value) return Platform.ALL;
  
  const normalized = value.toLowerCase();
  if (normalized === 'ios') return Platform.IOS;
  if (normalized === 'android') return Platform.ANDROID;
  return Platform.ALL;
}
