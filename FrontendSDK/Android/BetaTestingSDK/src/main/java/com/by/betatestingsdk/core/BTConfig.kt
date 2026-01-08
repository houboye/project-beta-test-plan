package com.by.betatestingsdk.core

/**
 * SDK配置类
 */
object BTConfig {
    /** 服务端域名 */
    var serverHost: String = ""
        private set
    
    /** API路径 */
    var apiPath: String = "/api/v1/beta/check"
    
    /** 请求超时时间（毫秒） */
    var requestTimeout: Long = 30000
    
    /** 是否启用调试模式 */
    var debugMode: Boolean = false
        private set
    
    /** 弹窗展示频率控制（小时） */
    var popupIntervalHours: Int = 24
    
    /** 缓存有效期（毫秒），调试模式下建议设为0禁用缓存 */
    var cacheTTL: Long = 60000  // 默认1分钟
    
    /** 请求失败重试次数 */
    var maxRetryCount: Int = 3
    
    /** 重试间隔基数（毫秒） */
    var retryBaseInterval: Long = 1000
    
    /**
     * 配置SDK
     */
    fun configure(serverHost: String, debugMode: Boolean = false) {
        this.serverHost = serverHost
        this.debugMode = debugMode
        
        // 调试模式下禁用缓存，方便实时测试规则变更
        if (debugMode) {
            cacheTTL = 0
            BTLogger.d("SDK configured with server: $serverHost (debug mode, cache disabled)")
        }
    }
    
    /**
     * 完整的API URL
     */
    val apiUrl: String
        get() = if (serverHost.isNotEmpty()) serverHost + apiPath else ""
}
