import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 系统版本匹配器
 */
export class OsVersionMatcher implements Matcher {
  matches(rule: Rule, context: UserContext): boolean {
    const targetOsVersion = rule.targetOsVersion;
    
    // 如果未配置目标系统版本，跳过匹配
    if (!targetOsVersion) {
      return true;
    }
    
    const userOsVersion = context.osVersion;
    if (!userOsVersion) {
      return false;
    }
    
    // 多版本匹配
    if (targetOsVersion.includes(',')) {
      const versions = targetOsVersion.split(',');
      return versions.some(v => this.matchesSingleVersion(userOsVersion, v.trim()));
    }
    
    return this.matchesSingleVersion(userOsVersion, targetOsVersion);
  }
  
  private matchesSingleVersion(userVersion: string, targetVersion: string): boolean {
    if (targetVersion.endsWith('*')) {
      // 前缀匹配
      const prefix = targetVersion.slice(0, -1);
      return userVersion.startsWith(prefix);
    } else if (targetVersion.startsWith('>=')) {
      const minVersion = targetVersion.slice(2);
      return this.compareVersions(userVersion, minVersion) >= 0;
    } else if (targetVersion.startsWith('>')) {
      const minVersion = targetVersion.slice(1);
      return this.compareVersions(userVersion, minVersion) > 0;
    } else if (targetVersion.startsWith('<=')) {
      const maxVersion = targetVersion.slice(2);
      return this.compareVersions(userVersion, maxVersion) <= 0;
    } else if (targetVersion.startsWith('<')) {
      const maxVersion = targetVersion.slice(1);
      return this.compareVersions(userVersion, maxVersion) < 0;
    } else {
      // 精确匹配
      return this.compareVersions(userVersion, targetVersion) === 0;
    }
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
    return 'OsVersionMatcher';
  }
}
