package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/sales")
    public Result<Map<String, Object>> getSalesStatistics() {
        return Result.success(statisticsService.getSalesStatistics());
    }

    @GetMapping("/batch")
    public Result<Map<String, Object>> getBatchStatistics() {
        return Result.success(statisticsService.getBatchStatistics());
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(statisticsService.getDashboardData());
    }
}
