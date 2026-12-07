package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.mapper.PortalSettingMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.service.business.IotService;
import com.nhyz.xsg.service.business.SecSectionService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 智慧终端数据服务实现。 */
@Service
@RequiredArgsConstructor
public class IotServiceImpl implements IotService {

    private final SecSectionService sectionService;
    private final SecContentMapper contentMapper;
    private final PortalSettingMapper settingMapper;

    @Override
    public List<Map<String, Object>> sectionMaps() {
        return sectionService.listEnabled().stream()
                .map(
                        s -> {
                            Map<String, Object> item = new LinkedHashMap<String, Object>();
                            item.put("code", s.getCode());
                            item.put("name", s.getName());
                            item.put("intro", s.getName());
                            item.put("icon", s.getIcon());
                            item.put("contentUrl", "/section/" + s.getCode());
                            return item;
                        })
                .toList();
    }

    @Override
    public List<Map<String, Object>> latestContents(int limit) {
        return contentMapper.selectLatestPublished(limit).stream()
                .map(
                        c -> {
                            Map<String, Object> item = new LinkedHashMap<String, Object>();
                            item.put("id", c.getId());
                            item.put("title", c.getTitle());
                            item.put("sectionId", c.getSectionId());
                            item.put("publishTime", c.getPublishTime());
                            item.put("detailUrl", "/content/" + c.getId());
                            item.put("panoramaUrl", null);
                            return item;
                        })
                .toList();
    }

    @Override
    public Map<String, String> settings() {
        return settingMapper.selectAllOrderById().stream()
                .collect(
                        Collectors.toMap(
                                PortalSetting::getSettingKey,
                                PortalSetting::getSettingValue,
                                (a, b) -> b,
                                LinkedHashMap::new));
    }
}
