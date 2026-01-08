package com.by.betatestingsdk

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.by.betatestingsdk.core.BTCacheManager
import com.by.betatestingsdk.core.BTConfig
import com.by.betatestingsdk.core.BTLogger
import com.by.betatestingsdk.core.BTNetworkManager
import com.by.betatestingsdk.model.BTBetaInfo
import com.by.betatestingsdk.model.BTBetaResponse
import com.by.betatestingsdk.model.BTUserContext
import com.by.betatestingsdk.ui.BTCustomPopupProvider
import com.by.betatestingsdk.ui.BTPopupDialog
import com.by.betatestingsdk.ui.BTPopupListener

/**
 * Beta测试SDK主入口
 */
object BetaTestingSDK {
    
    /** 弹窗监听器 */
    var popupListener: BTPopupListener? = null
    
    /** 自定义弹窗提供者 */
    var customPopupProvider: BTCustomPopupProvider? = null
    
    /** 当前用户上下文 */
    private var userContext: BTUserContext? = null
    
    private val mainHandler = Handler(Looper.getMainLooper())
    
    /**
     * 配置SDK
     */
    fun configure(serverHost: String, debugMode: Boolean = false) {
        BTConfig.configure(serverHost, debugMode)
    }
    
    /**
     * 设置用户信息
     */
    fun setUser(context: Context, userId: String?, isActiveUser: Boolean = false) {
        userContext = BTUserContext.create(context, userId, isActiveUser)
        BTLogger.d("User context set: userId=$userId, isActiveUser=$isActiveUser")
    }
    
    /**
     * 检查Beta测试资格
     */
    fun checkBeta(
        activity: Activity,
        forceCheck: Boolean = false,
        callback: ((Result<BTBetaResponse>) -> Unit)? = null
    ) {
        BTLogger.i("Checking beta eligibility...")
        
        val cacheManager = BTCacheManager.getInstance(activity)
        
        // 检查缓存
        if (!forceCheck) {
            val cachedResponse = cacheManager.getCachedResponse()
            if (cachedResponse != null) {
                handleResponse(cachedResponse, activity, cacheManager, true, callback)
                return
            }
        }
        
        // 确保用户上下文存在
        val context = userContext ?: BTUserContext.create(activity)
        
        // 发送网络请求
        BTNetworkManager.checkEligibility(context) { result ->
            mainHandler.post {
                result.fold(
                    onSuccess = { response ->
                        // 缓存响应
                        cacheManager.cacheResponse(response)
                        handleResponse(response, activity, cacheManager, false, callback)
                    },
                    onFailure = { error ->
                        BTLogger.e("Check eligibility failed: ${error.message}", error)
                        
                        // 尝试使用缓存（即使已过期）
                        val cachedResponse = cacheManager.getCachedResponse()
                        if (cachedResponse != null) {
                            BTLogger.i("Using expired cache due to network error")
                            handleResponse(cachedResponse, activity, cacheManager, true, callback)
                        } else {
                            callback?.invoke(Result.failure(error))
                        }
                    }
                )
            }
        }
    }
    
    /**
     * 仅检查资格，不展示弹窗
     */
    fun checkEligibilityOnly(
        context: Context,
        forceCheck: Boolean = false,
        callback: (Result<BTBetaResponse>) -> Unit
    ) {
        val cacheManager = BTCacheManager.getInstance(context)
        
        // 检查缓存
        if (!forceCheck) {
            val cachedResponse = cacheManager.getCachedResponse()
            if (cachedResponse != null) {
                callback(Result.success(cachedResponse))
                return
            }
        }
        
        val userCtx = userContext ?: BTUserContext.create(context)
        
        BTNetworkManager.checkEligibility(userCtx) { result ->
            mainHandler.post {
                result.fold(
                    onSuccess = { response ->
                        cacheManager.cacheResponse(response)
                        callback(Result.success(response))
                    },
                    onFailure = { error ->
                        callback(Result.failure(error))
                    }
                )
            }
        }
    }
    
    private fun handleResponse(
        response: BTBetaResponse,
        activity: Activity,
        cacheManager: BTCacheManager,
        fromCache: Boolean,
        callback: ((Result<BTBetaResponse>) -> Unit)?
    ) {
        callback?.invoke(Result.success(response))
        
        val betaInfo = response.betaInfo
        if (!response.eligible || betaInfo == null) {
            BTLogger.d("User not eligible for beta")
            return
        }
        
        // 检查弹窗频率
        if (!cacheManager.canShowPopup()) {
            BTLogger.d("Popup interval not reached")
            return
        }
        
        // 检查规则是否已展示
        val ruleId = response.ruleId
        if (ruleId != null && cacheManager.hasShownRule(ruleId)) {
            BTLogger.d("Rule already shown: $ruleId")
            return
        }
        
        // 展示弹窗
        showPopup(activity, betaInfo, ruleId, cacheManager)
    }
    
    private fun showPopup(
        activity: Activity,
        info: BTBetaInfo,
        ruleId: String?,
        cacheManager: BTCacheManager
    ) {
        popupListener?.onPopupWillShow(info)
        
        val customProvider = customPopupProvider
        if (customProvider != null) {
            // 使用自定义弹窗
            customProvider.showPopup(activity, info, {
                handleAction(activity, info)
            }, {
                handleDismiss(info, ruleId, cacheManager)
            })
        } else {
            // 使用默认弹窗
            val dialog = BTPopupDialog(activity, info, {
                handleAction(activity, info)
            }, {
                handleDismiss(info, ruleId, cacheManager)
            })
            dialog.show()
        }
        
        popupListener?.onPopupDidShow(info)
        BTLogger.i("Popup shown for beta test")
    }
    
    private fun handleAction(activity: Activity, info: BTBetaInfo) {
        popupListener?.onPopupDidTapAction(info)
        
        // 打开URL
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.actionUrl))
            activity.startActivity(intent)
            BTLogger.d("URL opened: ${info.actionUrl}")
        } catch (e: Exception) {
            BTLogger.e("Failed to open URL: ${e.message}", e)
        }
    }
    
    private fun handleDismiss(
        info: BTBetaInfo,
        ruleId: String?,
        cacheManager: BTCacheManager
    ) {
        // 记录弹窗展示
        if (ruleId != null) {
            cacheManager.recordPopupShown(ruleId)
        }
        
        popupListener?.onPopupDidDismiss(info)
    }
    
    /**
     * 清除所有缓存
     */
    fun clearCache(context: Context) {
        BTCacheManager.getInstance(context).clearAll()
        BTLogger.d("Cache cleared")
    }
    
    /**
     * 重置弹窗展示状态
     */
    fun resetPopupState(context: Context) {
        BTCacheManager.getInstance(context).clearAll()
        BTLogger.d("Popup state reset")
    }
}
