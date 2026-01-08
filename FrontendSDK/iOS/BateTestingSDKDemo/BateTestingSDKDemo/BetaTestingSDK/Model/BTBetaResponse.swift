//
//  BTBetaResponse.swift
//  BetaTestingSDK
//
//  Beta检查响应模型
//

import Foundation

/// Beta检查响应
public struct BTBetaResponse {
    /// 是否符合条件
    public let eligible: Bool
    
    /// Beta信息（当eligible为true时有值）
    public let betaInfo: BTBetaInfo?
    
    /// 规则ID
    public let ruleId: String?
    
    /// 消息
    public let message: String?
    
    public init(eligible: Bool, betaInfo: BTBetaInfo? = nil, ruleId: String? = nil, message: String? = nil) {
        self.eligible = eligible
        self.betaInfo = betaInfo
        self.ruleId = ruleId
        self.message = message
    }
    
    /// 从字典解析
    public static func from(dictionary: [String: Any]) -> BTBetaResponse {
        let eligible = dictionary["eligible"] as? Bool ?? false
        var betaInfo: BTBetaInfo? = nil
        
        if let betaInfoDict = dictionary["betaInfo"] as? [String: Any] {
            betaInfo = BTBetaInfo.from(dictionary: betaInfoDict)
        }
        
        let ruleId = dictionary["ruleId"] as? String
        let message = dictionary["message"] as? String
        
        return BTBetaResponse(eligible: eligible, betaInfo: betaInfo, ruleId: ruleId, message: message)
    }
}
