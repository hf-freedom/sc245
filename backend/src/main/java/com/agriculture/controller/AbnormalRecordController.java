package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.entity.AbnormalRecord;
import com.agriculture.enums.AbnormalType;
import com.agriculture.service.AbnormalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/abnormals")
public class AbnormalRecordController {

    @Autowired
    private AbnormalRecordService abnormalRecordService;

    @GetMapping("/{id}")
    public Result<AbnormalRecord> getRecord(@PathVariable String id) {
        AbnormalRecord record = abnormalRecordService.getRecord(id);
        if (record == null) {
            return Result.error("异常记录不存在");
        }
        return Result.success(record);
    }

    @GetMapping
    public Result<List<AbnormalRecord>> getAllRecords() {
        return Result.success(abnormalRecordService.getAllRecords());
    }

    @GetMapping("/type/{type}")
    public Result<List<AbnormalRecord>> getRecordsByType(@PathVariable AbnormalType type) {
        return Result.success(abnormalRecordService.getRecordsByType(type));
    }

    @PutMapping("/{id}/handle")
    public Result<AbnormalRecord> handleRecord(@PathVariable String id,
                                                @RequestParam String handler,
                                                @RequestParam String handleResult) {
        AbnormalRecord record = abnormalRecordService.handleRecord(id, handler, handleResult);
        if (record == null) {
            return Result.error("异常记录不存在");
        }
        return Result.success(record);
    }
}
