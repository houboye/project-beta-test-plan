package com.by.betatesting.matcher;

import com.by.betatesting.model.Rule;
import com.by.betatesting.model.UserContext;

/**
 * 系统版本匹配器
 * 检查用户的操作系统版本是否符合规则配置
 */
public class OsVersionMatcher implements Matcher {
    
    @Override
    public boolean matches(Rule rule, UserContext context) {
        String targetOsVersion = rule.getTargetOsVersion();
        
        // 如果未配置目标系统版本，跳过匹配
        if (targetOsVersion == null || targetOsVersion.isEmpty()) {
            return true;
        }
        
        String userOsVersion = context.getOsVersion();
        if (userOsVersion == null || userOsVersion.isEmpty()) {
            return false;
        }
        
        // 支持多种匹配方式：
        // 1. 精确匹配：15.0
        // 2. 前缀匹配：15.*
        // 3. 范围匹配：>=14.0
        // 4. 多版本匹配：14.0,15.0,16.0
        
        if (targetOsVersion.contains(",")) {
            // 多版本匹配
            String[] versions = targetOsVersion.split(",");
            for (String version : versions) {
                if (matchesSingleVersion(userOsVersion, version.trim())) {
                    return true;
                }
            }
            return false;
        }
        
        return matchesSingleVersion(userOsVersion, targetOsVersion);
    }
    
    private boolean matchesSingleVersion(String userVersion, String targetVersion) {
        if (targetVersion.endsWith("*")) {
            // 前缀匹配
            String prefix = targetVersion.substring(0, targetVersion.length() - 1);
            return userVersion.startsWith(prefix);
        } else if (targetVersion.startsWith(">=")) {
            // 大于等于匹配
            String minVersion = targetVersion.substring(2);
            return compareVersions(userVersion, minVersion) >= 0;
        } else if (targetVersion.startsWith(">")) {
            // 大于匹配
            String minVersion = targetVersion.substring(1);
            return compareVersions(userVersion, minVersion) > 0;
        } else if (targetVersion.startsWith("<=")) {
            // 小于等于匹配
            String maxVersion = targetVersion.substring(2);
            return compareVersions(userVersion, maxVersion) <= 0;
        } else if (targetVersion.startsWith("<")) {
            // 小于匹配
            String maxVersion = targetVersion.substring(1);
            return compareVersions(userVersion, maxVersion) < 0;
        } else {
            // 精确匹配
            return compareVersions(userVersion, targetVersion) == 0;
        }
    }
    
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
        return "OsVersionMatcher";
    }
}
