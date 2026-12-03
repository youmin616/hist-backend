package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.dto.SettingUpdateDTO;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.service.business.PortalSettingService;
import com.nhyz.xsg.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 门户设置(后台, 仅 ADMIN)
 */
@RestController
@RequestMapping("/portal/setting")
@RequiredArgsConstructor
public class PortalSettingController {

    private final PortalSettingService settingService;

    /**
     * 查询当前门户设置（GET /portal/setting/list，需登录且仅 ADMIN）
     */
    @GetMapping("/list")
    public R<List<PortalSetting>> list() {
        requireAdmin();
        return R.ok(settingService.listAll());
    }

    /**
     * 更新门户设置（PUT /portal/setting，需登录且仅 ADMIN）<br>
     * 参数 dto：设置项 key/value 批量更新，如馆名、简介、开放时间等。
     */
    @PutMapping
    @OpLog(value = "更新门户设置", module = "门户设置")
    public R<Void> update(@Valid @RequestBody SettingUpdateDTO dto) {
        requireAdmin();
        settingService.updateSetting(dto);
        return R.ok();
    }

    /** 校验当前用户为 ADMIN，否则抛 403 */
    private void requireAdmin() {
        if (!SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅管理员可配置门户设置");
        }
    }
}
