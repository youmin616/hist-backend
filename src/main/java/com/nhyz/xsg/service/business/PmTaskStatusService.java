package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.nhyz.xsg.entity.po.PmTask;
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
        PmTask update = new PmTask();
        update.setStatus(PmTask.STATUS_IN_PROGRESS);
        taskMapper.update(update, new LambdaUpdateWrapper<PmTask>()
                .eq(PmTask::getStatus, PmTask.STATUS_TODO)
                .and(w -> w.le(PmTask::getStartDate, LocalDate.now()).or().gt(PmTask::getProgress, 0)));
    }
}
