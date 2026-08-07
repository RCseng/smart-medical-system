package com.huiyi.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.entity.Account;
import com.huiyi.service.AccountService;
import com.huiyi.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 审计日志切面：拦截 @AuditLog 注解的方法，自动记录操作日志
 */
@Slf4j
@Aspect
@Component
public class AuditLogAspect {

    @Autowired
    private AuditLogService auditLogService;
    @Autowired
    private AccountService accountService;

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            // 操作失败也记录
            saveLog(joinPoint, auditLog, "失败: " + e.getMessage());
            throw e;
        }
        saveLog(joinPoint, auditLog, null);
        return result;
    }

    private void saveLog(ProceedingJoinPoint joinPoint, AuditLog auditLog, String errorMsg) {
        try {
            com.huiyi.entity.AuditLog entity = new com.huiyi.entity.AuditLog();

            // 获取当前用户
            try {
                if (StpUtil.isLogin()) {
                    Long userId = StpUtil.getLoginIdAsLong();
                    entity.setUserId(userId);
                    entity.setUsername(String.valueOf(userId));
                    Account account = accountService.getById(userId);
                    if (account != null) {
                        entity.setUsername(account.getUname());
                        entity.setRealname(account.getRealname());
                    }
                }
            } catch (Exception ignored) {
                entity.setUserId(0L);
                entity.setUsername("anonymous");
            }

            entity.setModule(auditLog.module());
            entity.setAction(errorMsg != null ? auditLog.action() + "(失败)" : auditLog.action());
            entity.setDescription(errorMsg != null ? errorMsg : auditLog.description());

            // 获取目标 ID（从方法参数中提取第一个参数）
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                String[] paramNames = signature.getParameterNames();
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (arg != null && (arg instanceof Long || arg instanceof Integer || arg instanceof String)) {
                        if (paramNames != null && i < paramNames.length
                                && ("id".equals(paramNames[i]) || paramNames[i].endsWith("Id"))) {
                            entity.setTargetId(String.valueOf(arg));
                            break;
                        }
                    }
                }
                // fallback: 使用第一个简单类型参数
                if (entity.getTargetId() == null) {
                    for (Object arg : args) {
                        if (arg != null && (arg instanceof Long || arg instanceof Integer || arg instanceof String)) {
                            entity.setTargetId(String.valueOf(arg));
                            break;
                        }
                    }
                }
            }

            // 获取 IP
            try {
                ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attrs != null) {
                    HttpServletRequest request = attrs.getRequest();
                    String ip = request.getHeader("X-Forwarded-For");
                    if (ip == null || ip.isEmpty()) ip = request.getHeader("X-Real-IP");
                    if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
                    entity.setIp(ip);
                }
            } catch (Exception ignored) {}

            entity.setCreateTime(LocalDateTime.now());
            auditLogService.save(entity);
        } catch (Exception e) {
            log.error("审计日志记录失败", e);
        }
    }
}
