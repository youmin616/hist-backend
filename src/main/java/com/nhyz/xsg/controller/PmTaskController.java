package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.vo.TaskVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;
import com.nhyz.xsg.service.business.PmTaskService;
import com.nhyz.xsg.service.business.PmTaskStatusService;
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
import java.util.Map;

/** 项目任务与任务督办接口。 */
@RestController
@RequestMapping("/pm/task")
@RequiredArgsConstructor
public class PmTaskController {

    private final PmTaskService taskService;
    private final PmTaskStatusService taskStatusService;

    /** 查询本项目内与当前用户相关的任务（本人执行或本人发布）。 */
    @GetMapping("/list")
    public R<List<TaskVO>> list(@RequestParam Long projectId,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) Long assigneeId) {
        taskStatusService.advanceStartedTasks();
        return R.ok(taskService.listTasks(projectId, status, assigneeId));
    }

    /** 任务督办甘特图：显示本项目全部任务，与“项目任务”的本人视角分离。 */
    @GetMapping("/gantt")
    public R<List<TaskVO>> gantt(@RequestParam Long projectId) {
        taskStatusService.advanceStartedTasks();
        return R.ok(taskService.listProjectGantt(projectId));
    }

    /** 项目任务执行台：只返回当前用户负责且其有权访问的项目任务。 */
    @GetMapping("/all")
    public R<List<TaskVO>> all(@RequestParam(required = false) Long projectId,
                               @RequestParam(required = false) String status,
                               @RequestParam(defaultValue = "false") boolean onlyUnfinished,
                               @RequestParam(defaultValue = "true") boolean onlyMine) {
        taskStatusService.advanceStartedTasks();
        return R.ok(taskService.listAllProjects(projectId, status, onlyUnfinished, onlyMine));
    }

    /** 新增任务；执行人必须是项目成员，发布人必须具备 TASK 权限。 */
    @PostMapping
    @OpLog(value = "新增任务", module = "任务督办")
    public R<Void> create(@RequestBody PmTask task) {
        taskService.createTask(task);
        taskStatusService.advanceStartedTasks();
        return R.ok();
    }

    /** 修改任务基本信息，不覆盖清单与完成进度。 */
    @PutMapping
    @OpLog(value = "修改任务", module = "任务督办")
    public R<Void> update(@RequestBody PmTask task) {
        taskService.updateTask(task);
        return R.ok();
    }

    /** 删除本人发布的未完成任务。 */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除任务", module = "任务督办")
    public R<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return R.ok();
    }

    /** 执行人勾选或取消清单项，后端按权重自动计算进度与状态。 */
    @PutMapping("/{id}/items/{index}/complete")
    @OpLog(value = "更新任务清单", module = "任务督办")
    public R<Void> completeItem(@PathVariable Long id, @PathVariable Integer index,
                                @RequestBody(required = false) Map<String, Boolean> body) {
        taskService.completeItem(id, index, body == null || !body.containsKey("done") || body.get("done"));
        return R.ok();
    }

    /** 执行人开始任务。 */
    @PostMapping("/{id}/start")
    @OpLog(value = "开始任务", module = "项目任务")
    public R<Void> start(@PathVariable Long id) {
        taskService.startTask(id);
        return R.ok();
    }

    /** 提交执行说明、问题反馈与执行凭证，并写入本人工作日志。 */
    @PutMapping("/{id}/report")
    @OpLog(value = "提交任务执行反馈", module = "项目任务")
    public R<Void> report(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        taskService.submitReport(id, body);
        return R.ok();
    }

    /** 校史馆项目专属任务分配，被分配人必须已经是校史馆项目成员。 */
    @PostMapping("/special-assign")
    @OpLog(value = "校史馆专属任务分配", module = "任务督办")
    public R<Void> specialAssign(@RequestBody Map<String, Object> body) {
        taskService.specialAssign(body);
        taskStatusService.advanceStartedTasks();
        return R.ok();
    }

    /** 查询当前项目内与本人相关任务的逾期/临期预警。 */
    @GetMapping("/warnings")
    public R<TaskWarningsVO> warnings(@RequestParam Long projectId) {
        taskStatusService.advanceStartedTasks();
        return R.ok(taskService.warnings(projectId));
    }
}
