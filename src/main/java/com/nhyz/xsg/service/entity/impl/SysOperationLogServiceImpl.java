package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.mapper.SysOperationLogMapper;
import com.nhyz.xsg.service.entity.SysOperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志查询实现: 仅提供分页查询, 日志写入由操作日志 AOP 切面完成。
 */
@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog>
        implements SysOperationLogService {

    @Override
    public Page<SysOperationLog> pageQuery(long current, long size, String username, String module) {
        return page(new Page<>(current, size), new LambdaQueryWrapper<SysOperationLog>()
                .like(StringUtils.hasText(username), SysOperationLog::getUsername, username)
                .eq(StringUtils.hasText(module), SysOperationLog::getModule, module)
                .orderByDesc(SysOperationLog::getId));
    }
}
