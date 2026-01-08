package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 规则匹配器组合
 * 组合所有匹配器，依次检查用户是否符合规则
 */
public class RuleMatcher {
    private final List<Matcher> matchers;
    private final boolean debugMode;
    
    public RuleMatcher() {
        this(false);
    }
    
    public RuleMatcher(boolean debugMode) {
        this.debugMode = debugMode;
        this.matchers = new ArrayList<>();
        
        // 按优先级添加匹配器
        // 白名单优先级最高，如果启用白名单，其他规则不生效
        matchers.add(new TimeWindowMatcher());
        matchers.add(new WhitelistMatcher());
        matchers.add(new PlatformMatcher());
        matchers.add(new VersionMatcher());
        matchers.add(new OsVersionMatcher());
        matchers.add(new PercentageMatcher());
    }
    
    /**
     * 检查用户是否匹配规则
     */
    public MatchResult match(Rule rule, UserContext context) {
        // 规则未启用
        if (!rule.isEnabled()) {
            return MatchResult.notMatched("Rule is not enabled");
        }
        
        // 如果白名单启用，只检查白名单
        if (rule.isWhitelistEnabled()) {
            WhitelistMatcher whitelistMatcher = new WhitelistMatcher();
            if (whitelistMatcher.matches(rule, context)) {
                return MatchResult.matched();
            } else {
                return MatchResult.notMatched("User not in whitelist");
            }
        }
        
        // 依次检查所有匹配器
        for (Matcher matcher : matchers) {
            if (!matcher.matches(rule, context)) {
                if (debugMode) {
                    System.out.println("[DEBUG] Matcher failed: " + matcher.getName());
                }
                return MatchResult.notMatched("Failed at: " + matcher.getName());
            }
        }
        
        return MatchResult.matched();
    }
    
    /**
     * 匹配结果
     */
    public static class MatchResult {
        private final boolean matched;
        private final String reason;
        
        private MatchResult(boolean matched, String reason) {
            this.matched = matched;
            this.reason = reason;
        }
        
        public static MatchResult matched() {
            return new MatchResult(true, null);
        }
        
        public static MatchResult notMatched(String reason) {
            return new MatchResult(false, reason);
        }
        
        public boolean isMatched() {
            return matched;
        }
        
        public String getReason() {
            return reason;
        }
    }
}
