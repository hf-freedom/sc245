package com.agriculture.service;

import com.agriculture.dto.MaturityCheckRequest;
import com.agriculture.entity.MaturityCheck;
import com.agriculture.entity.OrchardBatch;
import com.agriculture.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MaturityCheckService {

    @Autowired
    private OrchardBatchService orchardBatchService;

    @Autowired
    private OperationRecordService operationRecordService;

    public MaturityCheck createCheck(MaturityCheckRequest request) {
        OrchardBatch batch = orchardBatchService.getBatch(request.getBatchId());
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }

        MaturityCheck check = new MaturityCheck();
        check.setId(UUID.randomUUID().toString());
        check.setBatchId(request.getBatchId());
        check.setBatchNo(batch.getBatchNo());
        check.setMaturityLevel(request.getMaturityLevel());
        check.setMaturityPercentage(request.getMaturityPercentage());
        check.setChecker(request.getChecker());
        check.setCheckResult(request.getCheckResult());
        check.setRemark(request.getRemark());
        check.setCheckTime(LocalDateTime.now());
        check.setCreatedAt(LocalDateTime.now());

        DataStorage.MATURITY_CHECK_MAP.put(check.getId(), check);

        orchardBatchService.updateMaturity(
                request.getBatchId(),
                request.getMaturityLevel(),
                request.getMaturityPercentage(),
                request.getChecker() != null ? request.getChecker() : "SYSTEM"
        );

        operationRecordService.createRecord(
                check.getId(), "MATURITY", "CHECK",
                null, check.getMaturityLevel().getDescription(), request.getChecker(), "成熟度检查"
        );

        return check;
    }

    public MaturityCheck getCheck(String id) {
        return DataStorage.MATURITY_CHECK_MAP.get(id);
    }

    public List<MaturityCheck> getAllChecks() {
        return new ArrayList<>(DataStorage.MATURITY_CHECK_MAP.values());
    }

    public List<MaturityCheck> getChecksByBatch(String batchId) {
        return DataStorage.MATURITY_CHECK_MAP.values().stream()
                .filter(c -> batchId.equals(c.getBatchId()))
                .collect(java.util.stream.Collectors.toList());
    }
}
