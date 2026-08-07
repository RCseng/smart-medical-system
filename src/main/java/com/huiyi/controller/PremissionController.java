package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.Premission;
import com.huiyi.service.PremissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "权限菜单管理")
@RestController
@RequestMapping("/premission")
public class PremissionController {

    @Autowired
    private PremissionService premissionService;

    @Operation(summary = "分页查询权限菜单")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Premission> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Premission::getName, keyword)
                    .or().like(Premission::getTitle, keyword)
                    .or().like(Premission::getPath, keyword));
        }
        wrapper.orderByAsc(Premission::getLevel, Premission::getId);
        return R.ok(premissionService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "查询所有权限菜单")
    @GetMapping("/all")
    public R<?> all() {
        return R.ok(premissionService.lambdaQuery().orderByAsc(Premission::getId).list());
    }

    @AuditLog(module = "权限管理", action = "新增", description = "新增权限菜单")
    @Operation(summary = "新增权限菜单")
    @PostMapping
    public R<?> add(@RequestBody Premission premission) {
        premissionService.save(premission);
        return R.ok();
    }

    @AuditLog(module = "权限管理", action = "修改", description = "修改权限菜单")
    @Operation(summary = "修改权限菜单")
    @PutMapping
    public R<?> update(@RequestBody Premission premission) {
        premissionService.updateById(premission);
        return R.ok();
    }

    @AuditLog(module = "权限管理", action = "删除", description = "删除权限菜单")
    @Operation(summary = "删除权限菜单")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        premissionService.removeById(id);
        return R.ok();
    }
}
