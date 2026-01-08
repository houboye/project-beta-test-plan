import { Matcher } from './Matcher';
import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';
import { WhitelistMatcher } from './WhitelistMatcher';
import { PlatformMatcher } from './PlatformMatcher';
import { VersionMatcher } from './VersionMatcher';
import { OsVersionMatcher } from './OsVersionMatcher';
import { PercentageMatcher } from './PercentageMatcher';
import { TimeWindowMatcher } from './TimeWindowMatcher';

export interface MatchResult {
  matched: boolean;
  reason?: string;
}

/**
 * 规则匹配器组合
 */
export class RuleMatcher {
  private matchers: Matcher[];
  private debugMode: boolean;
  
  constructor(debugMode = false) {
    this.debugMode = debugMode;
    this.matchers = [
      new TimeWindowMatcher(),
      new WhitelistMatcher(),
      new PlatformMatcher(),
      new VersionMatcher(),
      new OsVersionMatcher(),
      new PercentageMatcher()
    ];
  }
  
  match(rule: Rule, context: UserContext): MatchResult {
    // 规则未启用
    if (!rule.enabled) {
      return { matched: false, reason: 'Rule is not enabled' };
    }
    
    // 如果白名单启用，只检查白名单
    if (rule.whitelistEnabled) {
      const whitelistMatcher = new WhitelistMatcher();
      if (whitelistMatcher.matches(rule, context)) {
        return { matched: true };
      } else {
        return { matched: false, reason: 'User not in whitelist' };
      }
    }
    
    // 依次检查所有匹配器
    for (const matcher of this.matchers) {
      if (!matcher.matches(rule, context)) {
        if (this.debugMode) {
          console.log(`[DEBUG] Matcher failed: ${matcher.getName()}`);
        }
        return { matched: false, reason: `Failed at: ${matcher.getName()}` };
      }
    }
    
    return { matched: true };
  }
}
