package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.dto.CreateHarvestPlanRequest;
import com.agriculture.entity.HarvestPlan;
import com.agriculture.service.HarvestPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/plans")
public class HarvestPlanController {

    @Autowired
    private HarvestPlanService harvestPlanService;

    @PostMapping
    public Result<HarvestPlan> createPlan(@Valid @RequestBody CreateHarvestPlanRequest request) {
        try {
            HarvestPlan plan = harvestPlanService.createPlan(request);
            return Result.success(plan);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<HarvestPlan> getPlan(@PathVariable String id) {
        HarvestPlan plan = harvestPlanService.getPlan(id);
        if (plan == null) {
            return Result.error("计划不存在");
        }
        return Result.success(plan);
    }

    @GetMapping
    public Result<List<HarvestPlan>> getAllPlans() {
        return Result.success(harvestPlanService.getAllPlans());
    }

    @PutMapping("/{id}/confirm")
    public Result<HarvestPlan> confirmPlan(@PathVariable String id,
                                            @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            HarvestPlan plan = harvestPlanService.confirmPlan(id, operator);
            if (plan == null) {
                return Result.error("计划不存在");
            }
            return Result.success(plan);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/start")
    public Result<HarvestPlan> startHarvest(@PathVariable String id,
                                             @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            HarvestPlan plan = harvestPlanService.startHarvest(id, operator);
            if (plan == null) {
                return Result.error("计划不存在");
            }
            return Result.success(plan);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result<HarvestPlan> completeHarvest(@PathVariable String id,
                                                @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            HarvestPlan plan = harvestPlanService.completeHarvest(id, operator);
            if (plan == null) {
                return Result.error("计划不存在");
            }
            return Result.success(plan);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<HarvestPlan> cancelPlan(@PathVariable String id,
                                           @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            HarvestPlan plan = harvestPlanService.cancelPlan(id, operator);
            if (plan == null) {
                return Result.error("计划不存在");
            }
            return Result.success(plan);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
