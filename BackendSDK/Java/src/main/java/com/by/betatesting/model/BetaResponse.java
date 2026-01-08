package com.by.betatesting.model;

/**
 * Beta检查响应结果
 */
public class BetaResponse {
    private boolean eligible;
    private BetaInfo betaInfo;
    private String ruleId;
    private String message;

    public BetaResponse() {}

    public BetaResponse(boolean eligible) {
        this.eligible = eligible;
    }

    public BetaResponse(boolean eligible, BetaInfo betaInfo, String ruleId) {
        this.eligible = eligible;
        this.betaInfo = betaInfo;
        this.ruleId = ruleId;
    }

    public static BetaResponse notEligible() {
        return new BetaResponse(false);
    }

    public static BetaResponse notEligible(String message) {
        BetaResponse response = new BetaResponse(false);
        response.setMessage(message);
        return response;
    }

    public static BetaResponse eligible(BetaInfo betaInfo, String ruleId) {
        return new BetaResponse(true, betaInfo, ruleId);
    }

    // Getters and Setters
    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public BetaInfo getBetaInfo() {
        return betaInfo;
    }

    public void setBetaInfo(BetaInfo betaInfo) {
        this.betaInfo = betaInfo;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"eligible\":").append(eligible);
        if (betaInfo != null) {
            sb.append(",\"betaInfo\":").append(betaInfo.toJson());
        }
        if (ruleId != null) {
            sb.append(",\"ruleId\":\"").append(escapeJson(ruleId)).append("\"");
        }
        if (message != null) {
            sb.append(",\"message\":\"").append(escapeJson(message)).append("\"");
        }
        sb.append("}");
        return sb.toString();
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
