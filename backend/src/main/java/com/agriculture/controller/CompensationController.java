package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.entity.CompensationRecord;
import com.agriculture.service.CompensationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/compensations")
public class CompensationController {

    @Autowired
    private CompensationService compensationService;

    @PostMapping
    public Result<CompensationRecord> createCompensation(@RequestParam String orderId,
                                                          @RequestParam BigDecimal amount,
                                                          @RequestParam String reason) {
        try {
            CompensationRecord record = compensationService.createCompensation(orderId, amount, reason);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<CompensationRecord> getCompensation(@PathVariable String id) {
        CompensationRecord record = compensationService.getCompensation(id);
        if (record == null) {
            return Result.error("补偿记录不存在");
        }
        return Result.success(record);
    }

    @GetMapping
    public Result<List<CompensationRecord>> getAllCompensations() {
        return Result.success(compensationService.getAllCompensations());
    }

    @PutMapping("/{id}/process")
    public Result<CompensationRecord> processCompensation(@PathVariable String id,
                                                           @RequestParam(defaultValue = "SYSTEM") String operator) {
        CompensationRecord record = compensationService.processCompensation(id, operator);
        if (record == null) {
            return Result.error("补偿记录不存在");
        }
        return Result.success(record);
    }
}
