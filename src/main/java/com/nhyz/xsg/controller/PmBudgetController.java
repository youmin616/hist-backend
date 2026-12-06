package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.BudgetUseDTO;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.service.business.PmBudgetItemService;
import com.nhyz.xsg.entity.vo.BudgetStatsVO;
import com.nhyz.xsg.entity.vo.BudgetTreeNodeVO;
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
 * 预算科目管理
 */
@RestController
@RequestMapping("/pm/budget")
@RequiredArgsConstructor
public class PmBudgetController {

    private final PmBudgetItemService budgetItemService;

    /**
     * 查询预算科目树（GET /pm/budget/tree，需登录）<br>
     * 参数 projectId：项目 id；按父子层级返回科目树，含各科目的预算与已用金额。
     */
    @GetMapping("/tree")
    public R<List<BudgetTreeNodeVO>> tree(@RequestParam Long projectId) {
        return R.ok(budgetItemService.tree(projectId));
    }

    /**
     * 新增预算科目（POST /pm/budget，需登录）<br>
     * 参数 item：科目名称、父科目 id、预算金额等。
     */
    @PostMapping
    @OpLog(value = "新增预算科目", module = "预算管理")
    public R<Long> create(@RequestBody PmBudgetItem item) {
        // 返回新科目 ID，供创建表单继续上传预算附件。
        return R.ok(budgetItemService.createItem(item));
    }

    /**
     * 修改预算科目（PUT /pm/budget，需登录）<br>
     * 参数 item：必含 id。
     */
    @PutMapping
    @OpLog(value = "修改预算科目", module = "预算管理")
    public R<Void> update(@RequestBody PmBudgetItem item) {
        budgetItemService.updateItem(item);
        return R.ok();
    }

    /**
     * 删除预算科目（DELETE /pm/budget/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除预算科目", module = "预算管理")
    public R<Void> delete(@PathVariable Long id) {
        budgetItemService.deleteItem(id);
        return R.ok();
    }

    /**
     * 登记费用使用（PUT /pm/budget/{id}/use，需登录）<br>
     * 参数 dto.amount：本次使用金额，累加到科目已用金额。
     */
    @PutMapping("/{id}/use")
    @OpLog(value = "登记费用使用", module = "预算管理")
    public R<Void> use(@PathVariable Long id, @Valid @RequestBody BudgetUseDTO dto) {
        budgetItemService.use(id, dto.getAmount());
        return R.ok();
    }

    /** 单个预算科目提交审核。 */
    @PutMapping("/{id}/submit-review")
    @OpLog(value = "提交单项预算审核", module = "预算管理")
    public R<Void> submitReview(@PathVariable Long id) {
        budgetItemService.submitReview(id);
        return R.ok();
    }

    /** 修改项目整体预算。 */
    @PutMapping("/total")
    @OpLog(value = "修改整体预算", module = "预算管理")
    public R<Void> updateTotal(@RequestParam Long projectId, @RequestParam java.math.BigDecimal amount) {
        budgetItemService.updateBudgetTotal(projectId, amount);
        return R.ok();
    }

    /** 预留科目金额。 */
    @PutMapping("/{id}/reserve")
    @OpLog(value = "预留预算", module = "预算管理")
    public R<Void> reserve(@PathVariable Long id, @Valid @RequestBody BudgetUseDTO dto) {
        budgetItemService.reserve(id, dto.getAmount());
        return R.ok();
    }

    /** 释放科目预留金额。 */
    @PutMapping("/{id}/release")
    @OpLog(value = "释放预留预算", module = "预算管理")
    public R<Void> release(@PathVariable Long id, @Valid @RequestBody BudgetUseDTO dto) {
        budgetItemService.release(id, dto.getAmount());
        return R.ok();
    }

    /**
     * 预算执行统计（GET /pm/budget/stats，需登录）<br>
     * 参数 projectId：项目 id；返回总预算、已用、执行率等汇总。
     */
    @GetMapping("/stats")
    public R<BudgetStatsVO> stats(@RequestParam Long projectId) {
        return R.ok(budgetItemService.stats(projectId));
    }
}
