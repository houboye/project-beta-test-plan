//
//  BTLogger.swift
//  BetaTestingSDK
//
//  日志工具类
//

import Foundation

/// 日志级别
public enum BTLogLevel: Int {
    case debug = 0
    case info = 1
    case warning = 2
    case error = 3
}

/// 日志管理器
public class BTLogger {
    /// 单例实例
    public static let shared = BTLogger()
    
    /// 最低日志级别
    public var minLevel: BTLogLevel = .debug
    
    /// 日志前缀
    private let prefix = "[BetaTestingSDK]"
    
    private init() {}
    
    /// 记录调试日志
    public func debug(_ message: String) {
        log(message, level: .debug)
    }
    
    /// 记录信息日志
    public func info(_ message: String) {
        log(message, level: .info)
    }
    
    /// 记录警告日志
    public func warning(_ message: String) {
        log(message, level: .warning)
    }
    
    /// 记录错误日志
    public func error(_ message: String) {
        log(message, level: .error)
    }
    
    /// 记录日志
    public func log(_ message: String, level: BTLogLevel = .debug) {
        guard BTConfig.shared.debugMode else { return }
        guard level.rawValue >= minLevel.rawValue else { return }
        
        let levelStr: String
        switch level {
        case .debug: levelStr = "DEBUG"
        case .info: levelStr = "INFO"
        case .warning: levelStr = "WARNING"
        case .error: levelStr = "ERROR"
        }
        
        let timestamp = DateFormatter.localizedString(from: Date(), dateStyle: .none, timeStyle: .medium)
        print("\(prefix) [\(timestamp)] [\(levelStr)] \(message)")
    }
}
