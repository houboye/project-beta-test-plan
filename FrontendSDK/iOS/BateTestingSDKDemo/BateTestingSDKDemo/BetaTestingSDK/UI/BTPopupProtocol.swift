//
//  BTPopupProtocol.swift
//  BetaTestingSDK
//
//  自定义弹窗协议
//

import UIKit

/// 弹窗事件委托
public protocol BTPopupDelegate: AnyObject {
    /// 弹窗将要展示
    func popupWillShow(_ info: BTBetaInfo)
    
    /// 弹窗已展示
    func popupDidShow(_ info: BTBetaInfo)
    
    /// 用户点击了操作按钮
    func popupDidTapAction(_ info: BTBetaInfo)
    
    /// 用户关闭了弹窗
    func popupDidDismiss(_ info: BTBetaInfo)
}

/// 弹窗委托默认实现
public extension BTPopupDelegate {
    func popupWillShow(_ info: BTBetaInfo) {}
    func popupDidShow(_ info: BTBetaInfo) {}
    func popupDidTapAction(_ info: BTBetaInfo) {}
    func popupDidDismiss(_ info: BTBetaInfo) {}
}

/// 自定义弹窗协议
public protocol BTCustomPopupProvider {
    /// 创建自定义弹窗视图
    /// - Parameter info: Beta信息
    /// - Returns: 自定义的弹窗视图
    func createPopupView(for info: BTBetaInfo) -> UIView
    
    /// 展示自定义弹窗
    /// - Parameters:
    ///   - info: Beta信息
    ///   - viewController: 父视图控制器
    ///   - onAction: 用户点击操作按钮的回调
    ///   - onDismiss: 弹窗消失的回调
    func showPopup(for info: BTBetaInfo, in viewController: UIViewController, onAction: @escaping () -> Void, onDismiss: @escaping () -> Void)
}
