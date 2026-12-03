package com.nhyz.xsg.config;

import com.nhyz.xsg.entity.po.BackupRecord;
import com.nhyz.xsg.service.business.BackupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时备份任务: 每日备份(+清理30天前日备份) / 每月1号月备份
 * (@EnableScheduling 已在 AiCollectScheduler 上开启, 全局生效)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BackupScheduler {

    private final BackupService backupService;

    /**
     * 定时日备份: cron 取配置 xsg.backup.daily-cron, 默认 "0 20 3 * * ?" 即每天 03:20 执行;
     * 备份完成后清理 30 天前的历史日备份, 防止备份文件无限堆积
     */
    @Scheduled(cron = "${xsg.backup.daily-cron:0 20 3 * * ?}")
    public void dailyBackup() {
        log.info("定时日备份开始");
        try {
            backupService.doBackup(BackupRecord.TYPE_DAILY);
        } catch (Exception e) {
            log.error("定时日备份失败: {}", e.getMessage(), e);
        }
        backupService.cleanup(BackupRecord.TYPE_DAILY, 30);
    }

    /**
     * 定时月备份: cron 取配置 xsg.backup.monthly-cron, 默认 "0 40 3 1 * ?"
     * 即每月 1 号 03:40 执行; 月备份长期保留, 不做自动清理
     */
    @Scheduled(cron = "${xsg.backup.monthly-cron:0 40 3 1 * ?}")
    public void monthlyBackup() {
        log.info("定时月备份开始");
        try {
            backupService.doBackup(BackupRecord.TYPE_MONTHLY);
        } catch (Exception e) {
            log.error("定时月备份失败: {}", e.getMessage(), e);
        }
    }
}
