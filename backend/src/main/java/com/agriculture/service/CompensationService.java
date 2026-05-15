package com.agriculture.service;

import com.agriculture.entity.CompensationRecord;
import com.agriculture.entity.PreOrder;
import com.agriculture.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CompensationService {

    @Autowired
    private OperationRecordService operationRecordService;

    public CompensationRecord createCompensation(String orderId, BigDecimal amount, String reason) {
        PreOrder order = DataStorage.PRE_ORDER_MAP.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        CompensationRecord record = new CompensationRecord();
        record.setId(UUID.randomUUID().toString());
        record.setOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setUserId(order.getUserId());
        record.setAmount(amount);
        record.setReason(reason);
        record.setStatus("PENDING");
        record.setCreatedAt(LocalDateTime.now());

        DataStorage.COMPENSATION_RECORD_MAP.put(record.getId(), record);

        operationRecordService.createRecord(
                record.getId(), "COMPENSATION", "CREATE",
                null, amount.toString(), "SYSTEM", "创建延期补偿"
        );

        return record;
    }

    public CompensationRecord getCompensation(String id) {
        return DataStorage.COMPENSATION_RECORD_MAP.get(id);
    }

    public List<CompensationRecord> getAllCompensations() {
        return new ArrayList<>(DataStorage.COMPENSATION_RECORD_MAP.values());
    }

    public CompensationRecord processCompensation(String id, String operator) {
        CompensationRecord record = DataStorage.COMPENSATION_RECORD_MAP.get(id);
        if (record == null) {
            return null;
        }

        record.setStatus("PROCESSED");
        record.setProcessedAt(LocalDateTime.now());

        operationRecordService.createRecord(
                id, "COMPENSATION", "PROCESS",
                "PENDING", "PROCESSED", operator, "补偿已处理"
        );

        return record;
    }
}
