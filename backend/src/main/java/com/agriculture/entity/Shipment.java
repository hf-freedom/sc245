package com.agriculture.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Shipment {
    private String id;
    private String shipmentNo;
    private String orderId;
    private String orderNo;
    private String logisticsCompany;
    private String trackingNo;
    private Double quantity;
    private Double weight;
    private String sender;
    private String senderPhone;
    private String receiver;
    private String receiverPhone;
    private String receiverAddress;
    private String status;
    private LocalDateTime shipTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OperationRecord> operationRecords = new ArrayList<>();
}
