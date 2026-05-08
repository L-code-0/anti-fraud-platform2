package com.anti.fraud.modules.schedule.job;

import com.anti.fraud.modules.log.service.OperationLogService;
import com.anti.fraud.modules.notification.service.NotificationService;
import com.anti.fraud.modules.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 系统维护定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SystemMaintenanceJob {
    
    private final OperationLogService operationLogService;
    private final NotificationService notificationService;
    private final StatisticsService statisticsService;
    
    /**
     * 每天凌晨2点清理7天前的操作日志
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOldLogs() {
        log.info("执行日志清理任务");
        try {
            int count = operationLogService.cleanOldLogs(7);
            log.info("清理 {} 天前的日志完成，删除 {} 条", 7, count);
        } catch (Exception e) {
            log.error("日志清理失败", e);
        }
    }
    
    /**
     * 每天凌晨3点统计昨日数据
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void generateDailyStats() {
        log.info("执行每日统计任务");
        try {
            // 统计昨日关键指标，生成日报
            statisticsService.generateDailyReport();
            log.info("每日统计任务完成");
        } catch (Exception e) {
            log.error("每日统计任务失败", e);
        }
    }
    
    /**
     * 每月1日凌晨4点清理过期数据
     */
    @Scheduled(cron = "0 0 4 1 * ?")
    public void cleanExpiredData() {
        log.info("执行过期数据清理任务");
        try {
            // 清理过期通知
            int notificationCount = notificationService.cleanExpiredNotifications();
            log.info("清理过期通知完成，删除 {} 条", notificationCount);
            
            // 清理临时文件
            cleanTempFiles();
            
            log.info("过期数据清理任务完成");
        } catch (Exception e) {
            log.error("过期数据清理失败", e);
        }
    }
    
    /**
     * 清理临时文件
     */
    private void cleanTempFiles() {
        try {
            String tempPath = System.getProperty("java.io.tmpdir");
            File tempDir = new File(tempPath);
            File[] tempFiles = tempDir.listFiles((dir, name) -> 
                name.startsWith("upload_") || name.startsWith("export_"));
            
            if (tempFiles != null) {
                int deletedCount = 0;
                long oneDayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000;
                for (File file : tempFiles) {
                    if (file.lastModified() < oneDayAgo) {
                        if (file.delete()) {
                            deletedCount++;
                        }
                    }
                }
                log.info("清理临时文件完成，删除 {} 个", deletedCount);
            }
        } catch (Exception e) {
            log.warn("清理临时文件失败", e);
        }
    }
}
