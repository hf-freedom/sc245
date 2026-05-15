package com.agriculture.enums;

public enum OrderStatus {
    PENDING_MATURE("待成熟"),
    PENDING_HARVEST("待采摘"),
    HARVESTING("采摘中"),
    PENDING_SHIP("待发货"),
    SHIPPED("已发货"),
    REFUNDED("已退款");

    private String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canTransitionTo(OrderStatus next) {
        switch (this) {
            case PENDING_MATURE:
                return next == PENDING_HARVEST || next == REFUNDED;
            case PENDING_HARVEST:
                return next == HARVESTING || next == REFUNDED;
            case HARVESTING:
                return next == PENDING_SHIP || next == REFUNDED;
            case PENDING_SHIP:
                return next == SHIPPED || next == REFUNDED;
            case SHIPPED:
                return false;
            case REFUNDED:
                return false;
            default:
                return false;
        }
    }
}
