package com.agriculture.enums;

public enum BatchStatus {
    AVAILABLE("可用"),
    OCCUPIED("已占用"),
    ABNORMAL("异常");

    private String description;

    BatchStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
