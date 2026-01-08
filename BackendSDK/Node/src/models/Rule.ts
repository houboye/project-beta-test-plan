import { Platform, platformFromString } from './Platform';
import { BetaInfo, createBetaInfo } from './BetaInfo';

/**
 * Beta测试规则配置
 */
export interface Rule {
  id: string;
  name: string;
  enabled: boolean;
  createdAt: number;
  updatedAt: number;
  
  // 白名单配置
  whitelistEnabled: boolean;
  whitelist: Set<string>;
  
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

export function createRule(data: Record<string, unknown>): Rule {
  const now = Date.now();
  
  const whitelist = new Set<string>();
  if (Array.isArray(data.whitelist)) {
    data.whitelist.forEach((id: unknown) => {
      if (typeof id === 'string') {
        whitelist.add(id);
      }
    });
  }
  
  return {
    id: (data.id as string) || generateId(),
    name: (data.name as string) || '',
    enabled: Boolean(data.enabled),
    createdAt: (data.createdAt as number) || now,
    updatedAt: now,
    
    whitelistEnabled: Boolean(data.whitelistEnabled),
    whitelist,
    
    singlePlatform: Boolean(data.singlePlatform),
    targetPlatform: platformFromString(data.targetPlatform as string | undefined),
    
    targetAppVersion: data.targetAppVersion as string | undefined,
    targetOsVersion: data.targetOsVersion as string | undefined,
    
    activeUserPercentageEnabled: Boolean(data.activeUserPercentageEnabled),
    activeUserPercentage: Math.max(0, Math.min(100, Number(data.activeUserPercentage) || 0)),
    totalUserPercentageEnabled: Boolean(data.totalUserPercentageEnabled),
    totalUserPercentage: Math.max(0, Math.min(100, Number(data.totalUserPercentage) || 0)),
    
    startTime: Number(data.startTime) || 0,
    endTime: Number(data.endTime) || 0,
    
    betaInfo: data.betaInfo ? createBetaInfo(data.betaInfo as Record<string, unknown>) : {
      title: '',
      message: '',
      actionUrl: '',
      buttonText: ''
    }
  };
}

export function ruleToJson(rule: Rule): Record<string, unknown> {
  return {
    id: rule.id,
    name: rule.name,
    enabled: rule.enabled,
    createdAt: rule.createdAt,
    updatedAt: rule.updatedAt,
    whitelistEnabled: rule.whitelistEnabled,
    whitelist: Array.from(rule.whitelist),
    singlePlatform: rule.singlePlatform,
    targetPlatform: rule.targetPlatform,
    targetAppVersion: rule.targetAppVersion,
    targetOsVersion: rule.targetOsVersion,
    activeUserPercentageEnabled: rule.activeUserPercentageEnabled,
    activeUserPercentage: rule.activeUserPercentage,
    totalUserPercentageEnabled: rule.totalUserPercentageEnabled,
    totalUserPercentage: rule.totalUserPercentage,
    startTime: rule.startTime,
    endTime: rule.endTime,
    betaInfo: rule.betaInfo
  };
}

export function isInTimeWindow(rule: Rule): boolean {
  if (rule.startTime === 0 && rule.endTime === 0) {
    return true;
  }
  const now = Date.now();
  if (rule.startTime > 0 && now < rule.startTime) {
    return false;
  }
  if (rule.endTime > 0 && now > rule.endTime) {
    return false;
  }
  return true;
}

function generateId(): string {
  return 'rule_' + Math.random().toString(36).substring(2, 15);
}
