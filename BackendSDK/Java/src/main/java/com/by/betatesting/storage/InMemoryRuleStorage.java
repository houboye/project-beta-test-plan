package com.by.betatesting.storage;

import com.by.betatesting.model.Platform;
import com.by.betatesting.model.Rule;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 内存规则存储实现
 * 用于演示和测试，生产环境应替换为数据库实现
 */
public class InMemoryRuleStorage implements RuleStorage {
    
    private final Map<String, Rule> rules = new ConcurrentHashMap<>();
    
    @Override
    public void save(Rule rule) {
        if (rule.getId() == null || rule.getId().isEmpty()) {
            rule.setId(UUID.randomUUID().toString());
        }
        rule.setUpdatedAt(System.currentTimeMillis());
        rules.put(rule.getId(), rule);
    }
    
    @Override
    public Optional<Rule> findById(String id) {
        return Optional.ofNullable(rules.get(id));
    }
    
    @Override
    public List<Rule> findAll() {
        return new ArrayList<>(rules.values());
    }
    
    @Override
    public List<Rule> findEnabledByPlatform(Platform platform) {
        return rules.values().stream()
                .filter(Rule::isEnabled)
                .filter(rule -> {
                    if (!rule.isSinglePlatform()) {
                        return true;
                    }
                    Platform targetPlatform = rule.getTargetPlatform();
                    return targetPlatform == null || 
                           targetPlatform == Platform.ALL || 
                           targetPlatform == platform;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public Optional<Rule> findActiveRule(Platform platform) {
        return rules.values().stream()
                .filter(Rule::isEnabled)
                .filter(rule -> {
                    if (!rule.isSinglePlatform()) {
                        return true;
                    }
                    Platform targetPlatform = rule.getTargetPlatform();
                    return targetPlatform == null || 
                           targetPlatform == Platform.ALL || 
                           targetPlatform == platform;
                })
                .findFirst();
    }
    
    @Override
    public void delete(String id) {
        rules.remove(id);
    }
    
    @Override
    public void enableRule(String id) {
        Rule rule = rules.get(id);
        if (rule != null) {
            // 禁用同平台的其他规则
            Platform platform = rule.getTargetPlatform();
            rules.values().forEach(r -> {
                if (!r.getId().equals(id) && r.isEnabled()) {
                    if (!r.isSinglePlatform() || 
                        r.getTargetPlatform() == null || 
                        r.getTargetPlatform() == Platform.ALL ||
                        r.getTargetPlatform() == platform) {
                        r.setEnabled(false);
                    }
                }
            });
            rule.setEnabled(true);
            rule.setUpdatedAt(System.currentTimeMillis());
        }
    }
    
    @Override
    public void disableRule(String id) {
        Rule rule = rules.get(id);
        if (rule != null) {
            rule.setEnabled(false);
            rule.setUpdatedAt(System.currentTimeMillis());
        }
    }
}
