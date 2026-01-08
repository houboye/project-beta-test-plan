import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 白名单匹配器
 */
export class WhitelistMatcher implements Matcher {
  matches(rule: Rule, context: UserContext): boolean {
    // 如果白名单未启用，跳过此匹配器
    if (!rule.whitelistEnabled) {
      return true;
    }
    
    // 白名单启用时，用户必须在白名单中
    if (!context.userId) {
      return false;
    }
    
    return rule.whitelist.has(context.userId);
  }
  
  getName(): string {
    return 'WhitelistMatcher';
  }
}
