package com.agriculture.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class CreateHarvestPlanRequest {
    @NotBlank(message = "批次ID不能为空")
    private String batchId;
    @NotNull(message = "计划日期不能为空")
    private LocalDate planDate;
    @NotNull(message = "计划数量不能为空")
    private Double planQuantity;
    @NotNull(message = "所需工人数量不能为空")
    private Integer requiredWorkers;
    private String remark;
}
