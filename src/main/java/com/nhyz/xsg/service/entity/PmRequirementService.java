package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmRequirement;

/**
 * 意向需求存档服务接口
 */
public interface PmRequirementService extends IService<PmRequirement> {

    /**
     * 分页查询(项目ID必填且仅限项目成员, 可按状态过滤)
     */
    Page<PmRequirement> pageQuery(long current, long size, Long projectId, String status);

    /**
     * 新增意向需求(默认 NEW 待评估)
     *
     * @throws BizException 项目/标题为空时抛出
     */
    void createRequirement(PmRequirement requirement);

    /**
     * 修改意向需求(含状态流转)
     *
     * @throws BizException 记录不存在时抛出
     */
    void updateRequirement(PmRequirement requirement);

    /**
     * 删除意向需求(逻辑删除)
     */
    void deleteRequirement(Long id);
}
