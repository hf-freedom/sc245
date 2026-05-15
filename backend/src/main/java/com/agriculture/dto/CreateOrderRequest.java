package com.agriculture.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    private String userName;
    @NotBlank(message = "批次ID不能为空")
    private String batchId;
    @NotNull(message = "购买数量不能为空")
    @Positive(message = "购买数量必须大于0")
    private Double quantity;
    private BigDecimal unitPrice;
    private String address;
    private String phone;
}
