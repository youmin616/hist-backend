package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.vo.ProjectOverviewVO;
import com.nhyz.xsg.entity.vo.ProjectPageVO;
import com.nhyz.xsg.service.business.PmProjectService;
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

import java.util.Map;

/**
 * 项目立项管理(多项目制): 各子模块数据按 project_id 隔离
 */
@RestController
@RequestMapping("/pm/project")
@RequiredArgsConstructor
public class PmProjectController {

    private final PmProjectService projectService;

    /**
     * 项目分页列表（GET /pm/project/page，需登录）<br>
     * 参数 name/status 可空；每条记录附任务总数/完成数、预算已用合计。
     */
    @GetMapping("/page")
    public R<PageResult<ProjectPageVO>> page(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String name,
                                             @RequestParam(required = false) String status) {
        Page<ProjectPageVO> page = projectService.pageQuery(current, size, name, status);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询当前项目（GET /pm/project/current，需登录）<br>
     * 兼容旧接口: 取第一条项目，供各 pm 子模块默认挂载。
     */
    @GetMapping("/current")
    public R<PmProject> current() {
        return R.ok(projectService.current());
    }

    /**
     * 项目详情（GET /pm/project/{id}，需登录）
     */
    @GetMapping("/{id}")
    public R<PmProject> detail(@PathVariable Long id) {
        return R.ok(projectService.detail(id));
    }

    /**
     * 创建项目（POST /pm/project，需登录）<br>
     * 多项目制，可同时维护多个项目；参数 project：项目名称、周期、总预算等立项信息。
     */
    @PostMapping
    @OpLog(value = "创建项目", module = "项目管理")
    public R<Void> create(@RequestBody PmProject project) {
        projectService.createProject(project);
        return R.ok();
    }

    /**
     * 更新项目（PUT /pm/project，需登录）<br>
     * 参数 project：必含 id。
     */
    @PutMapping
    @OpLog(value = "更新项目", module = "项目管理")
    public R<Void> update(@RequestBody PmProject project) {
        projectService.updateProject(project);
        return R.ok();
    }

    /**
     * 删除项目（DELETE /pm/project/{id}，需登录）<br>
     * 该项目下存在预算科目/任务/纲要/工作日志等子数据时禁止删除。
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除项目", module = "项目管理")
    public R<Void> delete(@PathVariable Long id) {
        projectService.deleteProject(id);
        return R.ok();
    }

    /**
     * 项目总览（GET /pm/project/overview，需登录）<br>
     * 兼容旧接口: 取第一条项目，汇总任务进度、预算执行等数据。
     */
    @GetMapping("/overview")
    public R<ProjectOverviewVO> overview() {
        return R.ok(projectService.overview());
    }

    /**
     * 指定项目总览（GET /pm/project/{id}/overview，需登录）<br>
     * 返回 {project, budget:{...}, task:{...}}，供项目看板展示。
     */
    @GetMapping("/{id}/overview")
    public R<ProjectOverviewVO> overviewById(@PathVariable Long id) {
        return R.ok(projectService.overview(id));
    }

    /**
     * 预算审批流转（PUT /pm/project/{id}/budget-status，需登录）<br>
     * body {status}：SUBMITTED 提交审批（负责人/ADMIN）、APPROVED 审批通过（仅 ADMIN）、EDITING 退回编辑（仅 ADMIN）。
     */
    @OpLog(value = "预算审批流转", module = "项目管理")
    @PutMapping("/{id}/budget-status")
    public R<Void> budgetStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        projectService.updateBudgetStatus(id, body.get("status"));
        return R.ok();
    }
}
