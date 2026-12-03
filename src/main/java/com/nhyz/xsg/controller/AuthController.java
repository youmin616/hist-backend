package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.dto.LoginDTO;
import com.nhyz.xsg.entity.dto.PasswordDTO;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.service.entity.SysUserService;
import com.nhyz.xsg.entity.vo.LoginVO;
import com.nhyz.xsg.security.JwtUtil;
import com.nhyz.xsg.security.LoginUser;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.security.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final SysUserService userService;

    /**
     * 用户登录（POST /auth/login，免登录）<br>
     * 校验用户名密码与账号启用状态，成功后更新最后登录时间并签发 JWT。<br>
     * 参数 dto：username/password；返回 token 与用户基本信息、角色列表。
     */
    @PostMapping("/login")
    @OpLog(value = "用户登录", module = "认证")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginUser loginUser;
        try {
            loginUser = (LoginUser) userDetailsService.loadUserByUsername(dto.getUsername());
        } catch (Exception e) {
            throw new BizException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), loginUser.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (!loginUser.isEnabled()) {
            throw new BizException("账号已被停用, 请联系管理员");
        }

        // 更新最后登录时间
        SysUser update = new SysUser();
        update.setId(loginUser.getUserId());
        update.setLastLoginTime(LocalDateTime.now());
        userService.updateById(update);

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generateToken(loginUser.getUserId(), loginUser.getUsername()));
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setNickname(loginUser.getNickname());
        vo.setAvatar(loginUser.getAvatar());
        vo.setRoles(loginUser.getRoles());
        vo.setSections(loginUser.getSections());
        return R.ok(vo);
    }

    /**
     * 获取当前登录用户信息（GET /auth/info，需登录）<br>
     * 从 SecurityContext 取 LoginUser，未登录抛 401；用于前端会话恢复。
     */
    @GetMapping("/info")
    public R<LoginVO> info() {
        LoginUser loginUser = SecurityUtil.getLoginUser();
        if (loginUser == null) {
            throw new BizException(401, "未登录");
        }
        LoginVO vo = new LoginVO();
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setNickname(loginUser.getNickname());
        vo.setAvatar(loginUser.getAvatar());
        vo.setRoles(loginUser.getRoles());
        vo.setSections(loginUser.getSections());
        return R.ok(vo);
    }

    /**
     * 用户登出（POST /auth/logout，需登录）<br>
     * 无状态 JWT 无需服务端失效，仅记录操作日志，token 由前端清除。
     */
    @PostMapping("/logout")
    @OpLog(value = "用户登出", module = "认证")
    public R<Void> logout() {
        // 无状态 JWT, 登出仅记录日志, 前端自行清除 token
        return R.ok();
    }

    /**
     * 修改当前用户密码（PUT /auth/password，需登录）<br>
     * 参数 dto：旧密码校验 + 新密码；操作人为当前登录用户。
     */
    @PutMapping("/password")
    @OpLog(value = "修改密码", module = "认证")
    public R<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
        userService.changePassword(SecurityUtil.getUserId(), dto);
        return R.ok();
    }
}
