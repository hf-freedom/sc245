package com.agriculture.service;

import com.agriculture.entity.PreOrder;
import com.agriculture.entity.Shipment;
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
public class ShipmentService {

    @Autowired
    private OperationRecordService operationRecordService;

    public Shipment createShipment(String orderId, String logisticsCompany, String trackingNo) {
        PreOrder order = DataStorage.PRE_ORDER_MAP.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != OrderStatus.PENDING_SHIP) {
            throw new RuntimeException("订单状态不是待发货，当前状态：" + order.getStatus().getDescription());
        }

        Shipment shipment = new Shipment();
        shipment.setId(UUID.randomUUID().toString());
        shipment.setShipmentNo("SHIP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        shipment.setOrderId(orderId);
        shipment.setOrderNo(order.getOrderNo());
        shipment.setLogisticsCompany(logisticsCompany);
        shipment.setTrackingNo(trackingNo);
        shipment.setQuantity(order.getQuantity());
        shipment.setReceiver(order.getUserName());
        shipment.setReceiverPhone(order.getPhone());
        shipment.setReceiverAddress(order.getAddress());
        shipment.setStatus("CREATED");
        shipment.setCreatedAt(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());

        DataStorage.SHIPMENT_MAP.put(shipment.getId(), shipment);

        operationRecordService.createRecord(
                shipment.getId(), "SHIPMENT", "CREATE",
                null, shipment.getShipmentNo(), "SYSTEM", "创建发货单"
        );

        return shipment;
    }

    public Shipment getShipment(String id) {
        return DataStorage.SHIPMENT_MAP.get(id);
    }

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(DataStorage.SHIPMENT_MAP.values());
    }

    public Shipment ship(String shipmentId, String operator) {
        Shipment shipment = DataStorage.SHIPMENT_MAP.get(shipmentId);
        if (shipment == null) {
            return null;
        }

        shipment.setStatus("SHIPPED");
        shipment.setShipTime(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());

        PreOrder order = DataStorage.PRE_ORDER_MAP.get(shipment.getOrderId());
        if (order != null) {
            order.setStatus(OrderStatus.SHIPPED);
            order.setTrackingNo(shipment.getTrackingNo());
            order.setLogisticsCompany(shipment.getLogisticsCompany());
            order.setShipDate(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
        }

        operationRecordService.createRecord(
                shipmentId, "SHIPMENT", "SHIP",
                "CREATED", "SHIPPED", operator, "发货完成"
        );

        return shipment;
    }

    public List<Shipment> getShipmentsByOrder(String orderId) {
        return DataStorage.SHIPMENT_MAP.values().stream()
                .filter(s -> orderId.equals(s.getOrderId()))
                .collect(java.util.stream.Collectors.toList());
    }
}
