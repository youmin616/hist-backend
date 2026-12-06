package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.WorkLogSaveDTO;
import com.nhyz.xsg.entity.po.PmWorkLog;
import com.nhyz.xsg.entity.vo.WorkLogVO;

/**
 * 任务工作日志接口
 */
public interface PmWorkLogService extends IService<PmWorkLog> {

    /**
     * 分页查询工作日志, 返回回填任务名称/用户昵称的 VO
     *
     * @param projectId 项目ID, 必填
     * @param taskId    本项目任务ID过滤, 可空
     * @param current   页码, 从 1 开始
     * @param size      每页条数
     * @return 工作日志 VO 分页结果, 按 id 倒序
     */
    Page<WorkLogVO> pageQuery(Long projectId, Long taskId, long current, long size, String scope);

    /**
     * 登记工作日志(记录人取当前登录用户, 未传日期默认当天)
     *
     * @param dto 日志内容, taskId 必填
     * @throws BizException 任务不存在
     */
    void createWorkLog(WorkLogSaveDTO dto);

    /**
     * 删除工作日志(项目成员中仅本人可删)
     *
     * @param id 日志ID
     * @throws BizException 日志不存在 / 非本人
     */
    void deleteWorkLog(Long id);
}
