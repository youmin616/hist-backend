package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 门户设置更新请求参数
 */
@Data
public class SettingUpdateDTO {

    /** 设置键(必须已存在)（setting_key） */
    @NotBlank(message = "settingKey 不能为空")
    private String settingKey;

    /** 设置值（setting_value） */
    private String settingValue;
}
