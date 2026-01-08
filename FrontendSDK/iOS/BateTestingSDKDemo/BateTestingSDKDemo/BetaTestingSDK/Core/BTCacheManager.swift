//
//  BTCacheManager.swift
//  BetaTestingSDK
//
//  缓存管理
//

import Foundation

/// 缓存管理器
public class BTCacheManager {
    /// 单例实例
    public static let shared = BTCacheManager()
    
    private let defaults = UserDefaults.standard
    private let cacheKeyPrefix = "com.betatesting.sdk."
    
    private init() {}
    
    // MARK: - 缓存键
    
    private var lastCheckTimeKey: String { cacheKeyPrefix + "lastCheckTime" }
    private var lastResponseKey: String { cacheKeyPrefix + "lastResponse" }
    private var lastPopupTimeKey: String { cacheKeyPrefix + "lastPopupTime" }
    private var shownRuleIdsKey: String { cacheKeyPrefix + "shownRuleIds" }
    
    // MARK: - 检查结果缓存
    
    /// 缓存检查结果
    public func cacheResponse(_ response: BTBetaResponse) {
        defaults.set(Date().timeIntervalSince1970, forKey: lastCheckTimeKey)
        
        var responseDict: [String: Any] = [
            "eligible": response.eligible
        ]
        
        if let betaInfo = response.betaInfo {
            responseDict["betaInfo"] = [
                "title": betaInfo.title,
                "message": betaInfo.message,
                "actionUrl": betaInfo.actionUrl,
                "buttonText": betaInfo.buttonText
            ]
        }
        
        if let ruleId = response.ruleId {
            responseDict["ruleId"] = ruleId
        }
        
        if let message = response.message {
            responseDict["message"] = message
        }
        
        defaults.set(responseDict, forKey: lastResponseKey)
        defaults.synchronize()
        
        BTLogger.shared.debug("Response cached")
    }
    
    /// 获取缓存的检查结果
    public func getCachedResponse() -> BTBetaResponse? {
        guard let lastCheckTime = defaults.object(forKey: lastCheckTimeKey) as? TimeInterval else {
            return nil
        }
        
        // 检查缓存是否过期
        let elapsed = Date().timeIntervalSince1970 - lastCheckTime
        if elapsed > BTConfig.shared.cacheTTL {
            BTLogger.shared.debug("Cache expired")
            clearResponseCache()
            return nil
        }
        
        guard let responseDict = defaults.dictionary(forKey: lastResponseKey) else {
            return nil
        }
        
        BTLogger.shared.debug("Using cached response")
        return BTBetaResponse.from(dictionary: responseDict)
    }
    
    /// 清除响应缓存
    public func clearResponseCache() {
        defaults.removeObject(forKey: lastCheckTimeKey)
        defaults.removeObject(forKey: lastResponseKey)
        defaults.synchronize()
    }
    
    // MARK: - 弹窗频率控制
    
    /// 记录弹窗展示时间
    public func recordPopupShown(ruleId: String) {
        defaults.set(Date().timeIntervalSince1970, forKey: lastPopupTimeKey)
        
        // 记录已展示的规则ID
        var shownIds = defaults.stringArray(forKey: shownRuleIdsKey) ?? []
        if !shownIds.contains(ruleId) {
            shownIds.append(ruleId)
            defaults.set(shownIds, forKey: shownRuleIdsKey)
        }
        
        defaults.synchronize()
    }
    
    /// 检查是否可以展示弹窗
    public func canShowPopup() -> Bool {
        guard let lastPopupTime = defaults.object(forKey: lastPopupTimeKey) as? TimeInterval else {
            return true
        }
        
        let elapsed = Date().timeIntervalSince1970 - lastPopupTime
        let intervalSeconds = TimeInterval(BTConfig.shared.popupIntervalHours * 3600)
        
        return elapsed >= intervalSeconds
    }
    
    /// 检查规则是否已展示过
    public func hasShownRule(_ ruleId: String) -> Bool {
        let shownIds = defaults.stringArray(forKey: shownRuleIdsKey) ?? []
        return shownIds.contains(ruleId)
    }
    
    /// 清除所有缓存
    public func clearAll() {
        defaults.removeObject(forKey: lastCheckTimeKey)
        defaults.removeObject(forKey: lastResponseKey)
        defaults.removeObject(forKey: lastPopupTimeKey)
        defaults.removeObject(forKey: shownRuleIdsKey)
        defaults.synchronize()
    }
}
