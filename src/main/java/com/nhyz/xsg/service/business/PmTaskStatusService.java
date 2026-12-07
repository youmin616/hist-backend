package com.nhyz.xsg.service.business;

import com.nhyz.xsg.mapper.PmTaskMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** 同步任务的时间状态：已开始或已有进度的任务不再停留于“待开始”。 */
@Service
@RequiredArgsConstructor
public class PmTaskStatusService {

    private final PmTaskMapper taskMapper;

    /** 在任务查询、创建和预警前调用，保证列表与详情使用同一状态口径。 */
    @Transactional
    public void advanceStartedTasks() {
        taskMapper.advanceStartedTasks(LocalDate.now());
    }
}
