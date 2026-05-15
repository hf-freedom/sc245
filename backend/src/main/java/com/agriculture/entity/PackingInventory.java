package com.agriculture.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class PackingInventory {
    private String id;
    private String materialName;
    private String materialType;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private Integer lockedQuantity;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OperationRecord> operationRecords = new ArrayList<>();
}
