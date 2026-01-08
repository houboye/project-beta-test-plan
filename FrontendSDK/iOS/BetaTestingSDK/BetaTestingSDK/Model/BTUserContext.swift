//
//  BTUserContext.swift
//  BetaTestingSDK
//
//  用户上下文模型
//

import Foundation
import UIKit

/// 用户上下文信息
public struct BTUserContext {
    /// 用户ID
    public var userId: String?
    
    /// 平台
    public let platform: String = "iOS"
    
    /// App版本号
    public var appVersion: String
    
    /// 系统版本号
    public var osVersion: String
    
    /// 设备ID
    public var deviceId: String
    
    /// 是否是活跃用户
    public var isActiveUser: Bool
    
    public init(userId: String? = nil, isActiveUser: Bool = false) {
        self.userId = userId
        self.isActiveUser = isActiveUser
        
        // 自动获取App版本
        self.appVersion = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.0.0"
        
        // 自动获取系统版本
        self.osVersion = UIDevice.current.systemVersion
        
        // 使用identifierForVendor作为设备ID
        self.deviceId = UIDevice.current.identifierForVendor?.uuidString ?? UUID().uuidString
    }
    
    /// 转换为字典用于网络请求
    public func toDictionary() -> [String: Any] {
        var dict: [String: Any] = [
            "platform": platform,
            "appVersion": appVersion,
            "osVersion": osVersion,
            "deviceId": deviceId,
            "isActiveUser": isActiveUser
        ]
        
        if let userId = userId {
            dict["userId"] = userId
        }
        
        return dict
    }
}
