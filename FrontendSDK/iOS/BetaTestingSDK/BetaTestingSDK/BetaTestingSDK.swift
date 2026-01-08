//
//  BetaTestingSDK.swift
//  BetaTestingSDK
//
//  Beta测试SDK主入口
//

import Foundation
import UIKit

/// Beta测试SDK
public class BetaTestingSDK {
    
    /// 单例实例
    public static let shared = BetaTestingSDK()
    
    /// 弹窗委托
    public weak var delegate: BTPopupDelegate?
    
    /// 自定义弹窗提供者
    public var customPopupProvider: BTCustomPopupProvider?
    
    /// 当前用户上下文
    private var userContext: BTUserContext?
    
    private init() {}
    
    // MARK: - Configuration
    
    /// 配置SDK
    /// - Parameters:
    ///   - serverHost: 服务端域名
    ///   - debugMode: 是否开启调试模式
    public func configure(serverHost: String, debugMode: Bool = false) {
        BTConfig.shared.configure(serverHost: serverHost, debugMode: debugMode)
    }
    
    /// 设置用户信息
    /// - Parameters:
    ///   - userId: 用户ID
    ///   - isActiveUser: 是否是活跃用户
    public func setUser(userId: String?, isActiveUser: Bool = false) {
        userContext = BTUserContext(userId: userId, isActiveUser: isActiveUser)
        BTLogger.shared.debug("User context set: userId=\(userId ?? "nil"), isActiveUser=\(isActiveUser)")
    }
    
    // MARK: - Check Beta Eligibility
    
    /// 检查Beta测试资格
    /// - Parameters:
    ///   - viewController: 用于展示弹窗的视图控制器
    ///   - forceCheck: 是否强制检查（忽略缓存）
    ///   - completion: 完成回调
    public func checkBeta(
        in viewController: UIViewController,
        forceCheck: Bool = false,
        completion: ((Result<BTBetaResponse, Error>) -> Void)? = nil
    ) {
        BTLogger.shared.info("Checking beta eligibility...")
        
        // 检查缓存
        if !forceCheck, let cachedResponse = BTCacheManager.shared.getCachedResponse() {
            handleResponse(cachedResponse, in: viewController, fromCache: true, completion: completion)
            return
        }
        
        // 确保用户上下文存在
        let context = userContext ?? BTUserContext()
        
        // 发送网络请求
        BTNetworkManager.shared.checkEligibility(context: context) { [weak self] result in
            DispatchQueue.main.async {
                switch result {
                case .success(let response):
                    // 缓存响应
                    BTCacheManager.shared.cacheResponse(response)
                    self?.handleResponse(response, in: viewController, fromCache: false, completion: completion)
                    
                case .failure(let error):
                    BTLogger.shared.error("Check eligibility failed: \(error)")
                    
                    // 尝试使用缓存（即使已过期）
                    if let cachedResponse = BTCacheManager.shared.getCachedResponse() {
                        BTLogger.shared.info("Using expired cache due to network error")
                        self?.handleResponse(cachedResponse, in: viewController, fromCache: true, completion: completion)
                    } else {
                        completion?(.failure(error))
                    }
                }
            }
        }
    }
    
    /// 仅检查资格，不展示弹窗
    /// - Parameters:
    ///   - forceCheck: 是否强制检查
    ///   - completion: 完成回调
    public func checkEligibilityOnly(
        forceCheck: Bool = false,
        completion: @escaping (Result<BTBetaResponse, Error>) -> Void
    ) {
        // 检查缓存
        if !forceCheck, let cachedResponse = BTCacheManager.shared.getCachedResponse() {
            completion(.success(cachedResponse))
            return
        }
        
        let context = userContext ?? BTUserContext()
        
        BTNetworkManager.shared.checkEligibility(context: context) { result in
            DispatchQueue.main.async {
                switch result {
                case .success(let response):
                    BTCacheManager.shared.cacheResponse(response)
                    completion(.success(response))
                case .failure(let error):
                    completion(.failure(error))
                }
            }
        }
    }
    
    // MARK: - Private Methods
    
    private func handleResponse(
        _ response: BTBetaResponse,
        in viewController: UIViewController,
        fromCache: Bool,
        completion: ((Result<BTBetaResponse, Error>) -> Void)?
    ) {
        completion?(.success(response))
        
        guard response.eligible, let betaInfo = response.betaInfo else {
            BTLogger.shared.debug("User not eligible for beta")
            return
        }
        
        // 检查弹窗频率
        if !BTCacheManager.shared.canShowPopup() {
            BTLogger.shared.debug("Popup interval not reached")
            return
        }
        
        // 检查规则是否已展示
        if let ruleId = response.ruleId, BTCacheManager.shared.hasShownRule(ruleId) {
            BTLogger.shared.debug("Rule already shown: \(ruleId)")
            return
        }
        
        // 展示弹窗
        showPopup(for: betaInfo, ruleId: response.ruleId, in: viewController)
    }
    
    private func showPopup(for info: BTBetaInfo, ruleId: String?, in viewController: UIViewController) {
        delegate?.popupWillShow(info)
        
        if let customProvider = customPopupProvider {
            // 使用自定义弹窗
            customProvider.showPopup(for: info, in: viewController, onAction: { [weak self] in
                self?.handleAction(for: info)
            }, onDismiss: { [weak self] in
                self?.handleDismiss(for: info, ruleId: ruleId)
            })
        } else {
            // 使用默认弹窗
            let popupView = BTPopupView()
            popupView.configure(with: info)
            
            popupView.onAction = { [weak self, weak popupView] in
                popupView?.dismiss()
                self?.handleAction(for: info)
            }
            
            popupView.onDismiss = { [weak self] in
                self?.handleDismiss(for: info, ruleId: ruleId)
            }
            
            popupView.show(in: viewController)
        }
        
        delegate?.popupDidShow(info)
        BTLogger.shared.info("Popup shown for beta test")
    }
    
    private func handleAction(for info: BTBetaInfo) {
        delegate?.popupDidTapAction(info)
        
        // 打开URL
        if let url = URL(string: info.actionUrl) {
            UIApplication.shared.open(url, options: [:]) { success in
                BTLogger.shared.debug("URL opened: \(success)")
            }
        }
    }
    
    private func handleDismiss(for info: BTBetaInfo, ruleId: String?) {
        // 记录弹窗展示
        if let ruleId = ruleId {
            BTCacheManager.shared.recordPopupShown(ruleId: ruleId)
        }
        
        delegate?.popupDidDismiss(info)
    }
    
    // MARK: - Cache Management
    
    /// 清除所有缓存
    public func clearCache() {
        BTCacheManager.shared.clearAll()
        BTLogger.shared.debug("Cache cleared")
    }
    
    /// 重置弹窗展示状态（允许再次展示）
    public func resetPopupState() {
        BTCacheManager.shared.clearAll()
        BTLogger.shared.debug("Popup state reset")
    }
}
