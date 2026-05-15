package com.agriculture.entity;

import com.agriculture.enums.BatchStatus;
import com.agriculture.enums.MaturityLevel;
import com.agriculture.enums.WeatherStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrchardBatch {
    private String id;
    private String batchNo;
    private String fruitType;
    private String orchardName;
    private Double totalYield;
    private Double availableYield;
    private Double lockedYield;
    private MaturityLevel maturityLevel;
    private Integer maturityPercentage;
    private LocalDate expectedMatureDate;
    private WeatherStatus weatherStatus;
    private BatchStatus status;
    private Double harvestCapacity;
    private Double availableCapacity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OperationRecord> operationRecords = new ArrayList<>();
}
