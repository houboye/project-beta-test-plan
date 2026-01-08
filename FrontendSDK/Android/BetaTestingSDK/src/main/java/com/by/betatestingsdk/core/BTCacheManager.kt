package com.by.betatestingsdk.core

import android.content.Context
import android.content.SharedPreferences
import com.by.betatestingsdk.model.BTBetaInfo
import com.by.betatestingsdk.model.BTBetaResponse
import org.json.JSONObject

/**
 * 缓存管理器
 */
class BTCacheManager private constructor(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PREFS_NAME = "com.betatesting.sdk.cache"
        private const val KEY_LAST_CHECK_TIME = "last_check_time"
        private const val KEY_LAST_RESPONSE = "last_response"
        private const val KEY_LAST_POPUP_TIME = "last_popup_time"
        private const val KEY_SHOWN_RULE_IDS = "shown_rule_ids"
        
        @Volatile
        private var instance: BTCacheManager? = null
        
        fun getInstance(context: Context): BTCacheManager {
            return instance ?: synchronized(this) {
                instance ?: BTCacheManager(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
    
    /**
     * 缓存检查结果
     */
    fun cacheResponse(response: BTBetaResponse) {
        val responseJson = JSONObject().apply {
            put("eligible", response.eligible)
            response.betaInfo?.let { info ->
                put("betaInfo", JSONObject().apply {
                    put("title", info.title)
                    put("message", info.message)
                    put("actionUrl", info.actionUrl)
                    put("buttonText", info.buttonText)
                })
            }
            response.ruleId?.let { put("ruleId", it) }
            response.message?.let { put("message", it) }
        }
        
        prefs.edit()
            .putLong(KEY_LAST_CHECK_TIME, System.currentTimeMillis())
            .putString(KEY_LAST_RESPONSE, responseJson.toString())
            .apply()
        
        BTLogger.d("Response cached")
    }
    
    /**
     * 获取缓存的检查结果
     */
    fun getCachedResponse(): BTBetaResponse? {
        val lastCheckTime = prefs.getLong(KEY_LAST_CHECK_TIME, 0)
        if (lastCheckTime == 0L) return null
        
        // 检查缓存是否过期
        val elapsed = System.currentTimeMillis() - lastCheckTime
        if (elapsed > BTConfig.cacheTTL) {
            BTLogger.d("Cache expired")
            clearResponseCache()
            return null
        }
        
        val responseStr = prefs.getString(KEY_LAST_RESPONSE, null) ?: return null
        
        return try {
            val json = JSONObject(responseStr)
            BTLogger.d("Using cached response")
            BTBetaResponse.fromJson(json)
        } catch (e: Exception) {
            BTLogger.e("Failed to parse cached response", e)
            null
        }
    }
    
    /**
     * 清除响应缓存
     */
    fun clearResponseCache() {
        prefs.edit()
            .remove(KEY_LAST_CHECK_TIME)
            .remove(KEY_LAST_RESPONSE)
            .apply()
    }
    
    /**
     * 记录弹窗展示时间
     */
    fun recordPopupShown(ruleId: String) {
        val shownIds = getShownRuleIds().toMutableSet()
        shownIds.add(ruleId)
        
        prefs.edit()
            .putLong(KEY_LAST_POPUP_TIME, System.currentTimeMillis())
            .putStringSet(KEY_SHOWN_RULE_IDS, shownIds)
            .apply()
    }
    
    /**
     * 检查是否可以展示弹窗
     */
    fun canShowPopup(): Boolean {
        val lastPopupTime = prefs.getLong(KEY_LAST_POPUP_TIME, 0)
        if (lastPopupTime == 0L) return true
        
        val elapsed = System.currentTimeMillis() - lastPopupTime
        val intervalMillis = BTConfig.popupIntervalHours * 3600 * 1000L
        
        return elapsed >= intervalMillis
    }
    
    /**
     * 检查规则是否已展示过
     */
    fun hasShownRule(ruleId: String): Boolean {
        return getShownRuleIds().contains(ruleId)
    }
    
    private fun getShownRuleIds(): Set<String> {
        return prefs.getStringSet(KEY_SHOWN_RULE_IDS, emptySet()) ?: emptySet()
    }
    
    /**
     * 清除所有缓存
     */
    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
