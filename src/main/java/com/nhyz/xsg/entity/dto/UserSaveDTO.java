package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 用户保存(创建/更新)请求参数
 */
@Data
public class UserSaveDTO {

    /** 用户ID(更新时必传)（id） */
    private Long id;

    /** 登录账号（username） */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 初始密码(创建时可指定, 不传默认 123456)（password） */
    private String password;

    /** 昵称/姓名（nickname） */
    private String nickname;

    /** 头像URL（avatar） */
    private String avatar;

    /** 手机号（phone） */
    private String phone;

    /** 邮箱（email） */
    private String email;

    /** 状态: 1启用 0停用（status） */
    private Integer status;

    /** 角色ID列表 */
    private List<Long> roleIds;

    /** 授权板块编码列表(EDITOR 用; 空列表=不限制) */
    private List<String> sectionCodes;
}
