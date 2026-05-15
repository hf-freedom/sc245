package com.agriculture.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class HarvestPlan {
    private String id;
    private String planNo;
    private String batchId;
    private String batchNo;
    private LocalDate planDate;
    private Double planQuantity;
    private Integer requiredWorkers;
    private Integer assignedWorkers;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OperationRecord> operationRecords = new ArrayList<>();
}
