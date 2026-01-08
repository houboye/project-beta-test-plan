//
//  BTConfig.swift
//  BetaTestingSDK
//
//  Beta测试SDK配置管理
//

import Foundation

/// SDK配置类
public class BTConfig {
    /// 单例实例
    public static let shared = BTConfig()
    
    /// 服务端域名
    public var serverHost: String = ""
    
    /// API路径
    public var apiPath: String = "/api/v1/beta/check"
    
    /// 请求超时时间（秒）
    public var requestTimeout: TimeInterval = 30
    
    /// 是否启用调试模式
    public var debugMode: Bool = false
    
    /// 弹窗展示频率控制（小时）- 同一用户多少小时内不重复弹窗
    public var popupIntervalHours: Int = 24
    
    /// 缓存有效期（秒）
    public var cacheTTL: TimeInterval = 300
    
    /// 请求失败重试次数
    public var maxRetryCount: Int = 3
    
    /// 重试间隔基数（秒）- 使用指数退避
    public var retryBaseInterval: TimeInterval = 1.0
    
    private init() {}
    
    /// 配置SDK
    /// - Parameters:
    ///   - serverHost: 服务端域名，如 "https://api.example.com"
    ///   - debugMode: 是否开启调试模式
    public func configure(serverHost: String, debugMode: Bool = false) {
        self.serverHost = serverHost
        self.debugMode = debugMode
        
        if debugMode {
            BTLogger.shared.log("SDK configured with server: \(serverHost)")
        }
    }
    
    /// 完整的API URL
    public var apiURL: URL? {
        guard !serverHost.isEmpty else { return nil }
        return URL(string: serverHost + apiPath)
    }
}
