package com.by.betatesting.util;

import com.by.betatesting.model.*;

import java.util.*;

/**
 * 简单的JSON解析器
 * 用于解析请求JSON数据，不依赖第三方库
 */
public class JsonParser {
    
    /**
     * 解析UserContext JSON
     */
    public static UserContext parseUserContext(String json) {
        Map<String, String> map = parseJsonToMap(json);
        
        UserContext context = new UserContext();
        context.setUserId(map.get("userId"));
        context.setPlatform(Platform.fromString(map.get("platform")));
        context.setAppVersion(map.get("appVersion"));
        context.setOsVersion(map.get("osVersion"));
        context.setDeviceId(map.get("deviceId"));
        context.setActiveUser("true".equalsIgnoreCase(map.get("isActiveUser")));
        
        return context;
    }
    
    /**
     * 解析Rule JSON
     */
    public static Rule parseRule(String json) {
        Map<String, String> map = parseJsonToMap(json);
        
        Rule rule = new Rule();
        rule.setId(map.get("id"));
        rule.setName(map.get("name"));
        rule.setEnabled("true".equalsIgnoreCase(map.get("enabled")));
        rule.setWhitelistEnabled("true".equalsIgnoreCase(map.get("whitelistEnabled")));
        rule.setSinglePlatform("true".equalsIgnoreCase(map.get("singlePlatform")));
        rule.setTargetPlatform(Platform.fromString(map.get("targetPlatform")));
        rule.setTargetAppVersion(map.get("targetAppVersion"));
        rule.setTargetOsVersion(map.get("targetOsVersion"));
        rule.setActiveUserPercentageEnabled("true".equalsIgnoreCase(map.get("activeUserPercentageEnabled")));
        rule.setTotalUserPercentageEnabled("true".equalsIgnoreCase(map.get("totalUserPercentageEnabled")));
        
        String activePercentage = map.get("activeUserPercentage");
        if (activePercentage != null && !activePercentage.isEmpty()) {
            try {
                rule.setActiveUserPercentage(Integer.parseInt(activePercentage));
            } catch (NumberFormatException e) {
                rule.setActiveUserPercentage(0);
            }
        }
        
        String totalPercentage = map.get("totalUserPercentage");
        if (totalPercentage != null && !totalPercentage.isEmpty()) {
            try {
                rule.setTotalUserPercentage(Integer.parseInt(totalPercentage));
            } catch (NumberFormatException e) {
                rule.setTotalUserPercentage(0);
            }
        }
        
        String startTime = map.get("startTime");
        if (startTime != null && !startTime.isEmpty()) {
            try {
                rule.setStartTime(Long.parseLong(startTime));
            } catch (NumberFormatException e) {
                rule.setStartTime(0);
            }
        }
        
        String endTime = map.get("endTime");
        if (endTime != null && !endTime.isEmpty()) {
            try {
                rule.setEndTime(Long.parseLong(endTime));
            } catch (NumberFormatException e) {
                rule.setEndTime(0);
            }
        }
        
        // 解析白名单
        String whitelist = map.get("whitelist");
        if (whitelist != null && !whitelist.isEmpty()) {
            String[] users = whitelist.replace("[", "").replace("]", "").replace("\"", "").split(",");
            for (String user : users) {
                String trimmed = user.trim();
                if (!trimmed.isEmpty()) {
                    rule.addToWhitelist(trimmed);
                }
            }
        }
        
        // 解析BetaInfo
        BetaInfo betaInfo = new BetaInfo();
        betaInfo.setTitle(map.get("betaInfo.title"));
        betaInfo.setMessage(map.get("betaInfo.message"));
        betaInfo.setActionUrl(map.get("betaInfo.actionUrl"));
        betaInfo.setButtonText(map.get("betaInfo.buttonText"));
        rule.setBetaInfo(betaInfo);
        
        return rule;
    }
    
    /**
     * 简单的JSON到Map解析
     * 支持嵌套对象（用点号分隔键）
     */
    private static Map<String, String> parseJsonToMap(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.isEmpty()) {
            return map;
        }
        
        json = json.trim();
        if (json.startsWith("{")) {
            json = json.substring(1);
        }
        if (json.endsWith("}")) {
            json = json.substring(0, json.length() - 1);
        }
        
        parseJsonObject(json, "", map);
        return map;
    }
    
    private static void parseJsonObject(String json, String prefix, Map<String, String> map) {
        int depth = 0;
        int start = 0;
        boolean inString = false;
        boolean escaped = false;
        
        StringBuilder currentKey = new StringBuilder();
        StringBuilder currentValue = new StringBuilder();
        boolean parsingValue = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                if (parsingValue) {
                    currentValue.append(c);
                } else {
                    currentKey.append(c);
                }
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                continue;
            }
            
            if (inString) {
                if (parsingValue) {
                    currentValue.append(c);
                } else {
                    currentKey.append(c);
                }
                continue;
            }
            
            if (c == '{') {
                depth++;
                if (depth == 1 && parsingValue) {
                    // 开始嵌套对象
                    int endIndex = findMatchingBrace(json, i);
                    if (endIndex > i) {
                        String nestedJson = json.substring(i + 1, endIndex);
                        String nestedPrefix = prefix.isEmpty() ? currentKey.toString() : prefix + "." + currentKey.toString();
                        parseJsonObject(nestedJson, nestedPrefix, map);
                        i = endIndex;
                        currentKey = new StringBuilder();
                        currentValue = new StringBuilder();
                        parsingValue = false;
                        depth--;
                    }
                }
                continue;
            }
            
            if (c == '}') {
                depth--;
                continue;
            }
            
            if (c == '[') {
                // 数组处理 - 简单地作为字符串存储
                int endIndex = findMatchingBracket(json, i);
                if (endIndex > i) {
                    currentValue.append(json.substring(i, endIndex + 1));
                    i = endIndex;
                }
                continue;
            }
            
            if (c == ':' && depth == 0) {
                parsingValue = true;
                continue;
            }
            
            if (c == ',' && depth == 0) {
                // 保存当前键值对
                String key = prefix.isEmpty() ? currentKey.toString().trim() : prefix + "." + currentKey.toString().trim();
                map.put(key, currentValue.toString().trim());
                currentKey = new StringBuilder();
                currentValue = new StringBuilder();
                parsingValue = false;
                continue;
            }
            
            if (!Character.isWhitespace(c)) {
                if (parsingValue) {
                    currentValue.append(c);
                } else {
                    currentKey.append(c);
                }
            }
        }
        
        // 处理最后一个键值对
        if (currentKey.length() > 0) {
            String key = prefix.isEmpty() ? currentKey.toString().trim() : prefix + "." + currentKey.toString().trim();
            map.put(key, currentValue.toString().trim());
        }
    }
    
    private static int findMatchingBrace(String json, int start) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                continue;
            }
            
            if (!inString) {
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return json.length() - 1;
    }
    
    private static int findMatchingBracket(String json, int start) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                continue;
            }
            
            if (!inString) {
                if (c == '[') {
                    depth++;
                } else if (c == ']') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return json.length() - 1;
    }
}
