package com.agriculture.service;

import com.agriculture.dto.CreateBatchRequest;
import com.agriculture.entity.OperationRecord;
import com.agriculture.entity.OrchardBatch;
import com.agriculture.enums.BatchStatus;
import com.agriculture.enums.MaturityLevel;
import com.agriculture.enums.WeatherStatus;
import com.agriculture.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrchardBatchService {

    @Autowired
    private OperationRecordService operationRecordService;

    public OrchardBatch createBatch(CreateBatchRequest request) {
        OrchardBatch batch = new OrchardBatch();
        batch.setId(UUID.randomUUID().toString());
        batch.setBatchNo(request.getBatchNo());
        batch.setFruitType(request.getFruitType());
        batch.setOrchardName(request.getOrchardName());
        batch.setTotalYield(request.getTotalYield());
        batch.setAvailableYield(request.getTotalYield());
        batch.setLockedYield(0.0);
        batch.setMaturityLevel(MaturityLevel.IMMATURE);
        batch.setMaturityPercentage(0);
        batch.setExpectedMatureDate(request.getExpectedMatureDate());
        batch.setWeatherStatus(WeatherStatus.SUNNY);
        batch.setStatus(BatchStatus.AVAILABLE);
        batch.setHarvestCapacity(request.getHarvestCapacity());
        batch.setAvailableCapacity(request.getHarvestCapacity());
        batch.setCreatedAt(LocalDateTime.now());
        batch.setUpdatedAt(LocalDateTime.now());

        DataStorage.ORCHARD_BATCH_MAP.put(batch.getId(), batch);

        operationRecordService.createRecord(
                batch.getId(), "BATCH", "CREATE",
                null, batch.getBatchNo(), "SYSTEM", "创建果园批次"
        );

        return batch;
    }

    public OrchardBatch getBatch(String id) {
        return DataStorage.ORCHARD_BATCH_MAP.get(id);
    }

    public List<OrchardBatch> getAllBatches() {
        return new ArrayList<>(DataStorage.ORCHARD_BATCH_MAP.values());
    }

    public OrchardBatch updateBatchStatus(String id, BatchStatus newStatus, String operator) {
        OrchardBatch batch = DataStorage.ORCHARD_BATCH_MAP.get(id);
        if (batch == null) {
            return null;
        }

        BatchStatus oldStatus = batch.getStatus();
        batch.setStatus(newStatus);
        batch.setUpdatedAt(LocalDateTime.now());

        operationRecordService.createRecord(
                id, "BATCH", "STATUS_CHANGE",
                oldStatus.getDescription(), newStatus.getDescription(), operator, "更新批次状态"
        );

        return batch;
    }

    public OrchardBatch updateWeatherStatus(String id, WeatherStatus weatherStatus, String operator) {
        OrchardBatch batch = DataStorage.ORCHARD_BATCH_MAP.get(id);
        if (batch == null) {
            return null;
        }

        WeatherStatus oldStatus = batch.getWeatherStatus();
        batch.setWeatherStatus(weatherStatus);
        batch.setUpdatedAt(LocalDateTime.now());

        operationRecordService.createRecord(
                id, "BATCH", "WEATHER_CHANGE",
                oldStatus.getDescription(), weatherStatus.getDescription(), operator, "更新天气状态"
        );

        return batch;
    }

    public OrchardBatch updateMaturity(String id, MaturityLevel level, int percentage, String operator) {
        OrchardBatch batch = DataStorage.ORCHARD_BATCH_MAP.get(id);
        if (batch == null) {
            return null;
        }

        MaturityLevel oldLevel = batch.getMaturityLevel();
        int oldPercentage = batch.getMaturityPercentage();

        batch.setMaturityLevel(level);
        batch.setMaturityPercentage(percentage);
        batch.setUpdatedAt(LocalDateTime.now());

        operationRecordService.createRecord(
                id, "BATCH", "MATURITY_CHANGE",
                oldLevel.getDescription() + "(" + oldPercentage + "%)",
                level.getDescription() + "(" + percentage + "%)",
                operator, "更新成熟度"
        );

        return batch;
    }

    public boolean lockYield(String batchId, Double quantity) {
        OrchardBatch batch = DataStorage.ORCHARD_BATCH_MAP.get(batchId);
        if (batch == null) {
            return false;
        }

        synchronized (batch) {
            if (batch.getAvailableYield() < quantity) {
                return false;
            }
            batch.setAvailableYield(batch.getAvailableYield() - quantity);
            batch.setLockedYield(batch.getLockedYield() + quantity);
            batch.setUpdatedAt(LocalDateTime.now());
        }
        return true;
    }

    public void unlockYield(String batchId, Double quantity) {
        OrchardBatch batch = DataStorage.ORCHARD_BATCH_MAP.get(batchId);
        if (batch == null) {
            return;
        }

        synchronized (batch) {
            batch.setAvailableYield(batch.getAvailableYield() + quantity);
            batch.setLockedYield(Math.max(0, batch.getLockedYield() - quantity));
            batch.setUpdatedAt(LocalDateTime.now());
        }
    }
}
