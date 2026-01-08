package com.by.betatesting.model;

/**
 * 平台枚举
 */
public enum Platform {
    IOS("iOS"),
    ANDROID("Android"),
    ALL("all");

    private final String value;

    Platform(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Platform fromString(String text) {
        if (text == null) {
            return ALL;
        }
        for (Platform p : Platform.values()) {
            if (p.value.equalsIgnoreCase(text) || p.name().equalsIgnoreCase(text)) {
                return p;
            }
        }
        return ALL;
    }
}
