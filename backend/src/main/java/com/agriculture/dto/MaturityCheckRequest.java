package com.agriculture.dto;

import com.agriculture.enums.MaturityLevel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MaturityCheckRequest {
    @NotBlank(message = "批次ID不能为空")
    private String batchId;
    @NotNull(message = "成熟度等级不能为空")
    private MaturityLevel maturityLevel;
    @NotNull(message = "成熟度百分比不能为空")
    private Integer maturityPercentage;
    private String checker;
    private String checkResult;
    private String remark;
}
