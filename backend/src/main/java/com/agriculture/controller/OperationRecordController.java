package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.entity.OperationRecord;
import com.agriculture.service.OperationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/operations")
public class OperationRecordController {

    @Autowired
    private OperationRecordService operationRecordService;

    @GetMapping("/target/{targetId}")
    public Result<List<OperationRecord>> getRecordsByTargetId(@PathVariable String targetId) {
        return Result.success(operationRecordService.getRecordsByTargetId(targetId));
    }

    @GetMapping
    public Result<List<OperationRecord>> getAllRecords() {
        return Result.success(operationRecordService.getAllRecords());
    }
}
