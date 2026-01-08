package com.by.betatesting.model;

/**
 * Beta测试信息，包含弹窗展示所需的内容
 */
public class BetaInfo {
    private String title;
    private String message;
    private String actionUrl;
    private String buttonText;

    public BetaInfo() {}

    public BetaInfo(String title, String message, String actionUrl, String buttonText) {
        this.title = title;
        this.message = message;
        this.actionUrl = actionUrl;
        this.buttonText = buttonText;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }

    public String toJson() {
        return String.format(
            "{\"title\":\"%s\",\"message\":\"%s\",\"actionUrl\":\"%s\",\"buttonText\":\"%s\"}",
            escapeJson(title),
            escapeJson(message),
            escapeJson(actionUrl),
            escapeJson(buttonText)
        );
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
