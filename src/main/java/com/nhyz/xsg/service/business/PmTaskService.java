package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.vo.TaskVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;

import java.util.List;

/**
 * 项目任务督办服务接口: 任务 CRUD、进度跟踪与逾期预警
 */
public interface PmTaskService extends IService<PmTask> {

    /**
     * 任务列表(可按状态/负责人过滤, 含负责人昵称)
     *
     * @param projectId  项目ID
     * @param status     状态过滤(可空)
     * @param assigneeId 负责人ID过滤(可空)
     * @return 任务 VO 列表
     */
    List<TaskVO> listTasks(Long projectId, String status, Long assigneeId);

    /**
     * 跨项目任务汇总(项目任务中心)
     *
     * @param projectId      项目过滤(可空)
     * @param status         状态过滤(可空)
     * @param onlyUnfinished true 时排除 DONE
     * @return 含项目名称的任务列表(按截止日期升序)
     */
    List<TaskVO> listAllProjects(Long projectId, String status, boolean onlyUnfinished);

    /**
     * 创建任务(进度默认0, 状态默认 TODO)
     *
     * @param task 任务信息
     * @throws BizException 项目ID或任务名称为空时抛出
     */
    void createTask(PmTask task);

    /**
     * 更新任务
     *
     * @param task 任务信息(须含ID)
     * @throws BizException ID为空或任务不存在时抛出
     */
    void updateTask(PmTask task);

    /**
     * 删除任务及其工作日志
     *
     * @param id 任务ID
     * @throws BizException 任务不存在时抛出
     */
    void deleteTask(Long id);

    /**
     * 更新进度(100自动DONE, >0自动IN_PROGRESS)
     *
     * @param id       任务ID
     * @param progress 进度 0-100
     * @throws BizException 进度越界或任务不存在时抛出
     */
    void updateProgress(Long id, Integer progress);

    /**
     * 逾期/临期预警(临期=3天内到期)
     *
     * @param projectId 项目ID
     * @return 预警 VO(逾期任务/临期任务/待办数/进行中数)
     */
    TaskWarningsVO warnings(Long projectId);
}
