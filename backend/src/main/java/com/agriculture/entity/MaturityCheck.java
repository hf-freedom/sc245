package com.agriculture.entity;

import com.agriculture.enums.MaturityLevel;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaturityCheck {
    private String id;
    private String batchId;
    private String batchNo;
    private MaturityLevel maturityLevel;
    private Integer maturityPercentage;
    private String checker;
    private String checkResult;
    private String remark;
    private LocalDateTime checkTime;
    private LocalDateTime createdAt;
}
