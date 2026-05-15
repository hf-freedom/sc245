package com.agriculture.enums;

public enum MaturityLevel {
    IMMATURE(0, "未成熟"),
    NEAR_MATURE(30, "接近成熟"),
    PARTIALLY_MATURE(60, "部分成熟"),
    FULLY_MATURE(100, "完全成熟");

    private int percentage;
    private String description;

    MaturityLevel(int percentage, String description) {
        this.percentage = percentage;
        this.description = description;
    }

    public int getPercentage() {
        return percentage;
    }

    public String getDescription() {
        return description;
    }
}
