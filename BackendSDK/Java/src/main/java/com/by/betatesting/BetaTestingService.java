package com.by.betatesting;

import com.by.betatesting.config.BetaConfig;
import com.by.betatesting.matcher.RuleMatcher;
import com.by.betatesting.model.*;
import com.by.betatesting.storage.InMemoryRuleStorage;
import com.by.betatesting.storage.RuleStorage;

import java.util.List;
import java.util.Optional;

/**
 * Beta测试核心服务
 * 提供规则匹配和管理功能
 */
public class BetaTestingService {
    
    private final RuleStorage ruleStorage;
    private final RuleMatcher ruleMatcher;
    private final BetaConfig config;
    
    public BetaTestingService() {
        this(new InMemoryRuleStorage());
    }
    
    public BetaTestingService(RuleStorage ruleStorage) {
        this.ruleStorage = ruleStorage;
        this.config = BetaConfig.getInstance();
        this.ruleMatcher = new RuleMatcher(config.isDebugMode());
    }
    
    /**
     * 检查用户是否符合Beta测试条件
     */
    public BetaResponse checkEligibility(UserContext context) {
        if (context == null) {
            return BetaResponse.notEligible("Invalid user context");
        }
        
        // 获取当前平台的活跃规则
        Optional<Rule> activeRule = ruleStorage.findActiveRule(context.getPlatform());
        
        if (!activeRule.isPresent()) {
            return BetaResponse.notEligible("No active rule");
        }
        
        Rule rule = activeRule.get();
        
        // 执行规则匹配
        RuleMatcher.MatchResult result = ruleMatcher.match(rule, context);
        
        if (result.isMatched()) {
            return BetaResponse.eligible(rule.getBetaInfo(), rule.getId());
        } else {
            return BetaResponse.notEligible(result.getReason());
        }
    }
    
    /**
     * 创建规则
     */
    public Rule createRule(Rule rule) {
        ruleStorage.save(rule);
        return rule;
    }
    
    /**
     * 更新规则
     */
    public Optional<Rule> updateRule(String id, Rule updatedRule) {
        Optional<Rule> existing = ruleStorage.findById(id);
        if (existing.isPresent()) {
            updatedRule.setId(id);
            updatedRule.setCreatedAt(existing.get().getCreatedAt());
            ruleStorage.save(updatedRule);
            return Optional.of(updatedRule);
        }
        return Optional.empty();
    }
    
    /**
     * 获取规则
     */
    public Optional<Rule> getRule(String id) {
        return ruleStorage.findById(id);
    }
    
    /**
     * 获取所有规则
     */
    public List<Rule> getAllRules() {
        return ruleStorage.findAll();
    }
    
    /**
     * 启用规则
     */
    public void enableRule(String id) {
        ruleStorage.enableRule(id);
    }
    
    /**
     * 禁用规则
     */
    public void disableRule(String id) {
        ruleStorage.disableRule(id);
    }
    
    /**
     * 删除规则
     */
    public void deleteRule(String id) {
        ruleStorage.delete(id);
    }
    
    /**
     * 获取存储实例（用于测试）
     */
    public RuleStorage getRuleStorage() {
        return ruleStorage;
    }
}
