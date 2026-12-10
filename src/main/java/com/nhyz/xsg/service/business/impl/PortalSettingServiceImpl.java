package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.SettingUpdateDTO;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.po.VisitLog;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.entity.vo.PortalOverviewVO;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PortalSettingMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.VisitLogMapper;
import com.nhyz.xsg.service.business.PortalSettingService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 门户设置服务实现
 *
 * <p>负责站点配置维护、门户总览数据聚合(统计+最新/置顶内容)、公开资料库分页 以及访问日志记录(recordVisit 静默失败, 不影响前台访问)
 */
@Service
@RequiredArgsConstructor
public class PortalSettingServiceImpl extends ServiceImpl<PortalSettingMapper, PortalSetting>
        implements PortalSettingService {

    private final VisitLogMapper visitLogMapper;
    private final SecContentMapper contentMapper;
    private final SecSectionMapper sectionMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final ColSubmissionMapper submissionMapper;
    private final SysFileMapper sysFileMapper;

    @Override
    public List<PortalSetting> listAll() {
        return baseMapper.selectAllOrderById();
    }

    @Override
    public void updateSetting(SettingUpdateDTO dto) {
        PortalSetting exist = baseMapper.selectBySettingKey(dto.getSettingKey());
        // upsert: 已存在更新, 不存在插入(支持版式等新增自定义配置项)
        if (exist == null) {
            PortalSetting setting = new PortalSetting();
            setting.setSettingKey(dto.getSettingKey());
            setting.setSettingValue(dto.getSettingValue());
            setting.setRemark("自定义配置");
            save(setting);
            return;
        }
        exist.setSettingValue(dto.getSettingValue());
        updateById(exist);
    }

    @Override
    public Map<String, String> publicConfig() {
        Map<String, String> config = new HashMap<>();
        for (PortalSetting setting : listAll()) {
            config.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return config;
    }

    @Override
    public PortalOverviewVO overview() {
        PortalOverviewVO vo = new PortalOverviewVO();

        vo.setContentCount(contentMapper.countPublished());
        vo.setMaterialCount(libMaterialMapper.selectCount(null));
        vo.setVisitCount(visitLogMapper.selectCount(null));

        // 捐赠人数: 审核通过且非匿名, 按姓名去重
        vo.setDonorCount(submissionMapper.countDonors());

        // 板块映射
        Map<Long, SecSection> sectionMap =
                sectionMapper.selectList(null).stream()
                        .collect(Collectors.toMap(SecSection::getId, Function.identity()));

        // 最新发布 6 条
        List<SecContent> latest = contentMapper.selectLatestPublished(6);
        vo.setLatest(
                latest.stream()
                        .map(
                                c -> {
                                    PortalOverviewVO.LatestItem item =
                                            new PortalOverviewVO.LatestItem();
                                    item.setId(c.getId());
                                    SecSection section = sectionMap.get(c.getSectionId());
                                    if (section != null) {
                                        item.setSectionCode(section.getCode());
                                        item.setSectionName(section.getName());
                                    }
                                    item.setTitle(c.getTitle());
                                    item.setPublishTime(c.getPublishTime());
                                    return item;
                                })
                        .toList());

        // 置顶 5 条(含封面 URL, 批量取封面文件)
        List<SecContent> tops = contentMapper.selectTopPublished(5);
        List<Long> coverIds =
                tops.stream()
                        .map(SecContent::getCoverFileId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> coverMap =
                coverIds.isEmpty()
                        ? Map.of()
                        : sysFileMapper.selectBatchIds(coverIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));
        vo.setTops(
                tops.stream()
                        .map(
                                c -> {
                                    PortalOverviewVO.TopItem item = new PortalOverviewVO.TopItem();
                                    item.setId(c.getId());
                                    SecSection section = sectionMap.get(c.getSectionId());
                                    item.setSectionCode(section != null ? section.getCode() : null);
                                    item.setTitle(c.getTitle());
                                    SysFile cover =
                                            c.getCoverFileId() == null
                                                    ? null
                                                    : coverMap.get(c.getCoverFileId());
                                    item.setCoverUrl(cover != null ? cover.getFileUrl() : null);
                                    item.setPublishTime(c.getPublishTime());
                                    return item;
                                })
                        .toList());
        return vo;
    }

    @Override
    public Page<LibMaterialVO> publicMaterialPage(
            long current, long size, String category, String title) {
        Page<LibMaterial> page =
                libMaterialMapper.selectPageByCondition(
                        new Page<>(current, size),
                        category,
                        title,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null);
        List<LibMaterial> records = page.getRecords();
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
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public void recordVisit(String page, String sectionCode, String ip, String userAgent) {
        // 访问日志是旁路数据: 字段截断防超长, 任何异常都吞掉, 绝不影响前台访问
        try {
            VisitLog visitLog = new VisitLog();
            visitLog.setPage(StringUtils.hasText(page) ? truncate(page, 128) : "/");
            visitLog.setSectionCode(truncate(sectionCode, 64));
            visitLog.setIp(truncate(ip, 64));
            visitLog.setUserAgent(truncate(userAgent, 500));
            visitLog.setVisitDate(LocalDate.now());
            visitLogMapper.insert(visitLog);
        } catch (Exception e) {
            // 静默失败, 不影响前台
        }
    }

    /** 截断到指定长度(null 原样返回) */
    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }

    @Override
    public Map<String, Object> searchAll(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Map.of("contents", List.of(), "materials", List.of());
        }
        // 已发布内容: 标题/正文模糊匹配, 最多 20 条
        List<SecContent> contents = contentMapper.selectPublishedByKeyword(keyword, 20);
        Map<Long, SecSection> sectionMap =
                sectionMapper.selectList(null).stream()
                        .collect(Collectors.toMap(SecSection::getId, s -> s));
        List<Map<String, Object>> contentList =
                contents.stream()
                        .map(
                                c -> {
                                    SecSection section = sectionMap.get(c.getSectionId());
                                    return Map.<String, Object>of(
                                            "id", c.getId(),
                                            "title", c.getTitle(),
                                            "sectionCode", section != null ? section.getCode() : "",
                                            "sectionName", section != null ? section.getName() : "",
                                            "publishTime",
                                                    c.getPublishTime() == null
                                                            ? ""
                                                            : c.getPublishTime().toString());
                                })
                        .toList();
        // 资料库: 标题/描述模糊匹配, 最多 20 条
        List<LibMaterial> materials = libMaterialMapper.selectByKeyword(keyword, 20);
        List<Map<String, Object>> materialList =
                materials.stream()
                        .map(
                                m ->
                                        Map.<String, Object>of(
                                                "id", m.getId(),
                                                "title", m.getTitle(),
                                                "category", m.getCategory(),
                                                "year", m.getYear() == null ? "" : m.getYear()))
                        .toList();
        return Map.of("contents", contentList, "materials", materialList);
    }
}
