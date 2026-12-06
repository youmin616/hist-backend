package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.service.business.PmBudgetItemService;
import com.nhyz.xsg.service.business.PmOutlineDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/** 方案审核中心：预算按单个科目审核，纲要按单个版本审核。 */
@RestController
@RequestMapping("/pm/review")
@RequiredArgsConstructor
public class PmReviewController {

    private final PmOutlineDocMapper outlineDocMapper;
    private final PmOutlineDocService outlineDocService;
    private final PmBudgetItemService budgetItemService;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    /** 待审清单：单个预算科目 + 单个纲要版本，不再按项目整包审批。 */
    @GetMapping("/pending")
    public R<Map<String, Object>> pending(Long projectId) {
        requireReviewPermission(projectId);
        Map<String, Object> result = new HashMap<>();
        result.put("budgetItems", budgetItemService.pendingReview(projectId));
        result.put("outlines", outlineDocMapper.selectList(new LambdaQueryWrapper<PmOutlineDoc>()
                .eq(PmOutlineDoc::getProjectId, projectId)
                .eq(PmOutlineDoc::getStatus, "REVIEWING")));
        return R.ok(result);
    }

    /** 单个预算科目审核；action=APPROVE/REJECT，退回必须填写 remark。 */
    @OpLog(value = "单项预算审核", module = "方案审核")
    @PutMapping("/budget-item/{id}")
    public R<Void> reviewBudgetItem(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String action = body.get("action");
        if (!java.util.List.of("APPROVE", "REJECT").contains(action)) {
            throw new BizException("审核动作仅支持 APPROVE 或 REJECT");
        }
        budgetItemService.reviewItem(id, "APPROVE".equals(action), body.get("remark"));
        return R.ok();
    }

    /** 单个纲要版本审核；通过即定稿，退回进入修改中。 */
    @OpLog(value = "纲要方案审核", module = "方案审核")
    @PutMapping("/outline/{id}")
    public R<Void> reviewOutline(@PathVariable Long id, @RequestBody Map<String, String> body) {
        PmOutlineDoc doc = outlineDocMapper.selectById(id);
        if (doc == null) {
            throw new BizException("纲要不存在");
        }
        requireReviewPermission(doc.getProjectId());
        String action = body.get("action");
        if (!java.util.List.of("APPROVE", "REJECT").contains(action)) {
            throw new BizException("审核动作仅支持 APPROVE 或 REJECT");
        }
        outlineDocService.updateStatus(id, "APPROVE".equals(action) ? "FINAL" : "MODIFY");
        return R.ok();
    }

    /** 项目负责人或拥有本项目 REVIEW 权限的成员可审核。 */
    private void requireReviewPermission(Long projectId) {
        accessService.requirePermission(projectId, "REVIEW");
    }
}
