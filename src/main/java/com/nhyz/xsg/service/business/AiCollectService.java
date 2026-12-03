package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.vo.AiCollectLogVO;
import com.nhyz.xsg.entity.vo.CollectResultVO;

/**
 * AI 采集服务接口: RSS/HTML 真抓取采集引擎与运行日志
 */
public interface AiCollectService {

    /**
     * 对指定板块执行一次采集(RSS 解析 + HTML 列表页采集), 并记录运行日志
     *
     * @param sectionCode 板块编码
     * @param triggerType 触发方式: MANUAL手动 / SCHEDULED定时
     * @return 采集结果(抓取/入库/重复/过滤四项计数)
     */
    CollectResultVO collect(String sectionCode, String triggerType);

    /**
     * 采集运行日志分页(板块名称联 sec_section)
     *
     * @param current 当前页
     * @param size    每页条数
     * @return 日志分页结果
     */
    Page<AiCollectLogVO> logPage(long current, long size);
}
