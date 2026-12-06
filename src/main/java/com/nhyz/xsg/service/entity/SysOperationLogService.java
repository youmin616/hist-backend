package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.entity.vo.LogIntegrityVO;

/**
 * 操作日志查询与完整性服务。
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

    /** 串行接续上一条链内日志，计算本日志SHA256后保存。 */
    boolean saveWithHash(SysOperationLog operationLog);

    /** 按ID顺序校验整条哈希链，历史空哈希日志单独计数。 */
    LogIntegrityVO verifyChain();
}
