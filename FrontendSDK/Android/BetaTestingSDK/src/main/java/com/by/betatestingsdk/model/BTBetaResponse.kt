package com.by.betatestingsdk.model

import org.json.JSONObject

/**
 * Beta检查响应
 */
data class BTBetaResponse(
    val eligible: Boolean,
    val betaInfo: BTBetaInfo? = null,
    val ruleId: String? = null,
    val message: String? = null
) {
    companion object {
        fun fromJson(json: JSONObject): BTBetaResponse {
            val eligible = json.optBoolean("eligible", false)
            val betaInfo = if (json.has("betaInfo") && !json.isNull("betaInfo")) {
                BTBetaInfo.fromJson(json.getJSONObject("betaInfo"))
            } else null
            
            return BTBetaResponse(
                eligible = eligible,
                betaInfo = betaInfo,
                ruleId = json.optString("ruleId", null),
                message = json.optString("message", null)
            )
        }
    }
}
