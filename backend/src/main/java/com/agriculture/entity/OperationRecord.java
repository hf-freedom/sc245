package com.agriculture.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationRecord {
    private String id;
    private String targetId;
    private String targetType;
    private String operationType;
    private String oldValue;
    private String newValue;
    private String operator;
    private String remark;
    private LocalDateTime createdAt;
}
