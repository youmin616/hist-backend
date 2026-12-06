package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.PortalSettingMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 智慧终端数据接口。
 * 当前以 simulated=true 明确标识模拟模式，但返回的板块与内容均来自真实业务数据库；
 * 后续连接触控屏、LED、智慧展厅或 VR 厂商时，无需改动后台内容维护流程。
 */
@RestController
@RequestMapping("/open/iot")
@RequiredArgsConstructor
public class IotController {

    private final SecSectionMapper sectionMapper;
    private final SecContentMapper contentMapper;
    private final PortalSettingMapper settingMapper;

    /** 终端能力清单与调用方式，便于管理端自检和硬件厂商对接。 */
    @GetMapping("/capabilities")
    public R<Map<String, Object>> capabilities() {
        Map<String, Object> result = basePayload("ALL");
        result.put("terminals", List.of(
                terminal("TOUCH", "校园触控屏", "/open/iot/touch", "导览板块、最新内容"),
                terminal("LED", "LED 大屏", "/open/iot/led", "轮播标题、刷新周期"),
                terminal("KIOSK", "智慧展厅终端", "/open/iot/kiosk", "展厅导览与内容索引"),
                terminal("VR", "VR 全景系统", "/open/iot/vr", "可关联全景内容的场景索引")));
        result.put("heartbeat", "POST /open/iot/heartbeat");
        return R.ok(result);
    }

    /** 校园触控屏：返回可点击板块和最新内容。 */
    @GetMapping("/touch")
    public R<Map<String, Object>> touch() {
        Map<String, Object> result = basePayload("TOUCH");
        result.put("sections", sectionMaps());
        result.put("latest", latestContents(10));
        result.put("settings", settings());
        return R.ok(result);
    }

    /** LED 大屏：仅提供适合轮播的标题、标语和刷新周期。 */
    @GetMapping("/led")
    public R<Map<String, Object>> led() {
        Map<String, Object> result = basePayload("LED");
        result.put("settings", settings());
        result.put("headlines", latestContents(20).stream().map(m -> m.get("title")).toList());
        result.put("refreshSeconds", 60);
        return R.ok(result);
    }

    /** 智慧展厅终端：返回完整导览索引及内容访问地址。 */
    @GetMapping("/kiosk")
    public R<Map<String, Object>> kiosk() {
        Map<String, Object> result = basePayload("KIOSK");
        result.put("sections", sectionMaps());
        result.put("contents", latestContents(50));
        result.put("settings", settings());
        return R.ok(result);
    }

    /** VR 全景系统：预留场景索引；未上传真实全景资源时 panoramaUrl 为 null，不伪造场景。 */
    @GetMapping("/vr")
    public R<Map<String, Object>> vr() {
        Map<String, Object> result = basePayload("VR");
        result.put("scenes", latestContents(20));
        result.put("panoramaReady", false);
        result.put("message", "模拟接口已就绪，接入全景资源后由实施方填充 panoramaUrl");
        return R.ok(result);
    }

    /** 模拟设备心跳：记录请求时间并立即回执，不宣称设备已真实在线。 */
    @PostMapping("/heartbeat")
    public R<Map<String, Object>> heartbeat(@RequestBody Map<String, String> body) {
        Map<String, Object> result = basePayload(body.getOrDefault("channel", "UNKNOWN"));
        result.put("accepted", true);
        result.put("deviceCode", body.get("deviceCode"));
        result.put("firmwareVersion", body.get("firmwareVersion"));
        return R.ok(result);
    }

    private Map<String, Object> terminal(String code, String name, String endpoint, String payload) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("code", code);
        item.put("name", name);
        item.put("endpoint", endpoint);
        item.put("payload", payload);
        item.put("mode", "SIMULATED");
        return item;
    }

    private Map<String, Object> basePayload(String channel) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("channel", channel);
        result.put("simulated", true);
        result.put("protocolVersion", "1.0");
        result.put("serverTime", LocalDateTime.now());
        return result;
    }

    private List<Map<String, Object>> sectionMaps() {
        return sectionMapper.selectList(new LambdaQueryWrapper<SecSection>()
                        .eq(SecSection::getStatus, 1).orderByAsc(SecSection::getSort))
                .stream().map(s -> {
                    Map<String, Object> item = new LinkedHashMap<String, Object>();
                    item.put("code", s.getCode());
                    item.put("name", s.getName());
                    item.put("intro", s.getName());
                    item.put("icon", s.getIcon());
                    item.put("contentUrl", "/section/" + s.getCode());
                    return item;
                }).toList();
    }

    private List<Map<String, Object>> latestContents(int limit) {
        return contentMapper.selectList(new LambdaQueryWrapper<SecContent>()
                        .eq(SecContent::getStatus, SecContent.STATUS_PUBLISHED)
                        .orderByDesc(SecContent::getPublishTime).last("LIMIT " + limit))
                .stream().map(c -> {
                    Map<String, Object> item = new LinkedHashMap<String, Object>();
                    item.put("id", c.getId());
                    item.put("title", c.getTitle());
                    item.put("sectionId", c.getSectionId());
                    item.put("publishTime", c.getPublishTime());
                    item.put("detailUrl", "/content/" + c.getId());
                    item.put("panoramaUrl", null);
                    return item;
                }).toList();
    }

    private Map<String, String> settings() {
        return settingMapper.selectList(null).stream().collect(Collectors.toMap(
                PortalSetting::getSettingKey, PortalSetting::getSettingValue, (a, b) -> b, LinkedHashMap::new));
    }
}
