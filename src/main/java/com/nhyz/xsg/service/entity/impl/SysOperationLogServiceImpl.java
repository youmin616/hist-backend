package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.entity.vo.LogIntegrityVO;
import com.nhyz.xsg.mapper.SysOperationLogMapper;
import com.nhyz.xsg.service.entity.SysOperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

/**
 * 操作日志查询与哈希链实现。写入和校验在同一服务实例内串行执行。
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

    @Override
    public synchronized boolean saveWithHash(SysOperationLog operationLog) {
        // 历史空哈希日志不作为前驱；第一条新链日志的 prevHash 保持为空。
        SysOperationLog previous = getOne(new LambdaQueryWrapper<SysOperationLog>()
                .isNotNull(SysOperationLog::getLogHash)
                .ne(SysOperationLog::getLogHash, "")
                .orderByDesc(SysOperationLog::getId)
                .last("LIMIT 1"), false);
        operationLog.setPrevHash(previous == null ? null : previous.getLogHash());
        // 数据库字段为 DATETIME(秒精度)，写入前截断，避免保存前后纳秒不同导致误报。
        operationLog.setCreateTime(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        operationLog.setLogHash(calculateHash(operationLog));
        return save(operationLog);
    }

    @Override
    public synchronized LogIntegrityVO verifyChain() {
        List<SysOperationLog> logs = list(new LambdaQueryWrapper<SysOperationLog>()
                .orderByAsc(SysOperationLog::getId));
        long valid = 0;
        long legacyCount = 0;
        String previousHash = null;

        for (SysOperationLog operationLog : logs) {
            if (!StringUtils.hasText(operationLog.getLogHash())) {
                // 升级前的日志没有哈希，明确列为历史未入链，不能据此判定篡改。
                legacyCount++;
                continue;
            }
            if (!Objects.equals(normalizeHash(operationLog.getPrevHash()), normalizeHash(previousHash))) {
                return result(logs.size(), valid, legacyCount, operationLog.getId(),
                        "前序哈希与上一条有效链内日志不一致，可能存在日志删除、换序或前序哈希被修改");
            }
            String expectedHash = calculateHash(operationLog);
            if (!expectedHash.equals(operationLog.getLogHash())) {
                return result(logs.size(), valid, legacyCount, operationLog.getId(),
                        "本日志哈希不匹配，用户、时间、URL、参数或执行结果等字段可能被修改");
            }
            valid++;
            previousHash = operationLog.getLogHash();
        }
        return result(logs.size(), valid, legacyCount, null, null);
    }

    /** SHA256 输入包含前序哈希及全部业务字段；字段名和长度前缀避免拼接歧义。 */
    private String calculateHash(SysOperationLog operationLog) {
        StringBuilder canonical = new StringBuilder();
        appendField(canonical, "prevHash", operationLog.getPrevHash());
        appendField(canonical, "userId", operationLog.getUserId());
        appendField(canonical, "username", operationLog.getUsername());
        appendField(canonical, "module", operationLog.getModule());
        appendField(canonical, "description", operationLog.getDescription());
        appendField(canonical, "method", operationLog.getMethod());
        appendField(canonical, "requestUrl", operationLog.getRequestUrl());
        appendField(canonical, "requestIp", operationLog.getRequestIp());
        appendField(canonical, "params", operationLog.getParams());
        appendField(canonical, "costMs", operationLog.getCostMs());
        appendField(canonical, "status", operationLog.getStatus());
        appendField(canonical, "errorMsg", operationLog.getErrorMsg());
        appendField(canonical, "createTime", operationLog.getCreateTime());
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(canonical.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前运行环境不支持SHA-256", e);
        }
    }

    private void appendField(StringBuilder canonical, String name, Object value) {
        String text = value == null ? null : String.valueOf(value);
        canonical.append(name).append('=');
        if (text == null) {
            canonical.append("-1");
        } else {
            canonical.append(text.length()).append(':').append(text);
        }
        canonical.append(';');
    }

    private String normalizeHash(String hash) {
        return StringUtils.hasText(hash) ? hash.trim() : null;
    }

    private LogIntegrityVO result(long total, long valid, long legacyCount,
                                  Long firstInvalidId, String invalidReason) {
        LogIntegrityVO result = new LogIntegrityVO();
        result.setTotal(total);
        result.setValid(valid);
        result.setLegacyCount(legacyCount);
        result.setFirstInvalidId(firstInvalidId);
        StringBuilder message = new StringBuilder();
        if (firstInvalidId == null) {
            message.append("校验通过：").append(valid).append(" 条链内日志完整");
        } else {
            message.append("校验失败：首个异常日志ID=").append(firstInvalidId)
                    .append("，").append(invalidReason);
        }
        if (legacyCount > 0) {
            message.append("；").append(legacyCount).append(" 条历史空哈希日志未纳入链，不视为篡改");
        }
        result.setMessage(message.toString());
        return result;
    }
}
