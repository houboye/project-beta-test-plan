package com.by.betatestingsdk.model

import org.json.JSONObject

/**
 * Beta测试信息
 */
data class BTBetaInfo(
    val title: String,
    val message: String,
    val actionUrl: String,
    val buttonText: String
) {
    companion object {
        fun fromJson(json: JSONObject): BTBetaInfo {
            return BTBetaInfo(
                title = json.optString("title", ""),
                message = json.optString("message", ""),
                actionUrl = json.optString("actionUrl", ""),
                buttonText = json.optString("buttonText", "")
            )
        }
    }
}
