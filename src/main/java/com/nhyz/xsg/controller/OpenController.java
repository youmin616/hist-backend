package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.dto.SubmissionSaveDTO;
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.service.entity.ColCampaignService;
import com.nhyz.xsg.service.business.ColSubmissionService;
import com.nhyz.xsg.entity.vo.CampaignVO;
import com.nhyz.xsg.entity.vo.DonorVO;
import com.nhyz.xsg.entity.vo.PublicSubmissionVO;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.service.entity.SysFileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 公开接口(无需登录, /open/**)
 */
@RestController
@RequestMapping("/open")
@RequiredArgsConstructor
public class OpenController {

    /** 公开上传允许的文件后缀 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "mp4", "pdf", "doc", "docx");

    private final SysFileService fileService;
    private final ColCampaignService campaignService;
    private final ColSubmissionService submissionService;
    private final com.nhyz.xsg.service.entity.SysUserService userService;
    private final com.nhyz.xsg.mapper.SysRoleMapper roleMapper;
    private final com.nhyz.xsg.mapper.SysUserRoleMapper userRoleMapper;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    /**
     * 公开文件上传（POST /open/upload，免登录）<br>
     * 供前台征集投稿上传附件；限定 jpg/png/gif/mp4/pdf/doc/docx 后缀以防恶意文件。<br>
     * 参数 file：上传文件；bizType：业务类型（归档目录用，可选）；返回 fileId 与访问 url。
     */
    @PostMapping("/upload")
    public R<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(required = false) String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String suffix = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0) {
            suffix = originalName.substring(dotIndex + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(suffix)) {
            throw new BizException("不支持的文件类型, 仅允许: jpg/png/gif/mp4/pdf/doc/docx");
        }
        SysFile sysFile = fileService.upload(file, bizType);
        Map<String, Object> result = new HashMap<>();
        result.put("fileId", sysFile.getId());
        result.put("url", sysFile.getFileUrl());
        return R.ok(result);
    }

    /**
     * 公开征集活动分页（GET /open/campaign/page，免登录）<br>
     * 只返回进行中的征集活动，供前台展示。
     */
    @GetMapping("/campaign/page")
    public R<PageResult<CampaignVO>> campaignPage(@RequestParam(defaultValue = "1") long current,
                                                  @RequestParam(defaultValue = "10") long size) {
        Page<CampaignVO> page = campaignService.publicPageQuery(current, size);
        return R.ok(PageResult.of(page));
    }

    /**
     * 公开征集活动详情（GET /open/campaign/{id}，免登录）
     */
    @GetMapping("/campaign/{id}")
    public R<ColCampaign> campaignDetail(@PathVariable Long id) {
        return R.ok(campaignService.publicDetail(id));
    }

    /**
     * 提交征集投稿（POST /open/submission，免登录）<br>
     * 参数 dto：活动 id、投稿人信息、资料内容与附件；提交后进入后台审核。
     */
    @PostMapping("/submission")
    public R<Void> submit(@Valid @RequestBody SubmissionSaveDTO dto) {
        submissionService.submit(dto);
        return R.ok();
    }

    /**
     * 公开征集记录分页（GET /open/submission/page，免登录）<br>
     * 仅返回审核通过的记录和公开字段，可按 campaignId 筛选。
     */
    @GetMapping("/submission/page")
    public R<PageResult<PublicSubmissionVO>> submissionPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long campaignId) {
        Page<PublicSubmissionVO> page = submissionService.publicPageQuery(current, size, campaignId);
        return R.ok(PageResult.of(page));
    }

    /**
     * 捐赠者名录（GET /open/donor/list，免登录）<br>
     * 返回已通过审核的投稿人名录，用于前台鸣谢展示。
     */
    /**
     * 公开注册（POST /open/register，免登录）<br>
     * 注册成功后默认分配只读观察员(VIEWER)角色，可由管理员/内部审核员/全板块编辑员调整角色。
     */
    @PostMapping("/register")
    public R<String> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.getOrDefault("nickname", username);
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BizException("用户名和密码不能为空");
        }
        if (!username.matches("[a-zA-Z0-9_]{3,20}")) {
            throw new BizException("用户名需为 3-20 位字母/数字/下划线");
        }
        if (password.length() < 6) {
            throw new BizException("密码至少 6 位");
        }
        Long count = userService.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setStatus(1);
        userService.save(user);
        // 默认只读观察员角色
        SysRole viewer = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, "VIEWER"));
        if (viewer != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(viewer.getId());
            userRoleMapper.insert(ur);
        }
        return R.ok("注册成功，默认角色为只读观察员，请等待管理员分配权限");
    }

    @GetMapping("/donor/list")
    public R<List<DonorVO>> donorList() {
        return R.ok(submissionService.donorList());
    }
}
