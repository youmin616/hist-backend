package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.MaterialAuditDTO;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecContentVersion;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.AiMaterialVO;
import com.nhyz.xsg.entity.vo.AiStatsVO;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecContentVersionMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.SensitiveContentService;
import com.nhyz.xsg.service.entity.AiMaterialService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** AI 采集素材实现: 素材审核(ADOPT 同步入资料库)、转板块内容草稿、采集量统计。 板块编码 → 资料库分类由 SECTION_CATEGORY_MAP 固定映射。 */
@Service
@RequiredArgsConstructor
public class AiMaterialServiceImpl extends ServiceImpl<AiMaterialMapper, AiMaterial>
        implements AiMaterialService {

    /** 板块 → 资料库分类映射 */
    private static final Map<String, String> SECTION_CATEGORY_MAP =
            Map.of(
                    "HISTORY", "大事记",
                    "TEACHER", "人物",
                    "MORAL", "活动",
                    "ACHIEVEMENT", "荣誉",
                    "CULTURE", "活动",
                    "ALUMNI", "人物",
                    "FUTURE", "文档");

    /** AI 素材统一归属默认校史馆项目。 */
    private static final long DEFAULT_PROJECT_ID = 1L;

    private final LibMaterialMapper libMaterialMapper;
    private final SecContentMapper contentMapper;
    private final SecContentVersionMapper contentVersionMapper;
    private final SysUserMapper sysUserMapper;
    private final com.nhyz.xsg.mapper.SysFileMapper sysFileMapper;
    private final com.nhyz.xsg.service.business.FileStandardizationService standardizationService;
    private final com.nhyz.xsg.service.business.SensitiveContentService sensitiveContentService;

    @Override
    public Page<AiMaterialVO> pageQuery(
            long current, long size, String sectionCode, String status, String title) {
        Page<AiMaterial> page =
                baseMapper.selectPageQuery(
                        new Page<>(current, size),
                        StringUtils.hasText(sectionCode) ? sectionCode : null,
                        StringUtils.hasText(status) ? status : null,
                        StringUtils.hasText(title) ? title : null);

        List<AiMaterial> records = page.getRecords();
        // 批量查板块再按 code 建索引回填板块名称, 避免 N+1
        List<String> codes = records.stream().map(AiMaterial::getSectionCode).distinct().toList();
        Map<String, SecSection> sectionMap =
                codes.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : baseMapper.selectSectionsByCodes(codes).stream()
                                .collect(
                                        Collectors.toMap(SecSection::getCode, Function.identity()));
        // 批量回填负责人昵称，避免列表逐条查询用户。
        List<Long> assigneeIds =
                records.stream()
                        .map(AiMaterial::getAssigneeId)
                        .filter(id -> id != null)
                        .distinct()
                        .toList();
        Map<Long, SysUser> assigneeMap =
                assigneeIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : sysUserMapper.selectBatchIds(assigneeIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Page<AiMaterialVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                m -> {
                                    AiMaterialVO vo = new AiMaterialVO();
                                    BeanUtils.copyProperties(m, vo);
                                    SecSection section = sectionMap.get(m.getSectionCode());
                                    vo.setSectionName(section != null ? section.getName() : null);
                                    // 历史素材允许未分派负责人，空负责人直接返回 null。
                                    SysUser assignee =
                                            m.getAssigneeId() == null
                                                    ? null
                                                    : assigneeMap.get(m.getAssigneeId());
                                    vo.setAssigneeNickname(
                                            assignee != null ? assignee.getNickname() : null);
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public AiMaterial detail(Long id) {
        AiMaterial material = getById(id);
        if (material == null) {
            throw new BizException("素材不存在");
        }
        return material;
    }

    @Override
    @Transactional
    public void audit(Long id, MaterialAuditDTO dto) {
        AiMaterial material = detail(id);
        // 板块级权限隔离: EDITOR 仅能审核授权板块素材
        if (!SecurityUtil.hasSection(material.getSectionCode())) {
            throw new BizException(403, "无该板块操作权限");
        }
        if (!AiMaterial.STATUS_PENDING.equals(material.getStatus())) {
            throw new BizException("仅待审核状态可审核");
        }
        if ("ADOPT".equals(dto.getAction())) {
            material.setStatus(AiMaterial.STATUS_ADOPTED);
            material.setAuditRemark(dto.getAuditRemark());
            updateById(material);
            // 同步写入资料库；默认文档板块如上传的是图片/视频原件，则按真实附件类型归档。
            String category = SECTION_CATEGORY_MAP.getOrDefault(material.getSectionCode(), "文档");
            if ("文档".equals(category) && material.getFileId() != null) {
                com.nhyz.xsg.entity.po.SysFile original =
                        sysFileMapper.selectById(material.getFileId());
                String contentType =
                        original == null || original.getContentType() == null
                                ? ""
                                : original.getContentType().toLowerCase();
                if (contentType.startsWith("image/")) {
                    category = "图片";
                } else if (contentType.startsWith("video/")) {
                    category = "视频";
                }
            }
            LibMaterial lib = new LibMaterial();
            lib.setCategory(category);
            lib.setTitle(material.getTitle());
            lib.setDescription(material.getSummary());
            lib.setTags(material.getAiTags());
            lib.setYear(
                    StringUtils.hasText(material.getYears())
                            ? material.getYears().split(",")[0]
                            : null);
            lib.setFileId(material.getFileId());
            lib.setSource(material.getSourceName());
            lib.setSourceType("AI采集");
            lib.setStatus("ENABLED");
            standardizationService.validate(lib.getFileId(), lib.getCategory());
            libMaterialMapper.insert(lib);
            standardizationService.standardize(
                    lib.getFileId(), lib.getCategory(), lib.getYear(), lib.getId());
        } else if ("DISCARD".equals(dto.getAction())) {
            material.setStatus(AiMaterial.STATUS_DISCARDED);
            material.setAuditRemark(dto.getAuditRemark());
            updateById(material);
        } else {
            throw new BizException("action 只能为 ADOPT 或 DISCARD");
        }
    }

    @Override
    @Transactional
    public Long toContent(Long id) {
        AiMaterial material = detail(id);
        // 板块级权限隔离: EDITOR 仅能转换授权板块素材
        if (!SecurityUtil.hasSection(material.getSectionCode())) {
            throw new BizException(403, "无该板块操作权限");
        }
        if (material.getContentId() != null) {
            return material.getContentId();
        }
        SecSection section = baseMapper.selectSectionByCode(material.getSectionCode());
        if (section == null) {
            throw new BizException("素材所属板块不存在: " + material.getSectionCode());
        }
        // 插入板块内容草稿
        SecContent content = new SecContent();
        content.setSectionId(section.getId());
        content.setTitle(material.getTitle());
        content.setContent(
                StringUtils.hasText(material.getContent())
                        ? material.getContent()
                        : material.getSummary());
        content.setContentType("ARTICLE");
        content.setIsTop(0);
        content.setStatus(SecContent.STATUS_DRAFT);
        content.setCreatorId(SecurityUtil.getUserId());
        SensitiveContentService.ScanResult scan =
                sensitiveContentService.scan(content.getTitle(), content.getContent());
        content.setSensitiveFlag(scan.hit() ? 1 : 0);
        content.setHitWords(scan.hit() ? String.join(",", scan.hitWords()) : null);
        contentMapper.insert(content);
        // 版本 V1
        SecContentVersion version = new SecContentVersion();
        version.setContentId(content.getId());
        version.setVersionNo(1);
        version.setTitle(content.getTitle());
        version.setContent(content.getContent());
        version.setRemark("创建");
        version.setOperatorId(SecurityUtil.getUserId());
        contentVersionMapper.insert(version);
        material.setContentId(content.getId());
        if (AiMaterial.STATUS_PENDING.equals(material.getStatus())) {
            material.setStatus(AiMaterial.STATUS_ADOPTED);
        }
        updateById(material);
        return content.getId();
    }

    @Override
    public void autoAssign(AiMaterial material) {
        // 板块专项负责人优先，其后依次兜底资料负责人、总负责人。
        PmProjectMember member =
                StringUtils.hasText(material.getSectionCode())
                        ? findDefaultMember(PmProjectMember.DUTY_SECTION, material.getSectionCode())
                        : null;
        if (member == null) {
            member = findDefaultMember(PmProjectMember.DUTY_DATA, null);
        }
        if (member == null) {
            member = findDefaultMember(PmProjectMember.DUTY_DIRECTOR, null);
        }
        if (member != null) {
            material.setAssigneeId(member.getUserId());
            material.setAssignedAt(LocalDateTime.now());
        }
    }

    @Override
    @Transactional
    public void assign(Long id, Long assigneeId) {
        requireAssignRole();
        if (assigneeId == null) {
            throw new BizException("被改派人不能为空");
        }
        AiMaterial material = detail(id);
        Long memberCount = baseMapper.countProjectMember(DEFAULT_PROJECT_ID, assigneeId);
        if (memberCount == null || memberCount == 0) {
            throw new BizException("被改派人必须是默认校史馆项目成员");
        }
        material.setAssigneeId(assigneeId);
        material.setAssignedAt(LocalDateTime.now());
        updateById(material);
    }

    @Override
    public List<PmProjectMemberVO> assigneeOptions() {
        requireAssignRole();
        List<PmProjectMember> members = baseMapper.selectProjectMembers(DEFAULT_PROJECT_ID);
        if (members.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = members.stream().map(PmProjectMember::getUserId).distinct().toList();
        Map<Long, SysUser> userMap =
                sysUserMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return members.stream()
                .map(
                        member -> {
                            PmProjectMemberVO vo = new PmProjectMemberVO();
                            BeanUtils.copyProperties(member, vo);
                            SysUser user = userMap.get(member.getUserId());
                            vo.setUserName(user != null ? user.getNickname() : null);
                            return vo;
                        })
                .toList();
    }

    private PmProjectMember findDefaultMember(String duty, String sectionCode) {
        return baseMapper.selectDefaultProjectMember(DEFAULT_PROJECT_ID, duty, sectionCode);
    }

    private void requireAssignRole() {
        if (!SecurityUtil.hasRole("ADMIN") && !SecurityUtil.hasRole("FULL_EDITOR")) {
            throw new BizException(403, "仅超级管理员或全板块编辑员可分派素材负责人");
        }
    }

    @Override
    public AiStatsVO stats() {
        AiStatsVO vo = new AiStatsVO();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime weekStart = todayStart.minusDays(7);
        LocalDateTime monthStart = todayStart.minusDays(30);

        vo.setTodayCount(baseMapper.countCollectedSince(todayStart));
        vo.setWeekCount(baseMapper.countCollectedSince(weekStart));
        vo.setMonthCount(baseMapper.countCollectedSince(monthStart));
        vo.setPendingCount(baseMapper.countByStatus(AiMaterial.STATUS_PENDING));
        vo.setAdoptedCount(baseMapper.countByStatus(AiMaterial.STATUS_ADOPTED));
        vo.setDiscardedCount(baseMapper.countByStatus(AiMaterial.STATUS_DISCARDED));

        List<Map<String, Object>> rows = baseMapper.selectSectionCounts();
        List<String> codes = rows.stream().map(r -> (String) r.get("sectionCode")).toList();
        // 批量查板块名称, 供统计结果展示
        Map<String, SecSection> sectionMap =
                codes.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : baseMapper.selectSectionsByCodes(codes).stream()
                                .collect(
                                        Collectors.toMap(SecSection::getCode, Function.identity()));
        vo.setBySection(
                rows.stream()
                        .map(
                                row -> {
                                    AiStatsVO.SectionCount sc = new AiStatsVO.SectionCount();
                                    String code = (String) row.get("sectionCode");
                                    sc.setSectionCode(code);
                                    SecSection section = sectionMap.get(code);
                                    sc.setSectionName(section != null ? section.getName() : null);
                                    sc.setCount(((Number) row.get("count")).longValue());
                                    return sc;
                                })
                        .toList());
        return vo;
    }
}
