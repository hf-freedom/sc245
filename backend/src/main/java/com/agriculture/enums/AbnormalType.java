package com.agriculture.enums;

public enum AbnormalType {
    INSUFFICIENT_YIELD("产量不足"),
    WEATHER_DELAY("天气延期"),
    QUALITY_FAILED("品控不合格"),
    USER_REFUND("用户退款");

    private String description;

    AbnormalType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
