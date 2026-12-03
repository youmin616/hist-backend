package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.AuditDTO;
import com.nhyz.xsg.service.business.ColSubmissionService;
import com.nhyz.xsg.entity.vo.SubmissionDetailVO;
import com.nhyz.xsg.entity.vo.SubmissionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 投稿审核管理(后台)
 */
@RestController
@RequestMapping("/col/submission")
@RequiredArgsConstructor
public class ColSubmissionController {

    private final ColSubmissionService submissionService;

    /**
     * 分页查询投稿（GET /col/submission/page，需登录）<br>
     * 参数：current/size 分页；campaignId 征集活动、status 审核状态、materialType 资料类型可选过滤。
     */
    @GetMapping("/page")
    public R<PageResult<SubmissionVO>> page(@RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) Long campaignId,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String materialType) {
        Page<SubmissionVO> page = submissionService.pageQuery(current, size, campaignId, status, materialType);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询投稿详情（GET /col/submission/{id}，需登录）<br>
     * 含投稿人信息、资料内容与附件列表。
     */
    @GetMapping("/{id}")
    public R<SubmissionDetailVO> detail(@PathVariable Long id) {
        return R.ok(submissionService.detail(id));
    }

    /**
     * 投稿审核（PUT /col/submission/{id}/audit，需登录）<br>
     * 参数 dto：审核结论（通过/驳回）与意见；通过后资料可转入资料库。
     */
    @PutMapping("/{id}/audit")
    @OpLog(value = "投稿审核", module = "征集管理")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        submissionService.audit(id, dto);
        return R.ok();
    }

    /**
     * 删除投稿（DELETE /col/submission/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除投稿", module = "征集管理")
    public R<Void> delete(@PathVariable Long id) {
        submissionService.deleteSubmission(id);
        return R.ok();
    }
}
