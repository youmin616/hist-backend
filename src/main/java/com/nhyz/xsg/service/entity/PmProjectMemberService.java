package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;

import java.util.List;

/**
 * 项目团队成员服务接口(岗位架构)
 */
public interface PmProjectMemberService extends IService<PmProjectMember> {

    /**
     * 按项目查询成员列表(回填成员昵称与板块名称)
     *
     * @param projectId 项目ID
     * @return 成员列表
     */
    List<PmProjectMemberVO> listByProject(Long projectId);

    /**
     * 新增成员
     *
     * @param member 成员信息(duty=SECTION 时 sectionCode 必填)
     * @throws BizException 项目/用户不存在或参数不合法时抛出
     */
    void createMember(PmProjectMember member);

    /**
     * 修改成员
     *
     * @param id     成员记录ID
     * @param member 成员信息
     * @throws BizException 记录不存在或参数不合法时抛出
     */
    void updateMember(Long id, PmProjectMember member);

    /**
     * 移除成员
     *
     * @param id 成员记录ID
     * @throws BizException 记录不存在时抛出
     */
    void deleteMember(Long id);
}
