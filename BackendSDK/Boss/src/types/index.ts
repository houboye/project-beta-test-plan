/**
 * 平台枚举
 */
export type Platform = 'iOS' | 'Android' | 'all';

/**
 * Beta信息
 */
export interface BetaInfo {
  title: string;
  message: string;
  actionUrl: string;
  buttonText: string;
}

/**
 * 规则配置
 */
export interface Rule {
  id: string;
  name: string;
  enabled: boolean;
  createdAt: number;
  updatedAt: number;
  
  // 白名单配置
  whitelistEnabled: boolean;
  whitelist: string[];
  
  // 平台配置
  singlePlatform: boolean;
  targetPlatform: Platform;
  
  // 版本配置
  targetAppVersion?: string;
  targetOsVersion?: string;
  
  // 百分比配置
  activeUserPercentageEnabled: boolean;
  activeUserPercentage: number;
  totalUserPercentageEnabled: boolean;
  totalUserPercentage: number;
  
  // 时间窗口
  startTime: number;
  endTime: number;
  
  // 弹窗信息
  betaInfo: BetaInfo;
}

/**
 * 创建规则的表单数据
 */
export interface RuleFormData {
  name: string;
  whitelistEnabled: boolean;
  whitelist: string;
  singlePlatform: boolean;
  targetPlatform: Platform;
  targetAppVersion: string;
  targetOsVersion: string;
  activeUserPercentageEnabled: boolean;
  activeUserPercentage: number;
  totalUserPercentageEnabled: boolean;
  totalUserPercentage: number;
  startTime: string;
  endTime: string;
  betaTitle: string;
  betaMessage: string;
  actionUrl: string;
  buttonText: string;
}

/**
 * API响应
 */
export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: string;
}
