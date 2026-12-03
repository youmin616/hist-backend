package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmBudgetFile;
import com.nhyz.xsg.service.entity.PmBudgetFileService;
import com.nhyz.xsg.entity.vo.BudgetFileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 预算文件归档
 */
@RestController
@RequestMapping("/pm/budget-file")
@RequiredArgsConstructor
public class PmBudgetFileController {

    private final PmBudgetFileService budgetFileService;

    /**
     * 查询预算归档文件列表（GET /pm/budget-file/list，需登录）<br>
     * 参数 projectId：项目 id（必填）；itemId：按预算科目过滤，可选。
     */
    @GetMapping("/list")
    public R<List<BudgetFileVO>> list(@RequestParam Long projectId,
                                      @RequestParam(required = false) Long itemId) {
        return R.ok(budgetFileService.listByProject(projectId, itemId));
    }

    /**
     * 归档预算文件（POST /pm/budget-file，需登录）<br>
     * 参数 budgetFile：关联项目/科目与已上传文件 id，将凭证归入预算科目。
     */
    @PostMapping
    @OpLog(value = "归档预算文件", module = "预算管理")
    public R<Void> create(@RequestBody PmBudgetFile budgetFile) {
        budgetFileService.createBudgetFile(budgetFile);
        return R.ok();
    }

    /**
     * 删除预算归档文件（DELETE /pm/budget-file/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除预算归档文件", module = "预算管理")
    public R<Void> delete(@PathVariable Long id) {
        budgetFileService.deleteBudgetFile(id);
        return R.ok();
    }
}
