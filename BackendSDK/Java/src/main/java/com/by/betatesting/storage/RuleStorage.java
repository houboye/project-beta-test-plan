package com.by.betatesting.storage;

import com.by.betatesting.model.Platform;
import com.by.betatesting.model.Rule;

import java.util.List;
import java.util.Optional;

/**
 * 规则存储接口
 * 定义规则的存储和检索操作
 */
public interface RuleStorage {
    
    /**
     * 保存规则
     */
    void save(Rule rule);
    
    /**
     * 根据ID获取规则
     */
    Optional<Rule> findById(String id);
    
    /**
     * 获取所有规则
     */
    List<Rule> findAll();
    
    /**
     * 获取指定平台的所有启用规则
     */
    List<Rule> findEnabledByPlatform(Platform platform);
    
    /**
     * 获取当前启用的规则（同一平台同一时间只能有一个启用的规则）
     */
    Optional<Rule> findActiveRule(Platform platform);
    
    /**
     * 删除规则
     */
    void delete(String id);
    
    /**
     * 启用规则（同时禁用同平台的其他规则）
     */
    void enableRule(String id);
    
    /**
     * 禁用规则
     */
    void disableRule(String id);
}
