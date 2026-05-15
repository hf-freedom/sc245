package com.agriculture.service;

import com.agriculture.entity.OrchardBatch;
import com.agriculture.entity.PreOrder;
import com.agriculture.enums.AbnormalType;
import com.agriculture.enums.MaturityLevel;
import com.agriculture.enums.OrderStatus;
import com.agriculture.storage.DataStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduledTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private AbnormalRecordService abnormalRecordService;

    @Autowired
    private CompensationService compensationService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkMaturityDates() {
        logger.info("开始执行成熟度到期检查任务");
        LocalDate today = LocalDate.now();

        for (OrchardBatch batch : DataStorage.ORCHARD_BATCH_MAP.values()) {
            if (batch.getExpectedMatureDate() != null &&
                !batch.getExpectedMatureDate().isAfter(today) &&
                batch.getMaturityLevel() == MaturityLevel.IMMATURE) {

                logger.warn("批次 {} 已到预计成熟日期但仍未成熟", batch.getBatchNo());
                abnormalRecordService.createAbnormalRecord(
                        AbnormalType.WEATHER_DELAY,
                        batch.getId(),
                        "BATCH",
                        "批次已到预计成熟日期但仍未成熟，请检查天气影响"
                );
            }
        }
        logger.info("成熟度到期检查任务完成");
    }

    @Scheduled(cron = "0 30 8 * * ?")
    public void checkDelayedOrders() {
        logger.info("开始执行延期订单补偿检查任务");
        LocalDateTime threshold = LocalDateTime.now().minusDays(3);

        for (PreOrder order : DataStorage.PRE_ORDER_MAP.values()) {
            if (order.getStatus() == OrderStatus.PENDING_MATURE &&
                order.getCreatedAt().isBefore(threshold)) {

                logger.warn("订单 {} 超过3天仍未成熟，需要补偿", order.getOrderNo());

                BigDecimal compensationAmount = order.getTotalAmount().multiply(new BigDecimal("0.1"));
                compensationService.createCompensation(
                        order.getId(),
                        compensationAmount,
                        "订单超过3天仍未成熟，自动补偿10%"
                );

                abnormalRecordService.createAbnormalRecord(
                        AbnormalType.WEATHER_DELAY,
                        order.getId(),
                        "ORDER",
                        "订单超过3天仍未成熟，已自动生成补偿"
                );
            }
        }
        logger.info("延期订单补偿检查任务完成");
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkPendingShipTimeout() {
        logger.info("开始执行待发货超时检查任务");
        LocalDateTime threshold = LocalDateTime.now().minusDays(2);

        for (PreOrder order : DataStorage.PRE_ORDER_MAP.values()) {
            if (order.getStatus() == OrderStatus.PENDING_SHIP &&
                order.getUpdatedAt().isBefore(threshold)) {

                logger.warn("订单 {} 待发货状态超过2天", order.getOrderNo());
                abnormalRecordService.createAbnormalRecord(
                        AbnormalType.WEATHER_DELAY,
                        order.getId(),
                        "ORDER",
                        "订单待发货状态超过2天，请尽快安排发货"
                );
            }
        }
        logger.info("待发货超时检查任务完成");
    }

    @Scheduled(cron = "0 0/30 * * * ?")
    public void healthCheck() {
        logger.debug("系统健康检查 - 批次数量: {}, 订单数量: {}, 采摘计划数量: {}",
                DataStorage.ORCHARD_BATCH_MAP.size(),
                DataStorage.PRE_ORDER_MAP.size(),
                DataStorage.HARVEST_PLAN_MAP.size());
    }
}
