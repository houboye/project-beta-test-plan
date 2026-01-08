package com.by.betatestingsdk.core

import android.util.Log

/**
 * 日志工具类
 */
object BTLogger {
    private const val TAG = "BetaTestingSDK"
    
    /** 最低日志级别 */
    var minLevel: Int = Log.DEBUG
    
    fun d(message: String) {
        if (BTConfig.debugMode && minLevel <= Log.DEBUG) {
            Log.d(TAG, message)
        }
    }
    
    fun i(message: String) {
        if (BTConfig.debugMode && minLevel <= Log.INFO) {
            Log.i(TAG, message)
        }
    }
    
    fun w(message: String) {
        if (BTConfig.debugMode && minLevel <= Log.WARN) {
            Log.w(TAG, message)
        }
    }
    
    fun e(message: String, throwable: Throwable? = null) {
        if (BTConfig.debugMode && minLevel <= Log.ERROR) {
            if (throwable != null) {
                Log.e(TAG, message, throwable)
            } else {
                Log.e(TAG, message)
            }
        }
    }
}
