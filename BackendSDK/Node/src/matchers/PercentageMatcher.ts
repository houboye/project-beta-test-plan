import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 百分比匹配器
 */
export class PercentageMatcher implements Matcher {
  matches(rule: Rule, context: UserContext): boolean {
    // 检查活跃用户百分比
    if (rule.activeUserPercentageEnabled) {
      if (!context.isActiveUser) {
        return false;
      }
      if (!this.isInPercentage(context, rule.activeUserPercentage)) {
        return false;
      }
    }
    
    // 检查总用户百分比
    if (rule.totalUserPercentageEnabled) {
      if (!this.isInPercentage(context, rule.totalUserPercentage)) {
        return false;
      }
    }
    
    return true;
  }
  
  private isInPercentage(context: UserContext, percentage: number): boolean {
    if (percentage <= 0) {
      return false;
    }
    if (percentage >= 100) {
      return true;
    }
    
    // 使用用户ID或设备ID计算哈希
    const identifier = context.userId || context.deviceId;
    if (!identifier) {
      return false;
    }
    
    // 计算稳定的哈希值
    const hash = this.stableHash(identifier);
    const bucket = Math.abs(hash % 100);
    
    return bucket < percentage;
  }
  
  private stableHash(str: string): number {
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
      hash = 31 * hash + str.charCodeAt(i);
      hash = hash | 0; // Convert to 32bit integer
    }
    return hash;
  }
  
  getName(): string {
    return 'PercentageMatcher';
  }
}
