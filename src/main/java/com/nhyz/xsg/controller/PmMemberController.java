package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;
import com.nhyz.xsg.service.entity.PmProjectMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 项目团队成员接口(岗位架构)
 */
@RestController
@RequestMapping("/pm/member")
@RequiredArgsConstructor
public class PmMemberController {

    private final PmProjectMemberService memberService;

    /**
     * 项目成员列表（GET /pm/member/list，需登录）<br>
     * 参数 projectId：项目ID；返回成员昵称与板块名称已回填的岗位列表。
     */
    @GetMapping("/list")
    public R<List<PmProjectMemberVO>> list(@RequestParam Long projectId) {
        return R.ok(memberService.listByProject(projectId));
    }

    /**
     * 新增项目成员（POST /pm/member，需登录）<br>
     * 参数 member：projectId/userId/duty/sectionCode/remark；duty=SECTION 时 sectionCode 必填。
     */
    @PostMapping
    @OpLog(value = "新增项目成员", module = "项目管理")
    public R<Void> create(@RequestBody PmProjectMember member) {
        memberService.createMember(member);
        return R.ok();
    }

    /**
     * 修改项目成员（PUT /pm/member/{id}，需登录）<br>
     * 参数 member：userId/duty/sectionCode/remark。
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改项目成员", module = "项目管理")
    public R<Void> update(@PathVariable Long id, @RequestBody PmProjectMember member) {
        memberService.updateMember(id, member);
        return R.ok();
    }

    /**
     * 移除项目成员（DELETE /pm/member/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "移除项目成员", module = "项目管理")
    public R<Void> delete(@PathVariable Long id) {
        memberService.deleteMember(id);
        return R.ok();
    }
}
