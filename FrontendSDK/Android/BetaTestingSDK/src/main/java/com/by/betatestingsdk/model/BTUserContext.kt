package com.by.betatestingsdk.model

import android.content.Context
import android.os.Build
import android.provider.Settings
import org.json.JSONObject

/**
 * 用户上下文信息
 */
data class BTUserContext(
    var userId: String? = null,
    val platform: String = "Android",
    var appVersion: String = "",
    var osVersion: String = Build.VERSION.RELEASE,
    var deviceId: String = "",
    var isActiveUser: Boolean = false
) {
    companion object {
        /**
         * 从Context创建用户上下文，自动获取设备信息
         */
        fun create(
            context: Context,
            userId: String? = null,
            isActiveUser: Boolean = false
        ): BTUserContext {
            val packageInfo = try {
                context.packageManager.getPackageInfo(context.packageName, 0)
            } catch (e: Exception) {
                null
            }
            
            val deviceId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: java.util.UUID.randomUUID().toString()
            
            return BTUserContext(
                userId = userId,
                appVersion = packageInfo?.versionName ?: "1.0.0",
                osVersion = Build.VERSION.RELEASE,
                deviceId = deviceId,
                isActiveUser = isActiveUser
            )
        }
    }
    
    /**
     * 转换为JSON对象
     */
    fun toJson(): JSONObject {
        return JSONObject().apply {
            userId?.let { put("userId", it) }
            put("platform", platform)
            put("appVersion", appVersion)
            put("osVersion", osVersion)
            put("deviceId", deviceId)
            put("isActiveUser", isActiveUser)
        }
    }
}
