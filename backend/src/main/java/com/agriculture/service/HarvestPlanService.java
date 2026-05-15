package com.agriculture.service;

import com.agriculture.dto.CreateHarvestPlanRequest;
import com.agriculture.entity.HarvestPlan;
import com.agriculture.entity.OrchardBatch;
import com.agriculture.entity.PreOrder;
import com.agriculture.entity.Worker;
import com.agriculture.enums.BatchStatus;
import com.agriculture.enums.OrderStatus;
import com.agriculture.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class HarvestPlanService {

    @Autowired
    private OrchardBatchService orchardBatchService;

    @Autowired
    private OperationRecordService operationRecordService;

    public HarvestPlan createPlan(CreateHarvestPlanRequest request) {
        OrchardBatch batch = orchardBatchService.getBatch(request.getBatchId());
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }

        if (batch.getStatus() != BatchStatus.AVAILABLE) {
            throw new RuntimeException("批次状态不可用");
        }

        HarvestPlan plan = new HarvestPlan();
        plan.setId(UUID.randomUUID().toString());
        plan.setPlanNo("PLAN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        plan.setBatchId(request.getBatchId());
        plan.setBatchNo(batch.getBatchNo());
        plan.setPlanDate(request.getPlanDate());
        plan.setPlanQuantity(request.getPlanQuantity());
        plan.setRequiredWorkers(request.getRequiredWorkers());
        plan.setAssignedWorkers(0);
        plan.setStatus("DRAFT");
        plan.setRemark(request.getRemark());
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());

        DataStorage.HARVEST_PLAN_MAP.put(plan.getId(), plan);

        operationRecordService.createRecord(
                plan.getId(), "PLAN", "CREATE",
                null, plan.getPlanNo(), "SYSTEM", "创建采摘计划"
        );

        return plan;
    }

    public HarvestPlan getPlan(String id) {
        return DataStorage.HARVEST_PLAN_MAP.get(id);
    }

    public List<HarvestPlan> getAllPlans() {
        return new ArrayList<>(DataStorage.HARVEST_PLAN_MAP.values());
    }

    public HarvestPlan confirmPlan(String planId, String operator) {
        HarvestPlan plan = DataStorage.HARVEST_PLAN_MAP.get(planId);
        if (plan == null) {
            return null;
        }

        OrchardBatch batch = orchardBatchService.getBatch(plan.getBatchId());
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }

        synchronized (batch) {
            if (batch.getAvailableCapacity() < plan.getPlanQuantity()) {
                throw new RuntimeException("采摘产能不足");
            }

            List<Worker> availableWorkers = DataStorage.WORKER_MAP.values().stream()
                    .filter(w -> "AVAILABLE".equals(w.getStatus()))
                    .limit(plan.getRequiredWorkers())
                    .collect(java.util.stream.Collectors.toList());

            if (availableWorkers.size() < plan.getRequiredWorkers()) {
                throw new RuntimeException("可用工人不足，需要" + plan.getRequiredWorkers() + "人，当前可用" + availableWorkers.size() + "人");
            }

            batch.setAvailableCapacity(batch.getAvailableCapacity() - plan.getPlanQuantity());
            batch.setUpdatedAt(LocalDateTime.now());

            for (Worker worker : availableWorkers) {
                worker.setStatus("ASSIGNED");
                worker.setAssignedPlanId(planId);
                worker.setUpdatedAt(LocalDateTime.now());
            }
            plan.setAssignedWorkers(availableWorkers.size());
            plan.setStatus("CONFIRMED");
            plan.setUpdatedAt(LocalDateTime.now());

            List<PreOrder> orders = DataStorage.getOrdersByBatchId(plan.getBatchId());
            for (PreOrder order : orders) {
                if (order.getStatus() == OrderStatus.PENDING_MATURE) {
                    order.setStatus(OrderStatus.PENDING_HARVEST);
                }
            }

            operationRecordService.createRecord(
                    planId, "PLAN", "CONFIRM",
                    "DRAFT", "CONFIRMED", operator, "确认采摘计划"
            );

            return plan;
        }
    }

    public HarvestPlan startHarvest(String planId, String operator) {
        HarvestPlan plan = DataStorage.HARVEST_PLAN_MAP.get(planId);
        if (plan == null) {
            return null;
        }

        if (!"CONFIRMED".equals(plan.getStatus())) {
            throw new RuntimeException("只有已确认的计划才能开始采摘");
        }

        plan.setStatus("IN_PROGRESS");
        plan.setUpdatedAt(LocalDateTime.now());

        List<PreOrder> orders = DataStorage.getOrdersByBatchId(plan.getBatchId());
        for (PreOrder order : orders) {
            if (order.getStatus() == OrderStatus.PENDING_HARVEST) {
                order.setStatus(OrderStatus.HARVESTING);
            }
        }

        operationRecordService.createRecord(
                planId, "PLAN", "START",
                "CONFIRMED", "IN_PROGRESS", operator, "开始采摘"
        );

        return plan;
    }

    public HarvestPlan completeHarvest(String planId, String operator) {
        HarvestPlan plan = DataStorage.HARVEST_PLAN_MAP.get(planId);
        if (plan == null) {
            return null;
        }

        if (!"IN_PROGRESS".equals(plan.getStatus())) {
            throw new RuntimeException("只有进行中的计划才能完成");
        }

        plan.setStatus("COMPLETED");
        plan.setUpdatedAt(LocalDateTime.now());

        OrchardBatch batch = orchardBatchService.getBatch(plan.getBatchId());
        if (batch != null) {
            batch.setAvailableCapacity(batch.getAvailableCapacity() + plan.getPlanQuantity());
            batch.setUpdatedAt(LocalDateTime.now());
        }

        List<Worker> workers = DataStorage.WORKER_MAP.values().stream()
                .filter(w -> planId.equals(w.getAssignedPlanId()))
                .collect(java.util.stream.Collectors.toList());
        for (Worker worker : workers) {
            worker.setStatus("AVAILABLE");
            worker.setAssignedPlanId(null);
            worker.setUpdatedAt(LocalDateTime.now());
        }

        List<PreOrder> orders = DataStorage.getOrdersByBatchId(plan.getBatchId());
        for (PreOrder order : orders) {
            if (order.getStatus() == OrderStatus.HARVESTING) {
                order.setStatus(OrderStatus.PENDING_SHIP);
            }
        }

        operationRecordService.createRecord(
                planId, "PLAN", "COMPLETE",
                "IN_PROGRESS", "COMPLETED", operator, "完成采摘"
        );

        return plan;
    }

    public HarvestPlan cancelPlan(String planId, String operator) {
        HarvestPlan plan = DataStorage.HARVEST_PLAN_MAP.get(planId);
        if (plan == null) {
            return null;
        }

        if ("COMPLETED".equals(plan.getStatus())) {
            throw new RuntimeException("已完成的计划不能取消");
        }

        String oldStatus = plan.getStatus();
        plan.setStatus("CANCELLED");
        plan.setUpdatedAt(LocalDateTime.now());

        OrchardBatch batch = orchardBatchService.getBatch(plan.getBatchId());
        if (batch != null) {
            batch.setAvailableCapacity(batch.getAvailableCapacity() + plan.getPlanQuantity());
            batch.setUpdatedAt(LocalDateTime.now());
        }

        List<Worker> workers = DataStorage.WORKER_MAP.values().stream()
                .filter(w -> planId.equals(w.getAssignedPlanId()))
                .collect(java.util.stream.Collectors.toList());
        for (Worker worker : workers) {
            worker.setStatus("AVAILABLE");
            worker.setAssignedPlanId(null);
            worker.setUpdatedAt(LocalDateTime.now());
        }

        operationRecordService.createRecord(
                planId, "PLAN", "CANCEL",
                oldStatus, "CANCELLED", operator, "取消采摘计划"
        );

        return plan;
    }
}
