package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 版本匹配器
 * 检查用户的App版本是否符合规则配置
 */
public class VersionMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        String targetVersion = rule.getTargetAppVersion();
        
        // 如果未配置目标版本，跳过匹配
        if (targetVersion == null || targetVersion.isEmpty()) {
            return true;
        }
        
        String userVersion = context.getAppVersion();
        if (userVersion == null || userVersion.isEmpty()) {
            return false;
        }
        
        // 支持版本前缀匹配和精确匹配
        // 例如：目标版本 "1.0" 可以匹配 "1.0.0", "1.0.1" 等
        if (targetVersion.endsWith("*")) {
            String prefix = targetVersion.substring(0, targetVersion.length() - 1);
            return userVersion.startsWith(prefix);
        }
        
        return compareVersions(userVersion, targetVersion) == 0;
    }
    
    /**
     * 比较两个版本号
     * @return 0表示相等，正数表示v1大于v2，负数表示v1小于v2
     */
    private int compareVersions(String v1, String v2) {
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        
        int maxLength = Math.max(parts1.length, parts2.length);
        
        for (int i = 0; i < maxLength; i++) {
            int num1 = i < parts1.length ? parseVersionPart(parts1[i]) : 0;
            int num2 = i < parts2.length ? parseVersionPart(parts2[i]) : 0;
            
            if (num1 != num2) {
                return num1 - num2;
            }
        }
        
        return 0;
    }
    
    private int parseVersionPart(String part) {
        try {
            // 提取数字部分，忽略后缀如 "beta", "rc" 等
            StringBuilder sb = new StringBuilder();
            for (char c : part.toCharArray()) {
                if (Character.isDigit(c)) {
                    sb.append(c);
                } else {
                    break;
                }
            }
            return sb.length() > 0 ? Integer.parseInt(sb.toString()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    @Override
    public String getName() {
        return "VersionMatcher";
    }
}
