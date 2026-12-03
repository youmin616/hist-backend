package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.util.List;

/**
 * 登录返回视图
 */
@Data
public class LoginVO {

    /** JWT token */
    private String token;

    /** 用户ID（id） */
    private Long userId;

    /** 登录账号（username） */
    private String username;

    /** 昵称/姓名（nickname） */
    private String nickname;

    /** 头像URL（avatar） */
    private String avatar;

    /** 角色编码列表 */
    private List<String> roles;

    /** 授权板块编码列表(EDITOR 用; 空列表=不限制) */
    private List<String> sections;
}
