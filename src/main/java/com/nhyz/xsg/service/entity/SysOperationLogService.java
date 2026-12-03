package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.SysOperationLog;

/**
 * 操作日志查询接口(日志由 AOP 切面写入, 此处仅提供查询)
 */
public interface SysOperationLogService extends IService<SysOperationLog> {

    /**
     * 分页查询操作日志, 按 id 倒序(最新在前)
     *
     * @param current  页码, 从 1 开始
     * @param size     每页条数
     * @param username 操作人用户名模糊匹配, 可空
     * @param module   所属模块精确匹配, 可空
     * @return 操作日志分页结果
     */
    Page<SysOperationLog> pageQuery(long current, long size, String username, String module);
}
