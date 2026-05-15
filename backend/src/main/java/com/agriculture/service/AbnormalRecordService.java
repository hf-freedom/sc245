package com.agriculture.service;

import com.agriculture.entity.AbnormalRecord;
import com.agriculture.enums.AbnormalType;
import com.agriculture.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AbnormalRecordService {

    public AbnormalRecord createAbnormalRecord(AbnormalType type, String relatedId, String relatedType, String description) {
        AbnormalRecord record = new AbnormalRecord();
        record.setId(UUID.randomUUID().toString());
        record.setType(type);
        record.setRelatedId(relatedId);
        record.setRelatedType(relatedType);
        record.setDescription(description);
        record.setStatus("PENDING");
        record.setCreatedAt(LocalDateTime.now());

        DataStorage.ABNORMAL_RECORD_MAP.put(record.getId(), record);
        return record;
    }

    public AbnormalRecord getRecord(String id) {
        return DataStorage.ABNORMAL_RECORD_MAP.get(id);
    }

    public List<AbnormalRecord> getAllRecords() {
        return new ArrayList<>(DataStorage.ABNORMAL_RECORD_MAP.values());
    }

    public List<AbnormalRecord> getRecordsByType(AbnormalType type) {
        return DataStorage.ABNORMAL_RECORD_MAP.values().stream()
                .filter(r -> r.getType() == type)
                .collect(java.util.stream.Collectors.toList());
    }

    public AbnormalRecord handleRecord(String id, String handler, String handleResult) {
        AbnormalRecord record = DataStorage.ABNORMAL_RECORD_MAP.get(id);
        if (record == null) {
            return null;
        }

        record.setHandler(handler);
        record.setHandleResult(handleResult);
        record.setStatus("HANDLED");
        record.setHandledAt(LocalDateTime.now());

        return record;
    }
}
