package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 时间窗口匹配器
 * 检查当前时间是否在规则的有效时间范围内
 */
public class TimeWindowMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        return rule.isInTimeWindow();
    }
    
    @Override
    public String getName() {
        return "TimeWindowMatcher";
    }
}
