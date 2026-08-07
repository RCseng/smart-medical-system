package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.result.R;
import com.huiyi.entity.AuditLog;
import com.huiyi.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "审计日志")
@RestController
@RequestMapping("/audit")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "分页查询审计日志")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) String module,
                     @RequestParam(required = false) String action) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(AuditLog::getUsername, keyword)
                    .or().like(AuditLog::getRealname, keyword)
                    .or().like(AuditLog::getDescription, keyword));
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(AuditLog::getModule, module);
        }
        if (action != null && !action.isEmpty()) {
            wrapper.eq(AuditLog::getAction, action);
        }
        wrapper.orderByDesc(AuditLog::getCreateTime);
        return R.ok(auditLogService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "查询审计日志详情")
    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        return R.ok(auditLogService.getById(id));
    }

    @Operation(summary = "获取所有操作模块列表")
    @GetMapping("/modules")
    public R<?> modules() {
        return R.ok(auditLogService.lambdaQuery()
                .select(AuditLog::getModule)
                .groupBy(AuditLog::getModule)
                .list().stream().map(AuditLog::getModule).toList());
    }
}
