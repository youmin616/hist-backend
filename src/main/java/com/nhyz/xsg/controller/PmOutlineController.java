package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.OutlineSaveDTO;
import com.nhyz.xsg.entity.dto.OutlineUpdateDTO;
import com.nhyz.xsg.entity.dto.StatusDTO;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineFile;
import com.nhyz.xsg.entity.po.PmOutlineReview;
import com.nhyz.xsg.entity.vo.OutlineFileVO;
import com.nhyz.xsg.entity.vo.OutlineReviewVO;
import com.nhyz.xsg.service.business.PmOutlineDocService;
import com.nhyz.xsg.service.entity.PmOutlineFileService;
import com.nhyz.xsg.service.entity.PmOutlineReviewService;
import com.nhyz.xsg.entity.vo.OutlineListVO;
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
 * 纲要/设计方向版本管理
 */
@RestController
@RequestMapping("/pm/outline")
@RequiredArgsConstructor
public class PmOutlineController {

    private final PmOutlineDocService outlineDocService;
    private final PmOutlineReviewService outlineReviewService;
    private final PmOutlineFileService outlineFileService;
    private final com.nhyz.xsg.service.entity.PmOutlineEventService outlineEventService;

    /**
     * 查询纲要版本列表（GET /pm/outline/list，需登录）<br>
     * 参数 projectId：项目 id；docType：文档类型（建设纲要/设计方向等）。
     */
    @GetMapping("/list")
    public R<List<OutlineListVO>> list(@RequestParam Long projectId,
                                       @RequestParam String docType) {
        return R.ok(outlineDocService.listVersions(projectId, docType));
    }

    /**
     * 查询纲要全文（GET /pm/outline/{id}，需登录）
     */
    @GetMapping("/{id}")
    public R<PmOutlineDoc> getById(@PathVariable Long id) {
        return R.ok(outlineDocService.getFull(id));
    }

    /**
     * 保存纲要新版本（POST /pm/outline，需登录）<br>
     * 每次保存生成一个新版本号，历史版本保留可追溯。
     */
    @PostMapping
    @OpLog(value = "保存纲要新版本", module = "纲要管理")
    public R<Long> create(@Valid @RequestBody OutlineSaveDTO dto) {
        return R.ok(outlineDocService.saveNewVersion(dto));
    }

    /**
     * 编辑纲要草稿（PUT /pm/outline/{id}，需登录）<br>
     * 仅草稿状态的版本可编辑。
     */
    @PutMapping("/{id}")
    @OpLog(value = "编辑纲要草稿", module = "纲要管理")
    public R<Void> update(@PathVariable Long id, @RequestBody OutlineUpdateDTO dto) {
        outlineDocService.updateDraft(id, dto);
        return R.ok();
    }

    /**
     * 纲要状态流转（PUT /pm/outline/{id}/status，需登录）<br>
     * 参数 dto.status：目标状态（草稿/已提交/已定稿等）。
     */
    @PutMapping("/{id}/status")
    @OpLog(value = "纲要状态流转", module = "纲要管理")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        outlineDocService.updateStatus(id, dto.getStatus());
        return R.ok();
    }

    /**
     * 删除纲要草稿（DELETE /pm/outline/{id}，需登录）<br>
     * 仅允许删除草稿，已定稿版本不可删除。
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除纲要草稿", module = "纲要管理")
    public R<Void> delete(@PathVariable Long id) {
        outlineDocService.deleteDraft(id);
        return R.ok();
    }

    /** 方案设计全过程事件台账（GET /pm/outline/{id}/timeline，需登录且为项目成员）。 */
    @GetMapping("/{id}/timeline")
    public R<List<com.nhyz.xsg.entity.po.PmOutlineEvent>> timeline(@PathVariable Long id) {
        return R.ok(outlineEventService.listByOutline(id));
    }

    /**
     * 纲要评审意见列表（GET /pm/outline/{id}/reviews，需登录）<br>
     * 时间倒序，评审人昵称已回填。
     */
    @GetMapping("/{id}/reviews")
    public R<List<OutlineReviewVO>> reviews(@PathVariable Long id) {
        return R.ok(outlineReviewService.listByOutline(id));
    }

    /**
     * 提交评审意见（POST /pm/outline/review，需登录）<br>
     * 参数 body：outlineId/opinion/result(APPROVE同意/REJECT退回/COMMENT建议)；评审人取当前用户。
     */
    @PostMapping("/review")
    @OpLog(value = "提交纲要评审意见", module = "纲要管理")
    public R<Void> addReview(@RequestBody PmOutlineReview review) {
        outlineReviewService.addReview(review.getOutlineId(), review.getOpinion(), review.getResult());
        return R.ok();
    }

    /**
     * 纲要附件列表（GET /pm/outline/{id}/files，需登录）<br>
     * 联 sys_file 返回文件名与访问URL。
     */
    @GetMapping("/{id}/files")
    public R<List<OutlineFileVO>> files(@PathVariable Long id) {
        return R.ok(outlineFileService.listByOutline(id));
    }

    /**
     * 新增纲要附件（POST /pm/outline/file，需登录）<br>
     * 参数 body：outlineId/fileId/fileKind(PLAN方案文件/EFFECT效果图/DESC说明文档/CONSTRUCTION施工图)。
     */
    @PostMapping("/file")
    @OpLog(value = "新增纲要附件", module = "纲要管理")
    public R<Void> addFile(@RequestBody PmOutlineFile file) {
        outlineFileService.addFile(file.getOutlineId(), file.getFileId(), file.getFileKind());
        return R.ok();
    }

    /**
     * 删除纲要附件（DELETE /pm/outline/file/{id}，需登录，仅解除关联不删物理文件）
     */
    @DeleteMapping("/file/{id}")
    @OpLog(value = "删除纲要附件", module = "纲要管理")
    public R<Void> deleteFile(@PathVariable Long id) {
        outlineFileService.deleteFile(id);
        return R.ok();
    }
}
