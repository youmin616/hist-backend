package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class LoginDTO {

    /** 登录账号（username） */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码（password） */
    @NotBlank(message = "密码不能为空")
    private String password;
}
