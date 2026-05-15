package com.agriculture.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Worker {
    private String id;
    private String name;
    private String phone;
    private String skill;
    private String status;
    private String assignedPlanId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
