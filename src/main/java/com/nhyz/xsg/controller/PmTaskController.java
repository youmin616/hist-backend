package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.ProgressDTO;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.service.business.PmTaskService;
import com.nhyz.xsg.entity.vo.TaskVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 任务督办
 */
@RestController
@RequestMapping("/pm/task")
@RequiredArgsConstructor
public class PmTaskController {

    private final PmTaskService taskService;

    /**
     * 查询项目任务列表（GET /pm/task/list，需登录）<br>
     * 参数 projectId：项目 id（必填）；status 任务状态、assigneeId 负责人可选过滤。
     */
    @GetMapping("/list")
    public R<List<TaskVO>> list(@RequestParam Long projectId,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) Long assigneeId) {
        return R.ok(taskService.listTasks(projectId, status, assigneeId));
    }

    /**
     * 跨项目任务汇总（GET /pm/task/all，需登录）<br>
     * 参数：projectId 可选过滤、status 可选状态过滤、onlyUnfinished=true 时仅返回未完成任务。
     */
    @GetMapping("/all")
    public R<List<TaskVO>> all(@RequestParam(required = false) Long projectId,
                               @RequestParam(required = false) String status,
                               @RequestParam(defaultValue = "false") boolean onlyUnfinished) {
        return R.ok(taskService.listAllProjects(projectId, status, onlyUnfinished));
    }

    /**
     * 新增任务（POST /pm/task，需登录）<br>
     * 参数 task：项目 id、任务名称、负责人、截止日期等。
     */
    @PostMapping
    @OpLog(value = "新增任务", module = "任务督办")
    public R<Void> create(@RequestBody PmTask task) {
        taskService.createTask(task);
        return R.ok();
    }

    /**
     * 修改任务（PUT /pm/task，需登录）<br>
     * 参数 task：必含 id。
     */
    @PutMapping
    @OpLog(value = "修改任务", module = "任务督办")
    public R<Void> update(@RequestBody PmTask task) {
        taskService.updateTask(task);
        return R.ok();
    }

    /**
     * 删除任务（DELETE /pm/task/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除任务", module = "任务督办")
    public R<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return R.ok();
    }

    /**
     * 更新任务进度（PUT /pm/task/{id}/progress，需登录）<br>
     * 参数 dto.progress：完成百分比 0-100。
     */
    @PutMapping("/{id}/progress")
    @OpLog(value = "更新任务进度", module = "任务督办")
    public R<Void> updateProgress(@PathVariable Long id, @Valid @RequestBody ProgressDTO dto) {
        taskService.updateProgress(id, dto.getProgress());
        return R.ok();
    }

    /**
     * 查询任务预警（GET /pm/task/warnings，需登录）<br>
     * 参数 projectId：项目 id；返回临期/逾期等预警任务汇总。
     */
    @GetMapping("/warnings")
    public R<TaskWarningsVO> warnings(@RequestParam Long projectId) {
        return R.ok(taskService.warnings(projectId));
    }
}
