package com.agriculture.service;

import com.agriculture.entity.PreOrder;
import com.agriculture.enums.OrderStatus;
import com.agriculture.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsService {

    public Map<String, Object> getSalesStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long totalOrders = DataStorage.PRE_ORDER_MAP.size();
        long shippedOrders = DataStorage.PRE_ORDER_MAP.values().stream()
                .filter(o -> o.getStatus() == OrderStatus.SHIPPED)
                .count();
        long refundedOrders = DataStorage.PRE_ORDER_MAP.values().stream()
                .filter(o -> o.getStatus() == OrderStatus.REFUNDED)
                .count();

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal shippedAmount = BigDecimal.ZERO;
        Double totalQuantity = 0.0;
        Double shippedQuantity = 0.0;

        for (PreOrder order : DataStorage.PRE_ORDER_MAP.values()) {
            totalAmount = totalAmount.add(order.getTotalAmount());
            totalQuantity += order.getQuantity();
            if (order.getStatus() == OrderStatus.SHIPPED) {
                shippedAmount = shippedAmount.add(order.getTotalAmount());
                shippedQuantity += order.getQuantity();
            }
        }

        stats.put("totalOrders", totalOrders);
        stats.put("shippedOrders", shippedOrders);
        stats.put("refundedOrders", refundedOrders);
        stats.put("pendingOrders", totalOrders - shippedOrders - refundedOrders);
        stats.put("totalAmount", totalAmount);
        stats.put("shippedAmount", shippedAmount);
        stats.put("totalQuantity", totalQuantity);
        stats.put("shippedQuantity", shippedQuantity);

        return stats;
    }

    public Map<String, Object> getBatchStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalBatches", DataStorage.ORCHARD_BATCH_MAP.size());
        stats.put("totalPlans", DataStorage.HARVEST_PLAN_MAP.size());
        stats.put("totalShipments", DataStorage.SHIPMENT_MAP.size());
        stats.put("totalAbnormals", DataStorage.ABNORMAL_RECORD_MAP.size());
        stats.put("totalCompensations", DataStorage.COMPENSATION_RECORD_MAP.size());

        return stats;
    }

    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("sales", getSalesStatistics());
        dashboard.put("batch", getBatchStatistics());
        return dashboard;
    }
}
