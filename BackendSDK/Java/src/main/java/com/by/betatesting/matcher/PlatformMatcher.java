package com.by.betatesting.matcher;

import com.by.betatesting.model.Platform;
import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 平台匹配器
 * 检查用户平台是否符合规则配置
 */
public class PlatformMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        // 如果未启用单一平台限制，所有平台都匹配
        if (!rule.isSinglePlatform()) {
            return true;
        }
        
        // 如果目标平台为空或ALL，所有平台都匹配
        Platform targetPlatform = rule.getTargetPlatform();
        if (targetPlatform == null || targetPlatform == Platform.ALL) {
            return true;
        }
        
        // 用户平台必须与目标平台匹配
        return targetPlatform == context.getPlatform();
    }
    
    @Override
    public String getName() {
        return "PlatformMatcher";
    }
}
