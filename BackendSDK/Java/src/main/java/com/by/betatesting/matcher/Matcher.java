package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 规则匹配器接口
 */
public interface Matcher {
    /**
     * 检查用户是否匹配规则
     * @param rule 规则配置
     * @param context 用户上下文
     * @return true表示匹配，false表示不匹配
     */
    boolean matches(Rule rule, UserContext context);
    
    /**
     * 获取匹配器名称
     */
    String getName();
}
