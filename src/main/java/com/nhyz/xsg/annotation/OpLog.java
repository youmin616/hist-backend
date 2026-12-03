package com.nhyz.xsg.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解: 标注在 Controller 方法上, 由 OpLogAspect 拦截并记录操作日志（sys_operation_log）。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OpLog {

    /** 操作描述（写入日志 description, 如 "新增项目"） */
    String value() default "";

    /** 所属模块（写入日志 module, 如 "项目管理"） */
    String module() default "";
}
