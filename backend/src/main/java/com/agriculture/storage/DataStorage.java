package com.agriculture.storage;

import com.agriculture.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStorage {
    public static final Map<String, OrchardBatch> ORCHARD_BATCH_MAP = new ConcurrentHashMap<>();
    public static final Map<String, PreOrder> PRE_ORDER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, HarvestPlan> HARVEST_PLAN_MAP = new ConcurrentHashMap<>();
    public static final Map<String, MaturityCheck> MATURITY_CHECK_MAP = new ConcurrentHashMap<>();
    public static final Map<String, AbnormalRecord> ABNORMAL_RECORD_MAP = new ConcurrentHashMap<>();
    public static final Map<String, CompensationRecord> COMPENSATION_RECORD_MAP = new ConcurrentHashMap<>();
    public static final Map<String, Shipment> SHIPMENT_MAP = new ConcurrentHashMap<>();
    public static final Map<String, PackingInventory> PACKING_INVENTORY_MAP = new ConcurrentHashMap<>();
    public static final Map<String, Worker> WORKER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, OperationRecord> OPERATION_RECORD_MAP = new ConcurrentHashMap<>();

    public static final int MAX_PURCHASE_PER_USER = 100;

    public static List<PreOrder> getOrdersByUserId(String userId) {
        List<PreOrder> result = new ArrayList<>();
        for (PreOrder order : PRE_ORDER_MAP.values()) {
            if (userId.equals(order.getUserId())) {
                result.add(order);
            }
        }
        return result;
    }

    public static List<PreOrder> getOrdersByBatchId(String batchId) {
        List<PreOrder> result = new ArrayList<>();
        for (PreOrder order : PRE_ORDER_MAP.values()) {
            if (batchId.equals(order.getBatchId())) {
                result.add(order);
            }
        }
        return result;
    }

    public static List<HarvestPlan> getPlansByBatchId(String batchId) {
        List<HarvestPlan> result = new ArrayList<>();
        for (HarvestPlan plan : HARVEST_PLAN_MAP.values()) {
            if (batchId.equals(plan.getBatchId())) {
                result.add(plan);
            }
        }
        return result;
    }

    public static List<OperationRecord> getRecordsByTargetId(String targetId) {
        List<OperationRecord> result = new ArrayList<>();
        for (OperationRecord record : OPERATION_RECORD_MAP.values()) {
            if (targetId.equals(record.getTargetId())) {
                result.add(record);
            }
        }
        return result;
    }
}
