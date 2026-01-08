import { RuleStorage } from './storage/RuleStorage';
import { InMemoryRuleStorage } from './storage/InMemoryRuleStorage';
import { RuleMatcher } from './matchers/RuleMatcher';
import { Rule, createRule } from './models/Rule';
import { UserContext } from './models/UserContext';
import { BetaResponse, eligible, notEligible } from './models/BetaResponse';
import { getConfig } from './config';

/**
 * Beta测试核心服务
 */
export class BetaTestingService {
  private ruleStorage: RuleStorage;
  private ruleMatcher: RuleMatcher;
  
  constructor(ruleStorage?: RuleStorage) {
    this.ruleStorage = ruleStorage || new InMemoryRuleStorage();
    this.ruleMatcher = new RuleMatcher(getConfig().debugMode);
  }
  
  /**
   * 检查用户是否符合Beta测试条件
   */
  checkEligibility(context: UserContext): BetaResponse {
    if (!context) {
      return notEligible('Invalid user context');
    }
    
    // 获取当前平台的活跃规则
    const activeRule = this.ruleStorage.findActiveRule(context.platform);
    
    if (!activeRule) {
      return notEligible('No active rule');
    }
    
    // 双重检查: 确保规则确实是启用状态
    if (!activeRule.enabled) {
      return notEligible('Rule is disabled');
    }
    
    // 执行规则匹配
    const result = this.ruleMatcher.match(activeRule, context);
    
    if (result.matched) {
      return eligible(activeRule.betaInfo, activeRule.id);
    } else {
      return notEligible(result.reason);
    }
  }
  
  /**
   * 创建规则
   */
  createRule(data: Record<string, unknown>): Rule {
    const rule = createRule(data);
    this.ruleStorage.save(rule);
    return rule;
  }
  
  /**
   * 更新规则
   */
  updateRule(id: string, data: Record<string, unknown>): Rule | undefined {
    const existing = this.ruleStorage.findById(id);
    if (existing) {
      const updatedRule = createRule({ ...data, id, createdAt: existing.createdAt });
      this.ruleStorage.save(updatedRule);
      return updatedRule;
    }
    return undefined;
  }
  
  /**
   * 获取规则
   */
  getRule(id: string): Rule | undefined {
    return this.ruleStorage.findById(id);
  }
  
  /**
   * 获取所有规则
   */
  getAllRules(): Rule[] {
    return this.ruleStorage.findAll();
  }
  
  /**
   * 启用规则
   */
  enableRule(id: string): void {
    this.ruleStorage.enableRule(id);
  }
  
  /**
   * 禁用规则
   */
  disableRule(id: string): void {
    this.ruleStorage.disableRule(id);
  }
  
  /**
   * 删除规则
   */
  deleteRule(id: string): void {
    this.ruleStorage.delete(id);
  }
  
  /**
   * 获取存储实例
   */
  getRuleStorage(): RuleStorage {
    return this.ruleStorage;
  }
}
