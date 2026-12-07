package com.nhyz.xsg.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.SysOperationLogService;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 操作日志切面: 拦截所有标注 @OpLog 的方法, 无论执行成功或抛异常都会记录一条 操作日志（操作人、模块、描述、方法、参数、请求地址、IP、耗时、执行结果）。 日志保存失败仅打
 * error, 不影响业务主流程。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OpLogAspect {

    private final SysOperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    /**
     * 环绕通知: 方法执行前构建日志骨架, 执行后按结果标记 status（1成功/0失败）, finally
     * 中统一统计耗时，由日志服务串行计算SHA256哈希链并落库，业务异常照常向外抛出。
     */
    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysOperationLog operationLog = buildLog(joinPoint, opLog);
        try {
            Object result = joinPoint.proceed();
            operationLog.setStatus(1);
            return result;
        } catch (Throwable e) {
            operationLog.setStatus(0);
            operationLog.setErrorMsg(truncate(e.getMessage(), 2000));
            throw e;
        } finally {
            operationLog.setCostMs(System.currentTimeMillis() - start);
            try {
                operationLogService.saveWithHash(operationLog);
            } catch (Exception ex) {
                log.error("记录操作日志失败", ex);
            }
        }
    }

    /** 构建日志实体: 优先取当前登录用户; 未认证场景（如登录接口）从参数中提取 username 留痕, 并补充被拦截方法签名、序列化后的参数、请求地址与客户端 IP。 */
    private SysOperationLog buildLog(ProceedingJoinPoint joinPoint, OpLog opLog) {
        SysOperationLog operationLog = new SysOperationLog();
        operationLog.setUserId(SecurityUtil.getUserId());
        operationLog.setUsername(SecurityUtil.getUsername());
        if (operationLog.getUsername() == null) {
            // 登录等未认证场景, 从参数中提取 username 便于留痕
            for (Object arg : joinPoint.getArgs()) {
                try {
                    String username =
                            objectMapper
                                    .readTree(objectMapper.writeValueAsString(arg))
                                    .path("username")
                                    .asText(null);
                    if (username != null && !username.isBlank()) {
                        operationLog.setUsername(username);
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        operationLog.setModule(opLog.module());
        operationLog.setDescription(opLog.value());

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        operationLog.setMethod(method.getDeclaringClass().getSimpleName() + "." + method.getName());
        operationLog.setParams(truncate(serializeArgs(joinPoint.getArgs()), 2000));

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setRequestUrl(request.getMethod() + " " + request.getRequestURI());
            operationLog.setRequestIp(getClientIp(request));
        }
        return operationLog;
    }

    /**
     * 将方法参数序列化为 JSON 存入日志。 MultipartFile / HttpServletRequest / HttpServletResponse 等不可序列化或
     * 内容过大的参数替换为 "[类型名]" 占位符; 序列化失败返回 null 不影响记录。
     */
    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        try {
            Object[] filtered =
                    Arrays.stream(args)
                            .map(
                                    arg -> {
                                        if (arg instanceof MultipartFile
                                                || arg instanceof HttpServletRequest
                                                || arg.getClass()
                                                        .getName()
                                                        .contains("HttpServletResponse")) {
                                            return "[" + arg.getClass().getSimpleName() + "]";
                                        }
                                        return arg;
                                    })
                            .toArray();
            String json = objectMapper.writeValueAsString(filtered);
            // 脱敏: 密码等敏感字段不落日志
            return json.replaceAll(
                    "(?i)(\"(?:\\w*password\\w*|oldPassword|newPassword|secret|token)\"\\s*:\\s*)\"[^\"]*\"",
                    "$1\"******\"");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取客户端真实 IP: 优先取 X-Forwarded-For 的第一个地址（反向代理场景, 该头可能含多级代理 IP 链）, 其次 X-Real-IP, 最后回退到
     * remoteAddr。
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isBlank()) {
            return ip;
        }
        return request.getRemoteAddr();
    }

    /** 截断超长文本, 防止超长参数/异常信息超出日志字段长度 */
    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
