package com.by.betatestingsdk.model

/**
 * 平台枚举
 */
enum class Platform(val value: String) {
    IOS("iOS"),
    ANDROID("Android"),
    ALL("all");

    companion object {
        fun fromString(value: String?): Platform {
            return when (value?.lowercase()) {
                "ios" -> IOS
                "android" -> ANDROID
                else -> ALL
            }
        }
    }
}
