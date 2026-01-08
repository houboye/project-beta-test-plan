package com.by.betatestingsdk.ui

import android.content.Context
import android.view.View
import com.by.betatestingsdk.model.BTBetaInfo

/**
 * 弹窗事件监听器
 */
interface BTPopupListener {
    /** 弹窗将要展示 */
    fun onPopupWillShow(info: BTBetaInfo) {}
    
    /** 弹窗已展示 */
    fun onPopupDidShow(info: BTBetaInfo) {}
    
    /** 用户点击了操作按钮 */
    fun onPopupDidTapAction(info: BTBetaInfo) {}
    
    /** 用户关闭了弹窗 */
    fun onPopupDidDismiss(info: BTBetaInfo) {}
}

/**
 * 自定义弹窗提供者接口
 */
interface BTCustomPopupProvider {
    /**
     * 创建自定义弹窗视图
     */
    fun createPopupView(context: Context, info: BTBetaInfo): View
    
    /**
     * 展示自定义弹窗
     */
    fun showPopup(
        context: Context,
        info: BTBetaInfo,
        onAction: () -> Unit,
        onDismiss: () -> Unit
    )
}
