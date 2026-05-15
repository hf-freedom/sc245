package com.agriculture.service;

import com.agriculture.entity.OperationRecord;
import com.agriculture.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OperationRecordService {

    public OperationRecord createRecord(String targetId, String targetType,
                                         String operationType, String oldValue,
                                         String newValue, String operator, String remark) {
        OperationRecord record = new OperationRecord();
        record.setId(UUID.randomUUID().toString());
        record.setTargetId(targetId);
        record.setTargetType(targetType);
        record.setOperationType(operationType);
        record.setOldValue(oldValue);
        record.setNewValue(newValue);
        record.setOperator(operator);
        record.setRemark(remark);
        record.setCreatedAt(LocalDateTime.now());

        DataStorage.OPERATION_RECORD_MAP.put(record.getId(), record);
        return record;
    }

    public List<OperationRecord> getRecordsByTargetId(String targetId) {
        return DataStorage.getRecordsByTargetId(targetId);
    }

    public List<OperationRecord> getAllRecords() {
        return new ArrayList<>(DataStorage.OPERATION_RECORD_MAP.values());
    }
}
