package com.by.betatesting.config;

/**
 * Beta测试SDK配置类
 */
public class BetaConfig {
    private int serverPort = 8080;
    private boolean debugMode = false;
    private int maxRulesPerPlatform = 100;
    private long defaultCacheTtl = 300000; // 5分钟
    
    private static BetaConfig instance;
    
    private BetaConfig() {}
    
    public static synchronized BetaConfig getInstance() {
        if (instance == null) {
            instance = new BetaConfig();
        }
        return instance;
    }
    
    public int getServerPort() {
        return serverPort;
    }
    
    public BetaConfig setServerPort(int serverPort) {
        this.serverPort = serverPort;
        return this;
    }
    
    public boolean isDebugMode() {
        return debugMode;
    }
    
    public BetaConfig setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
        return this;
    }
    
    public int getMaxRulesPerPlatform() {
        return maxRulesPerPlatform;
    }
    
    public BetaConfig setMaxRulesPerPlatform(int maxRulesPerPlatform) {
        this.maxRulesPerPlatform = maxRulesPerPlatform;
        return this;
    }
    
    public long getDefaultCacheTtl() {
        return defaultCacheTtl;
    }
    
    public BetaConfig setDefaultCacheTtl(long defaultCacheTtl) {
        this.defaultCacheTtl = defaultCacheTtl;
        return this;
    }
}
