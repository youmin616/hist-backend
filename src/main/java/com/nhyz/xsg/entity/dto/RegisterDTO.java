package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

/** 公开注册入参。 */
@Data
public class RegisterDTO {

    /** 登录用户名：3-20 位字母、数字或下划线（username） */
    @jakarta.validation.constraints.NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "[a-zA-Z0-9_]{3,20}", message = "用户名需为 3-20 位字母/数字/下划线")
    private String username;

    /** 初始密码，长度 6-32 位（password） */
    @jakarta.validation.constraints.NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度须为6-32位")
    private String password;

    /** 姓名或昵称；为空时使用用户名（nickname） */
    private String nickname;
}
