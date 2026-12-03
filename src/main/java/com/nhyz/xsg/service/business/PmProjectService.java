package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.vo.ProjectOverviewVO;
import com.nhyz.xsg.entity.vo.ProjectPageVO;

/**
 * 项目管理服务接口: 多项目制的立项维护与总览统计
 */
public interface PmProjectService extends IService<PmProject> {

    /**
     * 当前项目(第一条, 兼容旧接口), 无则 null
     *
     * @return 当前项目, 不存在时返回 null
     */
    PmProject current();

    /**
     * 项目分页(附任务总数/完成数、预算已用合计)
     *
     * @param current 当前页
     * @param size    每页条数
     * @param name    项目名称(模糊, 可空)
     * @param status  项目状态(可空)
     * @return 分页结果
     */
    Page<ProjectPageVO> pageQuery(long current, long size, String name, String status);

    /**
     * 项目详情
     *
     * @param id 项目ID
     * @return 项目实体
     * @throws BizException 项目不存在时抛出
     */
    PmProject detail(Long id);

    /**
     * 创建项目(多项目制, 不再限制已存在项目)
     *
     * @param project 项目信息
     * @throws BizException 名称为空时抛出
     */
    void createProject(PmProject project);

    /**
     * 更新项目
     *
     * @param project 项目信息(须含ID)
     * @throws BizException ID为空或项目不存在时抛出
     */
    void updateProject(PmProject project);

    /**
     * 删除项目(存在预算科目/任务/纲要/工作日志等子数据时禁止删除)
     *
     * @param id 项目ID
     * @throws BizException 项目不存在或存在子数据时抛出
     */
    void deleteProject(Long id);

    /**
     * 项目总览(兼容旧接口: 取第一条项目)
     *
     * @return 总览 VO(无项目时预算为 null、任务统计全 0)
     */
    ProjectOverviewVO overview();

    /**
     * 指定项目总览(项目+预算统计+任务统计)
     *
     * @param id 项目ID
     * @return 总览 VO
     * @throws BizException 项目不存在时抛出
     */
    ProjectOverviewVO overview(Long id);

    /**
     * 预算审批流转: SUBMITTED提交审批(负责人/ADMIN) / APPROVED审批通过(仅ADMIN) / EDITING退回编辑(仅ADMIN)
     *
     * @param id     项目ID
     * @param status 目标状态
     * @throws BizException 项目不存在/状态非法/无权限时抛出
     */
    void updateBudgetStatus(Long id, String status);
}
