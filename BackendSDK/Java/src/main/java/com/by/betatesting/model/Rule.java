package com.by.betatesting.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Beta测试规则配置
 */
public class Rule {
    private String id;
    private String name;
    private boolean enabled;
    private long createdAt;
    private long updatedAt;
    
    // 白名单配置
    private boolean whitelistEnabled;
    private Set<String> whitelist;
    
    // 平台配置
    private boolean singlePlatform;
    private Platform targetPlatform;
    
    // 版本配置
    private String targetAppVersion;
    private String targetOsVersion;
    
    // 百分比配置
    private boolean activeUserPercentageEnabled;
    private int activeUserPercentage;
    private boolean totalUserPercentageEnabled;
    private int totalUserPercentage;
    
    // 弹窗信息
    private BetaInfo betaInfo;
    
    // 时间窗口
    private long startTime;
    private long endTime;

    public Rule() {
        this.whitelist = new HashSet<>();
        this.enabled = false;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public Rule(String id, String name) {
        this();
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.updatedAt = System.currentTimeMillis();
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isWhitelistEnabled() {
        return whitelistEnabled;
    }

    public void setWhitelistEnabled(boolean whitelistEnabled) {
        this.whitelistEnabled = whitelistEnabled;
    }

    public Set<String> getWhitelist() {
        return whitelist;
    }

    public void setWhitelist(Set<String> whitelist) {
        this.whitelist = whitelist != null ? whitelist : new HashSet<>();
    }

    public void addToWhitelist(String userId) {
        this.whitelist.add(userId);
    }

    public void removeFromWhitelist(String userId) {
        this.whitelist.remove(userId);
    }

    public boolean isSinglePlatform() {
        return singlePlatform;
    }

    public void setSinglePlatform(boolean singlePlatform) {
        this.singlePlatform = singlePlatform;
    }

    public Platform getTargetPlatform() {
        return targetPlatform;
    }

    public void setTargetPlatform(Platform targetPlatform) {
        this.targetPlatform = targetPlatform;
    }

    public String getTargetAppVersion() {
        return targetAppVersion;
    }

    public void setTargetAppVersion(String targetAppVersion) {
        this.targetAppVersion = targetAppVersion;
    }

    public String getTargetOsVersion() {
        return targetOsVersion;
    }

    public void setTargetOsVersion(String targetOsVersion) {
        this.targetOsVersion = targetOsVersion;
    }

    public boolean isActiveUserPercentageEnabled() {
        return activeUserPercentageEnabled;
    }

    public void setActiveUserPercentageEnabled(boolean activeUserPercentageEnabled) {
        this.activeUserPercentageEnabled = activeUserPercentageEnabled;
    }

    public int getActiveUserPercentage() {
        return activeUserPercentage;
    }

    public void setActiveUserPercentage(int activeUserPercentage) {
        this.activeUserPercentage = Math.max(0, Math.min(100, activeUserPercentage));
    }

    public boolean isTotalUserPercentageEnabled() {
        return totalUserPercentageEnabled;
    }

    public void setTotalUserPercentageEnabled(boolean totalUserPercentageEnabled) {
        this.totalUserPercentageEnabled = totalUserPercentageEnabled;
    }

    public int getTotalUserPercentage() {
        return totalUserPercentage;
    }

    public void setTotalUserPercentage(int totalUserPercentage) {
        this.totalUserPercentage = Math.max(0, Math.min(100, totalUserPercentage));
    }

    public BetaInfo getBetaInfo() {
        return betaInfo;
    }

    public void setBetaInfo(BetaInfo betaInfo) {
        this.betaInfo = betaInfo;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    /**
     * 检查规则是否在有效时间窗口内
     */
    public boolean isInTimeWindow() {
        if (startTime == 0 && endTime == 0) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (startTime > 0 && now < startTime) {
            return false;
        }
        if (endTime > 0 && now > endTime) {
            return false;
        }
        return true;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":\"").append(escapeJson(id)).append("\",");
        sb.append("\"name\":\"").append(escapeJson(name)).append("\",");
        sb.append("\"enabled\":").append(enabled).append(",");
        sb.append("\"whitelistEnabled\":").append(whitelistEnabled).append(",");
        sb.append("\"singlePlatform\":").append(singlePlatform).append(",");
        sb.append("\"targetPlatform\":\"").append(targetPlatform != null ? targetPlatform.getValue() : "").append("\",");
        sb.append("\"targetAppVersion\":\"").append(escapeJson(targetAppVersion)).append("\",");
        sb.append("\"targetOsVersion\":\"").append(escapeJson(targetOsVersion)).append("\",");
        sb.append("\"activeUserPercentageEnabled\":").append(activeUserPercentageEnabled).append(",");
        sb.append("\"activeUserPercentage\":").append(activeUserPercentage).append(",");
        sb.append("\"totalUserPercentageEnabled\":").append(totalUserPercentageEnabled).append(",");
        sb.append("\"totalUserPercentage\":").append(totalUserPercentage).append(",");
        sb.append("\"startTime\":").append(startTime).append(",");
        sb.append("\"endTime\":").append(endTime).append(",");
        sb.append("\"createdAt\":").append(createdAt).append(",");
        sb.append("\"updatedAt\":").append(updatedAt).append(",");
        sb.append("\"betaInfo\":").append(betaInfo != null ? betaInfo.toJson() : "null");
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
