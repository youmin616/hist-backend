package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.dto.MaterialAuditDTO;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.service.entity.AiMaterialService;
import com.nhyz.xsg.entity.vo.AiMaterialVO;
import com.nhyz.xsg.entity.vo.AiStatsVO;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecContentVersion;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecContentVersionMapper;
import com.nhyz.xsg.security.SecurityUtil;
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

/**
 * AI 采集素材实现: 素材审核(ADOPT 同步入资料库)、转板块内容草稿、采集量统计。
 * 板块编码 → 资料库分类由 SECTION_CATEGORY_MAP 固定映射。
 */
@Service
@RequiredArgsConstructor
public class AiMaterialServiceImpl extends ServiceImpl<AiMaterialMapper, AiMaterial>
        implements AiMaterialService {

    /** 板块 → 资料库分类映射 */
    private static final Map<String, String> SECTION_CATEGORY_MAP = Map.of(
            "HISTORY", "大事记",
            "TEACHER", "人物",
            "MORAL", "活动",
            "ACHIEVEMENT", "荣誉",
            "CULTURE", "活动",
            "ALUMNI", "人物",
            "FUTURE", "文档");

    private final SecSectionMapper sectionMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final SecContentMapper contentMapper;
    private final SecContentVersionMapper contentVersionMapper;

    @Override
    public Page<AiMaterialVO> pageQuery(long current, long size, String sectionCode, String status, String title) {
        Page<AiMaterial> page = page(new Page<>(current, size), new LambdaQueryWrapper<AiMaterial>()
                .eq(StringUtils.hasText(sectionCode), AiMaterial::getSectionCode, sectionCode)
                .eq(StringUtils.hasText(status), AiMaterial::getStatus, status)
                .like(StringUtils.hasText(title), AiMaterial::getTitle, title)
                .orderByDesc(AiMaterial::getId));

        List<AiMaterial> records = page.getRecords();
        // 批量查板块再按 code 建索引回填板块名称, 避免 N+1
        List<String> codes = records.stream().map(AiMaterial::getSectionCode).distinct().toList();
        Map<String, SecSection> sectionMap = codes.isEmpty() ? Map.of()
                : sectionMapper.selectList(new LambdaQueryWrapper<SecSection>().in(SecSection::getCode, codes))
                        .stream().collect(Collectors.toMap(SecSection::getCode, Function.identity()));

        Page<AiMaterialVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(records.stream().map(m -> {
            AiMaterialVO vo = new AiMaterialVO();
            BeanUtils.copyProperties(m, vo);
            SecSection section = sectionMap.get(m.getSectionCode());
            vo.setSectionName(section != null ? section.getName() : null);
            return vo;
        }).toList());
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
            // 同步写入资料库: 分类按板块映射, 未配置的板块兜底为"文档"
            LibMaterial lib = new LibMaterial();
            lib.setCategory(SECTION_CATEGORY_MAP.getOrDefault(material.getSectionCode(), "文档"));
            lib.setTitle(material.getTitle());
            lib.setDescription(material.getSummary());
            lib.setTags(material.getAiTags());
            lib.setSource(material.getSourceName());
            lib.setSourceType("AI采集");
            lib.setStatus("ENABLED");
            libMaterialMapper.insert(lib);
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
        SecSection section = sectionMapper.selectOne(
                new LambdaQueryWrapper<SecSection>().eq(SecSection::getCode, material.getSectionCode()));
        if (section == null) {
            throw new BizException("素材所属板块不存在: " + material.getSectionCode());
        }
        // 插入板块内容草稿
        SecContent content = new SecContent();
        content.setSectionId(section.getId());
        content.setTitle(material.getTitle());
        content.setContent(StringUtils.hasText(material.getContent())
                ? material.getContent() : material.getSummary());
        content.setContentType("ARTICLE");
        content.setIsTop(0);
        content.setStatus(SecContent.STATUS_DRAFT);
        content.setCreatorId(SecurityUtil.getUserId());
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
        // PENDING 顺带置 ADOPTED
        if (AiMaterial.STATUS_PENDING.equals(material.getStatus())) {
            material.setStatus(AiMaterial.STATUS_ADOPTED);
            updateById(material);
        }
        return content.getId();
    }

    @Override
    public AiStatsVO stats() {
        AiStatsVO vo = new AiStatsVO();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime weekStart = todayStart.minusDays(7);
        LocalDateTime monthStart = todayStart.minusDays(30);

        vo.setTodayCount(count(new LambdaQueryWrapper<AiMaterial>()
                .ge(AiMaterial::getCollectedAt, todayStart)));
        vo.setWeekCount(count(new LambdaQueryWrapper<AiMaterial>()
                .ge(AiMaterial::getCollectedAt, weekStart)));
        vo.setMonthCount(count(new LambdaQueryWrapper<AiMaterial>()
                .ge(AiMaterial::getCollectedAt, monthStart)));
        vo.setPendingCount(count(new LambdaQueryWrapper<AiMaterial>()
                .eq(AiMaterial::getStatus, AiMaterial.STATUS_PENDING)));
        vo.setAdoptedCount(count(new LambdaQueryWrapper<AiMaterial>()
                .eq(AiMaterial::getStatus, AiMaterial.STATUS_ADOPTED)));
        vo.setDiscardedCount(count(new LambdaQueryWrapper<AiMaterial>()
                .eq(AiMaterial::getStatus, AiMaterial.STATUS_DISCARDED)));

        List<Map<String, Object>> rows = baseMapper.selectMaps(new QueryWrapper<AiMaterial>()
                .select("section_code AS sectionCode", "COUNT(*) AS count")
                .groupBy("section_code")
                .orderByDesc("count"));
        List<String> codes = rows.stream().map(r -> (String) r.get("sectionCode")).toList();
        // 批量查板块名称, 供统计结果展示
        Map<String, SecSection> sectionMap = codes.isEmpty() ? Map.of()
                : sectionMapper.selectList(new LambdaQueryWrapper<SecSection>().in(SecSection::getCode, codes))
                        .stream().collect(Collectors.toMap(SecSection::getCode, Function.identity()));
        vo.setBySection(rows.stream().map(row -> {
            AiStatsVO.SectionCount sc = new AiStatsVO.SectionCount();
            String code = (String) row.get("sectionCode");
            sc.setSectionCode(code);
            SecSection section = sectionMap.get(code);
            sc.setSectionName(section != null ? section.getName() : null);
            sc.setCount(((Number) row.get("count")).longValue());
            return sc;
        }).toList());
        return vo;
    }
}
