//
//  BTBetaInfo.swift
//  BetaTestingSDK
//
//  Beta测试信息模型
//

import Foundation

/// Beta测试信息
public struct BTBetaInfo {
    /// 弹窗标题
    public let title: String
    
    /// 弹窗消息内容
    public let message: String
    
    /// 跳转URL
    public let actionUrl: String
    
    /// 按钮文字
    public let buttonText: String
    
    public init(title: String, message: String, actionUrl: String, buttonText: String) {
        self.title = title
        self.message = message
        self.actionUrl = actionUrl
        self.buttonText = buttonText
    }
    
    /// 从字典解析
    public static func from(dictionary: [String: Any]) -> BTBetaInfo? {
        guard let title = dictionary["title"] as? String,
              let message = dictionary["message"] as? String,
              let actionUrl = dictionary["actionUrl"] as? String,
              let buttonText = dictionary["buttonText"] as? String else {
            return nil
        }
        
        return BTBetaInfo(title: title, message: message, actionUrl: actionUrl, buttonText: buttonText)
    }
}
