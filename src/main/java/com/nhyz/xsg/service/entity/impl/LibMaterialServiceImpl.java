package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.service.entity.LibMaterialService;
import com.nhyz.xsg.entity.vo.CategoryCountVO;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.mapper.SysFileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 资料库素材实现: 人工上传与 AI 采集共表(source_type 区分),
 * 人工通道固定来源为"人工上传"且不允许改来源类型; 查询时回填文件 URL。
 */
@Service
@RequiredArgsConstructor
public class LibMaterialServiceImpl extends ServiceImpl<LibMaterialMapper, LibMaterial>
        implements LibMaterialService {

    private final SysFileMapper sysFileMapper;

    @Override
    public Page<LibMaterialVO> pageQuery(long current, long size, String category, String title,
                                         String year, String sourceType) {
        Page<LibMaterial> page = page(new Page<>(current, size), new LambdaQueryWrapper<LibMaterial>()
                .eq(StringUtils.hasText(category), LibMaterial::getCategory, category)
                .like(StringUtils.hasText(title), LibMaterial::getTitle, title)
                .eq(StringUtils.hasText(year), LibMaterial::getYear, year)
                .eq(StringUtils.hasText(sourceType), LibMaterial::getSourceType, sourceType)
                .orderByDesc(LibMaterial::getId));

        List<LibMaterial> records = page.getRecords();
        // 批量查文件记录再按 id 建索引回填 URL, 避免 N+1
        List<Long> fileIds = records.stream().map(LibMaterial::getFileId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, SysFile> fileMap = fileIds.isEmpty() ? Map.of()
                : sysFileMapper.selectBatchIds(fileIds).stream()
                        .collect(Collectors.toMap(SysFile::getId, Function.identity()));

        Page<LibMaterialVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(records.stream().map(m -> {
            LibMaterialVO vo = new LibMaterialVO();
            BeanUtils.copyProperties(m, vo);
            SysFile file = m.getFileId() == null ? null : fileMap.get(m.getFileId());
            vo.setFileUrl(file != null ? file.getFileUrl() : null);
            return vo;
        }).toList());
        return voPage;
    }

    @Override
    public List<CategoryCountVO> categories() {
        List<Map<String, Object>> rows = baseMapper.selectMaps(new QueryWrapper<LibMaterial>()
                .select("category AS category", "COUNT(*) AS count")
                .groupBy("category")
                .orderByDesc("count"));
        return rows.stream().map(row -> {
            CategoryCountVO vo = new CategoryCountVO();
            vo.setCategory((String) row.get("category"));
            vo.setCount(((Number) row.get("count")).longValue());
            return vo;
        }).toList();
    }

    @Override
    public void createMaterial(LibMaterial material) {
        if (!StringUtils.hasText(material.getCategory()) || !StringUtils.hasText(material.getTitle())) {
            throw new BizException("分类和标题不能为空");
        }
        material.setId(null);
        material.setSourceType("人工上传");
        if (!StringUtils.hasText(material.getStatus())) {
            material.setStatus("ENABLED");
        }
        save(material);
    }

    @Override
    public void updateMaterial(LibMaterial material) {
        if (material.getId() == null) {
            throw new BizException("资料ID不能为空");
        }
        LibMaterial exist = getById(material.getId());
        if (exist == null) {
            throw new BizException("资料不存在");
        }
        // 不允许改来源类型
        material.setSourceType(null);
        updateById(material);
    }

    @Override
    public void deleteMaterial(Long id) {
        LibMaterial exist = getById(id);
        if (exist == null) {
            throw new BizException("资料不存在");
        }
        removeById(id);
    }
}
