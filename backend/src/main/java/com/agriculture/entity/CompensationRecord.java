package com.agriculture.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CompensationRecord {
    private String id;
    private String orderId;
    private String orderNo;
    private String userId;
    private BigDecimal amount;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
}
