package com.by.betatesting.model;

/**
 * 用户上下文信息，包含客户端传递的所有用户和设备信息
 */
public class UserContext {
    private String userId;
    private Platform platform;
    private String appVersion;
    private String osVersion;
    private String deviceId;
    private boolean isActiveUser;

    public UserContext() {}

    public UserContext(String userId, Platform platform, String appVersion, 
                       String osVersion, String deviceId, boolean isActiveUser) {
        this.userId = userId;
        this.platform = platform;
        this.appVersion = appVersion;
        this.osVersion = osVersion;
        this.deviceId = deviceId;
        this.isActiveUser = isActiveUser;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public boolean isActiveUser() {
        return isActiveUser;
    }

    public void setActiveUser(boolean activeUser) {
        isActiveUser = activeUser;
    }

    @Override
    public String toString() {
        return "UserContext{" +
                "userId='" + userId + '\'' +
                ", platform=" + platform +
                ", appVersion='" + appVersion + '\'' +
                ", osVersion='" + osVersion + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", isActiveUser=" + isActiveUser +
                '}';
    }
}
