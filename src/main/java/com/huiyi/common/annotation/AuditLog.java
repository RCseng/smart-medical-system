package com.huiyi.common.annotation;

import java.lang.annotation.*;

/**
 * 审计日志注解 - 标注在 Controller 方法上，自动记录操作日志
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {
    /** 操作模块 */
    String module();
    /** 操作类型 */
    String action();
    /** 操作描述（支持 SpEL 表达式，如 #id 表示参数名） */
    String description() default "";
}
