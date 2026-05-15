package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.dto.MaturityCheckRequest;
import com.agriculture.entity.MaturityCheck;
import com.agriculture.service.MaturityCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/maturity")
public class MaturityCheckController {

    @Autowired
    private MaturityCheckService maturityCheckService;

    @PostMapping
    public Result<MaturityCheck> createCheck(@Valid @RequestBody MaturityCheckRequest request) {
        try {
            MaturityCheck check = maturityCheckService.createCheck(request);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<MaturityCheck> getCheck(@PathVariable String id) {
        MaturityCheck check = maturityCheckService.getCheck(id);
        if (check == null) {
            return Result.error("检查记录不存在");
        }
        return Result.success(check);
    }

    @GetMapping
    public Result<List<MaturityCheck>> getAllChecks() {
        return Result.success(maturityCheckService.getAllChecks());
    }

    @GetMapping("/batch/{batchId}")
    public Result<List<MaturityCheck>> getChecksByBatch(@PathVariable String batchId) {
        return Result.success(maturityCheckService.getChecksByBatch(batchId));
    }
}
