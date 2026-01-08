import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';
import { Platform } from '../models/Platform';

/**
 * 平台匹配器
 */
export class PlatformMatcher implements Matcher {
  matches(rule: Rule, context: UserContext): boolean {
    // 如果未启用单一平台限制，所有平台都匹配
    if (!rule.singlePlatform) {
      return true;
    }
    
    // 如果目标平台为空或ALL，所有平台都匹配
    if (!rule.targetPlatform || rule.targetPlatform === Platform.ALL) {
      return true;
    }
    
    // 用户平台必须与目标平台匹配
    return rule.targetPlatform === context.platform;
  }
  
  getName(): string {
    return 'PlatformMatcher';
  }
}
