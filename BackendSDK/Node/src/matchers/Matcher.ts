import { Rule } from '../models/Rule';
import { UserContext } from '../models/UserContext';

/**
 * 规则匹配器接口
 */
export interface Matcher {
  /**
   * 检查用户是否匹配规则
   */
  matches(rule: Rule, context: UserContext): boolean;
  
  /**
   * 获取匹配器名称
   */
  getName(): string;
}
