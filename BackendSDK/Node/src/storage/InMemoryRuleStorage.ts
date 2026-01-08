import { RuleStorage } from './RuleStorage';
import { Platform } from '../models/Platform';
import { Rule } from '../models/Rule';

/**
 * 内存规则存储实现
 */
export class InMemoryRuleStorage implements RuleStorage {
  private rules: Map<string, Rule> = new Map();
  
  save(rule: Rule): void {
    if (!rule.id) {
      rule.id = 'rule_' + Math.random().toString(36).substring(2, 15);
    }
    rule.updatedAt = Date.now();
    this.rules.set(rule.id, rule);
  }
  
  findById(id: string): Rule | undefined {
    return this.rules.get(id);
  }
  
  findAll(): Rule[] {
    return Array.from(this.rules.values());
  }
  
  findEnabledByPlatform(platform: Platform): Rule[] {
    return this.findAll().filter(rule => {
      if (!rule.enabled) return false;
      if (!rule.singlePlatform) return true;
      if (!rule.targetPlatform || rule.targetPlatform === Platform.ALL) return true;
      return rule.targetPlatform === platform;
    });
  }
  
  findActiveRule(platform: Platform): Rule | undefined {
    return this.findEnabledByPlatform(platform)[0];
  }
  
  delete(id: string): void {
    this.rules.delete(id);
  }
  
  enableRule(id: string): void {
    const rule = this.rules.get(id);
    if (rule) {
      const platform = rule.targetPlatform;
      
      // 禁用同平台的其他规则
      this.rules.forEach(r => {
        if (r.id !== id && r.enabled) {
          if (!r.singlePlatform ||
              !r.targetPlatform ||
              r.targetPlatform === Platform.ALL ||
              r.targetPlatform === platform) {
            r.enabled = false;
            r.updatedAt = Date.now();
          }
        }
      });
      
      rule.enabled = true;
      rule.updatedAt = Date.now();
    }
  }
  
  disableRule(id: string): void {
    const rule = this.rules.get(id);
    if (rule) {
      rule.enabled = false;
      rule.updatedAt = Date.now();
    }
  }
}
