package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.BatchDTO;
import com.nhyz.xsg.entity.dto.ContentAuditDTO;
import com.nhyz.xsg.entity.dto.ContentSaveDTO;
import com.nhyz.xsg.entity.dto.ContentUpdateDTO;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecContentVersion;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.ContentDetailVO;
import com.nhyz.xsg.entity.vo.ContentVO;
import com.nhyz.xsg.entity.vo.ContentVersionVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecContentVersionMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.SecContentService;
import com.nhyz.xsg.service.business.SensitiveContentService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 板块内容服务实现
 *
 * <p>核心: 三级审核状态机 DRAFT→REVIEW1→REVIEW2→REVIEW3→PUBLISHED(驳回回到 DRAFT, PUBLISHED 可下架为 OFFLINE 并可归档
 * ARCHIVED), 每次创建/编辑/还原都会向 sec_content_version 写入一条标题+正文的快照, 还原前先备份当前内容再回写目标版本
 */
@Service
@RequiredArgsConstructor
public class SecContentServiceImpl extends ServiceImpl<SecContentMapper, SecContent>
        implements SecContentService {

    private final SecSectionMapper sectionMapper;
    private final SecContentVersionMapper versionMapper;
    private final SysUserMapper sysUserMapper;
    private final SysFileMapper sysFileMapper;
    private final SensitiveContentService sensitiveContentService;

    @Override
    public Page<ContentVO> pageQuery(
            long current,
            long size,
            Long sectionId,
            String status,
            String contentType,
            String title) {
        boolean allSections = SecurityUtil.hasRole("ADMIN") || SecurityUtil.hasRole("FULL_EDITOR");
        if (!allSections && !SecurityUtil.hasRole("SECTION_EDITOR")) {
            throw new BizException(403, "无板块内容查询权限");
        }
        // 单板块编辑员仅可查询授权板块；ADMIN/FULL_EDITOR 不受板块授权列表限制。
        List<Long> allowedSectionIds = null;
        if (!allSections) {
            if (sectionId != null) {
                checkSectionPermission(sectionId);
            }
            List<String> codes = SecurityUtil.getSections();
            if (codes.isEmpty()) {
                Page<ContentVO> empty = new Page<>(current, size, 0);
                empty.setRecords(List.of());
                return empty;
            }
            allowedSectionIds =
                    sectionMapper.selectByCodes(codes).stream().map(SecSection::getId).toList();
            if (allowedSectionIds.isEmpty()) {
                Page<ContentVO> empty = new Page<>(current, size, 0);
                empty.setRecords(List.of());
                return empty;
            }
        }
        Page<SecContent> page =
                baseMapper.selectPageByCondition(
                        new Page<>(current, size),
                        allowedSectionIds,
                        sectionId,
                        status,
                        contentType,
                        title);
        return toVOPage(page);
    }

    @Override
    public Page<ContentVO> publicPageQuery(String sectionCode, long current, long size) {
        Long sectionId = null;
        if (StringUtils.hasText(sectionCode)) {
            // 板块编码无效时返回空页而不是报错, 前台体验更好
            SecSection section = sectionMapper.selectByCode(sectionCode);
            if (section == null) {
                Page<ContentVO> empty = new Page<>(current, size, 0);
                empty.setRecords(List.of());
                return empty;
            }
            sectionId = section.getId();
        }
        // 未到发布时间的定时发布内容不对前台可见
        Page<SecContent> page =
                baseMapper.selectPublicPage(
                        new Page<>(current, size), sectionId, LocalDateTime.now());
        Page<ContentVO> result = toVOPage(page);
        // 风险标记仅用于后台审核，公开列表不输出该字段。
        result.getRecords().forEach(item -> item.setSensitiveFlag(null));
        return result;
    }

    @Override
    public ContentDetailVO detail(Long id) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        return toDetailVO(content);
    }

    @Override
    public ContentDetailVO publicDetail(Long id) {
        SecContent content = requireContent(id);
        if (!SecContent.STATUS_PUBLISHED.equals(content.getStatus())) {
            throw new BizException("内容不存在或未发布");
        }
        ContentDetailVO result = toDetailVO(content);
        // hitWords 绝不能经公开接口暴露；置空后由 Jackson 省略该字段。
        result.setSensitiveFlag(null);
        result.setHitWords(null);
        return result;
    }

    @Override
    @Transactional
    public void createContent(ContentSaveDTO dto) {
        SecSection section = sectionMapper.selectById(dto.getSectionId());
        if (section == null) {
            throw new BizException("板块不存在");
        }
        checkSectionPermission(dto.getSectionId());
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BizException("标题不能为空");
        }
        SecContent content = new SecContent();
        content.setSectionId(dto.getSectionId());
        content.setTitle(dto.getTitle());
        content.setContent(dto.getContent());
        content.setContentType(dto.getContentType());
        content.setCoverFileId(dto.getCoverFileId());
        content.setIsTop(dto.getIsTop() == null ? 0 : dto.getIsTop());
        content.setPublishTime(dto.getPublishTime());
        content.setStatus(SecContent.STATUS_DRAFT);
        content.setCreatorId(SecurityUtil.getUserId());
        applySensitiveScan(content);
        save(content);
        // 版本 V1: 创建即留首版快照, 后续每次修改/还原前都追加新版本
        snapshot(content, 1, "创建");
    }

    @Override
    @Transactional
    public void updateContent(ContentUpdateDTO dto) {
        SecContent exist = requireContent(dto.getId());
        checkSectionPermission(exist.getSectionId());
        // 草稿/已下架/已发布 均可编辑; 审核中与已归档不可编辑, 避免与审核流冲突
        if (!List.of(
                        SecContent.STATUS_DRAFT,
                        SecContent.STATUS_OFFLINE,
                        SecContent.STATUS_PUBLISHED)
                .contains(exist.getStatus())) {
            throw new BizException("当前状态不可编辑: " + exist.getStatus());
        }
        // 权限规则(校史权威性要求): 已发布内容仅 ADMIN 可直接修改;
        // 其余角色须先下架再编辑。若修改后命中敏感词，即使 ADMIN 修改也须重新人工审核。
        if (SecContent.STATUS_PUBLISHED.equals(exist.getStatus())
                && !SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "已发布内容仅管理员可直接修改，请先下架后编辑再提交审核");
        }
        // 旧内容快照: 先备份再覆盖, 保证任何一次修改都可回溯
        snapshot(
                exist,
                nextVersionNo(exist.getId()),
                StringUtils.hasText(dto.getRemark()) ? dto.getRemark() : "修改");

        exist.setTitle(dto.getTitle());
        exist.setContent(dto.getContent());
        exist.setContentType(dto.getContentType());
        exist.setCoverFileId(dto.getCoverFileId());
        if (dto.getIsTop() != null) {
            exist.setIsTop(dto.getIsTop());
        }
        if (dto.getPublishTime() != null) {
            exist.setPublishTime(dto.getPublishTime());
        }
        applySensitiveScan(exist);
        if (Integer.valueOf(1).equals(exist.getSensitiveFlag())
                && SecContent.STATUS_PUBLISHED.equals(exist.getStatus())) {
            exist.setStatus(SecContent.STATUS_REVIEW1);
            exist.setAuditRemark("检测到敏感词，已转入人工审核");
        }
        updateById(exist);
    }

    @Override
    public void submit(Long id) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        // 草稿首次送审; 已下架内容修改后重新送审(重新发布)
        if (!List.of(SecContent.STATUS_DRAFT, SecContent.STATUS_OFFLINE)
                .contains(content.getStatus())) {
            throw new BizException("仅草稿或已下架状态可提交审核");
        }
        content.setStatus(SecContent.STATUS_REVIEW1);
        updateById(content);
    }

    @Override
    public void audit(Long id, ContentAuditDTO dto) {
        SecContent content = requireContent(id);
        // 审核使用独立权限，不能因审核员没有板块编辑权而被拦截。
        if (!SecurityUtil.canAuditInternal()) {
            throw new BizException(403, "无内部内容审核权限");
        }
        String status = content.getStatus();
        if (!List.of(
                        SecContent.STATUS_REVIEW1,
                        SecContent.STATUS_REVIEW2,
                        SecContent.STATUS_REVIEW3)
                .contains(status)) {
            throw new BizException("当前状态不可审核: " + status);
        }
        // 内部审核管理员负责初审与复审，超级管理员负责终审；外部审核管理员不参与内容审核。
        if (List.of(SecContent.STATUS_REVIEW1, SecContent.STATUS_REVIEW2).contains(status)
                && !SecurityUtil.hasRole("INTERNAL_AUDITOR")
                && !SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "该环节需要内部审核管理员或超级管理员");
        }
        if (SecContent.STATUS_REVIEW3.equals(status) && !SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "终审需要 ADMIN 角色");
        }

        content.setAuditorId(SecurityUtil.getUserId());
        // 审核员确认内容无误时，可明确选择直接发布，跳过剩余审核环节。
        if (dto.getApproved() && Boolean.TRUE.equals(dto.getPublishNow())) {
            content.setStatus(SecContent.STATUS_PUBLISHED);
            content.setAuditRemark(dto.getAuditRemark());
            if (content.getPublishTime() == null) {
                content.setPublishTime(LocalDateTime.now());
            }
            updateById(content);
            return;
        }
        if (!dto.getApproved()) {
            // 驳回: 无论处于哪一级都直接退回 DRAFT, 由编辑改后重新走完整三级流程
            if (!StringUtils.hasText(dto.getAuditRemark())) {
                throw new BizException("驳回时审核意见不能为空");
            }
            content.setStatus(SecContent.STATUS_DRAFT);
            content.setAuditRemark(dto.getAuditRemark());
        } else {
            // 通过: 逐级推进, 终审通过即发布; 未设发布时间则立即发布
            content.setAuditRemark(dto.getAuditRemark());
            switch (status) {
                case SecContent.STATUS_REVIEW1 -> content.setStatus(SecContent.STATUS_REVIEW2);
                case SecContent.STATUS_REVIEW2 -> content.setStatus(SecContent.STATUS_REVIEW3);
                case SecContent.STATUS_REVIEW3 -> {
                    content.setStatus(SecContent.STATUS_PUBLISHED);
                    if (content.getPublishTime() == null) {
                        content.setPublishTime(LocalDateTime.now());
                    }
                }
                default -> throw new BizException("当前状态不可审核");
            }
        }
        updateById(content);
    }

    @Override
    public void withdraw(Long id) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        if (!List.of(
                        SecContent.STATUS_REVIEW1,
                        SecContent.STATUS_REVIEW2,
                        SecContent.STATUS_REVIEW3)
                .contains(content.getStatus())) {
            throw new BizException("仅审核中的内容可撤回修改");
        }
        content.setStatus(SecContent.STATUS_DRAFT);
        content.setAuditRemark("已从审核流程撤回，可修改后重新提交");
        updateById(content);
    }

    @Override
    public void updateTop(Long id, Integer isTop) {
        if (isTop == null || (isTop != 0 && isTop != 1)) {
            throw new BizException("isTop 只能为 0 或 1");
        }
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        content.setIsTop(isTop);
        updateById(content);
    }

    @Override
    public void offline(Long id) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        if (!SecContent.STATUS_PUBLISHED.equals(content.getStatus())) {
            throw new BizException("仅已发布内容可下架");
        }
        content.setStatus(SecContent.STATUS_OFFLINE);
        updateById(content);
    }

    @Override
    @Transactional
    public void batch(BatchDTO dto) {
        for (Long id : dto.getIds()) {
            SecContent content = getById(id);
            // 不存在的 ID 直接跳过, 保证批量操作尽量完成
            if (content == null) {
                continue;
            }
            checkSectionPermission(content.getSectionId());
            switch (dto.getAction()) {
                case "OFFLINE" -> {
                    // 仅已发布内容可下架, 其它状态静默忽略
                    if (SecContent.STATUS_PUBLISHED.equals(content.getStatus())) {
                        content.setStatus(SecContent.STATUS_OFFLINE);
                        updateById(content);
                    }
                }
                case "ARCHIVE" -> {
                    content.setStatus(SecContent.STATUS_ARCHIVED);
                    updateById(content);
                }
                case "DELETE" -> removeById(id);
                case "MOVE" -> {
                    // 批量改板块: 目标板块必填且需有该板块操作权限
                    if (dto.getTargetSectionId() == null) {
                        throw new BizException("批量改板块时 targetSectionId 不能为空");
                    }
                    checkSectionPermission(dto.getTargetSectionId());
                    content.setSectionId(dto.getTargetSectionId());
                    updateById(content);
                }
                default -> throw new BizException("非法操作: " + dto.getAction());
            }
        }
    }

    @Override
    public void deleteContent(Long id) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        removeById(content.getId());
    }

    @Override
    public List<ContentVersionVO> versions(Long contentId) {
        List<SecContentVersion> versions = versionMapper.selectByContentId(contentId);
        if (versions.isEmpty()) {
            return List.of();
        }
        List<Long> operatorIds =
                versions.stream()
                        .map(SecContentVersion::getOperatorId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> userMap =
                operatorIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sysUserMapper.selectBatchIds(operatorIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return versions.stream()
                .map(
                        v -> {
                            ContentVersionVO vo = new ContentVersionVO();
                            vo.setId(v.getId());
                            vo.setContentId(v.getContentId());
                            vo.setVersionNo(v.getVersionNo());
                            vo.setTitle(v.getTitle());
                            vo.setRemark(v.getRemark());
                            SysUser operator =
                                    v.getOperatorId() == null
                                            ? null
                                            : userMap.get(v.getOperatorId());
                            vo.setOperatorName(operator != null ? operator.getNickname() : null);
                            vo.setCreateTime(v.getCreateTime());
                            return vo;
                        })
                .toList();
    }

    @Override
    public SecContentVersion versionDetail(Long versionId) {
        SecContentVersion version = versionMapper.selectById(versionId);
        if (version == null) {
            throw new BizException("版本不存在");
        }
        return version;
    }

    @Override
    @Transactional
    public void restore(Long id, Long versionId) {
        SecContent content = requireContent(id);
        checkSectionPermission(content.getSectionId());
        SecContentVersion version = versionMapper.selectById(versionId);
        if (version == null || !version.getContentId().equals(id)) {
            throw new BizException("版本不存在或不属于该内容");
        }
        // 当前内容备份为新版本: 还原本身也可能需要再回退, 先留快照再覆盖
        snapshot(content, nextVersionNo(id), "还原前自动备份");
        // 回写目标版本(仅标题+正文), 状态强制回到 DRAFT 重新走审核
        content.setTitle(version.getTitle());
        content.setContent(version.getContent());
        content.setStatus(SecContent.STATUS_DRAFT);
        applySensitiveScan(content);
        updateById(content);
    }

    /** 统一记录扫描结果；未命中时清空旧命中词，避免修改后残留风险提示。 */
    private void applySensitiveScan(SecContent content) {
        SensitiveContentService.ScanResult scan =
                sensitiveContentService.scan(content.getTitle(), content.getContent());
        content.setSensitiveFlag(scan.hit() ? 1 : 0);
        content.setHitWords(scan.hit() ? String.join(",", scan.hitWords()) : null);
    }

    /** 板块级权限校验: ADMIN/FULL_EDITOR 不限板块, SECTION_EDITOR 须有明确授权。 */
    private void checkSectionPermission(Long sectionId) {
        SecSection section = sectionMapper.selectById(sectionId);
        if (section != null && !SecurityUtil.hasSection(section.getCode())) {
            throw new BizException(403, "无该板块操作权限");
        }
    }

    private SecContent requireContent(Long id) {
        SecContent content = getById(id);
        if (content == null) {
            throw new BizException("内容不存在");
        }
        return content;
    }

    private int nextVersionNo(Long contentId) {
        Integer latest = versionMapper.selectLatestVersionNo(contentId);
        return latest == null ? 1 : latest + 1;
    }

    private void snapshot(SecContent content, int versionNo, String remark) {
        SecContentVersion version = new SecContentVersion();
        version.setContentId(content.getId());
        version.setVersionNo(versionNo);
        version.setTitle(content.getTitle());
        version.setContent(content.getContent());
        version.setRemark(remark);
        version.setOperatorId(SecurityUtil.getUserId());
        versionMapper.insert(version);
    }

    private Page<ContentVO> toVOPage(Page<SecContent> page) {
        List<SecContent> records = page.getRecords();
        List<Long> sectionIds = records.stream().map(SecContent::getSectionId).distinct().toList();
        Map<Long, SecSection> sectionMap =
                sectionIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sectionMapper.selectBatchIds(sectionIds).stream()
                                .collect(Collectors.toMap(SecSection::getId, Function.identity()));
        List<Long> userIds =
                records.stream()
                        .flatMap(
                                c -> java.util.stream.Stream.of(c.getCreatorId(), c.getAuditorId()))
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> userMap =
                userIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sysUserMapper.selectBatchIds(userIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        List<Long> coverIds =
                records.stream()
                        .map(SecContent::getCoverFileId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> coverMap =
                coverIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sysFileMapper.selectBatchIds(coverIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));

        Page<ContentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream().map(c -> toVO(c, sectionMap, userMap, coverMap)).toList());
        return voPage;
    }

    private ContentDetailVO toDetailVO(SecContent content) {
        ContentDetailVO vo = new ContentDetailVO();
        BeanUtils.copyProperties(content, vo);
        SecSection section = sectionMapper.selectById(content.getSectionId());
        if (section != null) {
            vo.setSectionCode(section.getCode());
            vo.setSectionName(section.getName());
        }
        if (content.getCreatorId() != null) {
            SysUser creator = sysUserMapper.selectById(content.getCreatorId());
            vo.setCreatorName(creator != null ? creator.getNickname() : null);
        }
        if (content.getAuditorId() != null) {
            SysUser auditor = sysUserMapper.selectById(content.getAuditorId());
            vo.setAuditorName(auditor != null ? auditor.getNickname() : null);
        }
        if (content.getCoverFileId() != null) {
            SysFile cover = sysFileMapper.selectById(content.getCoverFileId());
            vo.setCoverUrl(cover != null ? cover.getFileUrl() : null);
        }
        return vo;
    }

    private ContentVO toVO(
            SecContent c,
            Map<Long, SecSection> sectionMap,
            Map<Long, SysUser> userMap,
            Map<Long, SysFile> coverMap) {
        ContentVO vo = new ContentVO();
        BeanUtils.copyProperties(c, vo);
        SecSection section = sectionMap.get(c.getSectionId());
        if (section != null) {
            vo.setSectionCode(section.getCode());
            vo.setSectionName(section.getName());
        }
        SysUser creator = c.getCreatorId() == null ? null : userMap.get(c.getCreatorId());
        vo.setCreatorName(creator != null ? creator.getNickname() : null);
        SysUser auditor = c.getAuditorId() == null ? null : userMap.get(c.getAuditorId());
        vo.setAuditorName(auditor != null ? auditor.getNickname() : null);
        SysFile cover = c.getCoverFileId() == null ? null : coverMap.get(c.getCoverFileId());
        vo.setCoverUrl(cover != null ? cover.getFileUrl() : null);
        return vo;
    }
}
