package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 百分比匹配器
 * 根据用户百分比配置进行匹配
 * 使用用户ID或设备ID的哈希值进行稳定的随机分配
 */
public class PercentageMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        // 检查活跃用户百分比
        if (rule.isActiveUserPercentageEnabled()) {
            if (!context.isActiveUser()) {
                return false;
            }
            if (!isInPercentage(context, rule.getActiveUserPercentage())) {
                return false;
            }
        }
        
        // 检查总用户百分比
        if (rule.isTotalUserPercentageEnabled()) {
            if (!isInPercentage(context, rule.getTotalUserPercentage())) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 检查用户是否在指定百分比范围内
     * 使用用户ID或设备ID的哈希值进行稳定分配
     */
    private boolean isInPercentage(UserContext context, int percentage) {
        if (percentage <= 0) {
            return false;
        }
        if (percentage >= 100) {
            return true;
        }
        
        // 使用用户ID或设备ID计算哈希
        String identifier = context.getUserId();
        if (identifier == null || identifier.isEmpty()) {
            identifier = context.getDeviceId();
        }
        if (identifier == null || identifier.isEmpty()) {
            // 没有标识符时，默认不匹配
            return false;
        }
        
        // 计算稳定的哈希值（确保同一用户始终得到相同结果）
        int hash = stableHash(identifier);
        int bucket = Math.abs(hash % 100);
        
        return bucket < percentage;
    }
    
    /**
     * 计算稳定的哈希值
     * 使用简单的字符串哈希算法，确保跨会话一致性
     */
    private int stableHash(String str) {
        int hash = 0;
        for (int i = 0; i < str.length(); i++) {
            hash = 31 * hash + str.charAt(i);
        }
        return hash;
    }
    
    @Override
    public String getName() {
        return "PercentageMatcher";
    }
}
