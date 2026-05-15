package com.agriculture.service;

import com.agriculture.dto.CreateOrderRequest;
import com.agriculture.entity.AbnormalRecord;
import com.agriculture.entity.OrchardBatch;
import com.agriculture.entity.PreOrder;
import com.agriculture.enums.AbnormalType;
import com.agriculture.enums.BatchStatus;
import com.agriculture.enums.MaturityLevel;
import com.agriculture.enums.OrderStatus;
import com.agriculture.enums.WeatherStatus;
import com.agriculture.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrchardBatchService orchardBatchService;

    @Autowired
    private OperationRecordService operationRecordService;

    @Autowired
    private AbnormalRecordService abnormalRecordService;

    public PreOrder createOrder(CreateOrderRequest request) {
        OrchardBatch batch = orchardBatchService.getBatch(request.getBatchId());
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }

        if (batch.getStatus() != BatchStatus.AVAILABLE) {
            throw new RuntimeException("批次状态不可用");
        }

        if (batch.getMaturityLevel() == MaturityLevel.IMMATURE && 
            batch.getMaturityPercentage() < 20) {
            throw new RuntimeException("果实尚未成熟，暂不能下单");
        }

        if (!batch.getWeatherStatus().isSuitableForHarvest()) {
            throw new RuntimeException("当前天气不适合采摘，暂不能下单");
        }

        List<PreOrder> userOrders = DataStorage.getOrdersByUserId(request.getUserId());
        double totalPurchased = userOrders.stream()
                .filter(o -> o.getStatus() != OrderStatus.REFUNDED)
                .mapToDouble(PreOrder::getQuantity)
                .sum();
        if (totalPurchased + request.getQuantity() > DataStorage.MAX_PURCHASE_PER_USER) {
            throw new RuntimeException("超出单用户购买上限，最多可购买" + DataStorage.MAX_PURCHASE_PER_USER + "公斤");
        }

        if (!orchardBatchService.lockYield(request.getBatchId(), request.getQuantity())) {
            throw new RuntimeException("库存不足，锁定失败");
        }

        try {
            PreOrder order = new PreOrder();
            order.setId(UUID.randomUUID().toString());
            order.setOrderNo("ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
            order.setUserId(request.getUserId());
            order.setUserName(request.getUserName());
            order.setBatchId(request.getBatchId());
            order.setBatchNo(batch.getBatchNo());
            order.setFruitType(batch.getFruitType());
            order.setQuantity(request.getQuantity());
            order.setUnitPrice(request.getUnitPrice() != null ? request.getUnitPrice() : new BigDecimal("10.00"));
            order.setTotalAmount(order.getUnitPrice().multiply(new BigDecimal(request.getQuantity())));
            order.setStatus(OrderStatus.PENDING_MATURE);
            order.setAddress(request.getAddress());
            order.setPhone(request.getPhone());
            order.setIsLocked(true);
            order.setLockedAt(LocalDateTime.now());
            order.setExpectedHarvestDate(batch.getExpectedMatureDate().atStartOfDay());
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            DataStorage.PRE_ORDER_MAP.put(order.getId(), order);

            operationRecordService.createRecord(
                    order.getId(), "ORDER", "CREATE",
                    null, order.getOrderNo(), "USER", "创建预售订单"
            );

            return order;
        } catch (Exception e) {
            orchardBatchService.unlockYield(request.getBatchId(), request.getQuantity());
            throw e;
        }
    }

    public PreOrder getOrder(String id) {
        return DataStorage.PRE_ORDER_MAP.get(id);
    }

    public List<PreOrder> getAllOrders() {
        return new ArrayList<>(DataStorage.PRE_ORDER_MAP.values());
    }

    public PreOrder updateOrderStatus(String orderId, OrderStatus newStatus, String operator) {
        PreOrder order = DataStorage.PRE_ORDER_MAP.get(orderId);
        if (order == null) {
            return null;
        }

        OrderStatus oldStatus = order.getStatus();
        if (!oldStatus.canTransitionTo(newStatus)) {
            throw new RuntimeException("状态流转不合法：" + oldStatus.getDescription() + " -> " + newStatus.getDescription());
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        if (newStatus == OrderStatus.REFUNDED) {
            orchardBatchService.unlockYield(order.getBatchId(), order.getQuantity());
            abnormalRecordService.createAbnormalRecord(
                    AbnormalType.USER_REFUND,
                    orderId,
                    "ORDER",
                    "用户申请退款，已释放库存"
            );
        }

        operationRecordService.createRecord(
                orderId, "ORDER", "STATUS_CHANGE",
                oldStatus.getDescription(), newStatus.getDescription(), operator, "更新订单状态"
        );

        return order;
    }

    public PreOrder cancelOrder(String orderId, String operator) {
        PreOrder order = DataStorage.PRE_ORDER_MAP.get(orderId);
        if (order == null) {
            return null;
        }

        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new RuntimeException("已发货订单不能取消");
        }

        orchardBatchService.unlockYield(order.getBatchId(), order.getQuantity());
        order.setStatus(OrderStatus.REFUNDED);
        order.setUpdatedAt(LocalDateTime.now());

        operationRecordService.createRecord(
                orderId, "ORDER", "CANCEL",
                order.getStatus().getDescription(), "已取消", operator, "取消订单"
        );

        return order;
    }

    public List<PreOrder> getOrdersByStatus(OrderStatus status) {
        return DataStorage.PRE_ORDER_MAP.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(java.util.stream.Collectors.toList());
    }
}
