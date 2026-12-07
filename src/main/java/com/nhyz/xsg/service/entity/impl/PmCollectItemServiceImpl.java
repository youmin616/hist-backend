package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.CollectItemVO;
import com.nhyz.xsg.entity.vo.CollectStatsVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.PmCollectItemService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 收资清单实现: 按板块维护收资项并聚合缺项统计 */
@Service
@RequiredArgsConstructor
public class PmCollectItemServiceImpl extends ServiceImpl<PmCollectItemMapper, PmCollectItem>
        implements PmCollectItemService {

    private final SecSectionMapper sectionMapper;
    private final LibMaterialMapper materialMapper;
    private final SysFileMapper sysFileMapper;
    private final SecContentMapper contentMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public List<CollectItemVO> listItems(Long projectId, String sectionCode, String status) {
        if (projectId == null) {
            throw new BizException("项目ID不能为空");
        }
        // 收资清单属于内容管理，不使用项目成员鉴权；仅按板块编辑角色限制范围。
        boolean unrestricted =
                com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")
                        || com.nhyz.xsg.security.SecurityUtil.hasRole("FULL_EDITOR");
        boolean editor = com.nhyz.xsg.security.SecurityUtil.hasRole("SECTION_EDITOR");
        if (!unrestricted && !editor) {
            return List.of();
        }
        List<String> allowed =
                unrestricted ? List.of() : com.nhyz.xsg.security.SecurityUtil.getSections();
        if (!unrestricted
                && (allowed.isEmpty()
                        || StringUtils.hasText(sectionCode) && !allowed.contains(sectionCode))) {
            return List.of();
        }
        List<PmCollectItem> items = baseMapper.selectItems(projectId, sectionCode, status, allowed);
        Map<String, SecSection> sectionMap = sectionMap();

        List<Long> materialIds =
                items.stream()
                        .map(PmCollectItem::getMaterialId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, LibMaterial> materialMap =
                materialIds.isEmpty()
                        ? Map.of()
                        : materialMapper.selectBatchIds(materialIds).stream()
                                .collect(Collectors.toMap(LibMaterial::getId, Function.identity()));
        List<Long> fileIds =
                materialMap.values().stream()
                        .map(LibMaterial::getFileId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> fileMap =
                fileIds.isEmpty()
                        ? Map.of()
                        : sysFileMapper.selectBatchIds(fileIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));

        // 现有内容表没有资料外键，沿用“资料转内容”产生的同板块、同标题关系。
        // 只回填实际查到的内容状态；没有匹配时保留为空，不把资料状态伪装成内容审核状态。
        List<Long> sectionIds =
                items.stream()
                        .map(item -> sectionMap.get(item.getSectionCode()))
                        .filter(Objects::nonNull)
                        .map(SecSection::getId)
                        .distinct()
                        .toList();
        List<String> materialTitles =
                materialMap.values().stream()
                        .map(LibMaterial::getTitle)
                        .filter(StringUtils::hasText)
                        .distinct()
                        .toList();
        Map<String, SecContent> contentMap = new java.util.HashMap<>();
        if (!sectionIds.isEmpty() && !materialTitles.isEmpty()) {
            List<SecContent> contents =
                    contentMapper.selectBySectionIdsAndTitles(sectionIds, materialTitles);
            for (SecContent content : contents) {
                contentMap.putIfAbsent(
                        contentKey(content.getSectionId(), content.getTitle()), content);
            }
        }

        return items.stream()
                .map(
                        item -> {
                            CollectItemVO vo = new CollectItemVO();
                            BeanUtils.copyProperties(item, vo);
                            SecSection section = sectionMap.get(item.getSectionCode());
                            vo.setSectionName(section != null ? section.getName() : null);
                            LibMaterial material =
                                    item.getMaterialId() == null
                                            ? null
                                            : materialMap.get(item.getMaterialId());
                            if (material != null) {
                                vo.setMaterialTitle(material.getTitle());
                                vo.setMaterialStatus(material.getStatus());
                                SysFile file =
                                        material.getFileId() == null
                                                ? null
                                                : fileMap.get(material.getFileId());
                                vo.setFileUrl(file != null ? file.getFileUrl() : null);
                                if (section != null) {
                                    SecContent content =
                                            contentMap.get(
                                                    contentKey(
                                                            section.getId(), material.getTitle()));
                                    if (content != null) {
                                        vo.setContentId(content.getId());
                                        vo.setContentStatus(content.getStatus());
                                    }
                                }
                            }
                            return vo;
                        })
                .toList();
    }

    @Override
    public void createItem(PmCollectItem item) {
        if (item.getProjectId() == null || !StringUtils.hasText(item.getItemName())) {
            throw new BizException("项目ID和收资项名称不能为空");
        }
        requireSectionEdit(item.getSectionCode());
        item.setId(null);
        if (item.getRequired() == null) {
            item.setRequired(1);
        }
        if (item.getMaterialId() != null) {
            requireMaterial(item.getMaterialId());
            item.setStatus(PmCollectItem.STATUS_COLLECTED);
        } else {
            item.setStatus(PmCollectItem.STATUS_MISSING);
        }
        save(item);
    }

    @Override
    public void updateItem(Long id, PmCollectItem item) {
        PmCollectItem exist = getById(id);
        if (exist == null) {
            throw new BizException("收资项不存在");
        }
        requireSectionEdit(exist.getSectionCode());
        if (StringUtils.hasText(item.getSectionCode())
                && !item.getSectionCode().equals(exist.getSectionCode())) {
            requireSectionEdit(item.getSectionCode());
        }
        if (item.getMaterialId() != null) {
            requireMaterial(item.getMaterialId());
            item.setStatus(PmCollectItem.STATUS_COLLECTED);
        }
        boolean clearMaterial =
                item.getMaterialId() == null
                        && PmCollectItem.STATUS_MISSING.equals(item.getStatus());
        item.setId(id);
        item.setProjectId(null);
        updateById(item);
        if (clearMaterial) {
            baseMapper.clearMaterial(id, PmCollectItem.STATUS_MISSING);
        }
    }

    @Override
    public void deleteItem(Long id) {
        PmCollectItem item = getById(id);
        if (item == null) {
            throw new BizException("收资项不存在");
        }
        requireSectionEdit(item.getSectionCode());
        removeById(id);
    }

    private String contentKey(Long sectionId, String title) {
        return sectionId + "\n" + title;
    }

    private void requireMaterial(Long materialId) {
        if (materialMapper.selectById(materialId) == null) {
            throw new BizException("关联资料不存在或已删除");
        }
    }

    /** 收资清单的新增、修改和删除必须校验对应板块的编辑权限。 */
    private void requireSectionEdit(String sectionCode) {
        if (!StringUtils.hasText(sectionCode)) {
            throw new BizException("所属板块不能为空");
        }
        if (!com.nhyz.xsg.security.SecurityUtil.canEditContent(sectionCode)) {
            throw new BizException(403, "无该板块收资清单管理权限");
        }
    }

    @Override
    public List<CollectStatsVO> stats(Long projectId) {
        if (projectId == null) {
            throw new BizException("项目ID不能为空");
        }
        // 按板块+状态分组计数后在内存聚合为 total/collected/missing
        List<String> allowed = com.nhyz.xsg.security.SecurityUtil.getSections();
        List<Map<String, Object>> rows = baseMapper.selectStats(projectId, allowed);
        Map<String, SecSection> sectionMap = sectionMap();
        Map<String, CollectStatsVO> result = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String code = (String) row.get("sectionCode");
            CollectStatsVO vo =
                    result.computeIfAbsent(
                            code,
                            k -> {
                                CollectStatsVO v = new CollectStatsVO();
                                v.setSectionCode(code);
                                SecSection section = sectionMap.get(code);
                                v.setSectionName(section != null ? section.getName() : code);
                                v.setTotal(0L);
                                v.setCollected(0L);
                                v.setMissing(0L);
                                return v;
                            });
            long cnt = ((Number) row.get("cnt")).longValue();
            vo.setTotal(vo.getTotal() + cnt);
            if (PmCollectItem.STATUS_COLLECTED.equals(row.get("status"))) {
                vo.setCollected(vo.getCollected() + cnt);
            } else {
                vo.setMissing(vo.getMissing() + cnt);
            }
        }
        return List.copyOf(result.values());
    }

    /** 板块编码映射；大事记使用独立时间轴展示，因此仅作为收资虚拟板块，不新增门户导航。 */
    private Map<String, SecSection> sectionMap() {
        Map<String, SecSection> result =
                sectionMapper.selectList(null).stream()
                        .collect(Collectors.toMap(SecSection::getCode, Function.identity()));
        if (!result.containsKey("EVENT")) {
            SecSection event = new SecSection();
            event.setCode("EVENT");
            event.setName("大事记");
            result.put("EVENT", event);
        }
        return result;
    }
}
