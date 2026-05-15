package com.agriculture.entity;

import com.agriculture.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class PreOrder {
    private String id;
    private String orderNo;
    private String userId;
    private String userName;
    private String batchId;
    private String batchNo;
    private String fruitType;
    private Double quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String address;
    private String phone;
    private Boolean isLocked;
    private LocalDateTime lockedAt;
    private LocalDateTime expectedHarvestDate;
    private LocalDateTime actualHarvestDate;
    private LocalDateTime shipDate;
    private String trackingNo;
    private String logisticsCompany;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OperationRecord> operationRecords = new ArrayList<>();
}
