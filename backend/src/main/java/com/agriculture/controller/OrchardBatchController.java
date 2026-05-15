package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.dto.CreateBatchRequest;
import com.agriculture.entity.OrchardBatch;
import com.agriculture.enums.BatchStatus;
import com.agriculture.enums.WeatherStatus;
import com.agriculture.service.OrchardBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/batches")
public class OrchardBatchController {

    @Autowired
    private OrchardBatchService orchardBatchService;

    @PostMapping
    public Result<OrchardBatch> createBatch(@Valid @RequestBody CreateBatchRequest request) {
        try {
            OrchardBatch batch = orchardBatchService.createBatch(request);
            return Result.success(batch);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<OrchardBatch> getBatch(@PathVariable String id) {
        OrchardBatch batch = orchardBatchService.getBatch(id);
        if (batch == null) {
            return Result.error("批次不存在");
        }
        return Result.success(batch);
    }

    @GetMapping
    public Result<List<OrchardBatch>> getAllBatches() {
        return Result.success(orchardBatchService.getAllBatches());
    }

    @PutMapping("/{id}/status")
    public Result<OrchardBatch> updateStatus(@PathVariable String id,
                                              @RequestParam BatchStatus status,
                                              @RequestParam(defaultValue = "SYSTEM") String operator) {
        OrchardBatch batch = orchardBatchService.updateBatchStatus(id, status, operator);
        if (batch == null) {
            return Result.error("批次不存在");
        }
        return Result.success(batch);
    }

    @PutMapping("/{id}/weather")
    public Result<OrchardBatch> updateWeather(@PathVariable String id,
                                               @RequestParam WeatherStatus status,
                                               @RequestParam(defaultValue = "SYSTEM") String operator) {
        OrchardBatch batch = orchardBatchService.updateWeatherStatus(id, status, operator);
        if (batch == null) {
            return Result.error("批次不存在");
        }
        return Result.success(batch);
    }
}
