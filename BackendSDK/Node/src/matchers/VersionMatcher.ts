import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 版本匹配器
 */
export class VersionMatcher implements Matcher {
  matches(rule: Rule, context: UserContext): boolean {
    const targetVersion = rule.targetAppVersion;
    
    // 如果未配置目标版本，跳过匹配
    if (!targetVersion) {
      return true;
    }
    
    const userVersion = context.appVersion;
    if (!userVersion) {
      return false;
    }
    
    // 支持版本前缀匹配
    if (targetVersion.endsWith('*')) {
      const prefix = targetVersion.slice(0, -1);
      return userVersion.startsWith(prefix);
    }
    
    return this.compareVersions(userVersion, targetVersion) === 0;
  }
  
  private compareVersions(v1: string, v2: string): number {
    const parts1 = v1.split('.');
    const parts2 = v2.split('.');
    
    const maxLength = Math.max(parts1.length, parts2.length);
    
    for (let i = 0; i < maxLength; i++) {
      const num1 = i < parts1.length ? this.parseVersionPart(parts1[i]) : 0;
      const num2 = i < parts2.length ? this.parseVersionPart(parts2[i]) : 0;
      
      if (num1 !== num2) {
        return num1 - num2;
      }
    }
    
    return 0;
  }
  
  private parseVersionPart(part: string): number {
    const match = part.match(/^\d+/);
    return match ? parseInt(match[0], 10) : 0;
  }
  
  getName(): string {
    return 'VersionMatcher';
  }
}
