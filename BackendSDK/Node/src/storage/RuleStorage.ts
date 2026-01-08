import { Platform } from '../models/Platform';
import { Rule } from '../models/Rule';

/**
 * 规则存储接口
 */
export interface RuleStorage {
  save(rule: Rule): void;
  findById(id: string): Rule | undefined;
  findAll(): Rule[];
  findEnabledByPlatform(platform: Platform): Rule[];
  findActiveRule(platform: Platform): Rule | undefined;
  delete(id: string): void;
  enableRule(id: string): void;
  disableRule(id: string): void;
}
