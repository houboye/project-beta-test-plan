package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 白名单匹配器
 * 检查用户是否在白名单中
 */
public class WhitelistMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        // 如果白名单未启用，跳过此匹配器
        if (!rule.isWhitelistEnabled()) {
            return true;
        }
        
        // 白名单启用时，用户必须在白名单中
        if (context.getUserId() == null || context.getUserId().isEmpty()) {
            return false;
        }
        
        return rule.getWhitelist().contains(context.getUserId());
    }
    
    @Override
    public String getName() {
        return "WhitelistMatcher";
    }
}
