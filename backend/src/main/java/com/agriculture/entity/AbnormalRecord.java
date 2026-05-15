package com.agriculture.entity;

import com.agriculture.enums.AbnormalType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AbnormalRecord {
    private String id;
    private AbnormalType type;
    private String relatedId;
    private String relatedType;
    private String description;
    private String status;
    private String handler;
    private String handleResult;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
