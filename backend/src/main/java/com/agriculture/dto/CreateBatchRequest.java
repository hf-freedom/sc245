package com.agriculture.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class CreateBatchRequest {
    @NotBlank(message = "批次编号不能为空")
    private String batchNo;
    @NotBlank(message = "水果类型不能为空")
    private String fruitType;
    @NotBlank(message = "果园名称不能为空")
    private String orchardName;
    @NotNull(message = "总产量不能为空")
    private Double totalYield;
    @NotNull(message = "预计成熟日期不能为空")
    private LocalDate expectedMatureDate;
    @NotNull(message = "采摘产能不能为空")
    private Double harvestCapacity;
}
