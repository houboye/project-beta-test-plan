import { Matcher } from './Matcher';
import { Rule, isInTimeWindow } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 时间窗口匹配器
 */
export class TimeWindowMatcher implements Matcher {
  matches(rule: Rule, _context: UserContext): boolean {
    return isInTimeWindow(rule);
  }
  
  getName(): string {
    return 'TimeWindowMatcher';
  }
}
