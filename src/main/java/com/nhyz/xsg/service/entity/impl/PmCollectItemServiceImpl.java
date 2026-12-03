package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.vo.CollectItemVO;
import com.nhyz.xsg.entity.vo.CollectStatsVO;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.service.entity.PmCollectItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 收资清单实现: 按板块维护收资项并聚合缺项统计
 */
@Service
@RequiredArgsConstructor
public class PmCollectItemServiceImpl extends ServiceImpl<PmCollectItemMapper, PmCollectItem>
        implements PmCollectItemService {

    private final SecSectionMapper sectionMapper;

    @Override
    public List<CollectItemVO> listItems(Long projectId, String sectionCode, String status) {
        List<PmCollectItem> items = list(new LambdaQueryWrapper<PmCollectItem>()
                .eq(PmCollectItem::getProjectId, projectId)
                .eq(StringUtils.hasText(sectionCode), PmCollectItem::getSectionCode, sectionCode)
                .eq(StringUtils.hasText(status), PmCollectItem::getStatus, status)
                .orderByAsc(PmCollectItem::getSectionCode)
                .orderByAsc(PmCollectItem::getId));
        Map<String, SecSection> sectionMap = sectionMap();
        return items.stream().map(item -> {
            CollectItemVO vo = new CollectItemVO();
            BeanUtils.copyProperties(item, vo);
            SecSection section = sectionMap.get(item.getSectionCode());
            vo.setSectionName(section != null ? section.getName() : null);
            return vo;
        }).toList();
    }

    @Override
    public void createItem(PmCollectItem item) {
        if (item.getProjectId() == null || !StringUtils.hasText(item.getItemName())) {
            throw new BizException("项目ID和收资项名称不能为空");
        }
        item.setId(null);
        if (item.getRequired() == null) {
            item.setRequired(1);
        }
        item.setStatus(PmCollectItem.STATUS_MISSING);
        save(item);
    }

    @Override
    public void updateItem(Long id, PmCollectItem item) {
        PmCollectItem exist = getById(id);
        if (exist == null) {
            throw new BizException("收资项不存在");
        }
        item.setId(id);
        item.setProjectId(null);
        updateById(item);
    }

    @Override
    public void deleteItem(Long id) {
        if (getById(id) == null) {
            throw new BizException("收资项不存在");
        }
        removeById(id);
    }

    @Override
    public List<CollectStatsVO> stats(Long projectId) {
        // 按板块+状态分组计数后在内存聚合为 total/collected/missing
        List<Map<String, Object>> rows = baseMapper.selectMaps(new QueryWrapper<PmCollectItem>()
                .select("section_code AS sectionCode", "status AS status", "COUNT(*) AS cnt")
                .eq("project_id", projectId)
                .groupBy("section_code", "status"));
        Map<String, SecSection> sectionMap = sectionMap();
        Map<String, CollectStatsVO> result = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String code = (String) row.get("sectionCode");
            CollectStatsVO vo = result.computeIfAbsent(code, k -> {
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

    /** 板块编码→板块实体映射(板块量小, 全量加载即可) */
    private Map<String, SecSection> sectionMap() {
        return sectionMapper.selectList(null).stream()
                .collect(Collectors.toMap(SecSection::getCode, Function.identity()));
    }
}
