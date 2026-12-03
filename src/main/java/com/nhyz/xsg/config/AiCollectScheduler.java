package com.nhyz.xsg.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.service.business.AiCollectService;
import com.nhyz.xsg.entity.po.AiCollectLog;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.SecSectionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * AI 定时采集任务: 默认每天 06:30 对全部启用板块执行采集
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class AiCollectScheduler {

    private final AiCollectService collectService;
    private final SecSectionMapper sectionMapper;

    /**
     * 定时全量采集: cron 取配置 xsg.ai.collect-cron, 默认 "0 30 6 * * ?" 即每天 06:30 执行。
     * 逐板块采集时单个板块失败仅记录日志, 不中断其余板块
     */
    @Scheduled(cron = "${xsg.ai.collect-cron:0 30 6 * * ?}")
    public void collectAll() {
        List<SecSection> sections = sectionMapper.selectList(new LambdaQueryWrapper<SecSection>()
                .eq(SecSection::getStatus, 1));
        log.info("AI定时采集开始, 共{}个启用板块", sections.size());
        for (SecSection section : sections) {
            try {
                collectService.collect(section.getCode(), AiCollectLog.TRIGGER_SCHEDULED);
            } catch (Exception e) {
                log.error("AI定时采集板块[{}]失败: {}", section.getCode(), e.getMessage(), e);
            }
        }
        log.info("AI定时采集结束");
    }
}
