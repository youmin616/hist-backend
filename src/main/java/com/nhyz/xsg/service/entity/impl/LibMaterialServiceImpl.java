package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.CategoryCountVO;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.LibMaterialService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 资料库素材实现: 人工上传与 AI 采集共表(source_type 区分), 人工通道固定来源为"人工上传"且不允许改来源类型; 查询时回填文件 URL。 */
@Service
@RequiredArgsConstructor
public class LibMaterialServiceImpl extends ServiceImpl<LibMaterialMapper, LibMaterial>
        implements LibMaterialService {

    private static final java.util.Set<String> CATEGORIES =
            java.util.Set.of(
                    "图片", "视频", "文档", "荣誉", "人物", "活动", "大事记", "案例", "校庆", "设计参考", "文案参考", "布局参考",
                    "功能参考");
    private static final java.util.Set<String> ANNIVERSARY_TYPES =
            java.util.Set.of("VIDEO", "DOC", "GUEST", "ACTIVITY", "RETURN");

    private final SysFileMapper sysFileMapper;
    private final com.nhyz.xsg.service.business.FileStandardizationService standardizationService;

    @Override
    public Page<LibMaterialVO> pageQuery(
            long current,
            long size,
            String category,
            String title,
            String year,
            String sourceType,
            String anniversaryType,
            String source,
            String layoutStyle,
            String highlights) {
        Page<LibMaterial> page =
                baseMapper.selectPageByCondition(
                        new Page<>(current, size),
                        category,
                        title,
                        year,
                        sourceType,
                        anniversaryType,
                        source,
                        layoutStyle,
                        highlights);

        List<LibMaterial> records = page.getRecords();
        // 批量查文件记录再按 id 建索引回填 URL, 避免 N+1
        List<Long> fileIds =
                records.stream()
                        .map(LibMaterial::getFileId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> fileMap =
                fileIds.isEmpty()
                        ? Map.of()
                        : sysFileMapper.selectBatchIds(fileIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));

        Page<LibMaterialVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                m -> {
                                    LibMaterialVO vo = new LibMaterialVO();
                                    BeanUtils.copyProperties(m, vo);
                                    SysFile file =
                                            m.getFileId() == null
                                                    ? null
                                                    : fileMap.get(m.getFileId());
                                    vo.setFileUrl(file != null ? file.getFileUrl() : null);
                                    vo.setCloudStatus(file != null ? file.getCloudStatus() : null);
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public LibMaterialVO detail(Long id) {
        LibMaterial material = baseMapper.selectById(id);
        if (material == null) {
            throw new BizException("资料不存在");
        }
        LibMaterialVO vo = new LibMaterialVO();
        BeanUtils.copyProperties(material, vo);
        if (material.getFileId() != null) {
            SysFile file = sysFileMapper.selectById(material.getFileId());
            if (file != null) {
                vo.setFileUrl(file.getFileUrl());
                vo.setCloudStatus(file.getCloudStatus());
            }
        }
        return vo;
    }

    @Override
    public List<CategoryCountVO> categories() {
        List<Map<String, Object>> rows = baseMapper.selectCategoryCounts();
        return rows.stream()
                .map(
                        row -> {
                            CategoryCountVO vo = new CategoryCountVO();
                            vo.setCategory((String) row.get("category"));
                            vo.setCount(((Number) row.get("count")).longValue());
                            return vo;
                        })
                .toList();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void createMaterial(LibMaterial material) {
        if (!com.nhyz.xsg.security.SecurityUtil.canEditLibrary()) {
            throw new BizException(403, "无资料库编辑权限");
        }
        validateMaterial(material);
        standardizationService.validate(material.getFileId(), material.getCategory());
        material.setId(null);
        material.setSourceType("人工上传");
        if (!StringUtils.hasText(material.getStatus())) {
            material.setStatus("ENABLED");
        }
        save(material);
        standardizationService.standardize(
                material.getFileId(), material.getCategory(), material.getYear(), material.getId());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void updateMaterial(LibMaterial material) {
        if (!com.nhyz.xsg.security.SecurityUtil.canEditLibrary()) {
            throw new BizException(403, "无资料库编辑权限");
        }
        if (material.getId() == null) {
            throw new BizException("资料ID不能为空");
        }
        LibMaterial exist = getById(material.getId());
        if (exist == null) {
            throw new BizException("资料不存在");
        }
        String category =
                StringUtils.hasText(material.getCategory())
                        ? material.getCategory()
                        : exist.getCategory();
        String year = material.getYear() != null ? material.getYear() : exist.getYear();
        if ("校庆".equals(category) && !StringUtils.hasText(material.getAnniversaryType())) {
            material.setAnniversaryType(exist.getAnniversaryType());
        }
        material.setCategory(category);
        validateMaterial(material);
        standardizationService.validate(material.getFileId(), category);
        // 不允许通过编辑修改来源类型。
        material.setSourceType(null);
        updateById(material);
        standardizationService.standardize(material.getFileId(), category, year, material.getId());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void changeCategory(List<Long> ids, String category) {
        if (!com.nhyz.xsg.security.SecurityUtil.canEditLibrary()) {
            throw new BizException(403, "无资料库编辑权限");
        }
        if (!CATEGORIES.contains(category)) {
            throw new BizException("未知资料分类: " + category);
        }
        List<LibMaterial> materials = listByIds(ids);
        for (LibMaterial material : materials) {
            if ("校庆".equals(category)
                    && !ANNIVERSARY_TYPES.contains(material.getAnniversaryType())) {
                throw new BizException("资料「" + material.getTitle() + "」缺少校庆资料类型，请单独编辑后再归类");
            }
            standardizationService.validate(material.getFileId(), category);
        }
        for (LibMaterial material : materials) {
            material.setCategory(category);
            updateById(material);
            standardizationService.standardize(
                    material.getFileId(), category, material.getYear(), material.getId());
        }
    }

    /** 校验分类与校庆结构化类型，所有人工入库入口使用同一规则。 */
    private void validateMaterial(LibMaterial material) {
        if (!StringUtils.hasText(material.getCategory())
                || !StringUtils.hasText(material.getTitle())) {
            throw new BizException("分类和标题不能为空");
        }
        if (!CATEGORIES.contains(material.getCategory())) {
            throw new BizException("未知资料分类: " + material.getCategory());
        }
        if ("校庆".equals(material.getCategory())
                && !ANNIVERSARY_TYPES.contains(material.getAnniversaryType())) {
            throw new BizException("校庆资料必须选择影像、文稿、嘉宾、活动或校友返校类型");
        }
        if (!"校庆".equals(material.getCategory())) {
            material.setAnniversaryType(null);
        }
    }

    @Override
    public void deleteMaterial(Long id) {
        if (!com.nhyz.xsg.security.SecurityUtil.canEditLibrary()) {
            throw new BizException(403, "无资料库编辑权限");
        }
        LibMaterial exist = getById(id);
        if (exist == null) {
            throw new BizException("资料不存在");
        }
        removeById(id);
    }
}
