package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.WorkLogSaveDTO;
import com.nhyz.xsg.service.entity.PmWorkLogService;
import com.nhyz.xsg.entity.vo.WorkLogVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作日志
 */
@RestController
@RequestMapping("/pm/work-log")
@RequiredArgsConstructor
public class PmWorkLogController {

    private final PmWorkLogService workLogService;

    /**
     * 分页查询工作日志（GET /pm/work-log/page，需登录）<br>
     * 参数 taskId：按任务过滤，不传查全部；current/size 分页。
     */
    @GetMapping("/page")
    public R<PageResult<WorkLogVO>> page(@RequestParam(required = false) Long taskId,
                                         @RequestParam(defaultValue = "1") long current,
                                         @RequestParam(defaultValue = "10") long size) {
        Page<WorkLogVO> page = workLogService.pageQuery(taskId, current, size);
        return R.ok(PageResult.of(page));
    }

    /**
     * 填写工作日志（POST /pm/work-log，需登录）<br>
     * 参数 dto：任务 id、日志内容、工时等。
     */
    @PostMapping
    @OpLog(value = "填写工作日志", module = "任务督办")
    public R<Void> create(@Valid @RequestBody WorkLogSaveDTO dto) {
        workLogService.createWorkLog(dto);
        return R.ok();
    }

    /**
     * 删除工作日志（DELETE /pm/work-log/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除工作日志", module = "任务督办")
    public R<Void> delete(@PathVariable Long id) {
        workLogService.deleteWorkLog(id);
        return R.ok();
    }
}
