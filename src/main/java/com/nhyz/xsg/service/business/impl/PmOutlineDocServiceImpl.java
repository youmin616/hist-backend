package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.OutlineSaveDTO;
import com.nhyz.xsg.entity.dto.OutlineUpdateDTO;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.OutlineListVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmOutlineDocService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 项目大纲文档服务实现
 *
 * <p>同一 (projectId, docType) 下按 versionNo 递增保存多版本, 生命周期 DRAFT→REVIEWING→FINAL 单向流转, 仅草稿可编辑/删除
 */
@Service
@RequiredArgsConstructor
public class PmOutlineDocServiceImpl extends ServiceImpl<PmOutlineDocMapper, PmOutlineDoc>
        implements PmOutlineDocService {

    private final SysUserMapper sysUserMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;
    private final com.nhyz.xsg.service.entity.PmOutlineEventService eventService;

    /** 纲要写权限：项目负责人或拥有 OUTLINE 权限的本项目成员。 */
    private void requireOutlinePermission(Long projectId) {
        accessService.requirePermission(projectId, "OUTLINE");
    }

    @Override
    public List<OutlineListVO> listVersions(Long projectId, String docType) {
        accessService.requireMember(projectId);
        List<PmOutlineDoc> docs = baseMapper.selectVersions(projectId, docType);
        if (docs.isEmpty()) {
            return List.of();
        }
        List<Long> creatorIds =
                docs.stream()
                        .map(PmOutlineDoc::getCreatorId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> userMap =
                creatorIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sysUserMapper.selectBatchIds(creatorIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return docs.stream()
                .map(
                        doc -> {
                            OutlineListVO vo = new OutlineListVO();
                            vo.setId(doc.getId());
                            vo.setProjectId(doc.getProjectId());
                            vo.setDocType(doc.getDocType());
                            vo.setTitle(doc.getTitle());
                            vo.setVersionNo(doc.getVersionNo());
                            vo.setStatus(doc.getStatus());
                            vo.setRemark(doc.getRemark());
                            vo.setCreatorId(doc.getCreatorId());
                            SysUser creator = userMap.get(doc.getCreatorId());
                            vo.setCreatorName(creator != null ? creator.getNickname() : null);
                            vo.setCreateTime(doc.getCreateTime());
                            return vo;
                        })
                .toList();
    }

    @Override
    public List<PmOutlineDoc> listReviewing(Long projectId) {
        accessService.requirePermission(projectId, "REVIEW");
        return baseMapper.selectReviewingByProjectId(projectId);
    }

    @Override
    public PmOutlineDoc getFull(Long id) {
        PmOutlineDoc doc = getById(id);
        if (doc == null) {
            throw new BizException("文档不存在");
        }
        accessService.requireMember(doc.getProjectId());
        return doc;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Long saveNewVersion(OutlineSaveDTO dto) {
        if (dto.getProjectId() == null) {
            throw new BizException("项目ID不能为空");
        }
        if (!List.of("OUTLINE", "DESIGN").contains(dto.getDocType())) {
            throw new BizException("文档类型仅支持 OUTLINE 建设纲要或 DESIGN 设计方向");
        }
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BizException("文档标题不能为空");
        }
        requireOutlinePermission(dto.getProjectId());
        PmOutlineDoc latest = baseMapper.selectLatestVersion(dto.getProjectId(), dto.getDocType());
        // 版本号 = 当前最大版本号 + 1, 首次保存为 V1
        int nextVersion = latest == null ? 1 : latest.getVersionNo() + 1;

        PmOutlineDoc doc = new PmOutlineDoc();
        doc.setProjectId(dto.getProjectId());
        doc.setDocType(dto.getDocType());
        doc.setTitle(dto.getTitle());
        doc.setContent(dto.getContent());
        doc.setRemark(dto.getRemark());
        doc.setVersionNo(nextVersion);
        doc.setStatus(PmOutlineDoc.STATUS_DRAFT);
        doc.setCreatorId(SecurityUtil.getUserId());
        save(doc);
        eventService.record(
                doc,
                "VERSION_CREATE",
                "创建纲要 V" + nextVersion,
                dto.getTitle()
                        + (StringUtils.hasText(dto.getRemark()) ? "；" + dto.getRemark() : ""));
        return doc.getId();
    }

    @Override
    public void updateDraft(Long id, OutlineUpdateDTO dto) {
        PmOutlineDoc doc = getById(id);
        if (doc == null) {
            throw new BizException("文档不存在");
        }
        if (!List.of(PmOutlineDoc.STATUS_DRAFT, PmOutlineDoc.STATUS_MODIFY)
                .contains(doc.getStatus())) {
            throw new BizException("仅草稿或修改中状态可编辑");
        }
        requireOutlinePermission(doc.getProjectId());
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BizException("文档标题不能为空");
        }
        doc.setTitle(dto.getTitle());
        doc.setContent(dto.getContent());
        doc.setRemark(dto.getRemark());
        updateById(doc);
        eventService.record(
                doc,
                "CONTENT_UPDATE",
                "更新纲要 V" + doc.getVersionNo(),
                StringUtils.hasText(dto.getRemark()) ? dto.getRemark() : "更新标题、结构化内容或版本说明");
    }

    @Override
    public void updateStatus(Long id, String status) {
        PmOutlineDoc doc = getById(id);
        if (doc == null) {
            throw new BizException("文档不存在");
        }
        String current = doc.getStatus();
        if (PmOutlineDoc.STATUS_REVIEWING.equals(status)) {
            requireOutlinePermission(doc.getProjectId());
        } else {
            accessService.requirePermission(doc.getProjectId(), "REVIEW");
        }
        // 白名单式流转: 提交审核 DRAFT/MODIFY→REVIEWING; 定稿 REVIEWING→FINAL; 退回修改 REVIEWING→MODIFY
        boolean allowed =
                (List.of(PmOutlineDoc.STATUS_DRAFT, PmOutlineDoc.STATUS_MODIFY).contains(current)
                                && PmOutlineDoc.STATUS_REVIEWING.equals(status))
                        || (PmOutlineDoc.STATUS_REVIEWING.equals(current)
                                && List.of(PmOutlineDoc.STATUS_FINAL, PmOutlineDoc.STATUS_MODIFY)
                                        .contains(status));
        if (!allowed) {
            throw new BizException(
                    "状态流转不合法: "
                            + current
                            + " → "
                            + status
                            + " (支持 DRAFT/MODIFY→REVIEWING, REVIEWING→FINAL/MODIFY)");
        }
        doc.setStatus(status);
        updateById(doc);
        String title =
                switch (status) {
                    case PmOutlineDoc.STATUS_REVIEWING -> "提交方案审核";
                    case PmOutlineDoc.STATUS_FINAL -> "审核通过并定稿锁定";
                    case PmOutlineDoc.STATUS_MODIFY -> "审核退回修改";
                    default -> "状态更新为 " + status;
                };
        eventService.record(doc, "STATUS_" + status, title, "状态由 " + current + " 变更为 " + status);
    }

    @Override
    public void deleteDraft(Long id) {
        PmOutlineDoc doc = getById(id);
        if (doc == null) {
            throw new BizException("文档不存在");
        }
        if (!PmOutlineDoc.STATUS_DRAFT.equals(doc.getStatus())) {
            throw new BizException("仅草稿状态可删除");
        }
        requireOutlinePermission(doc.getProjectId());
        removeById(id);
    }
}
